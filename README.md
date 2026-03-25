# EduTrack – Classroom & Student Management Portal

**Technology Stack:**  
- **Backend:** Java, Spring Boot  
- **Database:** MongoDB (NoSQL)  
- **Frontend:** Java-based client application  

---

## Project Overview

EduTrack is a full-stack Java application designed to streamline classroom and student management. It provides an intuitive interface to manage batches, maintain student records, and perform CRUD operations efficiently. The system is modular, scalable, and can be extended to include features like attendance tracking, performance monitoring, and fee management.

It leverages **Spring Boot** for building RESTful APIs, **MongoDB** for scalable data storage, and a **Java client application** for user interaction.

---

## Key Features

- **Batch Management:**  
  - Create, update, delete, and view batches.  
  - Store details like batch name, schedule, duration, and trainer info.  

- **Student Records:**  
  - Maintain student details (name, contact, enrollment date).  
  - Link students dynamically with their respective batch.  

- **CRUD Operations:**  
  - REST APIs for Create, Read, Update, and Delete functionalities.  

- **Database Integration:**  
  - Uses MongoDB for flexible and scalable data storage.  

- **Client-Side Application:**  
  - Java-based client with a user-friendly menu to interact with backend APIs.  

- **Scalable & Modular Design:**  
  - Built on Spring Boot architecture for easy integration with future features.  

---

## Learning Outcomes

- Hands-on experience with **Spring Boot** for backend development.  
- Practical understanding of **MongoDB** and NoSQL data modeling.  
- Exposure to **REST API design** and client-server architecture.  
- Strong experience in **full-stack Java development**.  
- Applying modular design suitable for real-world systems.  

---

## Sample MongoDB Document

```json
{
  "batchId": "101",
  "batchName": "Pre-Placement Activity",
  "trainer": "Piyush Khairnar",
  "students": [
    {"name": "Amit", "contact": "9876543210"},
    {"name": "Sneha", "contact": "9123456789"}
  ]
}
```

## Future Enhancements
- Attendance tracking system per batch and student.
- Performance evaluation and grading module.
- Fee management and automated notifications.
- Web-based frontend with modern UI frameworks (e.g., React/Angular).


## Installation & Setup

### Clone the repository
- git clone https://github.com/yourusername/EduTrack.git
- cd EduTrack

### Setup MongoDB
- Install MongoDB and create a database (e.g., edutrack_db).
- Update the application.properties or application.yml with your MongoDB connection details.

### Build & Run Backend (Spring Boot)
- mvn clean install
- mvn spring-boot:run
  
### Run Java Client Application
- Execute the Java client to interact with the backend APIs.
- Use the menu-driven interface to manage batches and students.
