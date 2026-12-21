package org.adventure.book.api.model.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record BookCreateRequest(
    @NotBlank @Size(max = 255) String id,
    @NotBlank @Size(max = 255) String title,
    @NotBlank @Size(max = 255) String author,
    @NotBlank @Size(max = 255) String difficulty,
    @Size(max = 10000) String description,
    List<@NotBlank @Size(max = 255) String> tags,
    @NotEmpty List<@NotNull @Valid BookSectionRequest> sections) {}
