package org.adventure.book.api.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(schema = "book", name = "section_types")
@Getter
public class SectionTypeValue {
  public static final String BEGIN = "BEGIN";
  public static final String END = "END";

  @Id
  @Column(nullable = false)
  private String code;

  protected SectionTypeValue() {}
}
