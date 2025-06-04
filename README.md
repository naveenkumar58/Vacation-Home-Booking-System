# Distributed Vacation Home Booking System

This is a distributed system project that includes:

- A _Django-based authentication microservice_

A _Java Spring Boot based Listing microservice_

- An _Android app client_ built with Kotlin

- A _command-line interface (CLI)_ tool for admin operations

---

## Prerequisites

Make sure the following software is installed and properly configured on your system:

- [Docker](https://www.docker.com/) – Docker Desktop should be running
- [Visual Studio Code](https://code.visualstudio.com/)
- [Android Studio](https://developer.android.com/studio)
- Git
- Python 3 (for running admincli.py)

---

## 🚀 Build & Run Instructions

Follow the steps below to get the full system up and running.

### 1. Clone the Git Repository in your desired directory

git clone https://gitlab.hsrw.eu/34402/distributed-vacation-home-booking-system_group03.git

### 2. Open the Android App

Launch Android Studio
Open the "app-client" folder located in the root directory of project

### 3. Open Backend in VS Code

Open the entire project root folder in Visual Studio Code

### 4. Run Backend with Docker

In the root directory (where docker-compose.yml is located), open a terminal and run:
docker compose up --build

### 5. Run the Android App

In Android Studio, click Run to build and launch the app on an emulator.

### Admin CLI Usage:

1. Run the file "admin_cli.py" located in the folder Admin-CLI-Tool folder that is located in the root directory of project.

2. You will be prompted to choose between login or signup.
   Since no admin exists by default, select signup.

3. During signup, you will be asked for an admin code.
   Use this admin code: make_me_staff

Only this valid admin code will grant admin privileges.

Then you can simply Signin to admin CLI and test the Admin functions.

Thankyou and Happy Testing!
