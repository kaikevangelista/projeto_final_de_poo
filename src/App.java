import view.*;
import model.*;
import database.Banco;

/* java -classpath ".:../libs/sqlite-jdbc-3.47.1.0.jar"  App.java */

public class App {
  public static void main(String[] args) {
    final Banco dtbs = new Banco();

    final LoginGUI loginGUI = new LoginGUI(dtbs);
    final Usuario usuario = loginGUI.getUsuario();

    if (usuario == null) {
      dtbs.desconectar();

      return;
    }

    final MainGUI mainGUI = new MainGUI(dtbs, usuario);
  }
}
