package model;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import database.Banco;

public class LivroManager {
  private static String escape(final String valor) {
    return valor.replace("'", "''");
  }

  public static ArrayList<Object[]> listarCatalogo(final Banco dtbs, final String filtro) throws SQLException {
    final String termo = (filtro == null) ? "" : escape(filtro.trim());

    final String query =
      "SELECT livro.id, livro.titulo, livro.autor, livro.isbn, " +
      "COUNT(exemplar.id) AS total, " +
      "COALESCE(SUM(CASE WHEN exemplar.reservado = 0 THEN 1 ELSE 0 END), 0) AS disponiveis " +
      "FROM livro " +
      "LEFT JOIN exemplar ON exemplar.livro_id = livro.id " +
      "WHERE livro.titulo LIKE '%" + termo + "%' " +
      "OR livro.autor LIKE '%" + termo + "%' " +
      "OR livro.isbn LIKE '%" + termo + "%' " +
      "GROUP BY livro.id, livro.titulo, livro.autor, livro.isbn " +
      "ORDER BY livro.id ASC";

    final ArrayList<Object[]> rows = new ArrayList<>();
    final ResultSet rslt = dtbs.querySearch(query);
    if (rslt == null) throw new SQLException("Falha ao listar o catálogo de livros.");

    while (rslt.next()) {
      final int total = rslt.getInt(5);
      final int disponiveis = rslt.getInt(6);
      final int emprestados = total - disponiveis;

      rows.add(new Object[] {
        rslt.getInt(1),
        rslt.getString(2),
        rslt.getString(3),
        rslt.getString(4),
        total,
        disponiveis,
        emprestados
      });
    }

    rslt.close();
    return rows;
  }

  public static ArrayList<Object[]> listarExemplares(final Banco dtbs, final int livroID) throws SQLException {
    final String query =
      "SELECT id, CASE WHEN reservado = 0 THEN 'Disponível' ELSE 'Emprestado' END " +
      "FROM exemplar " +
      "WHERE livro_id = " + livroID + " " +
      "ORDER BY id ASC";

    final ArrayList<Object[]> rows = new ArrayList<>();
    final ResultSet rslt = dtbs.querySearch(query);
    if (rslt == null) throw new SQLException("Falha ao listar os exemplares do livro.");

    while (rslt.next()) {
      rows.add(new Object[] {
        rslt.getInt(1),
        rslt.getString(2)
      });
    }

    rslt.close();
    return rows;
  }

  public static boolean cadastrar(final Banco dtbs, final String titulo, final String autor, final String isbn, final int quantidade) throws SQLException {
    if (quantidade <= 0) throw new SQLException("A quantidade de exemplares deve ser maior que zero.");

    final String queryLivro = "INSERT INTO livro (titulo, autor, isbn) VALUES ('" +
      escape(titulo) + "', '" + escape(autor) + "', '" + escape(isbn) + "')";

    dtbs.queryUpdate("BEGIN TRANSACTION");

    if (dtbs.queryUpdate(queryLivro) <= 0) {
      dtbs.queryUpdate("ROLLBACK");
      throw new SQLException("Não foi possível cadastrar o livro (verifique se o ISBN já existe).");
    }

    final int livroID;
    try {
      final ResultSet rsltID = dtbs.querySearch("SELECT last_insert_rowid()");
      livroID = ((rsltID != null) && rsltID.next()) ? rsltID.getInt(1) : -1;
      if (rsltID != null) rsltID.close();
    } catch (final SQLException e) {
      dtbs.queryUpdate("ROLLBACK");
      throw e;
    }

    if (livroID <= 0) {
      dtbs.queryUpdate("ROLLBACK");
      throw new SQLException("Falha ao obter o ID do livro cadastrado.");
    }

    for (int i = 0; i < quantidade; i++) {
      if (dtbs.queryUpdate("INSERT INTO exemplar (livro_id, reservado) VALUES (" + livroID + ", 0)") <= 0) {
        dtbs.queryUpdate("ROLLBACK");
        throw new SQLException("Falha ao cadastrar os exemplares do livro.");
      }
    }

    dtbs.queryUpdate("COMMIT");
    return true;
  }

  public static boolean editar(final Banco dtbs, final int id, final String titulo, final String autor, final String isbn, final int novosExemplares) throws SQLException {
    final String query = "UPDATE livro SET " +
      "titulo = '" + escape(titulo) + "', " +
      "autor = '" + escape(autor) + "', " +
      "isbn = '" + escape(isbn) + "' " +
      "WHERE id = " + id;

    dtbs.queryUpdate("BEGIN TRANSACTION");

    if (dtbs.queryUpdate(query) <= 0) {
      dtbs.queryUpdate("ROLLBACK");
      throw new SQLException("Não foi possível atualizar o livro (verifique se o ISBN já está em uso).");
    }

    for (int i = 0; i < novosExemplares; i++) {
      if (dtbs.queryUpdate("INSERT INTO exemplar (livro_id, reservado) VALUES (" + id + ", 0)") <= 0) {
        dtbs.queryUpdate("ROLLBACK");
        throw new SQLException("Falha ao adicionar novos exemplares.");
      }
    }

    dtbs.queryUpdate("COMMIT");
    return true;
  }

  public static boolean excluir(final Banco dtbs, final int id) throws SQLException {
    final ResultSet rslt = dtbs.querySearch("SELECT COUNT(*) FROM exemplar WHERE livro_id = " + id + " AND reservado = 1");
    final int emprestados = ((rslt != null) && rslt.next()) ? rslt.getInt(1) : 0;
    if (rslt != null) rslt.close();

    if (emprestados > 0) {
      throw new SQLException("Não é possível excluir o livro: há " + emprestados + " exemplar(es) emprestado(s) no momento.");
    }

    dtbs.queryUpdate("BEGIN TRANSACTION");

    if (dtbs.queryUpdate("DELETE FROM exemplar WHERE livro_id = " + id) < 0) {
      dtbs.queryUpdate("ROLLBACK");
      throw new SQLException("Falha ao excluir os exemplares do livro.");
    }

    if (dtbs.queryUpdate("DELETE FROM livro WHERE id = " + id) <= 0) {
      dtbs.queryUpdate("ROLLBACK");
      throw new SQLException("Não foi possível excluir o livro.");
    }

    dtbs.queryUpdate("COMMIT");
    return true;
  }
}