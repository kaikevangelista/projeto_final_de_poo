package model;

import java.util.ArrayList;
import java.sql.SQLException;

import database.Banco;

public abstract class Usuario {
  protected static final int prazoDias = 14;
  protected static final int limiteEmprestimos = 5;
  
  private int id;
  private ArrayList<Emprestimo> historico = new ArrayList<Emprestimo>();
  private String nome, cpf, senha;

  public Usuario(final String nome, final String cpf, final String senha) {
    setCPF  (cpf);
    setNome (nome);
    setSenha(senha);
  }

  public Usuario(final int id, final String nome, final String cpf, final String senha) {
    this(nome, cpf, senha);
    this.id = id;
  }

  public int getID() { return id; }

  public boolean isManager() { return false; }

  public ArrayList<Emprestimo> getHistorico() { return historico; }

  public void adicionarHistorico(final Emprestimo emprestimo) {
    if (emprestimo == null) throw new IllegalArgumentException("Empréstimo inválido.");

    historico.add(emprestimo);
  }

  public String getNome() { return nome; }
  public void   setNome(final String nome) {
    if (nome == null || nome.isBlank()) throw new IllegalArgumentException("Nome inválido");

    this.nome = nome;
  }

  public String getCPF() { return cpf; }
  public void   setCPF(final String cpf) {
    if (cpf == null || cpf.isBlank()) throw new IllegalArgumentException("CPF inválido");

    this.cpf = cpf;
  }

  public String getSenha() { return senha; }
  public void   setSenha(final String senha) {
    if (senha == null || senha.isBlank()) throw new IllegalArgumentException("Senha inválida");

    this.senha = senha;
  }

  public static Usuario autenticarUsuario(final Banco dtbs, final String cpf, final String senha) throws SQLException {
    Usuario usuario = Aluno.buscarPorCPF(dtbs, cpf);

    if (usuario == null) usuario = Professor.buscarPorCPF(dtbs, cpf);
    if (usuario == null) usuario = Bibliotecario.buscarPorCPF(dtbs, cpf);

    return (usuario != null) && usuario.getSenha().equals(senha) ? usuario : null;
  }
}
