Banking System -- Microservices Architecture

A Spring Boot based "Banking System" built using Microservices
Architecture, demonstrating service discovery, API gateway routing,
inter-service communication, circuit breaker, and Dockerized deployment.


Tech Stack

-   Java 17\
-   Spring Boot 3\
-   Spring Cloud (Eureka, Gateway, OpenFeign)\
-   Resilience4j\
-   MongoDB\
-   Docker\
-   Maven\
-   Postman



Microservices Overview

  Service                Port    Description
  ---------------------- ------- -------------------------------
  Eureka Server          8761    Service registry
  API Gateway            8080    Entry point for all APIs
  Account Service        8081    Manages account operations
  Transaction Service    8082    Deposit / Withdraw / Transfer
  Notification Service   8083    Sends notifications
  MongoDB                27017   Database



Architecture Flow

Client → API Gateway → Microservices → MongoDB\
All services are registered with Eureka.


Features

Account Service

-   Create account
-   Get account details
-   Update balance
-   Activate / deactivate account
-   Delete account

Transaction Service

-   Deposit
-   Withdraw
-   Transfer
-   Transaction history
-   Circuit breaker support

Notification Service

-   Receives transaction events
-   Logs notification messages

API Gateway

-   Single entry point
-   Load balancing via Eureka
-   Routes requests dynamically


Docker Setup

Build images

Run inside each service directory:

``` bash
mvn clean package
docker build -t <service-name> .
```

Example:

``` bash
docker build -t account-service .
```

------------------------------------------------------------------------

▶ Run Containers

Eureka Server

``` bash
docker run -d --name eureka -p 8761:8761 eurekaserver
```

MongoDB

``` bash
docker run -d --name mongo -p 27017:27017 mongo
```

Account Service

``` bash
docker run -d --name account-service -p 8081:8081 account-service
```
Transaction Service

``` bash
docker run -d --name transaction-service -p 8082:8082 transaction-service
```

Notification Service

``` bash
docker run -d --name notification-service -p 8083:8083 notification-service
```

API Gateway

``` bash
docker run -d --name api-gateway -p 8080:8080 api-gateway
```

------------------------------------------------------------------------

Verify Setup

Eureka Dashboard

Open:

    http://localhost:8761

You should see: - ACCOUNT-SERVICE - TRANSACTION-SERVICE -
NOTIFICATION-SERVICE - API-GATEWAY

------------------------------------------------------------------------

API Endpoints (via Gateway)

Create Account

    POST http://localhost:8080/api/accounts

``` json
{
  "accountNumber": "A1",
  "holderName": "Anu",
  "balance": 5000
}
```

Deposit

    POST http://localhost:8080/api/transactions/deposit?accountNumber=A1&amount=100

Withdraw

    POST http://localhost:8080/api/transactions/withdraw?accountNumber=A1&amount=50

Transfer

    POST http://localhost:8080/api/transactions/transfer?fromAccount=A1&toAccount=A2&amount=25

Get Transactions

    GET http://localhost:8080/api/transactions

Notification

    POST http://localhost:8080/api/notifications/send

------------------------------------------------------------------------

Circuit Breaker

Implemented using Resilience4j: - Prevents cascading failures - Uses
fallback methods - Automatically recovers

------------------------------------------------------------------------

Testing

-   Tested using Postman
-   Docker logs for verification:

``` bash
docker logs transaction-service
```

------------------------------------------------------------------------

Project Structure

    banking-microservices/
    ├── eureka-server/
    ├── api-gateway/
    ├── account-service/
    ├── transaction-service/
    ├── notification-service/
    └── docker-compose.yml

------------------------------------------------------------------------

Future Enhancements

-   Docker Compose automation
-   Centralized logging (ELK)
-   Correlation ID tracing
-   JWT authentication
-   Unit testing (JUnit + Mockito)
-   Swagger / OpenAPI
-   Kubernetes deployment

------------------------------------------------------------------------

Author

Anusri Kamidri
