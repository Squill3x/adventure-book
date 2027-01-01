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
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.adventure.book.api.model.dto.BookCreateRequest;
import org.adventure.book.api.model.dto.BookResponse;
import org.adventure.book.api.model.dto.BookSummaryResponse;
import org.adventure.book.api.model.dto.BookUpdateRequest;
import org.adventure.book.api.model.dto.SectionRequest;
import org.adventure.book.api.model.entity.Book;
import org.adventure.book.api.model.entity.Difficulty;
import org.adventure.book.api.model.entity.Section;
import org.adventure.book.api.model.entity.SectionType;
import org.adventure.book.api.model.entity.UserBookSection;
import org.adventure.book.api.model.view.BookProgressSummary;
import org.adventure.book.api.repository.BookRepository;
import org.adventure.book.api.repository.UserBookSectionRepository;
import org.adventure.book.api.validation.BookValidationService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookService {
  private final BookRepository books;
  private final UserBookSectionRepository userSections;
  private final BookValidationService validation;
  private final EntityManager entityManager;

  // private final BigInteger initialHealth;

  public BookService(
      BookRepository books,
      UserBookSectionRepository userSections,
      BookValidationService validation,
      EntityManager entityManager) {
    // @Value("${app.book.initial-health}") BigInteger initialHealth) {
    this.books = books;
    this.userSections = userSections;
    this.validation = validation;
    this.entityManager = entityManager;
    // this.initialHealth = initialHealth;
  }

  @Transactional(readOnly = true)
  public List<BookSummaryResponse> findAll(
      String query, List<Difficulty> difficulties, List<String> tags) {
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
            predicates.add(root.get("difficulty").in(difficulties));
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

    List<Book> found = books.findAll(filters);
    if (found.isEmpty()) {
      return List.of();
    }

    String username = SecurityContextHolder.getContext().getAuthentication().getName();
    List<String> bookIds = found.stream().map(Book::id).toList();

    record TypeAndHealth(SectionType sectionType, Integer health) {}
    Map<String, TypeAndHealth> currentTypes =
        userSections.findProgress(username, bookIds).stream()
            .collect(
                Collectors.toMap(
                    BookProgressSummary::bookId,
                    p -> new TypeAndHealth(p.sectionType(), p.health())));

    return found.stream()
        .map(book ->
            BookSummaryResponse.from(
                book,
                currentTypes
                    .getOrDefault(book.id(), new TypeAndHealth(SectionType.BEGIN, book.maxHealth()))
                    .sectionType(),
                currentTypes
                    .getOrDefault(book.id(), new TypeAndHealth(SectionType.BEGIN, book.maxHealth()))
                    .health()
                    .intValue()))
        .toList();

    // Map<String, Section> currentSections =
    // userSections.findByUserUsernameAndBookIdIn(username, bookIds).stream()
    // .collect(Collectors.toMap(progress -> progress.book().id(),
    // UserBookSection::section));

    // return found.stream()
    // .map(book -> response(book,
    // Optional.ofNullable(currentSections.get(book.id()))))
    // .toList();
  }

  @Transactional(readOnly = true)
  public BookResponse findById(String id) {
    Book book = find(id);
    String username = SecurityContextHolder.getContext().getAuthentication().getName();
    Optional<Section> current =
        userSections.findByUserUsernameAndBookId(username, id).map(UserBookSection::section);
    return response(book, current);
  }

  @Transactional(readOnly = true)
  public List<String> findAllTags() {
    return books.findAllTags();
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
            validation.validateDifficulty(request.difficulty()),
            validation.validateMaxHealth(request.maxHealth()));
    book.description(request.description());

    if (request.tags() != null) {
      book.tags().addAll(request.tags());
    }

    request.sections().stream()
        .map(section ->
            Section.from(
                section,
                validation.validateSectionType(section.type()),
                validation::validateConsequenceType))
        .forEach(book.sections()::add);

    BookValidationService.Statistics graph = validation.validate(book);

    entityManager.persist(book);
    books.flush();
    book.updateGraph(graph.begin(), graph.chapters(), graph.endings());
    books.flush();

    return response(book);
  }

  @PreAuthorize("hasRole('ADMIN')")
  @Transactional
  public BookResponse update(String id, BookUpdateRequest request) {
    Book book = findForUpdate(id);

    if (request.sections() != null) {
      Set<String> replacementIds =
          request.sections().stream().map(SectionRequest::id).collect(Collectors.toSet());

      for (Section section : book.sections()) {
        if (!replacementIds.contains(section.id())) {
          validation.validateSectionCanBeDeleted(section);
        }
      }
      if (!replacementIds.contains(book.begin().id())) {
        book.clearBegin();
        books.flush();
      }
    }

    book.author(request.author());
    book.difficulty(validation.validateDifficulty(request.difficulty()));
    book.maxHealth(validation.validateMaxHealth(request.maxHealth()));
    book.description(request.description());
    book.tags().clear();

    if (request.tags() != null) {
      book.tags().addAll(request.tags());
    }

    if (request.sections() != null) {
      Map<String, Section> existing = new HashMap<>();
      book.sections().forEach(section -> existing.put(section.id(), section));

      List<Section> replacement = new ArrayList<>();
      for (SectionRequest sectionRequest : request.sections()) {
        Section section = existing.get(sectionRequest.id());

        if (section == null) {
          section =
              Section.from(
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

    if (request.sections() != null) {
      BookValidationService.Statistics graph = validation.validate(book);
      books.flush();
      book.updateGraph(graph.begin(), graph.chapters(), graph.endings());
    }
    books.flush();

    return response(book);
  }

  @PreAuthorize("hasRole('ADMIN')")
  @Transactional
  public void delete(String id) {
    Book book = findForUpdate(id);
    validation.validateBookCanBeDeleted(book);
    book.clearBegin();
    books.flush();
    books.delete(book);
  }

  private BookResponse response(Book book) {
    return response(book, Optional.empty());
  }

  private BookResponse response(Book book, Optional<Section> current) {
    return BookResponse.from(book, current.orElseGet(book::begin));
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
