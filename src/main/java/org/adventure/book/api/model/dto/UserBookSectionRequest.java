package org.adventure.book.api.model.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UserBookSectionRequest(@NotNull @Positive Long optionId) {}
