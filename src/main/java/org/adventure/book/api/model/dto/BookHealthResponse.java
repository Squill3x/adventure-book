package org.adventure.book.api.model.dto;

import java.math.BigInteger;

public record BookHealthResponse(BigInteger health, BigInteger maxHealth) {}
