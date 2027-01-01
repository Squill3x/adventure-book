package org.adventure.book.api.model.dto;

import java.util.List;
import org.adventure.book.api.model.entity.Book;
import org.adventure.book.api.model.entity.Section;

public record BookResponse(
    String id,
    String title,
    String author,
    String difficulty,
    int maxHealth,
    SectionResponse begin,
    int chapters,
    int endings,
    String description,
    List<String> tags) {

  public static BookResponse from(Book book, Section begin) {
    return new BookResponse(
        book.id(),
        book.title(),
        book.author(),
        book.difficulty().name(),
        book.maxHealth(),
        SectionResponse.from(begin),
        book.chapters(),
        book.endings(),
        book.description(),
        List.copyOf(book.tags()));
  }
}
