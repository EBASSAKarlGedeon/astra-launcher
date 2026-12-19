$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$bt = "$env:ANDROID_HOME\build-tools\35.0.0"
$jar = "$env:ANDROID_HOME\platforms\android-35\android.jar"
function Invoke-BuildStep {
    $program, $parameters = $args
    & $program @parameters
    if ($LASTEXITCODE) { throw "$program failed" }
}
New-Item -ItemType Directory -Force out | Out-Null
Invoke-BuildStep javac -encoding UTF-8 --release 8 -classpath $jar -d out Home.java
Invoke-BuildStep "$bt\d8.bat" --lib $jar --min-api 21 --output out out\local\astra\Home.class
Invoke-BuildStep "$bt\aapt2.exe" link -A assets -I $jar --manifest AndroidManifest.xml -o out\base.apk
Invoke-BuildStep jar uf out\base.apk -C out classes.dex
Invoke-BuildStep "$bt\zipalign.exe" -f 4 out\base.apk out\aligned.apk
if (!(Test-Path out\debug.jks)) {
    Invoke-BuildStep keytool -genkeypair -keystore out\debug.jks -storepass android -keypass android -alias debug -keyalg RSA -validity 3650 -dname CN=Astra
}
Invoke-BuildStep "$bt\apksigner.bat" sign --ks out\debug.jks --ks-pass pass:android --out Astra.apk out\aligned.apk
Invoke-BuildStep "$bt\apksigner.bat" verify --verbose Astra.apk
Invoke-BuildStep "$bt\aapt.exe" dump permissions Astra.apk

