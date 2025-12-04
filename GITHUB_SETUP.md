# GitHub Setup Guide

## Step-by-Step Instructions to Upload to GitHub

### Prerequisites
- Git installed (already installed ✓)
- GitHub account: https://github.com/shyamgupta12

### Steps

#### 1. Initialize Git Repository (Already Done)
```powershell
git init
```

#### 2. Add All Files
```powershell
git add .
```

#### 3. Create Initial Commit
```powershell
git commit -m "Initial commit: API Monitoring & Observability Platform"
```

#### 4. Create Repository on GitHub

**Option A: Using GitHub Website**
1. Go to https://github.com/new
2. Repository name: `api-monitoring-platform` (or any name you prefer)
3. Description: "Full-stack API Monitoring & Observability Platform with Spring Boot, Next.js, and MongoDB"
4. Choose **Public** or **Private**
5. **DO NOT** initialize with README, .gitignore, or license (we already have these)
6. Click **Create repository**

**Option B: Using GitHub CLI** (if installed)
```powershell
gh repo create api-monitoring-platform --public --description "Full-stack API Monitoring & Observability Platform"
```

#### 5. Add Remote and Push
```powershell
# Add your GitHub repository as remote
git remote add origin https://github.com/shyamgupta12/api-monitoring-platform.git

# Rename branch to main (if needed)
git branch -M main

# Push to GitHub
git push -u origin main
```

### Complete Command Sequence

```powershell
# 1. Navigate to project directory
cd "C:\Users\HP\Desktop\API Monitoring Platform"

# 2. Initialize git (if not already done)
git init

# 3. Add all files
git add .

# 4. Commit
git commit -m "Initial commit: API Monitoring & Observability Platform - Complete implementation with Spring Boot, Next.js, dual MongoDB setup, JWT auth, rate limiting, and alerting engine"

# 5. Add remote (replace with your actual repo name)
git remote add origin https://github.com/shyamgupta12/api-monitoring-platform.git

# 6. Set branch to main
git branch -M main

# 7. Push to GitHub
git push -u origin main
```

### If You Get Authentication Errors

**Option 1: Use Personal Access Token**
1. Go to GitHub Settings → Developer settings → Personal access tokens → Tokens (classic)
2. Generate new token with `repo` scope
3. Use token as password when pushing

**Option 2: Use GitHub CLI**
```powershell
gh auth login
```

**Option 3: Use SSH (Recommended for future)**
```powershell
# Generate SSH key (if you don't have one)
ssh-keygen -t ed25519 -C "your_email@example.com"

# Add to GitHub: Settings → SSH and GPG keys → New SSH key
# Then use SSH URL:
git remote set-url origin git@github.com:shyamgupta12/api-monitoring-platform.git
```

### Repository Name Suggestions

- `api-monitoring-platform`
- `api-observability-platform`
- `monitoring-dashboard`
- `api-monitoring-system`

### What Gets Uploaded

✅ **Included:**
- All source code (Kotlin, TypeScript)
- Configuration files
- README and documentation
- Docker setup files
- Build files (build.gradle.kts, package.json)

❌ **Excluded (via .gitignore):**
- Build artifacts (build/, .gradle/)
- Node modules (node_modules/)
- IDE files (.idea/, .vscode/)
- Environment files (.env)
- Logs (*.log)
- Compiled classes

### After Uploading

1. **Add Topics/Tags** on GitHub:
   - `spring-boot`
   - `kotlin`
   - `nextjs`
   - `mongodb`
   - `api-monitoring`
   - `observability`
   - `microservices`

2. **Update README** if needed with:
   - Live demo link (if deployed)
   - Screenshots
   - Architecture diagrams

3. **Add License** (if open source):
   - MIT License recommended
   - Go to repository → Add file → Create new file → `LICENSE`

### Troubleshooting

**"Repository not found"**
- Check repository name matches exactly
- Verify you have access to the repository

**"Authentication failed"**
- Use Personal Access Token instead of password
- Or set up SSH keys

**"Large file"**
- If files are too large, GitHub may reject
- Check file sizes: `git ls-files | ForEach-Object { Get-Item $_ | Select-Object Name, Length }`

