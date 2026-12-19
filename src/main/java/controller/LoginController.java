package controller;

import view.LoginFrame;
import view.TPVFrame;

import javax.swing.JOptionPane;
import java.awt.event.ActionEvent;

public class LoginController {

    private final LoginFrame vistaLogin;

    public LoginController(LoginFrame vistaLogin) {
        this.vistaLogin = vistaLogin;
        this.vistaLogin.getBtnEntrar().addActionListener(this::validarAcceso);
    }

    private void validarAcceso(ActionEvent e) {
        String usuario = vistaLogin.getUsuario();
        String password = vistaLogin.getPassword();

        if (usuario.equals("admin") && password.equals("1234")) {
            vistaLogin.dispose();

            TPVFrame tpv = new TPVFrame();
            InventarioController controladorBD = new InventarioController();
            tpv.setControlador(controladorBD);
            tpv.dibujarBotonesProductos(controladorBD.getInventario());
            tpv.setVisible(true);
        } else {
            JOptionPane.showMessageDialog(vistaLogin, "Credenciales incorrectas", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}