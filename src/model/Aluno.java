package model;

import java.sql.ResultSet;
import java.sql.SQLException;

import database.*;

public class Aluno extends Usuario {
  private String curso, matricula;

  public Aluno(final String nome, final String cpf, final String senha, final String curso, final String matricula) {
    super(nome, cpf, senha);
    setCurso(curso);
    setMatricula(matricula);
  }

  public Aluno(final int id, final String nome, final String cpf, final String senha, final String curso, final String matricula) {
    super(id, nome, cpf, senha);
    setCurso(curso);
    setMatricula(matricula);
  }

  public String getCurso() { return curso; }
  public void   setCurso(final String curso) {
    if (curso == null || curso.isBlank()) throw new IllegalArgumentException("Curso inválido.");

    this.curso = curso;
  }

  public String getMatricula() { return matricula; }
  public void   setMatricula(final String matricula) {
    if (matricula == null || matricula.isBlank()) throw new IllegalArgumentException("matricula inválida.");

    this.matricula = matricula;
  }

  public boolean cadastrarAluno(final Banco dtbs) {
    final String query = String.format (
      "INSERT INTO aluno (nome, cpf, senha, curso, matricula) " +
      "VALUES ('%s', '%s', '%s', '%s', '%s')",
      getNome(), getCPF(), getSenha(), curso, matricula
    );

    return dtbs.queryUpdate(query) > 0;
  }

  public static Aluno buscarPorCPF(final Banco dtbs, final String cpf) throws SQLException {
    final String query = String.format("SELECT * FROM aluno WHERE cpf = '%s'", cpf);

    final ResultSet rslt = dtbs.querySearch(query);

    if ((rslt != null) && rslt.next()) {
      return new Aluno (
        rslt.getInt("id"),
        rslt.getString("nome"),
        rslt.getString("cpf"),
        rslt.getString("senha"),
        rslt.getString("curso"),
        rslt.getString("matricula")
      );
    } else {
      return null;
    }
  }
}
