package org.adventure.book.api.model.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record SectionOptionRequest(
    @NotBlank @Size(max = 10000) String description,
    @NotBlank @Size(max = 255) String gotoId,
    List<@NotNull @Valid SectionOptionConsequenceRequest> consequences) {

  @JsonSetter("consequence")
  public void rejectLegacyConsequence(Object value) {
    throw new IllegalArgumentException("Use the consequences array instead of consequence");
  }
}
