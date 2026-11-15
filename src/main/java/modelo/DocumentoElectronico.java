package modelo;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tb_documento_electronico")
public class DocumentoElectronico {

    @Id
    @Column(name = "doc_id", nullable = false)
    private String id;

    @Column(name = "doc_tipo")
    private String tipo;

    @Column(name = "doc_estado")
    private String estado;

    @Column(name = "doc_observaciones")
    private String observacionesSri;

    @Column(name = "doc_datos")
    private String datos;

    @Column(name = "doc_fecha_emision")
    private LocalDate fechaEmision;

    @Column(name = "doc_total")
    private Double total;

    @ManyToOne
    @JoinColumn(name = "cli_cedula")
    private Cliente cliente;

    @ManyToOne
    @JoinColumn(name = "emi_ruc")
    private Emisor emisor;

    // Relación Muchos a Muchos que genera la tabla intermedia tb_documento_producto
    @ManyToMany(cascade = { CascadeType.PERSIST, CascadeType.MERGE })
    @JoinTable(name = "tb_documento_producto", joinColumns = @JoinColumn(name = "doc_id"), inverseJoinColumns = @JoinColumn(name = "pro_id"))
    private List<Producto> productos = new ArrayList<>();

    public DocumentoElectronico() {
    }

    public DocumentoElectronico(String id, String tipo, String datos) {
        this.id = id;
        this.tipo = tipo;
        this.datos = datos;
        this.estado = "GENERADO";
        this.fechaEmision = LocalDate.now();
        this.total = 0.0;
    }

    public DocumentoElectronico(String id, String tipo, String estado, LocalDate fechaEmision, Double total) {
        this.id = id;
        this.tipo = tipo;
        this.estado = estado;
        this.fechaEmision = fechaEmision;
        this.total = total;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getObservacionesSri() {
        return observacionesSri;
    }

    public void setObservacionesSri(String observacionesSri) {
        this.observacionesSri = observacionesSri;
    }

    public String getDatos() {
        return datos;
    }

    public void setDatos(String datos) {
        this.datos = datos;
    }

    public LocalDate getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(LocalDate fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Emisor getEmisor() {
        return emisor;
    }

    public void setEmisor(Emisor emisor) {
        this.emisor = emisor;
    }

    public List<Producto> getProductos() {
        return productos;
    }

    public void setProductos(List<Producto> productos) {
        this.productos = productos;
    }
}