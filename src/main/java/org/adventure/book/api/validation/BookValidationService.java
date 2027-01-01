package org.adventure.book.api.validation;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.adventure.book.api.model.entity.Book;
import org.adventure.book.api.model.entity.ConsequenceType;
import org.adventure.book.api.model.entity.Difficulty;
import org.adventure.book.api.model.entity.Option;
import org.adventure.book.api.model.entity.Section;
import org.adventure.book.api.model.entity.SectionType;
import org.adventure.book.api.repository.BookRepository;
import org.adventure.book.api.repository.UserBookSectionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookValidationService {
  private final BookRepository books;
  private final UserBookSectionRepository userSections;

  public BookValidationService(BookRepository books, UserBookSectionRepository userSections) {
    this.books = books;
    this.userSections = userSections;
  }

  public record Statistics(Section begin, int chapters, int endings) {}

  public void validateNewId(String id) {
    if (books.existsById(id)) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Book id already exists");
    }
  }

  public void validateNewTitle(String title) {
    if (books.existsByTitle(title)) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Book title already exists");
    }
  }

  public void validateSectionId(String id, String requestId) {
    if (!id.equals(requestId)) {
      throw invalid("Section id cannot be changed");
    }
  }

  public void validateBookCanBeDeleted(Book book) {
    if (userSections.existsByBookId(book.id())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Book has user progress");
    }
  }

  public void validateSectionCanBeDeleted(Section section) {
    if (userSections.existsBySectionKey(section.key())) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "Section is referenced by user progress");
    }
  }

  public Difficulty validateDifficulty(String code) {
    return requireValue(Difficulty.class, code, "difficulty");
  }

  public SectionType validateSectionType(String code) {
    return requireValue(SectionType.class, code, "section type");
  }

  public ConsequenceType validateConsequenceType(String code) {
    return requireValue(ConsequenceType.class, code, "consequence type");
  }

  public int validateMaxHealth(Integer maxHealth) {
    if (maxHealth == null || maxHealth < 1) {
      throw invalid("Max health must be at least 1");
    }
    return maxHealth;
  }

  public Statistics validate(Book book) {
    Map<String, Section> sections = new HashMap<>();
    Section begin = null;

    for (Section section : book.sections()) {
      if (sections.putIfAbsent(section.id(), section) != null) {
        throw invalid("Duplicate section id: " + section.id());
      }

      if (section.type() == SectionType.BEGIN) {
        if (begin != null) {
          throw invalid("A book must have exactly one BEGIN section");
        }
        begin = section;
      }

      if (section.type() == SectionType.END && !section.options().isEmpty()) {
        throw invalid("END sections cannot have options");
      }
    }

    if (begin == null) {
      throw invalid("A book must have exactly one BEGIN section");
    }

    Set<String> visited = new HashSet<>();
    Deque<Section> stack = new ArrayDeque<>();
    stack.push(begin);
    visited.add(begin.id());
    int endings = 0;
    while (!stack.isEmpty()) {
      Section section = stack.pop();
      if (section.type() == SectionType.END) {
        endings++;
      } else if (section.options().isEmpty()) {
        throw invalid("Reachable section " + section.id() + " must have an option");
      }

      for (Option option : section.options()) {
        Section target = sections.get(option.gotoId());

        if (target == null) {
          throw invalid("Section " + section.id() + " points to a missing section");
        }

        if (visited.add(target.id())) {
          stack.push(target);
        }
      }
    }

    if (endings == 0) {
      throw invalid("A book must have a reachable END section");
    }
    return new Statistics(begin, visited.size(), endings);
  }

  private <T extends Enum<T>> T requireValue(Class<T> enumType, String code, String description) {
    if (code == null || code.isBlank() || code.length() > 255) {
      throw invalid("Invalid " + description);
    }

    try {
      return Enum.valueOf(enumType, code);
    } catch (IllegalArgumentException ex) {
      throw invalid("Invalid " + description + ": " + code);
    }
  }

  private static ResponseStatusException invalid(String message) {
    return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
  }
}
