package org.adventure.book.api.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.adventure.book.api.model.dto.BookCreateRequest;
import org.adventure.book.api.model.dto.BookHealthResponse;
import org.adventure.book.api.model.dto.BookResponse;
import org.adventure.book.api.model.dto.BookSummaryResponse;
import org.adventure.book.api.model.dto.BookUpdateRequest;
import org.adventure.book.api.model.entity.Difficulty;
import org.adventure.book.api.service.BookService;
import org.adventure.book.api.service.UserBookSectionService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/books")
public class BookController {
  private final BookService books;
  private final UserBookSectionService userBookSections;

  public BookController(BookService books, UserBookSectionService userBookSections) {
    this.books = books;
    this.userBookSections = userBookSections;
  }

  @GetMapping
  public List<BookSummaryResponse> findAll(
      @RequestParam(required = false) String query,
      @RequestParam(required = false) List<Difficulty> difficulties,
      @RequestParam(required = false) List<String> tags) {
    return books.findAll(query, difficulties, tags);
  }

  @GetMapping("/{id}")
  public BookResponse findById(@PathVariable String id) {
    return books.findById(id);
  }

  @GetMapping("/tags")
  public List<String> tags() {
    return books.findAllTags();
  }

  @GetMapping("/{id}/health")
  public BookHealthResponse health(@PathVariable String id) {
    return userBookSections.findHealth(id);
  }

  @PostMapping
  @PreAuthorize("hasRole('ADMIN')")
  @ResponseStatus(HttpStatus.CREATED)
  public BookResponse create(@Valid @RequestBody BookCreateRequest request) {
    return books.create(request);
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  public BookResponse update(
      @PathVariable String id, @Valid @RequestBody BookUpdateRequest request) {
    return books.update(id, request);
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable String id) {
    books.delete(id);
  }
}
