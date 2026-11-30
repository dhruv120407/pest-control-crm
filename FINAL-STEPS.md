# 📋 Final Steps — What YOU Need to Do

Your Android project is complete at:

```
C:\Users\Administrator\Documents\Default Project\PestControlApp
```

The real `google-services.json` from your Downloads folder has already been copied into `app/google-services.json`. A GitHub Actions workflow is ready to build your release APK automatically.

You need to complete these **5 manual steps** (I cannot do them for you because they require your GitHub account and local machine):

---

## Step 1: Install Git for Windows

Download and install: https://git-scm.com/download/win

During install, keep all defaults. After installing, **restart PowerShell**.

---

## Step 2: Create a GitHub Repository

1. Go to https://github.com/new
2. **Repository name:** `pest-control-crm` (or any name you like)
3. **Set to Private** (recommended — contains your Firebase config)
4. **DO NOT** check "Add a README file"
5. **DO NOT** check "Add .gitignore"
6. Click **Create repository**
7. Copy the repository URL (looks like `https://github.com/YOUR_USERNAME/pest-control-crm.git`)

---

## Step 3: Push Code to GitHub

Run the deploy script I created:

1. Open **PowerShell**
2. Run:
   ```powershell
   Set-ExecutionPolicy Bypass -Scope Process -Force
   C:\Users\Administrator\Documents\Default Project\PestControlApp\DEPLOY-TO-GITHUB.ps1
   ```
3. When prompted, paste your GitHub repository URL
4. The script will init git, commit, push, and create tag `v1.0`

> Creating the tag triggers GitHub Actions to build your APK automatically.

---

## Step 4: Create a Signing Keystore (one-time)

The APK must be signed to install on Android. Run this in PowerShell:

```powershell
keytool -genkey -v -keystore release-keystore.jks -keyalg RSA -keysize 2048 -validity 10000 -alias pestcontrol
```

It will ask you for:
- Keystore password (remember it!)
- Key password (remember it!)
- First/last name, etc. (can enter anything)

When done, you'll have `release-keystore.jks` in your current folder.

**Encode it for GitHub secrets** (run this, then copy the output):
```powershell
[Convert]::ToBase64String((Get-Content -Path "release-keystore.jks" -Encoding Byte))
```

Save the base64 string somewhere safe — you'll paste it into GitHub in Step 5.

---

## Step 5: Add GitHub Secrets (required for APK build)

In your GitHub repository, go to:

**Settings → Secrets and variables → Actions → New repository secret**

Add these **5 secrets**:

| Secret Name | Value |
|-------------|-------|
| `GOOGLE_SERVICES_JSON` | Paste the **entire contents** of `app/google-services.json` |
| `RELEASE_KEYSTORE_B64` | Paste the base64 string from Step 4 |
| `RELEASE_STORE_PASSWORD` | Your keystore password from Step 4 |
| `RELEASE_KEY_ALIAS` | `pestcontrol` |
| `RELEASE_KEY_PASSWORD` | Your key password from Step 4 |

---

## Step 6: Get Your APK

1. Go to your GitHub repository → **Actions** tab
2. Wait for the "Build Release APK" workflow to finish (green checkmark)
3. Go to **Releases** on the right side of your repo page
4. You'll see release `v1.0` with `app-release.apk` attached
5. Download the APK and install it on any Android device
   - On the device, allow "Install from unknown apps" for your browser/file manager

---

## Project Summary

- **App:** Pest Control CRM
- **Package:** `com.example.pestcontrolapp`
- **Auth:** Firebase Authentication (email/password)
- **Database:** Firebase Firestore (`customers` collection, offline persistence)
- **Min SDK:** 21 | **Target SDK:** 34
- **Signed APK:** Built automatically by GitHub Actions on every `v*` tag

If the GitHub Actions build fails, check the **Actions** tab for error logs and paste them here — I'll fix the workflow for you.
