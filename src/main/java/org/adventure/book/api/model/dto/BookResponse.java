package org.adventure.book.api.model.dto;

import java.util.List;
import org.adventure.book.api.model.entity.Book;
import org.adventure.book.api.model.entity.BookSection;

public record BookResponse(
    String id,
    String title,
    String author,
    String difficulty,
    BookSectionResponse begin,
    int chapters,
    int endings,
    String description,
    List<String> tags) {

  public static BookResponse from(Book book, BookSection begin, int chapters, int endings) {
    return new BookResponse(
        book.id(),
        book.title(),
        book.author(),
        book.difficulty().code(),
        BookSectionResponse.from(begin),
        chapters,
        endings,
        book.description(),
        List.copyOf(book.tags()));
  }
}
