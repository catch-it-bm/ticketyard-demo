# Ticketyard

[![RuleHive code check](https://github.com/catch-it-bm/ticketyard-demo/actions/workflows/rulehive-code-check.yml/badge.svg)](https://github.com/catch-it-bm/ticketyard-demo/actions/workflows/rulehive-code-check.yml)

Backend for **Ticketyard**, the event ticketing platform of Harbourlight Events (a fictional company).
It covers two products:

- **Box Office**: seat holds, checkout, service fees, refund protection, refunds for cancelled and postponed events.
- **Gate**: barcode scanning at the venue entrance, ID checks, re-entry and offline scanning.

Resale and transfers between accounts live in `com.ticketyard.resale`.

This is a demo codebase. Storage is in memory and the payment provider is a logging stub.

## Build and run

Requires Java 21 and Maven.

```
mvn test
mvn spring-boot:run
```

## Business rules

Ticketyard's business rules are kept in [RuleHive](https://rulehive.eu), workspace `TY`
(rules `TY-0001` to `TY-0023`). Rules are the source of truth; when the code and a rule disagree,
the rule wins until its owner changes it.

### Checking this code against the rules

Any coding agent can run a RuleHive code check on this repository:

1. Install the `rulehive` agent skill (download it from your RuleHive server at `/skills/rulehive/SKILL.md`).
2. Set `RULEHIVE_URL` and a validation key in `RULEHIVE_API_KEY`.
3. Ask the agent: *"Check this repository against the Ticketyard rules in RuleHive and post a code check."*

The run shows up under **Code checks** in RuleHive, with a finding per rule the code may break.

### In CI

Every push to `main` and every pull request runs the **RuleHive code check** workflow
([.github/workflows/rulehive-code-check.yml](.github/workflows/rulehive-code-check.yml)). It sends
the code to RuleHive, which checks it against the `TY` rules, posts the run under **Code checks**,
marks each finding on its file and line, and fails the build while a blocker or critical finding
is open. This codebase breaks some rules on purpose, so the check is red.

The workflow needs one repository secret, `RULEHIVE_API_KEY`: the workspace's Validation key
(`rbk_val_...`). Copy the same file to any repository to get the same gate; it is also a download
at `https://rulehive.eu/ci/rulehive-code-check.yml`.

## Layout

| Package | What |
|---|---|
| `boxoffice.pricing` | Service fee and refund protection pricing |
| `boxoffice.checkout` | Seat holds and placing orders |
| `boxoffice.refunds` | Customer refund requests, cancellations, postponements |
| `resale` | Resale listings, payouts to sellers, transfers |
| `gate` | Scan-in, scan-out, offline scanning |
