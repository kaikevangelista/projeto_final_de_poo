package view;

import java.awt.Toolkit;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.sql.SQLException;

import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JTextField;
import javax.swing.JPasswordField;

import model.Usuario;
import database.Banco;

public class LoginGUI {
  private Usuario usuario;

  public LoginGUI(final Banco dtbs) {
    final int dimension  = (Toolkit.getDefaultToolkit().getScreenSize()).height >> 1;

    final JDialog dialog = new JDialog();

    dialog.setTitle("Sistema de Biblioteca Universitária");
    dialog.setSize(dimension, dimension);
    dialog.setLocationRelativeTo(null);
    dialog.setLayout(new GridBagLayout());
    dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

    final JPanel columnPanel = new JPanel();
    columnPanel.setLayout(new BoxLayout(columnPanel, BoxLayout.Y_AXIS));

    final JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    final JLabel titleLabel = new JLabel("Sistema de Biblioteca Universitária");
    titlePanel.add(titleLabel);
    
    final JTextField cpfText = new JTextField(15);

    final JPanel cpfPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    cpfPanel.add(new JLabel("CPF"));
    cpfPanel.add(cpfText);

    final JPasswordField senhaText = new JPasswordField(15);

    final JPanel senhaPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    senhaPanel.add(new JLabel("Senha"));
    senhaPanel.add(senhaText);

    final JButton entrarButton = new JButton("Entrar");

    entrarButton.addActionListener(event -> {
      final String cpf = cpfText.getText();
      final String senha = new String(senhaText.getPassword());

      if (cpf.isBlank() || senha.isBlank()) return;

      try {
        final Usuario usuario = Usuario.autenticarUsuario(dtbs, cpf, senha);

        if (usuario != null) {
          this.usuario = usuario;
          dialog.dispose();
        }
      } catch (SQLException e) { e.printStackTrace(); }
    });

    dialog.getRootPane().setDefaultButton(entrarButton);

    final JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    buttonPanel.add(entrarButton);

    columnPanel.add(titlePanel);
    columnPanel.add(cpfPanel);
    columnPanel.add(senhaPanel);
    columnPanel.add(buttonPanel);

    dialog.add(columnPanel);

    dialog.setModal(true);
    dialog.setVisible(true);
  }

  public Usuario getUsuario() { return usuario; }
}
