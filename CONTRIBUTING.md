# Contributing to Inji Trust Registry

This document is the delivery process for this repository: how work is requested, built, reviewed, released and supported. Every change follows it, with no exceptions for small fixes.

## 1. Roles for this engagement

| Role | Person | GitHub | Responsibility |
|---|---|---|---|
| Author | Nagarjuna Kuchi | @NagarjunaKuchi | Writes the change, opens the PR, runs provider QA and writes the feature report |
| Reviewer | `<name>` | `@<handle>` | Independent code review. Never the author of the change |
| Client | `<name>, <role>` | `@<handle>` | Agrees scope and acceptance criteria before any code, sets priority, signs off UAT, confirms closure of defects. Never the author or the reviewer |

The three roles are held by three different people. Update this table whenever the people change.

## 2. Workflow at a glance

1. **Ticket.** Every change starts as a GitHub issue, labelled `needs-triage`.
2. **Scope gate.** The client assesses the ticket, agrees acceptance criteria in the ticket, and relabels it `accepted`. Nothing is built before this. Requests outside the agreed scope go into separate tickets labelled `parking-lot`.
3. **Plan.** The ticket is estimated, prioritised by the client on the project board, and assigned to a milestone (iteration).
4. **Branch.** Cut a short-lived branch from `main` (section 3).
5. **Pull request.** One concern per PR, using the PR template (section 5).
6. **Review and CI.** At least one approval from someone other than the author, and all required checks green (section 6).
7. **QA.** The author tests and writes a feature report mapping every acceptance criterion to its test evidence.
8. **UAT.** The client signs off in the `uat` environment, which is separate from production, before release.
9. **Merge.** Squash-merge into `main`.
10. **Release.** Tag a semantic version; release notes and `CHANGELOG.md` link the ticket and PR (section 8).

## 3. Branching model

- `main` is protected: no direct pushes. Changes land only through reviewed pull requests.
- Branch names are `<type>/<ticket>-<slug>`, where `<ticket>` is the GitHub issue number and `<slug>` is lowercase words joined by hyphens:

  ```
  feat/12-rate-limit-public-check
  fix/31-revoked-authorisation-returns-authorised
  docs/18-contributing-guide
  ```

- Allowed types: `feat`, `fix`, `docs`, `chore`, `test`, `ci`, `refactor`.
- Branches are short-lived: open the PR early, merge within days, and delete the branch after merge.
- Always branch from an up-to-date `main`.

## 4. Commits and pull request titles (Conventional Commits)

This repository follows [Conventional Commits 1.0.0](https://www.conventionalcommits.org/en/v1.0.0/).

```
<type>(<optional scope>): <short description> (#<ticket>)

<optional body: what and why>

Refs: #<ticket>
```

- Types: `feat`, `fix`, `docs`, `chore`, `test`, `ci`, `refactor`, `perf`, `build`.
- Suggested scopes: `check` (public check API), `admin` (admin API), `db` (schema and migrations), `security`, `ci`, `deploy`, `docs`.
- Use the imperative mood and keep the first line short, for example `feat(check): add rate limiting to the public check endpoint (#12)`.
- A breaking change adds `!` after the type or scope and a `BREAKING CHANGE:` footer.
- Every commit message and every PR title carries the ticket number.
- **Squash-merge only.** The PR title becomes the single commit message on `main`, so the PR title must itself be a valid conventional commit. One PR means one meaningful commit on `main`. Messages such as "wip" or "fix" are not accepted.

## 5. Pull requests

- One concern per PR. Target: roughly 10 files or fewer and 400 changed lines or fewer. Larger work is split into several small, linked PRs.
- Use the PR template (`.github/pull_request_template.md`). It asks for:
  - the linked ticket,
  - what changed and why,
  - how to test it,
  - the acceptance criteria as a checklist,
  - evidence (screenshots, logs, CI link),
  - the PR size,
  - an AI-use disclosure.
- Link the ticket in the description (`Closes #<ticket>`).
- Keep the PR in draft until CI is green and the checklist is complete.

## 6. Review and CI gates

- At least one approval from someone other than the author is required, enforced by branch protection and `CODEOWNERS`. Aim to review within one working day.
- Reviewers leave substantive comments; the author answers each one and pushes changes, and the reviewer re-approves.
- The author never merges a PR that has no independent approval.
- Required status checks must pass before merge:
  - **Build, unit and integration tests, and lint**: the tests run against PostgreSQL through Testcontainers.
  - **PR conventions** (`governance / gate-1`): branch name, PR title, ticket link, description, size and AI disclosure.
  - **Dependency and secret scans**.

  The workflows come from the shared repository `NagarjunaKuchi/.github`.

  The required-check list is configured in the repository's branch protection settings, which are the source of truth.

Run the main check locally before pushing:

```bash
mvn clean verify
```

Requirements are listed in the [README](README.md): Java 21, Maven 3.9+ and a running Docker daemon.

## 7. Quality assurance and user acceptance

- The author tests before handover and writes a **feature report** that maps each acceptance criterion to its test evidence (test name, result, log link). The report is linked from the PR.
- Automated tests should cover the acceptance criteria and run in CI.
- The client records **UAT sign-off** in the ticket, after testing in the `uat` environment and before the release. Production deployment requires the environment approval.

## 8. Releases

- Versions follow [Semantic Versioning](https://semver.org/): tags are `vMAJOR.MINOR.PATCH`.
- Every release has release notes that link the tickets and PRs, and an entry in `CHANGELOG.md`.
- Every release states its rollback plan. See `ROLLBACK.md`.
- Only changes that were signed off in UAT are released.

## 9. Defects and incidents

- Report defects through the **Bug** issue template (steps to reproduce, expected result, actual result, environment). This GitHub issue tracker is the single support channel.
- Reproduce the defect before fixing it, and assign a severity from 1 to 5 using the label `sev-1` to `sev-5`. Response and resolution targets are in `docs/severity-matrix.md`.
- Record the root cause in the ticket. Deliver the fix through this same process (ticket, branch, PR, independent review, CI) and include a regression test that fails before the fix and passes after it.
- Write an incident report for severity 1 and 2 incidents: timeline, impact, cause, fix, and who was informed and when. CDPI is informed when an incident is opened and again when the report is issued.
- Only the client closes a defect, after confirming the fix in the ticket.
- Drills and exercises are labelled `drill`.
- Security vulnerabilities follow [SECURITY.md](SECURITY.md), not the public issue tracker.

## 10. AI-assisted development

AI tools may be used, with these rules:

- Disclose AI use in the PR template.
- Keep PRs small. A reviewer must be able to check every line.
- The author must be able to explain every line of the change without help.
- AI-generated code gets the same review and CI as any other code.

## 11. Secrets and configuration

- Never commit secrets, passwords, tokens or real data. `.env` is git-ignored; copy `.env.example` and set strong, unique values.
- Configuration is by environment variables. See the README.
- Report any accidental secret exposure through [SECURITY.md](SECURITY.md) and rotate the secret immediately.
