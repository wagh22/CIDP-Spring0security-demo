# CIDP Demo System

This repository contains a complete working demo of a Client Identity Provider (CIDP) and a Resource Server using Spring Boot and Spring Security.

## Project Structure

- `cidp-auth-server`: Acts as the Client Identity Provider (CIDP). Runs on port 9000.
- `resource-server`: Acts as the protected API server. Runs on port 8080.

## Prerequisites

- Java 21+
- Maven 3.8+

## Quick Start

1.  **Build the entire project:**
    ```bash
    mvn clean package -DskipTests
    ```

2.  **Start CIDP Auth Server:**
    ```bash
    mvn spring-boot:run -pl cidp-auth-server
    ```

3.  **Start Resource Server:**
    ```bash
    mvn spring-boot:run -pl resource-server
    ```

4.  **Run End-to-End Test:**
    ```bash
    ./test-e2e.sh
    ```

## Documentation

- [walkthrough.md](file:///Users/ramkrishnawagh/.gemini/antigravity/brain/80859537-c206-4ace-8833-31b2d4f23024/walkthrough.md): Detailed architecture and API explanation.
- Each module also has its own `README.md` with specific details.
