package org.adventure.book.api.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigInteger;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
    schema = "book",
    name = "user_book_section",
    uniqueConstraints = @UniqueConstraint(columnNames = {"username", "book_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserBookSection {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "username", nullable = false)
  private AppUser user;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "book_id", nullable = false)
  private Book book;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "section_key", nullable = false)
  private BookSection section;

  @Column(nullable = false, columnDefinition = "numeric")
  private BigInteger health;

  public UserBookSection(AppUser user, Book book, BookSection section, BigInteger health) {
    this.user = user;
    this.book = book;
    this.section = section;
    this.health = health;
  }

  public void advanceTo(BookSection section, BigInteger health) {
    this.section = section;
    this.health = health;
  }
}
