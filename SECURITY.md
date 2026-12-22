# Security Policy

## Supported versions

Security fixes are made for the latest tagged release and for `main`. Older releases are not patched; upgrade to the latest release.

## Reporting a vulnerability

Please do not report security vulnerabilities in public issues, pull requests or discussions.

Report privately by either of these routes:

1. **GitHub private vulnerability reporting:** open the repository's **Security** tab and choose **Report a vulnerability**. *(The repository owner must enable this in Settings → Code security.)*
2. **Email:** `<security-contact-email>`

Please include:

- a description of the issue and its potential impact;
- the affected endpoint, component and version or commit;
- steps to reproduce, or a proof of concept;
- any logs or screenshots, with secrets and personal data removed;
- your name or handle if you would like to be credited.

## What happens next

| Step | Target |
|---|---|
| Acknowledgement of your report | within 2 working days |
| Reproduction and severity assigned (1–5, see `docs/severity-matrix.md`) | within 5 working days |
| Status updates to the reporter | at least every 5 working days until resolved |
| Fix delivered | per the severity matrix; severity 1 and 2 are prioritised over all other work |

These are targets, not guarantees.

Fixes are developed under the normal delivery process in [CONTRIBUTING.md](CONTRIBUTING.md): ticket, branch, independent review, CI and a regression test. Because the vulnerability is not yet public, the work may be done in a private fork or a private security advisory until a fixed release is ready. Fix commits follow Conventional Commits, for example `fix(security): reject revoked authorisations in the check endpoint (#NN)`.

After a fix is released:

- the release notes and `CHANGELOG.md` describe the issue and its severity, without exploit detail;
- the reporter is told and, if they wish, credited;
- an incident report is written for severity 1 and 2 issues.

Where this repository is operated as part of an engagement, CDPI and the client are informed when a severity 1 or 2 incident is opened and again when its report is issued.

## Scope

In scope: the code, configuration and deployment definitions in this repository, including:

- the public read API (`GET /v1/authorizations/check`);
- the administrator API (`/v1/admin/**`, HTTP Basic with the `X-Registry-Admin-Request` header);
- database schema scripts, Docker and Compose files, and CI workflows.

Out of scope: vulnerabilities in third-party software that are not caused by how this repository uses it (report those upstream), social engineering, and denial-of-service testing against environments you do not own.

## Safe-harbour

Good-faith research that follows this policy, avoids accessing other people's data, and gives us reasonable time to fix before disclosure will not be pursued as a violation of this policy.

## Handling secrets

If a secret (an admin password, database password or token) is exposed, report it privately using the routes above and rotate it immediately. Never commit secrets: `.env` is git-ignored and `.env.example` shows the required variables.
