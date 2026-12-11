**Latest changes (December 2, 2026):** See [RELEASE_NOTES_2026-12-02.md](Notes/RELEASE_NOTES_2026-12-02.md) and the update section at the bottom of this README.

# Latest update: club pages, private club manager workspace and visible appearance toggle

This update is based on `CougarCommons-SE370-registration-dark-mode-update.zip` and preserves its Java package, `data/cougarcommons.mv.db` configuration, login and student/site/club role model.

**What changed**
- `/clubs` is the public club directory. `/clubs/{clubId}` displays each club's public posts, members-only posts to club members, and **all club events to everyone**, even logged-out visitors. Public club posts appear on `/posts` and link directly back to the club.
- Club event creation (including publication of a public event) requires **the creator to belong to the club**. Creating a non-club campus event is still available to any signed-in student. A preexisting club event marked `MEMBERS` is now treated as viewable by everyone; newly created club events are stored `PUBLIC`. Members-only **posts** remain private.
- `/manage/clubs` is the hidden-to-ordinary-users club manager index. It is visible in navigation **only** for students who are `LEADER` or `ADMIN` in at least one club. `/clubs/{clubId}/manage` requires a leader/admin role **in that particular club**, checked in the server-side service as well as the controller.
- Club managers can record income and expenses (`GroupFinance` ledger), view their club's financial history/balance, moderate their club's posts with logged reasons, and remove members. Club leaders (not club admins) can assign club roles and transfer leadership. Removing the leader is not allowed before transferring leadership.
- Site admins retain `/admin` and its site-wide moderation and role management. Being a club manager **does not** grant site-wide permissions; being a site admin alone does not give access to a club's financial ledger unless also assigned as a club manager.
- The **dark/light toggle is now a high-contrast, permanently labeled `☾ Dark mode` / `☀ Light mode` control in the TOP BLUE UTILITY STRIP** above the main navigation, including mobile widths. Its JS and CSS include a version query to force browsers to load the new assets. Preference is saved in the current browser's localStorage (`cougarCommonsTheme`). If you do not see it, confirm you're serving this extracted version and hard-refresh with `Ctrl+Shift+R`.

**Database change:** adds one new table, `group_finances`, with `financeId`, `club_id`, `entered_by_user_id`, `entry_type`, `amount`, `description`, `occurred_on`, and `created_at`. No existing account, membership, announcement or event table is intentionally deleted. Finance entries are append-only in this version to preserve a transparent history; corrections can be recorded as offsetting entries. This is club bookkeeping, not payments, a bank connection, or a production-grade accounting system.

**Upgrade safely**
1. Stop all running project instances with `Ctrl+C`.
2. Back up the entire old `data/` folder (especially `cougarcommons.mv.db`).
3. Extract this ZIP. It contains `CougarCommons-SE370` with `build.gradle` and `gradlew.bat` at its root.
4. Copy the backed-up `data/` into that folder, or update files in the original folder without deleting `data/`. Run from the project root (the relative H2 database path depends on your working directory).
5. In VS Code's PowerShell terminal, run `./gradlew.bat clean test` then `./gradlew.bat bootRun`. Open `http://localhost:8080`.
6. If you have an existing `SITE_ADMIN` test login, open `/clubs/{clubId}`, assign a student the `LEADER` role, then sign in as that leader. Club manager navigation appears. To create your first local test site admin, use the development bootstrap procedure farther below.

**Suggested end-to-end tests:** visitor views a club event; outsider cannot publish on club; member publishes club event; member publishes `PUBLIC` and `MEMBERS` club posts; only the public post appears to an outsider; club `ADMIN` sees the manager page and records expenses; regular `MEMBER` cannot access its URL or its finance service; club `LEADER` assigns roles; club `ADMIN` removes ordinary member and moderates club post; neither can access site `/admin`; browser theme persists after refresh.

---

# Cougar Commons — SE370 Student Community + Club Moderation

A working *local prototype* of a CSUSM-inspired student community portal, rebuilt from your original `Real CCC/demo` Spring Boot project. The Java package and Gradle wrapper are retained; the plain-text `Hello World` controllers have been replaced by MVC pages, business services, and a local database.


## NEW: club members, group leaders, site administration, and moderation

