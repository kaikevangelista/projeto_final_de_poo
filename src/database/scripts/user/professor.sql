CREATE TABLE IF NOT EXISTS professor (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  nome TEXT         NOT NULL,
  cpf char(11)      NOT NULL,
  senha        TEXT NOT NULL,
  departamento TEXT NOT NULL,
  formacao     TEXT NOT NULL
);