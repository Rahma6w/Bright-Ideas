# Bright Ideas — Backend

REST API of **Bright Ideas**, a platform to share, discover, discuss and develop ideas.
It serves the React web client (`localhost:3000`) and the Flutter mobile client.

Java 21 · Spring Boot 3.3 · Spring Security + JWT · Spring Data MongoDB · Maven

## Architecture

The code follows the logical architecture of the project: each layer only talks to the layer below it.

```
Client (React / Flutter)
        │  REST + JWT
        ▼
Security      Spring Security + JWT          security/
Controller    @RestController                controller/
Service       business logic                 service/        (ideas, reactions, comments, credits, badges)
Repository    Spring Data                    repository/
Entities      @Document                      entity/         (User, Idea, Comment, Reaction, ...)
        │                         │
        ▼                         ▼
   MongoDB                 External payment service   payment/
```

| Diagram box | Package | Notes |
| --- | --- | --- |
| Sécurité (Spring Security + JWT) | `security` | Stateless. `JwtAuthFilter` reads `Authorization: Bearer ...`; `SecurityConfig` lists public and protected routes and CORS. |
| Controller (`@RestController`) | `controller` | Thin: validates input, calls one service, returns a DTO. |
| Service (ideas, reactions, credits, badges) | `service` | All business rules. `FeedRanking` holds the ranking and search rules (pure, unit-tested). |
| Repository (Spring Data) | `repository` | `MongoRepository` interfaces plus custom fragments for atomic updates (`$inc`, conditional debit). |
| Entities (User, Post, Comment...) | `entity` | `@Document` classes. The diagram's `Post` is called `Idea`, as in the frontend. |
| Serveur SGBD | MongoDB | Chosen instead of PostgreSQL, so entities use `@Document` / `MongoRepository` rather than `@Entity` / JPA. The layers are unchanged. |
| Service de paiement externe | `payment` | `PaymentGateway` interface, a mock implementation, and a signed webhook. |

Other packages: `dto` (request and response records), `mapper`, `exception` (one JSON error format), `config`.

## Run it

Requirements: JDK 21, Maven 3.9+, and MongoDB (Docker is the easiest way).

```bash
docker compose up -d        # MongoDB on localhost:27017
mvn spring-boot:run         # API on http://localhost:8080
mvn verify                  # compile + unit tests
```

On first start with an empty database, demo data is loaded (the same users and ideas as the frontend mock data).
Sign in with **`jamie-park@example.com` / `password123`** (every demo account uses that password).

### Configuration

All settings are in `src/main/resources/application.yml` and can be overridden with environment variables.

| Variable | Default | Purpose |
| --- | --- | --- |
| `MONGODB_URI` | `mongodb://localhost:27017/bright_ideas` | Database |
| `JWT_SECRET` | dev value | HMAC key, **at least 32 characters** |
| `JWT_EXPIRATION_MINUTES` | `1440` | Token lifetime |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:3000` | Comma-separated list of allowed web origins |
| `PAYMENT_PROVIDER` | `mock` | `mock` uses the built-in fake gateway |
| `PAYMENT_WEBHOOK_SECRET` | dev value | Shared secret that signs payment webhooks |
| `PAYMENT_MOCK_AUTO_CONFIRM` | `true` | Mock gateway: mark purchases as paid at once |
| `SEED_ENABLED` | `true` | Load demo data when there are no users |

**Production:** run with `SPRING_PROFILES_ACTIVE=prod`. The app then refuses to start if `JWT_SECRET` or
`PAYMENT_WEBHOOK_SECRET` still have their `dev-only` defaults, or if `SEED_ENABLED` is true.

## API

Base path `/api`. Errors use one JSON format (`{ "status", "title", "detail", ... }`; validation errors add an `errors` map).
Routes marked **public** work without a token (the viewer-specific fields are then empty).

### Authentication

| Method | Route | Description |
| --- | --- | --- |
| POST | `/auth/register` | `{ email, password (8–72), name }` → `201` `{ token, tokenType, expiresAt, user }`. New accounts get 50 credits. |
| POST | `/auth/login` | `{ email, password }` → same response |

Send the token on every protected call: `Authorization: Bearer <token>`.

### Ideas, reactions, replies

| Method | Route | Frontend function | Description |
| --- | --- | --- | --- |
| GET | `/ideas/feed` | `getFeedPage` | **public.** Query: `sort` (hot, new, top), `timeRange` (today, week, month, all), `category` (All, Tech, Art...), `search`, `offset`, `limit` (max 50). Returns `{ items, total, hasMore }`. |
| GET | `/ideas?ids=a,b,c` | `getIdeasByIds` | **public.** Same order as the ids; unknown ids skipped. |
| GET | `/ideas/{id}` | | **public** |
| POST | `/ideas` | "Share an idea" | `{ title (≤140), description (≤1000), category, media? }` → `201` |
| PUT | `/ideas/{id}/reaction` | `toggleReaction` | `{ "type": "fire" \| "ice" }`. Sets or switches the reaction. Returns the updated idea. |
| DELETE | `/ideas/{id}/reaction` | `toggleReaction` | Removes the reaction. Returns the updated idea. |
| PUT / DELETE | `/ideas/{id}/save` | `toggleSave` | Save / unsave (idempotent, `204`) |
| GET | `/ideas/{id}/comments?limit=50` | `getComments` | **public.** Latest replies, oldest first. |
| POST | `/ideas/{id}/comments` | `createComment` | `{ "body": "..." }` (≤1000) → `201`. The author is the signed-in user. |
| GET | `/topics` | `getTopics` | **public** |

`media` is `{ "type": "image" \| "video", "src", "poster"?, "alt"? }`. URLs must be `http(s)://` or start with a single `/`.
There is no file upload endpoint yet: media is referenced by URL.

