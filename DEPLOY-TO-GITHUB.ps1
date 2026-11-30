# =============================================================================
# Pest Control CRM — GitHub Deploy Script
# Run this in PowerShell AFTER installing Git for Windows.
# =============================================================================

$ErrorActionPreference = "Stop"
$projectRoot = "C:\Users\Administrator\Documents\Default Project\PestControlApp"

Write-Host "=== Pest Control CRM — GitHub Deploy ===" -ForegroundColor Cyan
Write-Host "Project: $projectRoot" -ForegroundColor Gray
Write-Host ""

# 1. Check git
if (-not (Get-Command git -ErrorAction SilentlyContinue)) {
    Write-Host "ERROR: Git is not installed." -ForegroundColor Red
    Write-Host "Install Git for Windows from: https://git-scm.com/download/win" -ForegroundColor Yellow
    Write-Host "Then re-run this script." -ForegroundColor Yellow
    exit 1
}

# 2. Enter project folder
Set-Location $projectRoot
Write-Host "Working in: $projectRoot" -ForegroundColor Gray

# 3. Init git
if (-not (Test-Path ".git")) {
    Write-Host "Initializing git repository..." -ForegroundColor Cyan
    git init
    git branch -M main
} else {
    Write-Host "Git repository already initialized." -ForegroundColor Gray
}

# 4. Add all files
Write-Host "Adding all project files..." -ForegroundColor Cyan
git add .

# 5. Commit
Write-Host "Committing..." -ForegroundColor Cyan
git commit -m "Initial release: Pest Control CRM with Firebase Auth + Firestore" 2>$null
if ($LASTEXITCODE -ne 0) {
    Write-Host "Nothing new to commit (already committed)." -ForegroundColor Gray
}

# 6. Ask for GitHub repo URL
Write-Host ""
Write-Host "STEP NEEDED FROM YOU:" -ForegroundColor Yellow
Write-Host "1. Create a NEW private repository on GitHub (do NOT initialize with README)." -ForegroundColor Yellow
Write-Host "   https://github.com/new"
Write-Host "2. Copy the repository URL (e.g. https://github.com/YOUR_USERNAME/pest-control-crm.git)"
Write-Host ""
$repoUrl = Read-Host "Paste your GitHub repository URL here (or press Enter to skip)"

if ($repoUrl) {
    Write-Host "Adding remote origin..." -ForegroundColor Cyan
    git remote remove origin 2>$null
    git remote add origin $repoUrl

    Write-Host "Pushing to GitHub..." -ForegroundColor Cyan
    git push -u origin main

    Write-Host ""
    Write-Host "Creating release tag v1.0..." -ForegroundColor Cyan
    git tag v1.0
    git push origin v1.0

    Write-Host ""
    Write-Host "=== SUCCESS! ===" -ForegroundColor Green
    Write-Host "Your code is now on GitHub with tag v1.0." -ForegroundColor Green
    Write-Host "GitHub Actions will automatically build the APK and create a Release." -ForegroundColor Green
    Write-Host ""
    Write-Host "NEXT: Go to your GitHub repo → Settings → Secrets and variables → Actions"
    Write-Host "Add these 5 secrets (see FINAL-STEPS.md for details):"
    Write-Host "  1. GOOGLE_SERVICES_JSON"
    Write-Host "  2. RELEASE_KEYSTORE_B64"
    Write-Host "  3. RELEASE_STORE_PASSWORD"
    Write-Host "  4. RELEASE_KEY_ALIAS"
    Write-Host "  5. RELEASE_KEY_PASSWORD"
} else {
    Write-Host "Skipped remote setup. Run this script again after creating the GitHub repo." -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Press any key to exit..."
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
