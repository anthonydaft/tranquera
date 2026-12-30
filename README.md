# Tranquera · Sistema para playas de estacionamiento (Java)

## Licencias

| Componente | Licencia | Autores |
|---|---|---|
| **Tranquera** | [GNU AGPL 3.0](LICENSE) | Flores Saenz Sara Salome y Salazar Avila Javier Anthony |
| **[Microsoft JDBC Driver for SQL Server](https://github.com/microsoft/mssql-jdbc)** 12.8.1 (`lib/mssql-jdbc.jar`) | [MIT](lib/LICENCIA-mssql-jdbc.txt) | Copyright (c) Microsoft Corporation |

Tranquera usa el driver JDBC de Microsoft, sin modificarlo, para conectarse a SQL Server.

## Video de demostración

[![Ver el video de demostración](https://img.youtube.com/vi/8YEupzC8xfE/hqdefault.jpg)](https://youtu.be/8YEupzC8xfE)

[Ver en YouTube](https://youtu.be/8YEupzC8xfE) (5 minutos). Se grabó cuando el programa todavía se llamaba "Playa Santa Rosa".

## Abrir el programa

Doble clic en **`Tranquera.exe`** (busca Java solo y abre el programa sin ventana negra).
Necesita **Java 11 o superior** (por ejemplo, Eclipse Temurin).

## Cómo se usa

**Ingreso (F1)** → escribir la placa + Enter → elegir el tipo (flechas o 1, 2, 3...) + Enter.
Se guarda y **se imprime el ticket con código de barras**.

**Salida (F2)** → **pasar el escáner por el ticket** (o escribir la placa) → aparecen HORAS y TOTAL →
**Enter otra vez** (o botón *Emitir comprobante*) → se imprime el comprobante.

En el menú principal hay un campo "Escanear ticket para salida": si se escanea un ticket ahí,
la pantalla de Salida se abre sola.

| Tecla | Pantalla |
|---|---|
| F1 | Ingreso |
| F2 | Salida |
| F3 | Vehículos en playa (reimprimir ticket) |
| F4 | Caja del día (con exportación a Excel) |
| F5 | Reportes en Excel |
| F6 | Editor Excel (formulario VBA) del día |

Botones **Base de datos** (SQL Server) y **Configuración** (datos del ticket, impresora, tolerancia).

## Reglas de cobro

| Tipo | S/ por hora |
|---|---|
| Moto | 2.50 |
| Auto | 4.50 |
| Camioneta | 7.50 |
| Combi | 9.50 |
| Bus | 12.00 |

- Toda fracción de hora se cobra como hora completa; mínimo 1 hora. Ej.: auto, 5 h 20 min → 6 h → **S/ 27.00**.
- Tolerancia opcional (minutos que no se cobran) en Configuración.
- Se cobra con la tarifa vigente al momento del ingreso.
- Tarifas: en `config.properties` (modo archivo) o en la tabla `tipo_vehiculo` (SQL Server / MySQL).

## Reportes en Excel (F5)

Elija el periodo (Hoy, Ayer, Últimos 7 días, Este mes, Mes anterior o fechas propias) y pulse
**Exportar a Excel**. Se guarda en la carpeta `reportes\` un `.xlsx` con tres hojas:

- **Resumen**: ingresos, salidas cobradas, horas y total por tipo de vehículo.
- **Por día**: ingresos, salidas y caja de cada día.
- **Detalle**: tabla `tblDetalle` con cada vehículo (con filtros).

Las hojas Resumen y Por día usan **fórmulas** sobre el Detalle: si se corrige un registro, los totales
se recalculan solos. La caja se cuenta por la **fecha de salida**.

## Editor Excel con formulario VBA (F6)

`excel\EditorReportes.xlsm` tiene un formulario (UserForm) para editar el reporte:
lista de registros, búsqueda por placa, **Nuevo**, **Eliminar**, **Calcular horas y total**
(con la regla de la playa), **Guardar cambios** y **Guardar Excel**.

Se abre desde el programa con **Editor Excel (VBA)** (reporte de hoy) o desde Reportes con
**Editar en Excel (VBA)** (el periodo elegido). La primera vez Excel muestra la barra amarilla
**"Habilitar contenido"**: púlsela para que funcione la macro.

- Para modificar el formulario: abra `EditorReportes.xlsm`, **Alt+F11** → `frmEditor` / `modEditor`.
- El código también está como texto en `herramientas\vba_src\` y exportado en `excel\vba\`.
- Para volver a generar el `.xlsm` desde ese código: `herramientas\crear_editor_excel.ps1`
  (activa un momento el permiso de Excel "Confiar en el acceso al modelo de objetos de VBA" y lo restaura).

## SQL Server

1. Botón **Base de datos** → elegir **SQL Server** → llenar servidor, instancia (Express: `SQLEXPRESS`),
   usuario y contraseña → **Probar conexión** → **Crear base y tablas** → **Guardar**.
2. Cerrar y volver a abrir el programa.

La conexión queda en **`sqlserver.properties`** (se puede editar con el Bloc de notas; tiene comentarios).
También se puede crear la base a mano con `sql\playa_sqlserver.sql` en SQL Server Management Studio.
El driver ya está en `lib\mssql-jdbc.jar`. Si SQL Server no responde al abrir, el programa ofrece
configurarlo o seguir con el archivo local.

Se usa autenticación de SQL Server (usuario/clave), no la de Windows. En SQL Server Express hay que
activar el protocolo TCP/IP y el servicio *SQL Server Browser* (o poner el puerto, normalmente 1433).

## Impresora térmica

1. Instale el driver de la impresora en Windows (58 mm u 80 mm).
2. Programa → **Configuración** → elegir la impresora y el papel → **Imprimir prueba**.

Usa comandos **ESC/POS** (corta el papel y dibuja el código de barras CODE39). Si la ticketera no
responde, aparece una vista previa con *Otra impresora / PDF*.

## Escáner de código de barras

Los escáneres USB funcionan como teclado; deben enviar **Enter al final** (viene así de fábrica casi siempre).

## NetBeans (proyecto modificable)

**File → Open Project** → elegir la carpeta `Tranquera` (aparece con el icono de taza de café).

- Las pantallas son **formularios de NetBeans** (`.java` + `.form`): doble clic en el archivo y pestaña
  **Design** para moverlas y cambiarlas con el editor visual.
- Componentes propios (aparecen en el editor): `BotonPlaya` (botón azul redondeado; propiedades
  `estilo` = PRIMARIO / OSCURO / SECUNDARIO / EXITO y `subtitulo`), `PanelEncabezado` (banda azul) y
  `PanelTarjeta` (tarjeta blanca con `titulo`). Para tenerlos en la paleta: clic derecho en la paleta →
  *Palette Manager* → *Add from Project*.
- Los colores de todo el programa están en `src\playa\vista\Ui.java`.
- **Run** (F6) ejecuta el programa; **Clean and Build** (Shift+F11) genera el `.jar` y lo copia a la
  carpeta principal, así `Tranquera.exe` usa siempre la última versión.

Sin NetBeans: `compilar.bat` (necesita el JDK). El `.exe` se regenera con `herramientas\crear_exe.bat`
(solo si se cambia el lanzador o el icono).

## Estructura

```
Tranquera.exe        lanzador (doble clic)
Tranquera.jar        el programa
config.properties         configuración general
sqlserver.properties      conexión a SQL Server
data\                     datos en modo archivo (ingresos.csv)
reportes\                 reportes de Excel generados
excel\EditorReportes.xlsm editor VBA
lib\                      drivers JDBC (mssql-jdbc.jar; se cargan solos)
sql\                      scripts de SQL Server y MySQL
herramientas\             lanzador .exe (C#), icono, código VBA y su generador
src\playa\
  Main.java, Config.java, ConfigSqlServer.java
  modelo\     TipoVehiculo, Ingreso
  datos\      Repositorio, RepositorioArchivo (CSV), RepositorioJdbc, RepositorioSQLServer,
              RepositorioMySQL, Drivers
  negocio\    ServicioPlaya, CalculadoraCobro, Formato
  impresion\  ticket ESC/POS, Code39, vista previa
  reportes\   LibroXlsx (escritor .xlsx), DatosReporte, ReporteExcel, EditorExcel
  vista\      formularios NetBeans + Ui, BotonPlaya, PanelEncabezado, PanelTarjeta
```

**Nota:** el "Comprobante de salida" es un comprobante interno. Si la playa debe emitir boleta
electrónica SUNAT, eso se hace con un proveedor de facturación electrónica autorizado.

## Autores

- Flores Saenz Sara Salome
- Salazar Avila Javier Anthony

## Licencia

Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony.

Este programa es software libre, con licencia **GNU AGPL 3.0** (texto completo en `LICENSE`). Puede usarlo,
modificarlo y venderlo; si distribuye una copia, o si ofrece una versión modificada por internet, debe entregar
también su código con esta misma licencia. Se ofrece **sin ninguna garantía**.

Para usarlo con otras condiciones (licencia comercial), contacte a los autores.
