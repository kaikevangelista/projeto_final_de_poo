package view;

import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.BorderLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import database.Banco;
import model.Emprestimo;

public class GeneralMainGUI {
  private static DefaultTableModel createTableModel(final String[] columns) {
    return new DefaultTableModel(columns, 0) {
      @Override public boolean isCellEditable(final int row, int columns) { return false; }
    };
  }

  public static JPanel mostrarEmprestimosPanel(final Banco dtbs, final String cpf) {
    final JPanel panel = new JPanel(new BorderLayout(10, 10));
    final String[] columns = {"ID Empréstimo", "ID Exemplar", "Livro", "Data Empréstimo", "Data Prevista"};

    final DefaultTableModel model = createTableModel(columns);

    try {
      final ArrayList<Object[]> rows = Emprestimo.getEmprestimos(dtbs, cpf);
      for (final Object[] row : rows) model.addRow(row); 
    } catch (final SQLException e) { System.out.println("Erro ao buscar empréstimo: " + e); }

    final JTable table = new JTable(model);
    panel.add(new JScrollPane(table), BorderLayout.CENTER);

    return panel;
  }



  public static JPanel quitarEmprestimosPanel(final Banco dtbs, final String cpf) {
    final JPanel panel = new JPanel(new BorderLayout(10, 10));
    final String[] columns = {"ID Empréstimo", "ID Exemplar", "Livro", "Data Empréstimo", "Data Prevista"};

    final DefaultTableModel model = createTableModel(columns);

    try {
      final ArrayList<Object[]> rows = Emprestimo.getEmprestimos(dtbs, cpf);
      for (final Object[] row : rows) model.addRow(row);
    } catch (final SQLException e) {
      JOptionPane.showMessageDialog(panel, "Erro ao buscar empréstimos: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
    }

    final JTable table = new JTable(model);
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    table.getTableHeader().setReorderingAllowed(false);
    panel.add(new JScrollPane(table), BorderLayout.CENTER);

    final JButton quitarButton = new JButton("Quitar Exemplar Selecionado");
    quitarButton.addActionListener(event -> {
      final int selectedRow = table.getSelectedRow();
      if (selectedRow == -1) {
        JOptionPane.showMessageDialog(panel, "Selecione um empréstimo na tabela para quitar.", "Aviso", JOptionPane.WARNING_MESSAGE);
        return;
      }

      final int emprestimoID = (int) model.getValueAt(selectedRow, 0);
      final int exemplarID = (int) model.getValueAt(selectedRow, 1);
      final String titulo = (String) model.getValueAt(selectedRow, 2);

      final int confirm = JOptionPane.showConfirmDialog(
        panel,
        "Confirmar devolução do exemplar #" + exemplarID + " (" + titulo + ")?",
        "Quitar Empréstimo",
        JOptionPane.YES_NO_OPTION
      );

      if (confirm != JOptionPane.YES_OPTION) return;

      try {
        Emprestimo.quitarExemplar(dtbs, emprestimoID, exemplarID);
        model.removeRow(selectedRow);
        JOptionPane.showMessageDialog(panel, "Exemplar quitado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
      } catch (final SQLException e) {
        JOptionPane.showMessageDialog(panel, "Erro ao quitar exemplar: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
      }
    });

    final JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    footerPanel.add(quitarButton);
    panel.add(footerPanel, BorderLayout.SOUTH);

    return panel;
  }

  public static JPanel historicoPanel(final Banco dtbs, final String cpf) {
    final JPanel panel = new JPanel(new BorderLayout(10, 10));
    final String[] columns = {"ID Empréstimo", "ID Exemplar", "Livro", "Data Empréstimo", "Data Prevista", "Data Devolução"};

    final DefaultTableModel model = createTableModel(columns);

    try {
      final ArrayList<Object[]> rows = Emprestimo.getHistorico(dtbs, cpf);
      for (final Object[] row : rows) model.addRow(row);
    } catch (final SQLException e) {
      JOptionPane.showMessageDialog(panel, "Erro ao buscar histórico: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
    }

    final JTable table = new JTable(model);
    table.getTableHeader().setReorderingAllowed(false);
    panel.add(new JScrollPane(table), BorderLayout.CENTER);

    return panel;
  }

  public static JPanel verificarEmprestimosUsuarioPanel(final Banco dtbs) {
    final JPanel panel = new JPanel(new BorderLayout(10, 10));
    final String[] columns = {"ID Empréstimo", "CPF", "Usuário", "ID Exemplar", "Livro", "Data Empréstimo", "Data Prevista", "Data Devolução"};

    final DefaultTableModel model = createTableModel(columns);

    final JPanel buscaPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    final JTextField nomeField = new JTextField(20);
    final JButton buscarButton = new JButton("Buscar");

    buscaPanel.add(new JLabel("Nome do usuário:"));
    buscaPanel.add(nomeField);
    buscaPanel.add(buscarButton);

    buscarButton.addActionListener(event -> {
      final String nome = nomeField.getText().trim();
      
      if (nome.isBlank()) {
        JOptionPane.showMessageDialog(panel, "Digite um nome para buscar.", "Aviso", JOptionPane.WARNING_MESSAGE);

        return;
      }

      model.setRowCount(0);

      try {
        final ArrayList<Object[]> rows = Emprestimo.getEmprestimosPorNome(dtbs, nome);
        for (final Object[] row : rows) model.addRow(row);

        if (rows.isEmpty()) {
          JOptionPane.showMessageDialog(panel, "Nenhum empréstimo encontrado para \"" + nome + "\".", "Resultado", JOptionPane.INFORMATION_MESSAGE);
        }
      } catch (final SQLException e) {
        JOptionPane.showMessageDialog(panel, "Erro ao buscar empréstimos: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
      }
    });

    nomeField.addActionListener(event -> {
      final String nome = nomeField.getText().trim();
      
      if (nome.isBlank()) {
        JOptionPane.showMessageDialog(panel, "Digite um nome para buscar.", "Aviso", JOptionPane.WARNING_MESSAGE);

        return;
      }

      model.setRowCount(0);

      try {
        final ArrayList<Object[]> rows = Emprestimo.getEmprestimosPorNome(dtbs, nome);
        for (final Object[] row : rows) model.addRow(row);

        if (rows.isEmpty()) {
          JOptionPane.showMessageDialog(panel, "Nenhum empréstimo encontrado para \"" + nome + "\".", "Resultado", JOptionPane.INFORMATION_MESSAGE);
        }
      } catch (final SQLException e) {
        JOptionPane.showMessageDialog(panel, "Erro ao buscar empréstimos: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
      }
    });

    final JTable table = new JTable(model);
    table.getTableHeader().setReorderingAllowed(false);

    panel.add(buscaPanel, BorderLayout.NORTH);
    panel.add(new JScrollPane(table), BorderLayout.CENTER);

    return panel;
  }

  public static JPanel cadastrarEmprestimoPanel(final Banco dtbs) {
    final JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    final JPanel formPanel = new JPanel(new GridLayout(4, 2, 8, 8));

    final JTextField cpfField = new JTextField(15);
    final JPasswordField senhaField = new JPasswordField(15);
    final JTextField exemplarField = new JTextField(15);
    final JButton cadastrarButton = new JButton("Cadastrar");

    formPanel.add(new JLabel("CPF do usuário:"));
    formPanel.add(cpfField);

    formPanel.add(new JLabel("Senha do usuário:"));
    formPanel.add(senhaField);

    formPanel.add(new JLabel("Código do exemplar:"));
    formPanel.add(exemplarField);

    formPanel.add(new JLabel());
    formPanel.add(cadastrarButton);

    cadastrarButton.addActionListener(event -> {
      final String cpf = cpfField.getText().trim();
      final String senha = new String(senhaField.getPassword());
      final int exemplarID;

      try {
        exemplarID = Integer.parseInt(exemplarField.getText().trim());
      } catch (final NumberFormatException e) { return; }

      try {
        if (Emprestimo.cadastrarEmprestimo(dtbs, cpf, senha, exemplarID)) {
          JOptionPane.showMessageDialog(panel, "Empréstimo foi realizado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
          cpfField.setText("");
          senhaField.setText("");
          exemplarField.setText("");
        }
      } catch (final SQLException e) {}
    });

    panel.add(formPanel);
    return panel;
  }
}