# 🎓 PURE PURSUIT

<h3 align="center">SCHOOL MANAGEMENT SYSTEM</h3>

<p align="center">
  <strong>Organizing student information. Simplifying school administration.</strong>
</p>

<!-- <p align="center">
  <img src="images/Pure%20Pursuit%20School%20Dashboard.png" alt="Pure Pursuit School Management System Dashboard Preview" width="100%">
</p> -->

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk&logoColor=white">
  <img src="https://img.shields.io/badge/Java%20Swing-Desktop%20Application-blue?style=for-the-badge">
  <img src="https://img.shields.io/badge/MySQL-Database-4479A1?style=for-the-badge&logo=mysql&logoColor=white">
  <img src="https://img.shields.io/badge/XAMPP-Database%20Environment-FB7A24?style=for-the-badge&logo=xampp&logoColor=white">
</p>

<p align="center">
  <a href="#-overview">Overview</a> •
  <a href="#-features">Features</a> •
  <a href="#-technology-stack">Technology</a> •
  <a href="#-project-structure">Structure</a> •
  <a href="#-installation">Installation</a>
</p>

---

## `01` // SYSTEM INITIALIZATION

```text
╔══════════════════════════════════════════════════════════════╗
║                                                              ║
║   PURE PURSUIT :: SCHOOL MANAGEMENT SYSTEM                   ║
║   INITIALIZING ADMINISTRATION ENVIRONMENT...                 ║
║                                                              ║
║   [OK] Student information management                        ║
║   [OK] Academic records                                      ║
║   [OK] Class administration                                  ║
║   [OK] Student transfer management                           ║
║   [OK] Identification card generation                       ║
║   [OK] Administrative reporting                              ║
║                                                              ║
║   CORE PURPOSE: ORGANIZED SCHOOL INFORMATION                 ║
║   SYSTEM TYPE: DESKTOP APPLICATION                           ║
║                                                              ║
╚══════════════════════════════════════════════════════════════╝
```

## `02` // OVERVIEW

**Pure Pursuit** is a desktop-based School Management System developed to help school administrators collect, organize, manage, and retrieve student information efficiently.

The system provides a centralized environment for handling important school administration activities, from student registration to academic record management and report generation.

Its main objective is to improve how student information is collected and maintained, making school records more organized, accessible, and useful.

Rather than handling different administrative activities separately, Pure Pursuit brings several essential school management functions together in one application.

## `03` // CORE FEATURES

### 👨‍🎓 Student Information Management

- Register new students.
- Automatically generate student identification numbers.
- Update existing student information.
- Search students using their ID, name, or class.
- View student profiles.
- Delete student records.
- Capture and update student photographs.

### 📚 Academic Management

- Record student marks.
- Select academic terms when entering marks.
- Calculate grades automatically.
- Track student academic performance.
- Generate class-based performance rankings.

### 🏫 Class Management

- Organize students according to their classes.
- Update student class assignments.
- Maintain organized class records.

### 🔄 Student Transfer Management

- Manage incoming student transfers.
- Manage outgoing student transfers.
- Support transfer approval workflows.
- Maintain student transfer information.

### 🪪 Student Identification Cards

- Generate student identification cards.
- Include student photographs and information.
- Generate QR codes for student identification.
- Support printable ID cards.

### 📊 Reports and Data Management

- Generate administrative and academic reports.
- Export reports to Excel.
- Print supported reports.
- Retrieve organized student information.

### 📷 Camera and Image Integration

- Access a webcam through an integrated library.
- Capture student photographs directly through the application.
- Associate photographs with student records.

### 🌍 Additional Features

- Email notifications through Gmail SMTP integration.
- English, Kinyarwanda, and French language support.
- Multiple application themes.
- Dark theme support.
- Customized application appearance.

---

## `04` // TECHNOLOGY STACK

Pure Pursuit uses Java desktop technologies and supporting libraries to provide its functionality.

| Component | Technology |
|---|---|
| Programming Language | Java 21 |
| User Interface | Java Swing |
| UI Styling | FlatLaf |
| Database | MySQL 8.0 via XAMPP |
| Database Connectivity | MySQL Connector/J |
| Excel Export | Apache POI |
| QR Code Generation | ZXing |
| Email Integration | JavaMail API |
| Camera Integration | Webcam Capture |

