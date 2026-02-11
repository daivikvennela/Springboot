# Spring Boot Application

A Spring Boot application project.

## Prerequisites

- Java JDK 17 or higher
- Maven 3.6+ or Gradle 7.0+
- Your preferred IDE (IntelliJ IDEA, Eclipse, VS Code)

## Getting Started

### Installation

1. Clone the repository:
```bash
git clone <repository-url>
cd Springboot
```

2. Build the project:

**Using Maven:**
```bash
mvn clean install
```

**Using Gradle:**
```bash
./gradlew build
```

### Running the Application

**Using Maven:**
```bash
mvn spring-boot:run
```

**Using Gradle:**
```bash
./gradlew bootRun
```

Or run the main class directly from your IDE.

## Project Structure

```
Springboot/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── example/
│   │   │           └── application/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/
└── pom.xml (or build.gradle)
```

## Configuration

Application configuration can be found in `src/main/resources/application.properties` or `application.yml`.

## API Documentation

API documentation will be available at:
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Actuator: `http://localhost:8080/actuator`

## Testing

Run tests using:

**Maven:**
```bash
mvn test
```

**Gradle:**
```bash
./gradlew test
```

## Building for Production

**Maven:**
```bash
mvn clean package
```

**Gradle:**
```bash
./gradlew clean build
```

The executable JAR will be created in the `target/` (Maven) or `build/libs/` (Gradle) directory.

## Docker

### Prerequisites
- Docker installed and running
- Docker Compose (optional, for easier management)

### Building the Docker Image

```bash
docker build -t springboot-user-api:latest .
```

### Running with Docker

**Using Docker directly:**
```bash
docker run -p 8080:8080 springboot-user-api:latest
```

**Using Docker Compose:**
```bash
docker-compose up
```

To run in detached mode:
```bash
docker-compose up -d
```

To stop the container:
```bash
docker-compose down
```

### Accessing the Application

Once the container is running, access the API at:
- Root endpoint: `http://localhost:8080/`
- User endpoints: `http://localhost:8080/api/users/{id}`

### Docker Image Features

- Multi-stage build for optimized image size
- Runs as non-root user for security
- Health check included
- Based on Alpine Linux for minimal footprint

## Azure Deployment

This application includes a GitHub Actions workflow for automated deployment to Azure App Service.

### Prerequisites

1. **Azure Account** with an active subscription
2. **Azure CLI** installed and configured
3. **Azure Resources** created:
   - Azure App Service (Linux container)
   - Azure Container Registry (ACR)
   - Resource Group

### Azure Setup

1. **Create Azure Resources:**

```bash
# Login to Azure
az login

# Set variables
RESOURCE_GROUP="springboot-rg"
LOCATION="eastus"
APP_NAME="springboot-user-api"
ACR_NAME="springbootacr$(openssl rand -hex 3)"

# Create resource group
az group create --name $RESOURCE_GROUP --location $LOCATION

# Create Azure Container Registry
az acr create --resource-group $RESOURCE_GROUP --name $ACR_NAME --sku Basic --admin-enabled true

# Create App Service Plan
az appservice plan create --name springboot-plan --resource-group $RESOURCE_GROUP --is-linux --sku B1

# Create Web App with container support
az webapp create --resource-group $RESOURCE_GROUP --plan springboot-plan --name $APP_NAME --deployment-container-image-name nginx

# Configure Web App to use ACR
az webapp config container set --name $APP_NAME --resource-group $RESOURCE_GROUP \
  --docker-custom-image-name $ACR_NAME.azurecr.io/springboot-user-api:latest \
  --docker-registry-server-url https://$ACR_NAME.azurecr.io \
  --docker-registry-server-user $(az acr credential show --name $ACR_NAME --query username -o tsv) \
  --docker-registry-server-password $(az acr credential show --name $ACR_NAME --query passwords[0].value -o tsv)
```

2. **Create Service Principal:**

```bash
# Get subscription ID
SUBSCRIPTION_ID=$(az account show --query id -o tsv)
TENANT_ID=$(az account show --query tenantId -o tsv)

# Create service principal
az ad sp create-for-rbac --name "github-actions-sp" \
  --role contributor \
  --scopes /subscriptions/$SUBSCRIPTION_ID/resourceGroups/$RESOURCE_GROUP \
  --sdk-auth
```

This will output JSON with `clientId`, `clientSecret`, `subscriptionId`, and `tenantId`.

### GitHub Secrets Configuration

Add the following secrets to your GitHub repository (Settings → Secrets and variables → Actions):

- `AZURE_WEBAPP_NAME` - Your Azure App Service name (e.g., `springboot-user-api`)
- `AZURE_RESOURCE_GROUP` - Your resource group name (e.g., `springboot-rg`)
- `AZURE_REGISTRY_NAME` - Your Azure Container Registry name (e.g., `springbootacr123`)
- `AZURE_CLIENT_ID` - Service Principal client ID
- `AZURE_CLIENT_SECRET` - Service Principal client secret
- `AZURE_TENANT_ID` - Azure tenant ID
- `AZURE_SUBSCRIPTION_ID` - Azure subscription ID

### Deployment Workflow

The GitHub Actions workflow (`.github/workflows/azure-deploy.yml`) automatically:

1. Triggers on push to `main` branch
2. Builds Docker image using the Dockerfile
3. Pushes image to Azure Container Registry
4. Deploys to Azure App Service

### Manual Deployment Trigger

You can also trigger the workflow manually:
- Go to Actions tab in GitHub
- Select "Deploy to Azure App Service" workflow
- Click "Run workflow"

### Accessing the Deployed Application

Once deployed, your application will be available at:
- `https://<your-app-name>.azurewebsites.net/`
- `https://<your-app-name>.azurewebsites.net/api/users/{id}`

### Troubleshooting

- **Check deployment logs:** GitHub Actions → Workflow runs
- **Check Azure logs:** Azure Portal → App Service → Log stream
- **Verify ACR access:** Ensure service principal has `AcrPush` role on ACR
- **Verify App Service configuration:** Ensure container settings are correct

## Technologies Used

- Spring Boot
- Spring Framework
- [Add other dependencies as needed]

## Contributing

1. Create a feature branch
2. Make your changes
3. Submit a pull request

## License

[Specify your license here]

## Author

[Your name]
