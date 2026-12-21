package org.adventure.book.api.model.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.adventure.book.api.model.dto.SectionOptionRequest;

@Entity
@Table(schema = "book", name = "section_options")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SectionOption {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 10000)
  private String description;

  @Column(nullable = false)
  private String gotoId;

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  @JoinColumn(name = "option_id", nullable = false)
  @OrderColumn(name = "consequence_order")
  private List<SectionOptionConsequence> consequences = new ArrayList<>();

  public SectionOption(
      String description, String gotoId, List<SectionOptionConsequence> consequences) {
    this.description = description;
    this.gotoId = gotoId;
    this.consequences.addAll(consequences);
  }

  public static SectionOption from(
      SectionOptionRequest request, Function<String, ConsequenceTypeValue> consequenceTypes) {
    return new SectionOption(
        request.description(),
        request.gotoId(),
        request.consequences() == null
            ? List.of()
            : request.consequences().stream()
                .map(consequence -> SectionOptionConsequence.from(consequence, consequenceTypes))
                .toList());
  }
}
