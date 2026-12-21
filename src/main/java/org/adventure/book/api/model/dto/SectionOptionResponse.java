package org.adventure.book.api.model.dto;

import java.util.List;
import org.adventure.book.api.model.entity.SectionOption;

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
