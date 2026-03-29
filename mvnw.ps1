param(
  [Parameter(ValueFromRemainingArguments = $true)]
  [string[]]$Args
)

$ErrorActionPreference = "Stop"

$mavenVersion = "3.9.6"
$distributionUrl = "https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$mavenVersion/apache-maven-$mavenVersion-bin.zip"

$projectDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$mavenRoot = Join-Path $projectDir ".mvn\maven"
$mavenHome = Join-Path $mavenRoot "apache-maven-$mavenVersion"
$mvnCmd = Join-Path $mavenHome "bin\mvn.cmd"

if (!(Test-Path $mvnCmd)) {
  New-Item -ItemType Directory -Force -Path $mavenRoot | Out-Null

  $zipPath = Join-Path $env:TEMP "apache-maven-$mavenVersion-bin.zip"
  if (!(Test-Path $zipPath)) {
    Write-Host "Downloading Maven $mavenVersion..."
    Invoke-WebRequest -Uri $distributionUrl -OutFile $zipPath
  }

  Write-Host "Extracting Maven..."
  Expand-Archive -Force -Path $zipPath -DestinationPath $mavenRoot
}

& $mvnCmd @Args
exit $LASTEXITCODE

