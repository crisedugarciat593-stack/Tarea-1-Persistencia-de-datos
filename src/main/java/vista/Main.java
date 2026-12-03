package vista;

import controlador.MisFacturasCRUD;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import modelo.Cliente;
import modelo.ConfiguracionUsuario;
import modelo.DocumentoElectronico;
import modelo.Emisor;
import modelo.Producto;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
        public static void main(String[] args) {
                MisFacturasCRUD crud = new MisFacturasCRUD();

                // Prepara y persiste los datos de prueba para las 5 entidades
                ConfiguracionUsuario config = new ConfiguracionUsuario("USR-001");
                config.setRutaLogo("/logos/empresa.png");
                config.setRutaFirmaElectronica("/firmas/certificado.p12");
                config.setConfiguracionSmtp("smtp.empresa.ec:587");

                Emisor emisor = new Emisor("1790012345001", "TechSolutions Ecuador S.A.",
                                "Av. General Rumiñahui, Sangolquí",
                                config);
                Cliente cliente = new Cliente("1723456789", "Carlos Andrade", "carlos.andrade@correo.ec");

                Producto p1 = new Producto("PRO-01", "Licencia Software Facturación", 120.0);
                Producto p2 = new Producto("PRO-02", "Soporte Técnico Anual", 250.0);

                DocumentoElectronico doc1 = new DocumentoElectronico("FAC-001-000000101", "FACTURA", "AUTORIZADO",
                                LocalDate.now().minusDays(2), 370.0);
                DocumentoElectronico doc2 = new DocumentoElectronico("FAC-001-000000102", "FACTURA", "AUTORIZADO",
                                LocalDate.now(), 120.0);

                crud.registrarDatosPrueba(emisor, cliente, Arrays.asList(p1, p2), doc1);
                crud.registrarDatosPrueba(emisor, cliente, Arrays.asList(p1), doc2);

                // Obtiene los documentos electrónicos de un cliente específico con monto mayor
                // o igual al mínimo, ordenados ascendentemente por total
                System.out.println(" Documentos de cliente con monto ");
                List<DocumentoElectronico> res1 = crud.buscarDocumentosPorClienteYMonto("1723456789", 100.0);
                res1.forEach(d -> System.out.println(
                                "Doc: " + d.getId() + " | Cliente: " + d.getCliente().getNombre() + " | Total: $"
                                                + d.getTotal()));

                // Consulta un emisor junto con su configuración de usuario asociada (relación
                // 1:1) filtrando por RUC
                System.out.println("\n Emisor y su Configuración");
                List<Emisor> res2 = crud.consultarEmisorConConfiguracion("1790012345001");
                res2.forEach(e -> System.out.println(
                                "Emisor: " + e.getRazonSocial() + " | Firma: "
                                                + e.getConfiguracion().getRutaFirmaElectronica()));

                // Filtra los documentos electrónicos emitidos dentro de un rango de fechas
                // (BETWEEN) y los ordena descendentemente por fecha
                System.out.println("\nReporte de documentos por rango de fecha");
                List<DocumentoElectronico> res3 = crud.generarReportePorFecha(LocalDate.now().minusDays(5),
                                LocalDate.now());
                res3.forEach(d -> System.out
                                .println("Doc: " + d.getId() + " | Fecha: " + d.getFechaEmision() + " | Total: $"
                                                + d.getTotal()));

                // Filtra los documentos electrónicos por estado, los ordena descendentemente
                // por ID y aplica paginación
                System.out.println("\n Paginacion de documentos AUTORIZADOS");
                List<DocumentoElectronico> res4 = crud.listarDocumentosPaginados("AUTORIZADO", 0, 5);
                res4.forEach(d -> System.out.println("Doc: " + d.getId() + " | Estado: " + d.getEstado()));

                // Busca los documentos electrónicos que contienen un producto específico
                // (relación N:M), ordenados descendentemente por fecha
                System.out.println("\n Documentos que incluyen un producto en especifico");
                List<DocumentoElectronico> res5 = crud.buscarDocumentosPorProducto("PRO-01");
                res5.forEach(d -> System.out
                                .println("Doc: " + d.getId() + " | Fecha: " + d.getFechaEmision() + " | Total: $"
                                                + d.getTotal()));

                try {
                        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) {
                }

                SwingUtilities.invokeLater(() -> {
                        VentanaFacturador ventana = new VentanaFacturador(crud);
                        ventana.setVisible(true);
                });
        }

}