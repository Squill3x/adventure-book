package org.adventure.book.api.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.adventure.book.api.model.dto.BookResponse.BookSectionResponse;
import org.adventure.book.api.model.dto.BookSectionRequest;
import org.adventure.book.api.service.BookSectionService;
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
@RequestMapping("/books/{title}/sections")
public class BookSectionController {
  private final BookSectionService sections;

  public BookSectionController(BookSectionService sections) {
    this.sections = sections;
  }

  @GetMapping
  public List<BookSectionResponse> findAll(@PathVariable String title) {
    return sections.findAll(title);
  }

  @GetMapping("/{sectionId}")
  public BookSectionResponse findById(@PathVariable String title, @PathVariable String sectionId) {
    return sections.findById(title, sectionId);
  }

  @PostMapping
  @PreAuthorize("hasRole('ADMIN')")
  @ResponseStatus(HttpStatus.CREATED)
  public BookSectionResponse create(
      @PathVariable String title, @Valid @RequestBody BookSectionRequest request) {
    return sections.create(title, request);
  }

  @PutMapping("/{sectionId}")
  @PreAuthorize("hasRole('ADMIN')")
  public BookSectionResponse update(
      @PathVariable String title,
      @PathVariable String sectionId,
      @Valid @RequestBody BookSectionRequest request) {
    return sections.update(title, sectionId, request);
  }

  @DeleteMapping("/{sectionId}")
  @PreAuthorize("hasRole('ADMIN')")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable String title, @PathVariable String sectionId) {
    sections.delete(title, sectionId);
  }
}
