package org.adventure.book.api.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

public record UserBookSectionRequest(@NotNull Long optionId) {
  @JsonIgnore
  @AssertTrue(message = "optionId must be positive or -1 to restart") public boolean isOptionIdValid() {
    return optionId == null || optionId == -1 || optionId > 0;
  }
}
