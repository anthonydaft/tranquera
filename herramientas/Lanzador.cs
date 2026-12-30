// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

// Lanzador de "Tranquera": Tranquera.exe
// Busca Java (11 o superior) en el equipo y ejecuta Tranquera.jar sin ventana de consola.
// Se compila con herramientas\crear_exe.bat (usa el compilador de .NET que ya trae Windows).
using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.IO;
using System.Reflection;
using System.Windows.Forms;
using Microsoft.Win32;

[assembly: AssemblyTitle("Tranquera")]
[assembly: AssemblyProduct("Tranquera - Sistema para playas de estacionamiento")]
[assembly: AssemblyDescription("Sistema de playa de estacionamiento")]
[assembly: AssemblyCompany("Flores Saenz Sara Salome y Salazar Avila Javier Anthony")]
[assembly: AssemblyCopyright("Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony")]
[assembly: AssemblyVersion("2.0.0.0")]
[assembly: AssemblyFileVersion("2.0.0.0")]

static class Lanzador
{
    [STAThread]
    static int Main(string[] args)
    {
        string carpeta = AppDomain.CurrentDomain.BaseDirectory;
        string jar = Path.Combine(carpeta, "Tranquera.jar");
        if (!File.Exists(jar))
        {
            Mensaje("No se encontró Tranquera.jar en:\n" + carpeta
                + "\n\nCompile el proyecto (compilar.bat o NetBeans: Clean and Build).");
            return 1;
        }

        string javaw = BuscarJava();
        if (javaw == null)
        {
            Mensaje("No se encontró Java en este equipo.\n\n"
                + "Instale Java 11 o superior (por ejemplo Eclipse Temurin desde adoptium.net)\n"
                + "y vuelva a abrir el programa.");
            return 1;
        }

        string extra = string.Join(" ", Array.ConvertAll(args, a => "\"" + a + "\""));
        ProcessStartInfo psi = new ProcessStartInfo(javaw, "-jar \"" + jar + "\" " + extra);
        psi.WorkingDirectory = carpeta;   // config.properties, data\, lib\, excel\ estan aqui
        psi.UseShellExecute = false;
        try
        {
            Process.Start(psi);
            return 0;
        }
        catch (Exception e)
        {
            Mensaje("No se pudo iniciar Java:\n" + javaw + "\n\n" + e.Message);
            return 1;
        }
    }

    static void Mensaje(string texto)
    {
        MessageBox.Show(texto, "Tranquera", MessageBoxButtons.OK, MessageBoxIcon.Warning);
    }

    /// Orden: JAVA_HOME, registro (Adoptium, Oracle, Microsoft, Zulu), carpetas conocidas y PATH.
    static string BuscarJava()
    {
        List<string> candidatos = new List<string>();

        string home = Environment.GetEnvironmentVariable("JAVA_HOME");
        if (!string.IsNullOrEmpty(home)) candidatos.Add(Path.Combine(home, "bin\\javaw.exe"));

        string[] claves = {
            "SOFTWARE\\Eclipse Adoptium\\JRE", "SOFTWARE\\Eclipse Adoptium\\JDK",
            "SOFTWARE\\Eclipse Foundation\\JDK", "SOFTWARE\\JavaSoft\\JDK", "SOFTWARE\\JavaSoft\\JRE",
            "SOFTWARE\\Microsoft\\JDK", "SOFTWARE\\Azul Systems\\Zulu"
        };
        foreach (string clave in claves) AgregarDesdeRegistro(clave, candidatos);

        string[] raices = {
            Environment.GetFolderPath(Environment.SpecialFolder.ProgramFiles),
            Environment.GetEnvironmentVariable("ProgramW6432") ?? "C:\\Program Files"
        };
        string[] marcas = { "Eclipse Adoptium", "Java", "Microsoft", "Zulu", "Amazon Corretto", "BellSoft" };
        foreach (string raiz in raices)
            foreach (string marca in marcas)
            {
                string dir = Path.Combine(raiz, marca);
                if (!Directory.Exists(dir)) continue;
                string[] subdirs = Directory.GetDirectories(dir);
                Array.Sort(subdirs);
                Array.Reverse(subdirs);   // la version mas nueva primero
                foreach (string sub in subdirs) candidatos.Add(Path.Combine(sub, "bin\\javaw.exe"));
            }

        string path = Environment.GetEnvironmentVariable("PATH") ?? "";
        foreach (string p in path.Split(';'))
            if (p.Trim().Length > 0) candidatos.Add(Path.Combine(p.Trim().Trim('"'), "javaw.exe"));

        foreach (string c in candidatos)
        {
            try { if (File.Exists(c) && !EsJava8OAnterior(c)) return c; }
            catch { }
        }
        return null;
    }

    static void AgregarDesdeRegistro(string clave, List<string> lista)
    {
        foreach (RegistryView vista in new[] { RegistryView.Registry64, RegistryView.Registry32 })
        {
            try
            {
                using (RegistryKey baseKey = RegistryKey.OpenBaseKey(RegistryHive.LocalMachine, vista))
                using (RegistryKey k = baseKey.OpenSubKey(clave))
                {
                    if (k == null) continue;
                    string[] versiones = k.GetSubKeyNames();
                    Array.Sort(versiones);
                    Array.Reverse(versiones);
                    foreach (string v in versiones)
                    {
                        using (RegistryKey kv = k.OpenSubKey(v))
                        {
                            if (kv == null) continue;
                            Agregar(kv.GetValue("JavaHome") as string, lista);
                            using (RegistryKey msi = kv.OpenSubKey("hotspot\\MSI"))
                                if (msi != null) Agregar(msi.GetValue("Path") as string, lista);
                        }
                    }
                }
            }
            catch { }
        }
    }

    static void Agregar(string home, List<string> lista)
    {
        if (!string.IsNullOrEmpty(home)) lista.Add(Path.Combine(home, "bin\\javaw.exe"));
    }

    /// Descarta Java 8 o anterior (carpetas tipo jre1.8 / jdk1.8).
    static bool EsJava8OAnterior(string javaw)
    {
        string dir = javaw.ToLowerInvariant();
        return dir.Contains("1.8.") || dir.Contains("1.7.") || dir.Contains("jre1.8") || dir.Contains("jdk1.8")
            || dir.Contains("jre8") || dir.Contains("jdk8");
    }
}
