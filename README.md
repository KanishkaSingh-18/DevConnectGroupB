# DevConnect

DevConnect is a Spring Boot REST API that helps developers create profiles and manage collaborative projects.

## Technologies Used

- Java 17
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Maven
- Hibernate

## Project Features

### Developer Module
- Create a developer profile.
- View all developers.
- View a developer by ID.
- Update a developer's complete profile using PUT.
- Partially update a developer's profile using PATCH.
- Search developers by skill.

### Project Module
- Create a project.
- View all projects.
- View a project by ID.
- View projects belonging to a developer.
- Update project details using PUT.
- Partially update project details using PATCH.

## Project Structure

- `controller` – Handles incoming API requests.
- `service` – Contains business logic.
- `repository` – Handles database operations.
- `model` – Contains JPA entity classes.
- `dto` – Contains request and response data transfer objects.

## Database Configuration

The project uses PostgreSQL.

Create a database named `devconnectB` and configure the database username and password in your local application configuration.

The application reads the database password through the `DB_PASSWORD` environment variable.

## Running the Project

1. Clone or download the repository.
2. Make sure Java 17 and PostgreSQL are installed.
3. Configure the database connection.
4. Open a terminal in the project directory.
5. Run:

```bash
./mvnw spring-boot:run
```

The application starts at:

`http://localhost:8080`

## API Endpoints

### Developers

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/v1/developers` | Get all developers |
| GET | `/api/v1/developers/{id}` | Get developer by ID |
| GET | `/api/v1/developers/search?skill={skill}` | Search by skill |
| POST | `/api/v1/developers` | Create developer |
| PUT | `/api/v1/developers/{id}` | Replace developer details |
| PATCH | `/api/v1/developers/{id}` | Partially update developer |

### Projects

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/v1/projects` | Get all projects |
| GET | `/api/v1/projects/{id}` | Get project by ID |
| GET | `/api/v1/projects/developer/{developerId}` | Get projects by developer |
| POST | `/api/v1/projects` | Create project |
| PUT | `/api/v1/projects/{id}` | Replace project details |
| PATCH | `/api/v1/projects/{id}` | Partially update project |

## Testing

The APIs were tested using Postman.

Tests included:
- Creating and retrieving developers and projects.
- Updating records using PUT and PATCH.
- Searching developers by skill.
- Retrieving projects by developer ID.
- Checking responses for unknown IDs.
- Checking duplicate developer details.
- Checking invalid project status and owner IDs.
- Verifying that data remains available after restarting the application.

## Postman Collection

The Postman collection contains requests for testing the Developer and Project APIs.

[Download or view the DevConnect Postman Collection](DevConnect.postman_collection.json)

It includes:
- Developer CRUD operations.
- Searching developers by skill.
- Project CRUD operations.
- Retrieving projects by developer ID.

To use the collection, import the JSON file into Postman and run the application locally.

## Notes

- Request and response DTOs are used to transfer data through the API.
- PostgreSQL stores the application data.
- The application uses Spring Data JPA for database operations.
