package view;

import java.awt.Toolkit;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JButton;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import model.Usuario;
import database.Banco;import model.UsuarioManager.Tipo;

public class MainGUI {
  private Banco banco;
  private Usuario usuario;

  private JFrame frame;
  private JScrollPane menuPrincipalScrollPane;

  public MainGUI (final Banco banco, final Usuario usuario) {
    this.banco = banco;
    this.usuario = usuario;

    frame = new JFrame("Sistema de Biblioteca Universitária");
    frame.setSize((Toolkit.getDefaultToolkit().getScreenSize()).width >> 1, (Toolkit.getDefaultToolkit().getScreenSize()).height >> 1);
    frame.setLocationRelativeTo(null);
    frame.setLayout(new BorderLayout());
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

    final JPanel columnPanel = new JPanel();
    columnPanel.setLayout(new BoxLayout(columnPanel, BoxLayout.Y_AXIS));
    columnPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    final JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    titlePanel.add(new JLabel("Sistema de Biblioteca Universitária"));
    columnPanel.add(titlePanel);

    final JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    userPanel.add(new JLabel("Bem vindo " + usuario.getNome()));
    columnPanel.add(userPanel);
    columnPanel.add(Box.createVerticalStrut(10));



    final JPanel geralPanel = new JPanel();
    geralPanel.setLayout(new BoxLayout(geralPanel, BoxLayout.Y_AXIS));
    geralPanel.setBorder(BorderFactory.createLineBorder(java.awt.Color.gray));



    final JButton verificarButton = new JButton("Verificar Empréstimo");
    verificarButton.addActionListener(action -> mostrarPanel(novaTela("Empréstimos", GeneralMainGUI.mostrarEmprestimosPanel(banco, usuario.getCPF()))));
    
    final JPanel verificarPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    verificarPanel.add(verificarButton);
    geralPanel.add(verificarPanel);

    final JButton quitarButton = new JButton("Quitar Empréstimos");
    quitarButton.addActionListener(action -> mostrarPanel(novaTela("Empréstimos", GeneralMainGUI.quitarEmprestimosPanel(banco, usuario.getCPF()))));

    final JPanel quitarPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    quitarPanel.add(quitarButton);
    geralPanel.add(quitarPanel);

    final JButton historicoButton = new JButton("Histórico");
    historicoButton.addActionListener(action -> mostrarPanel(novaTela("Empréstimos", GeneralMainGUI.historicoPanel(banco, usuario.getCPF()))));

    final JPanel historicoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    historicoPanel.add(historicoButton);
    geralPanel.add(historicoPanel);

    if (usuario.isManager()) {
      final JButton cadastrarEmprestimoButton = new JButton("Cadastrar empréstimo de usuário");
      cadastrarEmprestimoButton.addActionListener(event -> mostrarPanel(novaTela("Cadastrar empréstimo de usuário", GeneralMainGUI.cadastrarEmprestimoPanel(banco))));

      final JPanel cadastrarEmprestimoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
      cadastrarEmprestimoPanel.add(cadastrarEmprestimoButton);
      geralPanel.add(cadastrarEmprestimoPanel);

      final JButton verificarEmprestimoButton = new JButton("Verificar empréstimos de usuário");
      verificarEmprestimoButton.addActionListener(event -> mostrarPanel(novaTela("Verificar empréstimos de usuário", GeneralMainGUI.verificarEmprestimosUsuarioPanel(banco))));
      final JPanel verificarEmprestimos = new JPanel(new FlowLayout(FlowLayout.CENTER));
      verificarEmprestimos.add(verificarEmprestimoButton);
      geralPanel.add(verificarEmprestimos);

      columnPanel.add(geralPanel);
      columnPanel.add(Box.createVerticalStrut(10));



final JPanel alunoManagerPanel = new JPanel();
      alunoManagerPanel.setLayout(new BoxLayout(alunoManagerPanel, BoxLayout.Y_AXIS));
      alunoManagerPanel.setBorder(BorderFactory.createLineBorder(java.awt.Color.gray));

      final JButton cadastrarAlunoButton = new JButton("Cadastrar novo aluno");
      cadastrarAlunoButton.addActionListener(action -> mostrarPanel(
        novaTela("Cadastrar Aluno", UsuarioMainGUI.cadastrarPanel(banco, Tipo.ALUNO))
      ));
      final JPanel cadastrarAlunoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
      cadastrarAlunoPanel.add(cadastrarAlunoButton);
      alunoManagerPanel.add(cadastrarAlunoPanel);

      final JButton editarAlunoButton = new JButton("Editar dados do aluno");
      editarAlunoButton.addActionListener(action -> mostrarPanel(
        novaTela("Editar Aluno", UsuarioMainGUI.editarPanel(banco, Tipo.ALUNO))
      ));
      final JPanel editarAlunoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
      editarAlunoPanel.add(editarAlunoButton);
      alunoManagerPanel.add(editarAlunoPanel);

      final JButton excluirAlunoButton = new JButton("Excluir dados do Aluno");
      excluirAlunoButton.addActionListener(action -> mostrarPanel(
        novaTela("Excluir Aluno", UsuarioMainGUI.excluirPanel(banco, Tipo.ALUNO))
      ));
      final JPanel excluirAlunoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
      excluirAlunoPanel.add(excluirAlunoButton);
      alunoManagerPanel.add(excluirAlunoPanel);

      columnPanel.add(alunoManagerPanel);
      columnPanel.add(Box.createVerticalStrut(10));



      final JPanel professorManagerPanel = new JPanel();
      professorManagerPanel.setLayout(new BoxLayout(professorManagerPanel, BoxLayout.Y_AXIS));
      professorManagerPanel.setBorder(BorderFactory.createLineBorder(java.awt.Color.gray));

      final JButton cadastrarProfessorButton = new JButton("Cadastrar novo professor");
      cadastrarProfessorButton.addActionListener(action -> mostrarPanel(
        novaTela("Cadastrar Professor", UsuarioMainGUI.cadastrarPanel(banco, Tipo.PROFESSOR))
      ));
      final JPanel cadastrarProfessorPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
      cadastrarProfessorPanel.add(cadastrarProfessorButton);
      professorManagerPanel.add(cadastrarProfessorPanel);

      final JButton editarProfessorButton = new JButton("Editar dados do professor");
      editarProfessorButton.addActionListener(action -> mostrarPanel(
        novaTela("Editar Professor", UsuarioMainGUI.editarPanel(banco, Tipo.PROFESSOR))
      ));
      final JPanel editarProfessorPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
      editarProfessorPanel.add(editarProfessorButton);
      professorManagerPanel.add(editarProfessorPanel);

      final JButton excluirProfessorButton = new JButton("Excluir dados do professor");
      excluirProfessorButton.addActionListener(action -> mostrarPanel(
        novaTela("Excluir Professor", UsuarioMainGUI.excluirPanel(banco, Tipo.PROFESSOR))
      ));
      final JPanel excluirProfessorPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
      excluirProfessorPanel.add(excluirProfessorButton);
      professorManagerPanel.add(excluirProfessorPanel);

      columnPanel.add(professorManagerPanel);
      columnPanel.add(Box.createVerticalStrut(10));



      final JPanel livroManagerPanel = new JPanel();
      livroManagerPanel.setLayout(new BoxLayout(livroManagerPanel, BoxLayout.Y_AXIS));
      livroManagerPanel.setBorder(BorderFactory.createLineBorder(java.awt.Color.gray));

      final JButton cadastrarLivroButton = new JButton("Cadastrar novo livro");
      cadastrarLivroButton.addActionListener(action -> mostrarPanel(
        novaTela("Cadastrar Livro", LivroMainGUI.cadastrarPanel(banco))
      ));
      final JPanel cadastrarLivroPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
      cadastrarLivroPanel.add(cadastrarLivroButton);
      livroManagerPanel.add(cadastrarLivroPanel);

      final JButton editarLivroButton = new JButton("Editar dados do livro");
      editarLivroButton.addActionListener(action -> mostrarPanel(
        novaTela("Editar Livro", LivroMainGUI.editarPanel(banco))
      ));
      final JPanel editarLivroPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
      editarLivroPanel.add(editarLivroButton);
      livroManagerPanel.add(editarLivroPanel);

      final JButton excluirLivroButton = new JButton("Excluir dados do livro");
      excluirLivroButton.addActionListener(action -> mostrarPanel(
        novaTela("Excluir Livro", LivroMainGUI.excluirPanel(banco))
      ));
      final JPanel excluirLivroPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
      excluirLivroPanel.add(excluirLivroButton);
      livroManagerPanel.add(excluirLivroPanel);

      final JButton exibirCatalogoButton = new JButton("Exibir catálogo");
      exibirCatalogoButton.addActionListener(action -> mostrarPanel(
        novaTela("Catálogo de Livros", LivroMainGUI.catalogoPanel(banco))
      ));
      final JPanel exibirCatalogo = new JPanel(new FlowLayout(FlowLayout.CENTER));
      exibirCatalogo.add(exibirCatalogoButton);
      livroManagerPanel.add(exibirCatalogo);

      columnPanel.add(livroManagerPanel);
    } else {
      columnPanel.add(geralPanel);
    }

    final JPanel wrapperPanel = new JPanel(new GridBagLayout());
    wrapperPanel.add(columnPanel);

    menuPrincipalScrollPane = new JScrollPane(wrapperPanel);
    menuPrincipalScrollPane.setBorder(null);
    menuPrincipalScrollPane.getVerticalScrollBar().setUnitIncrement(16);

    frame.add(menuPrincipalScrollPane, BorderLayout.CENTER);
    frame.setVisible(true);
  }

  private void mostrarPanel(final JPanel panel) {
    frame.getContentPane().removeAll();
    frame.add(panel);
    frame.revalidate();
    frame.repaint();
  }

  private void voltarMenuPrincipal() {
    frame.getContentPane().removeAll();
    frame.add(menuPrincipalScrollPane);
    frame.revalidate();
    frame.repaint();
  }

  private JPanel novaTela(final String titulo, final JPanel conteudo) {
    final JPanel telaPanel = new JPanel(new BorderLayout(10, 10));
    telaPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    final JPanel topo = new JPanel(new BorderLayout());
    final JButton voltarButton = new JButton("Voltar");
    voltarButton.addActionListener(event -> voltarMenuPrincipal());

    topo.add(voltarButton, BorderLayout.WEST);
    topo.add(new JLabel(titulo, SwingConstants.CENTER), BorderLayout.CENTER);

    telaPanel.add(topo, BorderLayout.NORTH);
    telaPanel.add(conteudo, BorderLayout.CENTER);

    return telaPanel;
  }
}
