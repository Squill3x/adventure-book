package org.adventure.book.api.model.entity;

import org.adventure.book.api.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class RootAppUser implements ApplicationRunner {

  private final UserService userService;
  private final String rootUsername;
  private final String rootPassword;

  public RootAppUser(
      UserService userService,
      @Value("${app.security.root.username}") String rootUsername,
      @Value("${app.security.root.password}") String rootPassword) {
    this.userService = userService;
    this.rootUsername = rootUsername;
    this.rootPassword = rootPassword;
  }

  @Override
  public void run(ApplicationArguments args) throws Exception {
    if (!userService.exists(rootUsername)) {
      userService.createUser(rootUsername, rootPassword);
    }
  }
}
