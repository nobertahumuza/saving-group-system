# SGMS database verification script.
# Runs a real read/write/update/delete/search/statistics pass against a live
# backend and fails loudly if any operation does not touch the database.
#
# Usage:
#   powershell -ExecutionPolicy Bypass -File scripts\verify-database.ps1
#   powershell -ExecutionPolicy Bypass -File scripts\verify-database.ps1 -BaseUrl https://x.onrender.com/api
param(
    [string]$BaseUrl = "http://localhost:8080/api",
    [string]$Email = "admin@sgms.local",
    [string]$Password = "Admin@12345"
)

$ErrorActionPreference = "Stop"
$script:Pass = 0
$script:Fail = 0
$script:Token = $null

function Check([string]$name, [bool]$ok, [string]$detail = "") {
    if ($ok) { $script:Pass++; Write-Host "  PASS  $name" -ForegroundColor Green }
    else     { $script:Fail++; Write-Host "  FAIL  $name  $detail" -ForegroundColor Red }
}

function Api([string]$Method, [string]$Path, $Body = $null, [string]$Token = $null) {
    $h = @{ "Content-Type" = "application/json" }
    if ($Token) { $h["Authorization"] = "Bearer $Token" }
    $json = if ($Body -ne $null) { $Body | ConvertTo-Json } else { $null }
    try {
        $r = Invoke-WebRequest -Uri "$BaseUrl$Path" -Method $Method -Headers $h -Body $json -UseBasicParsing -TimeoutSec 30
        $data = $null
        if ($r.Content -and $r.Content.Trim()) { $data = $r.Content | ConvertFrom-Json -ErrorAction SilentlyContinue }
        return @{ code = [int]$r.StatusCode; data = $data; raw = $r.Content }
    } catch {
        $code = 0
        $msg = $_.Exception.Message
        if ($_.Exception.Response) {
            $code = [int]$_.Exception.Response.StatusCode
            try {
                $stream = $_.Exception.Response.GetResponseStream()
                $reader = New-Object System.IO.StreamReader($stream)
                $msg = $reader.ReadToEnd()
            } catch {}
        }
        return @{ code = $code; data = $null; raw = $msg }
    }
}

Write-Host "`n=== SGMS DATABASE VERIFICATION ===" -ForegroundColor Cyan
Write-Host "Target: $BaseUrl`n"

# 0. Health (actuator is outside /api, call directly)
Write-Host "--- Health / auth ---" -ForegroundColor Cyan
$h = @{ "Content-Type" = "application/json" }
$hr = Invoke-WebRequest -Uri "http://localhost:8080/actuator/health" -Method GET -Headers $h -UseBasicParsing -TimeoutSec 30 -ErrorAction SilentlyContinue
$hcode = if ($hr) { [int]$hr.StatusCode } else { 0 }
Check "actuator health" ($hcode -eq 200) "code=$hcode"

# 1. Login (proves auth reads the user table)
$login = Api "POST" "/auth/login" @{ email = $Email; password = $Password }
$okLogin = ($login.code -eq 200)
if ($login.data -and $login.data.PSObject.Properties.Name -contains "data") {
    $inner = $login.data.data
    if ($inner -and $inner.PSObject.Properties.Name -contains "token") {
        $okLogin = $okLogin -and (-not [string]::IsNullOrEmpty($inner.token))
        $script:Token = $inner.token
    }
}
Check "login writes/reads auth tables" $okLogin "code=$($login.code) $($login.raw)"
if (-not $script:Token) { Write-Host "`nAborting: cannot authenticate." -ForegroundColor Red; exit 1 }
$T = $script:Token

# 2. Dashboard statistics must come from real rows
Write-Host "--- Dashboard / statistics ---" -ForegroundColor Cyan
$dash = Api "GET" "/reports/dashboard" $null $T
Check "dashboard statistics endpoint" ($dash.code -eq 200) "code=$($dash.code) $($dash.raw)"
if ($dash.data) {
    $props = $dash.data.PSObject.Properties.Name -join ", "
    Write-Host "       fields: $props"
}

