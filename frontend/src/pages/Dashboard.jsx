import { useEffect, useState } from 'react';
import api from '../api/axiosConfig';

const Dashboard = () => {
    // Estado principal de la grilla de datos
    const [activos, setActivos] = useState([]);

    // Estados reactivos vinculados a los campos de filtrado
    const [filters, setFilters] = useState({
        numeroSerie: '',
        marcaModelo: '',
        estado: ''
    });

    // Consumo de la API REST mapeando los parámetros opcionales y combinables
    const fetchActivos = async () => {
        try {
            const params = new URLSearchParams();
            if (filters.numeroSerie) params.append('numeroSerie', filters.numeroSerie);
            if (filters.marcaModelo) params.append('marcaModelo', filters.marcaModelo);
            if (filters.estado) params.append('estado', filters.estado);

            // Forzamos un tamaño de 50 registros para visualizar el volumen de datos en Oracle
            params.append('page', '0');
            params.append('size', '50');

            const response = await api.get(`/activos?${params.toString()}`);
            setActivos(response.data.content);
        } catch (error) {
            console.error("Error crítico al recuperar el inventario:", error);
        }
    };

    // Inicialización del componente al cargar la página
    useEffect(() => {
        fetchActivos();
    }, []);

    // Manejador del envío del formulario de auditoría
    const handleSearch = (e) => {
        e.preventDefault();
        fetchActivos();
    };

    // Restablecimiento de los filtros y recarga completa de la grilla
    const handleClear = () => {
        const clearedFilters = { numeroSerie: '', marcaModelo: '', estado: '' };
        setFilters(clearedFilters);
        api.get('/activos?page=0&size=50')
           .then(response => setActivos(response.data.content))
           .catch(error => console.error(error));
    };

    // Orquestador de descarga: solicita el ZIP Base64 respetando los criterios en pantalla
const descargarReporte = async () => {
    try {
        const params = new URLSearchParams();
        if (filters.numeroSerie) params.append('numeroSerie', filters.numeroSerie);
        if (filters.marcaModelo) params.append('marcaModelo', filters.marcaModelo);
        if (filters.estado) params.append('estado', filters.estado);

        // Petición limpia al endpoint GET de reportes
        const response = await api.get(`/activos/reporte?${params.toString()}`);

        const base64Data = response.data.fileBase64;

        // Transformación de la cadena Base64 a binario nativo en la RAM del navegador
        const binaryString = window.atob(base64Data);
        const len = binaryString.length;
        const bytes = new Uint8Array(len);
        for (let i = 0; i < len; i++) {
            bytes[i] = binaryString.charCodeAt(i);
        }

        const blob = new Blob([bytes], { type: 'application/zip' });
        const blobUrl = window.URL.createObjectURL(blob);

        const link = document.createElement('a');
        link.href = blobUrl;
        link.download = response.data.fileName || "inventario.zip";
        document.body.appendChild(link);
        link.click();

        // Liberación higiénica de memoria
        document.body.removeChild(link);
        window.URL.revokeObjectURL(blobUrl);

    } catch (error) {
        console.error("Error al procesar el archivo comprimido:", error);
        alert("Ocurrió un error al compilar el reporte comprimido en la memoria RAM.");
    }
};

    return (
        <>
            {/* Barra de Navegación Institucional Oficial */}
            <nav className="navbar navbar-expand-lg navbar-dark shadow-sm mb-4" style={{ backgroundColor: '#1c443e' }}>
                <div className="container-fluid px-4">
                    <a className="navbar-brand fw-bold d-flex align-items-center gap-2" href="#!">
                        <span className="badge bg-white text-dark fw-bolder px-2 py-1" style={{ fontSize: '0.85rem' }}>IMSS</span>
                        <span className="text-uppercase tracking-wider navbar-text text-white p-0 m-0" style={{ fontSize: '0.95rem', fontWeight: '600' }}>
                            Control de Inventario Tecnológico
                        </span>
                    </a>
                    <div className="d-flex align-items-center gap-3">
                        <span className="text-white-50 small d-none d-md-inline">
                            Usuario: <strong className="text-white">Administrador de TI</strong>
                        </span>
                        <button
                            className="btn btn-sm btn-outline-light fw-bold px-3"
                            onClick={() => {
                                sessionStorage.removeItem('jwt_token');
                                window.location.href = '/';
                            }}
                        >
                            Cerrar Sesión
                        </button>
                    </div>
                </div>
            </nav>

            {/* Contenedor Principal del Panel de Control */}
            <div className="container">
                {/* Encabezado del Tablero */}
                <div className="d-flex justify-content-between align-items-center mb-4 pb-2 border-bottom">
                    <div>
                        <h2 className="fw-bold text-dark mb-0">Gestión de Activos Fijos</h2>
                        <p className="text-muted small mb-0">Módulo transaccional conectado al motor Oracle Database</p>
                    </div>
                    <button className="btn btn-success fw-bold px-4 shadow-sm" onClick={descargarReporte}>
                        Exportar Resultados (ZIP)
                    </button>
                </div>

                {/* Tarjeta de Filtros Dinámicos */}
                <div className="card p-4 mb-4 shadow-sm border-0 bg-light">
                    <h5 className="fw-bold text-secondary mb-3 small text-uppercase tracking-wider">Filtros de Búsqueda</h5>
                    <form onSubmit={handleSearch} className="row g-3">
                        <div className="col-md-4">
                            <label className="form-label small fw-bold text-secondary">Número de Serie</label>
                            <input
                                type="text"
                                className="form-control shadow-sm"
                                placeholder="Ej. SN-IMSS-2026"
                                value={filters.numeroSerie}
                                onChange={(e) => setFilters({...filters, numeroSerie: e.target.value})}
                            />
                        </div>
                        <div className="col-md-4">
                            <label className="form-label small fw-bold text-secondary">Marca / Modelo</label>
                            <input
                                type="text"
                                className="form-control shadow-sm"
                                placeholder="Ej. Dell Latitude"
                                value={filters.marcaModelo}
                                onChange={(e) => setFilters({...filters, marcaModelo: e.target.value})}
                            />
                        </div>
                        <div className="col-md-4">
                            <label className="form-label small fw-bold text-secondary">Estado Operativo</label>
                            <select
                                className="form-select shadow-sm"
                                value={filters.estado}
                                onChange={(e) => setFilters({...filters, estado: e.target.value})}
                            >
                                <option value="">-- Todos los estados --</option>
                                <option value="Disponible">Disponible</option>
                                <option value="En Uso">En Uso</option>
                                <option value="Baja">Baja</option>
                            </select>
                        </div>
                        <div className="col-12 d-flex justify-content-end gap-2 mt-4">
                            <button type="button" className="btn btn-outline-secondary px-4" onClick={handleClear}>
                                Limpiar Filtros
                            </button>
                            <button type="submit" className="btn btn-primary px-4 fw-bold shadow-sm">
                                Buscar Activos
                            </button>
                        </div>
                    </form>
                </div>

                {/* Tabla Corporativa con Scroll y Encabezado Fijo */}
                <div className="card shadow-sm border-0 mb-5">
                    <div className="table-responsive" style={{ maxHeight: '500px', overflowY: 'auto' }}>
                        <table className="table table-striped table-hover align-middle mb-0">
                            <thead className="table-dark sticky-top">
                                <tr>
                                    <th>Folio Institucional</th>
                                    <th>Número de Serie</th>
                                    <th>Marca y Modelo</th>
                                    <th>Estado</th>
                                    <th className="text-end">Costo Adquisición</th>
                                </tr>
                            </thead>
                            <tbody>
                                {activos.length === 0 ? (
                                    <tr>
                                        <td colSpan="5" className="text-center text-muted py-5">
                                            <div className="fw-bold mb-1">Sin coincidencias</div>
                                            <span className="small">Ningún activo tecnológico cumple con los criterios seleccionados.</span>
                                        </td>
                                    </tr>
                                ) : (
                                    activos.map(activo => (
                                        <tr key={activo.identificadorTecnico}>
                                            <td className="fw-bold text-dark">{activo.folioInventario}</td>
                                            <td><code className="text-secondary">{activo.numeroSerie}</code></td>
                                            <td>{activo.marcaModelo}</td>
                                            <td>
                                                <span className={`badge rounded-pill p-2 px-3 fw-bold shadow-xs ${
                                                    activo.estado === 'Disponible' ? 'bg-success' :
                                                    activo.estado === 'En Uso' ? 'bg-primary' : 'bg-danger'
                                                }`}>
                                                    {activo.estado}
                                                </span>
                                            </td>
                                            <td className="text-end fw-bold text-secondary">
                                                ${activo.costoAdquisicion?.toLocaleString('es-MX', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}
                                            </td>
                                        </tr>
                                    ))
                                )}
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </>
    );
};

export default Dashboard;