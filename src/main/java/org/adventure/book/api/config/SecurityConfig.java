package org.adventure.book.api.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import java.io.InputStream;
import java.security.KeyPair;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.interfaces.RSAPublicKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
  @Bean
  @Order(0)
  @Profile("develop")
  SecurityFilterChain h2ConsoleFilterChain(HttpSecurity http) throws Exception {
    http.securityMatcher("/h2-console/**")
        .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
        .cors(Customizer.withDefaults())
        .csrf(c -> c.disable())
        .headers(h -> h.frameOptions(f -> f.sameOrigin()));
    return http.build();
  }

  @Bean
  @Order(1)
  SecurityFilterChain tokenChain(HttpSecurity http) throws Exception {
    return http.securityMatcher("/auth/token")
        .authorizeHttpRequests(matcher -> matcher.anyRequest().permitAll())
        .anonymous(a -> a.disable())
        // .httpBasic(basic -> basic.authenticationEntryPoint(new
        // TokenAuthenticationEntryPoint()))
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .cors(Customizer.withDefaults())
        .csrf(c -> c.disable()) // Bearer
        .build();
  }

  @Bean
  @Order(2)
  SecurityFilterChain apiChain(
      HttpSecurity http, JwtAuthenticationConverter jwtAuthenticationConverter) throws Exception {
    return http.authorizeHttpRequests(matcher ->
            matcher
                .requestMatchers(
                    "/actuator/health",
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/v3/api-docs/**",
                    "/error")
                .permitAll()
                .requestMatchers(HttpMethod.POST, "/users")
                .permitAll()
                .anyRequest()
                .authenticated())
        // .httpBasic(Customizer.withDefaults())
        .oauth2ResourceServer(
            oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)))
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .cors(Customizer.withDefaults())
        .csrf(c -> c.disable()) // Bearer
        .build();
  }

  @Bean
  PasswordEncoder passwordEncoder() {
    return PasswordEncoderFactories.createDelegatingPasswordEncoder();
  }

  @Bean
  AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
    return config.getAuthenticationManager();
  }

  @Bean
  KeyPair jwtKeyPair(
      @Value("${app.security.jwt.keystore.location}") Resource location,
      @Value("${app.security.jwt.keystore.password}") String password,
      @Value("${app.security.jwt.keystore.alias}") String alias)
      throws Exception {
    char[] passwordChars = password.toCharArray();
    KeyStore keyStore = KeyStore.getInstance("PKCS12");
    try (InputStream in = location.getInputStream()) {
      keyStore.load(in, passwordChars);
    }

    PrivateKey privateKey = (PrivateKey) keyStore.getKey(alias, passwordChars);
    if (privateKey == null) {
      throw new IllegalStateException("No key with alias '" + alias + "' in keystore");
    }

    return new KeyPair(keyStore.getCertificate(alias).getPublicKey(), privateKey);
  }

  @Bean
  JwtEncoder jwtEncoder(KeyPair jwtKeyPair) {
    RSAKey rsaKey =
        new RSAKey.Builder((RSAPublicKey) jwtKeyPair.getPublic())
            .privateKey(jwtKeyPair.getPrivate())
            .build();
    JWKSource<SecurityContext> jwks = new ImmutableJWKSet<>(new JWKSet(rsaKey));
    return new NimbusJwtEncoder(jwks);
  }

  @Bean
  JwtDecoder jwtDecoder(KeyPair jwtKeyPair) {
    return NimbusJwtDecoder.withPublicKey((RSAPublicKey) jwtKeyPair.getPublic()).build();
  }

  /** Maps the "roles" claim straight to authorities, so Basic and Bearer users look identical. */
  @Bean
  JwtAuthenticationConverter jwtAuthenticationConverter() {
    JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
    authorities.setAuthoritiesClaimName("roles");
    authorities.setAuthorityPrefix("");
    JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
    converter.setJwtGrantedAuthoritiesConverter(authorities);
    return converter;
  }

  // @Bean
  // UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
  // UserDetails user = User.builder()
  // .username("user")
  // .password(passwordEncoder.encode("user"))
  // .roles("USER")
  // .build();
  // return new InMemoryUserDetailsManager(user);
  // }
}
