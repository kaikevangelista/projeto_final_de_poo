package model;

import java.sql.ResultSet;
import java.sql.SQLException;

import database.*;

public class Professor extends Usuario {
  private String departamento, formacao;

  public Professor(final String nome, final String cpf, final String senha, final String departamento, final String formacao) {
    super(nome, cpf, senha);
    setFormacao(formacao);
    setDepartamento(departamento);
  }

  public Professor(final int id, final String nome, final String cpf, final String senha, final String departamento, final String formacao) {
    super(id, nome, cpf, senha);
    setFormacao(formacao);
    setDepartamento(departamento);
  }

  public String getDepartamento() { return departamento; }
  public void   setDepartamento(final String departamento) {
    if (departamento == null || departamento.isBlank()) throw new IllegalArgumentException("Departamento inválido.");

    this.departamento = departamento;
  }

  public String getFormacao() { return formacao; }
  public void   setFormacao(final String formacao) {
    if (formacao == null || formacao.isBlank()) throw new IllegalArgumentException("Formação inválida.");

    this.formacao = formacao;
  }

  public boolean cadastrarProfessor(final Banco dtbs) {
    final String query = String.format (
      "INSERT INTO aluno (nome, cpf, senha, departamento, formacao) " +
      "VALUES ('%s', '%s', '%s', '%s', '%s')",
      getNome(), getCPF(), getSenha(), departamento, formacao
    );

    return dtbs.queryUpdate(query) > 0;
  }

  public static Professor buscarPorCPF(final Banco dtbs, final String cpf) throws SQLException {
    final ResultSet rslt = dtbs.querySearch(String.format("SELECT * FROM professor WHERE cpf = '%s'", cpf));

    return (rslt != null) && rslt.next() ?
    new Professor (
      rslt.getInt("id"),
      rslt.getString("nome"),
      rslt.getString("cpf"),
      rslt.getString("senha"),
      rslt.getString("departamento"),
      rslt.getString("formacao")
    )
    : null;
  }
}
