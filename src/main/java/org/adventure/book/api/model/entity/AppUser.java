package org.adventure.book.api.model.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.util.HashSet;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Immutable;

@Immutable
@Entity
@Table(schema = "auth", name = "users")
@Getter
@Setter(AccessLevel.NONE)
@NoArgsConstructor(
    access = lombok.AccessLevel.PROTECTED) // Required by JPA for entity instantiation
public class AppUser {
  @Id
  @Column(length = 50)
  private String username;

  /** Stored with its encoder prefix, e.g. {bcrypt}..., so keep the column wide. */
  @Column(nullable = false, length = 500)
  private String password;

  @Column(nullable = false)
  private boolean enabled = true;

  @Getter(AccessLevel.NONE)
  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(
      schema = "auth",
      name = "authorities",
      joinColumns = @JoinColumn(name = "username"))
  @Column(name = "authority", nullable = false, length = 50)
  private Set<String> authorities = new HashSet<>();

  @Getter(AccessLevel.NONE)
  @Version
  private Long version;

  public AppUser(String username, String password, Set<String> authorities) {
    this.username = username;
    this.password = password;
    this.authorities = new HashSet<>(authorities);
  }

  public Set<String> authorities() {
    return Set.copyOf(authorities);
  }
}
