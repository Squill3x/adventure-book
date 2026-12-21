package org.adventure.book.api.validation;

import jakarta.persistence.EntityManager;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.adventure.book.api.model.entity.Book;
import org.adventure.book.api.model.entity.BookSection;
import org.adventure.book.api.model.entity.ConsequenceTypeValue;
import org.adventure.book.api.model.entity.DifficultyValue;
import org.adventure.book.api.model.entity.SectionOption;
import org.adventure.book.api.model.entity.SectionTypeValue;
import org.adventure.book.api.repository.BookRepository;
import org.adventure.book.api.repository.UserBookChoiceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookValidationService {
  private final BookRepository books;
  private final UserBookChoiceRepository healthHistory;
  private final EntityManager entityManager;

  public BookValidationService(
      BookRepository books, UserBookChoiceRepository healthHistory, EntityManager entityManager) {
    this.books = books;
    this.healthHistory = healthHistory;
    this.entityManager = entityManager;
  }

  public record Statistics(BookSection begin, int chapters, int endings) {}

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
    if (healthHistory.existsByBookId(book.id())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Book has choice history");
    }
  }

  public void validateSectionOptionsCanBeReplaced(BookSection section) {
    if (healthHistory.existsBySectionKey(section.key())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Section has choice history");
    }
  }

  public void validateSectionCanBeDeleted(BookSection section) {
    if (healthHistory.existsBySectionKey(section.key())
        || healthHistory.existsByNextSectionKey(section.key())) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "Section is referenced by choice history");
    }
  }

  public DifficultyValue validateDifficulty(String code) {
    return requireLookup(DifficultyValue.class, code, "difficulty");
  }

  public SectionTypeValue validateSectionType(String code) {
    return requireLookup(SectionTypeValue.class, code, "section type");
  }

  public ConsequenceTypeValue validateConsequenceType(String code) {
    return requireLookup(ConsequenceTypeValue.class, code, "consequence type");
  }

  public Statistics validate(Book book) {
    Map<String, BookSection> sections = new HashMap<>();
    BookSection begin = null;

    for (BookSection section : book.sections()) {
      if (sections.putIfAbsent(section.id(), section) != null) {
        throw invalid("Duplicate section id: " + section.id());
      }

      if (SectionTypeValue.BEGIN.equals(section.type().code())) {
        if (begin != null) {
          throw invalid("A book must have exactly one BEGIN section");
        }
        begin = section;
      }

      if (SectionTypeValue.END.equals(section.type().code()) && !section.options().isEmpty()) {
        throw invalid("END sections cannot have options");
      }
    }

    if (begin == null) {
      throw invalid("A book must have exactly one BEGIN section");
    }

    Set<String> visited = new HashSet<>();
    Deque<BookSection> stack = new ArrayDeque<>();
    stack.push(begin);
    visited.add(begin.id());
    int endings = 0;
    while (!stack.isEmpty()) {
      BookSection section = stack.pop();
      if (SectionTypeValue.END.equals(section.type().code())) {
        endings++;
      } else if (section.options().isEmpty()) {
        throw invalid("Reachable section " + section.id() + " must have an option");
      }

      for (SectionOption option : section.options()) {
        BookSection target = sections.get(option.gotoId());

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

  private <T> T requireLookup(Class<T> entityType, String code, String description) {
    if (code == null || code.isBlank() || code.length() > 255) {
      throw invalid("Invalid " + description);
    }

    T value = entityManager.find(entityType, code);
    if (value == null) {
      throw invalid("Invalid " + description + ": " + code);
    }

    return value;
  }

  private static ResponseStatusException invalid(String message) {
    return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
  }
}
