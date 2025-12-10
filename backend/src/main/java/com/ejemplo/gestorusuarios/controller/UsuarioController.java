package com.ejemplo.gestorusuarios.controller;

import com.ejemplo.gestorusuarios.entity.Usuario;
import com.ejemplo.gestorusuarios.service.UsuarioService;
import com.ejemplo.gestorusuarios.exception.UsuarioNoEncontradoException;
import com.ejemplo.gestorusuarios.exception.UsuarioDuplicadoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "http://localhost:3000")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    /**
     * GET /api/usuarios - Obtener todos los usuarios
     */
    @GetMapping
    public ResponseEntity<List<Usuario>> obtenerUsuarios() {
        List<Usuario> usuarios = usuarioService.obtenerTodos();
        return ResponseEntity.ok(usuarios);
    }

    /**
     * GET /api/usuarios/buscar - Buscar usuarios con filtros opcionales
     */
    @GetMapping("/buscar")
    public ResponseEntity<List<Usuario>> buscarUsuarios(
            @RequestParam(required = false) String idUsuario,
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String apellidos,
            @RequestParam(required = false) String rol,
            @RequestParam(required = false) String agencia,
            @RequestParam(required = false) String sistema) {

        List<Usuario> usuarios = usuarioService.obtenerTodos();

        // Aplicar filtros si se proporcionan parámetros
        if (idUsuario != null || nombre != null || apellidos != null ||
                rol != null || agencia != null || sistema != null) {

            usuarios = usuarios.stream()
                    .filter(u -> idUsuario == null || u.getIdUsuario().toLowerCase().contains(idUsuario.toLowerCase()))
                    .filter(u -> nombre == null || u.getNombre().toLowerCase().contains(nombre.toLowerCase()))
                    .filter(u -> apellidos == null || u.getApellidos().toLowerCase().contains(apellidos.toLowerCase()))
                    .filter(u -> rol == null || u.getRol().toLowerCase().contains(rol.toLowerCase()))
                    .filter(u -> agencia == null || u.getAgencia().toLowerCase().contains(agencia.toLowerCase()))
                    .filter(u -> sistema == null || u.getSistema().toLowerCase().contains(sistema.toLowerCase()))
                    .collect(Collectors.toList());
        }

        return ResponseEntity.ok(usuarios);
    }

    /**
     * GET /api/usuarios/{id} - Obtener usuario por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Usuario> obtenerUsuarioPorId(@PathVariable String id) {
        Usuario usuario = usuarioService.obtenerPorId(id);
        return ResponseEntity.ok(usuario);
    }

    /**
     * POST /api/usuarios - Crear nuevo usuario
     */
    @PostMapping
    public ResponseEntity<Usuario> crearUsuario(@RequestBody Usuario usuario) {
        Usuario usuarioCreado = usuarioService.crearUsuario(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioCreado);
    }

    /**
     * PUT /api/usuarios/{id} - Actualizar usuario existente
     */
    @PutMapping("/{id}")
    public ResponseEntity<Usuario> actualizarUsuario(@PathVariable String id, @RequestBody Usuario usuario) {
        Usuario usuarioActualizado = usuarioService.actualizarUsuario(id, usuario);
        return ResponseEntity.ok(usuarioActualizado);
    }

    /**
     * DELETE /api/usuarios/{id} - Eliminar usuario
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminarUsuario(@PathVariable String id) {
        usuarioService.eliminarUsuario(id);

        Map<String, Object> response = new HashMap<>();
        response.put("ok", true);
        response.put("mensaje", "Usuario eliminado correctamente");

        return ResponseEntity.ok(response);
    }

    /**
     * Manejo de excepción: Usuario no encontrado
     */
    @ExceptionHandler(UsuarioNoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> manejarUsuarioNoEncontrado(UsuarioNoEncontradoException e) {
        Map<String, Object> response = new HashMap<>();
        response.put("ok", false);
        response.put("mensaje", e.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    /**
     * Manejo de excepción: Usuario duplicado
     */
    @ExceptionHandler(UsuarioDuplicadoException.class)
    public ResponseEntity<Map<String, Object>> manejarUsuarioDuplicado(UsuarioDuplicadoException e) {
        Map<String, Object> response = new HashMap<>();
        response.put("ok", false);
        response.put("mensaje", e.getMessage());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Manejo de excepción: Argumentos inválidos (validaciones)
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> manejarArgumentosInvalidos(IllegalArgumentException e) {
        Map<String, Object> response = new HashMap<>();
        response.put("ok", false);
        response.put("mensaje", e.getMessage());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Manejo global de excepciones no controladas
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> manejarExcepcionGeneral(Exception e) {
        Map<String, Object> response = new HashMap<>();
        response.put("ok", false);
        response.put("mensaje", "Error interno del servidor: " + e.getMessage());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}