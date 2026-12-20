package org.adventure.book.api.exception;

import org.springframework.security.core.AuthenticationException;

public class MissingCredentialsException extends AuthenticationException {
  public MissingCredentialsException(String message) {
    super(message);
  }
}
