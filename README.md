# ProjectHub

A full-stack student collaboration platform where students can discover projects, form hackathon teams, and connect with developers across institutions.

## What it does

- Students can post their projects and find collaborators
- Hackathon team formation with role-based matching
- Developer networking across institutions
- Kanban board for task and project management
- Email notifications for team requests and updates
- Gemini AI integration for intelligent project recommendations

## Tech Stack

**Backend**
- Java, Spring Boot, Spring Security
- REST APIs, JWT Authentication
- Hibernate, MySQL

**Frontend**
- React.js, Tailwind CSS

**AI**
- Gemini AI

## Roles

The platform supports three roles with different access levels:

- **Admin** — manages platform, users, and institutions
- **Student** — creates projects, joins teams, tracks tasks
- **Institution** — approve there students and can see student activity on portal

## Getting Started

### Prerequisites
- Java 17+
- Node.js 18+
- MySQL

### Backend Setup
```bash
git clone https://github.com/Amitjha95704/marketplace-backend
cd marketplace-backend
# Configure your database in application.properties
./mvnw spring-boot:run
```

### Frontend Setup
```bash
cd frontend
npm install
npm start
```

### Environment Variables
```
DB_URL=jdbc:mysql://localhost:3306/projecthub
DB_USERNAME=your_username
DB_PASSWORD=your_password
GEMINI_API_KEY=your_gemini_key
JWT_SECRET=your_jwt_secret
```

## Features

- Role-based access control with JWT and Spring Security
- Real-time Kanban board for project task management
- Transactional email workflows for team communication
- Gemini AI powered project recommendations
- Institution-level student activity tracking

## Author

**Amit Kumar Jha**  
[LinkedIn](https://linkedin.com/in/amit-jha-0a9a71284) • [GitHub](https://github.com/Amitjha95704)
