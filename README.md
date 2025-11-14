# AI Resume Scoring System

A Spring Boot application that uploads PDF resumes, extracts text, and calculates scores based on skills, experience, and education using rule-based analysis.

## Features

- **PDF Upload & Processing**: Upload PDF resumes with validation
- **Text Extraction**: Extract text from PDF files using Apache PDFBox
- **Rule-Based Scoring**: Calculate scores for:
  - Skills (40% weight)
  - Experience (40% weight)
  - Education (20% weight)
- **RESTful APIs**: Clean JSON responses for all operations
- **Swagger Documentation**: Interactive API documentation
- **Global Exception Handling**: Comprehensive error handling
- **MySQL Integration**: Persistent storage of resumes and scores

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Maven**
- **MySQL**
- **Apache PDFBox 3.0.0** (for PDF text extraction)
- **Lombok** (for reducing boilerplate code)
- **Spring Data JPA** (for database operations)
- **Swagger/OpenAPI** (for API documentation)

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+ (or compatible database)
- IDE (IntelliJ IDEA, Eclipse, or VS Code)

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/
│   │       └── resumescorer/
│   │           ├── ResumeScoringApplication.java
│   │           ├── config/
│   │           │   └── SwaggerConfig.java
│   │           ├── controller/
│   │           │   └── ResumeController.java
│   │           ├── exception/
│   │           │   └── GlobalExceptionHandler.java
│   │           ├── model/
│   │           │   ├── ApiResponse.java
│   │           │   ├── Resume.java
│   │           │   └── ResumeScore.java
│   │           ├── repository/
│   │           │   ├── ResumeRepository.java
│   │           │   └── ResumeScoreRepository.java
│   │           └── service/
│   │               ├── ResumeService.java
│   │               └── ResumeScoringService.java
│   └── resources/
│       └── application.properties
└── pom.xml
```

## Setup Instructions

### 1. Database Setup

Create a MySQL database:

```sql
CREATE DATABASE resume_scorer_db;
```

Or the application will create it automatically if your MySQL user has the necessary permissions (as configured in `application.properties`).

### 2. Configure Database Connection

Edit `src/main/resources/application.properties` and update the following properties:

```properties
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password
```

### 3. Build the Project

```bash
mvn clean install
```

### 4. Run the Application

```bash
mvn spring-boot:run
```

Or run the main class `ResumeScoringApplication` from your IDE.

The application will start on `http://localhost:8080`

## API Endpoints

### 1. Upload Resume
- **URL**: `POST /api/resumes/upload`
- **Content-Type**: `multipart/form-data`
- **Parameter**: `file` (PDF file)
- **Response**: Resume object with calculated scores

**Example using cURL:**
```bash
curl -X POST http://localhost:8080/api/resumes/upload \
  -F "file=@/path/to/your/resume.pdf"
```

**Example Response:**
```json
{
  "success": true,
  "message": "Resume uploaded and scored successfully",
  "data": {
    "id": 1,
    "fileName": "uuid-generated-name.pdf",
    "originalFileName": "resume.pdf",
    "extractedText": "Full text from PDF...",
    "filePath": "uploads/resumes/uuid-generated-name.pdf",
    "fileSize": 123456,
    "contentType": "application/pdf",
    "resumeScore": {
      "id": 1,
      "skillsScore": 75.5,
      "experienceScore": 82.0,
      "educationScore": 90.0,
      "overallScore": 80.2,
      "skillsAnalysis": "Found 12 technical skill(s): java, spring, mysql...",
      "experienceAnalysis": "Detected 5 year(s) of experience. Strong work experience demonstrated.",
      "educationAnalysis": "Master's degree detected. Strong educational background."
    },
    "uploadedAt": "2024-01-15T10:30:00"
  },
  "timestamp": "2024-01-15T10:30:00"
}
```

### 2. Get All Resumes
- **URL**: `GET /api/resumes`
- **Response**: List of all resumes

**Example using cURL:**
```bash
curl http://localhost:8080/api/resumes
```

### 3. Get Resume by ID
- **URL**: `GET /api/resumes/{id}`
- **Response**: Resume object with scores

**Example using cURL:**
```bash
curl http://localhost:8080/api/resumes/1
```

## Swagger UI

Access the interactive API documentation at:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api-docs

## Scoring Algorithm

The system uses a rule-based scoring approach:

### Skills Score (40% weight)
- Detects technical skills from a predefined list
- Scores based on the number of matched skills
- 0-5 skills: 0-50 points
- 6-10 skills: 50-75 points
- 11+ skills: 75-100 points

### Experience Score (40% weight)
- Extracts years of experience from text
- Analyzes employment history dates
- Checks for job-related keywords
- Maximum 100 points

### Education Score (20% weight)
- Detects education keywords and degree levels
- PhD/Doctorate: +40 points
- Master's: +30 points
- Bachelor's: +20 points
- GPA mention: +10 points
- Maximum 100 points

### Overall Score
- Weighted average: `(Skills × 0.4) + (Experience × 0.4) + (Education × 0.2)`

## File Storage

Uploaded PDF files are stored in the `uploads/resumes/` directory (configurable in `application.properties`).

## Error Handling

The application includes global exception handling for:
- File validation errors
- Resource not found errors
- File size limit exceeded
- Generic exceptions

All errors return a consistent `ApiResponse` format with error messages.

## Development

### Running Tests
```bash
mvn test
```

### Building JAR
```bash
mvn clean package
```

The JAR file will be created in `target/ai-resume-scoring-system-1.0.0.jar`

### Running JAR
```bash
java -jar target/ai-resume-scoring-system-1.0.0.jar
```

## Configuration

Key configuration properties in `application.properties`:

- `server.port`: Server port (default: 8080)
- `spring.datasource.*`: Database connection settings
- `spring.servlet.multipart.max-file-size`: Maximum file size (default: 10MB)
- `app.upload-dir`: Directory for storing uploaded files

## License

This project is licensed under the Apache License 2.0.

## Support

For issues or questions, please contact the development team.