This iteration extends the original student starter **without replacing its Gradle wrapper, domain naming, account model, or H2 connection**. It adds:

- Club-specific pages that show public posts to visitors, **members-only posts/events to members**, and a **member roster** (names and club roles only) visible to club members and site administrators.
- Club membership roles: `MEMBER`, `ADMIN`, `LEADER` stored on each `GroupParticipant`. A student can have different roles in different clubs.
- Site role: `STUDENT` or `SITE_ADMIN`, stored on the `Student` entity; normal registration always starts at `STUDENT`.
- Club leaders can appoint/demote club admins and transfer leadership. Club admins and leaders can remove posts **from their own club**; site admins can remove any post.
- Site admin console at **`/admin`** to view student accounts, grant/revoke site administrator access, link to club role-management pages, review all posts, and view a moderation audit log.
- Moderation removal records the actor, original post ID, target author ID, club ID, timestamp, and removal reason in `moderation_actions`. Posts are permanently deleted; **audit records remain**.
- CSRF-protected POST actions and permissions enforced in the Java service layer, **not just hidden buttons**.
- A fix for the previous version's public-post/event publishing check.

### Role capabilities

| Action | Guest | Student (non-member) | Club member | Club admin | Club leader | Site admin |
| --- | :---: | :---: | :---: | :---: | :---: | :---: |
| See public posts/events | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |
| See a club's member roster | — | — | ✓ | ✓ | ✓ | ✓ |
| See members-only posts/events | — | — | ✓ | ✓ | ✓ | ✓ |
| Post to joined club | — | — | ✓ | ✓ | ✓ | ✓* |
| Remove own post | — | ✓ | ✓ | ✓ | ✓ | ✓ |
| Remove another user's club post | — | — | — | ✓ (own club) | ✓ (own club) | ✓ |
| Grant/revoke club admin or leader | — | — | — | — | ✓ (own club) | ✓ (any club) |
| Grant/revoke site administrator | — | — | — | — | — | ✓ |

`*` Site administrators may post to clubs for local moderation/testing even if not members, and can view members-only content anywhere. This is not a substitute for appropriate privacy review before real deployment.

### IMPORTANT: create the first site administrator (local testing only)

**There is no built-in administrator password, test backdoor, or admin signup checkbox.** The first site administrator can be provisioned only from a **previously registered test account**, on a server bound to `127.0.0.1`, when you explicitly enable a one-time developer bootstrap. This feature must not be used for public deployment.

1. Start the app normally (`.\gradlew.bat bootRun` in Windows PowerShell), go to `/register`, and create a **fictional** test student account with a campus-format email such as `testadmin@cougars.csusm.edu` and a made-up student ID. Stop Spring Boot with `Ctrl+C`.
2. In the **same PowerShell terminal**, run the following (substitute the exact test email you registered):

```powershell
$env:COUGAR_DEV_BOOTSTRAP_ENABLED="true"
$env:COUGAR_DEV_BOOTSTRAP_EMAIL="testadmin@cougars.csusm.edu"
.\gradlew.bat bootRun
```

3. The existing test account is now marked `SITE_ADMIN` **if no site admin exists yet**. Stop Spring Boot with `Ctrl+C`.
4. **Immediately disable the bootstrap** in PowerShell and restart normally:

```powershell
Remove-Item Env:\COUGAR_DEV_BOOTSTRAP_ENABLED
Remove-Item Env:\COUGAR_DEV_BOOTSTRAP_EMAIL
.\gradlew.bat bootRun
```

5. Log in with that test account's normal email and password, then visit **http://localhost:8080/admin**. You can now promote/demote other site admins and assign leaders/admins from any club page.

**Note:** When a site admin already exists, leaving the bootstrap variables enabled makes startup fail deliberately. This avoids a reusable privilege escalation entry point. You cannot demote the last site admin. If your first account already has `SITE_ADMIN`, skip the bootstrap and log in normally. Site-role changes require users to sign out and back in before cached login authorities refresh.

### Role-testing walkthrough

