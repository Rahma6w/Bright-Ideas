# Bright Ideas

A platform to share, discover and discuss ideas. This project merges the work of the whole team
into one application:

| Part | Technology | Folder |
| --- | --- | --- |
| Web front end | React 19, Webpack, Babel, pure CSS, Lucide | `frontend-web/` |
| Back end (REST API) | Java 17, Spring Boot 3.4.2, Spring Security (JWT) | `backend/` |
| Database | MongoDB 8 | `docker-compose.yml` |

```
Browser (localhost:5173)  --HTTP/JSON + Bearer token-->  Spring Boot (localhost:8080/api)  -->  MongoDB (localhost:27017)
```

## 1. Install once

- **JDK 17** (the team version; use it to avoid differences between computers)
- **Maven 3.9+** (or IntelliJ IDEA, which includes it)
- **Node.js 20.12+** with npm
- **Docker Desktop** (for MongoDB), or MongoDB Community Server installed locally

## 2. Run the project

All commands start from the project folder. Use three terminals.

**First time only:** copy `.env.example` to `.env`
(`copy .env.example .env` on Windows, `cp .env.example .env` on macOS/Linux).
To sign in with the demo members, set `DEMO_PASSWORD` in `.env` **before the first start**
(for example 8+ characters with a letter and a digit).

```bash
# Terminal 1 - database
docker compose up -d

# Terminal 2 - back end (wait for "Started BrightIdeasApplication")
cd backend
mvn spring-boot:run

# Terminal 3 - front end
cd frontend-web
npm install
npm start
```

Open **http://localhost:5173**.

- Create your own account, or sign in as `alex@example.test` / `jamie@example.test` with your `DEMO_PASSWORD`.
- Without an account, choose **Enter without an account** to read public ideas.
- **Forgot password:** with `MAIL_MODE=log`, the reset link appears in the back-end terminal.
- **Empty the database** (to seed it again): `docker compose down -v`, then `docker compose up -d`.

### Tests

```bash
cd backend
mvn test                                   # ranking rules
# also run the sign-up / publish flow against a running MongoDB (it empties that test database):
#   macOS/Linux:        MONGODB_TEST_URI=mongodb://localhost:27017/bright_ideas_test mvn test
#   Windows PowerShell: $env:MONGODB_TEST_URI="mongodb://localhost:27017/bright_ideas_test"; mvn test
cd ../frontend-web && npm run build        # production build in frontend-web/dist
```

### If something fails

