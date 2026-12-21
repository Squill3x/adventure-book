package org.adventure.book.api.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(schema = "book", name = "consequence_types")
@Getter
public class ConsequenceTypeValue {
  @Id
  @Column(nullable = false)
  private String code;

  protected ConsequenceTypeValue() {}
}
