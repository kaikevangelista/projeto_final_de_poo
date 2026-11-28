package model;

public class Exemplar {
  private int codigo, livroID;
  private boolean reservado = false;

  public Exemplar(final int livroID) {
    setLivroID(livroID);
  }

  public Exemplar(final int codigo, final int livroID, final boolean reservado) {
    this(livroID);

    this.codigo = codigo;
    this.reservado = reservado;
  }

  public int getCodigo() { return  codigo; }

  public int  getLivroID() { return livroID; }
  public void setLivroID(final int livroID) {
    if (livroID <= 0) throw new IllegalArgumentException("ID de livro inválido.");

    this.livroID = livroID;
  }

  public boolean getReservado() { return reservado; }
  public void    setReservado(final boolean reservado) { this.reservado = reservado; }
}
