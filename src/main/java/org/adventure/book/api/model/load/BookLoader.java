package org.adventure.book.api.model.load;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.io.InputStream;
import java.util.List;
import org.adventure.book.api.model.dto.BookCreateRequest;
import org.adventure.book.api.repository.BookRepository;
import org.adventure.book.api.service.BookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.json.JsonMapper;

@Component
@Profile("!test && !production")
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
    SecurityContext context = SecurityContextHolder.createEmptyContext();
    context.setAuthentication(
        new UsernamePasswordAuthenticationToken(
            "system", null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
    SecurityContextHolder.setContext(context);

    try {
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

        transactions.executeWithoutResult(status -> books.create(request));
      }
    } finally {
      SecurityContextHolder.clearContext();
    }
  }
}
