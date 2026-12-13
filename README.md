# Brain Waves - Server

A Kotlin + Ktor server for Brain Waves, a Miro/Figma-like canvas app.

<h3 align="center"><b> >>> Work In Progress <<< </b></h3>

## Table of contents

- [Intro](#intro)
- [Features (done)](#features-done)
- [Features (TBA)](#features-tba)
- [Technologies](#technologies)
- [API](#api)
- [Getting started](#getting-started)
- [License](#license)

## Intro

This is the backend for [brain-waves-client](https://github.com/wolfpilot/brain-waves-client), an infinite canvas where you can draw shapes and (eventually) collaborate with others in real time.

The client talks to the server over a single WebSocket per canvas. On connect, the server sends the canvas' current state, after which every change is sent as a small JSON message and acknowledged by the server. This should make it easy to add multiplayer later on, as the server already decides the order in which changes are applied.

The code is organised by feature, with each one split into routes, services and repositories:

- `app` - Startup, Ktor plugins and routing
- `core` - Shared infrastructure, such as the database tables and JSON config
- `features` - Product code, e.g. `canvas`

## Features (done)

- Canvas
  - Load all nodes of a canvas on request
  - Create, update and delete nodes
  - Node validation
- WebSockets
  - Origin check before the handshake
  - Request / response matching via a client-generated `requestId`
  - A single connection for the whole app, with errors sent as replies instead of closing it
- Database
  - Versioned migrations with Flyway
  - Local Postgres via Docker Compose
- Config
  - Environment variables with sensible local defaults
  - JSON error responses for HTTP routes

## Features (TBA)

- Multi-user collaboration (rooms, broadcasting changes)
- User authentication
- Text, links and other node types
- Node styles
- Tests for the canvas feature (Testcontainers)
- Deployment

## Technologies

- Language
  - [Kotlin](https://kotlinlang.org/)
- Server
  - [Ktor](https://ktor.io/) with WebSockets
- Database
  - [PostgreSQL](https://www.postgresql.org/)
  - [Exposed](https://www.jetbrains.com/help/exposed/) (DSL)
  - [Flyway](https://www.red-gate.com/products/flyway/) for migrations
  - [HikariCP](https://github.com/brettwooldridge/HikariCP) for connection pooling
- Serialization
  - [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization)
- Build
  - [Gradle](https://gradle.org/) (Kotlin DSL)
- Infrastructure
  - [Docker Compose](https://docs.docker.com/compose/)

## API

### Endpoints

```
GET  /health                    Server status
WS   /ws                        App connection, e.g. canvas sync
WS   /ws/health                 WebSocket status
```

All WebSocket routes check the `Origin` header against `ALLOWED_ORIGINS`. Browsers send it automatically, while other clients (e.g. Postman) need to set it manually.

### Messages

After connecting to `/ws`, load a canvas first:

```json
{ "type": "canvas.load", "requestId": "req-0", "canvasId": "00000000-0000-0000-0000-000000000001" }
```

The server replies with a snapshot of the canvas. Node messages sent afterwards apply to this canvas:

```json
{ "type": "canvas.snapshot", "requestId": "req-0", "nodes": [] }
```

Create or update a node:

```json
{
  "type": "node.upsert",
  "requestId": "req-1",
  "node": {
    "id": "6f1c2a4e-0b7d-4e1a-9c3f-2d8e5a7b1c90",
    "type": "rectangle",
    "zIndex": 0,
    "x": 120.5,
    "y": -40,
    "width": 200,
    "height": 100
  }
}
```

Delete a node:

```json
{ "type": "node.delete", "requestId": "req-2", "nodeId": "6f1c2a4e-0b7d-4e1a-9c3f-2d8e5a7b1c90" }
```

Each request is answered with either an `ack` or an `error`, carrying the same `requestId`:

```json
{ "type": "ack", "requestId": "req-1" }
{ "type": "error", "requestId": "req-1", "message": "Width and height must be positive" }
```

If the server can't read a message at all (e.g. invalid JSON), the `error` has `"requestId": null`.

Note that `x` and `y` are the centre of a node. Circles are stored as `width = height = 2 × radius`.

## Getting started

### Requirements

- JDK 25 (Gradle can also download it for you)
- Docker Desktop

### Installation

```
git clone https://github.com/wolfpilot/brain-waves-server.git
cd brain-waves-server
```

### Environment

Create a `.env` file based on `.env.sample` and fill in your own values. The same file is used by Docker Compose and the server.

> **NOTE:** Ktor doesn't load `.env` files by itself. When running from IntelliJ, add the file to your run configuration under _Environment variables_.

### Database

```
# Start Postgres (published on port 5433)
docker compose up -d

# Check that it's healthy
docker compose ps
```

Migrations run automatically when the server starts. There's no seeding yet, so create a canvas manually:

```
docker compose exec postgres psql -U <user> -d <database> -c "INSERT INTO canvases (id, name) VALUES ('00000000-0000-0000-0000-000000000001', 'Default');"
```

To start from scratch, remove the database volume:

```
docker compose down -v
```

### How to run

```
# Run a local server instance
./gradlew run

# Build the project
./gradlew build
```

## License

This project is licensed under the MIT License.
