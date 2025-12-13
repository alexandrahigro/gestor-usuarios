package com.ejemplo.gestorusuarios.controller;

import com.ejemplo.gestorusuarios.entity.Usuario;
import com.ejemplo.gestorusuarios.repository.UsuarioRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

/**
 * Pruebas de integración completas para UsuarioController
 * Utiliza @SpringBootTest para cargar el contexto completo de Spring
 * y @AutoConfigureMockMvc para configurar MockMvc
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Usuario usuarioEjemplo;

    @BeforeEach
    void setUp() {
        // Limpiar base de datos antes de cada prueba
        usuarioRepository.deleteAll();

        // Crear usuario de ejemplo con fechas configuradas
        usuarioEjemplo = new Usuario();
        usuarioEjemplo.setIdUsuario("TEST001");
        usuarioEjemplo.setNombre("Juan");
        usuarioEjemplo.setApellidos("Pérez García");
        usuarioEjemplo.setRol("Administrador");
        usuarioEjemplo.setAgencia("Oficina Central");
        usuarioEjemplo.setSistema("Sistema Test");
        usuarioEjemplo.setFechaCreacion(java.time.LocalDateTime.now());
        usuarioEjemplo.setFechaActualizacion(java.time.LocalDateTime.now());
    }

    @Test
    void postUsuarios_DeberiaCrearUsuarioYRetornar201() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(usuarioEjemplo)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idUsuario").value("TEST001"))
                .andExpect(jsonPath("$.nombre").value("Juan"))
                .andExpect(jsonPath("$.apellidos").value("Pérez García"))
                .andExpect(jsonPath("$.rol").value("Administrador"))
                .andExpect(jsonPath("$.agencia").value("Oficina Central"))
                .andExpect(jsonPath("$.sistema").value("Sistema Test"))
                .andExpect(jsonPath("$.fechaCreacion").exists())
                .andExpect(jsonPath("$.fechaActualizacion").exists());

        // Verificar que el usuario fue guardado en la base de datos
        assert !usuarioRepository.findByIdUsuario("TEST001").isEmpty();
    }

    @Test
    void postUsuarios_DeberiaRetornar400SiDatosInvalidos() throws Exception {
        // Given - Usuario con datos inválidos (sin campos obligatorios)
        Usuario usuarioInvalido = new Usuario();
        usuarioInvalido.setIdUsuario(""); // ID vacío
        usuarioInvalido.setNombre("Juan");

        // When & Then
        mockMvc.perform(post("/api/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(usuarioInvalido)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.ok").value(false))
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    void postUsuarios_DeberiaRetornar400SiUsuarioDuplicado() throws Exception {
        // Given - Primero crear un usuario
        usuarioRepository.save(usuarioEjemplo);

        // When & Then - Intentar crear el mismo usuario otra vez
        mockMvc.perform(post("/api/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(usuarioEjemplo)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.ok").value(false))
                .andExpect(jsonPath("$.mensaje").value(containsString("Ya existe un usuario con ID: TEST001")));
    }

    @Test
    void getUsuarios_DeberiaRetornar200YListaJSON() throws Exception {
        // Given - Crear algunos usuarios de prueba
        Usuario usuario1 = new Usuario();
        usuario1.setIdUsuario("USR001");
        usuario1.setNombre("Ana");
        usuario1.setApellidos("González");
        usuario1.setRol("Usuario");
        usuario1.setAgencia("Norte");
        usuario1.setSistema("Sistema A");
        usuario1.setFechaCreacion(java.time.LocalDateTime.now());
        usuario1.setFechaActualizacion(java.time.LocalDateTime.now());

        Usuario usuario2 = new Usuario();
        usuario2.setIdUsuario("USR002");
        usuario2.setNombre("Carlos");
        usuario2.setApellidos("Martínez");
        usuario2.setRol("Supervisor");
        usuario2.setAgencia("Sur");
        usuario2.setSistema("Sistema B");
        usuario2.setFechaCreacion(java.time.LocalDateTime.now());
        usuario2.setFechaActualizacion(java.time.LocalDateTime.now());

        usuarioRepository.save(usuario1);
        usuarioRepository.save(usuario2);

        // When & Then
        mockMvc.perform(get("/api/usuarios")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].idUsuario").value("USR001"))
                .andExpect(jsonPath("$[0].nombre").value("Ana"))
                .andExpect(jsonPath("$[1].idUsuario").value("USR002"))
                .andExpect(jsonPath("$[1].nombre").value("Carlos"));
    }

    @Test
    void getUsuarios_DeberiaRetornar200YListaVaciaSiNoHayUsuarios() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/usuarios")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void putUsuarios_DeberiaActualizarSiExiste() throws Exception {
        // Given - Crear usuario inicial
        usuarioRepository.save(usuarioEjemplo);

        // Preparar datos actualizados
        Usuario usuarioActualizado = new Usuario();
        usuarioActualizado.setIdUsuario("TEST001");
        usuarioActualizado.setNombre("Juan Carlos");
        usuarioActualizado.setApellidos("Pérez García Actualizado");
        usuarioActualizado.setRol("Super Administrador");
        usuarioActualizado.setAgencia("Oficina Principal");
        usuarioActualizado.setSistema("Sistema Actualizado");

        // When & Then
        mockMvc.perform(put("/api/usuarios/TEST001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(usuarioActualizado)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idUsuario").value("TEST001"))
                .andExpect(jsonPath("$.nombre").value("Juan Carlos"))
                .andExpect(jsonPath("$.apellidos").value("Pérez García Actualizado"))
                .andExpect(jsonPath("$.rol").value("Super Administrador"))
                .andExpect(jsonPath("$.agencia").value("Oficina Principal"))
                .andExpect(jsonPath("$.sistema").value("Sistema Actualizado"))
                .andExpect(jsonPath("$.fechaActualizacion").exists());

        // Verificar que los cambios se guardaron en la base de datos
        Usuario usuarioGuardado = usuarioRepository.findById("TEST001").orElse(null);
        assert usuarioGuardado != null;
        assert usuarioGuardado.getNombre().equals("Juan Carlos");
        assert usuarioGuardado.getRol().equals("Super Administrador");
    }

    @Test
    void putUsuarios_DeberiaRetornar404SiNoExiste() throws Exception {
        // Given - Usuario que no existe
        Usuario usuarioInexistente = new Usuario();
        usuarioInexistente.setIdUsuario("INEXISTENTE");
        usuarioInexistente.setNombre("Usuario");
        usuarioInexistente.setApellidos("Inexistente");
        usuarioInexistente.setRol("Admin");
        usuarioInexistente.setAgencia("Ninguna");
        usuarioInexistente.setSistema("Ninguno");

        // When & Then
        mockMvc.perform(put("/api/usuarios/INEXISTENTE")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(usuarioInexistente)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.ok").value(false))
                .andExpect(jsonPath("$.mensaje").value(containsString("Usuario no encontrado con ID: INEXISTENTE")));
    }

    @Test
    void getUsuarioById_DeberiaRetornar200SiExiste() throws Exception {
        // Given
        usuarioRepository.save(usuarioEjemplo);

        // When & Then
        mockMvc.perform(get("/api/usuarios/TEST001")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.idUsuario").value("TEST001"))
                .andExpect(jsonPath("$.nombre").value("Juan"))
                .andExpect(jsonPath("$.apellidos").value("Pérez García"));
    }

    @Test
    void getUsuarioById_DeberiaRetornar404SiNoExiste() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/usuarios/INEXISTENTE")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.ok").value(false))
                .andExpect(jsonPath("$.mensaje").value(containsString("Usuario no encontrado con ID: INEXISTENTE")));
    }

    @Test
    void deleteUsuario_DeberiaRetornar200SiExiste() throws Exception {
        // Given
        usuarioRepository.save(usuarioEjemplo);

        // When & Then
        mockMvc.perform(delete("/api/usuarios/TEST001")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.ok").value(true))
                .andExpect(jsonPath("$.mensaje").value("Usuario eliminado correctamente"));

        // Verificar que el usuario fue eliminado de la base de datos
        assert usuarioRepository.findByIdUsuario("TEST001").isEmpty();
    }

    @Test
    void deleteUsuario_DeberiaRetornar404SiNoExiste() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/usuarios/INEXISTENTE")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.ok").value(false))
                .andExpect(jsonPath("$.mensaje")
                        .value(containsString("No se puede eliminar. Usuario no encontrado con ID: INEXISTENTE")));
    }

    @Test
    void getBuscarUsuarios_DeberiaFiltrarCorrectamente() throws Exception {
        // Given - Crear varios usuarios
        Usuario usuario1 = new Usuario();
        usuario1.setIdUsuario("ADM001");
        usuario1.setNombre("Pedro");
        usuario1.setApellidos("Admin Pérez");
        usuario1.setRol("Administrador");
        usuario1.setAgencia("Centro");
        usuario1.setSistema("Sistema Admin");
        usuario1.setFechaCreacion(java.time.LocalDateTime.now());
        usuario1.setFechaActualizacion(java.time.LocalDateTime.now());

        Usuario usuario2 = new Usuario();
        usuario2.setIdUsuario("USR001");
        usuario2.setNombre("María");
        usuario2.setApellidos("User González");
        usuario2.setRol("Usuario");
        usuario2.setAgencia("Norte");
        usuario2.setSistema("Sistema User");
        usuario2.setFechaCreacion(java.time.LocalDateTime.now());
        usuario2.setFechaActualizacion(java.time.LocalDateTime.now());

        usuarioRepository.save(usuario1);
        usuarioRepository.save(usuario2);

        // When & Then - Filtrar por rol "Administrador"
        mockMvc.perform(get("/api/usuarios/buscar")
                .param("rol", "Administrador")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].idUsuario").value("ADM001"))
                .andExpect(jsonPath("$[0].rol").value("Administrador"));

        // Filtrar por nombre "María"
        mockMvc.perform(get("/api/usuarios/buscar")
                .param("nombre", "María")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre").value("María"));
    }

    @Test
    void putUsuarios_DeberiaRetornar400ConDatosInvalidos() throws Exception {
        // Given - Usuario existente
        usuarioRepository.save(usuarioEjemplo);

        // Usuario con datos inválidos (campos obligatorios vacíos)
        Usuario usuarioInvalido = new Usuario();
        usuarioInvalido.setIdUsuario("TEST001");
        usuarioInvalido.setNombre(""); // Campo obligatorio vacío
        usuarioInvalido.setApellidos("Apellidos");
        usuarioInvalido.setRol("Rol");
        usuarioInvalido.setAgencia("Agencia");
        usuarioInvalido.setSistema("Sistema");

        // When & Then
        mockMvc.perform(put("/api/usuarios/TEST001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(usuarioInvalido)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.ok").value(false))
                .andExpect(jsonPath("$.mensaje").exists());
    }
}