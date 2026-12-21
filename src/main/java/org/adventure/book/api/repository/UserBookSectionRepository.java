package org.adventure.book.api.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.adventure.book.api.model.entity.UserBookSection;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserBookSectionRepository extends JpaRepository<UserBookSection, Long> {
  Optional<UserBookSection> findByUserUsernameAndBookId(String username, String bookId);

  @EntityGraph(attributePaths = {"book", "section"})
  List<UserBookSection> findByUserUsernameAndBookIdIn(String username, Collection<String> bookIds);

  boolean existsByBookId(String bookId);

  boolean existsBySectionKey(Long sectionKey);
}
