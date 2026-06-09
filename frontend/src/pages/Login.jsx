import { useState } from 'react';
import api from '../api/axiosConfig';
import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';

const Login = () => {
    const [credentials, setCredentials] = useState({ username: '', password: '' });
    const { login } = useAuth();
    const navigate = useNavigate();

    const handleSubmit = async (e) => {
        e.preventDefault();
        try {
            const response = await api.post('/auth/login', credentials);
            login(response.data.token);
            navigate('/dashboard'); // Te llevará al tablero después de loguear
            } catch (error) {
            console.error("Error completo:", error); // Esto te dirá si es CORS o un 401
            alert(error.response?.data?.message || 'Error de autenticación. Verifica tus credenciales.');
            }
    };

    return (
        <div className="container mt-5">
            <div className="card p-4 mx-auto" style={{maxWidth: '400px'}}>
                <h2>Login Institucional</h2>
                <form onSubmit={handleSubmit}>
                    <input className="form-control mb-2" placeholder="Usuario"
                           onChange={(e) => setCredentials({...credentials, username: e.target.value})} />
                    <input className="form-control mb-2" type="password" placeholder="Contraseña"
                           onChange={(e) => setCredentials({...credentials, password: e.target.value})} />
                    <button className="btn btn-primary w-100" type="submit">Ingresar</button>
                </form>
            </div>
        </div>
    );
};
export default Login;