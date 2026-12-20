package org.adventure.book.api.model.dto;

/** Credentials posted to /token, either as JSON or as form fields. */
public record TokenRequest(String username, String password) {
  /** Keeps the password out of logs if the request is ever printed. */
  @Override
  public String toString() {
    return "TokenRequest[username=" + username + ", password=****]";
  }
}
