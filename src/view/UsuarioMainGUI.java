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
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import database.Banco;
import model.UsuarioManager;
import model.UsuarioManager.Tipo;

public class UsuarioMainGUI {
  private static DefaultTableModel createTableModel(final String[] columns) {
    return new DefaultTableModel(columns, 0) {
      @Override
      public boolean isCellEditable(final int row, final int column) {
        return false;
      }
    };
  }

  private static void carregarTabela(final Banco dtbs, final Tipo tipo, final DefaultTableModel model, final JPanel parent) {
    model.setRowCount(0);
    try {
      final ArrayList<Object[]> rows = UsuarioManager.listar(dtbs, tipo);
      for (final Object[] row : rows) model.addRow(row);
    } catch (final SQLException e) {
      JOptionPane.showMessageDialog(parent, "Erro ao carregar dados: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
    }
  }

  public static JPanel cadastrarPanel(final Banco dtbs, final Tipo tipo) {
    final JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    final JPanel formPanel = new JPanel(new GridLayout(6, 2, 8, 8));

    final JTextField nomeField = new JTextField(18);
    final JTextField cpfField = new JTextField(18);
    final JPasswordField senhaField = new JPasswordField(18);
    final JTextField extra1Field = new JTextField(18);
    final JTextField extra2Field = new JTextField(18);
    final JButton cadastrarButton = new JButton("Cadastrar");

    formPanel.add(new JLabel("Nome:"));
    formPanel.add(nomeField);

    formPanel.add(new JLabel("CPF (11 dígitos):"));
    formPanel.add(cpfField);

    formPanel.add(new JLabel("Senha:"));
    formPanel.add(senhaField);

    formPanel.add(new JLabel(tipo.labelExtra1 + ":"));
    formPanel.add(extra1Field);

    formPanel.add(new JLabel(tipo.labelExtra2 + ":"));
    formPanel.add(extra2Field);

    formPanel.add(new JLabel());
    formPanel.add(cadastrarButton);

    cadastrarButton.addActionListener(event -> {
      final String nome = nomeField.getText().trim();
      final String cpf = cpfField.getText().trim();
      final String senha = new String(senhaField.getPassword());
      final String extra1 = extra1Field.getText().trim();
      final String extra2 = extra2Field.getText().trim();

      if (nome.isBlank() || cpf.length() != 11 || senha.isBlank() || extra1.isBlank() || extra2.isBlank()) {
        JOptionPane.showMessageDialog(panel, "Preencha todos os campos corretamente (CPF deve ter 11 caracteres).", "Aviso", JOptionPane.WARNING_MESSAGE);
        return;
      }

      try {
        if (UsuarioManager.cadastrar(dtbs, tipo, nome, cpf, senha, extra1, extra2)) {
          JOptionPane.showMessageDialog(panel, tipo.titulo + " cadastrado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
          nomeField.setText("");
          cpfField.setText("");
          senhaField.setText("");
          extra1Field.setText("");
          extra2Field.setText("");
        }
      } catch (final SQLException e) {
        JOptionPane.showMessageDialog(panel, "Erro ao cadastrar: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
      }
    });

    panel.add(formPanel);
    return panel;
  }

  public static JPanel editarPanel(final Banco dtbs, final Tipo tipo) {
    final JPanel panel = new JPanel(new BorderLayout(10, 10));
    final String[] columns = {"ID", "Nome", "CPF", tipo.labelExtra1, tipo.labelExtra2};
    final DefaultTableModel model = createTableModel(columns);

    final JTable table = new JTable(model);
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    table.getTableHeader().setReorderingAllowed(false);

    carregarTabela(dtbs, tipo, model, panel);

    final int[] idSelecionado = {-1};
    final String[] cpfSelecionado = {""};

    final JPanel formContainer = new JPanel(new FlowLayout(FlowLayout.CENTER));
    final JPanel formPanel = new JPanel(new GridLayout(6, 2, 8, 6));

    final JTextField nomeField = new JTextField(18);
    final JTextField cpfField = new JTextField(18);
    final JPasswordField senhaField = new JPasswordField(18);
    final JTextField extra1Field = new JTextField(18);
    final JTextField extra2Field = new JTextField(18);
    final JButton salvarButton = new JButton("Salvar Alterações");

    formPanel.add(new JLabel("Nome:"));
    formPanel.add(nomeField);

    formPanel.add(new JLabel("CPF (11 dígitos):"));
    formPanel.add(cpfField);

    formPanel.add(new JLabel("Nova senha (opcional):"));
    formPanel.add(senhaField);

    formPanel.add(new JLabel(tipo.labelExtra1 + ":"));
    formPanel.add(extra1Field);

    formPanel.add(new JLabel(tipo.labelExtra2 + ":"));
    formPanel.add(extra2Field);

    formPanel.add(new JLabel());
    formPanel.add(salvarButton);
    formContainer.add(formPanel);

    table.getSelectionModel().addListSelectionListener(event -> {
      if (event.getValueIsAdjusting()) return;
      final int row = table.getSelectedRow();
      if (row == -1) return;

      idSelecionado[0] = (int) model.getValueAt(row, 0);
      cpfSelecionado[0] = model.getValueAt(row, 2).toString();
      nomeField.setText(model.getValueAt(row, 1).toString());
      cpfField.setText(cpfSelecionado[0]);
      senhaField.setText("");
      extra1Field.setText(model.getValueAt(row, 3).toString());
      extra2Field.setText(model.getValueAt(row, 4).toString());
    });

    salvarButton.addActionListener(event -> {
      if (idSelecionado[0] == -1) {
        JOptionPane.showMessageDialog(panel, "Selecione um registro na tabela para editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
        return;
      }

      final String nome = nomeField.getText().trim();
      final String cpf = cpfField.getText().trim();
      final String senha = new String(senhaField.getPassword());
      final String extra1 = extra1Field.getText().trim();
      final String extra2 = extra2Field.getText().trim();

      if (nome.isBlank() || cpf.length() != 11 || extra1.isBlank() || extra2.isBlank()) {
        JOptionPane.showMessageDialog(panel, "Preencha os campos obrigatórios corretamente (CPF deve ter 11 caracteres).", "Aviso", JOptionPane.WARNING_MESSAGE);
        return;
      }

      try {
        if (UsuarioManager.editar(dtbs, tipo, idSelecionado[0], nome, cpfSelecionado[0], cpf, senha, extra1, extra2)) {
          JOptionPane.showMessageDialog(panel, "Dados atualizados com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
          idSelecionado[0] = -1;
          cpfSelecionado[0] = "";
          nomeField.setText("");
          cpfField.setText("");
          senhaField.setText("");
          extra1Field.setText("");
          extra2Field.setText("");
          carregarTabela(dtbs, tipo, model, panel);
        }
      } catch (final SQLException e) {
        JOptionPane.showMessageDialog(panel, "Erro ao editar: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
      }
    });

    panel.add(new JScrollPane(table), BorderLayout.CENTER);
    panel.add(formContainer, BorderLayout.SOUTH);

    return panel;
  }

  public static JPanel excluirPanel(final Banco dtbs, final Tipo tipo) {
    final JPanel panel = new JPanel(new BorderLayout(10, 10));
    final String[] columns = {"ID", "Nome", "CPF", tipo.labelExtra1, tipo.labelExtra2};
    final DefaultTableModel model = createTableModel(columns);

    final JTable table = new JTable(model);
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    table.getTableHeader().setReorderingAllowed(false);

    carregarTabela(dtbs, tipo, model, panel);

    final JButton excluirButton = new JButton("Excluir Selecionado");
    excluirButton.addActionListener(event -> {
      final int row = table.getSelectedRow();
      if (row == -1) {
        JOptionPane.showMessageDialog(panel, "Selecione um registro na tabela para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
        return;
      }

      final int id = (int) model.getValueAt(row, 0);
      final String nome = model.getValueAt(row, 1).toString();

      final int confirm = JOptionPane.showConfirmDialog(
        panel,
        "Deseja realmente excluir " + tipo.titulo.toLowerCase() + " \"" + nome + "\"?",
        "Confirmar Exclusão",
        JOptionPane.YES_NO_OPTION
      );
      if (confirm != JOptionPane.YES_OPTION) return;

      try {
        if (UsuarioManager.excluir(dtbs, tipo, id)) {
          JOptionPane.showMessageDialog(panel, tipo.titulo + " excluído com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
          carregarTabela(dtbs, tipo, model, panel);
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
}