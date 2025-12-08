# RideShare Backend (Spring Boot + MongoDB + JWT)

A mini backend project that demonstrates user authentication, role-based access, and a ride-booking workflow using Spring Boot, MongoDB, and JWT.

---

## Technologies Used
- Java 17  
- Spring Boot 3  
- Spring Web  
- Spring Security + JWT  
- Spring Data MongoDB  
- Lombok  
- Jakarta Validation  
- Maven Wrapper (`mvnw`)  
- MongoDB  

---

## Folder Structure

```text
src
└── main
    ├── java
    │   └── com
    │       └── example
    │           └── RideShare
    │               ├── config
    │               ├── controller
    │               ├── dto
    │               ├── exception
    │               ├── model
    │               ├── repository
    │               ├── service
    │               └── util
    └── resources
        └── application.properties
```

## Running the Project

1. **Start MongoDB**  
   Ensure MongoDB is running locally:  
   `mongodb://localhost:27017/rideshare`

2. **Start the Spring Boot App**  
   Run:  
   ```bash
   ./mvnw spring-boot:run
If successful, you should see:
```nginx
Tomcat started on port 8081
```

## Authentication

The application uses JWT for authentication.

Send JWT tokens in the header:
```makefile
Authorization: Bearer <token>
```

### Supported roles:

ROLE_USER

ROLE_DRIVER

## API Endpoints

### Authentication

#### Register

POST `/api/auth/register`

```json
{
  "username": "user1",
  "password": "1234",
  "role": "ROLE_USER"
}
```

### Login

POST /api/auth/login

Returns:

```json
{
  "token": "your_jwt_token"
}
```

## User Endpoints (ROLE_USER)

### Request a Ride

POST `/api/v1/rides`

```json
{
  "pickupLocation": "Koramangala",
  "dropLocation": "Indiranagar"
}
```

### Get My Rides
GET `/api/v1/user/rides`

## Driver Endpoints (ROLE_DRIVER)

### View Pending Rides

GET `/api/v1/driver/rides/requests`

### Accept a Ride

POST `/api/v1/driver/rides/{rideId}/accept`

### Complete Ride

POST `/api/v1/rides/{rideId}/complete`

## Data Models

### User

```json
{
  "id": "string",
  "username": "string",
  "password": "string",
  "role": "ROLE_USER or ROLE_DRIVER"
}
```

### Ride

```json
{
  "id": "string",
  "userId": "string",
  "driverId": "string",
  "pickupLocation": "string",
  "dropLocation": "string",
  "status": "REQUESTED / ACCEPTED / COMPLETED",
  "createdAt": "date"
}
```
