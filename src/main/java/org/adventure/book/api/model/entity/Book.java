package org.adventure.book.api.model.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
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

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(
      name = "difficulty",
      referencedColumnName = "code",
      nullable = false,
      foreignKey = @ForeignKey(name = "fk_books_difficulty"))
  private DifficultyValue difficulty;

  @Column(length = 10000)
  private String description;

  @ElementCollection
  @CollectionTable(schema = "book", name = "book_tags", joinColumns = @JoinColumn(name = "book_id"))
  @Column(name = "tag", nullable = false)
  @OrderColumn(name = "tag_order")
  private List<String> tags = new ArrayList<>();

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name = "book_id", nullable = false)
  @OrderColumn(name = "section_order")
  private List<BookSection> sections = new ArrayList<>();

  public Book(String id, String title, String author, DifficultyValue difficulty) {
    this.id = id;
    this.title = title;
    this.author = author;
    this.difficulty = difficulty;
  }
}
