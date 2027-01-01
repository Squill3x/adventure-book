package org.adventure.book.api.service;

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
import org.springframework.http.HttpStatus;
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

  // private final Integer initialHealth;

  public UserBookSectionService(
      BookRepository books, AppUserRepository users, UserBookSectionRepository userSections) {
    // @Value("${app.book.initial-health}") Integer initialHealth) {
    this.books = books;
    this.users = users;
    this.userSections = userSections;
    // this.initialHealth = initialHealth;
  }

  @Transactional(readOnly = true)
  public BookHealthResponse findHealth(String bookId) {
    Book book =
        books
            .findById(bookId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));

    String username = SecurityContextHolder.getContext().getAuthentication().getName();
    Integer maxHealth = book.maxHealth();
    Integer health =
        Math.min(
            userSections
                .findByUserUsernameAndBookId(username, bookId)
                .map(UserBookSection::health)
                .orElse(maxHealth),
            maxHealth);

    return new BookHealthResponse(health, maxHealth);
  }

  @Transactional
  public UserBookSectionResponse choice(String bookId, String sectionId, Long optionId) {
    String username = SecurityContextHolder.getContext().getAuthentication().getName();

    Book book =
        books
            .findForUpdate(bookId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));

    AppUser user =
        users
            .findById(username)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

    UserBookSection progress =
        userSections.findByUserUsernameAndBookId(username, bookId).orElse(null);

    if (optionId != null && optionId == RESTART_OPTION_ID) {
      Section begin = book.begin();
      Integer maxHealth = book.maxHealth();
      if (progress == null) {
        progress = new UserBookSection(user, book, begin, maxHealth);
      } else {
        progress.advanceTo(begin, maxHealth);
      }
      return UserBookSectionResponse.from(userSections.saveAndFlush(progress));
    }

    Section section = section(book, sectionId);
    Integer maxHealth = book.maxHealth();
    Integer health = maxHealth;

    if (progress == null) {
      if (!book.begin().key().equals(section.key())) {
        throw conflict("The first choice must be in the BEGIN section");
      }
    } else {
      if (progress.health() == 0) {
        throw conflict("No choices are allowed when health is zero");
      }

      if (!progress.section().key().equals(section.key())) {
        throw conflict("The choice must be in the current section");
      }

      health = Math.min(progress.health().intValue(), maxHealth);
    }

    Option option =
        section.options().stream()
            .filter(candidate -> candidate.id().equals(optionId))
            .findFirst()
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Option not found"));

    Section nextSection = section(book, option.gotoId());
    for (Consequence consequence : option.consequences()) {
      Integer value;

      // TODO: General purpose attribute name - attribute value, or even add effect -
      // effect name ?, instead of health only
      try {
        value = Integer.parseInt(consequence.value());
      } catch (NumberFormatException ex) {
        throw new ResponseStatusException(
            HttpStatus.UNPROCESSABLE_CONTENT, "Invalid health consequence value", ex);
      }

      if (value < 0) {
        throw new ResponseStatusException(
            HttpStatus.UNPROCESSABLE_CONTENT, "Health consequence value must not be negative");
      }

      health =
          switch (consequence.type()) {
            case LOSE_HEALTH -> Math.max(health - value, 0);
            case GAIN_HEALTH -> Math.min(health + value, maxHealth);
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
    // TODO: Direct section service to fetch section by ID instead of streaming
    // through book
    // sections(this triggers SQL query for each section lookup)
    return book.sections().stream()
        .filter(section -> section.id().equals(id))
        .findFirst()
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Section not found"));
  }

  private ResponseStatusException conflict(String message) {
    return new ResponseStatusException(HttpStatus.CONFLICT, message);
  }
}
