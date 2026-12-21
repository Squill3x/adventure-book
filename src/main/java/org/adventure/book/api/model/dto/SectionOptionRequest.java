package org.adventure.book.api.model.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record SectionOptionRequest(
    @NotBlank @Size(max = 10000) String description,
    @NotBlank @Size(max = 255) String gotoId,
    List<@NotNull @Valid SectionOptionConsequenceRequest> consequences) {

  @JsonCreator
  public static SectionOptionRequest fromJson(
      @JsonProperty("description") String description,
      @JsonProperty("gotoId") String gotoId,
      @JsonProperty("consequences") List<SectionOptionConsequenceRequest> consequences,
      @JsonProperty("consequence") SectionOptionConsequenceRequest consequence) {
    if (consequence != null && consequences != null) {
      throw new IllegalArgumentException("Use either consequence or consequences, not both");
    }
    return new SectionOptionRequest(
        description, gotoId, consequence == null ? consequences : List.of(consequence));
  }
}
