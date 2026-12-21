package org.adventure.book.api.model.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record OptionRequest(
    @NotBlank @Size(max = 10000) String description,
    @NotBlank @Size(max = 255) String gotoId,
    List<@NotNull @Valid ConsequenceRequest> consequences) {

  @JsonCreator
  public static OptionRequest fromJson(
      @JsonProperty("description") String description,
      @JsonProperty("gotoId") String gotoId,
      @JsonProperty("consequences") List<ConsequenceRequest> consequences,
      @JsonProperty("consequence") ConsequenceRequest consequence) {
    if (consequence != null && consequences != null) {
      throw new IllegalArgumentException("Use either consequence or consequences, not both");
    }
    return new OptionRequest(
        description, gotoId, consequence == null ? consequences : List.of(consequence));
  }
}
