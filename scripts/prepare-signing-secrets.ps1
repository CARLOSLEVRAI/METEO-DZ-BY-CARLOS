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
$Base64 = [Convert]::ToBase64String($Bytes)
[IO.File]::WriteAllText($Base64File, $Base64, [Text.UTF8Encoding]::new($false))
try {
    Set-Clipboard -Value $Base64
    $CopiedNote = " (also copied to your clipboard)"
} catch {
    $CopiedNote = ""
}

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
