package view;

import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.swing.*;
import java.awt.*;

public class ConfigDialog extends JDialog {

    public static String impresoraSeleccionada = "Ninguna (Solo guardar PDF)";
    public static double tipoCambio = 3.647;
    public static double feeJpfans = 5.0;

    public ConfigDialog(JFrame parent) {
        super(parent, "Configuración del Sistema", true);
        setSize(450, 250);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        JPanel panelCentral = new JPanel(new GridLayout(3, 2, 10, 10));
        panelCentral.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panelCentral.setBackground(Color.WHITE);

        JTextField txtTipoCambio = new JTextField(String.valueOf(tipoCambio));
        JTextField txtFeeJpfans = new JTextField(String.valueOf(feeJpfans));
        panelCentral.add(new JLabel("Tipo de cambio (S/ por USD):"));
        panelCentral.add(txtTipoCambio);
        panelCentral.add(new JLabel("Fee JPFans (USD):"));
        panelCentral.add(txtFeeJpfans);

        JComboBox<String> comboImpresoras = new JComboBox<>();
        comboImpresoras.addItem("Ninguna (Solo guardar PDF)");

        PrintService[] impresoras = PrintServiceLookup.lookupPrintServices(null, null);
        for (PrintService imp : impresoras) {
            comboImpresoras.addItem(imp.getName());
        }

        comboImpresoras.setSelectedItem(impresoraSeleccionada);
        panelCentral.add(new JLabel("Impresora para emitir boletas:"));
        panelCentral.add(comboImpresoras);

        JButton btnGuardar = new JButton("Guardar Configuración");
        btnGuardar.setBackground(new Color(200, 255, 200));

        btnGuardar.addActionListener(e -> {
            double nuevoTipoCambio;
            double nuevoFeeJpfans;
            try {
                nuevoTipoCambio = Double.parseDouble(txtTipoCambio.getText().replace(",", ".").trim());
                nuevoFeeJpfans = Double.parseDouble(txtFeeJpfans.getText().replace(",", ".").trim());
                if (!Double.isFinite(nuevoTipoCambio) || !Double.isFinite(nuevoFeeJpfans)) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "El tipo de cambio y el fee deben ser números válidos.",
                        "Error de Formato",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            tipoCambio = nuevoTipoCambio;
            feeJpfans = nuevoFeeJpfans;
            impresoraSeleccionada = comboImpresoras.getSelectedItem().toString();
            JOptionPane.showMessageDialog(this, "Configuración guardada correctamente.");
            this.dispose();
        });

        add(panelCentral, BorderLayout.CENTER);

        JPanel panelSur = new JPanel();
        panelSur.setBackground(Color.WHITE);
        panelSur.add(btnGuardar);
        add(panelSur, BorderLayout.SOUTH);
    }
}
