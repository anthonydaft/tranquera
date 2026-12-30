# Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
# SPDX-License-Identifier: AGPL-3.0-only
# =====================================================================
#  Crea excel\EditorReportes.xlsm (libro con el formulario VBA frmEditor)
#  a partir del codigo de herramientas\vba_src\*.vba
#
#  Uso:  powershell -ExecutionPolicy Bypass -File herramientas\crear_editor_excel.ps1
#
#  Necesita Microsoft Excel. Para poder escribir el codigo VBA, Excel debe
#  permitir "Confiar en el acceso al modelo de objetos de proyectos de VBA".
#  Este script lo activa SOLO mientras trabaja y al final lo deja como estaba.
#
#  Para cambiar el formulario sin este script: abra EditorReportes.xlsm,
#  pulse Alt+F11 y edite frmEditor / modEditor directamente en Excel.
# =====================================================================
$ErrorActionPreference = 'Stop'
$raiz = Split-Path $PSScriptRoot -Parent
$src = Join-Path $PSScriptRoot 'vba_src'
$destino = Join-Path $raiz 'excel\EditorReportes.xlsm'
$exportar = Join-Path $raiz 'excel\vba'
New-Item -ItemType Directory -Force $exportar | Out-Null

# Colores VBA (&HBBGGRR)
$AZUL_NOCHE = 0x45250B; $AZUL = 0xC06515; $FONDO = 0xFBF6F2; $BLANCO = 0xFFFFFF
$GRIS = 0x826B5B; $VERDE = 0x327D2E; $TEXTO = 0x412A1B

# ---------------------------------------------------- permiso temporal de VBA
$clave = 'HKCU:\Software\Microsoft\Office\16.0\Excel\Security'
$existiaClave = Test-Path $clave
$anterior = $null
if ($existiaClave) { $anterior = (Get-ItemProperty -Path $clave -ErrorAction SilentlyContinue).AccessVBOM }
else { New-Item -Path $clave | Out-Null }
Set-ItemProperty -Path $clave -Name AccessVBOM -Value 1 -Type DWord

function Leer($nombre) {
    $texto = [System.IO.File]::ReadAllText((Join-Path $src $nombre), [System.Text.Encoding]::UTF8)
    return $texto -replace "`r?`n", "`r`n"
}

function PonerCodigo($componente, $codigo) {
    $cm = $componente.CodeModule
    if ($cm.CountOfLines -gt 0) { $cm.DeleteLines(1, $cm.CountOfLines) }
    $cm.AddFromString($codigo)
}

