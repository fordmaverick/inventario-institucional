import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import api from '../api/axiosConfig';

const ActivoForm = () => {
    const navigate = useNavigate();
    const { id } = useParams(); // Si hay ID en la URL, es edición. Si no, es creación.
    const isEdit = Boolean(id);

    const [categorias, setCategorias] = useState([]);
    const [originalEstado, setOriginalEstado] = useState(''); // Para la regla de negocio de "Baja"

    const [formData, setFormData] = useState({
        numeroSerie: '',
        marcaModelo: '',
        idCategoria: '',
        costoAdquisicion: '',
        estado: 'Disponible', // Valor por defecto
        folioInventario: '' // Solo lectura
    });

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);

    // Cargar catálogo y datos si es edición
    useEffect(() => {
        const initData = async () => {
            try {
                // 1. Cargar categorías para el select
                const catRes = await api.get('/categorias');
                setCategorias(catRes.data);

                // 2. Si es edición, buscar los datos del activo
                if (isEdit) {
                    const activoRes = await api.get(`/activos/${id}`);
                    const activo = activoRes.data;

                    // Aseguramos que la categoría se mapee con su ID
                    const categoriaAsociada = catRes.data.find(c => c.nombreCategoria === activo.nombreCategoria);

                    setFormData({
                        numeroSerie: activo.numeroSerie,
                        marcaModelo: activo.marcaModelo,
                        idCategoria: categoriaAsociada ? categoriaAsociada.idCategoria : '',
                        costoAdquisicion: activo.costoAdquisicion,
                        estado: activo.estado,
                        folioInventario: activo.folioInventario
                    });
                    setOriginalEstado(activo.estado);
                }
            } catch (err) {
                console.error("Error al inicializar formulario:", err);
                setError("Error al conectar con la base de datos.");
            }
        };
        initData();
    }, [id, isEdit]);

    const handleSubmit = async (e) => {
        e.preventDefault();
        setLoading(true);
        setError(null);

        // Validación de costo negativo (Punto 4.2)
        if (Number(formData.costoAdquisicion) < 0) {
            setError("El costo de adquisición no puede ser negativo.");
            setLoading(false);
            return;
        }

        try {
            const payload = {
                numeroSerie: formData.numeroSerie,
                marcaModelo: formData.marcaModelo,
                idCategoria: Number(formData.idCategoria),
                costoAdquisicion: Number(formData.costoAdquisicion),
                estado: formData.estado
            };

            if (isEdit) {
                await api.put(`/activos/${id}`, payload);
            } else {
                await api.post('/activos', payload);
            }

            // Regresar al Dashboard si todo fue exitoso
            navigate('/dashboard');
        } catch (err) {
            console.error("Error al guardar:", err);
            // Mostrar mensaje de error proveniente del GlobalExceptionHandler
            setError(err.response?.data?.message || "Ocurrió un error al guardar el registro.");
        } finally {
            setLoading(false);
        }
    };

    // Regla de Negocio: No permitir salir del estado "Baja"
    const isEstadoLocked = isEdit && originalEstado === 'Baja';

    return (
        <div className="container mt-5">
            <div className="row justify-content-center">
                <div className="col-lg-8">
                    <div className="card shadow-sm border-0">
                        <div className="card-header bg-dark text-white p-4">
                            <h4 className="mb-0 fw-bold">
                                {isEdit ? 'Edición de Activo Tecnológico' : 'Registro de Nuevo Activo'}
                            </h4>
                        </div>
                        <div className="card-body p-4 bg-light">
                            {error && (
                                <div className="alert alert-danger fw-bold shadow-sm" role="alert">
                                    ⚠️ {error}
                                </div>
                            )}

                            {isEstadoLocked && (
                                <div className="alert alert-warning small fw-semibold shadow-sm">
                                    🔒 Por reglas de negocio, un activo en estado "Baja" no puede cambiar su estado operativo.
                                </div>
                            )}

                            <form onSubmit={handleSubmit} className="row g-3">
                                {/* FOLIO INVENTARIO (Solo lectura / Sombreado) */}
                                <div className="col-md-12 mb-3">
                                    <label className="form-label fw-bold text-secondary">Folio Institucional</label>
                                    <input
                                        type="text"
                                        className="form-control bg-secondary text-white fw-bold"
                                        value={isEdit ? formData.folioInventario : 'Generación automática al guardar'}
                                        disabled
                                    />
                                    <div className="form-text small">Este valor es administrado por el sistema de forma centralizada.</div>
                                </div>

                                {/* CATEGORÍA Y SERIE */}
                                <div className="col-md-6">
                                    <label className="form-label fw-bold">Categoría *</label>
                                    <select
                                        className="form-select"
                                        required
                                        value={formData.idCategoria}
                                        onChange={(e) => setFormData({...formData, idCategoria: e.target.value})}
                                    >
                                        <option value="">-- Seleccione --</option>
                                        {categorias.map(cat => (
                                            <option key={cat.idCategoria} value={cat.idCategoria}>{cat.nombreCategoria}</option>
                                        ))}
                                    </select>
                                </div>
                                <div className="col-md-6">
                                    <label className="form-label fw-bold">Número de Serie *</label>
                                    <input
                                        type="text"
                                        className="form-control"
                                        required
                                        maxLength="50"
                                        placeholder="Ej. SN-XYZ-999"
                                        value={formData.numeroSerie}
                                        onChange={(e) => setFormData({...formData, numeroSerie: e.target.value})}
                                    />
                                </div>

                                {/* MARCA/MODELO Y COSTO */}
                                <div className="col-md-8">
                                    <label className="form-label fw-bold">Marca / Modelo *</label>
                                    <input
                                        type="text"
                                        className="form-control"
                                        required
                                        maxLength="100"
                                        value={formData.marcaModelo}
                                        onChange={(e) => setFormData({...formData, marcaModelo: e.target.value})}
                                    />
                                </div>
                                <div className="col-md-4">
                                    <label className="form-label fw-bold">Costo Adquisición ($) *</label>
                                    <input
                                        type="number"
                                        step="0.01"
                                        min="0"
                                        className="form-control"
                                        required
                                        value={formData.costoAdquisicion}
                                        onChange={(e) => setFormData({...formData, costoAdquisicion: e.target.value})}
                                    />
                                </div>

                                {/* ESTADO OPERATIVO */}
                                <div className="col-md-12 mb-4">
                                    <label className="form-label fw-bold">Estado Operativo</label>
                                    <select
                                        className="form-select"
                                        value={formData.estado}
                                        disabled={isEstadoLocked}
                                        onChange={(e) => setFormData({...formData, estado: e.target.value})}
                                    >
                                        <option value="Disponible">Disponible</option>
                                        <option value="Asignado">Asignado</option>
                                        <option value="En Mantenimiento">En Mantenimiento</option>
                                        <option value="Baja">Baja</option>
                                    </select>
                                </div>

                                {/* BOTONERA */}
                                <div className="col-12 border-top pt-4 d-flex justify-content-end gap-3">
                                    <button
                                        type="button"
                                        className="btn btn-outline-secondary px-4 fw-bold"
                                        onClick={() => navigate('/dashboard')}
                                    >
                                        Cancelar
                                    </button>
                                    <button
                                        type="submit"
                                        className="btn btn-primary px-5 fw-bold shadow-sm"
                                        disabled={loading}
                                    >
                                        {loading ? 'Guardando...' : (isEdit ? 'Actualizar Activo' : 'Registrar Activo')}
                                    </button>
                                </div>
                            </form>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default ActivoForm;