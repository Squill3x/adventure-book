package org.adventure.book.api.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.function.Function;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.adventure.book.api.model.dto.SectionOptionConsequenceRequest;

@Entity
@Table(schema = "book", name = "section_option_consequences")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SectionOptionConsequence {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(
      name = "type",
      referencedColumnName = "code",
      nullable = false,
      foreignKey = @ForeignKey(name = "fk_section_option_consequences_type"))
  private ConsequenceTypeValue type;

  @Column(name = "effect_value", nullable = false)
  private String value;

  @Column(nullable = false, length = 10000)
  private String text;

  public SectionOptionConsequence(ConsequenceTypeValue type, String value, String text) {
    this.type = type;
    this.value = value;
    this.text = text;
  }

  public static SectionOptionConsequence from(
      SectionOptionConsequenceRequest request,
      Function<String, ConsequenceTypeValue> consequenceTypes) {
    return new SectionOptionConsequence(
        consequenceTypes.apply(request.type()), request.value(), request.text());
  }
}
