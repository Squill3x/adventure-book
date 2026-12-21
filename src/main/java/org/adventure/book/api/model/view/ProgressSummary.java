package org.adventure.book.api.model.view;

import org.adventure.book.api.model.entity.SectionType;

public record ProgressSummary(String bookId, SectionType sectionType) {}
