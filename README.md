# Internship Management & Task Tracking System

A comprehensive web application for managing internships, tracking tasks, and monitoring intern progress. Built with Spring Boot, MongoDB, React, and Tailwind CSS.

## Tech Stack

### Backend
- **Java 21** - Programming language
- **Spring Boot 3.2.0** - Application framework
- **Spring Security** - Security framework
- **JWT** - Token-based authentication
- **Spring Data MongoDB** - MongoDB integration
- **MongoDB** - NoSQL database
- **Swagger/OpenAPI** - API documentation

### Frontend
- **React 18** - UI framework
- **Vite** - Build tool
- **React Router** - Routing
- **Tailwind CSS** - Styling
- **Axios** - HTTP client
- **Lucide React** - Icons

## Prerequisites

- Java 21 or higher
- Maven 3.6+
- Node.js 18+ and npm
- MongoDB 4.4+

## Installation

### Backend Setup

1. **Navigate to the backend directory:**
   ```bash
   cd backend
   ```

2. **Build the project:**
   ```bash
   mvn clean install
   ```

3. **Configure MongoDB:**
   - Ensure MongoDB is running on `localhost:27017`
   - The database name is `internship_management`
   - Update `src/main/resources/application.properties` if needed

4. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

   The backend will start on `http://localhost:8081`

### Frontend Setup

1. **Navigate to the frontend directory:**
   ```bash
   cd frontend
   ```

2. **Install dependencies:**
   ```bash
   npm install
   ```

3. **Run the development server:**
   ```bash
   npm run dev
   ```

   The frontend will start on `http://localhost:5173`

## API Documentation

Once the backend is running, access the Swagger UI at:
```
http://localhost:8081/swagger-ui.html
```

API endpoints are documented with:
- Request/Response schemas
- Authentication requirements
- Example requests

## Default Users

The system automatically creates these default accounts when the backend starts for the first time:

### Admin User
- **Email:** admin@gamage.com
- **Password:** admin123
- **Role:** ADMIN

### Intern User
- **Email:** intern@gamage.com
- **Password:** intern123
- **Role:** INTERN

To create these users, you can use the `/api/auth/register` endpoint:

```bash
# Create Admin
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Admin User",
    "email": "admin@gamage.com",
    "password": "admin123",
    "role": "ADMIN",
    "phone": "1234567890",
    "university": "N/A"
  }'

# Create Intern
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Intern User",
    "email": "intern@gamage.com",
    "password": "intern123",
    "role": "INTERN",
    "phone": "0987654321",
    "university": "SLIIT",
    "internId": "INT001"
  }'
```

## Features

### Admin Features
- **Dashboard:** Overview of interns, projects, tasks, and submissions
- **Intern Management:** Create, edit, activate/deactivate interns
- **Project Management:** Create projects and assign interns
- **Task Management:** Create tasks, assign to interns, set priorities and deadlines
- **Work Log Review:** Review daily work logs submitted by interns
- **Submission Review:** Review submissions, provide feedback, approve/reject

### Intern Features
- **Dashboard:** View assigned projects, tasks, and progress
- **Profile Management:** View and update personal information
- **Task Management:** View assigned tasks, update progress, change status
- **Work Logs:** Submit daily work logs with hours and descriptions
- **Submissions:** Submit repository links, documents, and completion notes
- **Feedback:** View supervisor feedback on submissions

## Database Schema

### Users Collection
```javascript
{
  "_id": "string",
  "email": "string (unique)",
  "password": "string (BCrypt encrypted)",
  "fullName": "string",
  "role": "ADMIN | INTERN",
  "phone": "string",
  "university": "string",
  "internId": "string (unique, for interns)",
  "active": "boolean",
  "createdAt": "datetime",
  "updatedAt": "datetime"
}
```

### Projects Collection
```javascript
{
  "_id": "string",
  "name": "string",
  "description": "string",
  "assignedInternIds": ["string"],
  "createdBy": "string",
  "startDate": "datetime",
  "endDate": "datetime",
  "active": "boolean",
  "createdAt": "datetime",
  "updatedAt": "datetime"
}
```

