package controlador;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.TypedQuery;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import modelo.Cliente;
import modelo.ConfiguracionUsuario;
import modelo.DocumentoElectronico;
import modelo.Emisor;
import modelo.Producto;

public class MisFacturasCRUD {
    private EntityManagerFactory emf;
    private EntityManager manager;

    public MisFacturasCRUD() {
        this.emf = Persistence
                .createEntityManagerFactory("com.escuela_ProyectoPersistenciaProducto_jar_1.0-SNAPSHOTPU");
        this.manager = emf.createEntityManager();
    }

    // Gestiona la creación de facturas, notas de crédito, notas de débito y
    // comprobantes de pago
    public DocumentoElectronico generarDocumento(String tipoDocumento, String datos) {
        manager.getTransaction().begin();
        String nuevoId = String.valueOf(System.currentTimeMillis());
        DocumentoElectronico nuevoDoc = new DocumentoElectronico(nuevoId, tipoDocumento, datos);
        manager.persist(nuevoDoc);
        manager.getTransaction().commit();
        return nuevoDoc;
    }

    // Registra y vincula el emisor, cliente, productos y documento electrónico en
    // la base de datos
    public void registrarDatosPrueba(Emisor emisor, Cliente cliente, List<Producto> productos,
            DocumentoElectronico doc) {
        manager.getTransaction().begin();
        manager.merge(emisor);
        manager.merge(cliente);
        for (Producto p : productos) {
            manager.persist(p);
        }
        doc.setEmisor(emisor);
        doc.setCliente(cliente);
        doc.setProductos(productos);
        manager.merge(doc);
        manager.getTransaction().commit();
    }

    // Consulta un documento emitido por su identificador
    public DocumentoElectronico consultarDocumentoEmitido(String idDocumento) {
        return manager.find(DocumentoElectronico.class, idDocumento);
    }

    // Obtiene las observaciones registradas por el SRI para un documento
    public String obtenerObservacionesSRI(String idDocumento) {
        DocumentoElectronico doc = consultarDocumentoEmitido(idDocumento);
        return (doc != null) ? doc.getObservacionesSri() : null;
    }

    // Retorna el RIDE (PDF) y el XML generado bajo los estándares del SRI
    public Map<String, String> descargarRideXml(String idDocumento) {
        DocumentoElectronico doc = consultarDocumentoEmitido(idDocumento);
        if (doc != null) {
            Map<String, String> archivos = new HashMap<>();
            archivos.put("XML", "<factura id='" + idDocumento + "'></factura>");
            archivos.put("RIDE", "PDF_DATA_" + idDocumento);
            return archivos;
        }
        return null;
    }

    // Reenvía los comprobantes electrónicos al correo destino
    public boolean reenviarCorreoElectronico(String idDocumento, String correoDestino) {
        DocumentoElectronico doc = consultarDocumentoEmitido(idDocumento);
        return doc != null;
    }

    // Actualiza o crea la configuración de logo, firma electrónica y SMTP del
    // usuario
    public void modificarConfiguracionUsuario(String idUsuario, ConfiguracionUsuario nuevaConfiguracion) {
        manager.getTransaction().begin();
        ConfiguracionUsuario configActual = manager.find(ConfiguracionUsuario.class, idUsuario);
        if (configActual != null) {
            configActual.setRutaLogo(nuevaConfiguracion.getRutaLogo());
            configActual.setRutaFirmaElectronica(nuevaConfiguracion.getRutaFirmaElectronica());
            configActual.setConfiguracionSmtp(nuevaConfiguracion.getConfiguracionSmtp());
            manager.merge(configActual);
        } else {
            manager.persist(nuevaConfiguracion);
        }
        manager.getTransaction().commit();
    }

    // Elimina físicamente solo los documentos en estado BORRADOR
    public boolean eliminarFacturaBorrador(String idDocumento) {
        manager.getTransaction().begin();
        DocumentoElectronico doc = manager.find(DocumentoElectronico.class, idDocumento);
        if (doc != null && "BORRADOR".equalsIgnoreCase(doc.getEstado())) {
            manager.remove(doc);
            manager.getTransaction().commit();
            return true;
        }
        manager.getTransaction().rollback();
        return false;
    }

