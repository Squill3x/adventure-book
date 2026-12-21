package org.adventure.book.api.service;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.io.InputStream;
import org.adventure.book.api.model.dto.BookCreateRequest;
import org.adventure.book.api.repository.BookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.json.JsonMapper;

@Component
public class BookLoader implements ApplicationRunner {
  private static final Logger log = LoggerFactory.getLogger(BookLoader.class);

  private final ResourcePatternResolver resources;
  private final JsonMapper json;
  private final Validator validator;
  private final BookRepository repository;
  private final BookService books;
  private final TransactionTemplate transactions;

  public BookLoader(
      ResourcePatternResolver resources,
      JsonMapper json,
      Validator validator,
      BookRepository repository,
      BookService books,
      TransactionTemplate transactions) {
    this.resources = resources;
    this.json = json;
    this.validator = validator;
    this.repository = repository;
    this.books = books;
    this.transactions = transactions;
  }

  @Override
  public void run(ApplicationArguments args) throws Exception {
    for (Resource resource : resources.getResources("classpath*:books/*.json")) {
      log.info("Loading book from {}", resource);
      BookCreateRequest request;
      try (InputStream input = resource.getInputStream()) {
        request = json.readValue(input, BookCreateRequest.class);
      }

      var violations = validator.validate(request);
      if (!violations.isEmpty()) {
        throw new ConstraintViolationException("Invalid book in " + resource, violations);
      }

      if (repository.existsById(request.id())) {
        log.info("Skipping existing book {}", request.id());
        continue;
      }

      transactions.executeWithoutResult(status -> books.createBook(request));
    }
  }
}