1. Create three fictional students A, B, and C, and keep their login details only for local testing.
2. Bootstrap student A as the first site admin using the procedure above.
3. With B and C, join `Coding Collective`. Open its page: B and C should see each other's display names, join dates, club roles and private posts, but not student IDs/emails.
4. As A, open `/clubs`, choose `Coding Collective`, and change B's club role to **LEADER**.
5. As B, use the club page member list to promote C to **ADMIN**. C can now remove a post within that club, but cannot change someone's role or moderate other clubs.
6. As C, remove a club post with a reason. As A, check `/admin` for the moderation log and confirm the post is no longer visible.
7. As A, change B's site role to `SITE_ADMIN`; ask B to log out and back in. B should now see the **Site admin** navigation link and `/admin`.
8. As A, demote B's site role to `STUDENT`; B will immediately fail the server-side service authorization check, even if a previous session still has an admin authority. Test again after B logs out and in.
9. Stop Spring Boot and restart normally from the **same folder**; memberships, club roles, site roles and audit records should persist.

### Existing data migration

This project uses the **same** H2 URL as the previous version: `jdbc:h2:file:./data/cougarcommons`. If you replace only source files inside the same working folder, your existing `data/cougarcommons.mv.db` remains and old accounts should still exist. If you extract the new ZIP to **another directory**, the app will create a **new empty database** unless you transfer a backup of your old `data/` folder.

**Safest upgrade:** stop the old Spring Boot process first; back up the entire `data/` folder; extract the new project; copy the backed-up `data/` into the new project before starting it. Do not attempt to open the same H2 database file from two running apps at once. New nullable columns (`students.site_role`, `group_participants.club_role`) are added through Hibernate's development-only schema update; older rows default logically to `STUDENT` and `MEMBER` in the Java model. **Back up before migrating** because automated schema updating is not a production migration strategy.

### Database additions

| Table | Column or key | Purpose |
| --- | --- | --- |
| `students` | `site_role` (`STUDENT` or `SITE_ADMIN`) | Site-wide access control |
| `group_participants` | `club_role` (`MEMBER`, `ADMIN`, `LEADER`) | Per-club leadership and moderation |
| `moderation_actions` | `action_id`, `actor_user_id`, `target_user_id`, `club_id`, `announcement_id`, `action_type`, `details`, `occurred_at` | Moderation and role change audit trail |

Student ID numbers and email addresses are never displayed in the public roster. The site-admin page can see these because that information is needed for account review.

### Security/production limitations

This is **still a local prototype**. Email formats are checked, but there is **no campus SSO, email ownership verification, official enrollment lookup, student consent flow, abuse reporting system, or campus-approved policy engine**. The role bootstrap is a one-time **development** mechanism, not a deployment method. Do not use real campus credentials or real student IDs, expose the app on the network, or treat moderation decisions as enforcement of official CSUSM rules. For actual launch, use campus SSO, production database migrations, campus privacy/security review, audit retention rules and appropriate moderation/appeals policies.

## Requirements

- **JDK 21** installed (Gradle needs to find a Java 21 toolchain; other installed Java versions can coexist).
- Windows 11 and VS Code, or macOS/Linux with Java 21.
- Internet access for the **first** Gradle launch to download Gradle 9.8.2 and project dependencies.
- Use the `CougarCommons-SE370` folder that contains `build.gradle` and `gradlew.bat`.

## Start the application

### Windows PowerShell (VS Code terminal)

```powershell
cd "C:\path\to\CougarCommons-SE370"
java -version
.\gradlew.bat javaToolchains
.\gradlew.bat bootRun
```

### macOS/Linux

```bash
cd CougarCommons-SE370
./gradlew bootRun
```

Open **http://localhost:8080**.

If Gradle says it cannot find Java 21, install a JDK 21 (for example Eclipse Temurin 21), restart VS Code, and run `./gradlew javaToolchains` or `.\gradlew.bat javaToolchains`. The `build.gradle` file deliberately keeps Java 21 instead of switching the team to Java 26.

### Verification checklist

