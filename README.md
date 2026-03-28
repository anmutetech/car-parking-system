# 🅿 ParkSmart — Car Parking Management System

> A lightweight, full-stack car parking system built with **Spring Boot**, **H2 in-memory database**, and a polished **Thymeleaf Web UI**. No external database setup required — just clone, build, and run.

---

## 📸 Screenshots

### Dashboard
```
┌─────────────────────────────────────────────────────────┐
│  🅿 ParkSmart     │  Dashboard              ● LIVE      │
│  ─────────────    │  ─────────────────────────────────  │
│  ⬛ Dashboard     │  ┌─────────┐ ┌─────────┐           │
│  ⬆  Check In     │  │  48     │ │   2     │           │
│  ⬇  Check Out    │  │Available│ │Occupied │           │
│  🗒 Records      │  └─────────┘ └─────────┘           │
│  🔲 Slots Map    │                                      │
│  🗄  DB Console  │  Currently Parked Vehicles           │
│                   │  ┌──────────────────────────────┐  │
│  v1.0.0           │  │ PKT-AB1C  ABC-1234  Slot B-03│  │
└─────────────────────────────────────────────────────────┘
```

---

## 🏗️ Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                        CLIENT (Browser)                      │
│              Thymeleaf HTML + CSS + JavaScript               │
└─────────────────────────┬───────────────────────────────────┘
                           │  HTTP Requests
              ┌────────────▼────────────┐
              │     Spring Boot App     │
              │      (Port 8080)        │
              │                         │
              │  ┌──────────────────┐   │
              │  │  WebController   │   │  ← Serves HTML pages
              │  │  (Thymeleaf)     │   │
              │  └──────────────────┘   │
              │                         │
              │  ┌──────────────────┐   │
              │  │ ParkingApiCtrl   │   │  ← REST API /api/**
              │  │  (REST JSON)     │   │
              │  └──────────────────┘   │
              │                         │
              │  ┌──────────────────┐   │
              │  │  ParkingService  │   │  ← Business Logic
              │  └──────────────────┘   │
              │                         │
              │  ┌──────────────────┐   │
              │  │   Repositories   │   │  ← Spring Data JPA
              │  │  (JPA / H2 DB)   │   │
              │  └──────────────────┘   │
              └─────────────────────────┘
```

---

## 📁 Project Structure

```
car-parking-system/
│
├── src/
│   ├── main/
│   │   ├── java/com/parking/system/
│   │   │   ├── CarParkingSystemApplication.java   ← Entry point
│   │   │   │
│   │   │   ├── model/
│   │   │   │   ├── ParkingSlot.java               ← Slot entity (VIP/STD/COMPACT)
│   │   │   │   └── ParkingRecord.java             ← Session record entity
│   │   │   │
│   │   │   ├── dto/
│   │   │   │   ├── CheckInRequest.java            ← Validated check-in payload
│   │   │   │   └── ParkingStatsDTO.java           ← Dashboard stats
│   │   │   │
│   │   │   ├── repository/
│   │   │   │   ├── ParkingSlotRepository.java     ← Slot JPA queries
│   │   │   │   └── ParkingRecordRepository.java   ← Record JPA queries
│   │   │   │
│   │   │   ├── service/
│   │   │   │   └── ParkingService.java            ← Core business logic
│   │   │   │
│   │   │   ├── controller/
│   │   │   │   ├── WebController.java             ← Page routing
│   │   │   │   └── ParkingApiController.java      ← REST API endpoints
│   │   │   │
│   │   │   └── exception/
│   │   │       ├── ParkingException.java          ← Custom exception
│   │   │       └── GlobalExceptionHandler.java    ← @ControllerAdvice
│   │   │
│   │   └── resources/
│   │       ├── application.properties             ← App + H2 configuration
│   │       ├── data.sql                           ← 50 seeded parking slots
│   │       ├── templates/
│   │       │   ├── dashboard.html                 ← Main dashboard
│   │       │   ├── check-in.html                  ← Vehicle check-in form
│   │       │   ├── check-out.html                 ← Ticket lookup + checkout
│   │       │   ├── records.html                   ← Full parking history
│   │       │   └── slots.html                     ← Visual slots map
│   │       └── static/
│   │           ├── css/style.css                  ← Dark industrial UI theme
│   │           └── js/app.js                      ← Shared JS utilities
│   │
│   └── test/
│       └── java/com/parking/system/
│           └── ParkingServiceTest.java            ← Unit tests
│
├── pom.xml                                        ← Maven build config
└── README.md                                      ← This file
```

---

## ⚙️ Tech Stack

| Layer        | Technology                  |
|--------------|-----------------------------|
| Framework    | Spring Boot 3.2             |
| Language     | Java 17                     |
| Database     | H2 (in-memory, auto-setup)  |
| ORM          | Spring Data JPA / Hibernate |
| Templating   | Thymeleaf                   |
| Build Tool   | Maven                       |
| Utilities    | Lombok, Bean Validation     |

---

## 🚀 Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+

### Run the Application

```bash
# Clone the repository
git clone https://github.com/your-org/car-parking-system.git
cd car-parking-system

# Build and run
mvn spring-boot:run
```

The app starts at **http://localhost:8080**

### Build a JAR

```bash
mvn clean package
java -jar target/car-parking-system-1.0.0.jar
```

---

## 🌐 Web Pages

| URL           | Page              | Description                        |
|---------------|-------------------|------------------------------------|
| `/`           | Dashboard         | Live stats, occupancy, active list |
| `/check-in`   | Check In          | Register a new vehicle             |
| `/check-out`  | Check Out         | Process exit and payment           |
| `/records`    | Records           | Full parking history + search      |
| `/slots`      | Slots Map         | Visual grid of all parking slots   |
| `/h2-console` | H2 DB Console     | Browse the in-memory database      |

---

## 🔌 REST API Endpoints

### Check In
```http
POST /api/parking/check-in
Content-Type: application/json

{
  "licensePlate": "ABC-1234",
  "driverName": "John Doe",
  "vehicleType": "Sedan",
  "slotType": "STANDARD"
}
```

### Check Out
```http
POST /api/parking/check-out/{ticketNumber}
```

### Look Up Ticket
```http
GET /api/parking/ticket/{ticketNumber}
```

### Get Active Sessions
```http
GET /api/parking/active
```

### Get All Records
```http
GET /api/parking/records
```

### Search by License Plate
```http
GET /api/parking/search?plate=ABC
```

### Get All Slots
```http
GET /api/parking/slots
```

### Get Dashboard Stats
```http
GET /api/parking/stats
```

---

## 🅿 Parking Configuration

| Slot Type | Zone | Hourly Rate | Spaces |
|-----------|------|-------------|--------|
| VIP       | A    | $5.00/hr    | 10     |
| Standard  | B    | $2.50/hr    | 20     |
| Compact   | C    | $1.88/hr    | 20     |

> Rates are configurable in `application.properties` via `parking.hourly-rate`.

---

## 🔄 Application Flow

```
Vehicle Arrives
      │
      ▼
┌─────────────┐
│  Check In   │ ──► Choose slot type (VIP/Standard/Compact)
│  Form       │ ──► System assigns nearest available slot
└──────┬──────┘ ──► Ticket number generated (PKT-XXXXXXXX)
       │
       │  [Vehicle parks in assigned slot]
       │
       ▼
┌─────────────┐
│  Check Out  │ ──► Enter ticket number
│  Form       │ ──► System calculates duration + fee
└──────┬──────┘ ──► Slot freed, receipt shown
       │
       ▼
  Record Stored
  in H2 Database
```

---

## 🧪 Running Tests

```bash
mvn test
```

Test coverage includes:
- ✅ Successful check-in flow
- ✅ Duplicate license plate prevention
- ✅ No-slots-available handling
- ✅ Fee calculation on check-out
- ✅ Double check-out prevention
- ✅ Stats accuracy

---

## 🗄 H2 Database Console

Access the embedded H2 console at:

```
URL:      http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:parkingdb
Username: sa
Password: (leave blank)
```

### Key Tables

| Table           | Description                             |
|-----------------|-----------------------------------------|
| `PARKING_SLOT`  | All 50 parking slots with availability  |
| `PARKING_RECORD`| All check-in / check-out sessions       |

---

## 📝 Notes

- **Data is reset on restart** — H2 is in-memory. All records and slot states reset when the app restarts. Slots are re-seeded from `data.sql`.
- **To persist data**, change `spring.datasource.url` to a file-based H2: `jdbc:h2:file:./parkingdb`
- **Minimum billing** is 1 hour even for shorter stays.
- Fee rates are multiplied per slot type: VIP = 2×, Standard = 1×, Compact = 0.75×.

---

## 📄 License

MIT License — Free to use and modify.