$xl = $null
try {
    $xl = New-Object -ComObject Excel.Application
    $xl.Visible = $false
    $xl.DisplayAlerts = $false
    $xl.ScreenUpdating = $false
    $wb = $xl.Workbooks.Add()
    while ($wb.Worksheets.Count -gt 1) { $wb.Worksheets.Item($wb.Worksheets.Count).Delete() }

    # ------------------------------------------------------------ hoja Inicio
    $ws = $wb.Worksheets.Item(1)
    $ws.Name = 'Inicio'
    $wb.Windows.Item(1).DisplayGridlines = $false
    $ws.Cells.Font.Name = 'Segoe UI'
    $ws.Cells.Interior.Color = $FONDO
    $ws.Columns.Item(1).ColumnWidth = 3
    $ws.Columns.Item(2).ColumnWidth = 95
    $banda = $ws.Range('A1:L3')
    $banda.Interior.Color = $AZUL_NOCHE
    $ws.Range('B2').Value2 = 'EDITOR DE REPORTES  ·  TRANQUERA'
    $ws.Range('B2').Font.Size = 20; $ws.Range('B2').Font.Bold = $true; $ws.Range('B2').Font.Color = $BLANCO
    $ws.Rows.Item(2).RowHeight = 34
    $lineas = @(
        'Este libro tiene un formulario (VBA) para revisar y corregir los reportes que genera el programa.',
        '',
        '1.  En el programa: "Reportes Excel" (F5) > "Editar en Excel (VBA)", o el boton "Editor Excel (VBA)" (F6).',
        '2.  Se abre este libro, carga el reporte y aparece el formulario.',
        '3.  Elija un registro, corrija los datos y pulse "Guardar cambios". "Nuevo" agrega y "Eliminar" borra.',
        '4.  "Calcular horas y total" aplica la regla de la playa (fraccion = hora completa, minimo 1 hora).',
        '5.  Pulse "Guardar Excel" para grabar el archivo del reporte. Los totales se recalculan solos.',
        '',
        'Si Excel muestra "Habilitar contenido" en la barra amarilla, pulselo: sin eso las macros no funcionan.',
        'Para modificar el formulario: Alt+F11 (editor de VBA) > frmEditor.'
    )
    for ($i = 0; $i -lt $lineas.Count; $i++) {
        $c = $ws.Cells.Item(5 + $i, 2)
        $c.Value2 = $lineas[$i]
        $c.Font.Size = 11
        $c.Font.Color = $TEXTO
    }
    $ws.Cells.Item(5, 2).Font.Bold = $true

    function Boton($texto, $macro, $izq, $color) {
        $s = $ws.Shapes.AddShape(5, $izq, 250, 190, 40)
        $s.Fill.ForeColor.RGB = $color
        $s.Line.Visible = 0
        $s.TextFrame2.TextRange.Text = $texto
        $s.TextFrame2.TextRange.Font.Size = 13
        $s.TextFrame2.TextRange.Font.Bold = -1
        $s.TextFrame2.TextRange.Font.Fill.ForeColor.RGB = $BLANCO
        $s.TextFrame2.TextRange.ParagraphFormat.Alignment = 2
        $s.TextFrame2.VerticalAnchor = 3
        $s.OnAction = $macro
    }
    Boton 'Abrir editor' 'AbrirEditor' 20 $AZUL
    Boton 'Abrir otro reporte' 'CambiarReporte' 225 $AZUL_NOCHE
    $ws.Range('A1').Select() | Out-Null

    # ------------------------------------------------------------ codigo VBA
    $vbp = $wb.VBProject
    $mod = $vbp.VBComponents.Add(1)
    $mod.Name = 'modEditor'
    PonerCodigo $mod (Leer 'modEditor.vba')
    PonerCodigo ($vbp.VBComponents.Item($wb.CodeName)) (Leer 'ThisWorkbook.vba')

    # ------------------------------------------------------------ formulario
    $frm = $vbp.VBComponents.Add(3)
    $frm.Name = 'frmEditor'
    $frm.Properties.Item('Caption').Value = 'Editor de reportes - Tranquera'
    $frm.Properties.Item('Width').Value = 762
    $frm.Properties.Item('Height').Value = 500
    $frm.Properties.Item('BackColor').Value = $FONDO
    $d = $frm.Designer

    # La fuente de un control se cambia por reflexion (PowerShell no siempre ve la propiedad Font)
    function Fuente($c, $prop, $valor) {
        try {
            $f = [System.__ComObject].InvokeMember('Font', [Reflection.BindingFlags]::GetProperty, $null, $c, $null)
            [System.__ComObject].InvokeMember($prop, [Reflection.BindingFlags]::SetProperty, $null, $f, @($valor)) | Out-Null
        } catch { }
    }
    function Ctl($tipo, $nombre, $l, $t, $w, $h) {
        $c = $d.Controls.Add("Forms.$tipo.1", $nombre, $true)
        $c.Left = $l; $c.Top = $t; $c.Width = $w; $c.Height = $h
        Fuente $c 'Name' 'Segoe UI'
        Fuente $c 'Size' 9
        return $c
    }
    function Etiqueta($nombre, $texto, $l, $t, $w, $h, $color, $negrita) {
        $c = Ctl 'Label' $nombre $l $t $w $h
        $c.Caption = $texto
        $c.BackStyle = 0
        $c.ForeColor = $color
        Fuente $c 'Bold' $negrita
        return $c
    }
    function BotonF($nombre, $texto, $l, $t, $w, $h, $fondo, $letra) {
        $c = Ctl 'CommandButton' $nombre $l $t $w $h
        $c.Caption = $texto
        $c.BackColor = $fondo
        $c.ForeColor = $letra
        Fuente $c 'Bold' $true
        $c.TakeFocusOnClick = $false
        return $c
    }

    $cab = Ctl 'Label' 'lblCabecera' 0 0 762 32
    $cab.Caption = '   EDITOR DE REPORTES  ·  TRANQUERA'
    $cab.BackStyle = 1; $cab.BackColor = $AZUL_NOCHE; $cab.ForeColor = $BLANCO
    Fuente $cab 'Size' 14; Fuente $cab 'Bold' $true
    $null = Etiqueta 'lblArchivo' 'Reporte:' 12 38 730 14 $GRIS $false

    # izquierda: busqueda y lista
    $b = Ctl 'TextBox' 'txtBuscar' 12 58 150 20
    $null = BotonF 'btnBuscar' 'Buscar placa' 168 57 82 22 $AZUL $BLANCO
    $null = BotonF 'btnTodos' 'Ver todos' 254 57 70 22 $BLANCO $AZUL
    $x = 15
    foreach ($par in @(@('Ticket', 45), @('Placa', 55), @('Tipo', 62), @('Ingreso', 88), @('Estado', 55), @('Total', 55))) {
        $null = Etiqueta ("lblCol" + $par[0]) $par[0] $x 86 $par[1] 12 $AZUL $true
        $x += $par[1]
    }
    $lst = Ctl 'ListBox' 'lstRegistros' 12 100 385 272
    $lst.ColumnCount = 6
    $lst.ColumnWidths = '45 pt;55 pt;62 pt;88 pt;55 pt;55 pt'
    $null = Etiqueta 'lblResumen' '' 12 378 385 14 $AZUL_NOCHE $true
    $null = BotonF 'btnCambiar' 'Abrir otro reporte' 12 398 130 24 $BLANCO $AZUL

    # derecha: datos del registro
    $null = Etiqueta 'lblDatos' 'DATOS DEL REGISTRO' 415 60 330 14 $AZUL $true
    $campos = @(
        @('Ticket', 'TextBox', 'txtTicket'), @('Placa', 'TextBox', 'txtPlaca'), @('Tipo', 'ComboBox', 'cboTipo'),
        @('Tarifa S/', 'TextBox', 'txtTarifa'), @('Ingreso', 'TextBox', 'txtIngreso'), @('Salida', 'TextBox', 'txtSalida'),
        @('Horas', 'TextBox', 'txtHoras'), @('Total S/', 'TextBox', 'txtTotal'), @('Estado', 'ComboBox', 'cboEstado'),
        @('Comprobante', 'TextBox', 'txtComprobante'))
    $top = 80
    foreach ($cmp in $campos) {
        $null = Etiqueta ('lblCampo' + $cmp[2].Substring(3)) $cmp[0] 415 ($top + 3) 82 16 $TEXTO $false
        $c = Ctl $cmp[1] $cmp[2] 500 $top 245 20
        if ($cmp[2] -eq 'cboEstado') { $c.Style = 2 }
        $top += 26
    }
    $null = Etiqueta 'lblFormato' 'Fechas: dd/mm/aaaa hh:mm   ·   Decimales con punto (4.50)' 500 338 245 12 $GRIS $false
    $null = BotonF 'btnCalcular' 'Calcular horas y total' 415 354 160 26 $AZUL $BLANCO
    $null = BotonF 'btnNuevo' 'Nuevo' 580 354 80 26 $BLANCO $AZUL
    $null = BotonF 'btnEliminar' 'Eliminar' 665 354 80 26 $BLANCO 0x2828C6
    $null = BotonF 'btnGuardar' 'Guardar cambios' 415 386 160 30 $AZUL_NOCHE $BLANCO
    $null = BotonF 'btnGuardarLibro' 'Guardar Excel' 580 386 165 30 $VERDE $BLANCO
    $est = Etiqueta 'lblEstado' '' 12 432 640 28 $GRIS $false
    $est.WordWrap = $true
    $null = BotonF 'btnCerrar' 'Cerrar' 665 430 80 26 $BLANCO $AZUL

    PonerCodigo $frm (Leer 'frmEditor.vba')

    # ------------------------------------------------------------ guardar
    if (Test-Path $destino) { Remove-Item $destino -Force }
    $wb.SaveAs($destino, 52)   # 52 = xlOpenXMLWorkbookMacroEnabled (.xlsm)
    foreach ($par in @(@('modEditor', 'modEditor.bas'), @('frmEditor', 'frmEditor.frm'), @($wb.CodeName, 'ThisWorkbook.cls'))) {
        $vbp.VBComponents.Item($par[0]).Export((Join-Path $exportar $par[1]))
    }
    $wb.Close($false)
    Write-Host "Creado: $destino"
    Write-Host "Codigo VBA exportado en: $exportar"
}
finally {
    if ($xl) {
        $xl.Quit()
        [void][System.Runtime.InteropServices.Marshal]::ReleaseComObject($xl)
        [GC]::Collect(); [GC]::WaitForPendingFinalizers()
    }
    # deja el permiso de VBA como estaba
    if ($null -eq $anterior) { Remove-ItemProperty -Path $clave -Name AccessVBOM -ErrorAction SilentlyContinue }
    else { Set-ItemProperty -Path $clave -Name AccessVBOM -Value $anterior -Type DWord }
    Write-Host "Permiso de acceso a VBA restaurado."
}
