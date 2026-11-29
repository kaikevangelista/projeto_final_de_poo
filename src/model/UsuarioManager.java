package model;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import database.Banco;

public class UsuarioManager {
  public enum Tipo {
    ALUNO("aluno", "Aluno", "curso", "Curso", "matricula", "Matrícula"),
    PROFESSOR("professor", "Professor", "departamento", "Departamento", "formacao", "Formação");

    public final String tabela;
    public final String titulo;
    public final String colExtra1;
    public final String labelExtra1;
    public final String colExtra2;
    public final String labelExtra2;

    Tipo(final String tabela, final String titulo, final String colExtra1, final String labelExtra1, final String colExtra2, final String labelExtra2) {
      this.tabela = tabela;
      this.titulo = titulo;
      this.colExtra1 = colExtra1;
      this.labelExtra1 = labelExtra1;
      this.colExtra2 = colExtra2;
      this.labelExtra2 = labelExtra2;
    }
  }

  private static String escape(final String valor) {
    return valor.replace("'", "''");
  }

  public static ArrayList<Object[]> listar(final Banco dtbs, final Tipo tipo) throws SQLException {
    final String query = "SELECT id, nome, cpf, " + tipo.colExtra1 + ", " + tipo.colExtra2 +
      " FROM " + tipo.tabela + " ORDER BY id ASC";

    final ArrayList<Object[]> rows = new ArrayList<>();
    final ResultSet rslt = dtbs.querySearch(query);
    if (rslt == null) throw new SQLException("Falha ao listar registros de " + tipo.tabela + ".");

    while (rslt.next()) {
      rows.add(new Object[] {
        rslt.getInt(1),
        rslt.getString(2),
        rslt.getString(3),
        rslt.getString(4),
        rslt.getString(5)
      });
    }

    rslt.close();
    return rows;
  }

  public static boolean cadastrar(final Banco dtbs, final Tipo tipo, final String nome, final String cpf, final String senha, final String extra1, final String extra2) throws SQLException {
    final String query = "INSERT INTO " + tipo.tabela +
      " (nome, cpf, senha, " + tipo.colExtra1 + ", " + tipo.colExtra2 + ") VALUES ('" +
      escape(nome) + "', '" + escape(cpf) + "', '" + escape(senha) + "', '" +
      escape(extra1) + "', '" + escape(extra2) + "')";

    return dtbs.queryUpdate(query) > 0;
  }

  public static boolean editar(final Banco dtbs, final Tipo tipo, final int id, final String nome, final String cpfAntigo, final String cpfNovo, final String senha, final String extra1, final String extra2) throws SQLException {
    final String trechoSenha = ((senha != null) && !senha.isBlank())
      ? ", senha = '" + escape(senha) + "'"
      : "";

    final String query = "UPDATE " + tipo.tabela + " SET " +
      "nome = '" + escape(nome) + "', " +
      "cpf = '" + escape(cpfNovo) + "'" + trechoSenha + ", " +
      tipo.colExtra1 + " = '" + escape(extra1) + "', " +
      tipo.colExtra2 + " = '" + escape(extra2) + "' " +
      "WHERE id = " + id;

    dtbs.queryUpdate("BEGIN TRANSACTION");

    if (dtbs.queryUpdate(query) <= 0) {
      dtbs.queryUpdate("ROLLBACK");
      throw new SQLException("Não foi possível atualizar o registro (verifique se há matrícula duplicada).");
    }

    if ((cpfAntigo != null) && !cpfAntigo.equals(cpfNovo)) {
      if (dtbs.queryUpdate(
        "UPDATE emprestimo SET usuario_cpf = '" + escape(cpfNovo) +
        "' WHERE usuario_cpf = '" + escape(cpfAntigo) + "'"
      ) < 0) {
        dtbs.queryUpdate("ROLLBACK");
        throw new SQLException("Falha ao atualizar o CPF nos empréstimos vinculados.");
      }
    }

    dtbs.queryUpdate("COMMIT");
    return true;
  }

  public static boolean excluir(final Banco dtbs, final Tipo tipo, final int id) throws SQLException {
    final String query = "DELETE FROM " + tipo.tabela + " WHERE id = " + id;
    return dtbs.queryUpdate(query) > 0;
  }
}