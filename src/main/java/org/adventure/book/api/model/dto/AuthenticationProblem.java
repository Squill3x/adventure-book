package org.adventure.book.api.model.dto;

import org.adventure.book.api.exception.MissingCredentialsException;
import org.springframework.security.core.AuthenticationException;

public record AuthenticationProblem(String title, String detail) {
  public static final String CHALLENGE = "Basic realm=\"token\"";

  public static AuthenticationProblem from(AuthenticationException e) {
    if (e instanceof MissingCredentialsException) {
      return new AuthenticationProblem("Missing credentials", e.getMessage());
    }

    // if (e instanceof AccountStatusException status) {
    // return new AuthenticationProblem("Account unavailable", describe(status));
    // }

    return new AuthenticationProblem("Authentication failed", "Invalid username or password.");
  }

  public String toJson(String instance) {
    return "{\"detail\":\""
        + escape(detail)
        + "\",\"instance\":\""
        + escape(instance)
        + "\",\"status\":401,"
        + "\"title\":\""
        + escape(title)
        + "\"}";
  }

  // private static String describe(AccountStatusException e) {
  // if (e instanceof DisabledException) {
  // return "This account is disabled.";
  // }
  // if (e instanceof LockedException) {
  // return "This account is locked.";
  // }
  // if (e instanceof AccountExpiredException) {
  // return "This account has expired.";
  // }
  // if (e instanceof CredentialsExpiredException) {
  // return "The password for this account has expired.";
  // }
  // return "This account cannot be used to sign in.";
  // }

  private static String escape(String value) {
    return value.replace("\\", "\\\\").replace("\"", "\\\"");
  }
}
