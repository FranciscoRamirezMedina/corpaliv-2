package cl.corpaliv.vinculacion.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Gestor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, unique = true)
    public String nombreUsuario;

    @Column(nullable = false)
    public String passwordHash;

    @Enumerated(EnumType.STRING)
    public RolUsuario rol = RolUsuario.GESTOR;

    public boolean activo = true;

    protected Gestor() {
    }

    public Gestor(String nombreUsuario, String passwordHash) {
        this.nombreUsuario = nombreUsuario;
        this.passwordHash = passwordHash;
        this.rol = RolUsuario.GESTOR;
    }
}