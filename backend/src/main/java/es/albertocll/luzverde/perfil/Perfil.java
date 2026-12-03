package es.albertocll.luzverde.perfil;

import es.albertocll.luzverde.usuario.Usuario;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "perfiles")
public class Perfil {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    /** Línea bajo el nombre en el CV, por ejemplo "Camarera con 3 años en sala" o "Desarrollador Java junior". */
    @Column(length = 150)
    private String titular;

    @Column(length = 30)
    private String telefono;

    @Column(length = 200)
    private String linkedin;

    /** Web, portfolio o perfil profesional (GitHub, Behance, una web propia...). */
    @Column(length = 200)
    private String web;

    /** Salario mínimo aceptable, en euros brutos al año. */
    @Column(name = "salario_minimo")
    private Integer salarioMinimo;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Modalidad modalidad;

    @Column(length = 150)
    private String ubicacion;

    /** Turnos, fines de semana, jornada o fecha de incorporación, en texto libre. */
    @Column(length = 300)
    private String disponibilidad;

    /** Permisos de conducir, por ejemplo "B" o "B, C1". */
    @Column(name = "carnet_conducir", length = 30)
    private String carnetConducir;

    @Column(name = "vehiculo_propio")
    private Boolean vehiculoPropio;

    @ElementCollection
    @CollectionTable(name = "perfil_habilidades", joinColumns = @JoinColumn(name = "perfil_id"))
    @OrderColumn(name = "orden")
    private List<HabilidadPerfil> habilidades = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "perfil_experiencias", joinColumns = @JoinColumn(name = "perfil_id"))
    @OrderColumn(name = "orden")
    private List<Experiencia> experiencias = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "perfil_formaciones", joinColumns = @JoinColumn(name = "perfil_id"))
    @OrderColumn(name = "orden")
    private List<Formacion> formaciones = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "perfil_proyectos", joinColumns = @JoinColumn(name = "perfil_id"))
    @OrderColumn(name = "orden")
    private List<Proyecto> proyectos = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "perfil_idiomas", joinColumns = @JoinColumn(name = "perfil_id"))
    @OrderColumn(name = "orden")
    private List<Idioma> idiomas = new ArrayList<>();

    protected Perfil() {
    }

    public Perfil(Usuario usuario) {
        this.usuario = usuario;
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getTitular() {
        return titular;
    }

    public void setTitular(String titular) {
        this.titular = titular;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getLinkedin() {
        return linkedin;
    }

    public void setLinkedin(String linkedin) {
        this.linkedin = linkedin;
    }

    public String getWeb() {
        return web;
    }

    public void setWeb(String web) {
        this.web = web;
    }

    public Integer getSalarioMinimo() {
        return salarioMinimo;
    }

    public void setSalarioMinimo(Integer salarioMinimo) {
        this.salarioMinimo = salarioMinimo;
    }

    public Modalidad getModalidad() {
        return modalidad;
    }

    public void setModalidad(Modalidad modalidad) {
        this.modalidad = modalidad;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public String getDisponibilidad() {
        return disponibilidad;
    }

    public void setDisponibilidad(String disponibilidad) {
        this.disponibilidad = disponibilidad;
    }

    public String getCarnetConducir() {
        return carnetConducir;
    }

    public void setCarnetConducir(String carnetConducir) {
        this.carnetConducir = carnetConducir;
    }

    public Boolean getVehiculoPropio() {
        return vehiculoPropio;
    }

    public void setVehiculoPropio(Boolean vehiculoPropio) {
        this.vehiculoPropio = vehiculoPropio;
    }

    public List<HabilidadPerfil> getHabilidades() {
        return habilidades;
    }

    public List<Experiencia> getExperiencias() {
        return experiencias;
    }

    public List<Formacion> getFormaciones() {
        return formaciones;
    }

    public List<Proyecto> getProyectos() {
        return proyectos;
    }

    public List<Idioma> getIdiomas() {
        return idiomas;
    }
}