1. Visit `/register`. Create a **test** account using a fictional numeric student ID and an example CSUSM-format email you control only in this local project. For production use, replace self-registration with campus authentication first.
2. Log in at `/login` with the password you created **for this app** (not your campus password).
3. Browse `/clubs`, open a club, and click **Join this club**.
4. From the club page, write a **members-only** post, then create a **members-only** event with a future start/end time.
5. Confirm both appear when logged in as the member.
6. Log out. Members-only posts should disappear, but all club events must remain visible to visitors; creating club events still requires joining.
7. Log in again: the account, membership, post, and event should still exist, even after restarting Spring Boot.
8. Run `.\gradlew.bat test` to execute the included Spring service tests.

## Features in this version

- Student account registration (names, numeric **studentId**, campus-format email, password). Account login and logout with Spring Security; roles now also supported.
- Unique email / student ID in the database; BCrypt password hashing; no campus password requested.
- Public activity/event calendar, event detail pages, event submissions.
- Public posts/announcements feed with search and author attribution.
- Club directory, sample clubs, club membership join/leave, group member rosters, and leader/admin controls.
- Club-only posts and events, with **server-side membership checks** on every content retrieval and publishing workflow.
- Student dashboard with joined clubs, created posts and created events.
- CSUSM-inspired styling, responsive mobile layout, accessible form labels.

## Data and database

This prototype uses a **persistent, embedded H2 database** located at `./data/cougarcommons.mv.db` relative to the directory where you launch Gradle. Data survives restarts. The database is created automatically on the first run, and Hibernate updates tables while developing (`spring.jpa.hibernate.ddl-auto=update`). It is **not** an approved long-term migration strategy for production. **The `data/` folder is in `.gitignore`; never commit it.**

| UML / application name | Table | Primary key / relationships |
| --- | --- | --- |
| `User` | mapped superclass | `userId`, `firstName`, `lastName`, `email` |
| `Student extends User` | `students` | inherited `userId`, unique `studentId`, `passwordHash`, `siteRole` |
| `Club` | `clubs` | `clubId`, name, description, category, status |
| `GroupParticipant` (membership association) | `group_participants` | `membershipId`, `student_user_id` → student, `club_id` → club, `clubRole`, unique (student, club) |
| `Activity` (event) | `activities` | `activityId`, optional `club_id`, `creator_user_id`, title, location, start/end, visibility |
| `Announcement` (post) | `announcements` | `announcementId`, optional `club_id`, `author_user_id`, title, message, publishDate, visibility |

`studentId` is a **String** here, despite the UML's `Long`, because IDs can have leading zeros and are identifiers rather than quantities. It is currently restricted to 5–12 digits, an **example validation rule**, not a claim about CSUSM's actual ID policy. The internally generated `userId` is a `Long`. Database primary keys are generated by H2.

Both `@csusm.edu` and `@cougars.csusm.edu` email formats are accepted, based on the CSUSM IITS email FAQ. They are **not verified** and a person could enter another person's campus email. **Do not deploy this publicly or gather real student IDs until institutional authentication (ideally campus SSO + email/enrollment verification), appropriate privacy/security reviews, and production database practices are implemented.** The app is explicitly bound to `127.0.0.1` to keep it local by default.

## How the code maps to your team UML

The original architecture diagram and ADRs use MVC, repositories/DAO, and the façade pattern. These are retained:

- **Controller:** `ClubController`, `CalendarController` (events), `AnnouncementController`, `AuthController`, `HomeController`, and `SiteAdminController`.
- **Facade:** `ClubManagementFacade` coordinates `joinClubWorkflow` and `publishEventWorkflow`, plus the new announcement workflow.
- **Services:** `ClubService`, `EventService`, `PermissionService`, `AnnouncementService`, `StudentService`, `SiteAdminService`, and `CommunityModerationService`.
- **Repositories:** `GroupParticipantRepository`, `ActivityRepository`, and repositories for other persisted entities. They extend Spring Data `JpaRepository` rather than a handwritten `GenericRepository<T,ID>`; this is the actual repository abstraction.
- **Models:** `User`, `Student`, `Club`, `Activity`, `Announcement`. A `GroupParticipant` entity represents the many-to-many User/Club link so you can later track join status or club permissions.

To accommodate public independent events, `Activity.club` is optional, an intentional extension to the UML which otherwise depicts Club → Activity. `Faculty` remains future work. `GroupFinance`, `GroupFinanceRepository` and `FinanceService` are now implemented as a ledger (not a payment system). Site and per-club administration are included in this iteration.

