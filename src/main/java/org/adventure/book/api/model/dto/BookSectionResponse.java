package org.adventure.book.api.model.dto;

import java.util.List;
import org.adventure.book.api.model.entity.BookSection;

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
