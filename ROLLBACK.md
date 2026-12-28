# Rollback

Every release states which earlier tag to return to. Roll back when a release fails its smoke test or causes a
severity 1 or 2 defect.

## Application
```bash
git checkout <previous-tag>
docker compose up --build -d app
curl -fsS http://localhost:8080/actuator/health
```

## Database
`db/init/*.sql` runs only when the data volume is empty, so it does not upgrade an existing database.

- A release that changes the schema ships an upgrade script and a matching downgrade script.
- Back up the database before applying either one.
- Never run `docker compose down -v` against a database you need: it deletes all registry data.

## After a rollback
1. Check the health endpoint and one allow and one deny authorisation query.
2. Record the reason in the ticket and tell the client.
