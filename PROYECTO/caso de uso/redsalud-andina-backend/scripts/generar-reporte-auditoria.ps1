param(
    [string]$RecursoId = "HIST-PAC-001"
)
$proyecto = Split-Path $PSScriptRoot -Parent
Push-Location $proyecto
try {
    mvn -q -pl identidad -am test '-Dtest=SeguridadAuditoriaYResidenciaTest#generaReporteReproducibleQuienVioDocumentoYDetectaAlteracionCadenaSha256' '-Dsurefire.failIfNoSpecifiedTests=false'
    if ($LASTEXITCODE -ne 0) {
        throw "Maven falló al generar el reporte de auditoría (código $LASTEXITCODE)."
    }
    Get-Content -LiteralPath (Join-Path $proyecto 'identidad/target/reporte-auditoria-ejemplo.md') -Encoding UTF8
} finally {
    Pop-Location
}
