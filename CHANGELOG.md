## v0.1.0 (2026-12-20)

### Feat

- implement user registration and authentication
- implement JWT token based authentication
- add H2 database and JWT issuing/validation beans
- add Log4j2 support by excluding default logging and adding Log4j2 starter
- add lombok configuration for project
- add pre-commit configuration for commitizen
- add .editorConfig for consistent coding styles
- initialize Spring Boot application with basic structure and configuration

### Fix

- correct groupId from org.adventure.group to org.adventure.book
- **pre-commit**: allow 'changeit' through the secrets detector
- rename package hierarchy from 'group' to 'book'
- **.gitignore**: add missing newline at end of file
- **pre-commit**: remove mixed-line-ending hook
- **pre-commit**: update spotless to apply only to commit files
- **pre-commit**: update spotless apply command to include restaging
