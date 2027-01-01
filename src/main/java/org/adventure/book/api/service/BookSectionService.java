package org.adventure.book.api.service;

import java.util.List;
import org.adventure.book.api.model.dto.SectionRequest;
import org.adventure.book.api.model.dto.SectionResponse;
import org.adventure.book.api.model.entity.Book;
import org.adventure.book.api.model.entity.Section;
import org.adventure.book.api.repository.BookRepository;
import org.adventure.book.api.repository.BookSectionRepository;
import org.adventure.book.api.validation.BookValidationService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookSectionService {
  private final BookRepository books;
  private final BookSectionRepository sections;
  private final BookValidationService validation;

  public BookSectionService(
      BookRepository books, BookSectionRepository sections, BookValidationService validation) {
    this.books = books;
    this.sections = sections;
    this.validation = validation;
  }

  @Transactional(readOnly = true)
  public List<SectionResponse> findAll(String bookId) {
    return find(bookId).sections().stream().map(SectionResponse::from).toList();
  }

  @Transactional(readOnly = true)
  public SectionResponse findById(String bookId, String id) {
    return SectionResponse.from(section(find(bookId), id));
  }

  @PreAuthorize("hasRole('ADMIN')")
  @Transactional
  public SectionResponse create(String bookId, SectionRequest request) {
    Book book = findForUpdate(bookId);
    Section section =
        Section.from(
            request,
            validation.validateSectionType(request.type()),
            validation::validateConsequenceType);
    book.sections().add(section);
    BookValidationService.Statistics graph = validation.validate(book);
    books.flush();
    book.updateGraph(graph.begin(), graph.chapters(), graph.endings());
    books.flush();
    return SectionResponse.from(section);
  }

  @PreAuthorize("hasRole('ADMIN')")
  @Transactional
  public SectionResponse update(String bookId, String id, SectionRequest request) {
    validation.validateSectionId(id, request.id());
    Book book = findForUpdate(bookId);
    Section section = section(book, id);
    section.updateFrom(
        request,
        validation.validateSectionType(request.type()),
        validation::validateConsequenceType);
    BookValidationService.Statistics graph = validation.validate(book);
    books.flush();
    book.updateGraph(graph.begin(), graph.chapters(), graph.endings());
    books.flush();
    return SectionResponse.from(section);
  }

  @PreAuthorize("hasRole('ADMIN')")
  @Transactional
  public void delete(String bookId, String id) {
    Book book = findForUpdate(bookId);
    Section section = section(book, id);
    validation.validateSectionCanBeDeleted(section);
    if (section.key().equals(book.begin().key())) {
      book.clearBegin();
      books.flush();
    }
    book.sections().remove(section);
    BookValidationService.Statistics graph = validation.validate(book);
    books.flush();
    book.updateGraph(graph.begin(), graph.chapters(), graph.endings());
    books.flush();
  }

  private Book find(String bookId) {
    return books
        .findById(bookId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
  }

  private Book findForUpdate(String bookId) {
    return books
        .findForUpdate(bookId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
  }

  private Section section(Book book, String id) {
    return book.sections().stream()
        .filter(section -> section.id().equals(id))
        .findFirst()
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Section not found"));
  }
}
