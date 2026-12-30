Option Explicit

' Al abrir el libro: carga el ultimo reporte exportado por el programa y muestra el formulario.
Private Sub Workbook_Open()
    Application.OnTime Now, "modEditor.AlAbrir"
End Sub
