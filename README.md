# Bright Ideas

A platform to share, discover and discuss ideas. This project merges the work of the whole team
into one application:

| Part | Technology | Folder |
| --- | --- | --- |
| Web front end | React 19, Webpack, Babel, pure CSS, Lucide | `frontend-web/` |
| Mobile front end | Flutter 3 (Dart), Provider | `frontend-mobile/` |
| Back end (REST API) | Java 17, Spring Boot 3.4.2, Spring Security (JWT) | `backend/` |
| Database | MongoDB 8 | `docker-compose.yml` |

```
Browser (localhost:5173) ---+
                            +-- HTTP/JSON + Bearer token -->  Spring Boot (localhost:8080/api)  -->  MongoDB (localhost:27017)
Flutter app (phone) --------+
```

Web and mobile use the **same back end, the same accounts and the same messages**: a member who signs up on
the phone can sign in on the web, and the other way round.

## 1. Install once

- **JDK 17** (the team version; use it to avoid differences between computers)
- **Maven 3.9+** (or IntelliJ IDEA, which includes it)
- **Node.js 20.12+** with npm
- **Docker Desktop** (for MongoDB), or MongoDB Community Server installed locally
- **Flutter 3.19+** (only for the mobile app), with Android Studio (Android) or Xcode (iOS)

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

### Run the mobile app (Flutter)

Start the database and the back end first (terminals 1 and 2 above), then:

```bash
cd frontend-mobile
./setup-platforms.sh        # first time only: creates android/ and ios/, allows http to the local API, runs flutter pub get
flutter run                 # Android emulator or iOS simulator
```

| Where the app runs | API address (automatic) |
| --- | --- |
| Android emulator | `http://10.0.2.2:8080/api` |
| iOS simulator | `http://localhost:8080/api` |
| A real phone | your computer's address: `flutter run --dart-define=API_URL=http://192.168.1.20:8080/api` (same Wi-Fi; allow port 8080 in the firewall) |

On Windows without a shell, run the three commands inside `setup-platforms.sh` by hand
(`flutter create --project-name bright_ideas_mobile --org com.brightideas --platforms android,ios .`, add
`android:usesCleartextTraffic="true"` to `<application>` in `android/app/src/main/AndroidManifest.xml`, `flutter pub get`).
`cd frontend-mobile && flutter test` runs the sign-up rule tests.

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
cd ../frontend-mobile && flutter test      # sign-up rules, message merging
```
`MessagingFlowTest` (two members writing to each other, unread counters, a third member locked out) runs with the
MongoDB command above.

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
  components/   auth, feed, post, comments, profile, messages, panel, layout, common
  context/      session and shared state
  hooks/ config/ utils/ styles/
frontend-mobile/lib/
  main.dart     starts the app: splash, sign-in or inbox depending on the session
  config/       API address
  services/     api_client.dart (the only door to the back end), auth_api, messaging_api, token_store
  state/        AuthController (session), InboxController (conversation list)
  models/       Member, Conversation, Message
  screens/      login, register, home (inbox), chat, new chat
  widgets/ utils/ theme/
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
| `GET /conversations` | member | inbox: one row per conversation, newest first, with `other` (the person), `lastMessage`, `unreadCount` |
| `POST /conversations` `{ "userId" }` | member | opens the conversation with another member (created the first time, the same one afterwards) |
| `GET /conversations/contacts?search=` | member | members to write to (name or username starts with the search) |
| `GET /conversations/unread-count` | member | `{ "count" }`, for the badge |
| `GET /conversations/{id}/messages?since=&before=&limit=` | participant | oldest first. No parameter: latest 50. `since` (ISO time): everything from then on, that moment included. `before`: an older page |
| `POST /conversations/{id}/messages` `{ "body" }` | participant | send (1 to 2000 characters) |
| `POST /conversations/{id}/read` | participant | marks the conversation as read |

\* Drafts and private ideas are visible to their owner only.

MongoDB collections: `users`, `posts`, `comments`, `reactions`, `saved_posts`, `projects`,
`password_reset_tokens`, `conversations`, `messages`.

**Messages.** A conversation is private and has exactly two members; one pair of members has one conversation
(a unique `pairKey` index). Only the two members can read or write it, and anyone else gets `404`, so ids cannot be probed.
Unread counters are updated with atomic increments. Both front ends refresh by asking again every few seconds
(`since` + the message id to drop duplicates), which needs no extra server setup.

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
| (this step) | Mobile sign-up + messages | `frontend-mobile/` (sign-up, sign-in, inbox, chat), `MessagingController`/`MessagingService`, web Messages page |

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

## 8. Not built yet

Private workspace, group conversations, push notifications, sending files in messages, notifications, reputation page, gift shop, earning or sending credits,
settings, staff dashboard, and the text of the legal pages. These routes show a placeholder.

## 9. Before putting it online

- Set a long random `JWT_SECRET`, use `MAIL_MODE=smtp`, set `SEED_DEMO_DATA=false`, serve over HTTPS and
  protect MongoDB with a user and password.
- The token is kept in the browser's local storage (as in the reference); review this choice.
- Rate limits are kept in memory (one server only). The feed is ranked in memory, which suits a
  project of this size.
- Uploaded files are public to anyone who has their address, including files on private ideas.
- Messages refresh by polling (every 4 s in an open chat, 8 s for the inbox, 20 s for the badge). For instant delivery
  and notifications while the app is closed, add WebSocket (STOMP) and Firebase Cloud Messaging; the data model does not change.
- The mobile app allows plain `http` only for development (`setup-platforms.sh`). Remove `usesCleartextTraffic` and serve the API over HTTPS before publishing the app.
  The token is kept in the phone's secure storage (Keychain / Keystore).
- Spring Boot 3.4 no longer receives free updates (since the end of 2025). It was kept to match the
  reference; plan an upgrade.
