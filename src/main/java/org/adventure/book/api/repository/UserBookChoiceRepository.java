package org.adventure.book.api.repository;

import java.util.Optional;
import org.adventure.book.api.model.entity.UserBookChoice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserBookChoiceRepository extends JpaRepository<UserBookChoice, Long> {
  Optional<UserBookChoice> findFirstByUserUsernameAndBookIdOrderByStepDesc(
      String username, String bookId);

  boolean existsByBookId(String bookId);

  boolean existsBySectionKey(Long sectionKey);

  boolean existsByNextSectionKey(Long sectionKey);
}
