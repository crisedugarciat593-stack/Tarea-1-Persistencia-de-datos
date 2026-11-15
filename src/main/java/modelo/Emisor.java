package modelo;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tb_emisor")
public class Emisor {

    @Id
    @Column(name = "emi_ruc", nullable = false, length = 13)
    private String ruc;

    @Column(name = "emi_razon_social", nullable = false)
    private String razonSocial;

    @Column(name = "emi_direccion")
    private String direccionMatriz;

    // Relación 1 a 1 con ConfiguracionUsuario
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "usr_id", referencedColumnName = "usr_id")
    private ConfiguracionUsuario configuracion;

    // Relación 1 a Muchos con DocumentoElectronico
    @OneToMany(mappedBy = "emisor")
    private List<DocumentoElectronico> documentos = new ArrayList<>();

    public Emisor() {
    }

    public Emisor(String ruc, String razonSocial, String direccionMatriz, ConfiguracionUsuario configuracion) {
        this.ruc = ruc;
        this.razonSocial = razonSocial;
        this.direccionMatriz = direccionMatriz;
        this.configuracion = configuracion;
    }

    public String getRuc() {
        return ruc;
    }

    public void setRuc(String ruc) {
        this.ruc = ruc;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public String getDireccionMatriz() {
        return direccionMatriz;
    }

    public void setDireccionMatriz(String direccionMatriz) {
        this.direccionMatriz = direccionMatriz;
    }

    public ConfiguracionUsuario getConfiguracion() {
        return configuracion;
    }

    public void setConfiguracion(ConfiguracionUsuario configuracion) {
        this.configuracion = configuracion;
    }

    public List<DocumentoElectronico> getDocumentos() {
        return documentos;
    }

    public void setDocumentos(List<DocumentoElectronico> documentos) {
        this.documentos = documentos;
    }
}