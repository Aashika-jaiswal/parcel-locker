# Smart Parcel Locker System

A Spring Boot backend where agents drop parcels into lockers
and residents collect them with a one-time code.

## Features
- Best-fit locker allocation
- OTP pickup (hashed, expires, 3 attempts)
- Automatic expiry and admin removal
- Paid time extension (₹20/day, max 7 days)

## Tech stack
Java, Spring Boot, Spring Data JPA, MySQL, JUnit, Mockito

## How to run
1. `mysql -u root -p < db/schema.sql`
2. `export DB_PASSWORD='your_password'`
3. `./mvnw spring-boot:run`

## Project design

```mermaid
flowchart LR
    Client --> Controllers --> Services --> Repositories --> DB[(MySQL)]
```
Controllers handle HTTP, `ParcelService` holds the parcel rules, and
repositories talk to the database. The simple user and locker endpoints
use their repositories directly.

### Folder structure
```
parcel-locker/
├── db/schema.sql                    # database tables
├── src/main/java/com/example/parcel/locker/
│   ├── ParcelLockerApplication.java # starts the app
│   ├── *Controller.java             # API endpoints
│   ├── ParcelService.java           # business rules
│   ├── *Repository.java             # database access
│   ├── Locker, User, Parcel,
│   │   PickupCode, Payment (.java)  # entities
│   └── ApiErrorHandler.java         # error responses
└── src/test/java/...                # unit tests
```

### Parcel lifecycle
```mermaid
stateDiagram-v2
    [*] --> waiting: agent drops
    waiting --> collected: correct OTP
    waiting --> expired: deadline passes
    expired --> returned: admin removes
```

### API
| Method | Path | Purpose |
|---|---|---|
| GET, POST | `/lockers` | list or add lockers |
| GET, POST | `/users` | list or add users |
| POST | `/parcels` | drop a parcel (agent) |
| POST | `/parcels/{id}/pickup` | collect with OTP |
| POST | `/parcels/{id}/extend` | pay for more days (recipient) |
| POST | `/parcels/{id}/remove` | remove expired parcel (admin) |

## Design decisions
### No two parcels get the same locker
The locker is selected with `SELECT ... FOR UPDATE SKIP LOCKED` inside a
transaction. A request locks the locker it picks, and other requests skip
it and take the next free one. An index on `(size, status)` supports this search.

### The 7-day extension limit holds under concurrent requests
The parcel row is locked (pessimistic lock) while extending. A second
request for the same parcel waits until the first finishes, then sees the
days already bought.

### A repeated payment request is charged only once
Each payment attempt sends an `Idempotency-Key`. If that key was already
used for the parcel, the request returns the parcel without charging again.
A unique constraint on `(parcel_id, idempotency_key)` backs this up.


## Known limitations
- No login yet: `X-User-Id` can be faked
- OTP is printed in the log instead of emailed