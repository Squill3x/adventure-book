package org.adventure.book.api.service;

import java.math.BigInteger;
import org.adventure.book.api.model.dto.UserBookSectionResponse;
import org.adventure.book.api.model.entity.AppUser;
import org.adventure.book.api.model.entity.Book;
import org.adventure.book.api.model.entity.BookSection;
import org.adventure.book.api.model.entity.SectionOption;
import org.adventure.book.api.model.entity.SectionOptionConsequence;
import org.adventure.book.api.model.entity.UserBookSection;
import org.adventure.book.api.repository.AppUserRepository;
import org.adventure.book.api.repository.BookRepository;
import org.adventure.book.api.repository.UserBookSectionRepository;
import org.adventure.book.api.validation.BookValidationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserBookSectionService {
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

  @Transactional
  public UserBookSectionResponse choose(String bookId, String sectionId, Long optionId) {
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

    BookSection section = section(book, sectionId);

    UserBookSection progress =
        userSections.findByUserUsernameAndBookId(username, bookId).orElse(null);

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

    SectionOption option =
        section.options().stream()
            .filter(candidate -> candidate.id().equals(optionId))
            .findFirst()
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Option not found"));

    BookSection nextSection = section(book, option.gotoId());
    for (SectionOptionConsequence consequence : option.consequences()) {
      BigInteger value;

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
            case "GAIN_HEALTH" -> health.add(value);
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

  private BookSection section(Book book, String id) {
    return book.sections().stream()
        .filter(section -> section.id().equals(id))
        .findFirst()
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Section not found"));
  }

  private ResponseStatusException conflict(String message) {
    return new ResponseStatusException(HttpStatus.CONFLICT, message);
  }
}
