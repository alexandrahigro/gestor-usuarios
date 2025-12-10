import React, { useState, useEffect } from 'react';
import { getUsuarios, deleteUsuario } from '../api';

const UsuarioList = ({ onNuevoUsuario, onEditarUsuario, onUsuarioEliminado }) => {
  const [usuarios, setUsuarios] = useState([]);
  const [filtros, setFiltros] = useState({
    idUsuario: '',
    nombre: '',
    apellidos: '',
    rol: '',
    agencia: '',
    sistema: ''
  });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Cargar usuarios al montar el componente
  useEffect(() => {
    cargarUsuarios();
  }, []);

  const cargarUsuarios = async () => {
    try {
      setLoading(true);
      setError('');
      const data = await getUsuarios();
      setUsuarios(data);
    } catch (error) {
      console.error("Error en llamada a API", error);
      
      let errorMessage = 'No hay conexión con el servidor';
      if (error.response) {
        const backendMessage = error.response.data?.mensaje || "Error en el servidor";
        errorMessage = backendMessage;
      }
      
      setError(errorMessage);
    } finally {
      setLoading(false);
    }
  };

  // Manejar cambios en los filtros
  const handleFiltroChange = (campo, valor) => {
    setFiltros(prev => ({
      ...prev,
      [campo]: valor
    }));
  };

  // Filtrar usuarios en memoria
  const usuariosFiltrados = usuarios.filter(usuario => {
    return (
      (!filtros.idUsuario || usuario.idUsuario.toLowerCase().includes(filtros.idUsuario.toLowerCase())) &&
      (!filtros.nombre || usuario.nombre.toLowerCase().includes(filtros.nombre.toLowerCase())) &&
      (!filtros.apellidos || usuario.apellidos.toLowerCase().includes(filtros.apellidos.toLowerCase())) &&
      (!filtros.rol || usuario.rol.toLowerCase().includes(filtros.rol.toLowerCase())) &&
      (!filtros.agencia || usuario.agencia.toLowerCase().includes(filtros.agencia.toLowerCase())) &&
      (!filtros.sistema || usuario.sistema.toLowerCase().includes(filtros.sistema.toLowerCase()))
    );
  });

  // Eliminar usuario
  const handleEliminar = async (idUsuario) => {
    if (window.confirm(`¿Está seguro de eliminar el usuario ${idUsuario}?`)) {
      try {
        await deleteUsuario(idUsuario);
        await cargarUsuarios(); // Recargar lista
        onUsuarioEliminado && onUsuarioEliminado(idUsuario);
      } catch (error) {
        console.error("Error en llamada a API", error);
        
        let errorMessage = 'No hay conexión con el servidor';
        if (error.response) {
          const backendMessage = error.response.data?.mensaje || "Error al eliminar el usuario";
          errorMessage = backendMessage;
        }
        
        alert(errorMessage);
      }
    }
  };

  // Formatear fecha para mostrar
  const formatearFecha = (fechaISO) => {
    if (!fechaISO) return '';
    const fecha = new Date(fechaISO);
    return fecha.toLocaleDateString('es-ES') + ' ' + fecha.toLocaleTimeString('es-ES');
  };

  if (loading) return <div>Cargando usuarios...</div>;

  return (
    <div className="usuario-list">
      <div className="header">
        <h2>Gestión de Usuarios</h2>
        <button 
          className="btn btn-primary"
          onClick={() => onNuevoUsuario && onNuevoUsuario()}
        >
          Nuevo Usuario
        </button>
      </div>

      {error && <div className="error">{error}</div>}

      {/* Filtros */}
      <div className="filtros">
        <h3>Filtros</h3>
        <div className="filtros-grid">
          <input
            type="text"
            placeholder="ID Usuario"
            value={filtros.idUsuario}
            onChange={(e) => handleFiltroChange('idUsuario', e.target.value)}
          />
          <input
            type="text"
            placeholder="Nombre"
            value={filtros.nombre}
            onChange={(e) => handleFiltroChange('nombre', e.target.value)}
          />
          <input
            type="text"
            placeholder="Apellidos"
            value={filtros.apellidos}
            onChange={(e) => handleFiltroChange('apellidos', e.target.value)}
          />
          <input
            type="text"
            placeholder="Rol"
            value={filtros.rol}
            onChange={(e) => handleFiltroChange('rol', e.target.value)}
          />
          <input
            type="text"
            placeholder="Agencia"
            value={filtros.agencia}
            onChange={(e) => handleFiltroChange('agencia', e.target.value)}
          />
          <input
            type="text"
            placeholder="Sistema"
            value={filtros.sistema}
            onChange={(e) => handleFiltroChange('sistema', e.target.value)}
          />
        </div>
      </div>

      {/* Tabla de usuarios */}
      <div className="tabla-container">
        <table className="tabla-usuarios">
          <thead>
            <tr>
              <th>ID Usuario</th>
              <th>Nombre</th>
              <th>Apellidos</th>
              <th>Rol</th>
              <th>Agencia</th>
              <th>Sistema</th>
              <th>Fecha Creación</th>
              <th>Fecha Actualización</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            {usuariosFiltrados.length === 0 ? (
              <tr>
                <td colSpan="9" className="no-datos">No hay usuarios que mostrar</td>
              </tr>
            ) : (
              usuariosFiltrados.map((usuario) => (
                <tr key={usuario.idUsuario}>
                  <td>{usuario.idUsuario}</td>
                  <td>{usuario.nombre}</td>
                  <td>{usuario.apellidos}</td>
                  <td>{usuario.rol}</td>
                  <td>{usuario.agencia}</td>
                  <td>{usuario.sistema}</td>
                  <td>{formatearFecha(usuario.fechaCreacion)}</td>
                  <td>{formatearFecha(usuario.fechaActualizacion)}</td>
                  <td>
                    <div className="acciones">
                      <button 
                        className="btn btn-edit"
                        onClick={() => onEditarUsuario && onEditarUsuario(usuario)}
                      >
                        Editar
                      </button>
                      <button 
                        className="btn btn-delete"
                        onClick={() => handleEliminar(usuario.idUsuario)}
                      >
                        Eliminar
                      </button>
                    </div>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      <div className="resumen">
        <p>Total de usuarios: {usuariosFiltrados.length}</p>
      </div>
    </div>
  );
};

export default UsuarioList;