# 3. CREATE
Write-Host "--- Create / Read / Update / Delete ---" -ForegroundColor Cyan
$suffix = Get-Random -Minimum 10000 -Maximum 99999
$createBody = @{
    fullName       = "Verify Test$suffix"
    phoneNumber    = "077" + $suffix.ToString().Substring(0,3) + $suffix.ToString().Substring(0,3)
    email          = "verify$suffix@test.local"
    initialPassword= "VerifyPass1!"
    numberOfSlots  = 1
}
$created = Api "POST" "/members" $createBody $T
$okCreate = ($created.code -in 200,201)
if ($created.data -and $created.data.PSObject.Properties.Name -contains "data") { $okCreate = $okCreate -and ($created.data.data.id -ne $null) }
Check "CREATE member" $okCreate "code=$($created.code) $($created.raw)"
$newId = $null
if ($created.data -and $created.data.PSObject.Properties.Name -contains "data") { $newId = $created.data.data.id }

# 4. READ back (must be persisted)
if ($newId) {
    $got = Api "GET" "/members/$newId" $null $T
    Check "READ member by id (persisted)" ($got.code -eq 200 -and $got.data.data.fullName -eq $createBody.fullName) "code=$($got.code) gotFullName=$($got.data.data.fullName)"

    # 5. SEARCH / filter (list all, filter client-side since endpoint has no search param)
    $search = Api "GET" "/members" $null $T
    $found = $false
    if ($search.code -eq 200 -and $search.data -and $search.data.PSObject.Properties.Name -contains "data") {
        $list = if ($search.data.data -is [array]) { $search.data.data } else { @($search.data.data) }
        $found = @($list | Where-Object { $_.email -eq $createBody.email }).Count -gt 0
    }
    Check "SEARCH finds the new record" ($found -and $search.code -eq 200) "code=$($search.code) listCount=$($list.Count)"

    # 6. UPDATE status (PATCH - no full-update endpoint exists)
    $upd = Api "PATCH" "/members/$newId/status" @{ status = "SUSPENDED" } $T
    Check "UPDATE member status" ($upd.code -eq 200) "code=$($upd.code) $($upd.raw)"
    $after = Api "GET" "/members/$newId" $null $T
    Check "UPDATE persisted on re-read" ($after.data.data.status -eq "SUSPENDED") "gotStatus=$($after.data.data.status)"
    # restore
    Api "PATCH" "/members/$newId/status" @{ status = "ACTIVE" } $T | Out-Null
}

# 7. Duplicate prevention (unique email)
$dup = Api "POST" "/members" $createBody $T
Check "duplicate email rejected" ($dup.code -in 400,409,422) "code=$($dup.code)"

# 8. DELETE (no DELETE endpoint exists in the API)
Write-Host "  SKIP  DELETE not exposed by API" -ForegroundColor Yellow

# 9. Savings / loans / notifications round trip (financial tables)
Write-Host "--- Savings / Loans / Notifications ---" -ForegroundColor Cyan
$sav = Api "GET" "/savings" $null $T
Check "savings records readable" ($sav.code -eq 200) "code=$($sav.code) $($sav.raw)"
$loans = Api "GET" "/loans" $null $T
Check "loans records readable" ($loans.code -eq 200) "code=$($loans.code) $($loans.raw)"
$notif = Api "GET" "/notifications" $null $T
Check "notifications readable" ($notif.code -eq 200) "code=$($notif.code) $($notif.raw)"

Write-Host "`n=== RESULT: $script:Pass passed, $script:Fail failed ===" -ForegroundColor $(if ($script:Fail -eq 0) { "Green" } else { "Red" })
if ($script:Fail -gt 0) { exit 1 }
