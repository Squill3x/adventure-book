package org.adventure.book.api.model.view;

import java.math.BigInteger;
import org.adventure.book.api.model.entity.SectionType;

public record BookProgressSummary(String bookId, SectionType sectionType, BigInteger health) {}
