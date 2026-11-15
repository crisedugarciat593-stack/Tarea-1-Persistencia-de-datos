package modelo;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tb_producto")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pro_id")
    private Integer id;

    @Column(name = "pro_codigo", nullable = false, unique = true)
    private String codigo;

    @Column(name = "pro_nombre", nullable = false)
    private String nombre;

    @Column(name = "pro_precio")
    private Double precioUnitario;

    // Relación Muchos a Muchos con DocumentoElectronico
    @ManyToMany(mappedBy = "productos")
    private List<DocumentoElectronico> documentos = new ArrayList<>();

    public Producto() {
    }

    public Producto(String codigo, String nombre, Double precioUnitario) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precioUnitario = precioUnitario;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(Double precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public List<DocumentoElectronico> getDocumentos() {
        return documentos;
    }

    public void setDocumentos(List<DocumentoElectronico> documentos) {
        this.documentos = documentos;
    }
}