import axios from 'axios';

const api = axios.create({
    baseURL: 'http://localhost:8080/api/v1'
});

// Interceptor para agregar el token automáticamente
api.interceptors.request.use((config) => {
    const token = sessionStorage.getItem('jwt_token');
    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
});

export default api;