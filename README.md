# HR Resume Screener

A Java-based resume screening application that evaluates candidates against job requirements, calculates skill-based scores, ranks candidates, and generates AI-assisted evaluation explanations using the Gemini API.

## Project Overview

The HR Resume Screener helps HR professionals shortlist candidates by comparing their resumes with the mandatory and optional skills specified in a job description.

The application uses Java for resume processing and scoring, Google Gemini for generating candidate evaluation explanations, SQLite for storing screening results, and CSV for exporting reports.

## Features

- **Resume Processing:** Reads multiple `.txt` resumes from a specified folder.
- **Job Description Analysis:** Extracts mandatory and optional skills from a job description.
- **Skill Matching:** Identifies matched and missing mandatory skills and matched optional skills.
- **Candidate Scoring:** Calculates a score between 1 and 10 based on skill matching.
- **Candidate Ranking:** Sorts candidates according to their final scores.
- **AI Integration:** Uses the Gemini API to generate explanations for candidate evaluations.
- **Fallback Handling:** Generates rule-based explanations if the Gemini API is unavailable.
- **Database Storage:** Stores screening results in a local SQLite database using JDBC.
- **CSV Export:** Exports candidate rankings and evaluation details into a CSV report.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java | Core application and scoring logic |
| Object-Oriented Programming | Application structure and code organization |
| Google Gemini API | AI-generated candidate explanations |
| SQLite | Local database storage |
| JDBC | Java database connectivity |
| CSV | Screening report export |
| Git and GitHub | Version control and project hosting |
| VS Code | Development environment |

## Project Structure

```text
HR-Resume-Screener/
│
├── src/
│   ├── app/
│   │   ├── Main.java
│   │   └── ResumeScreenerApp.java
│   │
│   ├── model/
│   │   ├── Resume.java
│   │   └── CandidateScore.java
│   │
│   ├── service/
│   │   ├── ScoringStrategy.java
│   │   ├── KeywordScorer.java
│   │   └── GeminiExplanationService.java
│   │
│   ├── database/
│   │   └── DatabaseManager.java
│   │
│   └── util/
│       ├── ResumeValidator.java
│       └── CsvReportWriter.java
│
├── input/
│   └── job_description.txt
│
├── resumes/
│   └── Sample resume text files
│
├── output/
│   └── screening_results.csv
│
├── data/
│   └── resume_screener.db
│
├── lib/
│   └── sqlite-jdbc-3.54.1.0.jar
│
├── bin/
├── README.md
└── .gitignore
```

## How the Scoring System Works

The application evaluates candidates using mandatory and optional skills.

### 1. Mandatory Skill Score

Mandatory skills are essential requirements for the job role.

The mandatory score is calculated using:

```text
Mandatory Score =
(Matched Mandatory Skills / Total Mandatory Skills) × 10
```

### 2. Optional Skill Bonus

Optional skills provide additional points.

- Each matched optional skill adds 0.25 points.
- The maximum optional bonus is 1 point.

### 3. Final Score

```text
Final Score = Mandatory Score + Optional Bonus
```

The final score is restricted to a minimum of 1 and a maximum of 10.

Candidates are ranked in descending order according to their final scores.

## Job Description Format

Create a file named `job_description.txt` inside the `input` folder.

Example:

```text
JOB ROLE: Junior Java Developer

MANDATORY: Java, OOP, Collections, Exception Handling, SQL

OPTIONAL: Spring Boot, Git, JUnit, REST API
```

The application reads the skills from the `MANDATORY:` and `OPTIONAL:` lines.

## Setup and Installation

### Prerequisites

- Java Development Kit (JDK 17 or newer)
- Visual Studio Code or another Java IDE
- Google Gemini API key
- SQLite JDBC driver

### Step 1: Clone the Repository

```bash
git clone https://github.com/monishrreddy-sys/HR-RESUME-SCREENER.git
```

Navigate into the project directory:

```bash
cd HR-Resume-Screener
```

### Step 2: Configure SQLite JDBC

Download the SQLite JDBC driver and place the JAR file inside the `lib` directory.

The project uses:

```text
sqlite-jdbc-3.54.1.0.jar
```

### Step 3: Configure the Gemini API Key

Obtain an API key from Google AI Studio:

https://aistudio.google.com/app/apikey

In PowerShell, set the environment variable:

```powershell
$env:GOOGLE_API_KEY="YOUR_GEMINI_API_KEY"
```

Replace the placeholder with your actual API key.

Do not upload your API key to GitHub.

### Step 4: Add Resume Files

Place candidate resumes in `.txt` format inside the `resumes` folder.

Add the job requirements to:

```text
input/job_description.txt
```

### Step 5: Compile the Application

Run this command from the project root in PowerShell:

```powershell
New-Item -ItemType Directory -Force bin
```

```powershell
javac -cp "lib/*" -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
```

### Step 6: Run the Application

```powershell
java --enable-native-access=ALL-UNNAMED -cp "bin;lib/*" app.Main
```

The application will process the resumes and display the screening results in the terminal.

## Output

After screening is completed, the application:

1. Displays the ranked candidates and their scores.
2. Shows matched and missing mandatory skills.
3. Displays matched optional skills.
4. Generates AI-assisted candidate evaluation explanations.
5. Saves screening results in the SQLite database.
6. Exports a CSV report.

Generated files:

```text
data/resume_screener.db
output/screening_results.csv
```

## Database

The project uses SQLite as its local database.

Screening results are stored in the `screening_results` table, including:

- Resume filename
- Mandatory score
- Optional bonus
- Final score
- Candidate evaluation
- Screening date

The database is automatically initialized by the application when required.

## AI Integration

Google Gemini API is integrated through the `GeminiExplanationService` class.

The AI receives the candidate's calculated score and skill-matching results and generates a concise explanation.

**Important:** Java is responsible for calculating scores and ranking candidates. Gemini is used only to generate explanations and does not determine or modify candidate scores.

If the API is unavailable, the application uses a fallback explanation generated by Java.

## Limitations

- The current version supports `.txt` resume files.
- Skill matching uses keyword-based text matching and may not understand every context or synonym.
- Gemini-generated explanations depend on API availability and configured usage limits.
- The current database is local to the computer running the application.
- The application is currently console-based and does not include a graphical user interface.

## Future Enhancements

- Develop a desktop graphical user interface for HR professionals.
- Support PDF and DOCX resume formats.
- Improve skill matching using semantic analysis and more advanced NLP techniques.
- Add candidate search and screening history features.
- Support centralized database access for multiple HR users.
- Package the application for easier installation and deployment.

## Team Members

- **Monish R** – 1DS25IS100
- **Preetham PM** – 1DS25IS120
- **Prajwal KS** – 1DS25IS113

## Project Information

**Project:** HR Resume Screener  
**Course:** Object Oriented Programming with Java  
**Course Code:** 1BIS302  
**Semester:** 3

---

Developed as an academic project to demonstrate Java Object-Oriented Programming, database connectivity, API integration, and practical application development.