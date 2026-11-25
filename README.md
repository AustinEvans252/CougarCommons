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
6. Log out. Members-only content should disappear from the public feed and events page, and a guessed private event URL should be inaccessible.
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

To accommodate public independent events, `Activity.club` is optional, an intentional extension to the UML which otherwise depicts Club → Activity. `Faculty`, `GroupFinance`, and `FinanceService` remain future work. Site and per-club administration are included in this iteration.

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