### Users

| Method | Route | Frontend function | Description |
| --- | --- | --- | --- |
| GET | `/me` | `getCurrentUser` | Profile with `email`, `credits`, `badges` |
| GET | `/me/saved` | Saved page | Saved ideas, most recent first |
| GET | `/users/{id}` | `getUserProfile` | **public** |
| GET | `/users/top-contributors?limit=3` | `getTopContributors` | **public**, highest reputation first |

### Credits and payments

| Method | Route | Description |
| --- | --- | --- |
| GET | `/credits` | Balance and latest transactions |
| GET | `/credits/packs` | Packs on sale (`starter`, `plus`, `pro`) |
| POST | `/credits/purchase` | `{ "packId": "plus" }` → `201` payment with `status` (`pending`, `paid`, `failed`) |
| GET | `/credits/payments` | Payment history |
| POST | `/ideas/{id}/spark` | `{ "amount": 1–1000 }`: gives credits to the idea's author. `402` when the balance is too low. |
| POST | `/payments/webhook` | Called by the payment service, signed (see below) |

### Response shapes

They match the frontend's data model. Fields added for the signed-in viewer are marked *(new)*.

```
User     { id, name, avatar, bio, reputation, badges: [{ id, label, description }] }   // badges (new)
Idea     { id, author: User, category, createdAt, title, description,
           media: null | { type, src, alt } | { type: 'video', src, poster, alt },
           reactions: { fire, ice }, replyCount,
           myReaction: 'fire' | 'ice' | null,                                           // (new)
           saved: boolean }                                                             // (new)
Comment  { id, ideaId, author: User, body, createdAt }
```

## Business rules

