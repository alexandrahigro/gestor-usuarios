import React, { useState } from 'react';
import UsuarioList from './components/UsuarioList';
import UsuarioForm from './components/UsuarioForm';
import './App.css';

function App() {
  const [modo, setModo] = useState('lista'); // 'lista', 'crear', 'editar'
  const [usuarioSeleccionado, setUsuarioSeleccionado] = useState(null);

  // Manejar creación de nuevo usuario
  const handleNuevoUsuario = () => {
    setUsuarioSeleccionado(null);
    setModo('crear');
  };

  // Manejar edición de usuario
  const handleEditarUsuario = (usuario) => {
    setUsuarioSeleccionado(usuario);
    setModo('editar');
  };

  // Manejar cancelación del formulario
  const handleCancelarFormulario = () => {
    setUsuarioSeleccionado(null);
    setModo('lista');
  };

  // Manejar guardado exitoso
  const handleUsuarioGuardado = (usuarioGuardado) => {
    console.log('Usuario guardado:', usuarioGuardado);
    setUsuarioSeleccionado(null);
    setModo('lista');
  };

  // Manejar eliminación de usuario
  const handleUsuarioEliminado = (idUsuario) => {
    console.log('Usuario eliminado:', idUsuario);
    // La lista se actualiza automáticamente en UsuarioList
  };

  return (
    <div className="app-shell">
      <header className="app-header">
        <div className="app-header-left">
          <h1 className="app-title">Sistema de Gestión de Usuarios</h1>
          <p className="app-subtitle">Administración de usuarios internos de la organización</p>
        </div>
      </header>

      <main className="app-main">
        <section className="app-card">
          {modo === 'lista' && (
            <UsuarioList
              onNuevoUsuario={handleNuevoUsuario}
              onEditarUsuario={handleEditarUsuario}
              onUsuarioEliminado={handleUsuarioEliminado}
            />
          )}

          {(modo === 'crear' || modo === 'editar') && (
            <UsuarioForm
              modo={modo}
              usuarioInicial={usuarioSeleccionado}
              onCancelar={handleCancelarFormulario}
              onGuardado={handleUsuarioGuardado}
            />
          )}
        </section>
      </main>

      <footer className="app-footer">
        <span>© 2025 - Gestión de Usuarios</span>
      </footer>
    </div>
  );
}

export default App;
