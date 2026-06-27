# PaperTrail

**Your brain forgets. ChatGPT forgets. PaperTrail doesn't.**

A private workplace memory app — log what happened while it's fresh, then ask about it weeks later. Built for [The Hangover Part AI](https://wemakedevs.org) hackathon (*Where's My Context?*).

---

## The problem

Important moments at work fade fast. Was it March or April? Did they actually say that? Notes apps are just folders. ChatGPT forgets when you close the tab.

PaperTrail gives you a place to **capture, recall, and connect** workplace events over time — in your own words, on your own terms.

---

## What it does

1. **Quick Log** — Write what happened, who was involved, and when
2. **Timeline** — See your memories in order, with dates
3. **Memory Chat** — Ask natural questions like *"What happened with Alex in March?"*
4. **Privacy controls** — Forget a workplace or delete everything

Each workplace gets its own memory space. Nothing is shared with HR or your employer — this is a personal tool, not legal or HR advice.

---

## Screenshots

### Quick Log
![Quick Log — record what happened](References/quick-log.png)

### Memory Chat
![Memory Chat — ask about your memories](References/memory-chat.png)

### Timeline
![Timeline — your memory log](References/timeline.png)

---

## Why Cognee?

PaperTrail uses **[Cognee](https://github.com/topoteretes/cognee)** as its memory layer — a hybrid graph + vector system that actually remembers context across sessions.

| Without Cognee | With Cognee |
|----------------|-------------|
| Flat notes in a folder | Structured memory — people, dates, topics linked together |
| Keyword search only | Semantic recall — ask in plain English |
| Every chat starts fresh | Memories persist and compound over time |

When you log an entry, Cognee ingests it into a **dataset** (one per workplace). When you chat, it searches and recalls relevant memories — not just keyword matches.

**Cognee APIs used:**
- `POST /api/v1/remember` — store new memories
- `POST /api/v1/search` — find relevant entries
- `POST /api/v1/recall` — answer questions from memory
- `GET /api/v1/datasets` — list workplaces
- `DELETE /api/v1/datasets/{id}` — forget a workplace

Get a free API key at [platform.cognee.ai](https://platform.cognee.ai) (hackathon code: `COGNEE-35`).

---

## How it works

```
You log an entry → Cognee stores & structures it → You ask questions later → PaperTrail recalls from memory
```

| Layer | Tech |
|-------|------|
| Backend | Java 21, Spring Boot |
| Memory | [Cognee Cloud](https://platform.cognee.ai) |
| Frontend | Vanilla HTML/CSS/JS (served by Spring) |
| Deploy | [Render](https://render.com) + Docker |

---

## Run locally

Anyone can get this running in a few minutes. You need **Java 21** and nothing else — Maven is bundled via `./mvnw`.

### Option A — Quick start (no Cognee key)

Mock mode is on by default. Memory lives in-process — perfect for trying the UI.

```bash
git clone https://github.com/baggashivansh/papertrail.git
cd papertrail

./mvnw spring-boot:run
```

Open **http://localhost:8080**

### Option B — Real Cognee memory

1. Get an API key from [platform.cognee.ai](https://platform.cognee.ai)
2. Copy the env template:

```bash
cp .env.example .env
```

3. Edit `.env` and set your key:

```bash
COGNEE_API_KEY=your_key_here
COGNEE_MOCK=false
```

4. Load env vars and start:

```bash
set -a && source .env && set +a && ./mvnw spring-boot:run
```

On Windows (PowerShell):

```powershell
$env:COGNEE_API_KEY="your_key_here"
$env:COGNEE_MOCK="false"
.\mvnw.cmd spring-boot:run
```

### Using the app

1. Open http://localhost:8080
2. Click **+** next to the workplace dropdown → create one (e.g. "Acme Corp")
3. **Quick Log** → write what happened → pick a date → **Save to memory**
4. **Timeline** → see your entry
5. **Memory Chat** → ask *"What happened with Alex?"*
6. **Privacy** (sidebar or mobile) → forget a workplace or wipe all data

---

## Environment variables

| Variable | Default | Description |
|----------|---------|-------------|
| `COGNEE_API_KEY` | — | Your Cognee Cloud API key |
| `COGNEE_BASE_URL` | `https://api.cognee.ai` | Cognee API endpoint |
| `COGNEE_MOCK` | `true` | `true` = in-memory mock, `false` = real Cognee |
| `PORT` | `8080` | Server port |
| `SPRING_PROFILES_ACTIVE` | — | `dev` for local, `prod` for Render |

See `.env.example` for copy-paste presets.

---

## API endpoints

All endpoints are open (no auth in this demo build). Base URL: `http://localhost:8080`

| Method | Endpoint | What it does |
|--------|----------|--------------|
| `POST` | `/api/workplaces` | Create a workplace |
| `GET` | `/api/workplaces` | List workplaces |
| `DELETE` | `/api/workplaces/{id}` | Forget a workplace |
| `POST` | `/api/entries` | Log a memory |
| `GET` | `/api/entries?workplaceId=` | List entries |
| `POST` | `/api/chat` | Ask a question |
| `DELETE` | `/api/account` | Delete all data |
| `GET` | `/actuator/health` | Health check |

**Example — log an entry:**

```bash
curl -X POST http://localhost:8080/api/entries \
  -H "Content-Type: application/json" \
  -d '{"workplaceId":"acme corp","content":"Alex interrupted me in standup","occurredAt":"2026-03-15"}'
```

**Example — ask a question:**

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"workplaceId":"acme corp","message":"What happened with Alex?"}'
```

---

## Deploy on Render

1. Push this repo to GitHub
2. Create a new **Web Service** on [Render](https://render.com) (or use the included `render.yaml` blueprint)
3. Set environment variables:
   - `COGNEE_API_KEY` — your Cognee key
   - `COGNEE_MOCK` — `false`
   - `SPRING_PROFILES_ACTIVE` — `prod`
4. Deploy — Render runs `./mvnw clean package` and starts the JAR

Or with Docker:

```bash
./mvnw clean package -DskipTests
docker build -t papertrail .
docker run -p 8080:8080 -e COGNEE_API_KEY=your_key -e COGNEE_MOCK=false papertrail
```

---

## Demo flow (for judges / presentations)

1. Create a workplace — **"Acme Corp"**
2. Log: *"In standup, Alex interrupted me and took credit for my idea"*
3. Switch to **Timeline** — entry shows with date badge
4. Open **Memory Chat** — ask *"What happened with Alex?"*
5. Cognee recalls the exact memory you logged

---

## Built by

**[Shivansh Bagga](https://github.com/baggashivansh)**

Hackathon track: *Where's My Context?* — persistent memory for the moments that matter.
