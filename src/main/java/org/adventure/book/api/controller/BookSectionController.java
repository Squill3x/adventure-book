package org.adventure.book.api.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.adventure.book.api.model.dto.BookSectionRequest;
import org.adventure.book.api.model.dto.BookSectionResponse;
import org.adventure.book.api.model.dto.UserBookChoiceRequest;
import org.adventure.book.api.model.dto.UserBookSectionResponse;
import org.adventure.book.api.service.BookSectionService;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/books/{bookId}/sections")
public class BookSectionController {
  private final BookSectionService sections;
  private final UserBookSectionService options;

  public BookSectionController(BookSectionService sections, UserBookSectionService options) {
    this.sections = sections;
    this.options = options;
  }

  @GetMapping
  public List<BookSectionResponse> findAll(@PathVariable String bookId) {
    return sections.findAll(bookId);
  }

  @GetMapping("/{sectionId}")
  public BookSectionResponse findById(@PathVariable String bookId, @PathVariable String sectionId) {
    return sections.findById(bookId, sectionId);
  }

  @PostMapping("/{sectionId}/choice")
  public UserBookSectionResponse choice(
      @PathVariable String bookId,
      @PathVariable String sectionId,
      @Valid @RequestBody UserBookChoiceRequest request) {
    return options.choose(bookId, sectionId, request.optionId());
  }

  @PostMapping
  @PreAuthorize("hasRole('ADMIN')")
  @ResponseStatus(HttpStatus.CREATED)
  public BookSectionResponse create(
      @PathVariable String bookId, @Valid @RequestBody BookSectionRequest request) {
    return sections.create(bookId, request);
  }

  @PutMapping("/{sectionId}")
  @PreAuthorize("hasRole('ADMIN')")
  public BookSectionResponse update(
      @PathVariable String bookId,
      @PathVariable String sectionId,
      @Valid @RequestBody BookSectionRequest request) {
    return sections.update(bookId, sectionId, request);
  }

  @DeleteMapping("/{sectionId}")
  @PreAuthorize("hasRole('ADMIN')")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable String bookId, @PathVariable String sectionId) {
    sections.delete(bookId, sectionId);
  }
}
