# Sparks (Credits + Gifts): what this adds

## New files (only yours)
- gift pictures: frontend-web/public/assets/gifts/*.png and frontend-mobile/assets/gifts/*.png
- backend/src/main/java/com/brightideas/credits/*  (catalog, ledger, service, controller, gift boosts)
- backend/src/test/java/com/brightideas/credits/CreditsServiceTest.java
- frontend-web: pages/CreditsPage.jsx, pages/GiftShopPage.jsx, components/credits/*, hooks/useCredits.js, config/gifts.js, styles/credits.css
- frontend-mobile/lib: models/credits.dart, screens/credits_screen.dart, screens/gift_shop_screen.dart, widgets/gift_sheet.dart, widgets/gift_tiers.dart, test/credits_test.dart

## Shared files touched (small edits, list for the merge)
- backend: FeedRanking.java (Candidate got a `boost`), FeedService.java (adds gifts to the ranking), UserRepository.java (+findByUsername), FeedRankingTest.java (+2 tests), PostResponse.java + PostAssembler.java (each idea now carries `gifts` and `boost`, shown under the idea)
- web: api.js (+5 methods), App.jsx (+2 routes), main.jsx (+1 css), Header.jsx / CreditsCard.jsx ("credits" -> "Sparks"), PostActions.jsx (Gift button + gift chips), PostCard.jsx (Trending badge), ReactionButtons.jsx + idea.css (flame icon, Fire and Ice effects)
- mobile: bright_ideas_api.dart (+5 methods), user.dart (withCredits), session_controller.dart (updateCredits), post.dart (gifts, boost), post_card.dart (Trending badge), post_actions_bar.dart (Gift chip + gift chips), profile_tab.dart (Sparks / Gift shop buttons), pubspec.yaml (assets/gifts/)

## API
GET /api/credits/catalog | GET /api/credits/summary | POST /api/credits/purchase {packId}
POST /api/credits/gifts {gift, postId | recipientUsername, note?} | GET /api/credits/posts/{postId}/gifts
Not enough Sparks -> HTTP 402. Free gift twice on the same idea -> 409. Free gift limit (5/day) -> 429.

## Run the tests (on your PC)
cd backend && mvn test            (CreditsServiceTest + FeedRankingTest need no database)
cd frontend-web && npm run build
cd frontend-mobile && flutter test

## Badges x Sparks (added after the first version)
- **Gift badges** (Hatem's `BadgeService`): Kind Spark / Generous Heart (gifts sent: 1, 10) and Noticed / Crowd Favorite (gifts received: 1, 10). `CreditsService.sendGift` asks `BadgeService.refresh` for the sender and the receiver after each gift. Gifts to an idea and gifts to a member both count.
- **New Thinker**: earned when the profile has both a photo and a bio (`ProfileService.update` refreshes badges).
- **Choose which badges to show**: `PUT /api/users/me/badges/display` with `{ "badges": ["Kind Spark"] }` (up to 3, earned only; empty = show all). The profile uses `User.shownBadges()`. Pin button on the Reputation page.
- Not done: the same pin button in the Flutter reputation page.

## Later additions (v3)
- Gift statistics card on the staff dashboard (`AdminOverview.GiftStats`, `GiftStats.jsx`).
- English/French on the web: language button in the header, English text is the key, French lines in `frontend-web/src/i18n/fr.js` (needs `npm install`: i18next, react-i18next).
- Real-time messaging: `GET /api/conversations/stream` (Server-Sent Events, `MessageStream`), web client `hooks/useMessageStream.js`.
- Group messaging: `POST /api/conversations/groups`, `Conversation.group/title/ownerId`, "New group" on the Messages page.
- "Realise an idea": `RealisationController` (`/api/posts/{id}/realisation`), `Realisation` entity, "Build with a team" button on your own ideas (creates a team group chat, then "Mark as realised").

## Elaa's parts ported into the main app (v4)
- Staff dashboard: "Members" table (search, filter, suspend / reactivate) and "Ideas" table (search, filter, hide / restore). Backend: `AdminManagementController` / `AdminManagementService` under `/api/admin/users` and `/api/admin/posts`. Hiding an idea sets its status to HIDDEN (the feed already ignores hidden ideas).
- Settings page with "Delete my account" (password + the word DELETE). Backend: `POST /api/account/delete` (`AccountService`). The account is erased and anonymised (status DELETED), its ideas are removed from the feed, saved ideas and workbench projects are deleted. The row is kept so old comments and gifts never point to a missing user.
- Not ported: her password-reset module (the app already has one), her separate Flutter/React login apps, her JUnit tests (they target the `ideaworkshop.auth` package).

## v5: the rest of the app
- **Staff history:** every suspension, reactivation, hide/restore, report decision and badge decision is logged (`AdminAction`, `GET /api/admin/history`) and shown in the "Staff history" table of the dashboard (and the History tab on mobile).
- **Video upload:** MP4, WebM and MOV (up to 50 MB) in `MediaStorageService`, `MediaUrls`, the share form and the idea card.
- **Reports (Hatem + Rahma merged):** one `Report` entity for ideas, replies and profiles (+ `details`). Member side renamed `ReportSubmissionController` / `ReportSubmissionService` / `ReportSubmissionRequest`; staff side stays in `AdminService`. "Report idea" menu on every idea card, "Report profile" on profiles (web) and "Report idea" on mobile.
- **Mobile (Flutter), merged into one app (`frontend-mobile`, Rahma's base):** create / edit idea with camera, gallery and video; "My ideas" inside the profile with edit and delete; edit profile with photo; badges screen with the pin button; messages (private + group) with real-time updates; staff tools; settings (English/French, dark mode, delete account); report sheet. **None of this could be compiled here: run `flutter pub get` and `flutter analyze` first.**
- **Mobile, completed:** other members' profiles (tap an author's picture; write to them or report them), workbench (view, and add/remove on your own profile), forgot-password / reset screens, and "Build with a team" in My ideas. Still untested: run `flutter pub get` and `flutter analyze`.
- **v7:** "Who reacted" and "Gift givers" lists on every idea (web + mobile), profile stats (ideas, likes received, supporting, replies), live notifications (likes, replies, gifts, team invites, staff hiding/restoring an idea) with a bell and a Notifications page (web + mobile). New backend: `Notification`, `NotificationService`, `EngagementService`, `EngagementController`, `MessageStream.publishEvent`. The workbench button is now "Add to the workbench". Untested: backend and Flutter compile.

## v8 — Team space, richer notifications and settings
- **Team space** (replaces "Private workspace"): every idea built "with a team" gets a shared space with a sticky-note whiteboard (drag, edit, colours), a To do / Doing / Done task board, one page of shared notes, the member list, the team chat and "Mark as realised". It refreshes every few seconds (simple polling, no live editing).
  - Backend: `TeamItem`, `TeamNote` entities; `TeamSpaceService`; `TeamSpaceController` (`GET /api/teams`, `GET /api/teams/{postId}`, `POST/PATCH/DELETE /api/teams/{postId}/items`, `PUT /api/teams/{postId}/note`). Only the idea's author and the team members can open it (404 otherwise).
  - Web: `pages/TeamSpacePage.jsx`, `components/team/*`, `styles/team.css`. Mobile: `screens/team_space_screen.dart`, drawer entry "Team space".
- **Notifications:** tabs (All activity / Unread / Team invitations) and an "Open team space" button on team invitations (web); tapping a team notification opens the team space (mobile).
- **Settings:** account details (name, username, email), change password (`POST /api/account/password`, signs the member out everywhere), download my data (web), sign out, delete account. Email is also shown on your own profile card.
- **Fix:** duplicate keys in the mobile French strings map (Dart refuses duplicate keys in a const map).
