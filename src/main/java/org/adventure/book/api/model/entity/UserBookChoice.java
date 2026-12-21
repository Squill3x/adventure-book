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
    name = "user_book_choice",
    uniqueConstraints = @UniqueConstraint(columnNames = {"username", "book_id", "step_number"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserBookChoice {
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

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "option_id", nullable = false)
  private SectionOption option;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "next_section_key", nullable = false)
  private BookSection nextSection;

  @Column(name = "step_number", nullable = false)
  private long step;

  @Column(nullable = false, columnDefinition = "numeric")
  private BigInteger health;

  public UserBookChoice(
      AppUser user,
      Book book,
      BookSection section,
      SectionOption option,
      BookSection nextSection,
      long step,
      BigInteger health) {
    this.user = user;
    this.book = book;
    this.section = section;
    this.option = option;
    this.nextSection = nextSection;
    this.step = step;
    this.health = health;
  }
}
