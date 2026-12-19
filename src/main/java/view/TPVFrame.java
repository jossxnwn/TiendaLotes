package view;

import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import controller.InventarioController;
import dao.VentaDAO;
import model.ArticuloColeccionable;
import model.Demanda;
import model.Rareza;
import model.Tamano;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.FileOutputStream;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class TPVFrame extends JFrame {

    private final JTable tablaFactura;
    private final DefaultTableModel modeloTabla;
    private final JLabel lblTotal;
    private final JButton btnFacturar;
    private final JButton btnEliminarFila;

    private final JPanel panelProductosGrid;
    private final JTextField txtBuscador;
    private final JComboBox<String> cbRareza, cbTamano, cbDemanda;
    private final JButton btnAgregarProd, btnEliminarProd, btnCotizacion, btnConfig;

    private InventarioController invController;
    private final DecimalFormat formatoPrecio = new DecimalFormat("0.00", new DecimalFormatSymbols(Locale.US));

    public TPVFrame() {
        setTitle("Punto de Venta - Chiikawa Store");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 1. PANEL IZQUIERDO: Orden y Facturación
        JPanel panelIzquierdo = new JPanel(new BorderLayout());
        panelIzquierdo.setPreferredSize(new Dimension(350, 0));
        panelIzquierdo.setBorder(BorderFactory.createTitledBorder("Orden Actual"));

        btnEliminarFila = new JButton("Eliminar Fila Seleccionada");
        btnEliminarFila.setBackground(new Color(255, 150, 150));
        panelIzquierdo.add(btnEliminarFila, BorderLayout.NORTH);

        String[] columnas = {"Cant.", "Artículo", "Precio"};
        modeloTabla = new DefaultTableModel(null, columnas);
        tablaFactura = new JTable(modeloTabla);
        panelIzquierdo.add(new JScrollPane(tablaFactura), BorderLayout.CENTER);

        JPanel panelCobro = new JPanel(new GridLayout(2, 1, 5, 5));
        lblTotal = new JLabel("Total: S/ 0.00", SwingConstants.CENTER);
        lblTotal.setFont(new Font("Arial", Font.BOLD, 24));
        lblTotal.setForeground(Color.BLUE);

        btnFacturar = new JButton("FACTURAR");
        btnFacturar.setBackground(Color.YELLOW);
        btnFacturar.setFont(new Font("Arial", Font.BOLD, 18));

        panelCobro.add(lblTotal);
        panelCobro.add(btnFacturar);
        panelIzquierdo.add(panelCobro, BorderLayout.SOUTH);

        // 2. PANEL SUPERIOR DERECHO: Buscador y Filtros
        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelFiltros.setBorder(BorderFactory.createTitledBorder("Búsqueda y Filtros"));

        panelFiltros.add(new JLabel("Filtrar:"));
        txtBuscador = new JTextField(15);
        panelFiltros.add(txtBuscador);

        cbRareza = new JComboBox<>();
        cbRareza.addItem("Todas las Rarezas");
        for (Rareza r : Rareza.values()) cbRareza.addItem(r.toString());

        cbTamano = new JComboBox<>();
        cbTamano.addItem("Todos los Tamaños");
        for (Tamano t : Tamano.values()) cbTamano.addItem(t.toString());

        cbDemanda = new JComboBox<>();
        cbDemanda.addItem("Cualquier Demanda");
        for (Demanda d : Demanda.values()) cbDemanda.addItem(d.toString());

        panelFiltros.add(cbRareza);
        panelFiltros.add(cbTamano);
        panelFiltros.add(cbDemanda);

        // 3. PANEL CENTRAL DERECHO: Vista Rápida de Productos
        panelProductosGrid = new JPanel(new GridLayout(0, 4, 10, 10));
        panelProductosGrid.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JScrollPane scrollProductos = new JScrollPane(panelProductosGrid);

        // 4. PANEL INFERIOR DERECHO: Administración
        JPanel panelAdmin = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        btnConfig = new JButton("⚙ Configuración");
        btnConfig.setBackground(Color.LIGHT_GRAY);

        btnCotizacion = new JButton("Calculadora Cotización");
        btnCotizacion.setBackground(new Color(200, 255, 200));

        btnEliminarProd = new JButton("Prod - (Eliminar)");
        btnEliminarProd.setForeground(Color.RED);

        btnAgregarProd = new JButton("Prod + (Agregar)");
        btnAgregarProd.setForeground(new Color(0, 150, 0));

        panelAdmin.add(btnConfig);
        panelAdmin.add(btnCotizacion);
        panelAdmin.add(new JLabel("  |  "));
        panelAdmin.add(btnEliminarProd);
        panelAdmin.add(btnAgregarProd);

        // ENSAMBLAJE
        JPanel panelDerecho = new JPanel(new BorderLayout());
        panelDerecho.add(panelFiltros, BorderLayout.NORTH);
        panelDerecho.add(scrollProductos, BorderLayout.CENTER);
        panelDerecho.add(panelAdmin, BorderLayout.SOUTH);

        add(panelIzquierdo, BorderLayout.WEST);
        add(panelDerecho, BorderLayout.CENTER);

        // ACCIONES DE TODOS LOS COMPONENTES
        configurarAcciones();
    }

    private void configurarAcciones() {
        btnEliminarFila.addActionListener(e -> {
            int filaSeleccionada = tablaFactura.getSelectedRow();
            if (filaSeleccionada != -1) {
                modeloTabla.removeRow(filaSeleccionada);
            } else {
                JOptionPane.showMessageDialog(this, "Selecciona una fila primero haciendo clic en ella.");
            }
        });

        modeloTabla.addTableModelListener(e -> {
            if (tablaFactura != null) {
                recalcularTotal();
            }
        });

        btnAgregarProd.addActionListener(e -> {
            JPanel panelAdd = new JPanel(new GridLayout(6, 2, 5, 5));

            JTextField txtNombre = new JTextField();
            JTextField txtPrecio = new JTextField();
            JTextField txtEnvio = new JTextField();
            JComboBox<Rareza> comboRareza = new JComboBox<>(Rareza.values());
            JComboBox<Tamano> comboTamano = new JComboBox<>(Tamano.values());
            JComboBox<Demanda> comboDemanda = new JComboBox<>(Demanda.values());

            panelAdd.add(new JLabel("Nombre del Peluche:")); panelAdd.add(txtNombre);
            panelAdd.add(new JLabel("Precio Base (S/):"));   panelAdd.add(txtPrecio);
            panelAdd.add(new JLabel("Envío Lote (S/):"));    panelAdd.add(txtEnvio);
            panelAdd.add(new JLabel("Rareza:"));             panelAdd.add(comboRareza);
            panelAdd.add(new JLabel("Tamaño:"));             panelAdd.add(comboTamano);
            panelAdd.add(new JLabel("Demanda:"));            panelAdd.add(comboDemanda);

            int resultado = JOptionPane.showConfirmDialog(
                    this, panelAdd, "Agregar Nuevo Producto",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
            );

            if (resultado == JOptionPane.OK_OPTION) {
                try {
                    String nombre = txtNombre.getText().trim();
                    double precio = Double.parseDouble(txtPrecio.getText().replace(",", ".").trim());
                    double envio = Double.parseDouble(txtEnvio.getText().replace(",", ".").trim());

                    boolean guardado = invController.registrarArticulo(
                            nombre, precio, envio,
                            (Rareza) comboRareza.getSelectedItem(),
                            (Tamano) comboTamano.getSelectedItem(),
                            (Demanda) comboDemanda.getSelectedItem()
                    );

                    if (guardado) {
                        aplicarFiltros();
                    } else {
                        JOptionPane.showMessageDialog(this, "Ese producto ya existe o ocurrió un error al guardar.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Error: El precio y el envío deben ser números.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnEliminarProd.addActionListener(e -> {
            List<ArticuloColeccionable> inventarioActual = invController.getInventario();
            if (inventarioActual.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No hay productos en el inventario para eliminar.");
                return;
            }

            JComboBox<String> comboProductos = new JComboBox<>();
            for (ArticuloColeccionable art : inventarioActual) {
                comboProductos.addItem(art.getId() + " - " + art.getNombre());
            }

            Object[] opciones = {"ELIMINAR (Irreversible)", "Cancelar"};
            int resultado = JOptionPane.showOptionDialog(
                    this, comboProductos, "Selecciona el Producto a Eliminar",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE,
                    null, opciones, opciones[1]
            );

            if (resultado == JOptionPane.YES_OPTION) {
                int index = comboProductos.getSelectedIndex();
                int idReal = inventarioActual.get(index).getId();

                if (invController.eliminarArticulo(idReal)) {
                    aplicarFiltros();
                    JOptionPane.showMessageDialog(this, "Producto eliminado con éxito.");
                }
            }
        });

        btnCotizacion.addActionListener(e -> {
            CotizacionDialog calculadora = new CotizacionDialog(this);
            calculadora.setVisible(true);
        });

        btnConfig.addActionListener(e -> {
            ConfigDialog config = new ConfigDialog(this);
            config.setVisible(true);
        });

        txtBuscador.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                aplicarFiltros();
            }
        });

        cbRareza.addActionListener(e -> aplicarFiltros());
        cbTamano.addActionListener(e -> aplicarFiltros());
        cbDemanda.addActionListener(e -> aplicarFiltros());

        btnFacturar.addActionListener(e -> generarBoletaPDF());
    }

    public void setControlador(InventarioController invController) {
        this.invController = invController;
    }

    public void dibujarBotonesProductos(List<ArticuloColeccionable> inventario) {
        panelProductosGrid.removeAll();

        for (ArticuloColeccionable articulo : inventario) {
            String textoBoton = String.format(
                    "<html><center>%s<br><b>S/ %s</b></center></html>",
                    articulo.getNombre(),
                    formatoPrecio.format(articulo.calcularPrecioSugerido())
            );
            JButton btnProd = new JButton(textoBoton);
            btnProd.setBackground(new Color(200, 220, 255));
            btnProd.addActionListener(e -> agregarAlTicket(articulo));
            panelProductosGrid.add(btnProd);
        }

        panelProductosGrid.revalidate();
        panelProductosGrid.repaint();
    }

    private void aplicarFiltros() {
        if (invController == null) return;

        String textoBusqueda = txtBuscador.getText().toLowerCase().trim();
        int indexRareza = cbRareza.getSelectedIndex();
        int indexTamano = cbTamano.getSelectedIndex();
        int indexDemanda = cbDemanda.getSelectedIndex();

        List<ArticuloColeccionable> inventarioFiltrado = invController.getInventario().stream()
                .filter(art -> textoBusqueda.isEmpty() || art.getNombre().toLowerCase().contains(textoBusqueda))
                .filter(art -> indexRareza == 0 || art.getRareza().ordinal() == (indexRareza - 1))
                .filter(art -> indexTamano == 0 || art.getTamano().ordinal() == (indexTamano - 1))
                .filter(art -> indexDemanda == 0 || art.getDemanda().ordinal() == (indexDemanda - 1))
                .toList();

        dibujarBotonesProductos(inventarioFiltrado);
    }

    public void agregarAlTicket(ArticuloColeccionable articulo) {
        for (int i = 0; i < modeloTabla.getRowCount(); i++) {
            String nombreEnFila = modeloTabla.getValueAt(i, 1).toString();
            if (nombreEnFila.equals(articulo.getNombre())) {
                int cantidadActual = Integer.parseInt(modeloTabla.getValueAt(i, 0).toString().trim());
                modeloTabla.setValueAt(cantidadActual + 1, i, 0);
                recalcularTotal();
                return;
            }
        }

        double precioFinal = articulo.calcularPrecioSugerido();
        modeloTabla.addRow(new Object[]{1, articulo.getNombre(), formatoPrecio.format(precioFinal)});
        recalcularTotal();
    }

    public void recalcularTotal() {
        double nuevoTotal = 0.0;

        for (int i = 0; i < modeloTabla.getRowCount(); i++) {
            try {
                int cantidad = Integer.parseInt(modeloTabla.getValueAt(i, 0).toString().trim());
                String precioTexto = modeloTabla.getValueAt(i, 2).toString()
                        .replace("S/", "")
                        .replace(",", ".")
                        .trim();
                double precio = Double.parseDouble(precioTexto);
                nuevoTotal += (cantidad * precio);
            } catch (Exception ignored) {
            }
        }

        lblTotal.setText("Total: S/ " + formatoPrecio.format(nuevoTotal));
    }

    private void generarBoletaPDF() {
        if (modeloTabla.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay productos en la orden para facturar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double totalLimpio = Double.parseDouble(
                lblTotal.getText().replace("Total: S/", "").replace(",", ".").trim()
        );

        VentaDAO ventaDAO = new VentaDAO();
        if (!ventaDAO.registrarVentaCompleta(totalLimpio, modeloTabla)) {
            JOptionPane.showMessageDialog(this, "Error al registrar la venta en MySQL. No se generará la boleta.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String fechaHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String nombreArchivo = "Boleta_" + fechaHora + ".pdf";
        Document documento = new Document();

        try {
            PdfWriter.getInstance(documento, new FileOutputStream(nombreArchivo));
            documento.open();

            com.itextpdf.text.Font fuenteTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph titulo = new Paragraph("CHIIKAWA STORE", fuenteTitulo);
            titulo.setAlignment(Element.ALIGN_CENTER);
            documento.add(titulo);

            Paragraph subtitulo = new Paragraph(
                    "Ticket de Venta\nFecha: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + "\n\n"
            );
            subtitulo.setAlignment(Element.ALIGN_CENTER);
            documento.add(subtitulo);

            PdfPTable tablaPDF = new PdfPTable(3);
            tablaPDF.setWidthPercentage(100);
            tablaPDF.setWidths(new float[]{1f, 3f, 1.5f});

            tablaPDF.addCell("Cant.");
            tablaPDF.addCell("Artículo");
            tablaPDF.addCell("Precio (S/)");

            for (int i = 0; i < modeloTabla.getRowCount(); i++) {
                tablaPDF.addCell(modeloTabla.getValueAt(i, 0).toString());
                tablaPDF.addCell(modeloTabla.getValueAt(i, 1).toString());
                tablaPDF.addCell(modeloTabla.getValueAt(i, 2).toString());
            }
            documento.add(tablaPDF);

            com.itextpdf.text.Font fuenteTotal = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
            Paragraph textoTotal = new Paragraph("\n" + lblTotal.getText(), fuenteTotal);
            textoTotal.setAlignment(Element.ALIGN_RIGHT);
            documento.add(textoTotal);

            Paragraph despedida = new Paragraph("\n¡Gracias por tu compra en Chiikawa Store!");
            despedida.setAlignment(Element.ALIGN_CENTER);
            documento.add(despedida);

            documento.close();

            modeloTabla.setRowCount(0);
            recalcularTotal();

            File archivoPDF = new File(nombreArchivo);
            if (archivoPDF.exists()) {
                Desktop.getDesktop().open(archivoPDF);
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al generar la boleta: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
