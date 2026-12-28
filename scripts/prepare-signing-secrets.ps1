# Helper script for METEO DZ BY CARLOS release signing (Windows PowerShell).
# Creates (or encodes an existing) Android release keystore OUTSIDE this repo
# and prepares the Base64 value for GitHub Actions secrets.
#
# Never commit the generated .jks file or the temporary .txt file.

$ErrorActionPreference = "Stop"

$SigningDir = Join-Path $env:USERPROFILE "meteodz-signing"
$KeystorePath = Join-Path $SigningDir "release.jks"
$Base64File = Join-Path $SigningDir "ANDROID_KEYSTORE_BASE64.txt"
$DefaultAlias = "upload"

if (-not (Get-Command keytool -ErrorAction SilentlyContinue)) {
    Write-Error "keytool was not found. Install JDK 21 (Temurin or Android Studio JBR) and add its bin folder to PATH."
    exit 1
}

New-Item -ItemType Directory -Force -Path $SigningDir | Out-Null

Write-Host "=== METEO DZ BY CARLOS - Release Signing Helper ==="
Write-Host "Output folder (outside repository): $SigningDir"
Write-Host ""

if (Test-Path $KeystorePath) {
    Write-Host "Existing keystore found at: $KeystorePath"
    Write-Host "Keeping it unchanged so you preserve your app's update signature."
    $AliasInput = Read-Host "Key alias inside keystore [$DefaultAlias]"
    $KeyAlias = if ([string]::IsNullOrWhiteSpace($AliasInput)) { $DefaultAlias } else { $AliasInput }
} else {
    $HasExisting = Read-Host "Do you already have a release .jks file to encode? [y/N]"
    if ($HasExisting -match "^[Yy]$") {
        $ExistingPath = Read-Host "Full path to your existing .jks file"
        if (-not (Test-Path $ExistingPath)) {
            Write-Error "File not found: $ExistingPath"
            exit 1
        }
        $KeystorePath = $ExistingPath
        $AliasInput = Read-Host "Key alias inside keystore [$DefaultAlias]"
        $KeyAlias = if ([string]::IsNullOrWhiteSpace($AliasInput)) { $DefaultAlias } else { $AliasInput }
    } else {
        $KeyAlias = $DefaultAlias
        $CertCnInput = Read-Host "Your name or brand [CARLOS4QUALITY]"
        $CertCn = if ([string]::IsNullOrWhiteSpace($CertCnInput)) { "CARLOS4QUALITY" } else { $CertCnInput }
        $CertCInput = Read-Host "2-letter country code [DZ]"
        $CertC = if ([string]::IsNullOrWhiteSpace($CertCInput)) { "DZ" } else { $CertCInput }

        $SecurePass1 = Read-Host "Choose a strong keystore password (min 6 chars)" -AsSecureString
        $SecurePass2 = Read-Host "Confirm password" -AsSecureString

        $Bstr1 = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($SecurePass1)
        $Bstr2 = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($SecurePass2)
        try {
            $StorePass = [Runtime.InteropServices.Marshal]::PtrToStringAuto($Bstr1)
            $StorePassConfirm = [Runtime.InteropServices.Marshal]::PtrToStringAuto($Bstr2)
            if ($StorePass.Length -lt 6) {
                Write-Error "Password must be at least 6 characters."
                exit 1
            }
            if ($StorePass -ne $StorePassConfirm) {
                Write-Error "Passwords do not match."
                exit 1
            }

            Write-Host "Generating RSA-2048 release keystore (PKCS12, valid 10,000 days)..."
            & keytool -genkeypair -v `
                -keystore $KeystorePath `
                -storetype PKCS12 `
                -alias $KeyAlias `
                -keyalg RSA `
                -keysize 2048 `
                -validity 10000 `
                -storepass $StorePass `
                -keypass $StorePass `
                -dname "CN=$CertCn,O=$CertCn,C=$CertC"

            if ($LASTEXITCODE -ne 0) {
                Write-Error "keytool failed with exit code $LASTEXITCODE"
                exit 1
            }
            Write-Host "Created release keystore at: $KeystorePath"
        } finally {
            [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($Bstr1)
            [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($Bstr2)
            $StorePass = $null
            $StorePassConfirm = $null
        }
    }
}

$Bytes = [IO.File]::ReadAllBytes($KeystorePath)
if ($Bytes.Length -eq 0) {
    Write-Error "Keystore file is empty: $KeystorePath"
    exit 1
}

$Base64 = [Convert]::ToBase64String($Bytes, [Base64FormattingOptions]::None)

# Verify in-memory round-trip matches the original keystore bytes
$RoundTrip = [Convert]::FromBase64String($Base64)
if ([Convert]::ToBase64String($RoundTrip) -ne $Base64 -or ($Base64.Length % 4) -ne 0) {
    Write-Error "Internal Base64 round-trip verification failed."
    exit 1
}

# Write pure 7-bit ASCII with NO BOM and NO trailing newline
[IO.File]::WriteAllText($Base64File, $Base64, [Text.Encoding]::ASCII)

# Verify the saved file reads back identically and decodes to the exact same byte count
$SavedText = [IO.File]::ReadAllText($Base64File, [Text.Encoding]::ASCII)
$SavedBytes = [Convert]::FromBase64String($SavedText)
if ($SavedText -ne $Base64 -or $SavedBytes.Length -ne $Bytes.Length) {
    Write-Error "Verification of written Base64 file failed: $Base64File"
    exit 1
}

$CopiedNote = " (clipboard copy skipped — copy contents from the file above)"
try {
    Set-Clipboard -Value $Base64
    $ClipText = (Get-Clipboard -Raw)
    if ($null -ne $ClipText -and $ClipText.TrimEnd("`r", "`n") -eq $Base64) {
        $CopiedNote = " (verified and copied to your clipboard)"
    } else {
        $CopiedNote = " (WARNING: clipboard did not match file — do NOT paste yet; use Get-Content -Raw or gh secret set)"
    }
} catch {
    $CopiedNote = " (WARNING: Set-Clipboard failed — do NOT paste old clipboard; copy from file above)"
}

Write-Host ""
Write-Host "Verified Base64 encoding (no secrets shown):"
Write-Host "  Keystore bytes  : $($Bytes.Length)"
Write-Host "  Base64 chars    : $($Base64.Length) (multiple of 4: $(($Base64.Length % 4) -eq 0))"
Write-Host "  Round-trip OK   : True"
Write-Host ""
Write-Host "Done! Add these 4 secrets in GitHub:"
Write-Host "  Repository -> Settings -> Secrets and variables -> Actions -> New repository secret"
Write-Host ""
Write-Host "  1. ANDROID_KEYSTORE_BASE64   -> Contents of: $Base64File$CopiedNote"
Write-Host "  2. ANDROID_KEYSTORE_PASSWORD -> The password you entered"
Write-Host "  3. ANDROID_KEY_ALIAS         -> $KeyAlias"
Write-Host "  4. ANDROID_KEY_PASSWORD      -> Same password (for newly created PKCS12 keystores)"
Write-Host ""
Write-Host "Important:"
Write-Host "  - Back up $KeystorePath and its password safely offline."
Write-Host "  - Delete $Base64File after pasting it into GitHub Secrets."
Write-Host "  - Never commit .jks or .txt secret files to GitHub."
