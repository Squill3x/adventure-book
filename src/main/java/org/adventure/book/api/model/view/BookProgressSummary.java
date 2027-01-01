package org.adventure.book.api.model.view;

import org.adventure.book.api.model.entity.SectionType;

public record BookProgressSummary(String bookId, SectionType sectionType, Integer health) {}
