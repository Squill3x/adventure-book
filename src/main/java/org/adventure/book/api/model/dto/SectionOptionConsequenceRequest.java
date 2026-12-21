package org.adventure.book.api.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SectionOptionConsequenceRequest(
    @NotBlank @Size(max = 255) String type,
    @NotBlank @Size(max = 255) String value,
    @NotBlank @Size(max = 10000) String text) {}
