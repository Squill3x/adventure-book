alter table if exists book.books add column max_health integer;
update book.books set max_health = 20 where max_health is null;
alter table if exists book.books alter column max_health set not null;
alter table if exists book.books add constraint chk_book_max_health check (max_health >= 1);
