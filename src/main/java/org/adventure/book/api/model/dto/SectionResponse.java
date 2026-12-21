package org.adventure.book.api.model.dto;

import java.util.List;
import org.adventure.book.api.model.entity.Section;

public record SectionResponse(
    String id, String title, String text, String type, List<OptionResponse> options) {
  public static SectionResponse from(Section section) {
    return new SectionResponse(
        section.id(),
        section.title(),
        section.text(),
        section.type().code(),
        section.options().stream().map(OptionResponse::from).toList());
  }
}
