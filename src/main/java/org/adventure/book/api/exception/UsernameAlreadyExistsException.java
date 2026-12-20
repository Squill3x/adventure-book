package org.adventure.book.api.exception;

public class UsernameAlreadyExistsException extends RuntimeException {

  public UsernameAlreadyExistsException(String username) {
    super("The username '" + username + "' is already taken.");
  }
}
