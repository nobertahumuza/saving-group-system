param(
  [Parameter(Mandatory=$true)]
  [string]$RepoUrl
)

$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot\..

if (git remote get-url origin 2>$null) {
  Write-Host "Remote 'origin' already exists:" (git remote get-url origin)
} else {
  git remote add origin $RepoUrl
  Write-Host "Added origin: $RepoUrl"
}

git branch -M main
git push -u origin main
Write-Host ""
Write-Host "Pushed successfully. Next:"
Write-Host "1) Create Neon Postgres DB and copy DB_URL/DB_USERNAME/DB_PASSWORD"
Write-Host "2) Deploy backend on Render (uses render.yaml / backend/Dockerfile)"
Write-Host "3) Deploy frontend on Vercel or Netlify (frontend/ folder, set VITE_API_BASE_URL=https://<backend>.onrender.com/api)"
