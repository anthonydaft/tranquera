VERSION 1.0 CLASS
BEGIN
  MultiUse = -1  'True
END
Attribute VB_Name = "ThisWorkbook"
Attribute VB_GlobalNameSpace = False
Attribute VB_Creatable = False
Attribute VB_PredeclaredId = True
Attribute VB_Exposed = True
' Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
' SPDX-License-Identifier: AGPL-3.0-only
Option Explicit

' Al abrir el libro: carga el ultimo reporte exportado por el programa y muestra el formulario.
Private Sub Workbook_Open()
    Application.OnTime Now, "modEditor.AlAbrir"
End Sub

