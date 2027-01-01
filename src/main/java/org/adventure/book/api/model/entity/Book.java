package org.adventure.book.api.model.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(schema = "book", name = "books")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Book {
  @Id
  @Column(length = 255)
  @Setter(AccessLevel.NONE)
  private String id;

  @Column(nullable = false, unique = true)
  private String title;

  @Column(nullable = false)
  private String author;

  @Enumerated(EnumType.STRING)
  @JdbcTypeCode(SqlTypes.VARCHAR)
  @Column(nullable = false)
  private Difficulty difficulty;

  @Column(nullable = false)
  @Setter(AccessLevel.NONE)
  private Integer maxHealth;

  @Column(length = 10000)
  private String description;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "begin_section_key")
  @Setter(AccessLevel.NONE)
  private Section begin;

  @Column(nullable = false)
  @Setter(AccessLevel.NONE)
  private int chapters;

  @Column(nullable = false)
  @Setter(AccessLevel.NONE)
  private int endings;

  @ElementCollection
  @CollectionTable(schema = "book", name = "book_tags", joinColumns = @JoinColumn(name = "book_id"))
  @Column(name = "tag", nullable = false)
  @OrderColumn(name = "tag_order")
  private List<String> tags = new ArrayList<>();

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name = "book_id", nullable = false)
  @OrderColumn(name = "section_order")
  private List<Section> sections = new ArrayList<>();

  public Book(String id, String title, String author, Difficulty difficulty) {
    this(id, title, author, difficulty, 1);
  }

  public Book(String id, String title, String author, Difficulty difficulty, Integer maxHealth) {
    if (maxHealth != null && maxHealth < 1) {
      throw new IllegalArgumentException("Max health must be at least 1");
    }
    this.id = id;
    this.title = title;
    this.author = author;
    this.difficulty = difficulty;
    this.maxHealth = maxHealth;
  }

  public void maxHealth(Integer maxHealth) {
    if (maxHealth != null && maxHealth < 1) {
      throw new IllegalArgumentException("Max health must be at least 1");
    }
    this.maxHealth = maxHealth;
  }

  public void updateGraph(Section begin, int chapters, int endings) {
    this.begin = begin;
    this.chapters = chapters;
    this.endings = endings;
  }

  public void clearBegin() {
    begin = null;
  }
}
