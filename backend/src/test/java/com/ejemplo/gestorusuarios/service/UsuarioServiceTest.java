package com.ejemplo.gestorusuarios.service;

import com.ejemplo.gestorusuarios.entity.Usuario;
import com.ejemplo.gestorusuarios.repository.UsuarioRepository;
import com.ejemplo.gestorusuarios.exception.UsuarioNoEncontradoException;
import com.ejemplo.gestorusuarios.exception.UsuarioDuplicadoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias para UsuarioService
 * Utiliza Mockito para simular las dependencias
 */
@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    private Usuario usuarioEjemplo;

    @BeforeEach
    void setUp() {
        usuarioEjemplo = new Usuario();
        usuarioEjemplo.setIdUsuario("TEST001");
        usuarioEjemplo.setNombre("Juan");
        usuarioEjemplo.setApellidos("Pérez García");
        usuarioEjemplo.setRol("Administrador");
        usuarioEjemplo.setAgencia("Oficina Central");
        usuarioEjemplo.setSistema("Sistema Test");
    }

    @Test
    void crearUsuario_DeberiaCrearUsuarioCorrectamente() {
        // Given
        when(usuarioRepository.findByIdUsuario("TEST001")).thenReturn(List.of());
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuarioEjemplo);

        // When
        Usuario resultado = usuarioService.crearUsuario(usuarioEjemplo);

        // Then
        assertNotNull(resultado);
        assertEquals("TEST001", resultado.getIdUsuario()); // Normalizado
        assertEquals("Juan", resultado.getNombre()); // Normalizado
        assertEquals("Pérez García", resultado.getApellidos()); // Normalizado
        assertNotNull(resultado.getFechaCreacion());
        assertNotNull(resultado.getFechaActualizacion());

        verify(usuarioRepository).findByIdUsuario("TEST001");
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void crearUsuario_DeberiaLanzarExcepcionSiUsuarioExiste() {
        // Given
        when(usuarioRepository.findByIdUsuario("TEST001")).thenReturn(List.of(usuarioEjemplo));

        // When & Then
        assertThrows(UsuarioDuplicadoException.class, () -> {
            usuarioService.crearUsuario(usuarioEjemplo);
        });

        verify(usuarioRepository).findByIdUsuario("TEST001");
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void crearUsuario_DeberiaLanzarExcepcionSiCamposObligatoriosVacios() {
        // Given
        Usuario usuarioInvalido = new Usuario();
        usuarioInvalido.setIdUsuario("");
        usuarioInvalido.setNombre("Juan");

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            usuarioService.crearUsuario(usuarioInvalido);
        });

        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void obtenerTodos_DeberiaRetornarListaDeUsuarios() {
        // Given
        List<Usuario> usuarios = Arrays.asList(usuarioEjemplo);
        when(usuarioRepository.findAll()).thenReturn(usuarios);

        // When
        List<Usuario> resultado = usuarioService.obtenerTodos();

        // Then
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("TEST001", resultado.get(0).getIdUsuario());

        verify(usuarioRepository).findAll();
    }

    @Test
    void obtenerPorId_DeberiaRetornarUsuario() {
        // Given
        when(usuarioRepository.findById("TEST001")).thenReturn(Optional.of(usuarioEjemplo));

        // When
        Usuario resultado = usuarioService.obtenerPorId("TEST001");

        // Then
        assertNotNull(resultado);
        assertEquals("TEST001", resultado.getIdUsuario());

        verify(usuarioRepository).findById("TEST001");
    }

    @Test
    void obtenerPorId_DeberiaLanzarExcepcionSiNoExiste() {
        // Given
        when(usuarioRepository.findById("INEXISTENTE")).thenReturn(Optional.empty());

        // When & Then
        assertThrows(UsuarioNoEncontradoException.class, () -> {
            usuarioService.obtenerPorId("INEXISTENTE");
        });

        verify(usuarioRepository).findById("INEXISTENTE");
    }

    @Test
    void eliminarUsuario_DeberiaEliminarCorrectamente() {
        // Given
        when(usuarioRepository.findByIdUsuario("TEST001")).thenReturn(List.of(usuarioEjemplo));

        // When
        usuarioService.eliminarUsuario("TEST001");

        // Then
        verify(usuarioRepository).findByIdUsuario("TEST001");
        verify(usuarioRepository).deleteById("TEST001");
    }

    @Test
    void eliminarUsuario_DeberiaLanzarExcepcionSiNoExiste() {
        // Given
        when(usuarioRepository.findByIdUsuario("INEXISTENTE")).thenReturn(List.of());

        // When & Then
        assertThrows(UsuarioNoEncontradoException.class, () -> {
            usuarioService.eliminarUsuario("INEXISTENTE");
        });

        verify(usuarioRepository).findByIdUsuario("INEXISTENTE");
        verify(usuarioRepository, never()).deleteById(any());
    }

    @Test
    void actualizarUsuario_DeberiaActualizarCuandoExiste() {
        // Given
        Usuario usuarioExistente = new Usuario();
        usuarioExistente.setIdUsuario("TEST001");
        usuarioExistente.setNombre("Juan Original");
        usuarioExistente.setApellidos("Apellidos Original");
        usuarioExistente.setRol("Rol Original");
        usuarioExistente.setAgencia("Agencia Original");
        usuarioExistente.setSistema("Sistema Original");

        Usuario datosActualizados = new Usuario();
        datosActualizados.setIdUsuario("TEST001");
        datosActualizados.setNombre("Juan Actualizado");
        datosActualizados.setApellidos("Apellidos Actualizado");
        datosActualizados.setRol("Administrador Senior");
        datosActualizados.setAgencia("Oficina Norte");
        datosActualizados.setSistema("Sistema Nuevo");

        when(usuarioRepository.findById("TEST001")).thenReturn(Optional.of(usuarioExistente));
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuarioExistente);

        // When
        Usuario resultado = usuarioService.actualizarUsuario("TEST001", datosActualizados);

        // Then
        assertNotNull(resultado);
        assertEquals("TEST001", resultado.getIdUsuario());
        assertNotNull(resultado.getFechaActualizacion());

        verify(usuarioRepository).findById("TEST001");
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void actualizarUsuario_DeberiaLanzarExcepcionCuandoNoExiste() {
        // Given
        Usuario datosActualizados = new Usuario();
        datosActualizados.setIdUsuario("INEXISTENTE");
        datosActualizados.setNombre("Juan");
        datosActualizados.setApellidos("Pérez");
        datosActualizados.setRol("Admin");
        datosActualizados.setAgencia("Oficina");
        datosActualizados.setSistema("Sistema");

        when(usuarioRepository.findById("INEXISTENTE")).thenReturn(Optional.empty());

        // When & Then
        assertThrows(UsuarioNoEncontradoException.class, () -> {
            usuarioService.actualizarUsuario("INEXISTENTE", datosActualizados);
        });

        verify(usuarioRepository).findById("INEXISTENTE");
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void actualizarUsuario_DeberiaLanzarExcepcionConCamposInvalidos() {
        // Given
        Usuario usuarioExistente = new Usuario();
        usuarioExistente.setIdUsuario("TEST001");
        usuarioExistente.setNombre("Juan Original");

        Usuario datosInvalidos = new Usuario();
        datosInvalidos.setIdUsuario("TEST001");
        datosInvalidos.setNombre(""); // Campo vacío
        datosInvalidos.setApellidos("Apellidos");
        datosInvalidos.setRol("Rol");
        datosInvalidos.setAgencia("Agencia");
        datosInvalidos.setSistema("Sistema");

        when(usuarioRepository.findById("TEST001")).thenReturn(Optional.of(usuarioExistente));

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            usuarioService.actualizarUsuario("TEST001", datosInvalidos);
        });

        verify(usuarioRepository).findById("TEST001");
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void listarUsuarios_DeberiaRetornarTodosLosUsuarios() {
        // Given
        Usuario usuario1 = new Usuario();
        usuario1.setIdUsuario("USER001");
        usuario1.setNombre("Juan");
        usuario1.setApellidos("Pérez");
        usuario1.setRol("Admin");
        usuario1.setAgencia("Central");
        usuario1.setSistema("Sistema1");

        Usuario usuario2 = new Usuario();
        usuario2.setIdUsuario("USER002");
        usuario2.setNombre("María");
        usuario2.setApellidos("García");
        usuario2.setRol("User");
        usuario2.setAgencia("Norte");
        usuario2.setSistema("Sistema2");

        List<Usuario> listaCompleta = Arrays.asList(usuario1, usuario2);
        when(usuarioRepository.findAll()).thenReturn(listaCompleta);

        // When
        List<Usuario> resultado = usuarioService.obtenerTodos();

        // Then
        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        assertEquals("USER001", resultado.get(0).getIdUsuario());
        assertEquals("USER002", resultado.get(1).getIdUsuario());
        assertEquals("Juan", resultado.get(0).getNombre());
        assertEquals("María", resultado.get(1).getNombre());

        verify(usuarioRepository).findAll();
    }

    @Test
    void listarUsuarios_DeberiaRetornarListaVacia() {
        // Given
        when(usuarioRepository.findAll()).thenReturn(Arrays.asList());

        // When
        List<Usuario> resultado = usuarioService.obtenerTodos();

        // Then
        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
        assertEquals(0, resultado.size());

        verify(usuarioRepository).findAll();
    }

    @Test
    void crearUsuario_DeberiaValidarNormalizacionDeCampos() {
        // Given
        Usuario usuarioConEspacios = new Usuario();
        usuarioConEspacios.setIdUsuario("TEST001");
        usuarioConEspacios.setNombre("  juan   carlos  ");
        usuarioConEspacios.setApellidos(" pérez   garcía ");
        usuarioConEspacios.setRol(" administrador ");
        usuarioConEspacios.setAgencia(" oficina   central ");
        usuarioConEspacios.setSistema("  sistema   test  ");

        when(usuarioRepository.findByIdUsuario("TEST001")).thenReturn(List.of());
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Usuario resultado = usuarioService.crearUsuario(usuarioConEspacios);

        // Then
        assertNotNull(resultado);
        assertEquals("Juan Carlos", resultado.getNombre()); // Normalizado
        assertEquals("Pérez García", resultado.getApellidos()); // Normalizado
        assertEquals("Administrador", resultado.getRol()); // Normalizado
        assertEquals("Oficina Central", resultado.getAgencia()); // Normalizado
        assertEquals("Sistema Test", resultado.getSistema()); // Normalizado
        assertNotNull(resultado.getFechaCreacion());
        assertNotNull(resultado.getFechaActualizacion());

        verify(usuarioRepository).findByIdUsuario("TEST001");
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void actualizarUsuario_DeberiaValidarNormalizacionDeCampos() {
        // Given
        Usuario usuarioExistente = new Usuario();
        usuarioExistente.setIdUsuario("TEST001");
        usuarioExistente.setNombre("Juan Original");

        Usuario datosConEspacios = new Usuario();
        datosConEspacios.setIdUsuario("TEST001");
        datosConEspacios.setNombre("  maría   elena  ");
        datosConEspacios.setApellidos(" rodríguez   lópez ");
        datosConEspacios.setRol(" supervisor ");
        datosConEspacios.setAgencia(" oficina   sur ");
        datosConEspacios.setSistema("  nuevo   sistema  ");

        when(usuarioRepository.findById("TEST001")).thenReturn(Optional.of(usuarioExistente));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Usuario resultado = usuarioService.actualizarUsuario("TEST001", datosConEspacios);

        // Then
        assertNotNull(resultado);
        assertEquals("María Elena", resultado.getNombre()); // Normalizado
        assertEquals("Rodríguez López", resultado.getApellidos()); // Normalizado
        assertEquals("Supervisor", resultado.getRol()); // Normalizado
        assertEquals("Oficina Sur", resultado.getAgencia()); // Normalizado
        assertEquals("Nuevo Sistema", resultado.getSistema()); // Normalizado
        assertNotNull(resultado.getFechaActualizacion());

        verify(usuarioRepository).findById("TEST001");
        verify(usuarioRepository).save(any(Usuario.class));
    }
}