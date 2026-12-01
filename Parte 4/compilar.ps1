# Compila el código de la Parte 4 y crea CEmestre.jar en esta misma carpeta
$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

# Busca javac y jar, primero en el PATH y luego en JAVA_HOME
function Buscar-Herramienta($nombre) {
    $comando = Get-Command $nombre -ErrorAction SilentlyContinue
    if ($comando) { return $comando.Source }
    if ($env:JAVA_HOME) {
        $ruta = Join-Path $env:JAVA_HOME "bin\$nombre.exe"
        if (Test-Path $ruta) { return $ruta }
    }
    throw "No se encontró '$nombre'. Instale un JDK (11 o superior) o configure JAVA_HOME."
}

$javac = Buscar-Herramienta "javac"
$jar = Buscar-Herramienta "jar"

# Se borra la compilación anterior para empezar limpio
if (Test-Path out) { Remove-Item out -Recurse -Force }
New-Item -ItemType Directory out | Out-Null

# Compila todos los .java de src,
$fuentes = (Get-ChildItem -Recurse src -Filter *.java).FullName
& $javac --release 11 -encoding UTF-8 -d out $fuentes
if ($LASTEXITCODE -ne 0) { throw "Falló la compilación." }

# Empaqueta las clases compiladas en un jar
& $jar --create --file CEmestre.jar --main-class cemestre.Main -C out .
if ($LASTEXITCODE -ne 0) { throw "Falló la creación del jar." }

Write-Host "Listo. Para ejecutar use  java -jar CEmestre.jar"
