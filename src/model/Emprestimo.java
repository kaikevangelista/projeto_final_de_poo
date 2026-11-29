package model;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

import database.Banco;

public class Emprestimo {
  private int id;
  private String usuarioCPF, dataEmprestimo, dataPrevista;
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

    rslt.close();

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

    rslt.close();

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

  public static ArrayList<Object[]> getEmprestimosPorNome(final Banco dtbs, final String nome) throws SQLException {
    final String query = "SELECT emprestimo.id, usuario.cpf, usuario.nome, exemplar.id, livro.titulo, " +
    "emprestimo.data_emprestimo, emprestimo.data_prevista, COALESCE(emprestimo_exemplar.data_devolucao, 'Em aberto') " +
    "FROM emprestimo " +
    "JOIN (" +
      "SELECT cpf, nome FROM aluno " +
      "UNION " +
      "SELECT cpf, nome FROM professor " +
      "UNION " +
      "SELECT cpf, nome FROM bibliotecario" +
    ") AS usuario ON usuario.cpf = emprestimo.usuario_cpf " +
    "JOIN emprestimo_exemplar ON emprestimo_exemplar.emprestimo_id = emprestimo.id " +
    "JOIN exemplar ON exemplar.id = emprestimo_exemplar.exemplar_id " +
    "JOIN livro ON livro.id = exemplar.livro_id " +
    "WHERE usuario.nome LIKE '%" + nome.replace("'", "''") + "%' " +
    "ORDER BY usuario.nome ASC, emprestimo.id DESC";

    final ArrayList<Object[]> rows = new ArrayList<>();

    final ResultSet rslt = dtbs.querySearch(query);
    if (rslt == null) throw new SQLException("Falha ao consultar os empréstimos do usuário.");

    while (rslt.next()) {
      rows.add(new Object[] {rslt.getInt(1), rslt.getString(2), rslt.getString(3), rslt.getInt(4), rslt.getString(5), rslt.getString(6), rslt.getString(7), rslt.getString(8)});
    }

    rslt.close();

    return rows;
  }

  public static boolean cadastrarEmprestimo(final Banco dtbs, final String cpf, final String senha, final int exemplarID) throws SQLException {
    if ((cpf == null) || cpf.isBlank() || (senha == null) || senha.isBlank() || (exemplarID <= 0)) return false;

    final String cpfSafe = cpf.replace("'", "''");
    final String senhaSafe = senha.replace("'", "''");

    final ResultSet rsltUser = dtbs.querySearch(
      "SELECT cpf FROM (" +
        "SELECT cpf, senha FROM aluno " +
        "UNION ALL " +
        "SELECT cpf, senha FROM professor " +
        "UNION ALL " +
        "SELECT cpf, senha FROM bibliotecario" +
      ") AS usuario WHERE cpf = '" + cpfSafe + "' AND senha = '" + senhaSafe + "'"
    );

    final boolean usuarioValido = (rsltUser != null) && rsltUser.next();
    if (rsltUser != null) rsltUser.close();
    if (!usuarioValido) return false;

    final ResultSet rsltEx = dtbs.querySearch(
      "SELECT id FROM exemplar WHERE id = " + exemplarID + " AND reservado = 0"
    );

    final boolean exemplarDisponivel = (rsltEx != null) && rsltEx.next();
    if (rsltEx != null) rsltEx.close();
    if (!exemplarDisponivel) return false;

    final LocalDate hoje = LocalDate.now();
    final String dataEmprestimo = hoje.toString();
    final String dataPrevista = hoje.plusDays(7).toString();

    dtbs.queryUpdate("BEGIN TRANSACTION");

    if (dtbs.queryUpdate(
      "INSERT INTO emprestimo (usuario_cpf, data_emprestimo, data_prevista) VALUES ('" +
      cpfSafe + "', '" + dataEmprestimo + "', '" + dataPrevista + "')"
    ) == 0) {
      dtbs.queryUpdate("ROLLBACK");
      return false;
    }

    final ResultSet rsltID = dtbs.querySearch("SELECT last_insert_rowid()");
    final int emprestimoID = ((rsltID != null) && rsltID.next()) ? rsltID.getInt(1) : -1;
    if (rsltID != null) rsltID.close();

    if (emprestimoID <= 0) {
      dtbs.queryUpdate("ROLLBACK");
      return false;
    }

    if (dtbs.queryUpdate(
      "INSERT INTO emprestimo_exemplar (emprestimo_id, exemplar_id, data_devolucao) VALUES (" +
      emprestimoID + ", " + exemplarID + ", NULL)"
    ) == 0) {
      dtbs.queryUpdate("ROLLBACK");
      return false;
    }

    if (dtbs.queryUpdate("UPDATE exemplar SET reservado = 1 WHERE id = " + exemplarID) == 0) {
      dtbs.queryUpdate("ROLLBACK");
      return false;
    }

    dtbs.queryUpdate("COMMIT");

    return true;
  }
}