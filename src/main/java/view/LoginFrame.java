package view;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final JTextField txtUsuario;
    private final JPasswordField txtPassword;
    private final JButton btnEntrar;

    public LoginFrame() {
        setTitle("Sistema de Inventario - Chiikawa");
        setSize(350, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel panelCentral = new JPanel(new GridLayout(3, 2, 10, 10));
        panelCentral.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panelCentral.add(new JLabel("Usuario:"));
        txtUsuario = new JTextField();
        panelCentral.add(txtUsuario);

        panelCentral.add(new JLabel("Contraseña:"));
        txtPassword = new JPasswordField();
        panelCentral.add(txtPassword);

        btnEntrar = new JButton("Entrar");
        getRootPane().setDefaultButton(btnEntrar);

        add(panelCentral, BorderLayout.CENTER);

        JPanel panelInferior = new JPanel();
        panelInferior.add(btnEntrar);
        add(panelInferior, BorderLayout.SOUTH);
    }

    public String getUsuario() {
        return txtUsuario.getText();
    }

    public String getPassword() {
        return new String(txtPassword.getPassword());
    }

    public JButton getBtnEntrar() {
        return btnEntrar;
    }
}
