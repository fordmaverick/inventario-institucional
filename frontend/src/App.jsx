import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import Login from './pages/Login';
import Dashboard from './pages/Dashboard';
import ActivoForm from './pages/ActivoForm';

function App() {
    return (
        <AuthProvider>
            <BrowserRouter>
                <Routes>
                    <Route path="/" element={<Login />} />
                    <Route path="/dashboard" element={<Dashboard />} />
                    <Route path="/activos/nuevo" element={<ActivoForm />} />
                    <Route path="/activos/editar/:id" element={<ActivoForm />} />

                </Routes>
            </BrowserRouter>
        </AuthProvider>
    );
}
export default App;