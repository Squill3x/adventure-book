package org.adventure.book.api.service;

import java.math.BigInteger;
import org.adventure.book.api.model.dto.BookHealthResponse;
import org.adventure.book.api.model.dto.UserBookSectionResponse;
import org.adventure.book.api.model.entity.AppUser;
import org.adventure.book.api.model.entity.Book;
import org.adventure.book.api.model.entity.Consequence;
import org.adventure.book.api.model.entity.Option;
import org.adventure.book.api.model.entity.Section;
import org.adventure.book.api.model.entity.UserBookSection;
import org.adventure.book.api.repository.AppUserRepository;
import org.adventure.book.api.repository.BookRepository;
import org.adventure.book.api.repository.UserBookSectionRepository;
import org.adventure.book.api.validation.BookValidationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserBookSectionService {
  private static final long RESTART_OPTION_ID = -1;

  private final BookRepository books;
  private final AppUserRepository users;
  private final UserBookSectionRepository userSections;
  private final BookValidationService validation;
  private final BigInteger initialHealth;

  public UserBookSectionService(
      BookRepository books,
      AppUserRepository users,
      UserBookSectionRepository userSections,
      BookValidationService validation,
      @Value("${app.book.initial-health}") BigInteger initialHealth) {
    this.books = books;
    this.users = users;
    this.userSections = userSections;
    this.validation = validation;
    this.initialHealth = initialHealth;
  }

  @PreAuthorize("isAuthenticated()")
  @Transactional(readOnly = true)
  public BookHealthResponse findHealth(String bookId) {
    if (!books.existsById(bookId)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found");
    }

    String username = SecurityContextHolder.getContext().getAuthentication().getName();
    BigInteger health =
        userSections
            .findByUserUsernameAndBookId(username, bookId)
            .map(UserBookSection::health)
            .orElse(initialHealth);

    return new BookHealthResponse(health, initialHealth);
  }

  @PreAuthorize("isAuthenticated()")
  @Transactional
  public UserBookSectionResponse choice(String bookId, String sectionId, Long optionId) {
    String username = SecurityContextHolder.getContext().getAuthentication().getName();

    // Serialize choices with other choices and content edits for this book.
    Book book =
        books
            .findForUpdate(bookId) // might not need to lock on fetch
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));

    AppUser user =
        users
            .findById(username)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

    Section section = section(book, sectionId);

    UserBookSection progress =
        userSections.findByUserUsernameAndBookId(username, bookId).orElse(null);

    if (optionId != null && optionId == RESTART_OPTION_ID) {
      Section begin = validation.validate(book).begin();
      if (progress == null) {
        progress = new UserBookSection(user, book, begin, initialHealth);
      } else {
        progress.advanceTo(begin, initialHealth);
      }
      return UserBookSectionResponse.from(userSections.saveAndFlush(progress));
    }

    BigInteger health = initialHealth;

    if (progress == null) {
      if (!validation.validate(book).begin().key().equals(section.key())) {
        throw conflict("The first choice must be in the BEGIN section");
      }
    } else {
      if (progress.health().signum() == 0) {
        throw conflict("No choices are allowed when health is zero");
      }

      if (!progress.section().key().equals(section.key())) {
        throw conflict("The choice must be in the current section");
      }

      health = progress.health();
    }

    Option option =
        section.options().stream()
            .filter(candidate -> candidate.id().equals(optionId))
            .findFirst()
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Option not found"));

    Section nextSection = section(book, option.gotoId());
    for (Consequence consequence : option.consequences()) {
      BigInteger value;

      // TODO: General purpose attribute name - attribute value, or even add effect -
      // effect name ?, instead of health only
      try {
        value = new BigInteger(consequence.value());
      } catch (NumberFormatException ex) {
        throw new ResponseStatusException(
            HttpStatus.UNPROCESSABLE_CONTENT, "Invalid health consequence value", ex);
      }

      if (value.signum() < 0) {
        throw new ResponseStatusException(
            HttpStatus.UNPROCESSABLE_CONTENT, "Health consequence value must not be negative");
      }

      health =
          switch (consequence.type().code()) {
            case "LOSE_HEALTH" -> health.subtract(value).max(BigInteger.ZERO);
            case "GAIN_HEALTH" -> health.add(value).min(initialHealth);
            default ->
                throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_CONTENT, "Unsupported consequence type");
          };
    }

    if (progress == null) {
      progress = new UserBookSection(user, book, nextSection, health);
    } else {
      progress.advanceTo(nextSection, health);
    }

    return UserBookSectionResponse.from(userSections.saveAndFlush(progress), option);
  }

  private Section section(Book book, String id) {
    return book.sections().stream()
        .filter(section -> section.id().equals(id))
        .findFirst()
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Section not found"));
  }

  private ResponseStatusException conflict(String message) {
    return new ResponseStatusException(HttpStatus.CONFLICT, message);
  }
}
