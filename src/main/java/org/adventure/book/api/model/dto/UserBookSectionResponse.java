package org.adventure.book.api.model.dto;

import java.math.BigInteger;
import java.util.List;
import org.adventure.book.api.model.entity.SectionOption;
import org.adventure.book.api.model.entity.UserBookSection;

public record UserBookSectionResponse(
    String bookId,
    BigInteger health,
    List<SectionOptionConsequenceResponse> consequences,
    BookSectionResponse section) {
  public static UserBookSectionResponse from(UserBookSection progress, SectionOption option) {
    return new UserBookSectionResponse(
        progress.book().id(),
        progress.health(),
        option.consequences().stream().map(SectionOptionConsequenceResponse::from).toList(),
        BookSectionResponse.from(progress.section()));
  }
}
