# PaperTrail

**Your brain forgets. ChatGPT forgets. PaperTrail doesn't.**

PaperTrail is a private AI-powered memory app that helps people **record, recall, and make sense of uncomfortable or important workplace moments over time**. It uses [Cognee](https://github.com/topoteretes/cognee) as its hybrid graph-vector memory layer and is built with **Java (Spring Boot)**, deployed on **[Render](https://render.com)**.

> Built for [The Hangover Part AI](https://wemakedevs.org) hackathon — *Where's My Context?*

---

## Table of Contents

- [The Problem](#the-problem)
- [The Solution](#the-solution)
- [Why PaperTrail Exists](#why-papertrail-exists)
- [Why Cognee](#why-cognee)
- [How It Works](#how-it-works)
- [Features](#features)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Cognee API Mapping](#cognee-api-mapping)
- [Getting Started](#getting-started)
- [Environment Variables](#environment-variables)
- [Deploy on Render](#deploy-on-render)
- [API Endpoints](#api-endpoints)
- [Demo Script](#demo-script)
- [Privacy & Limitations](#privacy--limitations)
- [Hackathon Alignment](#hackathon-alignment)
- [AI Disclosure](#ai-disclosure)
- [Roadmap](#roadmap)
- [License](#license)

---

## The Problem

When you call an LLM, every request is **stateless**. It does not remember what happened in your last session, and it quickly spills out of its context window.

That is not only a developer problem. It is a **human** problem:

| Before PaperTrail | What goes wrong |
|-------------------|-----------------|
| **Human memory** | Details fade, dates blur, you wonder *"Did that really happen?"* |
| **Notes apps** | Dead text folders — no pattern search, no connections between people and events |
| **ChatGPT / generic AI** | Forgets everything when you close the tab |
| **HR systems** | Formal and heavy — not for *"log tonight while it is fresh"* |

People — especially women in high-pressure workplaces — experience uncomfortable moments they **cannot document in the moment**: an offhand comment in standup, being talked over, vague threats to your role, unequal workload patterns.

Weeks later, the exact wording is gone. Patterns across months become invisible. Going into a hard 1:1, HR conversation, or mentor check-in feels impossible because **your memory is fuzzy and your tools do not remember either**.

> **Core problem:** Important personal experiences decay in memory, while the tools people actually use either do not persist context or do not help them recall and connect events over time.

---

## The Solution

PaperTrail is a **personal memory layer** — not HR, not therapy, not emergency services.

1. **Capture** — Log what happened in your own words, while it is fresh
2. **Structure** — Cognee turns raw text into a knowledge graph (people, dates, topics, relationships)
3. **Recall** — Ask natural questions weeks later across infinite sessions
4. **Evolve** — Correct entries when memory was wrong
5. **Forget** — Delete entries, workplaces, or all data when you want a clean slate

### Before → After

| Before | After PaperTrail |
|--------|------------------|
| *"I think it was March… or April?"* | Exact entries with timestamps |
| *"Am I imagining a pattern?"* | Ask: *"What happened with X?"* — see a timeline |
| *"I don't remember what they said"* | Your own words, recalled verbatim |
| New ChatGPT session = amnesia | Infinite sessions, same persistent memory |
| *"I left that job, I want this gone"* | One-click forget for that workplace |

---

## Why PaperTrail Exists

Your brain is not a reliable log. Notes apps are dumb folders. ChatGPT starts from zero every session.

**PaperTrail exists because some experiences need a witness that does not forget — and that witness should be you, with a memory system that actually works.**

### Who it is for

- People who experience **subtle or repeated workplace discomfort** and want a private record
- Anyone preparing for a difficult conversation (review, HR, manager 1:1)
- People switching jobs who want clarity on what they are leaving behind

### What it is NOT

- ❌ Not an emergency or safety dispatch app — call local emergency services if you are in danger
- ❌ Not a replacement for HR, legal counsel, or therapy
- ❌ Not anonymous company reporting
- ❌ Not legal proof or a tool that judges who was "right"

- ✅ A private external memory you control
- ✅ A clarity tool before hard conversations
- ✅ A pattern-visibility tool over time
- ✅ A user-controlled record with full delete

---

## Why Cognee

Cognee is not bolted on — **it is the product**.

A normal database stores rows. Vector search finds similar text. Neither understands:

- *"Comments that made me uncomfortable"* (semantic, not exact keywords)
- *"How are these three incidents connected?"* (graph relationships)
- *"What happened before and after I talked to my mentor?"* (temporal + relational)

Cognee is a **hybrid graph-vector memory layer** — exactly what PaperTrail needs:

| PaperTrail need | Cognee capability |
|-----------------|-------------------|
| Store journal entries | `remember()` — ingest text into a dataset |
| Find by meaning | Vector similarity in `recall()` |
| Connect people, events, topics | Knowledge graph built on ingest |
| Traverse relationships | Graph traversal in `recall()` |
| User corrects an entry | `improve()` via feedback entries |
| User leaves job / wants privacy | `forget()` — surgical dataset deletion |

Without Cognee, PaperTrail is a notes app with a chat wrapper.  
With Cognee, PaperTrail is a living personal memory that learns, connects, and can be surgically erased.

---

## How It Works

```
┌──────────────────────────────────────────────────────────────────┐
│                         USER                                      │
│   Logs entry  →  Asks questions  →  Corrects  →  Deletes         │
└────────────────────────────┬─────────────────────────────────────┘
                             │
┌────────────────────────────▼─────────────────────────────────────┐
│              PaperTrail (Spring Boot on Render)                   │
│                                                                   │
│   POST /api/entries      →  Cognee remember                       │
│   POST /api/chat         →  Cognee recall + LLM response          │
│   PATCH /api/entries     →  Cognee improve (feedback entry)       │
│   DELETE /api/workplaces →  Cognee forget (delete dataset)        │
└────────────────────────────┬─────────────────────────────────────┘
                             │  HTTPS (REST)
┌────────────────────────────▼─────────────────────────────────────┐
│                    Cognee Cloud                                   │
│         Hybrid graph-vector knowledge store                       │
│         remember · recall · improve · forget                      │
└──────────────────────────────────────────────────────────────────┘
```

### Example lifecycle

```text
1. REMEMBER
   User logs: "Team lead commented on my outfit in standup, March 12"
   → Cognee structures: Person(Team Lead) → Event(Comment) → Topic(Appearance) → Date(March 12)

2. RECALL
   User asks: "What happened with my team lead?"
   → Cognee: semantic match + graph walk across all related nodes
   → LLM answers grounded in the user's actual entries

3. IMPROVE
   User: "That was Tuesday not Monday, and it was in 1:1 not standup"
   → Cognee enriches the graph with corrected information

4. FORGET
   User: "Delete everything from Company X"
   → Cognee surgically removes that workplace dataset
```

---

## Features

### MVP (Hackathon)

| Feature | Description |
|---------|-------------|
| **Quick Log** | Text box to record what happened — auto-ingested via Cognee `remember()` |
| **Memory Chat** | Ask questions in plain English — answers grounded in your logs via `recall()` |
| **Improve / Correct** | Fix dates, people, or details — triggers Cognee `improve()` |
| **Forget** | Delete a single entry, an entire workplace, or all your data |
| **Workplace datasets** | Each job/org gets its own Cognee dataset for isolated memory |

### Nice-to-have (if time permits)

- Timeline view of entries chronologically
- Optional tags (person, place) on log screen
- Export entries as PDF before forgetting

---

## Architecture

```
papertrail/
├── src/main/java/com/papertrail/
│   ├── PapertrailApplication.java
│   ├── config/
│   │   ├── CogneeConfig.java          # WebClient, base URL, API key
│   │   └── WebConfig.java
│   ├── controller/
│   │   ├── EntryController.java       # Log & list entries
│   │   ├── ChatController.java        # Recall-powered Q&A
│   │   └── WorkplaceController.java   # Forget workplace datasets
│   ├── service/
│   │   ├── CogneeService.java         # remember, recall, improve, forget
│   │   ├── EntryService.java
│   │   └── ChatService.java
│   ├── dto/
│   │   ├── EntryRequest.java
│   │   ├── ChatRequest.java
│   │   └── CogneeSearchResponse.java
│   └── model/
│       └── Workplace.java
├── src/main/resources/
│   ├── application.yml
│   ├── application-prod.yml           # Render production profile
│   └── static/                        # Frontend (Thymeleaf or static SPA)
├── Dockerfile                         # Optional: container deploy on Render
├── render.yaml                        # Render Blueprint (optional)
└── pom.xml
```

### Design decisions

| Decision | Rationale |
|----------|-----------|
| **Java / Spring Boot** | Stable, production-ready, familiar stack; easy to host on Render |
| **Cognee REST API** | No Java SDK — Spring `WebClient` calls Cognee Cloud over HTTPS |
| **Cognee Cloud** | No infra to manage during a 1-week hackathon; eligible for *Best Use of Cognee Cloud* track |
| **One dataset per workplace** | Clean isolation; `forget()` maps to deleting a dataset |
| **Render Web Service** | Free tier available; simple JAR deploy; env vars for secrets |

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| Backend | Java 21, Spring Boot 3.x |
| HTTP client | Spring WebClient (Cognee REST API) |
| Memory | [Cognee Cloud](https://platform.cognee.ai) |
| LLM | Configured via Cognee (e.g. OpenAI) |
| Frontend | Thymeleaf + HTMX **or** static HTML/JS served by Spring |
| Hosting | [Render](https://render.com) Web Service |
| Build | Maven |

---

## Cognee API Mapping

PaperTrail uses the [Cognee REST API](https://docs.cognee.ai/api-reference/introduction) from Java. There is no official Java SDK — integration is via HTTP.

**Base URL (Cognee Cloud):** `https://api.cognee.ai`  
**Auth header:** `X-Api-Key: YOUR_COGNEE_API_KEY`

| PaperTrail action | Cognee lifecycle | REST endpoint |
|-------------------|------------------|---------------|
| Log a new entry | `remember()` | `POST /api/v1/remember` |
| Store correction / feedback | `improve()` | `POST /api/v1/remember/entry` (type: `feedback`) |
| Ask a question | `recall()` | `POST /api/v1/search` (`search_type: GRAPH_COMPLETION`) |
| Delete a workplace | `forget()` | `DELETE /api/v1/datasets/{dataset_id}` |
| Delete a single entry | `forget()` | `DELETE /api/v1/datasets/{dataset_id}/data/{data_id}` |
| List workplaces | — | `GET /api/v1/datasets` |

### Example: Remember (log entry)

```bash
curl -X POST "https://api.cognee.ai/api/v1/remember" \
  -H "X-Api-Key: YOUR_COGNEE_API_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "data": "In sprint planning, Alex interrupted me three times and took credit for my idea. March 15, 2026.",
    "datasetName": "workplace_acme"
  }'
```

### Example: Recall (ask a question)

```bash
curl -X POST "https://api.cognee.ai/api/v1/search" \
  -H "X-Api-Key: YOUR_COGNEE_API_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "What happened with Alex in the last month?",
    "search_type": "GRAPH_COMPLETION",
    "datasets": ["workplace_acme"]
  }'
```

### Example: Forget (delete workplace)

```bash
curl -X DELETE "https://api.cognee.ai/api/v1/datasets/{dataset_id}" \
  -H "X-Api-Key: YOUR_COGNEE_API_KEY"
```

> **Hackathon tip:** Sign up at [platform.cognee.ai](https://platform.cognee.ai) and use code **`COGNEE-35`** for a free Developer plan.

---

## Getting Started

### Prerequisites

- Java 21+
- Maven 3.9+
- A [Cognee Cloud](https://platform.cognee.ai) account and API key
- (Optional) OpenAI or other LLM API key configured in Cognee Cloud

### Local development

```bash
# Clone the repository
git clone https://github.com/baggashivansh/papertrail.git
cd papertrail

# Set environment variables (see below)
export COGNEE_API_KEY=your_cognee_api_key
export COGNEE_BASE_URL=https://api.cognee.ai

# Run
./mvnw spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080).

### Build JAR

```bash
./mvnw clean package -DskipTests
java -jar target/papertrail-0.0.1-SNAPSHOT.jar
```

---

## Environment Variables

| Variable | Required | Description |
|----------|----------|-------------|
| `COGNEE_API_KEY` | Yes | Cognee Cloud API key |
| `COGNEE_BASE_URL` | Yes | `https://api.cognee.ai` (production) |
| `SPRING_PROFILES_ACTIVE` | No | Set to `prod` on Render |
| `PORT` | No | Render sets this automatically |

Store secrets in Render **Environment** tab — never commit API keys to git.

---

## Deploy on Render

### Option A: Web Service (JAR)

1. Push this repo to GitHub
2. Go to [Render Dashboard](https://dashboard.render.com) → **New** → **Web Service**
3. Connect your GitHub repo
4. Configure:

| Setting | Value |
|---------|-------|
| **Runtime** | Java |
| **Build Command** | `./mvnw clean package -DskipTests` |
| **Start Command** | `java -jar target/papertrail-0.0.1-SNAPSHOT.jar` |
| **Health Check Path** | `/actuator/health` |

5. Add environment variables:
   - `COGNEE_API_KEY`
   - `COGNEE_BASE_URL=https://api.cognee.ai`
   - `SPRING_PROFILES_ACTIVE=prod`

6. Deploy

### Option B: Docker

If using the included `Dockerfile`:

| Setting | Value |
|---------|-------|
| **Runtime** | Docker |
| **Dockerfile Path** | `./Dockerfile` |

### Render Blueprint (`render.yaml`)

```yaml
services:
  - type: web
    name: papertrail
    runtime: java
    buildCommand: ./mvnw clean package -DskipTests
    startCommand: java -jar target/papertrail-0.0.1-SNAPSHOT.jar
    healthCheckPath: /actuator/health
    envVars:
      - key: COGNEE_BASE_URL
        value: https://api.cognee.ai
      - key: COGNEE_API_KEY
        sync: false
      - key: SPRING_PROFILES_ACTIVE
        value: prod
```

---

## API Endpoints

PaperTrail exposes a REST API consumed by the frontend:

| Method | Endpoint | Description | Cognee op |
|--------|----------|-------------|-----------|
| `POST` | `/api/entries` | Log a new memory entry | `remember` |
| `GET` | `/api/entries` | List entries for a workplace | `recall` (chunks) |
| `PATCH` | `/api/entries/{id}` | Correct an entry | `improve` |
| `POST` | `/api/chat` | Ask a question about your memories | `recall` |
| `POST` | `/api/workplaces` | Create a new workplace dataset | `remember` (dataset) |
| `GET` | `/api/workplaces` | List workplaces | `GET /datasets` |
| `DELETE` | `/api/workplaces/{id}` | Delete all data for a workplace | `forget` |
| `DELETE` | `/api/account` | Delete all user data | `forget` (all) |
| `GET` | `/actuator/health` | Health check for Render | — |

### Example: Log entry

```json
POST /api/entries
{
  "workplaceId": "acme-corp",
  "content": "Manager made a comment about my appearance during standup today.",
  "occurredAt": "2026-03-15"
}
```

### Example: Chat recall

```json
POST /api/chat
{
  "workplaceId": "acme-corp",
  "message": "What happened with my manager in March?"
}
```

---

## Demo Script

**60-second hackathon demo:**

| Time | Action |
|------|--------|
| 0:00 | Ask ChatGPT: *"What happened at my job last month?"* → *"I don't know."* |
| 0:05 | Title card: *"Your AI woke up in Vegas."* |
| 0:10 | Open PaperTrail — show 2–3 pre-logged entries |
| 0:20 | Ask: *"What happened with my team lead in March?"* → PaperTrail recalls with dates |
| 0:35 | Correct: *"That was in a 1:1, not standup"* → memory updates |
| 0:45 | Click **Forget workplace** → data gone |
| 0:55 | *"PaperTrail. Because some context is too important to lose."* |

---

## Privacy & Limitations

PaperTrail handles sensitive personal data. We take that seriously.

| Principle | Implementation |
|-----------|----------------|
| **User owns data** | Your logs, your graph, your deletes |
| **Forget is real** | Deleting a workplace removes the Cognee dataset |
| **Minimal collection** | Only what you type — no GPS, no contacts scraping |
| **Honest scope** | Personal memory tool, not legal or HR advice |
| **AI disclosure** | See [AI Disclosure](#ai-disclosure) below |

Always read [Cognee Cloud's terms and privacy policy](https://platform.cognee.ai) before storing sensitive data in production.

---

## Hackathon Alignment

| Criterion | How PaperTrail addresses it |
|-----------|----------------------------|
| **Potential Impact** | Solves memory decay for real workplace experiences |
| **Creativity & Innovation** | Persistent personal memory, not another generic chatbot |
| **Technical Excellence** | Spring Boot + clean Cognee REST integration on Render |
| **Best Use of Cognee** | Full lifecycle: remember, recall, improve, forget |
| **User Experience** | Log → ask → forget — three screens |
| **Presentation Quality** | Before/after demo maps directly to hackathon theme |

**Required tech:** Cognee powers all memory.  
**Track:** Cognee Cloud (*Best Use of Cognee Cloud*).  
**Team size:** 1–4 members.

---

## AI Disclosure

Per hackathon rules, AI assistants were used in the development of this project:

- **Cursor / Claude** — architecture planning, README, boilerplate code
- **ChatGPT** — ideation and copy editing

All AI-assisted work is reviewed and understood by the team before submission.

---

## Roadmap

- [ ] Spring Boot project scaffold + Cognee WebClient service
- [ ] Entry logging (`remember`)
- [ ] Chat with recall (`recall` + `GRAPH_COMPLETION`)
- [ ] Entry correction (`improve`)
- [ ] Workplace forget (`forget`)
- [ ] Frontend UI
- [ ] Render deployment
- [ ] Demo video + hackathon submission

### Future (post-hackathon)

- User authentication (Spring Security + JWT)
- End-to-end encryption for entries at rest
- Mobile-friendly PWA
- Export memories as PDF before deletion
- Mentor mode — shared read-only memory with a trusted contact

---

## License

MIT License — see [LICENSE](LICENSE) for details.

---

<p align="center">
  <strong>PaperTrail</strong> — Where's my context? For the moments that matter.
</p>

<p align="center">
  Built with ☕ Java · 🌱 Spring Boot · 🧠 <a href="https://github.com/topoteretes/cognee">Cognee</a> · ☁️ <a href="https://render.com">Render</a>
</p>
