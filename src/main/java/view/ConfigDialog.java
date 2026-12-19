package view;

import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.swing.*;
import java.awt.*;

public class ConfigDialog extends JDialog {

    public static String impresoraSeleccionada = "Ninguna (Solo guardar PDF)";

    public ConfigDialog(JFrame parent) {
        super(parent, "Configuración del Sistema", true);
        setSize(400, 200);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        JPanel panelCentral = new JPanel(new GridLayout(3, 1, 10, 10));
        panelCentral.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panelCentral.setBackground(Color.WHITE);

        JLabel lblInfo = new JLabel("Selecciona la impresora para emitir boletas:");
        lblInfo.setFont(new Font("Arial", Font.BOLD, 14));
        panelCentral.add(lblInfo);

        JComboBox<String> comboImpresoras = new JComboBox<>();
        comboImpresoras.addItem("Ninguna (Solo guardar PDF)");

        PrintService[] impresoras = PrintServiceLookup.lookupPrintServices(null, null);
        for (PrintService imp : impresoras) {
            comboImpresoras.addItem(imp.getName());
        }

        comboImpresoras.setSelectedItem(impresoraSeleccionada);
        panelCentral.add(comboImpresoras);

        JButton btnGuardar = new JButton("Guardar Configuración");
        btnGuardar.setBackground(new Color(200, 255, 200));

        btnGuardar.addActionListener(e -> {
            impresoraSeleccionada = comboImpresoras.getSelectedItem().toString();
            JOptionPane.showMessageDialog(this, "Impresora configurada correctamente:\n" + impresoraSeleccionada);
            this.dispose();
        });

        add(panelCentral, BorderLayout.CENTER);

        JPanel panelSur = new JPanel();
        panelSur.setBackground(Color.WHITE);
        panelSur.add(btnGuardar);
        add(panelSur, BorderLayout.SOUTH);
    }
}
