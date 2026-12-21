package org.adventure.book.api.model.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.adventure.book.api.model.dto.BookSectionRequest;

@Entity
@Table(
    schema = "book",
    name = "book_sections",
    uniqueConstraints = @UniqueConstraint(columnNames = {"book_id", "section_id"}))
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BookSection {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "section_key")
  private Long key;

  @Column(name = "section_id", nullable = false)
  private String id;

  private String title;

  @Column(nullable = false, length = 10000)
  private String text;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(
      name = "type",
      referencedColumnName = "code",
      nullable = false,
      foreignKey = @ForeignKey(name = "fk_book_sections_type"))
  private SectionTypeValue type;

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name = "section_key", nullable = false)
  @OrderColumn(name = "option_order")
  private List<SectionOption> options = new ArrayList<>();

  public BookSection(String id, String title, String text, SectionTypeValue type) {
    this.id = id;
    this.title = title;
    this.text = text;
    this.type = type;
  }

  public static BookSection from(
      BookSectionRequest request,
      SectionTypeValue type,
      Function<String, ConsequenceTypeValue> consequenceTypes) {
    BookSection section = new BookSection(request.id(), request.title(), request.text(), type);
    section.updateFrom(request, type, consequenceTypes);
    return section;
  }

  public void updateFrom(
      BookSectionRequest request,
      SectionTypeValue type,
      Function<String, ConsequenceTypeValue> consequenceTypes) {
    title = request.title();
    text = request.text();
    this.type = type;
    options.clear();
    if (request.options() != null) {
      request.options().stream()
          .map(option -> SectionOption.from(option, consequenceTypes))
          .forEach(options::add);
    }
  }
}
