package com.ejemplo.gestorusuarios.service;

import com.ejemplo.gestorusuarios.entity.Usuario;
import com.ejemplo.gestorusuarios.repository.UsuarioRepository;
import com.ejemplo.gestorusuarios.exception.UsuarioNoEncontradoException;
import com.ejemplo.gestorusuarios.exception.UsuarioDuplicadoException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    /**
     * Crear un nuevo usuario con validaciones y normalización
     */
    public Usuario crearUsuario(Usuario usuario) {
        // Validar campos obligatorios
        validarCamposObligatorios(usuario);

        // Validar que el usuario no exista
        if (existeUsuario(usuario.getIdUsuario())) {
            throw new UsuarioDuplicadoException("Ya existe un usuario con ID: " + usuario.getIdUsuario());
        }

        // Normalizar campos de texto
        usuario.setNombre(normalize(usuario.getNombre()));
        usuario.setApellidos(normalize(usuario.getApellidos()));
        usuario.setRol(normalize(usuario.getRol()));
        usuario.setAgencia(normalize(usuario.getAgencia()));
        usuario.setSistema(normalize(usuario.getSistema()));

        // Asignar fechas
        LocalDateTime ahora = LocalDateTime.now();
        usuario.setFechaCreacion(ahora);
        usuario.setFechaActualizacion(ahora);

        return usuarioRepository.save(usuario);
    }

    /**
     * Obtener todos los usuarios
     */
    public List<Usuario> obtenerTodos() {
        return usuarioRepository.findAll();
    }

    /**
     * Obtener usuario por ID
     */
    public Usuario obtenerPorId(String idUsuario) {
        return usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new UsuarioNoEncontradoException("Usuario no encontrado con ID: " + idUsuario));
    }

    /**
     * Actualizar usuario existente
     */
    public Usuario actualizarUsuario(String idUsuario, Usuario datos) {
        // Verificar que el usuario existe
        Usuario usuarioExistente = obtenerPorId(idUsuario);

        // Validar campos obligatorios de los datos actualizados
        validarCamposObligatorios(datos);

        // Actualizar campos con normalización
        usuarioExistente.setNombre(normalize(datos.getNombre()));
        usuarioExistente.setApellidos(normalize(datos.getApellidos()));
        usuarioExistente.setRol(normalize(datos.getRol()));
        usuarioExistente.setAgencia(normalize(datos.getAgencia()));
        usuarioExistente.setSistema(normalize(datos.getSistema()));

        // Actualizar fecha de actualización
        usuarioExistente.setFechaActualizacion(LocalDateTime.now());

        return usuarioRepository.save(usuarioExistente);
    }

    /**
     * Eliminar usuario por ID
     */
    public void eliminarUsuario(String idUsuario) {
        // Verificar que el usuario existe antes de eliminar
        if (!existeUsuario(idUsuario)) {
            throw new UsuarioNoEncontradoException("No se puede eliminar. Usuario no encontrado con ID: " + idUsuario);
        }

        usuarioRepository.deleteById(idUsuario);
    }

    /**
     * Método privado para validar campos obligatorios
     */
    private void validarCamposObligatorios(Usuario usuario) {
        if (usuario.getIdUsuario() == null || usuario.getIdUsuario().trim().isEmpty()) {
            throw new IllegalArgumentException("El ID del usuario es obligatorio");
        }
        if (usuario.getNombre() == null || usuario.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (usuario.getApellidos() == null || usuario.getApellidos().trim().isEmpty()) {
            throw new IllegalArgumentException("Los apellidos son obligatorios");
        }
        if (usuario.getRol() == null || usuario.getRol().trim().isEmpty()) {
            throw new IllegalArgumentException("El rol es obligatorio");
        }
        if (usuario.getAgencia() == null || usuario.getAgencia().trim().isEmpty()) {
            throw new IllegalArgumentException("La agencia es obligatoria");
        }
        if (usuario.getSistema() == null || usuario.getSistema().trim().isEmpty()) {
            throw new IllegalArgumentException("El sistema es obligatorio");
        }
    }

    /**
     * Método privado para normalizar textos
     * - Elimina espacios duplicados
     * - Convierte a formato título (primera letra mayúscula)
     */
    private String normalize(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return valor;
        }

        // Eliminar espacios duplicados y recortar espacios al inicio/final
        String valorLimpio = valor.trim().replaceAll("\\s+", " ");

        // Convertir a formato título (primera letra mayúscula de cada palabra)
        StringBuilder resultado = new StringBuilder();
        String[] palabras = valorLimpio.toLowerCase().split(" ");

        for (int i = 0; i < palabras.length; i++) {
            if (palabras[i].length() > 0) {
                // Capitalizar primera letra de cada palabra
                String palabraCapitalizada = palabras[i].substring(0, 1).toUpperCase() +
                        palabras[i].substring(1);
                resultado.append(palabraCapitalizada);

                // Agregar espacio entre palabras (excepto la última)
                if (i < palabras.length - 1) {
                    resultado.append(" ");
                }
            }
        }

        return resultado.toString();
    }

    /**
     * Método helper para verificar si existe un usuario sin usar count_big
     */
    private boolean existeUsuario(String idUsuario) {
        return !usuarioRepository.findByIdUsuario(idUsuario).isEmpty();
    }
}