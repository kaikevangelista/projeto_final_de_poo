package model;

public class Livro {
  private static final int maxExemplares = 10;

  private int id;
  private Exemplar[] exemplares;
  private String titulo, autor, isbn;

  public Livro(final String titulo, final String autor, final String isbn) {
    setISBN  (isbn);
    setAutor (autor);
    setTitulo(titulo);

    exemplares = new Exemplar[maxExemplares];
  }

  public String getTitulo() { return titulo; }
  public void   setTitulo(final String titulo) {
    if (titulo == null || titulo.isBlank()) throw new IllegalArgumentException("Título inválido.");

    this.titulo = titulo;
  }

  public int getID() { return id; }

  public Exemplar[] getExemplares() { return exemplares; }

  public String getAutor() { return autor; }
  public void   setAutor(final String autor) {
    if (autor == null || autor.isBlank()) throw new IllegalArgumentException("Autor inválido.");

    this.autor = autor;
  }

  public String getISBN() { return isbn; }
  public void   setISBN(final String isbn) {
    if (isbn == null || isbn.isBlank()) throw new IllegalArgumentException("ISBN inválido.");

    this.isbn = isbn;
  }
}
