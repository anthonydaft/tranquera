// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.reportes;

import java.awt.Desktop;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import playa.datos.DatosException;
import playa.negocio.ServicioPlaya;

/**
 * Abre el libro de Excel con macros (excel/EditorReportes.xlsm) que tiene el
 * formulario VBA para editar los reportes.
 *
 * Como avisarle al Excel que reporte abrir: se escribe la ruta en
 * excel/ultimo_reporte.txt y la macro Workbook_Open lo lee al abrirse.
 */
public final class EditorExcel {

    public static final Path LIBRO = Paths.get("excel", "EditorReportes.xlsm");
    public static final Path ULTIMO = Paths.get("excel", "ultimo_reporte.txt");

    private EditorExcel() { }

    /** Genera el reporte del periodo y lo abre en el editor VBA. */
    public static Path exportarYAbrir(ServicioPlaya servicio, LocalDate desde, LocalDate hasta)
            throws IOException, DatosException {
        Path reporte = ReporteExcel.generar(servicio, desde, hasta);
        abrirEditor(reporte);
        return reporte;
    }

    /** Abre EditorReportes.xlsm, que a su vez abre el reporte indicado y muestra el formulario. */
    public static void abrirEditor(Path reporte) throws IOException {
        if (!Files.exists(LIBRO)) {
            throw new IOException("No se encontró " + LIBRO.toAbsolutePath()
                    + "\nSe puede regenerar con herramientas\\crear_editor_excel.ps1");
        }
        Files.createDirectories(ULTIMO.toAbsolutePath().getParent());
        // VBA lee el archivo con la codificacion de Windows (ANSI)
        Files.write(ULTIMO, reporte.toAbsolutePath().toString().getBytes(Charset.forName("windows-1252")));
        abrirConExcel(LIBRO);
    }

    /**
     * Abre un libro directamente con Microsoft Excel (no con el programa asociado,
     * que en algunas PC es LibreOffice o pregunta "¿Con que desea abrirlo?").
     */
    public static void abrirConExcel(Path libro) throws IOException {
        String excel = buscarExcel();
        if (excel == null) {
            abrir(libro);   // sin Excel instalado: lo que tenga Windows asociado
            return;
        }
        new ProcessBuilder(excel, libro.toAbsolutePath().toString()).start();
    }

    /** Ruta de EXCEL.EXE: primero el registro de Windows (App Paths), luego carpetas conocidas. */
    static String buscarExcel() {
        try {
            Process p = new ProcessBuilder("reg", "query",
                    "HKLM\\SOFTWARE\\Microsoft\\Windows\\CurrentVersion\\App Paths\\excel.exe", "/ve")
                    .redirectErrorStream(true).start();
            String salida = new String(p.getInputStream().readAllBytes(), Charset.defaultCharset());
            p.waitFor();
            for (String linea : salida.split("\\R")) {
                int k = linea.indexOf("REG_SZ");
                if (k >= 0) {
                    String ruta = linea.substring(k + 6).trim().replace("\"", "");
                    if (Files.exists(Paths.get(ruta))) {
                        return ruta;
                    }
                }
            }
        } catch (IOException | InterruptedException | RuntimeException ignorar) {
            // se prueban las carpetas conocidas
        }
        String[] raices = {System.getenv("ProgramFiles"), System.getenv("ProgramFiles(x86)")};
        for (String raiz : raices) {
            if (raiz == null) {
                continue;
            }
            for (String sub : new String[]{"Microsoft Office\\root\\Office16", "Microsoft Office\\Office16",
                "Microsoft Office\\root\\Office15", "Microsoft Office\\Office15"}) {
                Path p = Paths.get(raiz, sub, "EXCEL.EXE");
                if (Files.exists(p)) {
                    return p.toString();
                }
            }
        }
        return null;
    }

    /** Abre un archivo o carpeta con el programa asociado de Windows. */
    public static void abrir(Path archivo) throws IOException {
        if (!Desktop.isDesktopSupported()) {
            throw new IOException("Este equipo no permite abrir archivos desde Java: " + archivo.toAbsolutePath());
        }
        Desktop.getDesktop().open(archivo.toAbsolutePath().toFile());
    }
}
