
# GitHub Contribution Guide

Each student must work on their own branch. Direct pushes to `main` are not allowed. All completed work must be submitted through a Pull Request (PR) for review.

## 1. Accept the Repository Invitation

1. Log in to your GitHub account.
2. Accept the collaboration invitation sent by the repository owner.
3. Verify that you can access the repository.

## 2. Generate a GitHub Fine-Grained Personal Access Token

A Fine-Grained Personal Access Token (PAT) is required to authenticate Git operations over HTTPS.

1. Open [GitHub Fine-Grained Personal Access Tokens](https://github.com/settings/personal-access-tokens).
2. Select **Fine-grained tokens**.
3. Click **Generate new token**.
4. Enter a descriptive token name, such as `Mobile-App-Development`.
5. Set an expiration date.
6. Under **Resource owner**, select `mtu-mobile-hub`.
7. Under **Repository access**, select **Only select repositories**.
8. Select `mobile-app-ui-development`.
9. Under **Repository permissions**, configure:
   - **Contents:** Read and write.
   - **Metadata:** Read-only (automatically selected).
10. Click **Generate token**.
11. Copy and securely save your token.

**Important:**
- Use your own GitHub account and token.
- Never share your token with anyone.
- Never upload your token to GitHub.
- When Git requests a password, enter your PAT instead of your GitHub account password.
- If the organization requires approval for fine-grained tokens, wait until the token is approved.

## 3. Clone the Main Repository

Open a terminal and execute:

```bash
git clone -b main https://github.com/mtu-mobile-hub/mobile-app-ui-development.git
cd mobile-app-ui-development
```

When prompted for credentials:

- **Username:** Your GitHub username.
- **Password:** Your Fine-Grained Personal Access Token.

## 4. Create Your Own Branch

Each student must create an individual branch. Replace `student1-name` with your name or preferred branch name.

```bash
git checkout -b student1-name
git branch
```

The `git branch` command displays your local branches. The asterisk (`*`) identifies your current branch.

## 5. Configure Git Identity

Configure your name and email for commit attribution.

```bash
git config user.name "YOUR_NAME"
git config user.email "YOUR_EMAIL"
```

## 6. Implement Your Assigned Tasks

Open the project in your preferred code editor and complete your assigned tasks.

Check your modified files:

```bash
git status
```

## 7. Commit Your Changes

Stage and commit your implementation:

```bash
git add .
git commit -m "Implement registration form validation"
```

Use a meaningful commit message describing your changes.

## 8. Push Your Branch to GitHub

Push your branch to the remote repository:

```bash
git push -u origin student1-name
```

Replace `student1-name` with your actual branch name.

## 9. Create a Pull Request

After pushing your branch:

1. Open the repository on GitHub.
2. Select **Compare & pull request**.
3. Set the base branch to `main`.
4. Set the compare branch to your student branch.
5. Provide a description of your implementation.
6. Click **Create pull request**.

The repository owner will review your changes before merging them into `main`.

---

## Git Workflow Summary

### Initial Contribution

```bash
git clone -b main https://github.com/mtu-mobile-hub/mobile-app-ui-development.git
cd mobile-app-ui-development
git checkout -b student1-name
git add .
git commit -m "Describe your implementation"
git push -u origin student1-name
```

### Subsequent Updates on the Same Branch

```bash
git add .
git commit -m "Describe your changes"
git push
```

### Synchronize Your Branch with the Latest Main Branch

```bash
git checkout main
git pull origin main
git checkout student1-name
git merge main
git push
```

create a Pull Request to submit your changes to `main`. Do not push directly to `main`.