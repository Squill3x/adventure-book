package org.adventure.book.api.service;

import java.util.List;
import org.adventure.book.api.model.dto.BookSectionRequest;
import org.adventure.book.api.model.dto.BookSectionResponse;
import org.adventure.book.api.model.entity.Book;
import org.adventure.book.api.model.entity.BookSection;
import org.adventure.book.api.repository.BookRepository;
import org.adventure.book.api.validation.BookValidationService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookSectionService {
  private final BookRepository books;
  private final BookValidationService validation;

  public BookSectionService(BookRepository books, BookValidationService validation) {
    this.books = books;
    this.validation = validation;
  }

  @Transactional(readOnly = true)
  public List<BookSectionResponse> findAll(String bookId) {
    return find(bookId).sections().stream().map(BookSectionResponse::from).toList();
  }

  @Transactional(readOnly = true)
  public BookSectionResponse findById(String bookId, String id) {
    return BookSectionResponse.from(section(find(bookId), id));
  }

  @PreAuthorize("hasRole('ADMIN')")
  @Transactional
  public BookSectionResponse create(String bookId, BookSectionRequest request) {
    Book book = findForUpdate(bookId);
    BookSection section =
        BookSection.from(
            request,
            validation.validateSectionType(request.type()),
            validation::validateConsequenceType);
    book.sections().add(section);
    validation.validate(book);
    books.flush();
    return BookSectionResponse.from(section);
  }

  @PreAuthorize("hasRole('ADMIN')")
  @Transactional
  public BookSectionResponse update(String bookId, String id, BookSectionRequest request) {
    validation.validateSectionId(id, request.id());
    Book book = findForUpdate(bookId);
    BookSection section = section(book, id);
    validation.validateSectionOptionsCanBeReplaced(section);
    section.updateFrom(
        request,
        validation.validateSectionType(request.type()),
        validation::validateConsequenceType);
    validation.validate(book);
    books.flush();
    return BookSectionResponse.from(section);
  }

  @PreAuthorize("hasRole('ADMIN')")
  @Transactional
  public void delete(String bookId, String id) {
    Book book = findForUpdate(bookId);
    BookSection section = section(book, id);
    validation.validateSectionCanBeDeleted(section);
    book.sections().remove(section);
    validation.validate(book);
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

  private BookSection section(Book book, String id) {
    return book.sections().stream()
        .filter(section -> section.id().equals(id))
        .findFirst()
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Section not found"));
  }
}
