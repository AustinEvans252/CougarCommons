# Cougar Commons — December 2, 2026 patch

**Based on:** CougarCommons-SE370-clubs-finance-theme-update.zip

## Run it

- Windows: `./gradlew.bat clean test` then `./gradlew.bat bootRun`
- Mac/Linux: `chmod +x ./gradlew` then `./gradlew clean test` and `./gradlew bootRun`
- Browse `http://localhost:8080/`

## Transferring your previous test logins

1. Exit every Spring Boot process using the previous project.
2. **Back up** the whole previous `data/` folder. It should contain `cougarcommons.mv.db`.
3. With the new project also **stopped**, copy that `data/` folder into the newly extracted `CougarCommons-SE370` folder **containing `build.gradle`**.
4. Start the new project from that folder. It adds tables for reports and saved events and a privacy column without discarding old students, clubs, finance records, or posts.
5. Verify a previous test account and admin role still work. Do not launch two Spring Boot instances against the same database file.

## Main changes

- Registration requires exactly nine digits for student IDs and 10+ character passwords with an uppercase letter and numeral, plus confirmation.
- Login returns Home after success; custom friendly HTML error page added.
- Campus-wide / public posts: club leaders and site admins only; members-only posts: club members. Server authorization rejects bypasses.
- Regular authors cannot delete posts. Report forms and manager/site queues introduced.
- Club event calendars, personal saved-event calendars, club event suggestions, private/public profiles with common events highlighted.
- Dark mode continues to appear in the site's top utility bar.

See `README.md` for full feature details, test checklist, security notes, and known limitations.
