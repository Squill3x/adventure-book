package org.adventure.book.api.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.function.Function;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.adventure.book.api.model.dto.ConsequenceRequest;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(schema = "book", name = "section_option_consequences")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Consequence {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  @JdbcTypeCode(SqlTypes.VARCHAR)
  @Column(nullable = false)
  private ConsequenceTypeValue type;

  @Column(name = "effect_value", nullable = false)
  private String value;

  @Column(nullable = false, length = 10000)
  private String text;

  public Consequence(ConsequenceTypeValue type, String value, String text) {
    this.type = type;
    this.value = value;
    this.text = text;
  }

  public static Consequence from(
      ConsequenceRequest request, Function<String, ConsequenceTypeValue> consequenceTypes) {
    return new Consequence(consequenceTypes.apply(request.type()), request.value(), request.text());
  }
}
