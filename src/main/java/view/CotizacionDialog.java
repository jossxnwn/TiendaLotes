package view;

import model.ArticuloColeccionable;
import model.Demanda;
import model.Rareza;
import model.Tamano;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CotizacionDialog extends JDialog {

    private final JTextField txtEnvioGlobal;
    private final JPanel panelContenedorFilas;
    private final List<FilaProductoPanel> listaDeFilas;
    private final TPVFrame ventanaPadre;

    public CotizacionDialog(TPVFrame parent) {
        super(parent, "Calculadora de Lotes (WhatsApp)", true);
        this.ventanaPadre = parent;
        this.listaDeFilas = new ArrayList<>();

        setSize(850, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(240, 245, 250));

        JPanel panelNorte = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        panelNorte.setBackground(new Color(240, 245, 250));

        JLabel lblEnvio = new JLabel("Costo de Envío del Lote Total (USD $):");
        lblEnvio.setFont(new Font("Arial", Font.BOLD, 14));
        txtEnvioGlobal = new JTextField("0.00", 10);
        txtEnvioGlobal.setFont(new Font("Arial", Font.BOLD, 14));

        panelNorte.add(lblEnvio);
        panelNorte.add(txtEnvioGlobal);
        add(panelNorte, BorderLayout.NORTH);

        panelContenedorFilas = new JPanel();
        panelContenedorFilas.setLayout(new BoxLayout(panelContenedorFilas, BoxLayout.Y_AXIS));
        panelContenedorFilas.setBackground(Color.WHITE);

        JScrollPane scrollFilas = new JScrollPane(panelContenedorFilas);
        scrollFilas.setBorder(BorderFactory.createTitledBorder("Productos del Lote"));
        add(scrollFilas, BorderLayout.CENTER);

        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        panelSur.setBackground(new Color(240, 245, 250));

        JButton btnAgregarFila = new JButton("+ Agregar Producto");
        btnAgregarFila.setBackground(new Color(200, 255, 200));

        JButton btnFinalizar = new JButton("Finalizar y Enviar a Factura");
        btnFinalizar.setBackground(new Color(200, 220, 255));
        btnFinalizar.setFont(new Font("Arial", Font.BOLD, 12));

        panelSur.add(btnAgregarFila);
        panelSur.add(btnFinalizar);
        add(panelSur, BorderLayout.SOUTH);

        btnAgregarFila.addActionListener(e -> agregarNuevaFila());
        btnFinalizar.addActionListener(e -> procesarCotizacion());

        agregarNuevaFila();
    }

    private void agregarNuevaFila() {
        FilaProductoPanel nuevaFila = new FilaProductoPanel(this);
        listaDeFilas.add(nuevaFila);
        panelContenedorFilas.add(nuevaFila);
        panelContenedorFilas.revalidate();
        panelContenedorFilas.repaint();
    }

    public void eliminarFila(FilaProductoPanel fila) {
        listaDeFilas.remove(fila);
        panelContenedorFilas.remove(fila);
        panelContenedorFilas.revalidate();
        panelContenedorFilas.repaint();
    }

    private void procesarCotizacion() {
        if (listaDeFilas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Añade al menos un producto.");
            return;
        }

        try {
            double envioTotal = Double.parseDouble(txtEnvioGlobal.getText().replace(",", ".").trim());
            double envioProporcional = envioTotal / listaDeFilas.size();

            for (FilaProductoPanel fila : listaDeFilas) {
                String nombre = fila.txtNombre.getText().trim();
                double precioBase = Double.parseDouble(fila.txtPrecio.getText().replace(",", ".").trim());
                Rareza rareza = (Rareza) fila.cbRareza.getSelectedItem();
                Tamano tamano = (Tamano) fila.cbTamano.getSelectedItem();
                Demanda demanda = (Demanda) fila.cbDemanda.getSelectedItem();

                ArticuloColeccionable artVirtual = new ArticuloColeccionable(
                        nombre, precioBase, envioProporcional, rareza, tamano, demanda
                );
                ventanaPadre.agregarAlTicket(artVirtual);
            }

            this.dispose();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Revisa que el Envío Global y los Precios Base sean números válidos.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    class FilaProductoPanel extends JPanel {
        JTextField txtNombre, txtPrecio;
        JComboBox<Rareza> cbRareza;
        JComboBox<Tamano> cbTamano;
        JComboBox<Demanda> cbDemanda;

        public FilaProductoPanel(CotizacionDialog ventanaDialogo) {
            setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));
            setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
            setBackground(Color.WHITE);

            txtNombre = new JTextField("Nombre Peluche", 12);
            txtPrecio = new JTextField("0.00", 5);
            cbRareza = new JComboBox<>(Rareza.values());
            cbTamano = new JComboBox<>(Tamano.values());
            cbDemanda = new JComboBox<>(Demanda.values());

            JButton btnEliminar = new JButton("X");
            btnEliminar.setBackground(new Color(255, 150, 150));
            btnEliminar.setToolTipText("Eliminar esta fila");
            btnEliminar.addActionListener(e -> ventanaDialogo.eliminarFila(this));

            add(new JLabel("Producto:"));
            add(txtNombre);
            add(new JLabel("Precio Base (USD $):"));
            add(txtPrecio);
            add(cbRareza);
            add(cbTamano);
            add(cbDemanda);
            add(btnEliminar);
        }
    }
}
