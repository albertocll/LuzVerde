package es.albertocll.luzverde.plan;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * La suscripción Premium de un usuario. El token de compra solo puede pertenecer a una cuenta,
 * así nadie reutiliza la compra de otro.
 */
@Entity
@Table(name = "suscripciones")
public class Suscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false, unique = true)
    private Long usuarioId;

    @Column(name = "producto_id", nullable = false, length = 100)
    private String productoId;

    @Column(name = "token_compra", nullable = false, unique = true, length = 1024)
    private String tokenCompra;

    @Column(nullable = false, length = 60)
    private String estado;

    @Column(name = "caduca_en", nullable = false)
    private Instant caducaEn;

    @Column(name = "comprobado_en", nullable = false)
    private Instant comprobadoEn;

    protected Suscripcion() {
    }

    public Suscripcion(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    /** Copia lo que dice Google Play de la compra. */
    public void actualizar(String productoId, String tokenCompra, EstadoCompra compra, Instant ahora) {
        this.productoId = productoId;
        this.tokenCompra = tokenCompra;
        this.estado = compra.estado();
        this.caducaEn = compra.caducaEn();
        this.comprobadoEn = ahora;
    }

    public boolean activaEn(Instant momento) {
        return caducaEn != null && caducaEn.isAfter(momento);
    }

    public Long getId() {
        return id;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public String getProductoId() {
        return productoId;
    }

    public String getTokenCompra() {
        return tokenCompra;
    }

    public String getEstado() {
        return estado;
    }

    public Instant getCaducaEn() {
        return caducaEn;
    }

    public Instant getComprobadoEn() {
        return comprobadoEn;
    }
}
