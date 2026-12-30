# Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
# SPDX-License-Identifier: AGPL-3.0-only
# Dibuja el icono del programa (una "P" blanca sobre azul) y lo guarda como herramientas\playa.ico
# Uso: powershell -ExecutionPolicy Bypass -File herramientas\crear_icono.ps1
Add-Type -AssemblyName System.Drawing

$salida = Join-Path $PSScriptRoot "playa.ico"
$tamanos = 16, 24, 32, 48, 64, 128, 256
$pngs = @()

foreach ($t in $tamanos) {
    $bmp = New-Object System.Drawing.Bitmap $t, $t
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.SmoothingMode = 'AntiAlias'
    $g.TextRenderingHint = 'AntiAliasGridFit'
    $g.Clear([System.Drawing.Color]::Transparent)

    $r = [Math]::Max(3, [int]($t / 4))
    $path = New-Object System.Drawing.Drawing2D.GraphicsPath
    $path.AddArc(0, 0, $r, $r, 180, 90)
    $path.AddArc($t - $r - 1, 0, $r, $r, 270, 90)
    $path.AddArc($t - $r - 1, $t - $r - 1, $r, $r, 0, 90)
    $path.AddArc(0, $t - $r - 1, $r, $r, 90, 90)
    $path.CloseFigure()

    $rect = New-Object System.Drawing.Rectangle 0, 0, $t, $t
    $brocha = New-Object System.Drawing.Drawing2D.LinearGradientBrush $rect, `
        ([System.Drawing.Color]::FromArgb(0x1E, 0x88, 0xE5)), ([System.Drawing.Color]::FromArgb(0x0B, 0x25, 0x45)), 90
    $g.FillPath($brocha, $path)

    $fuente = New-Object System.Drawing.Font "Segoe UI", ([float]($t * 0.62)), ([System.Drawing.FontStyle]::Bold), ([System.Drawing.GraphicsUnit]::Pixel)
    $formato = New-Object System.Drawing.StringFormat
    $formato.Alignment = 'Center'
    $formato.LineAlignment = 'Center'
    $rf = New-Object System.Drawing.RectangleF 0, ([float]($t * 0.02)), $t, $t
    $g.DrawString("P", $fuente, [System.Drawing.Brushes]::White, $rf, $formato)
    $g.Dispose()

    $ms = New-Object System.IO.MemoryStream
    $bmp.Save($ms, [System.Drawing.Imaging.ImageFormat]::Png)
    $pngs += , $ms.ToArray()
    $bmp.Dispose()
}

# Formato ICO: cabecera + una entrada por tamano + las imagenes PNG
$fs = [System.IO.File]::Create($salida)
$bw = New-Object System.IO.BinaryWriter $fs
$bw.Write([UInt16]0); $bw.Write([UInt16]1); $bw.Write([UInt16]$tamanos.Count)
$offset = 6 + 16 * $tamanos.Count
for ($i = 0; $i -lt $tamanos.Count; $i++) {
    $t = $tamanos[$i]
    $lado = if ($t -ge 256) { 0 } else { $t }
    $bw.Write([byte]$lado); $bw.Write([byte]$lado); $bw.Write([byte]0); $bw.Write([byte]0)
    $bw.Write([UInt16]1); $bw.Write([UInt16]32)
    $bw.Write([UInt32]$pngs[$i].Length); $bw.Write([UInt32]$offset)
    $offset += $pngs[$i].Length
}
foreach ($p in $pngs) { $bw.Write($p) }
$bw.Close()
Write-Host "Icono creado: $salida"
