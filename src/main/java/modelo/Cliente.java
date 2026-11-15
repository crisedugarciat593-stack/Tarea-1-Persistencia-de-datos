package modelo;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tb_cliente")
public class Cliente {

    @Id
    @Column(name = "cli_cedula", nullable = false, length = 13)
    private String cedula;

    @Column(name = "cli_nombre", nullable = false)
    private String nombre;

    @Column(name = "cli_correo")
    private String correo;

    // Relación 1 a Muchos con DocumentoElectronico
    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL)
    private List<DocumentoElectronico> documentos = new ArrayList<>();

    public Cliente() {
    }

    public Cliente(String cedula, String nombre, String correo) {
        this.cedula = cedula;
        this.nombre = nombre;
        this.correo = correo;
    }

    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public List<DocumentoElectronico> getDocumentos() {
        return documentos;
    }

    public void setDocumentos(List<DocumentoElectronico> documentos) {
        this.documentos = documentos;
    }
}