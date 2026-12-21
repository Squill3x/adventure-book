package org.adventure.book.api.repository;

import org.adventure.book.api.model.entity.BookSection;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookSectionRepository extends JpaRepository<BookSection, Long> {}
