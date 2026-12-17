package com.duoc.silos.controller;

import com.duoc.silos.model.Rol;
import com.duoc.silos.model.Usuario;
import com.duoc.silos.repository.UsuarioRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class UsuarioController implements CommandLineRunner {

    public record Registro(@NotBlank String nombre, @Size(min = 6) @NotBlank String password,
                           @NotBlank String pregunta, @NotBlank String respuesta) {}
    public record Login(@NotBlank String nombre, @NotBlank String password) {}
    public record Recuperacion(@NotBlank String nombre, @NotBlank String respuesta,
                               @Size(min = 6) @NotBlank String nuevaPassword) {}
    public record Perfil(@NotBlank String nombre, String password) {}

    private final UsuarioRepository repo;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UsuarioController(UsuarioRepository repo) {
        this.repo = repo;
    }

    /** El registro siempre crea un OPERARIO; el rol lo cambia un administrador. */
    @PostMapping("/auth/registro")
    public ResponseEntity<Usuario> registro(@Valid @RequestBody Registro r) {
        if (repo.findByNombreIgnoreCase(r.nombre().trim()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(
                crear(r.nombre().trim(), Rol.OPERARIO, r.password(), r.pregunta(), r.respuesta()));
    }

    @PostMapping("/auth/login")
    public ResponseEntity<Usuario> login(@Valid @RequestBody Login l) {
        return repo.findByNombreIgnoreCase(l.nombre().trim())
                .filter(u -> encoder.matches(l.password(), u.getPasswordHash()))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    @GetMapping("/auth/pregunta")
    public ResponseEntity<String> pregunta(@RequestParam String nombre) {
        return ResponseEntity.of(repo.findByNombreIgnoreCase(nombre).map(Usuario::getPregunta));
    }

    @PostMapping("/auth/recuperar")
    public ResponseEntity<Void> recuperar(@Valid @RequestBody Recuperacion r) {
        return repo.findByNombreIgnoreCase(r.nombre())
                .filter(u -> encoder.matches(normalizar(r.respuesta()), u.getRespuestaHash()))
                .map(u -> {
                    u.setPasswordHash(encoder.encode(r.nuevaPassword()));
                    repo.save(u);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    @GetMapping("/usuarios")
    public List<Usuario> listar() {
        return repo.findAll();
    }

    @PutMapping("/usuarios/{id}")
    public ResponseEntity<Usuario> perfil(@PathVariable Long id, @Valid @RequestBody Perfil p) {
        var otro = repo.findByNombreIgnoreCase(p.nombre().trim());
        if (otro.isPresent() && !otro.get().getId().equals(id)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        if (p.password() != null && !p.password().isBlank() && p.password().length() < 6) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.of(repo.findById(id).map(u -> {
            u.setNombre(p.nombre().trim());
            if (p.password() != null && !p.password().isBlank()) {
                u.setPasswordHash(encoder.encode(p.password()));
            }
            return repo.save(u);
        }));
    }

    @PatchMapping("/usuarios/{id}/rol")
    public ResponseEntity<Usuario> cambiarRol(@PathVariable Long id, @RequestParam Rol rol) {
        return ResponseEntity.of(repo.findById(id).map(u -> {
            u.setRol(rol);
            return repo.save(u);
        }));
    }

    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /** Usuarios de prueba, uno por rol. */
    @Override
    public void run(String... args) {
        if (repo.count() > 0) return;
        crear("Juan Pérez", Rol.OPERARIO, "silos123", "Ciudad de la granja", "Talca");
        crear("Carlos Silva", Rol.SUPERVISOR, "silos123", "Ciudad de la granja", "Talca");
        crear("Ana Morales", Rol.JEFATURA, "silos123", "Ciudad de la granja", "Talca");
        crear("Admin", Rol.ADMINISTRADOR, "silos123", "Ciudad de la granja", "Talca");
    }

    private Usuario crear(String nombre, Rol rol, String password, String pregunta, String respuesta) {
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setRol(rol);
        u.setPasswordHash(encoder.encode(password));
        u.setPregunta(pregunta);
        u.setRespuestaHash(encoder.encode(normalizar(respuesta)));
        return repo.save(u);
    }

    private static String normalizar(String s) {
        return s.trim().toLowerCase();
    }
}
