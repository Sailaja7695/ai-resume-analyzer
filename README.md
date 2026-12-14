# AI Resume Analyzer

An AI-powered Resume Analyzer built using Java, Spring Boot, MySQL, and Google Gemini AI.

## Project Overview

This application helps users analyze their resumes by uploading PDF files. It extracts resume content and uses AI to provide feedback and suggestions for improvement.

## Technologies Used

- Java
- Spring Boot
- MySQL
- HTML, CSS, JavaScript
- Google Gemini API
- Apache PDFBox
- Maven

## Features

- Upload resumes in PDF format.
- Extract text from PDF files.
- Analyze resumes using Google Gemini AI.
- Generate resume scores.
- Identify key skills and strengths.
- Highlight weaknesses.
- Provide resume improvement suggestions.
- Match resumes with job descriptions.

## How to Run

1. Clone this repository:

   ```bash
   git clone https://github.com/Sailaja7695/ai-resume-analyzer.git
   ```

2. Open the project in Eclipse or another Java IDE.
3. Create a MySQL database named `ai_resume_analyzer`.
4. Configure these environment variables:

   ```text
   DB_USERNAME=your_mysql_username
   DB_PASSWORD=your_mysql_password
   GEMINI_API_KEY=your_gemini_api_key
   ```

5. Run the application:

   ```cmd
   mvnw.cmd spring-boot:run
   ```

6. Open `http://localhost:8083` in your browser.

## Future Enhancements

- User login and registration.
- Improved job description matching.
- Resume download functionality.
- Cloud deployment.

## Author

Penagaluri Sailaja

GitHub: [Sailaja7695](https://github.com/Sailaja7695)
