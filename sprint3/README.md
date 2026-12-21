# Sprint 3: idea and profile reporting

This folder contains a web/backend overlay for the application in `Dashbord/`
and a Flutter source overlay under `mobile/lib`. Copy each overlay into its
matching application paths to integrate the feature.

## What is included

- Members can report another member's idea from its three-dot menu or report a
  member from the profile page or author profile preview. Guests are asked to
  sign in; self-reporting is not allowed.
- Reports are stored in the shared `reports` collection with the existing
  dashboard reports. The staff dashboard can search and review profile reports
  alongside idea and reply reports, and can see the reporter's optional details.
- Reports require a reason and accept up to 1000 characters of optional context.
  A member can submit one report per target.
- Flutter has matching report actions in the post overflow menu and profile card.
  Supply the signed-in IDs and bearer token when opening a real profile:
  `ProfilePage(accessToken: token, currentUserId: me.userId, profileUserId: viewedUser.userId)`.

## API

- `POST /api/posts/{postId}/reports`
- `POST /api/users/{userId}/reports`

Both require a bearer token and accept `{"reason":"SPAM","details":"Optional context"}`.
The reason may be `SPAM`, `HARASSMENT`, `INAPPROPRIATE`, `MISLEADING`, or `OTHER`.
Existing admin report list/status routes continue to provide the moderation queue.

## Validation

Run the backend tests with
`mvn test -Dtest=ReportSubmissionServiceTest,AdminReportQueueTest` from
`Dashbord/backend`. Build the web client with `npm run build` from
`Dashbord/frontend-web`. The mobile source is under `mobile/lib`; this overlay
does not include a `pubspec.yaml`, so run Flutter analysis from the complete
mobile project when its existing dependencies are available. The reporting
code uses the already-present `http` package and adds no Flutter dependency.