| Symptom | Fix |
| --- | --- |
| Back end stops with a MongoDB connection error | Start the database (`docker compose up -d`) and check `MONGODB_URI` |
| "We can't reach the server" in the browser | The back end is not running, or `API_URL` is wrong (`frontend-web/.env`) |
| Calls blocked by CORS | Open the site on port 5173, or add your address to `CORS_ALLOWED_ORIGINS` |
| Port 8080, 5173 or 27017 already in use | Close the other program (for example a teammate's old project) |
| `JWT_SECRET must be at least 32 characters long` | Use a longer secret, or leave it empty for local work |

## 3. Folder structure

```
backend/src/main/java/com/brightideas/
  config/       security, uploads, demo data
  controller/   REST endpoints and error format
  dto/          request and response records
  entity/       MongoDB documents and enums
  repository/   MongoDB queries
  service/      business rules
frontend-web/src/
  api.js        every call to the back end goes through here
  pages/        one file per screen
  components/   auth, feed, post, comments, profile, panel, layout, common
  context/      session and shared state
  hooks/ config/ utils/ styles/
```

## 4. API

Base address: `http://localhost:8080/api`. Members send `Authorization: Bearer <token>`.
Errors always look like `{ "message": "...", "errors": { "field": "..." } }`.

| Method and path | Who | Purpose |
| --- | --- | --- |
| `POST /auth/register`, `POST /auth/login` | anyone | returns `{ token, user }` |
| `POST /auth/forgot-password`, `POST /auth/reset-password` | anyone | password reset |
| `GET /auth/me` | member | own account |
| `GET /feed?sort=&timeRange=&category=&search=&offset=&limit=` | anyone | ranked home feed |
| `GET /topics`, `GET /contributors` | anyone | side panel |
| `POST /posts`, `PUT /posts/{postId}`, `POST /posts/{postId}/publish`, `DELETE /posts/{postId}` | owner | create and manage ideas |
| `GET /posts/mine` | member | own drafts and ideas |
| `GET /posts/{postId}` | anyone* | one idea |
| `GET /posts/{postId}/comments` / `POST` | anyone* / member | replies |
| `PUT /posts/{postId}/reaction` `{ "type": "FIRE" \| "ICE" }`, `DELETE` | member | reaction |
| `PUT /posts/{postId}/save`, `DELETE`, `GET /saved` | member | saved ideas |
| `POST /media` (multipart field `file`) | member | upload, returns `{ url }` |
| `GET /users/{userId}` and `/posts`, `/comments`, `/supporting`, `/projects` | anyone | profile page |
| `PUT /users/me` | member | edit own profile |
| `POST /projects`, `DELETE /projects/{projectId}` | owner | "On the workbench" |

\* Drafts and private ideas are visible to their owner only.

MongoDB collections: `users`, `posts`, `comments`, `reactions`, `saved_posts`, `projects`,
`password_reset_tokens`.

## 5. Team conventions

Mariem's post-creation module is the reference. Follow it in new code.

- Java 17, Spring Boot 3.4.2, package `com.brightideas`, the layers listed above.
- Names: an idea is a **Post** in code (`Post`, `postId`, `/api/posts`); a person is a **User**
  (`userId`, `name`). The screens may still say "idea".
- Enums are shared and written in capitals: `Category`, `Visibility`, `PostStatus`, `Role`,
  `AccountStatus`, `ReactionType`, `ProjectType`. If one changes, update `frontend-web/src/config/`.
- Requests and responses are Java records in `dto/`. Never return an entity from a controller.
- The signed-in user comes from the token, never from the request body.
- The front end calls the back end only through `src/api.js`.
- One Git repository, one branch per feature, merge through a pull request after a teammate's review.

## 6. Where each part went

| Teammate | Their part | In the merged project |
| --- | --- | --- |
| Mariem | Post creation (reference) | `PostController`, `PostService`, `MediaController`, the "Share an idea" page |
| Chahd | Registration | `/auth/register` with username, field errors, signed in right after sign-up |
| Elaa | Authentication | sign-in screens, guest mode, password reset, rate limits, old tokens rejected after a reset |
| Rahma | Home feed | base of `frontend-web/`; the feed, replies, reactions and saves now have a back end |
| Hatem | Profile | profile page, edit profile, workbench projects, activity tabs |

## 7. Changes made while merging (tell your teammates)

- **Database:** H2 and PostgreSQL replaced by MongoDB, so ids are now text instead of numbers.
- **Sign-in:** one method, Mariem's JWT. Session cookies and the CSRF call are gone, and so is the
  temporary `/api/dev/token` endpoint. A guest is simply someone who is not signed in.
- **Roles:** `USER` and `ADMIN`.
- **Categories:** Mariem's list. Art and Music became *Art & culture*; Sport became *Community*;
  Science became *Environment*; Medicine became *Health*.
- **Front end:** one application. It uses Webpack (the home-feed requirement excluded Vite), while
  `api.js`, the `frontend-web` folder name, the token key and port 5173 follow the reference.
  Hatem's TypeScript screens were rewritten in JavaScript.
- **Look:** one font and colour set (Instrument Sans) on every screen.
- **Language:** English everywhere.
- **Demo data:** profile counters are now calculated from real documents.

## 8. What the application contains (Sprint 2)

Ideas (create, edit, private or public, images and videos), home feed (Hot, New, Top), Fire and Ice reactions,
replies, saved ideas, profiles with a workbench (portfolio), badges and reputation, reports, credits ("Sparks")
with a simulated payment, a gift shop, private and group messaging, live notifications, a team space for each
idea (whiteboard, task board, notes), settings (change password, download data, delete account), French and
English, light and dark mode, and a staff dashboard (reports, accounts, publications, statistics).
The mobile app (Flutter) has every member feature. The staff dashboard is on the web, plus a short "Staff tools" screen on mobile.
Not planned: Arabic, repost, creating badges from the admin page.

## 9. Before putting it online

- Set a long random `JWT_SECRET`, use `MAIL_MODE=smtp`, set `SEED_DEMO_DATA=false`, serve over HTTPS and
  protect MongoDB with a user and password.
- The token is kept in the browser's local storage (as in the reference); review this choice.
- Rate limits are kept in memory (one server only). The feed is ranked in memory, which suits a
  project of this size.
- Uploaded files are public to anyone who has their address, including files on private ideas.
- Spring Boot 3.4 no longer receives free updates (since the end of 2025). It was kept to match the
  reference; plan an upgrade.

## 10. Mobile app (Flutter)

```bash
cd frontend-mobile
flutter pub get
flutter run                                   # Android emulator (it reaches the computer at 10.0.2.2)
flutter run --release --dart-define=API_URL=http://YOUR_COMPUTER_IP:8080/api    # a real phone, same Wi-Fi
```

On Windows, allow the API through the firewall once (PowerShell as administrator):
`New-NetFirewallRule -DisplayName "Bright Ideas API" -Direction Inbound -LocalPort 8080 -Protocol TCP -Action Allow`

## 11. Testing the live features (messages, notifications, team space)

They need two signed-in members at the same time, on **one** running back end.

- **Same computer:** open the site in a normal window and in a private window, and sign in as two different members.
- **Several computers:** one computer runs MongoDB, the back end and the web app; the others open `http://HOST_IP:5173`.
  On the host, start the back end with `CORS_ALLOWED_ORIGINS=http://HOST_IP:5173` and the web app with
  `API_URL=http://HOST_IP:8080/api` (PowerShell: `$env:API_URL="http://HOST_IP:8080/api"; npm start -- --host 0.0.0.0`).
- A phone running the Flutter app can join the same back end (section 10).

Test accounts: the demo members `alex@example.test` and `jamie@example.test` (password = `DEMO_PASSWORD` from `.env`),
and the staff account `staff.admin@example.test` / `StaffAdmin2026` (development only, set `DEV_ADMIN=false` before any real deployment).

## 12. Project follow-up

- Code: https://github.com/Rahma6w/Bright-Ideas (branches `feature/*`, `sprint-2/integration`, `main`)
- Plan, tasks, burndown, bugs and decisions: https://docs.google.com/spreadsheets/d/1hKY7tXnrBH3VbtC7_uY819JEPtaJaP-HlCK5cvfDlhg
