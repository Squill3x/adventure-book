-- BEGIN and END section types are used by book graph validation.
INSERT INTO book.difficulties (code) SELECT 'EASY' WHERE NOT EXISTS (SELECT 1 FROM book.difficulties WHERE code = 'EASY');
INSERT INTO book.difficulties (code) SELECT 'MEDIUM' WHERE NOT EXISTS (SELECT 1 FROM book.difficulties WHERE code = 'MEDIUM');
INSERT INTO book.difficulties (code) SELECT 'HARD' WHERE NOT EXISTS (SELECT 1 FROM book.difficulties WHERE code = 'HARD');

INSERT INTO book.section_types (code) SELECT 'BEGIN' WHERE NOT EXISTS (SELECT 1 FROM book.section_types WHERE code = 'BEGIN');
INSERT INTO book.section_types (code) SELECT 'NODE' WHERE NOT EXISTS (SELECT 1 FROM book.section_types WHERE code = 'NODE');
INSERT INTO book.section_types (code) SELECT 'END' WHERE NOT EXISTS (SELECT 1 FROM book.section_types WHERE code = 'END');

INSERT INTO book.consequence_types (code) SELECT 'LOSE_HEALTH' WHERE NOT EXISTS (SELECT 1 FROM book.consequence_types WHERE code = 'LOSE_HEALTH');
INSERT INTO book.consequence_types (code) SELECT 'GAIN_HEALTH' WHERE NOT EXISTS (SELECT 1 FROM book.consequence_types WHERE code = 'GAIN_HEALTH');
