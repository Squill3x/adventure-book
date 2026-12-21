package org.adventure.book.api.model.dto;

import org.adventure.book.api.model.entity.Consequence;

public record ConsequenceResponse(Long id, String type, String value, String text) {
  public static ConsequenceResponse from(Consequence consequence) {
    return new ConsequenceResponse(
        consequence.id(), consequence.type().name(), consequence.value(), consequence.text());
  }
}
