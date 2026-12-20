package org.adventure.book.api.controller;

import org.adventure.book.api.exception.MissingCredentialsException;
import org.adventure.book.api.model.dto.TokenRequest;
import org.adventure.book.api.model.dto.TokenResponse;
import org.adventure.book.api.service.TokenService;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class TokenController {

  private final TokenService tokenService;

  public TokenController(TokenService tokenService) {
    this.tokenService = tokenService;
  }

  @PostMapping(path = "/token", consumes = MediaType.APPLICATION_JSON_VALUE)
  public TokenResponse tokenFromJson(@RequestBody TokenRequest request) {
    return tokenService.issue(request);
  }

  @PostMapping(path = "/token", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
  public TokenResponse tokenFromForm(@ModelAttribute TokenRequest request) {
    return tokenService.issue(request);
  }

  @PostMapping("/token")
  public TokenResponse tokenFromBasicAuth(Authentication authentication) {
    if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
      // Should never be anonymous since security config disables it
      throw new MissingCredentialsException(
          "No credentials provided. Send a JSON or form body with username and password,"
              + " or an HTTP Basic Authorization header.");
    }
    return tokenService.issue(authentication);
  }
}
