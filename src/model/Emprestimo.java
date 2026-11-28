package model;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

import database.Banco;

public class Emprestimo {
  private int id;
  private String usuarioCPF,dataEmprestimo, dataPrevista;
  private ArrayList<Exemplar> exemplares = new ArrayList<Exemplar>();

  public Emprestimo(final String usuarioCPF, final String dataEmprestimo, final String dataPrevista) {
    setUsuarioCPF(usuarioCPF);
    setDataPrevista(dataPrevista);
    setDataEmprestimo(dataEmprestimo);
  }

  public Emprestimo(final int id, final String usuarioCPF, final String dataEmprestimo, final String dataPrevista) {
    setID(id);
    setUsuarioCPF(usuarioCPF);
    setDataPrevista(dataPrevista);
    setDataEmprestimo(dataEmprestimo);
  }

  public int   getID() { return id; }
  private void setID(final int id) {
    if (id <= 0) throw new IllegalArgumentException("ID inválido.");

    this.id = id;
  }

  public String getDataEmprestimo() { return dataEmprestimo; }
  public void   setDataEmprestimo(final String dataEmprestimo) {
    if ((dataEmprestimo == null) || dataEmprestimo.isBlank()) throw new IllegalArgumentException("Data inválida.");

    this.dataEmprestimo = dataEmprestimo;
  }

  public String getUsuarioCPF() { return usuarioCPF; }
  public void   setUsuarioCPF(final String usuarioCPF) {
    if ((usuarioCPF == null) || usuarioCPF.isBlank()) throw new IllegalArgumentException("CPF de usuário inválido.");

    this.usuarioCPF = usuarioCPF;
  }

  public String getDataPrevista() { return dataPrevista; }
  public void   setDataPrevista(final String dataPrevista) {
    if ((dataPrevista == null) || dataPrevista.isBlank()) throw new IllegalArgumentException("Data inválida.");

    this.dataPrevista = dataPrevista;
  }

  public ArrayList<Exemplar> getExemplares() { return exemplares; }

  public void adicionarExemplar(final Exemplar exemplar) {
    if ((exemplar == null) || exemplar.getReservado() || exemplares.contains(exemplar)) throw new IllegalArgumentException("Exemplar inválido.");

    exemplares.add(exemplar);
  }

  public static ArrayList<Object[]> getEmprestimos(final Banco dtbs, final String cpf) throws SQLException {
    final String query = "SELECT emprestimo.id, exemplar.id, livro.titulo, emprestimo.data_emprestimo, emprestimo.data_prevista FROM " +
    "emprestimo JOIN emprestimo_exemplar ON emprestimo_exemplar.emprestimo_id = emprestimo.id " +
    "JOIN exemplar ON exemplar.id = emprestimo_exemplar.exemplar_id " +
    "JOIN livro ON livro.id = exemplar.livro_id " +
    "WHERE emprestimo.usuario_cpf = '" + cpf.replace("'", "''") + "' AND emprestimo_exemplar.data_devolucao IS NULL " +
    "ORDER BY emprestimo.id DESC";

    final ArrayList<Object[]> rows = new ArrayList<>();

    final ResultSet rslt = dtbs.querySearch(query);
    if (rslt == null) throw new SQLException("Falha ao consultar os empréstimos.");

    while (rslt.next()) {
      rows.add(new Object[] {rslt.getInt(1), rslt.getInt(2), rslt.getString(3), rslt.getString(4), rslt.getString(5)});
    }

    return rows;
  }

  public static ArrayList<Object[]> getHistorico(final Banco dtbs, final String cpf) throws SQLException {
    final String query = "SELECT emprestimo.id, exemplar.id, livro.titulo, emprestimo.data_emprestimo, emprestimo.data_prevista, " +
    "COALESCE(emprestimo_exemplar.data_devolucao, 'Em aberto') FROM " +
    "emprestimo JOIN emprestimo_exemplar ON emprestimo_exemplar.emprestimo_id = emprestimo.id " +
    "JOIN exemplar ON exemplar.id = emprestimo_exemplar.exemplar_id " +
    "JOIN livro ON livro.id = exemplar.livro_id " +
    "WHERE emprestimo.usuario_cpf = '" + cpf.replace("'", "''") + "' " +
    "ORDER BY emprestimo.id DESC";

    final ArrayList<Object[]> rows = new ArrayList<>();

    final ResultSet rslt = dtbs.querySearch(query);

    if (rslt == null) throw new SQLException("Falha ao consultar o histórico.");

      while (rslt.next()) {
        rows.add(new Object[] {rslt.getInt(1), rslt.getInt(2), rslt.getString(3), rslt.getString(4), rslt.getString(5), rslt.getString(6)});
      }

    return rows;
  }

  public static void quitarExemplar(final Banco dtbs, final int emprestimoID, final int exemplarID) throws SQLException {
    final String hoje = LocalDate.now().toString();

    final String queryDevolucao =
      "UPDATE emprestimo_exemplar SET data_devolucao = '" + hoje + "' " +
      "WHERE emprestimo_id = " + emprestimoID + " AND exemplar_id = " + exemplarID + " AND data_devolucao IS NULL";

    final String queryLiberar =
      "UPDATE exemplar SET reservado = 0 WHERE id = " + exemplarID;

    dtbs.queryUpdate("BEGIN TRANSACTION");

    if (dtbs.queryUpdate(queryDevolucao) == 0) {
      dtbs.queryUpdate("ROLLBACK");
      throw new SQLException("Exemplar não encontrado ou já quitado.");
    }

    if (dtbs.queryUpdate(queryLiberar) == 0) {
      dtbs.queryUpdate("ROLLBACK");
      throw new SQLException("Falha ao liberar o exemplar.");
    }

    dtbs.queryUpdate("COMMIT");
  }
}
