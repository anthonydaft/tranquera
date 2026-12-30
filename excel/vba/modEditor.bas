Attribute VB_Name = "modEditor"
' Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
' SPDX-License-Identifier: AGPL-3.0-only
Option Explicit
' =====================================================================
'  Editor de reportes - Tranquera
'  Abre un reporte generado por el programa (carpeta reportes\) y muestra
'  el formulario frmEditor para ver, corregir, agregar o borrar registros
'  de la tabla "tblDetalle" (hoja Detalle). Las hojas Resumen y Por dia
'  usan formulas sobre esa tabla, asi que se recalculan solas.
' =====================================================================

Public LibroReporte As Workbook

' Se llama al abrir este libro (ver ThisWorkbook.Workbook_Open)
Public Sub AlAbrir()
    CargarUltimoReporte
    If Not LibroReporte Is Nothing Then frmEditor.Show vbModeless
End Sub

' Boton "Abrir editor" de la hoja Inicio
Public Sub AbrirEditor()
    If TablaDetalle() Is Nothing Then CargarUltimoReporte
    If TablaDetalle() Is Nothing Then
        If Not ElegirReporte() Then Exit Sub
    End If
    frmEditor.Show vbModeless
End Sub

' Boton "Abrir otro reporte" de la hoja Inicio
Public Sub CambiarReporte()
    If ElegirReporte() Then
        Unload frmEditor
        frmEditor.Show vbModeless
    End If
End Sub

' Lee la ruta que dejo el programa en excel\ultimo_reporte.txt y abre ese libro
Public Sub CargarUltimoReporte()
    Dim ruta As String
    ruta = LeerUltimaRuta()
    If ruta = "" Then Exit Sub
    If Dir(ruta) = "" Then
        MsgBox "No se encontro el reporte:" & vbCrLf & ruta, vbExclamation, "Editor de reportes"
        Exit Sub
    End If
    Set LibroReporte = AbrirLibro(ruta)
End Sub

' Deja elegir un reporte .xlsx de la carpeta reportes\
Public Function ElegirReporte() As Boolean
    Dim archivo As Variant, carpeta As String
    carpeta = ThisWorkbook.Path & "\..\reportes"
    On Error Resume Next
    If Dir(carpeta, vbDirectory) <> "" Then ChDrive Left(carpeta, 1): ChDir carpeta
    On Error GoTo 0
    archivo = Application.GetOpenFilename("Reportes de Excel (*.xlsx),*.xlsx", , "Elija un reporte de la playa")
    If VarType(archivo) = vbBoolean Then Exit Function
    Dim wb As Workbook
    Set wb = AbrirLibro(CStr(archivo))
    If wb Is Nothing Then Exit Function
    Set LibroReporte = wb
    ElegirReporte = True
End Function

Private Function AbrirLibro(ByVal ruta As String) As Workbook
    Dim wb As Workbook
    For Each wb In Application.Workbooks
        If StrComp(wb.FullName, ruta, vbTextCompare) = 0 Then
            Set AbrirLibro = wb
            Exit Function
        End If
    Next wb
    On Error GoTo fallo
    Set wb = Application.Workbooks.Open(ruta)
    If TablaDetalle(wb) Is Nothing Then
        MsgBox "El libro no tiene la tabla tblDetalle (hoja Detalle)." & vbCrLf & _
               "Use un reporte generado por el programa.", vbExclamation, "Editor de reportes"
        Exit Function
    End If
    Set AbrirLibro = wb
    Exit Function
fallo:
    MsgBox "No se pudo abrir el reporte:" & vbCrLf & ruta & vbCrLf & Err.Description, vbExclamation, "Editor de reportes"
End Function

' Tabla de Excel con el detalle de vehiculos
Public Function TablaDetalle(Optional ByVal wb As Workbook) As ListObject
    If wb Is Nothing Then Set wb = LibroReporte
    If wb Is Nothing Then Exit Function
    On Error Resume Next
    Set TablaDetalle = wb.Worksheets("Detalle").ListObjects("tblDetalle")
End Function

Private Function LeerUltimaRuta() As String
    Dim archivo As String, f As Integer, linea As String
    archivo = ThisWorkbook.Path & "\ultimo_reporte.txt"
    If Dir(archivo) = "" Then Exit Function
    f = FreeFile
    Open archivo For Input As #f
    If Not EOF(f) Then Line Input #f, linea
    Close #f
    LeerUltimaRuta = Trim$(linea)
End Function


