## Architecture

The system consists of the following microservices:

1.  **Eureka Server** (Port `8761`): Service Discovery.
2.  **User Service** (Port `8081`): Manages users (MySQL Database).
3.  **Book Service** (Port `8082`): Manages inventory (MySQL Database).
4.  **Emprunt (Loan) Service** (Port `8083`): Handles borrowing logic.
    * *Features:* Feign Client validation, MySQL persistence, **Kafka Producer**.
5.  **Notification Service** (Port `8084`): Real-time alerts.
    * *Features:* **Kafka Consumer**.

---

## 🛠️ Prerequisites

* Java 17 or higher
* Maven
* Docker Desktop (for Databases & Kafka)

---

## 📦 Setup & Installation

### 1. Start Infrastructure (Docker)
This project uses Docker to host the databases and the messaging broker.
Run this command in the project root:

```bash
docker-compose up -d
```
### 2. Run the Microservices
Start the services in this exact order:

1.  **Eureka Server** (`eurika`)
2.  **User Service** (`user`)
3.  **Book Service** (`book`)
4.  **Emprunt Service** (`emprunter`)
5.  **Notification Service** (`notification`)

---

## How to Test

### 1. Create Data
**Create a User:**
```bash
curl -X POST -H "Content-Type: application/json" -d '{"name":"Adam", "email":"adam@test.com"}' http://localhost:8081/users
```
### 2. Create Data
**Create a book:**
```bash
curl -X POST -H "Content-Type: application/json" -d '{"title":"Microservices Design", "author":"Unknown"}' http://localhost:8082/books
```
### 3. Create loan
**trigger a loan:**
```bash
curl -X POST http://localhost:8083/emprunts/1/1
```

### 3- verify 
to verify you check the Notification Service console logs
you must see NOTIFICATION RECEIVED: Loan Event Detected!

thanks for lessons Mr Riane.
done by Adam BOUZAABOUL