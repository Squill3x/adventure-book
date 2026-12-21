package org.adventure.book.api.model.dto;

import java.util.List;
import org.adventure.book.api.model.entity.Option;

public record OptionResponse(
    Long id, String description, String gotoId, List<ConsequenceResponse> consequences) {
  public static OptionResponse from(Option option) {
    return new OptionResponse(
        option.id(),
        option.description(),
        option.gotoId(),
        option.consequences().stream().map(ConsequenceResponse::from).toList());
  }
}
