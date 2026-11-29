package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import database.Banco;
import model.LivroManager;

public class LivroMainGUI {
  private static final String[] COLUNAS_LIVRO = {
    "ID", "Título", "Autor", "ISBN", "Total", "Disponíveis", "Emprestados"
  };

  private static DefaultTableModel createTableModel(final String[] columns) {
    return new DefaultTableModel(columns, 0) {
      @Override
      public boolean isCellEditable(final int row, final int column) {
        return false;
      }
    };
  }

  private static void carregarCatalogo(final Banco dtbs, final String filtro, final DefaultTableModel model, final JPanel parent) {
    model.setRowCount(0);
    try {
      final ArrayList<Object[]> rows = LivroManager.listarCatalogo(dtbs, filtro);
      for (final Object[] row : rows) model.addRow(row);
    } catch (final SQLException e) {
      JOptionPane.showMessageDialog(parent, "Erro ao carregar catálogo: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
    }
  }

  public static JPanel cadastrarPanel(final Banco dtbs) {
    final JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    final JPanel formPanel = new JPanel(new GridLayout(5, 2, 8, 8));

    final JTextField tituloField = new JTextField(20);
    final JTextField autorField = new JTextField(20);
    final JTextField isbnField = new JTextField(20);
    final JSpinner quantidadeSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    final JButton cadastrarButton = new JButton("Cadastrar");

    formPanel.add(new JLabel("Título:"));
    formPanel.add(tituloField);

    formPanel.add(new JLabel("Autor:"));
    formPanel.add(autorField);

    formPanel.add(new JLabel("ISBN (13 dígitos):"));
    formPanel.add(isbnField);

    formPanel.add(new JLabel("Quantidade de exemplares:"));
    formPanel.add(quantidadeSpinner);

    formPanel.add(new JLabel());
    formPanel.add(cadastrarButton);

    cadastrarButton.addActionListener(event -> {
      final String titulo = tituloField.getText().trim();
      final String autor = autorField.getText().trim();
      final String isbn = isbnField.getText().trim();
      final int quantidade = (int) quantidadeSpinner.getValue();

      if (titulo.isBlank() || autor.isBlank() || isbn.length() != 13) {
        JOptionPane.showMessageDialog(panel, "Preencha todos os campos corretamente (ISBN deve ter 13 caracteres).", "Aviso", JOptionPane.WARNING_MESSAGE);
        return;
      }

      try {
        if (LivroManager.cadastrar(dtbs, titulo, autor, isbn, quantidade)) {
          JOptionPane.showMessageDialog(
            panel,
            "Livro cadastrado com " + quantidade + " exemplar(es)!",
            "Sucesso",
            JOptionPane.INFORMATION_MESSAGE
          );
          tituloField.setText("");
          autorField.setText("");
          isbnField.setText("");
          quantidadeSpinner.setValue(1);
        }
      } catch (final SQLException e) {
        JOptionPane.showMessageDialog(panel, "Erro ao cadastrar: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
      }
    });

    panel.add(formPanel);
    return panel;
  }

  public static JPanel editarPanel(final Banco dtbs) {
    final JPanel panel = new JPanel(new BorderLayout(10, 10));
    final DefaultTableModel model = createTableModel(COLUNAS_LIVRO);

    final JTable table = new JTable(model);
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    table.getTableHeader().setReorderingAllowed(false);

    carregarCatalogo(dtbs, "", model, panel);

    final int[] idSelecionado = {-1};

    final JPanel formContainer = new JPanel(new FlowLayout(FlowLayout.CENTER));
    final JPanel formPanel = new JPanel(new GridLayout(5, 2, 8, 6));

    final JTextField tituloField = new JTextField(20);
    final JTextField autorField = new JTextField(20);
    final JTextField isbnField = new JTextField(20);
    final JSpinner adicionarExemplaresSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 999, 1));
    final JButton salvarButton = new JButton("Salvar Alterações");

    formPanel.add(new JLabel("Título:"));
    formPanel.add(tituloField);

    formPanel.add(new JLabel("Autor:"));
    formPanel.add(autorField);

    formPanel.add(new JLabel("ISBN (13 dígitos):"));
    formPanel.add(isbnField);

    formPanel.add(new JLabel("Adicionar novos exemplares:"));
    formPanel.add(adicionarExemplaresSpinner);

    formPanel.add(new JLabel());
    formPanel.add(salvarButton);
    formContainer.add(formPanel);

    table.getSelectionModel().addListSelectionListener(event -> {
      if (event.getValueIsAdjusting()) return;
      final int row = table.getSelectedRow();
      if (row == -1) return;

      idSelecionado[0] = (int) model.getValueAt(row, 0);
      tituloField.setText(model.getValueAt(row, 1).toString());
      autorField.setText(model.getValueAt(row, 2).toString());
      isbnField.setText(model.getValueAt(row, 3).toString());
      adicionarExemplaresSpinner.setValue(0);
    });

    salvarButton.addActionListener(event -> {
      if (idSelecionado[0] == -1) {
        JOptionPane.showMessageDialog(panel, "Selecione um livro na tabela para editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
        return;
      }

      final String titulo = tituloField.getText().trim();
      final String autor = autorField.getText().trim();
      final String isbn = isbnField.getText().trim();
      final int novosExemplares = (int) adicionarExemplaresSpinner.getValue();

      if (titulo.isBlank() || autor.isBlank() || isbn.length() != 13) {
        JOptionPane.showMessageDialog(panel, "Preencha os campos obrigatórios corretamente (ISBN deve ter 13 caracteres).", "Aviso", JOptionPane.WARNING_MESSAGE);
        return;
      }

      try {
        if (LivroManager.editar(dtbs, idSelecionado[0], titulo, autor, isbn, novosExemplares)) {
          JOptionPane.showMessageDialog(panel, "Dados do livro atualizados com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
          idSelecionado[0] = -1;
          tituloField.setText("");
          autorField.setText("");
          isbnField.setText("");
          adicionarExemplaresSpinner.setValue(0);
          carregarCatalogo(dtbs, "", model, panel);
        }
      } catch (final SQLException e) {
        JOptionPane.showMessageDialog(panel, "Erro ao editar: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
      }
    });

    panel.add(new JScrollPane(table), BorderLayout.CENTER);
    panel.add(formContainer, BorderLayout.SOUTH);

    return panel;
  }

  public static JPanel excluirPanel(final Banco dtbs) {
    final JPanel panel = new JPanel(new BorderLayout(10, 10));
    final DefaultTableModel model = createTableModel(COLUNAS_LIVRO);

    final JTable table = new JTable(model);
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    table.getTableHeader().setReorderingAllowed(false);

    carregarCatalogo(dtbs, "", model, panel);

    final JButton excluirButton = new JButton("Excluir Selecionado");
    excluirButton.addActionListener(event -> {
      final int row = table.getSelectedRow();
      if (row == -1) {
        JOptionPane.showMessageDialog(panel, "Selecione um livro na tabela para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
        return;
      }

      final int id = (int) model.getValueAt(row, 0);
      final String titulo = model.getValueAt(row, 1).toString();

      final int confirm = JOptionPane.showConfirmDialog(
        panel,
        "Deseja realmente excluir o livro \"" + titulo + "\" e todos os seus exemplares?",
        "Confirmar Exclusão",
        JOptionPane.YES_NO_OPTION
      );
      if (confirm != JOptionPane.YES_OPTION) return;

      try {
        if (LivroManager.excluir(dtbs, id)) {
          JOptionPane.showMessageDialog(panel, "Livro excluído com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
          carregarCatalogo(dtbs, "", model, panel);
        }
      } catch (final SQLException e) {
        JOptionPane.showMessageDialog(panel, "Erro ao excluir: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
      }
    });

    final JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    bottomPanel.add(excluirButton);

    panel.add(new JScrollPane(table), BorderLayout.CENTER);
    panel.add(bottomPanel, BorderLayout.SOUTH);

    return panel;
  }

  public static JPanel catalogoPanel(final Banco dtbs) {
    final JPanel panel = new JPanel(new BorderLayout(10, 10));

    final JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    final JTextField searchField = new JTextField(22);
    final JButton buscarButton = new JButton("Buscar");
    final JButton limparButton = new JButton("Mostrar Todos");

    searchPanel.add(new JLabel("Filtrar (Título, Autor ou ISBN):"));
    searchPanel.add(searchField);
    searchPanel.add(buscarButton);
    searchPanel.add(limparButton);

    final DefaultTableModel livrosModel = createTableModel(COLUNAS_LIVRO);
    final JTable livrosTable = new JTable(livrosModel);
    livrosTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    livrosTable.getTableHeader().setReorderingAllowed(false);

    final DefaultTableModel exemplaresModel = createTableModel(new String[] {"ID do Exemplar", "Status"});
    final JTable exemplaresTable = new JTable(exemplaresModel);
    exemplaresTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    exemplaresTable.getTableHeader().setReorderingAllowed(false);

    final JPanel exemplaresPanel = new JPanel(new BorderLayout(4, 4));
    final JLabel exemplaresLabel = new JLabel("Selecione um livro acima para ver os IDs dos exemplares:");
    exemplaresPanel.add(exemplaresLabel, BorderLayout.NORTH);
    exemplaresPanel.add(new JScrollPane(exemplaresTable), BorderLayout.CENTER);

    carregarCatalogo(dtbs, "", livrosModel, panel);

    livrosTable.getSelectionModel().addListSelectionListener(event -> {
      if (event.getValueIsAdjusting()) return;
      final int row = livrosTable.getSelectedRow();
      exemplaresModel.setRowCount(0);

      if (row == -1) {
        exemplaresLabel.setText("Selecione um livro acima para ver os IDs dos exemplares:");
        return;
      }

      final int livroID = (int) livrosModel.getValueAt(row, 0);
      final String titulo = livrosModel.getValueAt(row, 1).toString();
      exemplaresLabel.setText("Exemplares de \"" + titulo + "\":");

      try {
        final ArrayList<Object[]> exemplares = LivroManager.listarExemplares(dtbs, livroID);
        for (final Object[] ex : exemplares) exemplaresModel.addRow(ex);
      } catch (final SQLException e) {
        JOptionPane.showMessageDialog(panel, "Erro ao carregar exemplares: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
      }
    });

    buscarButton.addActionListener(event -> {
      exemplaresModel.setRowCount(0);
      exemplaresLabel.setText("Selecione um livro acima para ver os IDs dos exemplares:");
      carregarCatalogo(dtbs, searchField.getText(), livrosModel, panel);
    });

    limparButton.addActionListener(event -> {
      searchField.setText("");
      exemplaresModel.setRowCount(0);
      exemplaresLabel.setText("Selecione um livro acima para ver os IDs dos exemplares:");
      carregarCatalogo(dtbs, "", livrosModel, panel);
    });

    final JSplitPane splitPane = new JSplitPane(
      JSplitPane.VERTICAL_SPLIT,
      new JScrollPane(livrosTable),
      exemplaresPanel
    );
    splitPane.setResizeWeight(0.65);

    panel.add(searchPanel, BorderLayout.NORTH);
    panel.add(splitPane, BorderLayout.CENTER);

    return panel;
  }
}