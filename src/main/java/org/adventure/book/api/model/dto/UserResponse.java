package org.adventure.book.api.model.dto;

import java.util.Set;
import org.adventure.book.api.model.entity.AppUser;

public record UserResponse(String username, boolean enabled, Set<String> authorities) {

  public static UserResponse from(AppUser user) {
    return new UserResponse(user.username(), user.enabled(), user.authorities());
  }
}
