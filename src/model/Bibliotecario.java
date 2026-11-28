package model;

import java.sql.ResultSet;
import java.sql.SQLException;

import database.*;

public class Bibliotecario extends Usuario {
  public Bibliotecario(final String nome, final String cpf, final String senha) {
    super(nome, cpf, senha);
  }

  public Bibliotecario(final int id, final String nome, final String cpf, final String senha) {
    super(id, nome, cpf, senha);
  }

  @Override public boolean isManager() { return true; }

  public static Bibliotecario buscarPorCPF(final Banco dtbs, final String cpf) throws SQLException {
    final String query = String.format("SELECT * FROM bibliotecario WHERE cpf = '%s'", cpf);

    final ResultSet rslt = dtbs.querySearch(query);

    return (rslt != null) && rslt.next() ?
    new Bibliotecario (rslt.getInt("id"), rslt.getString("nome"), rslt.getString("cpf"), rslt.getString("senha")) : null;
  }

    public void cadastrarLivro() {
        System.out.println(getNome() + " cadastrou um livro");
    }

    public void editarLivro() {
        System.out.println(getNome() + " editou um livro");
    }

    public void removerLivro() {
        System.out.println(getNome() + " removeu um livro");
    }

    public void cadastrarAluno() {
        System.out.println(getNome() + " cadastrou um aluno");
    }

    public void editarAluno() {
        System.out.println(getNome() + " editou um aluno");
    }

    public void removerAluno() {
        System.out.println(getNome() + " removeu um aluno");
    }

    public void removerProfessor() {
        System.out.println(getNome() + " removeu um professor");
    }

    public void editarProfessor() {
        System.out.println(getNome() + " editou um professor");
    }

    public void cadastrarProfessor() {
        System.out.println(getNome() + " cadastrou um professor");
    }
}
