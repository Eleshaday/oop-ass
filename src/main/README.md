# Bookstore - Java Spring Boot Application

An online bookstore application built with Java Spring Boot, Thymeleaf, and PostgreSQL.

## Technologies

This project is built with:

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Security** - Authentication and authorization
- **Spring Data JPA / Hibernate** - Database access
- **Thymeleaf** - Server-side templating
- **PostgreSQL** - Database
- **Maven** - Build tool
- **Bootstrap 5** - UI framework

## Architecture

The application follows a layered architecture:

- **Entity Layer**: JPA entities mapping to database tables
- **Repository Layer**: Spring Data JPA repositories for data access
- **Service Layer**: Business logic and transaction management
- **Controller Layer**: Spring MVC controllers handling HTTP requests
- **View Layer**: Thymeleaf templates for server-side rendering

## Database Schema

The application uses PostgreSQL with the following main tables:

- `profiles` - User profiles
- `addresses` - User shipping addresses
- `categories` - Book categories
- `books` - Book catalog
- `orders` - Customer orders
- `order_items` - Order line items
- `reviews` - Book reviews
- `user_roles` - User role assignments

Database migrations are located in `supabase/migrations/`.

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- PostgreSQL 12+ (or access to a Supabase PostgreSQL database)
- IDE (IntelliJ IDEA, Eclipse, or VS Code)

### Installation

1. Clone the repository:
```sh
git clone <YOUR_GIT_URL>
cd bookstore
```

2. Configure database connection in `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/postgres
    username: your_username
    password: your_password
```

3. Run database migrations:
   - If using Supabase, migrations are in `supabase/migrations/`
   - Run them in order using your database client or Supabase CLI

4. Build the project:
```sh
mvn clean install
```

5. Run the application:
```sh
mvn spring-boot:run
```

The application will be available at `http://localhost:8080`

## Available Scripts

- `mvn clean install` - Build the project
- `mvn spring-boot:run` - Run the application
- `mvn test` - Run tests
- `mvn package` - Create JAR file

## Project Structure

```
src/
├── main/
│   ├── java/com/bookstore/
│   │   ├── entity/          # JPA entities
│   │   ├── repository/      # Data repositories
│   │   ├── service/         # Business logic
│   │   ├── controller/      # MVC controllers
│   │   ├── dto/             # Data transfer objects
│   │   ├── security/        # Security configuration
│   │   ├── config/          # Spring configuration
│   │   └── exception/       # Exception handlers
│   └── resources/
│       ├── templates/        # Thymeleaf templates
│       ├── static/           # Static resources (CSS, JS, images)
│       └── application.yml   # Application configuration
└── test/                     # Test files
```

## Features

- User authentication and authorization
- Book browsing and search
- Shopping cart (session-based)
- Order management
- Book reviews and ratings
- Admin panel for managing books, orders, and categories
- Role-based access control (Admin/User)

## Authentication

The application uses Spring Security for authentication. Currently, it integrates with the `profiles` table. 

**Note**: For production use, you should:
1. Integrate with Supabase Auth for user management, OR
2. Implement a proper User entity with password storage in the `auth.users` table

The current implementation is a simplified version that may need adjustments based on your authentication requirements.

## Deployment

### Build JAR
```sh
mvn clean package
```

The JAR file will be created in `target/bookstore-1.0.0.jar`

### Run JAR
```sh
java -jar target/bookstore-1.0.0.jar
```

### Environment Variables

Set these environment variables for production:
- `SPRING_DATASOURCE_URL` - Database connection URL
- `SPRING_DATASOURCE_USERNAME` - Database username
- `SPRING_DATASOURCE_PASSWORD` - Database password

## Migration from TypeScript/React

This application was migrated from a TypeScript/React application. The original React code has been converted to:

- React Components → Thymeleaf Templates
- React Hooks → Spring Services
- React Router → Spring MVC Controllers
- Supabase Client → Spring Data JPA Repositories
- React Context → Spring Session Management

## License

Private project

## Notes

- The database schema remains unchanged from the original Supabase setup
- PostgreSQL functions and triggers are preserved
- All business logic has been converted to Java
- The UI uses Bootstrap 5 instead of Tailwind CSS for easier server-side rendering
