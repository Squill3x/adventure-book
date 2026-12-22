package org.adventure.book.api.model.load;

import java.util.Set;
import org.adventure.book.api.model.entity.AppUser;
import org.adventure.book.api.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test && !production")
public class AppRootUser implements ApplicationRunner {

  private final AppUserRepository userRepository;
  private final String rootUsername;
  private final String rootPassword;

  public AppRootUser(
      AppUserRepository userRepository,
      @Value("${app.security.root.username}") String rootUsername,
      @Value("${app.security.root.password}") String rootPassword) {
    this.userRepository = userRepository;
    this.rootUsername = rootUsername;
    this.rootPassword = rootPassword;
  }

  @Override
  public void run(ApplicationArguments args) throws Exception {
    if (!userRepository.findById(rootUsername).isPresent()) {
      userRepository.save(new AppUser(rootUsername, "{noop}" + rootPassword, Set.of("ROLE_ADMIN")));
    }
  }
}
