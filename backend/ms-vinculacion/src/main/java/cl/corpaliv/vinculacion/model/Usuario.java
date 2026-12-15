package cl.corpaliv.vinculacion.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 100)
    public String nombreCompleto;

    @Column(nullable = false, unique = true, length = 160)
    public String correo;

    @Column(nullable = false, unique = true, length = 60)
    public String nombreUsuario;

    @Column(nullable = false)
    public String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public RolUsuario rol = RolUsuario.COLABORADOR;

    @Column(nullable = false)
    public boolean activo = true;

    protected Usuario() {
    }

    public Usuario(
            String nombreCompleto,
            String correo,
            String nombreUsuario,
            String passwordHash,
            RolUsuario rol
    ) {
        this.nombreCompleto = nombreCompleto;
        this.correo = correo;
        this.nombreUsuario = nombreUsuario;
        this.passwordHash = passwordHash;
        this.rol = rol;
        this.activo = true;
    }
}