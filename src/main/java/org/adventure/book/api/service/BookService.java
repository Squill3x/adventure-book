package org.adventure.book.api.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.adventure.book.api.model.dto.BookCreateRequest;
import org.adventure.book.api.model.dto.BookResponse;
import org.adventure.book.api.model.dto.BookSectionRequest;
import org.adventure.book.api.model.dto.UpdateBookRequest;
import org.adventure.book.api.model.entity.Book;
import org.adventure.book.api.model.entity.BookSection;
import org.adventure.book.api.repository.BookRepository;
import org.adventure.book.api.validation.BookValidationService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookService {
  private final BookRepository books;
  private final BookValidationService validation;
  private final EntityManager entityManager;

  public BookService(
      BookRepository books, BookValidationService validation, EntityManager entityManager) {
    this.books = books;
    this.validation = validation;
    this.entityManager = entityManager;
  }

  @Transactional(readOnly = true)
  public List<BookResponse> findAll(String query, List<String> difficulties, List<String> tags) {
    if (difficulties != null) {
      difficulties.forEach(validation::validateDifficulty);
    }

    String text = query == null ? "" : query.strip().toLowerCase(); // Locale.ROOT
    List<String> normalizedTags =
        tags == null
            ? List.of()
            : tags.stream()
                .flatMap(value -> Arrays.stream(value.split(",")))
                .map(String::strip)
                .filter(value -> !value.isEmpty())
                .map(value -> value.toLowerCase(Locale.ROOT))
                .distinct()
                .toList();

    Specification<Book> filters =
        (root, criteria, builder) -> {
          List<Predicate> predicates = new ArrayList<>();
          if (!text.isEmpty()) {
            String pattern =
                "%" + text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
            predicates.add(
                builder.or(
                    builder.like(builder.lower(root.get("title")), pattern, '\\'),
                    builder.like(builder.lower(root.get("author")), pattern, '\\'),
                    builder.like(builder.lower(root.get("description")), pattern, '\\')));
          }

          if (difficulties != null && !difficulties.isEmpty()) {
            predicates.add(root.get("difficulty").get("code").in(difficulties));
          }

          for (String tag : normalizedTags) {
            Subquery<Integer> subquery = criteria.subquery(Integer.class);
            Root<Book> taggedBook = subquery.from(Book.class);
            Join<Book, String> bookTag = taggedBook.join("tags");
            subquery
                .select(builder.literal(1))
                .where(
                    builder.equal(taggedBook.get("id"), root.get("id")),
                    builder.equal(builder.lower(bookTag), tag));
            predicates.add(builder.exists(subquery));
          }

          return builder.and(predicates.toArray(Predicate[]::new));
        };

    return books.findAll(filters).stream().map(this::response).toList();
  }

  @Transactional(readOnly = true)
  public BookResponse findById(String id) {
    return response(find(id));
  }

  @PreAuthorize("hasRole('ADMIN')")
  @Transactional
  public BookResponse create(BookCreateRequest request) {
    validation.validateNewId(request.id());
    validation.validateNewTitle(request.title());

    Book book =
        new Book(
            request.id(),
            request.title(),
            request.author(),
            validation.validateDifficulty(request.difficulty()));
    book.description(request.description());

    if (request.tags() != null) {
      book.tags().addAll(request.tags());
    }

    request.sections().stream()
        .map(section ->
            BookSection.from(
                section,
                validation.validateSectionType(section.type()),
                validation::validateConsequenceType))
        .forEach(book.sections()::add);

    validation.validate(book);

    entityManager.persist(book);
    books.flush();
    return response(book);
  }

  @PreAuthorize("hasRole('ADMIN')")
  @Transactional
  public BookResponse update(String id, UpdateBookRequest request) {
    Book book = findForUpdate(id);

    if (request.sections() != null) {
      Set<String> replacementIds =
          request.sections().stream().map(BookSectionRequest::id).collect(Collectors.toSet());

      for (BookSection section : book.sections()) {
        if (replacementIds.contains(section.id())) {
          validation.validateSectionOptionsCanBeReplaced(section);
        } else {
          validation.validateSectionCanBeDeleted(section);
        }
      }
    }

    book.author(request.author());
    book.difficulty(validation.validateDifficulty(request.difficulty()));
    book.description(request.description());
    book.tags().clear();

    if (request.tags() != null) {
      book.tags().addAll(request.tags());
    }

    if (request.sections() != null) {
      Map<String, BookSection> existing = new HashMap<>();
      book.sections().forEach(section -> existing.put(section.id(), section));

      List<BookSection> replacement = new ArrayList<>();
      for (BookSectionRequest sectionRequest : request.sections()) {
        BookSection section = existing.get(sectionRequest.id());

        if (section == null) {
          section =
              BookSection.from(
                  sectionRequest,
                  validation.validateSectionType(sectionRequest.type()),
                  validation::validateConsequenceType);
        } else {
          section.updateFrom(
              sectionRequest,
              validation.validateSectionType(sectionRequest.type()),
              validation::validateConsequenceType);
        }

        replacement.add(section);
      }

      book.sections().clear();
      book.sections().addAll(replacement);
    }

    validation.validate(book);
    books.flush();
    return response(book);
  }

  @PreAuthorize("hasRole('ADMIN')")
  @Transactional
  public void delete(String id) {
    Book book = findForUpdate(id);
    validation.validateBookCanBeDeleted(book);
    books.delete(book);
  }

  private BookResponse response(Book book) {
    BookValidationService.Statistics graph = validation.validate(book);
    return BookResponse.from(book, graph.begin(), graph.chapters(), graph.endings());
  }

  private Book find(String id) {
    return books
        .findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
  }

  private Book findForUpdate(String id) {
    return books
        .findForUpdate(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
  }
}
