import React, { useState, useEffect } from 'react';
import { createUsuario, updateUsuario } from '../api';

const UsuarioForm = ({ modo, usuarioInicial, onCancelar, onGuardado }) => {
  const [usuario, setUsuario] = useState({
    idUsuario: '',
    nombre: '',
    apellidos: '',
    rol: '',
    agencia: '',
    sistema: ''
  });

  const [loading, setLoading] = useState(false);
  const [mensaje, setMensaje] = useState('');
  const [tipoMensaje, setTipoMensaje] = useState(''); // 'success', 'error'

  // Inicializar formulario
  useEffect(() => {
    if (usuarioInicial) {
      setUsuario({
        idUsuario: usuarioInicial.idUsuario || '',
        nombre: usuarioInicial.nombre || '',
        apellidos: usuarioInicial.apellidos || '',
        rol: usuarioInicial.rol || '',
        agencia: usuarioInicial.agencia || '',
        sistema: usuarioInicial.sistema || ''
      });
    } else {
      setUsuario({
        idUsuario: '',
        nombre: '',
        apellidos: '',
        rol: '',
        agencia: '',
        sistema: ''
      });
    }
  }, [usuarioInicial]);

  // Manejar cambios en el formulario
  const handleChange = (campo, valor) => {
    setUsuario(prev => ({
      ...prev,
      [campo]: valor
    }));
    // Limpiar mensajes al cambiar datos
    if (mensaje) {
      setMensaje('');
      setTipoMensaje('');
    }
  };

  // Validar formulario
  const validarFormulario = () => {
    const errores = [];
    
    if (!usuario.idUsuario.trim()) errores.push('ID Usuario es obligatorio');
    if (!usuario.nombre.trim()) errores.push('Nombre es obligatorio');
    if (!usuario.apellidos.trim()) errores.push('Apellidos son obligatorios');
    if (!usuario.rol.trim()) errores.push('Rol es obligatorio');
    if (!usuario.agencia.trim()) errores.push('Agencia es obligatoria');
    if (!usuario.sistema.trim()) errores.push('Sistema es obligatorio');
    
    return errores;
  };

  // Enviar formulario
  const handleSubmit = async (e) => {
    e.preventDefault();
    
    // Validar
    const errores = validarFormulario();
    if (errores.length > 0) {
      setMensaje(errores.join(', '));
      setTipoMensaje('error');
      return;
    }

    try {
      setLoading(true);
      setMensaje('');
      
      let usuarioGuardado;
      
      if (modo === 'crear') {
        usuarioGuardado = await createUsuario(usuario);
        setMensaje('Usuario creado exitosamente');
      } else if (modo === 'editar') {
        usuarioGuardado = await updateUsuario(usuario.idUsuario, usuario);
        setMensaje('Usuario actualizado exitosamente');
      }
      
      setTipoMensaje('success');
      
      // Notificar al padre después de un breve delay
      setTimeout(() => {
        onGuardado && onGuardado(usuarioGuardado);
      }, 1500);
      
    } catch (error) {
      console.error("Error en llamada a API", error);
      
      let errorMessage = 'No hay conexión con el servidor';
      if (error.response) {
        const backendMessage = error.response.data?.mensaje || "Error al guardar el usuario";
        errorMessage = backendMessage;
      }
      
      setMensaje(errorMessage);
      setTipoMensaje('error');
    } finally {
      setLoading(false);
    }
  };

  const titulo = modo === 'crear' ? 'Crear Nuevo Usuario' : 'Editar Usuario';
  const textoBoton = modo === 'crear' ? 'Crear Usuario' : 'Actualizar Usuario';

  return (
    <div className="usuario-form">
      <div className="form-header">
        <h2>{titulo}</h2>
        <button 
          className="btn btn-secondary"
          onClick={() => onCancelar && onCancelar()}
          disabled={loading}
        >
          Volver
        </button>
      </div>

      {/* Mensajes */}
      {mensaje && (
        <div className={`mensaje ${tipoMensaje === 'success' ? 'success' : 'error'}`}>
          {mensaje}
        </div>
      )}

      <form onSubmit={handleSubmit} className="form">
        <div className="form-group">
          <label htmlFor="idUsuario">ID Usuario *</label>
          <input
            type="text"
            id="idUsuario"
            value={usuario.idUsuario}
            onChange={(e) => handleChange('idUsuario', e.target.value)}
            disabled={modo === 'editar' || loading}
            required
          />
        </div>

        <div className="form-group">
          <label htmlFor="nombre">Nombre *</label>
          <input
            type="text"
            id="nombre"
            value={usuario.nombre}
            onChange={(e) => handleChange('nombre', e.target.value)}
            disabled={loading}
            required
          />
        </div>

        <div className="form-group">
          <label htmlFor="apellidos">Apellidos *</label>
          <input
            type="text"
            id="apellidos"
            value={usuario.apellidos}
            onChange={(e) => handleChange('apellidos', e.target.value)}
            disabled={loading}
            required
          />
        </div>

        <div className="form-group">
          <label htmlFor="rol">Rol *</label>
          <input
            type="text"
            id="rol"
            value={usuario.rol}
            onChange={(e) => handleChange('rol', e.target.value)}
            disabled={loading}
            required
          />
        </div>

        <div className="form-group">
          <label htmlFor="agencia">Agencia *</label>
          <input
            type="text"
            id="agencia"
            value={usuario.agencia}
            onChange={(e) => handleChange('agencia', e.target.value)}
            disabled={loading}
            required
          />
        </div>

        <div className="form-group">
          <label htmlFor="sistema">Sistema *</label>
          <input
            type="text"
            id="sistema"
            value={usuario.sistema}
            onChange={(e) => handleChange('sistema', e.target.value)}
            disabled={loading}
            required
          />
        </div>

        <div className="form-actions">
          <button 
            type="button" 
            className="btn btn-secondary"
            onClick={() => onCancelar && onCancelar()}
            disabled={loading}
          >
            Cancelar
          </button>
          <button 
            type="submit" 
            className="btn btn-primary"
            disabled={loading}
          >
            {loading ? 'Guardando...' : textoBoton}
          </button>
        </div>
      </form>
    </div>
  );
};

export default UsuarioForm;