## Source folders

```text
src/main/java/com/example/demo/
  config/           SecurityConfig, SeedData
  controller/       MVC controllers
  form/             Validated registration/post/event inputs
  model/            UML domain entities + visibility + membership
  repository/       Spring Data JPA interfaces
  service/          Workflow/business logic + permission enforcement
src/main/resources/
  templates/        Thymeleaf HTML pages and shared navigation/footer
  static/css/       styles.css
  application.properties
src/test/           Spring Boot service tests, isolated in-memory database
```

## Remaining limitations and the next milestone

- **No real campus email verification, SSO, or identity confirmation**: local test accounts only.
- **Club leader/admin role management and local moderation are implemented**, but new club creation and approval workflows are not yet supported. Four fictional clubs are seeded for demonstrations.
- **Site administrator role management, post moderation and an audit log are implemented.** Still missing: faculty, event approval, RSVP, user reporting and appeals, messaging, notifications, rich-text uploads, and financial tracking.
- No real campus calendar integration, photos, or real on-campus event listings.
- H2 + schema auto-update are for a local class prototype. Before any real deployment, choose managed PostgreSQL/MySQL with migrations, HTTPS, backup/restore, password reset or SSO, secure sessions and enrollment verification.

## Testing note

This updated project was assembled and its Java sources and template structure were statically checked, but the Gradle wrapper could **not be executed in the generation environment**, which cannot resolve `services.gradle.org`. Run `gradlew test` and `gradlew bootRun` on your connected Windows machine and report any startup stack trace before using it beyond a local prototype.


## Registration redirect and appearance (November 2026 update)

- A successful `POST /register` **signs in the new student** and returns an HTTP redirect to `/`. The homepage displays a short welcome notice. Validation errors remain on `/register` and show inline messages.
- A **Dark mode / Light mode** switch appears in the shared site header on all pages, including registration and login. It honors the operating system setting until the visitor makes a choice, then stores that choice in this browser's local storage (`cougarCommonsTheme`). It does **not** upload the preference or change database records.
- The new `/js/**` public asset route allows the theme scripts to load even before sign-in.
- To test the flow: register a new fictional student; confirm you land directly on Home and see your signed-in dashboard navigation. Toggle the appearance and reload several pages; your preference should be retained.
- **Existing H2 data remains compatible.** You do not need to delete or recreate `data/cougarcommons.mv.db`. Before upgrading, stop Spring Boot and back up the `data/` directory; run the new project from the same directory that contains your copied `data/`.

---

## December 2, 2026 update — registration, publishing, reports, and calendars

This update is based on the **clubs/finances/theme** ZIP and retains the same H2 database URL. It adds `event_enrollments`, `post_reports`, and a nullable `students.calendar_public` column. The default calendar visibility, including for preexisting accounts, is **private**. Hibernate `ddl-auto=update` creates the missing structures when the application starts. **Back up your existing `data/cougarcommons.mv.db` before upgrading; always stop Spring Boot before copying the database.** Do not copy a database file while either application is running.

### Start the application

Open the extracted `CougarCommons-SE370` folder (the one containing `build.gradle` and `gradlew`), with **JDK 21** installed:

- **Windows PowerShell:** `./gradlew.bat clean test` followed by `./gradlew.bat bootRun` (PowerShell also supports `.\gradlew.bat`).
- **macOS/Linux:** `chmod +x ./gradlew` once, then `./gradlew clean test` and `./gradlew bootRun`.

Open `http://localhost:8080/`. If the server reports port 8080 in use, stop the older instance before starting the updated app.

### What's changed

