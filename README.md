# 🛒 Ecommerce Microservice Backend

A comprehensive microservices application built with Spring Boot, Spring Cloud, Docker, and Kubernetes.

## 📋 Prerequisites
Before you begin, ensure you have the following installed on your local machine:
1.  **Java 17 JDK** (Crucial: Project runs on Java 17).
2.  **Docker Desktop** (Must be running).
3.  **Kubernetes (kubectl)** (Enabled in Docker Desktop).
4.  **MySQL Server 8.0+** (If running locally without containers).

---

## 🏗️ How to Build (CI/CD Pipeline)
This project uses a fully automated GitHub Actions pipeline.

### Step 1: Push Code
Any push to the `master` branch triggers the **Build & Test** pipeline.

```bash
git add .
git commit -m "Your commit message"
git push origin master
```

### Step 2: Trigger Release (Artifacts & Docker)
To build JARs and Docker Images, you must **tag** a release.

```bash
# Example: Create a new version
git tag v1.1.4
git push origin v1.1.4
```
*   **Result**: JARs are pushed to **GitHub Packages**.
*   **Result**: Docker Images are pushed to **GitHub Container Registry (ghcr.io)**.
*   **Result**: A GitHub Release is created with auto-generated notes.

---

## 🚀 How to Run (Deployment)

Because your Kubernetes cluster is running **locally** (on your laptop), the cloud pipeline cannot deploy directly. You must trigger the deployment manually.

### Step 1: Wait for Pipeline Success
Go to the **Actions** tab in your GitHub repository and ensure the `docker-build-push` job is **Green** ✅.

### Step 2: Run Deployment Command
Open your terminal in the project root folder and run:

```bash
kubectl apply -f k8s/ --validate=false
```

### Step 3: Verify Status
Check if your 11 microservices are up and running:

```bash
kubectl get pods
```

You should see all pods with status `Running` or `ContainerCreating`.

---

## 🛠️ Troubleshooting

### "409 Conflict" Error in Pipeline
*   **Cause**: You are trying to overwrite an existing version (e.g., `1.1.2` already exists).
*   **Fix**: Update the version in all `pom.xml` and `Dockerfile` files to a new number (e.g., `1.1.5`).
*   **Helper Script** (Run in PowerShell):
    ```powershell
    # Updates version 1.1.2 to 1.1.5 (Change numbers as needed)
    Get-ChildItem -Recurse -Filter "pom.xml" | ForEach-Object { (Get-Content $_.FullName).Replace('<version>1.1.2</version>', '<version>1.1.5</version>') | Set-Content $_.FullName -Encoding UTF8 }
    Get-ChildItem -Recurse -Filter "Dockerfile" | ForEach-Object { (Get-Content $_.FullName).Replace('ARG PROJECT_VERSION=1.1.2', 'ARG PROJECT_VERSION=1.1.5') | Set-Content $_.FullName -Encoding UTF8 }
    ```

### "ImagePullBackOff" in Kubernetes
*   **Cause**: Kubernetes cannot download the image from GitHub Container Registry.

---

## 📌 Assumptions & Architecture

The following architectural decisions and assumptions were made during the development of this pipeline:

### 1. Deployment Environment
*   **Assumption**: The target runtime is a **Local Kubernetes Cluster** (Docker Desktop or Minikube).
*   **Impact**: The CI/CD pipeline **skips** strict automated deployment. The developer must manually execute `kubectl apply` to bridge the gap between GitHub Cloud and Localhost.

### 2. Artifact Strategy
*   **Assumption**: GitHub is the single source of truth.
*   **Decision**: We migrated from Nexus/Artifactory to **GitHub Packages** (for JARs) and **GitHub Container Registry** (for Docker Images).
*   **Benefit**: This eliminates "Rate Limit" errors from Docker Hub and simplifies authentication/permissions.

### 3. Java Runtime
*   **Assumption**: The host and container runtime is strictly **Java 17**.
*   **Reason**: Spring Boot 2.7.x and Spring Cloud 2021.0.x require Java 17 for optimal compatibility. Older versions (Java 8/11) will fail to compile.

### 4. Database Compatibility
*   **Assumption**: The backing database is MySQL 8.0 or newer.
*   **Adjustment**: Flyway migrations are configured with `ignore-unsupported-database` to allow operation on newer MySQL versions (like 8.4 LTS) without strict version checking failures.
