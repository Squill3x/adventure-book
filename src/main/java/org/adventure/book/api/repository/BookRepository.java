package org.adventure.book.api.repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.adventure.book.api.model.entity.Book;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository
    extends JpaRepository<Book, String>, JpaSpecificationExecutor<Book> {
  @Override
  @EntityGraph(attributePaths = "tags")
  List<Book> findAll(Specification<Book> spec);

  // @Query("select distinct t from Book b join b.tags t order by lower(t)")
  @Query(
      """
      select t
      from Book b join b.tags t
      group by t
      order by lower(t), t
      """)
  List<String> findAllTags();

  boolean existsByTitle(String title);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select b from Book b where b.id = :id")
  Optional<Book> findForUpdate(@Param("id") String id);
}
