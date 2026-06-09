package com.example.inventario_institucional.service;

import com.example.inventario_institucional.dto.response.ActivoTecnologicoResponseDTO;
import com.example.inventario_institucional.dto.response.ReporteResponseDTO;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
public class ReporteService {

    public ReporteResponseDTO generarReporteZipBase64(List<ActivoTecnologicoResponseDTO> activos, String usuarioSolicitante) {
        // Usamos ByteArrayOutputStream para mantenertodo en memoria RAM
        try (ByteArrayOutputStream baosZip = new ByteArrayOutputStream();
             ZipOutputStream zos = new ZipOutputStream(baosZip)) {

            // 1. Crear y agregar el archivo Excel al ZIP
            ZipEntry excelEntry = new ZipEntry("activos_tecnologicos.xlsx");
            zos.putNextEntry(excelEntry);
            byte[] excelBytes = generarExcel(activos);
            zos.write(excelBytes);
            zos.closeEntry();

            // 2. Crear y agregar el archivo TXT de Auditoría al ZIP
            ZipEntry txtEntry = new ZipEntry("auditoria.txt");
            zos.putNextEntry(txtEntry);
            byte[] txtBytes = generarTxtAuditoria(usuarioSolicitante, activos.size());
            zos.write(txtBytes);
            zos.closeEntry();

            // Finalizar el proceso de empaquetado ZIP
            zos.finish();

            // 3. Convertir los bytes del ZIP completo a una cadena Base64
            String base64Zip = Base64.getEncoder().encodeToString(baosZip.toByteArray());

            // 4. Retornar el DTO con el formato JSON exigido
            return ReporteResponseDTO.builder()
                    .status(200)
                    .message("Reporte generado correctamente")
                    .fileName("inventario.zip")
                    .fileBase64(base64Zip)
                    .build();

        } catch (Exception e) {
            throw new RuntimeException("Error interno al generar el reporte en memoria: " + e.getMessage(), e);
        }
    }

    // Metodo privado para generar el Excel usando Apache POI
    private byte[] generarExcel(List<ActivoTecnologicoResponseDTO> activos) throws Exception {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream baosExcel = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Inventario Institucional");

            // Construir encabezados
            Row headerRow = sheet.createRow(0);
            String[] columnas = {"Folio", "Número de Serie", "Marca/Modelo", "Categoría", "Estado", "Costo", "Fecha Ingreso"};
            for (int i = 0; i < columnas.length; i++) {
                headerRow.createCell(i).setCellValue(columnas[i]);
            }

            // Llenar datos con los resultados de la búsqueda
            int rowNum = 1;
            for (ActivoTecnologicoResponseDTO activo : activos) {
                Row row = sheet.createRow(rowNum++);

                // Usamos validaciones ternarias para evitar NullPointerException
                row.createCell(0).setCellValue(activo.getFolioInventario() != null ? activo.getFolioInventario() : "N/A");
                row.createCell(1).setCellValue(activo.getNumeroSerie() != null ? activo.getNumeroSerie() : "N/A");
                row.createCell(2).setCellValue(activo.getMarcaModelo() != null ? activo.getMarcaModelo() : "N/A");
                row.createCell(3).setCellValue(activo.getNombreCategoria() != null ? activo.getNombreCategoria() : "N/A");
                row.createCell(4).setCellValue(activo.getEstado() != null ? activo.getEstado() : "N/A");

                // Manejo seguro del costo (evitar NullPointerException y formatear como número)
                double costo = (activo.getCostoAdquisicion() != null) ? activo.getCostoAdquisicion().doubleValue() : 0.0;
                row.createCell(5).setCellValue(costo);

                // Manejo seguro de la fecha (la causa más probable del error en línea 82)
                String fecha = (activo.getFechaIngreso() != null) ? activo.getFechaIngreso().toString() : "Sin fecha";
                row.createCell(6).setCellValue(fecha);
            }

            workbook.write(baosExcel);
            return baosExcel.toByteArray();
        }
    }

    // Metodo privado para generar el TXT de auditoría
    private byte[] generarTxtAuditoria(String usuario, int totalRegistros) {
        String fechaHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String contenido = String.format("""
                --- DOCUMENTO DE AUDITORÍA ---
                Fecha y hora de generación: %s
                Usuario solicitante: %s
                Total de registros exportados: %d
                """, fechaHora, usuario, totalRegistros);
        return contenido.getBytes();
    }
}