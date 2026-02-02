# TicTacToe Arena

Group Project for OOP  
Made by: Emil, Tamerlan & Sabira

## Overview
TicTacToe Arena is a console-based Java application with PostgreSQL persistence.  
It supports authentication, matchmaking, leaderboard, categories, management features, and role-based access control.

## Features
- Two-player tic-tac-toe with selectable board size (3–9)
- Secure authentication with password hashing (PBKDF2)
- Persistent leaderboard (ELO-based)
- Categories for matches (e.g., Classic) with management UI
- Management screen with role-protected operations
- Full match details via JOIN queries

## Roles and Permissions
Roles are stored in the database per user:
- PLAYER: play matches and view leaderboard
- EDITOR: manage categories
- MANAGER: view users and full match details
- ADMIN: full access, including role assignment

If no admin exists, the first user opening the Management screen can promote themselves to ADMIN.

## Key Design Patterns
- Singleton: `AccessManager` centralizes permission rules
- Factory: `ScreenFactory` creates UI screens

## SOLID Notes (High-Level)
- Single Responsibility: game logic (`Board`, `GameSession`, `Match`) is separate from UI
- Open/Closed: screens implement a common `Screen` interface
- Liskov Substitution: screens are interchangeable in `ScreenManager`
- Interface Segregation: small, focused interfaces (e.g., `Screen`)
- Dependency Inversion: high-level flow depends on abstractions (screens)

## Project Structure
```
src/main/java/com/ttta
├── core           # game logic and DB gateway
├── screens        # console UI screens
├── service        # auth and business helpers
├── utils          # rendering and validation
├── entity         # data models
├── enums          # enums for flow
└── security       # roles and permissions
```

## Database
PostgreSQL is required. Tables are created automatically:
- `player` (login, password hash, role, stats)
- `match` (players, winner, moves, category)
- `category` (match categories)

## Configuration
Edit `db.env` or use environment variables:
```
TTTA_DB_HOST=host
TTTA_DB_PORT=port
TTTA_DB_NAME=name
TTTA_DB_USER=user
TTTA_DB_PASSWORD=password
```

## How to Run
Requirements: Java 17, Maven, PostgreSQL

Build:
```
mvn -q -DskipTests package
```

Run:
```
java -jar target/ttta-1.0-SNAPSHOT.jar
```

## Management Screen
From the main menu choose **Management**:
- View users
- View full match details (JOIN)
- Manage categories (add/delete)
- Assign roles (ADMIN only)

## Notes
- Board size and category are selected from the main menu.
- Category is stored with each match and visible in match details.
