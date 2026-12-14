# Deploys the React frontend to Vercel from this machine.
# Usage:
#   .\scripts\deploy-vercel.ps1                  # uses stored Vercel login
#   $env:VERCEL_TOKEN="<token>"; .\scripts\deploy-vercel.ps1
param(
    [string]$ApiBaseUrl = "",
    [string]$Token = $env:VERCEL_TOKEN
)

$ErrorActionPreference = "Stop"
$root = Split-Path $PSScriptRoot -Parent
$frontend = Join-Path $root "frontend"
Set-Location $frontend

# Make the portable Node available if the system has none.
$portableNode = Join-Path $root ".tools\node\node-v20.18.0-win-x64"
if (Test-Path $portableNode) { $env:PATH = "$portableNode;$env:PATH" }

Write-Host "==> Building frontend" -ForegroundColor Cyan
npm install
if ($LASTEXITCODE -ne 0) { throw "npm install failed" }
npm run build
if ($LASTEXITCODE -ne 0) { throw "npm run build failed" }

$vercelArgs = @("deploy", "--prod", "--yes")
if ($Token) { $vercelArgs += @("--token", $Token) }
if ($ApiBaseUrl) { $vercelArgs += @("--env", "VITE_API_BASE_URL=$ApiBaseUrl") }

Write-Host "==> Deploying to Vercel" -ForegroundColor Cyan
npx --yes vercel @vercelArgs
if ($LASTEXITCODE -ne 0) { throw "vercel deploy failed" }

Write-Host "Done. Vercel prints the live URL above." -ForegroundColor Green
