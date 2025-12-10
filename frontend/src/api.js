import axios from 'axios';

// Configuración de Axios
const API_BASE_URL = 'http://localhost:8080/api/usuarios';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 10000, // 10 segundos de timeout
  withCredentials: false, // Para CORS
});

// Funciones para interactuar con la API
export const getUsuarios = async () => {
  try {
    const response = await api.get('');
    return response.data;
  } catch (error) {
    console.error('Error al obtener usuarios:', error);
    throw error;
  }
};

export const buscarUsuarios = async (filtros = {}) => {
  try {
    const params = new URLSearchParams();
    
    // Agregar filtros como parámetros de query si existen
    Object.keys(filtros).forEach(key => {
      if (filtros[key] && filtros[key].trim() !== '') {
        params.append(key, filtros[key]);
      }
    });
    
    const response = await api.get(`/buscar?${params.toString()}`);
    return response.data;
  } catch (error) {
    console.error('Error al buscar usuarios:', error);
    throw error;
  }
};

export const getUsuarioById = async (id) => {
  try {
    const response = await api.get(`/${id}`);
    return response.data;
  } catch (error) {
    console.error('Error al obtener usuario por ID:', error);
    throw error;
  }
};

export const createUsuario = async (usuario) => {
  try {
    console.log('Enviando usuario:', usuario);
    console.log('URL completa:', api.defaults.baseURL);
    const response = await api.post('', usuario);
    console.log('Respuesta exitosa:', response.data);
    return response.data;
  } catch (error) {
    console.error('Error completo al crear usuario:', error);
    console.error('Error response:', error.response);
    console.error('Error request:', error.request);
    console.error('Error message:', error.message);
    throw error;
  }
};

export const updateUsuario = async (id, usuario) => {
  try {
    const response = await api.put(`/${id}`, usuario);
    return response.data;
  } catch (error) {
    console.error('Error al actualizar usuario:', error);
    throw error;
  }
};

export const deleteUsuario = async (id) => {
  try {
    const response = await api.delete(`/${id}`);
    return response.data;
  } catch (error) {
    console.error('Error al eliminar usuario:', error);
    throw error;
  }
};