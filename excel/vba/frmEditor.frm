VERSION 5.00
Begin {C62A69F0-16DC-11CE-9E98-00AA00574A4F} frmEditor 
   Caption         =   "Editor de reportes - Tranquera"
   ClientHeight    =   9420.001
   ClientLeft      =   120
   ClientTop       =   465
   ClientWidth     =   15000
   OleObjectBlob   =   "frmEditor.frx":0000
   StartUpPosition =   1  'Centrar en propietario
End
Attribute VB_Name = "frmEditor"
Attribute VB_GlobalNameSpace = False
Attribute VB_Creatable = False
Attribute VB_PredeclaredId = True
Attribute VB_Exposed = False
' Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
' SPDX-License-Identifier: AGPL-3.0-only
Option Explicit
' =====================================================================
'  frmEditor - formulario para editar la tabla tblDetalle de un reporte.
'  Columnas: 1 Ticket, 2 Placa, 3 Tipo, 4 Tarifa, 5 Ingreso, 6 Salida,
'            7 Horas, 8 Total, 9 Estado, 10 Comprobante
' =====================================================================

Private Const FMT_DINERO As String = """S/ ""#,##0.00"
Private Const FMT_FECHA As String = "dd/mm/yyyy hh:mm"

Private filas() As Long      ' indice de la lista -> numero de fila en la tabla
Private actual As Long       ' fila de la tabla que se edita (0 = registro nuevo)
Private cargando As Boolean

' ------------------------------------------------------------- inicio

Private Sub UserForm_Initialize()
    cboTipo.List = Array("MOTO", "AUTO", "CAMIONETA", "COMBI", "BUS")
    cboEstado.List = Array("EN PLAYA", "COBRADO")
    Cargar ""
End Sub

Private Sub Cargar(ByVal filtro As String)
    Dim t As ListObject, r As Long, n As Long, total As Double
    Set t = TablaDetalle()
    lstRegistros.Clear
    If t Is Nothing Then
        lblArchivo.Caption = "No hay ningun reporte abierto. Use ""Abrir otro reporte""."
        lblResumen.Caption = ""
        Limpiar
        Exit Sub
    End If
    lblArchivo.Caption = "Reporte: " & LibroReporte.Name
    ReDim filas(0 To 0)
    For r = 1 To t.ListRows.Count
        With t.ListRows(r).Range
            If Len(CStr(.Cells(1, 1).Value) & CStr(.Cells(1, 2).Value)) > 0 Then
                If filtro = "" Or InStr(1, CStr(.Cells(1, 2).Value), filtro, vbTextCompare) > 0 Then
                    lstRegistros.AddItem .Cells(1, 1).Text
                    lstRegistros.List(n, 1) = .Cells(1, 2).Text
                    lstRegistros.List(n, 2) = .Cells(1, 3).Text
                    lstRegistros.List(n, 3) = .Cells(1, 5).Text
                    lstRegistros.List(n, 4) = .Cells(1, 9).Text
                    lstRegistros.List(n, 5) = .Cells(1, 8).Text
                    ReDim Preserve filas(0 To n)
                    filas(n) = r
                    n = n + 1
                End If
                If IsNumeric(.Cells(1, 8).Value) And Not IsEmpty(.Cells(1, 8).Value) Then total = total + .Cells(1, 8).Value
            End If
        End With
    Next r
    lblResumen.Caption = n & " registro(s) mostrados   |   Total del reporte: S/ " & Format(total, "#,##0.00")
    Limpiar
End Sub

' ------------------------------------------------------------- lista

Private Sub lstRegistros_Click()
    If lstRegistros.ListIndex < 0 Then Exit Sub
    actual = filas(lstRegistros.ListIndex)
    Mostrar TablaDetalle().ListRows(actual).Range
End Sub

Private Sub Mostrar(ByVal c As Range)
    cargando = True
    txtTicket.Text = c.Cells(1, 1).Text
    txtPlaca.Text = CStr(c.Cells(1, 2).Value)
    cboTipo.Value = CStr(c.Cells(1, 3).Value)
    txtTarifa.Text = NumTexto(c.Cells(1, 4).Value)
    txtIngreso.Text = FechaTexto(c.Cells(1, 5).Value)
    txtSalida.Text = FechaTexto(c.Cells(1, 6).Value)
    txtHoras.Text = CStr(c.Cells(1, 7).Value)
    txtTotal.Text = NumTexto(c.Cells(1, 8).Value)
    cboEstado.Value = CStr(c.Cells(1, 9).Value)
    txtComprobante.Text = CStr(c.Cells(1, 10).Value)
    cargando = False
    Aviso "Editando el ticket " & txtTicket.Text & ". Cambie los datos y pulse ""Guardar cambios"".", False
End Sub

Private Sub Limpiar()
    cargando = True
    actual = 0
    txtTicket.Text = "": txtPlaca.Text = "": cboTipo.Value = "": txtTarifa.Text = ""
    txtIngreso.Text = "": txtSalida.Text = "": txtHoras.Text = "": txtTotal.Text = ""
    cboEstado.Value = "": txtComprobante.Text = ""
    cargando = False
    Aviso "Elija un registro de la lista o pulse ""Nuevo"".", False
End Sub

' ------------------------------------------------------------- botones

Private Sub btnBuscar_Click()
    Cargar Trim$(txtBuscar.Text)
End Sub

Private Sub btnTodos_Click()
    txtBuscar.Text = ""
    Cargar ""
End Sub

Private Sub txtBuscar_KeyDown(ByVal KeyCode As MSForms.ReturnInteger, ByVal Shift As Integer)
    If KeyCode = vbKeyReturn Then
        KeyCode = 0
        btnBuscar_Click
    End If
End Sub

Private Sub btnNuevo_Click()
    If TablaDetalle() Is Nothing Then Exit Sub
    Limpiar
    cargando = True
    txtTicket.Text = Format(SiguienteTicket(), "000000")
    cboTipo.Value = "AUTO"
    txtTarifa.Text = NumTexto(TarifaDe("AUTO"))
    txtIngreso.Text = Format(Now, "dd/mm/yyyy hh:nn")
    cboEstado.Value = "EN PLAYA"
    cargando = False
    txtPlaca.SetFocus
    Aviso "Registro nuevo: escriba la placa y pulse ""Guardar cambios"".", False
End Sub

Private Sub cboTipo_Change()
    If cargando Then Exit Sub
    If actual = 0 And cboTipo.Value <> "" Then txtTarifa.Text = NumTexto(TarifaDe(CStr(cboTipo.Value)))
End Sub

' Horas: toda fraccion de hora se cobra como hora completa (minimo 1 hora)
Private Sub btnCalcular_Click()
    Dim ingreso As Date, salida As Date, minutos As Long, horas As Long
    If Not LeerFecha(txtIngreso.Text, ingreso) Then
        Aviso "La fecha de ingreso no es valida (dd/mm/aaaa hh:mm).", True
        Exit Sub
    End If
    If Trim$(txtSalida.Text) = "" Then
        salida = Now
        txtSalida.Text = Format(salida, "dd/mm/yyyy hh:nn")
    ElseIf Not LeerFecha(txtSalida.Text, salida) Then
        Aviso "La fecha de salida no es valida (dd/mm/aaaa hh:mm).", True
        Exit Sub
    End If
    minutos = DateDiff("n", ingreso, salida)
    If minutos < 0 Then
        Aviso "La salida es anterior al ingreso.", True
        Exit Sub
    End If
    horas = minutos \ 60
    If minutos Mod 60 > 0 Then horas = horas + 1
    If horas < 1 Then horas = 1
    txtHoras.Text = CStr(horas)
    txtTotal.Text = NumTexto(horas * Num(txtTarifa.Text))
    cboEstado.Value = "COBRADO"
    Aviso "Calculado: " & horas & " hora(s) x S/ " & txtTarifa.Text & " = S/ " & txtTotal.Text, False
End Sub

Private Sub btnGuardar_Click()
    Dim t As ListObject, c As Range, ingreso As Date, salida As Date
    Set t = TablaDetalle()
    If t Is Nothing Then Exit Sub
    If Trim$(txtPlaca.Text) = "" Then Aviso "Escriba la placa.", True: Exit Sub
    If Trim$(cboTipo.Value) = "" Then Aviso "Elija el tipo de vehiculo.", True: Exit Sub
    If Num(txtTarifa.Text) <= 0 Then Aviso "La tarifa debe ser mayor que cero.", True: Exit Sub
    If Not LeerFecha(txtIngreso.Text, ingreso) Then Aviso "La fecha de ingreso no es valida (dd/mm/aaaa hh:mm).", True: Exit Sub
    If Trim$(txtSalida.Text) <> "" Then
        If Not LeerFecha(txtSalida.Text, salida) Then Aviso "La fecha de salida no es valida (dd/mm/aaaa hh:mm).", True: Exit Sub
        If salida < ingreso Then Aviso "La salida es anterior al ingreso.", True: Exit Sub
    End If
    If cboEstado.Value <> "EN PLAYA" And cboEstado.Value <> "COBRADO" Then Aviso "Elija el estado.", True: Exit Sub

    If actual = 0 Then
        Set c = NuevaFila(t)
    Else
        Set c = t.ListRows(actual).Range
    End If
    c.Cells(1, 1).NumberFormat = "@"
    c.Cells(1, 1).Value = Trim$(txtTicket.Text)
    c.Cells(1, 2).Value = UCase$(Trim$(txtPlaca.Text))
    c.Cells(1, 3).Value = UCase$(Trim$(cboTipo.Value))
    c.Cells(1, 4).NumberFormat = FMT_DINERO
    c.Cells(1, 4).Value = Num(txtTarifa.Text)
    c.Cells(1, 5).NumberFormat = FMT_FECHA
    c.Cells(1, 5).Value = ingreso
    c.Cells(1, 6).NumberFormat = FMT_FECHA
    If Trim$(txtSalida.Text) = "" Then c.Cells(1, 6).ClearContents Else c.Cells(1, 6).Value = salida
    c.Cells(1, 7).NumberFormat = "0"
    If Trim$(txtHoras.Text) = "" Then c.Cells(1, 7).ClearContents Else c.Cells(1, 7).Value = CLng(Num(txtHoras.Text))
    c.Cells(1, 8).NumberFormat = FMT_DINERO
    If Trim$(txtTotal.Text) = "" Then c.Cells(1, 8).ClearContents Else c.Cells(1, 8).Value = Num(txtTotal.Text)
    c.Cells(1, 9).Value = cboEstado.Value
    c.Cells(1, 10).Value = Trim$(txtComprobante.Text)

    Dim ticket As String
    ticket = txtTicket.Text
    Cargar Trim$(txtBuscar.Text)
    Aviso "Ticket " & ticket & " guardado en la hoja. Pulse ""Guardar Excel"" para grabar el archivo.", False
End Sub

Private Sub btnEliminar_Click()
    Dim t As ListObject
    Set t = TablaDetalle()
    If t Is Nothing Or actual = 0 Then Aviso "Elija primero un registro de la lista.", True: Exit Sub
    If MsgBox("¿Eliminar del reporte el ticket " & txtTicket.Text & " (" & txtPlaca.Text & ")?", _
              vbQuestion + vbYesNo, "Eliminar registro") <> vbYes Then Exit Sub
    If t.ListRows.Count = 1 Then
        t.ListRows(1).Range.ClearContents   ' una tabla necesita al menos una fila
    Else
        t.ListRows(actual).Delete
    End If
    Cargar Trim$(txtBuscar.Text)
    Aviso "Registro eliminado. Pulse ""Guardar Excel"" para grabar el archivo.", False
End Sub

Private Sub btnGuardarLibro_Click()
    If LibroReporte Is Nothing Then Exit Sub
    On Error GoTo fallo
    LibroReporte.Save
    Aviso "Archivo guardado: " & LibroReporte.Name, False
    Exit Sub
fallo:
    Aviso "No se pudo guardar: " & Err.Description, True
End Sub

Private Sub btnCambiar_Click()
    Me.Hide
    CambiarReporte
    If Not TablaDetalle() Is Nothing Then
        Cargar ""
        Me.Show vbModeless
    End If
End Sub

Private Sub btnCerrar_Click()
    Unload Me
End Sub

' ------------------------------------------------------------- utilidades

Private Function NuevaFila(ByVal t As ListObject) As Range
    If t.ListRows.Count = 1 Then
        If Application.WorksheetFunction.CountA(t.ListRows(1).Range) = 0 Then
            Set NuevaFila = t.ListRows(1).Range
            Exit Function
        End If
    End If
    Set NuevaFila = t.ListRows.Add.Range
End Function

Private Function SiguienteTicket() As Long
    Dim t As ListObject, r As Long, v As Double, mayor As Double
    Set t = TablaDetalle()
    For r = 1 To t.ListRows.Count
        v = Val(CStr(t.ListRows(r).Range.Cells(1, 1).Value))
        If v > mayor Then mayor = v
    Next r
    SiguienteTicket = mayor + 1
End Function

' Tarifa de un tipo: la que ya aparece en el reporte o la tarifa base
Private Function TarifaDe(ByVal tipo As String) As Double
    Dim t As ListObject, r As Long
    Set t = TablaDetalle()
    If Not t Is Nothing Then
        For r = t.ListRows.Count To 1 Step -1
            If UCase$(CStr(t.ListRows(r).Range.Cells(1, 3).Value)) = UCase$(tipo) Then
                If IsNumeric(t.ListRows(r).Range.Cells(1, 4).Value) Then
                    TarifaDe = t.ListRows(r).Range.Cells(1, 4).Value
                    Exit Function
                End If
            End If
        Next r
    End If
    Select Case UCase$(tipo)
        Case "MOTO": TarifaDe = 2.5
        Case "AUTO": TarifaDe = 4.5
        Case "CAMIONETA": TarifaDe = 7.5
        Case "COMBI": TarifaDe = 9.5
        Case "BUS": TarifaDe = 12
    End Select
End Function

' Numero escrito con punto o coma decimal (no depende de la configuracion regional)
Private Function Num(ByVal texto As String) As Double
    Num = Val(Replace(Replace(Trim$(texto), "S/", ""), ",", "."))
End Function

Private Function NumTexto(ByVal v As Variant) As String
    If IsEmpty(v) Or CStr(v) = "" Then Exit Function
    If Not IsNumeric(v) Then NumTexto = CStr(v): Exit Function
    NumTexto = Replace(Format(CDbl(v), "0.00"), ",", ".")
End Function

Private Function FechaTexto(ByVal v As Variant) As String
    If IsEmpty(v) Or CStr(v) = "" Then Exit Function
    If IsDate(v) Or IsNumeric(v) Then FechaTexto = Format(CDate(v), "dd/mm/yyyy hh:nn") Else FechaTexto = CStr(v)
End Function

' Lee "dd/mm/aaaa hh:mm" sin depender de la configuracion regional de Windows
Private Function LeerFecha(ByVal texto As String, ByRef resultado As Date) As Boolean
    Dim partes() As String, f() As String, h() As String
    texto = Application.WorksheetFunction.Trim(Replace(texto, "-", "/"))
    If texto = "" Then Exit Function
    On Error GoTo malo
    partes = Split(texto, " ")
    f = Split(partes(0), "/")
    If UBound(f) <> 2 Then Exit Function
    resultado = DateSerial(CInt(f(2)), CInt(f(1)), CInt(f(0)))
    If Day(resultado) <> CInt(f(0)) Or Month(resultado) <> CInt(f(1)) Then Exit Function
    If UBound(partes) >= 1 Then
        h = Split(partes(1), ":")
        If CInt(h(0)) > 23 Or CInt(h(1)) > 59 Then Exit Function
        resultado = resultado + TimeSerial(CInt(h(0)), CInt(h(1)), 0)
    End If
    LeerFecha = True
    Exit Function
malo:
    LeerFecha = False
End Function

Private Sub Aviso(ByVal texto As String, ByVal esError As Boolean)
    lblEstado.Caption = texto
    lblEstado.ForeColor = IIf(esError, &H2828C6, &H826B5B)
End Sub


