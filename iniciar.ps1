param([string]$JavaHome = $env:JAVA_HOME)
$ErrorActionPreference = 'Stop'
$projectRoot = $PSScriptRoot
if (-not $JavaHome) {
    $candidate = Get-ChildItem 'C:\Program Files\Java' -Directory -ErrorAction SilentlyContinue |
        Where-Object Name -Match '^jdk-(21|2[5-9])' | Sort-Object Name -Descending | Select-Object -First 1
    if ($candidate) { $JavaHome = $candidate.FullName }
}
$javaExecutable = if ($JavaHome) { Join-Path $JavaHome 'bin/java.exe' } else { $null }
if (-not $javaExecutable -or -not (Test-Path -LiteralPath $javaExecutable)) {
    throw 'Configura JAVA_HOME con Java 21 o superior, o pasa -JavaHome.'
}
$apps = @(
    @{ Folder='config-server'; Jar='config-server'; Port=8888; LogName='config-server'; WaitUrl='http://localhost:8888/application/default'; ExtraArgs=@() },
    @{ Folder='eureka'; Jar='eureka'; Port=8761; LogName='eureka'; WaitUrl='http://localhost:8761'; ExtraArgs=@() },
    @{ Folder='ServicioLigasyEquipos'; Jar='servicio-ligas-equipos'; Port=8081; LogName='servicio-ligas-equipos-8081'; WaitUrl=''; ExtraArgs=@() },
    @{ Folder='ServicioLigasyEquipos'; Jar='servicio-ligas-equipos'; Port=8083; LogName='servicio-ligas-equipos-8083'; WaitUrl=''; ExtraArgs=@('--server.port=8083') },
    @{ Folder='ServicioPartidos'; Jar='servicio-partidos'; Port=8084; LogName='servicio-partidos'; WaitUrl=''; ExtraArgs=@() },
    @{ Folder='GatewayFutbol'; Jar='gateway-futbol'; Port=8080; LogName='gateway-futbol'; WaitUrl=''; ExtraArgs=@() }
)
foreach ($app in $apps) {
    $jar = Join-Path $projectRoot "$($app.Folder)/target/$($app.Jar)-0.0.1-SNAPSHOT.jar"
    if (-not (Test-Path -LiteralPath $jar)) { throw "Falta compilar: $jar" }
    $tcp = [System.Net.Sockets.TcpClient]::new()
    try {
        $connection = $tcp.ConnectAsync('127.0.0.1', $app.Port)
        $open = $connection.Wait(500) -and $tcp.Connected
    } catch { $open = $false } finally { $tcp.Dispose() }
    if ($open) { throw "El puerto $($app.Port) está ocupado. Revisa la aplicación que ya está en ejecución antes de iniciar." }
}
$logDirectory = Join-Path $projectRoot 'logs'
New-Item -ItemType Directory -Force -Path $logDirectory | Out-Null
foreach ($app in $apps) {
    $jar = Join-Path $projectRoot "$($app.Folder)/target/$($app.Jar)-0.0.1-SNAPSHOT.jar"
    $argList = @('-jar', ('"' + $jar + '"')) + $app.ExtraArgs
    $process = Start-Process -FilePath $javaExecutable -ArgumentList $argList -WorkingDirectory (Join-Path $projectRoot $app.Folder) -WindowStyle Hidden -PassThru -RedirectStandardOutput (Join-Path $logDirectory "$($app.LogName).log") -RedirectStandardError (Join-Path $logDirectory "$($app.LogName).error.log")
    Write-Output "$($app.Folder) ($($app.Port)): PID $($process.Id)"
    if ($app.WaitUrl) {
        $ready = $false
        for ($attempt = 0; $attempt -lt 45; $attempt++) {
            try { $null = Invoke-WebRequest $app.WaitUrl -TimeoutSec 2 -UseBasicParsing; $ready = $true; break } catch { Start-Sleep -Seconds 1 }
        }
        if (-not $ready) { throw "$($app.Folder) no inició en $($app.WaitUrl). Revisa logs/$($app.LogName).log antes de continuar." }
    }
}
Write-Output 'Aplicaciones iniciadas. Espera su registro en Eureka (http://localhost:8761) y abre http://localhost:8080. Logs en ./logs.'
