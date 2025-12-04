# Fix GitHub Authentication Error (403 Permission Denied)

## Problem
Git is using cached credentials for user `anmol-284` but you need to push as `Shyamgupta12`.

## Solution: Use Personal Access Token

### Step 1: Create Personal Access Token

1. Go to: **https://github.com/settings/tokens**
2. Click **"Generate new token"** → **"Generate new token (classic)"**
3. Fill in:
   - **Note**: `API Monitoring Platform`
   - **Expiration**: Choose your preference (90 days recommended)
   - **Select scopes**: Check **`repo`** (this gives full repository access)
4. Click **"Generate token"**
5. **IMPORTANT**: Copy the token immediately (you won't see it again!)
   - It will look like: `ghp_xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx`

### Step 2: Push Using Token

When you run `git push`, use:
- **Username**: `Shyamgupta12`
- **Password**: Paste your Personal Access Token (NOT your GitHub password)

```powershell
git push -u origin main
```

When prompted:
- Username: `Shyamgupta12`
- Password: `ghp_your_token_here`

### Alternative: Update Remote URL with Token

You can also embed the token in the URL (less secure but convenient):

```powershell
# Replace YOUR_TOKEN with your actual token
git remote set-url origin https://Shyamgupta12:YOUR_TOKEN@github.com/Shyamgupta12/API-Monitoring-Platform.git

# Then push (no credentials needed)
git push -u origin main
```

### Alternative: Use GitHub CLI (Recommended)

If you have GitHub CLI installed:

```powershell
# Login with your account
gh auth login

# Select: GitHub.com → HTTPS → Login with web browser
# This will open browser for authentication

# Then push normally
git push -u origin main
```

## What We Did

✅ Cleared cached credentials for `anmol-284`
✅ Repository URL is correct: `https://github.com/Shyamgupta12/API-Monitoring-Platform.git`

## Next Steps

1. Create Personal Access Token (see Step 1 above)
2. Run: `git push -u origin main`
3. Enter credentials when prompted

## Security Note

- **Never commit tokens to Git**
- Tokens are stored in Windows Credential Manager after first use
- You can revoke tokens anytime at: https://github.com/settings/tokens

