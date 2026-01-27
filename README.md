# Ecommerce Microservice Backend

## 🚀 Pipeline Integration Guide

To make your CI/CD pipeline live, go to your **GitHub Repository -> Settings -> Secrets and variables -> Actions** and create the following **New repository secrets**. 

**DO NOT** commit the actual values to your repository files. Paste them only into the GitHub UI.

| Secret Name | Source of Value |
| :--- | :--- |
| **DOCKER_USERNAME** | Your Docker Hub Username |
| **DOCKER_PASSWORD** | Your Docker Hub Personal Access Token |
| **SONAR_HOST_URL** | `https://sonarcloud.io` |
| **SONAR_TOKEN** | Your SonarCloud Token |
| **NEXUS_RELEASE_URL** | Your Nexus maven-releases URL |
| **NEXUS_SNAPSHOT_URL** | Your Nexus maven-snapshots URL |
| **NEXUS_USERNAME** | Your Nexus Username |
| **NEXUS_PASSWORD** | Your Nexus Password |
| **KUBE_CONFIG** | The content of your `%USERPROFILE%\.kube\config` file |

## ✅ Step-by-Step Activation
1.  **Add Secrets**: Copy the values you have into the GitHub Secrets UI using the names above.
2.  **Trigger Pipeline**:
    ```bash
    git add .
    git commit -m "feat: complete pipeline setup"
    git push origin master
    ```

Once you push, watch the **Actions** tab in GitHub to see the whole lifecycle run automatically!
