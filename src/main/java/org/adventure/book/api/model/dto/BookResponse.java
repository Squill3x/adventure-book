package org.adventure.book.api.model.dto;

import java.util.List;
import org.adventure.book.api.model.entity.Book;
import org.adventure.book.api.model.entity.BookSection;
import org.adventure.book.api.model.entity.SectionOption;
import org.adventure.book.api.model.entity.SectionOptionConsequence;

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
        book.title(),
        book.title(),
        book.author(),
        book.difficulty().code(),
        BookSectionResponse.from(begin),
        chapters,
        endings,
        book.description(),
        List.copyOf(book.tags()));
  }

  public record BookSectionResponse(
      String id, String title, String text, String type, List<SectionOptionResponse> options) {
    public static BookSectionResponse from(BookSection section) {
      return new BookSectionResponse(
          section.id(),
          section.title(),
          section.text(),
          section.type().code(),
          section.options().stream().map(SectionOptionResponse::from).toList());
    }
  }

  public record SectionOptionResponse(
      Long id,
      String description,
      String gotoId,
      List<SectionOptionConsequenceResponse> consequences) {
    public static SectionOptionResponse from(SectionOption option) {
      return new SectionOptionResponse(
          option.id(),
          option.description(),
          option.gotoId(),
          option.consequences().stream().map(SectionOptionConsequenceResponse::from).toList());
    }
  }

  public record SectionOptionConsequenceResponse(Long id, String type, String value, String text) {
    public static SectionOptionConsequenceResponse from(SectionOptionConsequence consequence) {
      return new SectionOptionConsequenceResponse(
          consequence.id(), consequence.type().code(), consequence.value(), consequence.text());
    }
  }
}
