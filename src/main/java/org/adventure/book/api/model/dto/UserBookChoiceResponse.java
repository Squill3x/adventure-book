package org.adventure.book.api.model.dto;

import java.math.BigInteger;
import java.util.List;
import org.adventure.book.api.model.entity.UserBookChoice;

public record UserBookChoiceResponse(
    String bookId,
    String sectionId,
    Long optionId,
    long step,
    BigInteger health,
    List<SectionOptionConsequenceResponse> consequences,
    BookSectionResponse nextSection) {
  public static UserBookChoiceResponse from(UserBookChoice step) {
    return new UserBookChoiceResponse(
        step.book().id(),
        step.section().id(),
        step.option().id(),
        step.step(),
        step.health(),
        step.option().consequences().stream().map(SectionOptionConsequenceResponse::from).toList(),
        BookSectionResponse.from(step.nextSection()));
  }
}
