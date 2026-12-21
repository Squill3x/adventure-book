package org.adventure.book.api.repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.adventure.book.api.model.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository
    extends JpaRepository<Book, String>, JpaSpecificationExecutor<Book> {
  boolean existsByTitle(String title);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select b from Book b where b.id = :id")
  Optional<Book> findForUpdate(@Param("id") String id);
}