- `/register`: Student ID must have **exactly nine ASCII digits** (leading zeros are preserved), a password must be 10–72 characters with at least one uppercase ASCII letter and one digit, and password confirmation must match. All rules run on the server as well as in the browser. Existing older test accounts are not discarded, even if their IDs would no longer qualify for new registration. Password hashes remain BCrypt.
- `/login`: A successful sign-in always redirects to `/` instead of a previously saved `/error?continue` request. Registration still auto-signs in and redirects home. A styled `error.html` is available for unexpected HTML page errors.
- `/posts/new`: Regular members can create **members-only** posts in clubs they belong to. Only **club leaders** (of at least one club) and **site administrators** can create **PUBLIC** posts, whether for a club or the campus as a whole. These restrictions are checked in the service, not just the form. Club administrators are **not** site-wide publishers unless they also lead a club.
- `/posts`: Students, including post authors, cannot delete posts merely because they own them. A **club administrator/leader** may remove posts associated with their club; a **site administrator** may remove posts anywhere. Moderation requires a reason and retains an audit record.
- `/posts/{postId}/report`: Any signed-in user who can view a post can report it with a 5–300 character reason. Duplicate reports by the same student on the same post are rejected. Pending reports appear in the site admin dashboard and, for club posts, the respective club manager dashboard. Moderators can dismiss them; removing a post resolves its open reports. Report records remain after post removal.
- `/clubs/{clubId}`: Interactive month view of that club's public event calendar, with clickable links to `/events/{activityId}`. Anyone can view club events; only club members can create them (existing feature).
- `/events/{activityId}`: **Add to my calendar / Remove**. Joining an event here means saving it to one's own event calendar, not joining the organizing club or reserving a physical seat.
- `/calendar`: Monthly personal calendar; toggle to view **unsaved upcoming** events from joined clubs, then add them directly. Save your **private/public** setting here. Month navigation preserves the suggestion toggle.
- `/students/{userId}`: Student profile, accessed via club roster links and from your own dashboard. Names are displayed; real student IDs and emails are **not** shown. A private calendar stays hidden from other users; a public calendar is visible to other **signed-in** students, with shared saved events highlighted in green as **In common**.
- Dark mode: Remains in the **top blue utility bar** on every page, with browser-local persistence.

### New relational tables

| Table | Primary ID | References | Purpose |
|---|---|---|---|
| `event_enrollments` | `enrollment_id` | `student_user_id`, `activity_id` | Saved personal events; unique per student and event |
| `post_reports` | `report_id` | `reporter_user_id`, `club_id`, scalar `announcement_id` | User reports and moderation workflow; reports persist after post removal |
| `students.calendar_public` | N/A | N/A | Nullable boolean; false/null = private |

### Local testing checklist

1. Create an account with a nine-digit fictional ID; try 8/10 digits, letters, missing uppercase/numerals, and mismatched confirmation (all should be rejected). Existing accounts should still log in.
2. Log out, log back in, confirm redirection to Home instead of `/error?continue`.
3. Register a normal student; verify public post submission is rejected server-side, but a members-only club post succeeds after joining a club.
4. Promote a student to club leader with your site-admin account, then test a public post. Club admins who are not leaders must **not** gain public-post ability.
5. Verify authors cannot delete their own posts unless also a moderator; ordinary members can report posts, club admins see club reports, site admins see all reports.
6. Join a club, create an event, open its month calendar, and click the event to view its detail page.
7. In a second account, add an event to My calendar, enable suggested club events, and add one of those suggestions. Confirm enrollment survives server restart.
8. Set a calendar private, visit its profile as another user, confirm no events display. Switch it public, save some of the same events in both accounts, confirm **In common** labels appear.
9. Refresh the browser after switching dark mode; the chosen appearance should persist.
10. Run `clean test`; review failures and application logs before deploying to classmates.

### Development limitations

- The application is a **localhost-only prototype**. A CSUSM-looking email and ID are **not proof of enrollment**, and passwords must never be real CSUSM passwords. Only use fictional IDs and test accounts until proper CSUSM identity verification is integrated.
- H2 is **local to each computer**; teams running separate copies do **not** share one live dataset.
- Saving an event is a calendar bookmark/RSVP-like marker, **not** a guaranteed seat or a real external calendar sync.
- Moderation reports are reviewed manually; automatic TOS detection and email alerts are not implemented.
- Some older public club posts made under the earlier rules will remain visible for backward compatibility; the updated restrictions apply to **new** submissions.
- Use migrations (Flyway/Liquibase) and PostgreSQL before production; `ddl-auto=update` is for local prototyping only.
- Full Gradle and browser integration tests **could not be executed in the generation environment** because `services.gradle.org` was unreachable. Java source syntax and HTML parsing were checked. Your team's JDK 21 run remains the authoritative test.
