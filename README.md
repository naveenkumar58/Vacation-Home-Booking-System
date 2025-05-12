# 🏠 Distributed Vacation Home Booking System – Group 03

A distributed system designed for managing vacation home listings, bookings, user authentication, and administrative tools.

---

## 📦 Modules Overview

### 1. **Authentication Module (Aarij)**  
Built with **Django** and **PostgreSQL**, this microservice provides:
- User **Registration**
- User **Login** with Token authentication
- **Protected Profile View** (accessible with valid token)

### 2. **CLI Tools (Group Member 2)**
Tools for command-line interaction with the backend APIs.

### 3. **Booking System (Group Member 3)**
Core module for managing property listings and vacation home bookings.

### 4. **Admin Dashboard (Group Member 4)**
User interface for managing backend data and visualizing bookings.

---

## 🔐 Auth Module API

### ✈️ Base URL
```
http://localhost:8000/
```

### ✉️ Endpoints

#### 1. Register
**POST** `/register/`
```json
{
  "username": "aarij",
  "email": "aarij@example.com",
  "password": "securepassword"
}
```
**Returns:** Auth token if successful

#### 2. Login
**POST** `/login/`
```json
{
  "username": "aarij",
  "password": "securepassword"
}
```
**Returns:** Auth token and user ID

#### 3. Profile (Protected)
**GET** `/profile/`
**Headers:**
```
Authorization: Token <your_token>
```
**Returns:** Username and email of authenticated user

---

## 🛠️ Local Development (Dockerized)

### Requirements:
- Docker
- Docker Compose

### Run the service:
```bash
docker-compose up --build
```
> Runs Django + PostgreSQL in containers. Auth module is served at `http://localhost:8000/`

---

## 🪨 Tech Stack
- Django 5.2
- PostgreSQL 15
- Docker & Docker Compose
- REST Framework with Token Authentication

---

## 👥 Team Members
| Name     | Module              |
|----------|---------------------|
| Aarij    | Authentication API  |
| Member 2 | CLI Tools           |
| Member 3 | Booking System      |
| Member 4 | Admin Dashboard     |

---

## 🔄 Status
- [x] Auth module 100% complete and deployed
- [ ] Awaiting integration with CLI and Booking modules
- [ ] Testing full system

---

## 📄 License
This project is for educational purposes under Hochschule Rhein-Waal guidelines.

---

## 📚 Notes
Make sure `.env` file contains correct DB credentials if you're running the service manually. The default database is PostgreSQL, set to run on port `5432`.

---

Happy Coding!
