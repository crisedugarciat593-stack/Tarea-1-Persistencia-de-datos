package vista;

import controlador.MisFacturasCRUD;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import modelo.ConfiguracionUsuario;
import modelo.DocumentoElectronico;
import modelo.Emisor;

public class VentanaFacturador extends JFrame {

    private final MisFacturasCRUD crud;

    // Componentes Pestaña 1: CRUD
    private JComboBox<String> cmbTipoDoc;
    private JTextField txtDatosDoc;
    private JTextField txtIdBuscarEliminar;
    private JTextField txtUsrId, txtRutaLogo, txtRutaFirma, txtSmtp;
    private JTextArea txtLogCrud;

    // Componentes Pestaña 2: Consultas JPQL
    private JTextField txtCedulaCliente, txtMontoMinimo;
    private JTextField txtRucEmisor;
    private JTextField txtFechaInicio, txtFechaFin;
    private JTextField txtCodigoProducto;
    private DefaultTableModel modeloTablaJpql;

    // Componentes Pestaña 3: Paginación
    private JComboBox<String> cmbEstadoFiltro;
    private JSpinner spnTamanoPagina;
    private JLabel lblInfoPaginacion;
    private DefaultTableModel modeloTablaPaginacion;
    private int paginaActual = 0;

    public VentanaFacturador(MisFacturasCRUD crud) {
        this.crud = crud;
        configurarVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        setTitle("MISFACTURAS");
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                crud.cerrarConexion();
                dispose();
                System.exit(0);
            }
        });
    }

    private void inicializarComponentes() {
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(new Font("Segoe UI", Font.BOLD, 13));

        pestanas.addTab("1. Gestión ", crearPanelCrud());
        pestanas.addTab("2. Consultas ", crearPanelConsultasJpql());
        pestanas.addTab("3. Filtrado, Ordenamiento y Paginacion", crearPanelPaginacion());

        add(pestanas, BorderLayout.CENTER);
    }

    // PESTAÑA 1: OPERACIONES CRUD (Create, Read, Update, Delete)
    private JPanel crearPanelCrud() {
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel panelFormularios = new JPanel(new GridLayout(1, 2, 12, 0));

        // Columna Izquierda: CRUD DocumentoElectrónico
        JPanel panelDoc = new JPanel(new GridBagLayout());
        panelDoc.setBorder(new TitledBorder("Documento Electrónico"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panelDoc.add(new JLabel("Tipo Documento:"), gbc);
        gbc.gridx = 1;
        cmbTipoDoc = new JComboBox<>(new String[] { "FACTURA", "NOTA_CREDITO", "NOTA_DEBITO", "COMPROBANTE_PAGO" });
        panelDoc.add(cmbTipoDoc, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panelDoc.add(new JLabel("Datos / Detalle:"), gbc);
        gbc.gridx = 1;
        txtDatosDoc = new JTextField("Venta de servicios tecnológicos", 18);
        panelDoc.add(txtDatosDoc, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        JButton btnCrearDoc = new JButton("Crear Documento ");
        btnCrearDoc.addActionListener(e -> accionCrearDocumento());
        panelDoc.add(btnCrearDoc, gbc);

        gbc.gridy = 3;
        panelDoc.add(new JSeparator(), gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 4;
        panelDoc.add(new JLabel("ID Documento:"), gbc);
        gbc.gridx = 1;
        txtIdBuscarEliminar = new JTextField(18);
        panelDoc.add(txtIdBuscarEliminar, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        JButton btnConsultarDoc = new JButton("Consultar por ID ");
        btnConsultarDoc.addActionListener(e -> accionConsultarDocumento());
        panelDoc.add(btnConsultarDoc, gbc);

        gbc.gridy = 6;
        JButton btnEliminarFisico = new JButton("Eliminar/Borrador");
        btnEliminarFisico.addActionListener(e -> accionEliminarFisico());
        panelDoc.add(btnEliminarFisico, gbc);

        gbc.gridy = 7;
        JButton btnEliminarLogico = new JButton("Anular Documento");
        btnEliminarLogico.addActionListener(e -> accionEliminarLogico());
        panelDoc.add(btnEliminarLogico, gbc);

        // --- Columna Derecha: Update ConfiguracionUsuario ---
        JPanel panelConfig = new JPanel(new GridBagLayout());
        panelConfig.setBorder(new TitledBorder("Crear / Actualizar Configuración Usuario"));
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(5, 5, 5, 5);
        gbc2.fill = GridBagConstraints.HORIZONTAL;

        gbc2.gridx = 0;
        gbc2.gridy = 0;
        panelConfig.add(new JLabel("ID Usuario:"), gbc2);
        gbc2.gridx = 1;
        txtUsrId = new JTextField("USR-01", 18);
        panelConfig.add(txtUsrId, gbc2);

        gbc2.gridx = 0;
        gbc2.gridy = 1;
        panelConfig.add(new JLabel("Ruta Logo:"), gbc2);
        gbc2.gridx = 1;
        txtRutaLogo = new JTextField("/logos/empresa_2026.png", 18);
        panelConfig.add(txtRutaLogo, gbc2);

        gbc2.gridx = 0;
        gbc2.gridy = 2;
        panelConfig.add(new JLabel("Ruta Firma (.p12):"), gbc2);
        gbc2.gridx = 1;
        txtRutaFirma = new JTextField("/firmas/certificado_nuevo.p12", 18);
        panelConfig.add(txtRutaFirma, gbc2);

        gbc2.gridx = 0;
        gbc2.gridy = 3;
        panelConfig.add(new JLabel("Servidor SMTP:"), gbc2);
        gbc2.gridx = 1;
        txtSmtp = new JTextField("smtp.techsolutions.ec:587", 18);
        panelConfig.add(txtSmtp, gbc2);

        gbc2.gridx = 0;
        gbc2.gridy = 4;
        gbc2.gridwidth = 2;
        JButton btnGuardarConfig = new JButton("Guardar / Actualizar Configuración");
        btnGuardarConfig.addActionListener(e -> accionModificarConfiguracion());
        panelConfig.add(btnGuardarConfig, gbc2);

        panelFormularios.add(panelDoc);
        panelFormularios.add(panelConfig);

        // Consola de salida CRUD
        txtLogCrud = new JTextArea(10, 50);
        txtLogCrud.setEditable(false);
        txtLogCrud.setFont(new Font("Consolas", Font.PLAIN, 13));
        JScrollPane scrollLog = new JScrollPane(txtLogCrud);
        scrollLog.setBorder(new TitledBorder("Resultado de Operaciones"));

        panelPrincipal.add(panelFormularios, BorderLayout.NORTH);
        panelPrincipal.add(scrollLog, BorderLayout.CENTER);

        return panelPrincipal;
    }

    // PESTAÑA 2: CONSULTAS JPQL (Relaciones 1:N, 1:1, BETWEEN y N:M)
    private JPanel crearPanelConsultasJpql() {
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel panelFiltros = new JPanel(new GridLayout(4, 1, 6, 6));
        panelFiltros.setBorder(new TitledBorder("Consultas "));

        // Consulta 1: Cliente y Monto (JOIN FETCH 1:N)
        JPanel pQ1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pQ1.add(new JLabel("1. Cédula Cliente:"));
        txtCedulaCliente = new JTextField("1723456789", 11);
        pQ1.add(txtCedulaCliente);
        pQ1.add(new JLabel("Monto Mínimo ($):"));
        txtMontoMinimo = new JTextField("100.0", 7);
        pQ1.add(txtMontoMinimo);
        JButton btnQ1 = new JButton("Ejecutar ");
        btnQ1.addActionListener(e -> ejecutarConsultaClienteMonto());
        pQ1.add(btnQ1);

        // Consulta 2: Emisor y Configuración (JOIN FETCH 1:1)
        JPanel pQ2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pQ2.add(new JLabel("2. RUC Emisor:"));
        txtRucEmisor = new JTextField("1790012345001", 14);
        pQ2.add(txtRucEmisor);
        JButton btnQ2 = new JButton("Ejecutar ");
        btnQ2.addActionListener(e -> ejecutarConsultaEmisorConfig());
        pQ2.add(btnQ2);

        // Consulta 3: Rango de fechas (BETWEEN)
        JPanel pQ3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pQ3.add(new JLabel("3. Fecha Inicio (AAAA-MM-DD):"));
        txtFechaInicio = new JTextField("2026-01-01", 10);
        pQ3.add(txtFechaInicio);
        pQ3.add(new JLabel("Fecha Fin:"));
        txtFechaFin = new JTextField("2026-12-31", 10);
        pQ3.add(txtFechaFin);
        JButton btnQ3 = new JButton("Ejecutar ");
        btnQ3.addActionListener(e -> ejecutarConsultaFechas());
        pQ3.add(btnQ3);

        // Consulta 4 (q5 en CRUD): Por Producto (JOIN N:M)
        JPanel pQ5 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pQ5.add(new JLabel("4. Código Producto:"));
        txtCodigoProducto = new JTextField("PRO-01", 10);
        pQ5.add(txtCodigoProducto);
        JButton btnQ5 = new JButton("Ejecutar ");
        btnQ5.addActionListener(e -> ejecutarConsultaProducto());
        pQ5.add(btnQ5);

        panelFiltros.add(pQ1);
        panelFiltros.add(pQ2);
        panelFiltros.add(pQ3);
        panelFiltros.add(pQ5);

        modeloTablaJpql = new DefaultTableModel(
                new String[] { "Columna 1", "Columna 2", "Columna 3", "Columna 4" }, 0);
        JTable tablaJpql = new JTable(modeloTablaJpql);
        tablaJpql.setRowHeight(24);
        JScrollPane scrollTabla = new JScrollPane(tablaJpql);
        scrollTabla.setBorder(new TitledBorder("Resultados de la Consulta JPQL"));

        panelPrincipal.add(panelFiltros, BorderLayout.NORTH);
        panelPrincipal.add(scrollTabla, BorderLayout.CENTER);

        return panelPrincipal;
    }

    // PESTAÑA 3: FILTRADO, ORDENAMIENTO Y PAGINACION
    private JPanel crearPanelPaginacion() {
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel panelControles = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        panelControles.setBorder(new TitledBorder("Parámetros"));

        panelControles.add(new JLabel("Filtrar por Estado:"));
        cmbEstadoFiltro = new JComboBox<>(new String[] { "AUTORIZADO", "BORRADOR", "ELIMINADO_INACTIVO" });
        panelControles.add(cmbEstadoFiltro);

        panelControles.add(new JLabel("Registros por página "));
        spnTamanoPagina = new JSpinner(new SpinnerNumberModel(2, 1, 50, 1));
        panelControles.add(spnTamanoPagina);

        JButton btnBuscarPaginado = new JButton("Consultar Página 1");
        btnBuscarPaginado.addActionListener(e -> {
            paginaActual = 0;
            cargarPagina();
        });
        panelControles.add(btnBuscarPaginado);

        modeloTablaPaginacion = new DefaultTableModel(
                new String[] { "ID Documento", "Estado", "Fecha Emisión", "Total ($)" }, 0);
        JTable tablaPaginacion = new JTable(modeloTablaPaginacion);
        tablaPaginacion.setRowHeight(24);
        JScrollPane scrollPag = new JScrollPane(tablaPaginacion);
        scrollPag.setBorder(new TitledBorder("Resultados Paginados "));

        // Barra inferior de navegación
        JPanel panelNavegacion = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 8));
        JButton btnAnterior = new JButton("<< Página Anterior");
        JButton btnSiguiente = new JButton("Página Siguiente >>");
        lblInfoPaginacion = new JLabel("Página: 1 | firstResult: 0");
        lblInfoPaginacion.setFont(new Font("Segoe UI", Font.BOLD, 12));

        btnAnterior.addActionListener(e -> {
            if (paginaActual > 0) {
                paginaActual--;
                cargarPagina();
            }
        });

        btnSiguiente.addActionListener(e -> {
            paginaActual++;
            cargarPagina();
        });

        panelNavegacion.add(btnAnterior);
        panelNavegacion.add(lblInfoPaginacion);
        panelNavegacion.add(btnSiguiente);

        panelPrincipal.add(panelControles, BorderLayout.NORTH);
        panelPrincipal.add(scrollPag, BorderLayout.CENTER);
        panelPrincipal.add(panelNavegacion, BorderLayout.SOUTH);

        return panelPrincipal;
    }

    // MÉTODOS DE ACCIÓN (Conectan la Vista con MisFacturasCRUD)
    private void accionCrearDocumento() {
        String tipo = (String) cmbTipoDoc.getSelectedItem();
        String datos = txtDatosDoc.getText().trim();
        if (datos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese una descripción para el documento.");
            return;
        }
        DocumentoElectronico doc = crud.generarDocumento(tipo, datos);
        txtIdBuscarEliminar.setText(doc.getId());
        txtLogCrud.append("[CREATE] Documento guardado en BD -> ID: " + doc.getId()
                + " | Tipo: " + tipo + " | Datos: " + datos + "\n");
    }

    private void accionConsultarDocumento() {
        String id = txtIdBuscarEliminar.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese el ID del documento a buscar.");
            return;
        }
        DocumentoElectronico doc = crud.consultarDocumentoEmitido(id);
        if (doc != null) {
            txtLogCrud.append("[READ] Encontrado -> ID: " + doc.getId()
                    + " | Estado: " + doc.getEstado()
                    + " | Total: $" + doc.getTotal() + "\n");
        } else {
            txtLogCrud.append("[READ] No existe ningún documento con ID: " + id + "\n");
        }
    }

    private void accionEliminarFisico() {
        String id = txtIdBuscarEliminar.getText().trim();
        boolean eliminado = crud.eliminarFacturaBorrador(id);
        if (eliminado) {
            txtLogCrud.append("  eliminado  -> ID: " + id + "\n");
        } else {
            txtLogCrud.append("No existe o su estado no es BORRADOR -> ID: " + id + "\n");
        }
    }

    private void accionEliminarLogico() {
        String id = txtIdBuscarEliminar.getText().trim();
        boolean anulado = crud.borrarRegistro(id);
        if (anulado) {
            txtLogCrud.append(" Estado actualizado a ELIMINADO_INACTIVO -> ID: " + id + "\n");
        } else {
            txtLogCrud.append(" No se encontró el documento -> ID: " + id + "\n");
        }
    }

    private void accionModificarConfiguracion() {
        String idUsr = txtUsrId.getText().trim();
        ConfiguracionUsuario cfg = new ConfiguracionUsuario(idUsr);
        cfg.setRutaLogo(txtRutaLogo.getText().trim());
        cfg.setRutaFirmaElectronica(txtRutaFirma.getText().trim());
        cfg.setConfiguracionSmtp(txtSmtp.getText().trim());

        crud.modificarConfiguracionUsuario(idUsr, cfg);
        txtLogCrud.append(" Configuración guardada para usuario: " + idUsr
                + " | Firma: " + cfg.getRutaFirmaElectronica() + "\n");
    }

    private void ejecutarConsultaClienteMonto() {
        try {
            String cedula = txtCedulaCliente.getText().trim();
            Double monto = Double.parseDouble(txtMontoMinimo.getText().trim());
            List<DocumentoElectronico> lista = crud.buscarDocumentosPorClienteYMonto(cedula, monto);

            modeloTablaJpql
                    .setColumnIdentifiers(new String[] { "ID Documento", "Cliente", "Fecha Emisión", "Total ($)" });
            modeloTablaJpql.setRowCount(0);
            for (DocumentoElectronico d : lista) {
                modeloTablaJpql.addRow(new Object[] {
                        d.getId(),
                        (d.getCliente() != null) ? d.getCliente().getNombre() : "N/A",
                        d.getFechaEmision(),
                        d.getTotal()
                });
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese un monto numérico válido.");
        }
    }

    private void ejecutarConsultaEmisorConfig() {
        String ruc = txtRucEmisor.getText().trim();
        List<Emisor> lista = crud.consultarEmisorConConfiguracion(ruc);

        modeloTablaJpql
                .setColumnIdentifiers(new String[] { "RUC Emisor", "Razón Social", "Ruta Firma (.p12)", "SMTP" });
        modeloTablaJpql.setRowCount(0);
        for (Emisor em : lista) {
            ConfiguracionUsuario c = em.getConfiguracion();
            modeloTablaJpql.addRow(new Object[] {
                    em.getRuc(),
                    em.getRazonSocial(),
                    (c != null) ? c.getRutaFirmaElectronica() : "Sin config",
                    (c != null) ? c.getConfiguracionSmtp() : "Sin config"
            });
        }
    }

    private void ejecutarConsultaFechas() {
        try {
            LocalDate inicio = LocalDate.parse(txtFechaInicio.getText().trim());
            LocalDate fin = LocalDate.parse(txtFechaFin.getText().trim());
            List<DocumentoElectronico> lista = crud.generarReportePorFecha(inicio, fin);

            modeloTablaJpql
                    .setColumnIdentifiers(new String[] { "ID Documento", "Fecha Emisión", "Estado", "Total ($)" });
            modeloTablaJpql.setRowCount(0);
            for (DocumentoElectronico d : lista) {
                modeloTablaJpql.addRow(new Object[] {
                        d.getId(),
                        d.getFechaEmision(),
                        d.getEstado(),
                        d.getTotal()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Formato de fecha inválido. Use AAAA-MM-DD.");
        }
    }

    private void ejecutarConsultaProducto() {
        String codigo = txtCodigoProducto.getText().trim();
        List<DocumentoElectronico> lista = crud.buscarDocumentosPorProducto(codigo);

        modeloTablaJpql
                .setColumnIdentifiers(new String[] { "ID Documento", "Código Producto", "Fecha Emisión", "Total ($)" });
        modeloTablaJpql.setRowCount(0);
        for (DocumentoElectronico d : lista) {
            modeloTablaJpql.addRow(new Object[] {
                    d.getId(),
                    codigo,
                    d.getFechaEmision(),
                    d.getTotal()
            });
        }
    }

    private void cargarPagina() {
        String estado = (String) cmbEstadoFiltro.getSelectedItem();
        int maxResultados = (Integer) spnTamanoPagina.getValue();
        int primerResultado = paginaActual * maxResultados;

        List<DocumentoElectronico> pagina = crud.listarDocumentosPaginados(estado, primerResultado, maxResultados);

        if (pagina.isEmpty() && paginaActual > 0) {
            paginaActual--;
            JOptionPane.showMessageDialog(this, "No hay más registros en la siguiente página.");
            return;
        }

        modeloTablaPaginacion.setRowCount(0);
        for (DocumentoElectronico d : pagina) {
            modeloTablaPaginacion.addRow(new Object[] {
                    d.getId(),
                    d.getEstado(),
                    d.getFechaEmision(),
                    d.getTotal()
            });
        }

        lblInfoPaginacion.setText("Página: " + (paginaActual + 1)
                + " | firstResult: " + primerResultado
                + " | maxResults: " + maxResultados);
    }
}