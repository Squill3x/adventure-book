package org.adventure.book.api.service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.adventure.book.api.exception.MissingCredentialsException;
import org.adventure.book.api.model.dto.TokenRequest;
import org.adventure.book.api.model.dto.TokenResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class TokenService {
  private static final String ISSUER = "adventure-book";
  private static final Duration TOKEN_TTL = Duration.ofHours(1);

  private final JwtEncoder jwtEncoder;
  private final AuthenticationManager authenticationManager;

  public TokenService(JwtEncoder jwtEncoder, AuthenticationManager authenticationManager) {
    this.jwtEncoder = jwtEncoder;
    this.authenticationManager = authenticationManager;
  }

  public TokenResponse issue(TokenRequest request) {
    List<String> missing = new ArrayList<>();
    if (request.username() == null || request.username().isBlank()) {
      missing.add("username");
    }

    if (request.password() == null || request.password().isBlank()) {
      missing.add("password");
    }

    if (!missing.isEmpty()) {
      throw new MissingCredentialsException(
          "Missing required field(s): " + String.join(", ", missing) + ".");
    }

    Authentication authentication =
        authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken.unauthenticated(
                request.username(), request.password()));
    return issue(authentication);
  }

  public TokenResponse issue(Authentication authentication) {
    Instant now = Instant.now();
    List<String> roles =
        authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();

    JwtClaimsSet claims =
        JwtClaimsSet.builder()
            .issuer(ISSUER)
            .subject(authentication.getName())
            .issuedAt(now)
            .expiresAt(now.plus(TOKEN_TTL))
            .claim("roles", roles)
            .build();

    JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();
    String jwt = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

    return new TokenResponse(jwt, "Bearer", TOKEN_TTL.toSeconds());
  }
}
