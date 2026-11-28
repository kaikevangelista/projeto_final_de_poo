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
import database.Banco;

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
      final JPanel cadastrarEmprestimoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
      cadastrarEmprestimoPanel.add(new JButton("Cadastrar empréstimo"));
      geralPanel.add(cadastrarEmprestimoPanel);

      columnPanel.add(geralPanel);
      columnPanel.add(Box.createVerticalStrut(10));


      final JPanel alunoManagerPanel = new JPanel();
      alunoManagerPanel.setLayout(new BoxLayout(alunoManagerPanel, BoxLayout.Y_AXIS));
      alunoManagerPanel.setBorder(BorderFactory.createLineBorder(java.awt.Color.gray));

      final JPanel cadastrarAlunoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
      cadastrarAlunoPanel.add(new JButton("Cadastrar novo aluno"));
      alunoManagerPanel.add(cadastrarAlunoPanel);

      final JPanel editarAlunoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
      editarAlunoPanel.add(new JButton("Editar dados do aluno"));

      alunoManagerPanel.add(editarAlunoPanel);

      final JPanel verificarEmprestimosAlunoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
      verificarEmprestimosAlunoPanel.add(new JButton("Verificar empréstimos do aluno"));
      alunoManagerPanel.add(verificarEmprestimosAlunoPanel);

      final JPanel excluirAlunoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
      excluirAlunoPanel.add(new JButton("Excluir dados do Aluno"));
      alunoManagerPanel.add(excluirAlunoPanel);

      columnPanel.add(alunoManagerPanel);
      columnPanel.add(Box.createVerticalStrut(10));



      final JPanel professorManagerPanel = new JPanel();
      professorManagerPanel.setLayout(new BoxLayout(professorManagerPanel, BoxLayout.Y_AXIS));
      professorManagerPanel.setBorder(BorderFactory.createLineBorder(java.awt.Color.gray));

      final JPanel cadastrarProfessorPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
      cadastrarProfessorPanel.add(new JButton("Cadastrar novo professor"));
      professorManagerPanel.add(cadastrarProfessorPanel);

      final JPanel editarProfessorPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
      editarProfessorPanel.add(new JButton("Editar dados do professor"));
      professorManagerPanel.add(editarProfessorPanel);

      final JPanel verificarEmprestimosProfessorPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
      verificarEmprestimosProfessorPanel.add(new JButton("Verificar empréstimos do professor"));
      professorManagerPanel.add(verificarEmprestimosProfessorPanel);

      final JPanel excluirProfessorPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
      excluirProfessorPanel.add(new JButton("Excluir dados do professor"));
      professorManagerPanel.add(excluirProfessorPanel);

      columnPanel.add(professorManagerPanel);
      columnPanel.add(Box.createVerticalStrut(10));



      final JPanel livroManagerPanel = new JPanel();
      livroManagerPanel.setLayout(new BoxLayout(livroManagerPanel, BoxLayout.Y_AXIS));
      livroManagerPanel.setBorder(BorderFactory.createLineBorder(java.awt.Color.gray));

      final JPanel cadastrarLivroPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
      cadastrarLivroPanel.add(new JButton("Cadastrar novo livro"));
      livroManagerPanel.add(cadastrarLivroPanel);

      final JPanel editarLivroPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
      editarLivroPanel.add(new JButton("Editar dados do livro"));
      livroManagerPanel.add(editarLivroPanel);

      final JPanel exibirCatalogo = new JPanel(new FlowLayout(FlowLayout.CENTER));
      exibirCatalogo.add(new JButton("Exibir catálogo"));
      livroManagerPanel.add(exibirCatalogo);

      final JPanel excluirLivroPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
      excluirLivroPanel.add(new JButton("Excluir dados do livro"));
      livroManagerPanel.add(excluirLivroPanel);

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
