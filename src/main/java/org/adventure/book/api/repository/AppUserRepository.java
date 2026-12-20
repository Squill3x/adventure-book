package org.adventure.book.api.repository;

import org.adventure.book.api.model.entity.AppUser;
import org.springframework.data.repository.CrudRepository;

public interface AppUserRepository extends CrudRepository<AppUser, String> {}
