package org.adventure.book.api.model.dto;

import java.util.List;
import org.adventure.book.api.model.entity.Book;
import org.adventure.book.api.model.entity.SectionType;

public record BookSummaryResponse(
    String id,
    String title,
    String author,
    String difficulty,
    String description,
    int chapters,
    int endings,
    List<String> tags,
    String sectionType,
    int health) {

  public static BookSummaryResponse from(Book book, SectionType sectionType, int health) {
    return new BookSummaryResponse(
        book.id(),
        book.title(),
        book.author(),
        book.difficulty().name(),
        book.description(),
        book.chapters(),
        book.endings(),
        List.copyOf(book.tags()),
        sectionType.name(),
        health);
  }
}
