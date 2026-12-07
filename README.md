# Insurance Policy and Claims Administration System

## Project Overview
A full-stack web application for managing insurance customers, products, policies, claims, and claim documents.

## Technologies Used

### Frontend
- Angular
- TypeScript
- HTML
- CSS

### Backend
- Java 17
- Spring Boot
- Spring Data JPA
- Maven

### Database
- MySQL 8.0

### API Testing
- Postman

## Project Structure

- frontend/ – Angular application
- backend/ – Spring Boot REST API
- database/ – Database schema and sample data
- postman/ – API testing collection

## Running the Project

### 1. Database
- Open MySQL Workbench.
- Execute `database/schema.sql`.
- Execute `database/sample.sql`.

### 2. Backend
- Open the backend folder in IntelliJ IDEA.
- Configure MySQL credentials using environment variables:
  - DB_USERNAME
  - DB_PASSWORD
- Run `ClaimsBackendApplication.java`.
- Backend URL: http://localhost:8080

### 3. Frontend
- Open a terminal inside the frontend folder.
- Run `npm install`.
- Run `npm start`.
- Frontend URL: http://localhost:4200

## Features
- Dashboard with policy and claim statistics
- Customer management
- Insurance product management
- Policy management
- Claim management
- Claim document management

## Project Type
Academic Group Project