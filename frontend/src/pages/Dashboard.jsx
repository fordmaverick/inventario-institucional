import { useEffect, useState } from 'react';
import api from '../api/axiosConfig';

const Dashboard = () => {
    // Estado principal de la grilla de datos
    const [activos, setActivos] = useState([]);

    // Catálogo maestro traído desde Oracle
    const [categorias, setCategorias] = useState([]);

    // Filtros de Búsqueda Avanzada
    const [filters, setFilters] = useState({
        numeroSerie: '',
        marcaModelo: '',
        estado: '',
        idCategoria: '',
        costoMin: '',
        costoMax: ''
    });

    // Estados para el control de paginación
    const [currentPage, setCurrentPage] = useState(0);
    const [pageSize, setPageSize] = useState(10);

    // Estado para el ordenamiento configurable
    const [sortConfig, setSortConfig] = useState({ column: 'folioInventario', direction: 'asc' });

    // Carga inicial del catálogo de categorías
    useEffect(() => {
        const fetchCategorias = async () => {
            try {
                const response = await api.get('/categorias');
                setCategorias(response.data);
            } catch (error) {
                console.error("Error al recuperar el catálogo de categorías:", error);
            }
        };
        fetchCategorias();
    }, []);

    // Consumo de la API REST mapeando los parámetros opcionales y combinables
    const fetchActivos = async () => {
        try {
            const params = new URLSearchParams();
            if (filters.numeroSerie) params.append('numeroSerie', filters.numeroSerie);
            if (filters.marcaModelo) params.append('marcaModelo', filters.marcaModelo);
            if (filters.estado) params.append('estado', filters.estado);
            if (filters.idCategoria) params.append('idCategoria', filters.idCategoria);
            if (filters.costoMin) params.append('costoMin', filters.costoMin);
            if (filters.costoMax) params.append('costoMax', filters.costoMax);

            // Parámetros de paginación y ordenamiento dinámicos
            params.append('page', currentPage.toString());
            params.append('size', pageSize.toString());
            params.append('sortBy', sortConfig.column);
            params.append('sortDir', sortConfig.direction);

            const response = await api.get(`/activos?${params.toString()}`);

            // Seteamos solo el "content" a la tabla
            setActivos(response.data.content || []);
        } catch (error) {
            console.error("Error crítico al recuperar el inventario:", error);
            setActivos([]);
        }
    };

    // Se dispara al cargar la página o cuando cambia la paginación/ordenamiento
    useEffect(() => {
        fetchActivos();
    }, [currentPage, pageSize, sortConfig]);

    // Manejador del envío del formulario
    const handleSearch = (e) => {
        e.preventDefault();
        setCurrentPage(0); // Forzamos ir a la primera página con los nuevos filtros
        fetchActivos();
    };

    // Restablecimiento de los filtros y recarga
    const handleClear = () => {
        const clearedFilters = {
            numeroSerie: '', marcaModelo: '', estado: '',
            idCategoria: '', costoMin: '', costoMax: ''
        };
        setFilters(clearedFilters);
        setCurrentPage(0);
        setSortConfig({ column: 'folioInventario', direction: 'asc' });
    };

    // Manejador del clic en las columnas para ordenar
    const requestSort = (columnName) => {
        let direction = 'asc';
        if (sortConfig.column === columnName && sortConfig.direction === 'asc') {
            direction = 'desc';
        }
        setSortConfig({ column: columnName, direction });
        setCurrentPage(0); // Regresar a página 0 al reordenar
    };

    // Función para pintar la flecha de ordenamiento en el encabezado
    const getSortIcon = (columnName) => {
        if (sortConfig.column !== columnName) return ' ↕';
        return sortConfig.direction === 'asc' ? ' ↑' : ' ↓';
    };

    // Orquestador de descarga ZIP
    const descargarReporte = async () => {
        try {
            const params = new URLSearchParams();
            if (filters.numeroSerie) params.append('numeroSerie', filters.numeroSerie);
            if (filters.marcaModelo) params.append('marcaModelo', filters.marcaModelo);
            if (filters.estado) params.append('estado', filters.estado);
            if (filters.idCategoria) params.append('idCategoria', filters.idCategoria);
            if (filters.costoMin) params.append('costoMin', filters.costoMin);
            if (filters.costoMax) params.append('costoMax', filters.costoMax);

            const response = await api.get(`/activos/reporte?${params.toString()}`);
            const base64Data = response.data.fileBase64;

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

            document.body.removeChild(link);
            window.URL.revokeObjectURL(blobUrl);

        } catch (error) {
            console.error("Error al procesar el archivo comprimido:", error);
            alert("Ocurrió un error al compilar el reporte.");
        }
    };

    return (
        <>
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

            <div className="container">
                <div className="d-flex justify-content-between align-items-center mb-4 pb-2 border-bottom">
                    <div>
                        <h2 className="fw-bold text-dark mb-0">Gestión de Activos Fijos</h2>
                        <p className="text-muted small mb-0">Módulo transaccional conectado al motor Oracle Database</p>
                    </div>
                    {/* Botonera Principal (Nuevo Registro y Exportar) */}
                    <div className="d-flex gap-2">
                        <button className="btn btn-primary fw-bold px-4 shadow-sm" onClick={() => window.location.href='/activos/nuevo'}>
                            + Nuevo Activo
                        </button>
                        <button className="btn btn-success fw-bold px-4 shadow-sm" onClick={descargarReporte}>
                            Exportar Resultados (ZIP)
                        </button>
                    </div>
                </div>

                {/* Tarjeta de Filtros Dinámicos */}
                <div className="card p-4 mb-4 shadow-sm border-0 bg-light">
                    <h5 className="fw-bold text-secondary mb-3 small text-uppercase tracking-wider">Filtros de Búsqueda Avanzada</h5>
                    <form onSubmit={handleSearch} className="row g-3">
                        <div className="col-md-4">
                            <label className="form-label small fw-bold text-secondary">Categoría Institucional</label>
                            <select
                                className="form-select shadow-sm"
                                value={filters.idCategoria}
                                onChange={(e) => setFilters({...filters, idCategoria: e.target.value})}
                            >
                                <option value="">-- Todas las categorías --</option>
                                {categorias.map(cat => (
                                    <option key={cat.idCategoria} value={cat.idCategoria}>
                                        {cat.nombreCategoria}
                                    </option>
                                ))}
                            </select>
                        </div>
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
                                <option value="Asignado">Asignado</option>
                                <option value="En Mantenimiento">En Mantenimiento</option>
                                <option value="Baja">Baja</option>
                            </select>
                        </div>
                        <div className="col-md-4">
                            <label className="form-label small fw-bold text-secondary">Costo Mínimo ($)</label>
                            <input
                                type="number"
                                className="form-control shadow-sm"
                                placeholder="Mínimo (Ej. 10000)"
                                value={filters.costoMin}
                                onChange={(e) => setFilters({...filters, costoMin: e.target.value})}
                            />
                        </div>
                        <div className="col-md-4">
                            <label className="form-label small fw-bold text-secondary">Costo Máximo ($)</label>
                            <input
                                type="number"
                                className="form-control shadow-sm"
                                placeholder="Máximo (Ej. 30000)"
                                value={filters.costoMax}
                                onChange={(e) => setFilters({...filters, costoMax: e.target.value})}
                            />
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

                {/* Tabla Corporativa con Scroll y Paginación */}
                <div className="card shadow-sm border-0 mb-5">
                    <div className="table-responsive" style={{ maxHeight: '500px', overflowY: 'auto' }}>
                        <table className="table table-striped table-hover align-middle mb-0">
                            <thead className="table-dark sticky-top">
                                <tr>
                                    <th onClick={() => requestSort('folioInventario')} style={{cursor: 'pointer'}} className="user-select-none">
                                        Folio Institucional {getSortIcon('folioInventario')}
                                    </th>
                                    <th>Categoría</th>
                                    <th>Número de Serie</th>
                                    <th>Marca y Modelo</th>
                                    <th onClick={() => requestSort('estado')} style={{cursor: 'pointer'}} className="user-select-none">
                                        Estado {getSortIcon('estado')}
                                    </th>
                                    <th onClick={() => requestSort('costoAdquisicion')} style={{cursor: 'pointer'}} className="text-end user-select-none">
                                        Costo Adquisición {getSortIcon('costoAdquisicion')}
                                    </th>
                                    <th className="text-center">Acciones</th>
                                </tr>
                            </thead>
                            <tbody>
                                {activos.length === 0 ? (
                                    <tr>
                                        <td colSpan="7" className="text-center text-muted py-5">
                                            <div className="fw-bold mb-1">Sin coincidencias</div>
                                            <span className="small">Ningún activo tecnológico cumple con los criterios seleccionados.</span>
                                        </td>
                                    </tr>
                                ) : (
                                    activos.map(activo => (
                                        <tr key={activo.identificadorTecnico}>
                                            <td className="fw-bold text-dark">{activo.folioInventario}</td>
                                            <td className="text-muted small fw-semibold">{activo.nombreCategoria}</td>
                                            <td><code className="text-secondary">{activo.numeroSerie}</code></td>
                                            <td>{activo.marcaModelo}</td>
                                            <td>
                                                <span className={`badge rounded-pill p-2 px-3 fw-bold shadow-xs ${
                                              activo.estado === 'Disponible' ? 'bg-success' :
                                                  activo.estado === 'Asignado' ? 'bg-primary' :
                                                  activo.estado === 'En Mantenimiento' ? 'bg-warning text-dark' : 'bg-danger'
                                              }`}>
                                                    {activo.estado}
                                                </span>
                                            </td>
                                            <td className="text-end fw-bold text-secondary">
                                                ${activo.costoAdquisicion?.toLocaleString('es-MX', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}
                                            </td>
                                            <td className="text-center">
                                                <button
                                                    className="btn btn-sm btn-outline-primary fw-bold shadow-sm"
                                                    onClick={() => window.location.href=`/activos/editar/${activo.identificadorTecnico}`}
                                                >
                                                    Editar
                                                </button>
                                            </td>
                                        </tr>
                                    ))
                                )}
                            </tbody>
                        </table>
                    </div>

                    {/* Controles de Paginación */}
                    <div className="d-flex justify-content-between align-items-center p-3 border-top bg-light">
                        <span className="small text-muted fw-semibold">
                            Mostrando página {currentPage + 1}
                        </span>
                        <div className="btn-group shadow-sm">
                            <button
                                className="btn btn-sm btn-outline-secondary fw-bold px-3"
                                onClick={() => setCurrentPage(prev => Math.max(prev - 1, 0))}
                                disabled={currentPage === 0}
                            >
                                Anterior
                            </button>
                            <button
                                className="btn btn-sm btn-outline-secondary fw-bold px-3"
                                onClick={() => setCurrentPage(prev => prev + 1)}
                                disabled={activos.length < pageSize}
                            >
                                Siguiente
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </>
    );
};

export default Dashboard;