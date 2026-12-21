package org.adventure.book.api.service;

import java.math.BigInteger;
import org.adventure.book.api.model.dto.UserBookChoiceResponse;
import org.adventure.book.api.model.entity.AppUser;
import org.adventure.book.api.model.entity.Book;
import org.adventure.book.api.model.entity.BookSection;
import org.adventure.book.api.model.entity.SectionOption;
import org.adventure.book.api.model.entity.SectionOptionConsequence;
import org.adventure.book.api.model.entity.UserBookChoice;
import org.adventure.book.api.repository.AppUserRepository;
import org.adventure.book.api.repository.BookRepository;
import org.adventure.book.api.repository.UserBookChoiceRepository;
import org.adventure.book.api.validation.BookValidationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserBookChoiceService {
  private final BookRepository books;
  private final AppUserRepository users;
  private final UserBookChoiceRepository healthHistory;
  private final BookValidationService validation;
  private final BigInteger initialHealth;

  public UserBookChoiceService(
      BookRepository books,
      AppUserRepository users,
      UserBookChoiceRepository choiceHistory,
      BookValidationService validation,
      @Value("${app.book.initial-health}") BigInteger initialHealth) {
    this.books = books;
    this.users = users;
    this.healthHistory = choiceHistory;
    this.validation = validation;
    this.initialHealth = initialHealth;
  }

  @Transactional
  public UserBookChoiceResponse choose(String bookId, String sectionId, Long optionId) {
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

    UserBookChoice previous =
        healthHistory
            .findFirstByUserUsernameAndBookIdOrderByStepDesc(username, bookId)
            .orElse(null);

    BigInteger health = initialHealth;
    long step = 1;

    if (previous == null) {
      if (!validation.validate(book).begin().key().equals(section.key())) {
        throw conflict("The first choice must be in the BEGIN section");
      }
    } else {
      if (previous.health().signum() == 0) {
        throw conflict("No choices are allowed when health is zero");
      }

      if (!previous.nextSection().key().equals(section.key())) {
        throw conflict("The choice must be in the current section");
      }

      if (previous.step() == Long.MAX_VALUE) {
        throw conflict("The maximum number of steps has been reached");
      }

      health = previous.health();
      step = previous.step() + 1;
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

    UserBookChoice record =
        new UserBookChoice(user, book, section, option, nextSection, step, health);

    return UserBookChoiceResponse.from(healthHistory.saveAndFlush(record));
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
