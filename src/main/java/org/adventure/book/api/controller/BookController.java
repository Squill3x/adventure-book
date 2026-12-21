package org.adventure.book.api.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.adventure.book.api.model.dto.BookResponse;
import org.adventure.book.api.model.dto.CreateBookRequest;
import org.adventure.book.api.model.dto.UpdateBookRequest;
import org.adventure.book.api.service.BookService;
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

  public BookController(BookService books) {
    this.books = books;
  }

  @GetMapping
  public List<BookResponse> findAll(
      @RequestParam(required = false) String query,
      @RequestParam(required = false) List<String> difficulties,
      @RequestParam(required = false) List<String> tags) {
    return books.findAll(query, difficulties, tags);
  }

  @GetMapping("/{title}")
  public BookResponse findById(@PathVariable String title) {
    return books.findById(title);
  }

  @PostMapping
  @PreAuthorize("hasRole('ADMIN')")
  @ResponseStatus(HttpStatus.CREATED)
  public BookResponse create(@Valid @RequestBody CreateBookRequest request) {
    return books.create(request);
  }

  @PutMapping("/{title}")
  @PreAuthorize("hasRole('ADMIN')")
  public BookResponse update(
      @PathVariable String title, @Valid @RequestBody UpdateBookRequest request) {
    return books.update(title, request);
  }

  @DeleteMapping("/{title}")
  @PreAuthorize("hasRole('ADMIN')")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable String title) {
    books.delete(title);
  }
}
