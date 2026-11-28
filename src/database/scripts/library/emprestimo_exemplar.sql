CREATE TABLE IF NOT EXISTS emprestimo_exemplar (
  emprestimo_id INTEGER NOT NULL REFERENCES emprestimo(id),
  exemplar_id   INTEGER NOT NULL REFERENCES exemplar(id),
  data_devolucao TEXT,
  PRIMARY KEY (emprestimo_id, exemplar_id)
);