### Supporting Libraries

| Library | Purpose |
|---|---|
| FlatLaf | Modern Swing interface and themes |
| Apache POI | Excel report generation |
| ZXing | QR code generation |
| JavaMail API | Email notifications |
| Webcam Capture | Camera access and image capture |
| MySQL Connector/J | Java-to-MySQL connectivity |

---

## `05` // PROJECT STRUCTURE

The repository is organized into application source code, database resources, images, and supporting libraries.

```text
Pure-Pursuit/
│
├── database/
│   └── Database resources
│
├── images/
│   ├── cards/
│   ├── Pure Pursuit School Dashboard.png
│   └── Application images
│
├── lib/
│   └── External Java libraries
│
├── src/
│   └── com/
│       └── school/
│           └── Application source code
│
├── .gitignore
├── app.ico
└── README.md
```

---

## `06` // INSTALLATION

Follow these steps to prepare the application environment.

### Prerequisites

Make sure you have the following installed:

| Requirement | Version |
|---|---|
| Java JDK | 21 or higher |
| XAMPP | Compatible version with MySQL service |
| Git | Recommended for cloning the repository |

### Step 1 — Clone the Repository

```bash
git clone https://github.com/gadniyibigira5/Pure-Pursuit.git
```

Move into the project directory:

```bash
cd Pure-Pursuit
```

### Step 2 — Prepare the Database

1. Install and open XAMPP.
2. Start the MySQL service.
3. Open phpMyAdmin.
4. Create the database using the database name expected by the application.
5. Import the provided SQL database file from the `database/` directory, if available.

**Note:** The database name, table structure, and connection settings must match the application's configuration.

### Step 3 — Configure Database Connectivity

Ensure that the application's database connection settings point to your local MySQL server.

Check the database configuration in the source code before running the application.

Typical local MySQL connection settings may look like:

```text
Host: localhost
Port: 3306
Database: Your configured database
Username: Your MySQL username
Password: Your configured password
```

Use the credentials configured in your own XAMPP/MySQL environment.

### Step 4 — Configure Dependencies

The `lib/` directory contains supporting libraries required by the application.

Ensure that the required JAR files are available in the project's classpath when compiling or running the application.

### Step 5 — Run the Application

Open the project in a Java IDE that supports Java Swing projects, configure the required libraries and database connection, then run the application's main class.

---

## `07` // SYSTEM PREVIEW

The image below is a conceptual visual representation of the Pure Pursuit dashboard and its intended presentation.

<p align="center">
  <img src="images/Pure%20Pursuit%20School%20Dashboard.png" alt="Pure Pursuit dashboard concept" width="100%">
</p>

---

## `08` // PROJECT OBJECTIVES

Pure Pursuit was developed around several important objectives:

- Improve the organization of student information.
- Make student registration more structured.
- Reduce the difficulty of retrieving school records.
- Support academic record management.
- Simplify administrative reporting.
- Provide convenient student identification.
- Bring essential school administration activities into one desktop application.

---

## `09` // FUTURE IMPROVEMENTS

Possible areas for further development include:

- More comprehensive database backup and recovery.
- Stronger user authentication and role-based permissions.
- Improved data validation during student registration.
- More detailed analytical dashboards.
- Enhanced report customization.
- Improved application security and maintainability.

---

## `10` // CONTRIBUTION

Contributions, suggestions, and improvements are welcome.

If you identify an issue or have an idea that could improve Pure Pursuit, you can open an issue in this repository.

For significant changes, consider discussing the proposed improvement before submitting a pull request.

---

## `11` // CREDITS

**Pure Pursuit — School Management System**

Developed as a practical software project focused on improving student information management and school administration.

---

<p align="center">
  <img src="https://img.shields.io/badge/PROJECT-PURE%20PURSUIT-7952B3?style=for-the-badge">
</p>

<h3 align="center">PURE PURSUIT</h3>

<p align="center">
  <em>Organizing student information. Simplifying school administration.</em>
</p>

<p align="center">
  <sub>Built with Java • Powered by MySQL • Designed for School Administration</sub>
</p>
