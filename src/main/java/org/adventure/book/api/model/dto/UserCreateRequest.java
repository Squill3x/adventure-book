package org.adventure.book.api.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserCreateRequest(
    @NotBlank @Size(max = 50) String username, @NotBlank @Size(min = 8, max = 72) String password) {

  @Override
  public String toString() {
    return "CreateUserRequest[username=" + username + ", password=****]";
  }
}