    // Realiza el borrado lógico cambiando el estado del documento a
    // ELIMINADO_INACTIVO
    public boolean borrarRegistro(String idDocumento) {
        manager.getTransaction().begin();
        DocumentoElectronico doc = manager.find(DocumentoElectronico.class, idDocumento);
        if (doc != null) {
            doc.setEstado("ELIMINADO_INACTIVO");
            manager.getTransaction().commit();
            return true;
        }
        manager.getTransaction().rollback();
        return false;
    }

    // Obtiene los documentos electrónicos de un cliente específico con monto mayor
    // o igual al mínimo, ordenados ascendentemente por total
    public List<DocumentoElectronico> buscarDocumentosPorClienteYMonto(String cedulaCliente, Double montoMinimo) {
        TypedQuery<DocumentoElectronico> q1 = manager.createQuery(
                "SELECT d FROM DocumentoElectronico d JOIN FETCH d.cliente c " +
                        "WHERE c.cedula = :cedula AND d.total >= :montoMinimo " +
                        "ORDER BY d.total ASC",
                DocumentoElectronico.class);
        q1.setParameter("cedula", cedulaCliente);
        q1.setParameter("montoMinimo", montoMinimo);
        return q1.getResultList();
    }

    // Consulta un emisor junto con su configuración de usuario asociada (relación
    // 1:1) filtrando por RUC
    public List<Emisor> consultarEmisorConConfiguracion(String rucEmisor) {
        TypedQuery<Emisor> q2 = manager.createQuery(
                "SELECT e FROM Emisor e JOIN FETCH e.configuracion c " +
                        "WHERE e.ruc = :ruc",
                Emisor.class);
        q2.setParameter("ruc", rucEmisor);
        return q2.getResultList();
    }

    // Filtra los documentos electrónicos emitidos dentro de un rango de fechas
    // (BETWEEN) y los ordena descendentemente por fecha
    public List<DocumentoElectronico> generarReportePorFecha(LocalDate fechaInicio, LocalDate fechaFin) {
        TypedQuery<DocumentoElectronico> q3 = manager.createQuery(
                "SELECT d FROM DocumentoElectronico d " +
                        "WHERE d.fechaEmision BETWEEN :fechaInicio AND :fechaFin " +
                        "ORDER BY d.fechaEmision DESC",
                DocumentoElectronico.class);
        q3.setParameter("fechaInicio", fechaInicio);
        q3.setParameter("fechaFin", fechaFin);
        return q3.getResultList();
    }

    // Filtra los documentos electrónicos por estado, los ordena descendentemente
    // por ID y aplica paginación
    public List<DocumentoElectronico> listarDocumentosPaginados(String estado, int primerResultado, int maxResultados) {
        TypedQuery<DocumentoElectronico> q4 = manager.createQuery(
                "SELECT d FROM DocumentoElectronico d " +
                        "WHERE d.estado = :estado " +
                        "ORDER BY d.id DESC",
                DocumentoElectronico.class);
        q4.setParameter("estado", estado);
        q4.setFirstResult(primerResultado);
        q4.setMaxResults(maxResultados);
        return q4.getResultList();
    }

    // Cierra las instancias de EntityManager y EntityManagerFactory
    public void cerrarConexion() {
        if (manager != null)
            manager.close();
        if (emf != null)
            emf.close();
    }

    // Busca los documentos electrónicos que contienen un producto específico
    // (relación N:M), ordenados descendentemente por fecha
    public List<DocumentoElectronico> buscarDocumentosPorProducto(String codigoProducto) {
        TypedQuery<DocumentoElectronico> q5 = manager.createQuery(
                "SELECT DISTINCT d FROM DocumentoElectronico d JOIN d.productos p " +
                        "WHERE p.codigo = :codigo " +
                        "ORDER BY d.fechaEmision DESC",
                DocumentoElectronico.class);
        q5.setParameter("codigo", codigoProducto);
        return q5.getResultList();
    }
}