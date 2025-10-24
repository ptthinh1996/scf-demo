# Spring Cloud Function - Azure Functions Demo

This project demonstrates how to implement CRUD operations using Spring Cloud Functions deployed as Azure Functions. The application can run locally without an Azure account using the Azure Functions Core Tools.

## Project Structure

```
scf-demo/
├── src/main/java/com/example/scf/
│   ├── DemoApplication.java          # Spring Boot application
│   ├── domain/
│   │   └── User.java                 # User entity
│   ├── dto/
│   │   └── UserDto.java              # User DTO
│   ├── repository/
│   │   └── UserRepository.java       # JPA repository
│   ├── service/
│   │   └── UserService.java          # Business logic
│   ├── function/
│   │   └── UserFunctions.java        # Spring Cloud Function beans
│   ├── handler/                      # Azure Functions HTTP handlers
│   │   ├── CreateUserHandler.java
│   │   ├── GetUserByIdHandler.java
│   │   ├── UpdateUserHandler.java
│   │   ├── DeleteUserHandler.java
│   │   └── ListUsersHandler.java
│   └── exception/
│       ├── NotFoundException.java
│       └── GlobalExceptionHandler.java
├── host.json                         # Azure Functions host configuration
├── local.settings.json               # Local development settings
└── pom.xml                           # Maven configuration
```

## Prerequisites

1. **Java 17** or higher
2. **Maven 3.6+**
3. **MySQL 8.0+** (running locally)
4. **Azure Functions Core Tools v4** (for local testing)

### Installing Azure Functions Core Tools

**macOS (using Homebrew):**
```bash
brew tap azure/functions
brew install azure-functions-core-tools@4
```

**Windows (using npm):**
```bash
npm install -g azure-functions-core-tools@4 --unsafe-perm true
```

**Linux:**
```bash
wget -q https://packages.microsoft.com/config/ubuntu/20.04/packages-microsoft-prod.deb
sudo dpkg -i packages-microsoft-prod.deb
sudo apt-get update
sudo apt-get install azure-functions-core-tools-4
```

## Database Setup

1. **Start MySQL** (if not already running):
   ```bash
   mysql.server start  # macOS
   # or
   sudo systemctl start mysql  # Linux
   ```

2. **Create the database**:
   ```bash
   mysql -u root -p
   ```

   Then run:
   ```sql
   CREATE DATABASE spring_cloud_function_demo;
   EXIT;
   ```

3. **Update credentials** (if needed) in `local.settings.json`:
   ```json
   {
     "Values": {
       "SPRING_DATASOURCE_USERNAME": "your_username",
       "SPRING_DATASOURCE_PASSWORD": "your_password"
     }
   }
   ```

## Running Locally

### Option 1: Run as Azure Functions (Recommended for testing Azure deployment)

1. **Build the project**:
   ```bash
   mvn clean package
   ```

2. **Run Azure Functions locally**:
   ```bash
   mvn azure-functions:run
   ```

   The functions will be available at `http://localhost:7071/api/`

### Option 2: Run as Spring Boot Application

```bash
mvn spring-boot:run
```

The application will be available at `http://localhost:8080/`

## API Endpoints

When running with `mvn azure-functions:run`, all endpoints are prefixed with `/api`:

### Create User
```bash
POST http://localhost:7071/api/users
Content-Type: application/json

{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "password123"
}
```

### Get User by ID
```bash
GET http://localhost:7071/api/users/{id}
```

### Update User
```bash
PUT http://localhost:7071/api/users/{id}
Content-Type: application/json

{
  "username": "john_updated",
  "email": "john.updated@example.com",
  "password": "newpassword123"
}
```

### Delete User
```bash
DELETE http://localhost:7071/api/users/{id}
```

### List All Users
```bash
GET http://localhost:7071/api/users
```

## Testing with cURL

### Create a user:
```bash
curl -X POST http://localhost:7071/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "alice",
    "email": "alice@example.com",
    "password": "secret123"
  }'
```

### Get all users:
```bash
curl http://localhost:7071/api/users
```

### Get user by ID:
```bash
curl http://localhost:7071/api/users/1
```

### Update user:
```bash
curl -X PUT http://localhost:7071/api/users/1 \
  -H "Content-Type: application/json" \
  -d '{
    "username": "alice_updated",
    "email": "alice.new@example.com",
    "password": "newsecret456"
  }'
```

### Delete user:
```bash
curl -X DELETE http://localhost:7071/api/users/1
```

## Architecture

### Spring Cloud Functions

The application defines Spring Cloud Function beans in `UserFunctions.java`:
- `createUser` - Function<UserDto, UserDto>
- `getUserById` - Function<UserDto, UserDto>
- `updateUser` - Function<UserDto, UserDto>
- `deleteUser` - Consumer<UserDto>
- `listUsers` - Function<String, List<UserDto>>

### Azure Functions Handlers

Each Azure Function handler extends `FunctionInvoker` and maps HTTP requests to Spring Cloud Function beans:
- `CreateUserHandler` → `createUser` function
- `GetUserByIdHandler` → `getUserById` function
- `UpdateUserHandler` → `updateUser` function
- `DeleteUserHandler` → `deleteUser` function
- `ListUsersHandler` → `listUsers` function

## Troubleshooting

### Port Already in Use
If port 7071 is already in use, you can change it in `local.settings.json`:
```json
{
  "Host": {
    "LocalHttpPort": 8080
  }
}
```

### Database Connection Issues
- Ensure MySQL is running: `mysql.server status`
- Verify credentials in `local.settings.json`
- Check if the database exists: `SHOW DATABASES;`

### Azure Functions Core Tools Not Found
Make sure Azure Functions Core Tools is installed and in your PATH:
```bash
func --version
```

### Build Errors
Clean and rebuild:
```bash
mvn clean install -U
```

## Deployment to Azure (Optional)

When you're ready to deploy to Azure:

1. **Login to Azure**:
   ```bash
   az login
   ```

2. **Deploy**:
   ```bash
   mvn azure-functions:deploy
   ```

3. **Configure Application Settings** in Azure Portal:
    - `SPRING_DATASOURCE_URL` - Your Azure MySQL connection string
    - `SPRING_DATASOURCE_USERNAME` - Database username
    - `SPRING_DATASOURCE_PASSWORD` - Database password

## Technologies Used

- **Spring Boot 3.2.6**
- **Spring Cloud Function 4.1.1**
- **Azure Functions Java Library 3.1.0**
- **Spring Data JPA**
- **MySQL Connector**
- **Jakarta Validation**

## License

This project is for demonstration purposes.
