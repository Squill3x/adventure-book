package org.adventure.book.api.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.adventure.book.api.model.entity.UserBookSection;
import org.adventure.book.api.model.view.BookProgressSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UserBookSectionRepository extends JpaRepository<UserBookSection, Long> {
  Optional<UserBookSection> findByUserUsernameAndBookId(String username, String bookId);

  // @EntityGraph(attributePaths = { "section" }) // "book",
  // List<UserBookSection> findByUserUsernameAndBookIdIn(String username,
  // Collection<String> bookIds);

  @Query(
      """
      select new org.adventure.book.api.model.view.BookProgressSummary(ubs.book.id, ubs.section.type, ubs.health)
      from UserBookSection ubs
      where ubs.user.username = :username and ubs.book.id in :bookIds
      """)
  List<BookProgressSummary> findProgress(String username, Collection<String> bookIds);

  boolean existsByBookId(String bookId);

  boolean existsBySectionKey(Long sectionKey);
}
