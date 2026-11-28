CREATE TABLE IF NOT EXISTS emprestimo (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  usuario_cpf TEXT     NOT NULL,
  data_emprestimo TEXT NOT NULL,
  data_prevista TEXT   NOT NULL
);