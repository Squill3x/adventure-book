package org.adventure.book.api.service;

import java.util.Optional;
import java.util.Set;
import org.adventure.book.api.exception.UsernameAlreadyExistsException;
import org.adventure.book.api.model.entity.AppUser;
import org.adventure.book.api.repository.AppUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService implements UserDetailsService {

  private static final String DEFAULT_AUTHORITY = "ROLE_USER";

  private final AppUserRepository users;
  private final PasswordEncoder passwordEncoder;

  public UserService(AppUserRepository users, PasswordEncoder passwordEncoder) {
    this.users = users;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  @Transactional(readOnly = true)
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    AppUser user =
        users
            .findById(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

    return User.withUsername(user.username())
        .password(user.password())
        .disabled(!user.enabled())
        .authorities(user.authorities().toArray(String[]::new))
        .build();
  }

  @Transactional
  public AppUser createUser(String username, String rawPassword) {
    if (users.existsById(username)) {
      throw new UsernameAlreadyExistsException(username);
    }
    return users.save(
        new AppUser(username, passwordEncoder.encode(rawPassword), Set.of(DEFAULT_AUTHORITY)));
  }

  @Transactional(readOnly = true)
  public boolean exists(String username) {
    return users.existsById(username);
  }

  @Transactional(readOnly = true)
  public Optional<AppUser> findByUsername(String username) {
    return users.findById(username);
  }
}
