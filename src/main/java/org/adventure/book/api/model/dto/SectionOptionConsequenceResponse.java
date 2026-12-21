package org.adventure.book.api.model.dto;

import org.adventure.book.api.model.entity.SectionOptionConsequence;

public record SectionOptionConsequenceResponse(Long id, String type, String value, String text) {
  public static SectionOptionConsequenceResponse from(SectionOptionConsequence consequence) {
    return new SectionOptionConsequenceResponse(
        consequence.id(), consequence.type().code(), consequence.value(), consequence.text());
  }
}