**Feed ranking** (identical to the frontend's `utils/ranking.js`):

```
engagement = fire + ice + 2 × replies
hot score  = engagement / (age in hours + 2) ^ 1.5
```

- **Hot**: highest hot score. **New**: latest first. **Top**: highest engagement. Ties go to the newer idea.
- Time ranges are rolling windows: today = 24 h, week = 7 days, month = 30 days.
- Search ignores case and accents; every word must appear in the title, description, author name or category.
- `new` and `top` are sorted and paginated by MongoDB. `hot` depends on the current time, so the matching ideas are
  ranked in memory. This is fine for thousands of ideas; precompute a score if the catalogue grows much larger.

**Reactions**: one active reaction per user and idea (unique index). Counters are stored on the idea and updated atomically.
The author earns 1 reputation per reaction received (not for reacting to their own idea).

**Reputation**: +5 for sharing an idea, +1 per reaction received, +2 per reply received.

**Badges** (`BadgeService`, never removed): First idea, Idea maker (5 ideas), Conversationalist (10 replies),
Crowd favourite (an idea reaching 100 engagement), Generous spark (gave credits), Rising star (1,000 reputation).

**Credits**: a debit can never make a balance negative (conditional atomic update). Every change is recorded in a ledger.

## Payments

Purchases go through the `PaymentGateway` interface:

1. `POST /credits/purchase` stores a `pending` payment and asks the gateway for a checkout session.
2. The user pays on the provider's page (`checkoutUrl`).
3. The provider calls `POST /payments/webhook`. The credits are added **only** when the status is `paid`.
   A payment is settled once, so webhook retries never grant credits twice.

The default `MockPaymentGateway` moves no money. With `PAYMENT_MOCK_AUTO_CONFIRM=false`, purchases stay `pending`
until you call the webhook yourself:

```bash
BODY='{"providerReference":"mock_...","status":"paid"}'      # providerReference is stored on the payment
SIG=$(printf '%s' "$BODY" | openssl dgst -sha256 -hmac "$PAYMENT_WEBHOOK_SECRET" | awk '{print $2}')
curl -X POST http://localhost:8080/api/payments/webhook \
  -H "Content-Type: application/json" -H "X-Signature: $SIG" -d "$BODY"
```

To plug in a real provider, add a bean that implements `PaymentGateway`, set `PAYMENT_PROVIDER` to anything other
than `mock` (this switches the mock gateway off), and configure the provider to send signed webhooks (HMAC-SHA256 of the raw body, hex, in `X-Signature`).

## Connecting the React frontend

Replace the bodies of the service functions and keep their names and return shapes, as the frontend README explains.

```js
// src/services/apiClient.js
const API_URL = 'http://localhost:8080/api';

export async function api(path, { method = 'GET', body, params = {} } = {}) {
  const url = new URL(API_URL + path);
  Object.entries(params).forEach(([key, value]) => url.searchParams.set(key, value));
  const token = localStorage.getItem('token');
  const response = await fetch(url, {
    method,
    headers: {
      ...(body && { 'Content-Type': 'application/json' }),
      ...(token && { Authorization: `Bearer ${token}` }),
    },
    body: body && JSON.stringify(body),
  });
  if (!response.ok) {
    const problem = await response.json().catch(() => ({}));
    throw new Error(problem.detail ?? response.statusText);
  }
  return response.status === 204 ? null : response.json();
}
```

| Frontend function | Call |
| --- | --- |
| `getFeedPage({ sort, timeRange, category, search, offset, limit })` | `api('/ideas/feed', { params: { sort, timeRange, category, search, offset, limit } })` |
| `getIdeasByIds(ids)` | `ids.length ? api('/ideas', { params: { ids: ids.join(',') } }) : []` |
| `getTopics()` | `api('/topics')` |
| `getComments(ideaId)` | `api(\`/ideas/${ideaId}/comments\`)` |
| `createComment({ ideaId, body })` | `api(\`/ideas/${ideaId}/comments\`, { method: 'POST', body: { body } })` |
| `getCurrentUser()` | `api('/me')` |
| `getUserProfile(id)` / `getTopContributors()` | `api(\`/users/${id}\`)` / `api('/users/top-contributors')` |

Things to adjust in the frontend:

- **Reaction counts already include the viewer's own reaction.** The mock data excluded it, so `useReactions` adds `+1`
  for the active reaction. Remove that addition: use `idea.reactions` as is and `idea.myReaction` for the active button.
  Send the change with `PUT /ideas/{id}/reaction` (or `DELETE` to remove it) and replace the idea with the response.
- Same idea for **saved** ideas: read `idea.saved`, call `PUT` / `DELETE /ideas/{id}/save`, and load the Saved page from `GET /me/saved`.
- **Reply counts**: `replyCount` includes replies written by the viewer, so the `+ added.length` in `useComments` should go.
- **Sign in**: call `POST /auth/login`, keep the returned `token` (the example uses `localStorage`; an httpOnly cookie
  is safer but needs backend changes) and render the login page before the feed.
- **Avatars**: accounts created through `/auth/register` have no avatar (`null`), which shows a broken image in `Avatar.jsx`.
  Add a default image or a fallback in that component.

## Tests

```bash
mvn verify
```

Unit tests cover the ranking and search rules (`FeedRankingTest`), JWT creation and validation (`JwtServiceTest`)
and the webhook signature (`WebhookSignatureTest`). They need no database.

## Known limitations and next steps

- No MongoDB transactions: operations that touch several documents (a purchase, a spark) are made of atomic steps
  but are not one transaction. Transactions need a MongoDB replica set.
- No rate limiting on `/auth/login` and `/auth/register`.
- No file upload for idea media, no email verification, no password reset.
- No endpoints yet for the Messages, Notifications, Private workspace, Gift shop and Staff dashboard pages
  (the `STAFF` role already exists for the latter).
- Add integration tests (Testcontainers with MongoDB) before relying on the repositories in production.

## Project structure

```
src/main/java/com/brightideas/
  BrightIdeasApplication.java
  config/       AppProperties, SecretsGuard, DevDataSeeder
  security/     SecurityConfig, JwtService, JwtAuthFilter, RestSecurityErrorHandler, AuthenticatedUser
  controller/   Auth, Idea, Reaction, Comment, SavedIdea, User, Topic, Credit, PaymentWebhook
  service/      Auth, Idea, Reaction, Comment, SavedIdea, User, Topic, Credit, Badge, FeedRanking
  repository/   one per entity, plus custom fragments (IdeaRepositoryCustom, UserRepositoryCustom, ...)
  entity/       User, Idea, Comment, Reaction, SavedIdea, Payment, CreditTransaction + enums
  payment/      PaymentGateway, MockPaymentGateway, PaymentConfig, WebhookSignature
  dto/  mapper/  exception/
src/main/resources/application.yml
src/test/java/...
```
