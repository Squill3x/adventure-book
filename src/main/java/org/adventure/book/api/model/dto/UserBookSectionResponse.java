package org.adventure.book.api.model.dto;

import java.math.BigInteger;
import java.util.List;
import org.adventure.book.api.model.entity.Option;
import org.adventure.book.api.model.entity.UserBookSection;

public record UserBookSectionResponse(
    String bookId,
    BigInteger health,
    List<ConsequenceResponse> consequences,
    SectionResponse section) {
  public static UserBookSectionResponse from(UserBookSection progress) {
    return new UserBookSectionResponse(
        progress.book().id(),
        progress.health(),
        List.of(),
        SectionResponse.from(progress.section()));
  }

  public static UserBookSectionResponse from(UserBookSection progress, Option option) {
    return new UserBookSectionResponse(
        progress.book().id(),
        progress.health(),
        option.consequences().stream().map(ConsequenceResponse::from).toList(),
        SectionResponse.from(progress.section()));
  }
}
