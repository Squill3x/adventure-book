package org.adventure.book.api.model.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record BookSectionRequest(
    @NotBlank @Size(max = 255) String id,
    @Size(max = 255) String title,
    @NotBlank @Size(max = 10000) String text,
    @NotBlank @Size(max = 255) String type,
    List<@NotNull @Valid SectionOptionRequest> options) {}
