' Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
' SPDX-License-Identifier: AGPL-3.0-only
Option Explicit

' Al abrir el libro: carga el ultimo reporte exportado por el programa y muestra el formulario.
Private Sub Workbook_Open()
    Application.OnTime Now, "modEditor.AlAbrir"
End Sub