### Tasks Collection
```javascript
{
  "_id": "string",
  "projectId": "string",
  "assignedInternId": "string",
  "title": "string",
  "description": "string",
  "status": "TODO | IN_PROGRESS | SUBMITTED | REVISION_REQUIRED | COMPLETED",
  "priority": "LOW | MEDIUM | HIGH | URGENT",
  "deadline": "datetime",
  "createdBy": "string",
  "createdAt": "datetime",
  "updatedAt": "datetime"
}
```

### Work Logs Collection
```javascript
{
  "_id": "string",
  "internId": "string",
  "taskId": "string",
  "date": "date",
  "description": "string",
  "hoursWorked": "number",
  "createdAt": "datetime",
  "updatedAt": "datetime"
}
```

### Submissions Collection
```javascript
{
  "_id": "string",
  "taskId": "string",
  "internId": "string",
  "repositoryLink": "string",
  "documentLink": "string",
  "completionNotes": "string",
  "status": "PENDING | APPROVED | REVISION_REQUIRED",
  "feedback": "string",
  "submittedAt": "datetime",
  "reviewedAt": "datetime",
  "createdAt": "datetime",
  "updatedAt": "datetime"
}
```

## Project Structure

```
internship-management-system/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/gamage/internship/
│   │   │   │   ├── config/          # Security and Swagger config
│   │   │   │   ├── controller/      # REST API controllers
│   │   │   │   ├── document/        # MongoDB document models
│   │   │   │   ├── dto/             # Data transfer objects
│   │   │   │   ├── model/           # Enums and constants
│   │   │   │   ├── repository/      # MongoDB repositories
│   │   │   │   ├── security/        # JWT and security components
│   │   │   │   ├── service/         # Business logic
│   │   │   │   └── InternshipManagementApplication.java
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   │   └── ui/                 # Reusable UI components
│   │   ├── context/                # React context (Auth)
│   │   ├── lib/                    # Utility functions
│   │   ├── pages/                  # Page components
│   │   ├── utils/                  # API utilities
│   │   ├── App.jsx
│   │   ├── main.jsx
│   │   └── index.css
│   ├── index.html
│   ├── package.json
│   ├── vite.config.js
│   ├── tailwind.config.js
│   └── postcss.config.js
└── README.md
```

## Running the Application

1. **Start MongoDB:**
   ```bash
   # On macOS with Homebrew
   brew services start mongodb-community
   
   # On Linux
   sudo systemctl start mongod
   
   # On Windows
   net start MongoDB
   ```

2. **Start the Backend:**
   ```bash
   cd backend
   mvn spring-boot:run
   ```

3. **Start the Frontend:**
   ```bash
   cd frontend
   npm run dev
   ```

4. **Access the Application:**
   - Frontend: http://localhost:5173
   - Backend API: http://localhost:8081
   - Swagger UI: http://localhost:8081/swagger-ui.html

## Security Notes

- Passwords are encrypted using BCrypt
- JWT tokens are used for authentication
- CORS is configured for the frontend URL
- Role-based access control is implemented
- **Important:** Change the JWT secret in `application.properties` for production

## Development

### Backend Development
- Use Maven for dependency management
- Follow Spring Boot conventions
- Use Swagger annotations for API documentation
- Implement proper error handling and validation

### Frontend Development
- Use Vite for fast development
- Follow React best practices
- Use Tailwind CSS for styling
- Implement proper error handling and loading states

## Testing

### Backend Testing
```bash
cd backend
mvn test
```

### Frontend Testing
```bash
cd frontend
npm run test
```

## Building for Production

### Backend
```bash
cd backend
mvn clean package
java -jar target/internship-management-1.0.0.jar
```

### Frontend
```bash
cd frontend
npm run build
```

The built frontend files will be in the `dist/` directory.

## Troubleshooting

### MongoDB Connection Issues
- Ensure MongoDB is running
- Check the connection string in `application.properties`
- Verify MongoDB is accessible on the configured port

### CORS Issues
- Update the allowed origins in `SecurityConfig.java`
- Ensure the frontend URL matches the CORS configuration

### JWT Token Issues
- Check the JWT secret in `application.properties`
- Verify token expiration time
- Ensure tokens are being sent in the Authorization header

## License

This project is created for Gamage Recruiters Internship Program.

## Support

For issues or questions, please contact the development team.
