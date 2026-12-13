# Security model

This document describes how the API authenticates callers, what each role may
do, and what still has to change before it is allowed anywhere near real
patient data.

## Authentication

* Every service verifies **RS256 JWTs** with SmallRye JWT
  (`quarkus-smallrye-jwt`). Tokens are stateless; there is no session and no
  server-side token store.
* Verification is configured by two environment variables:
  * `JWT_PUBLIC_KEY_LOCATION` — file path or `https://` URL of the IdP public
    key. `%prod` has **no default**, so a production build refuses to start
    without it.
  * `JWT_ISSUER` — the required `iss` claim.
* Roles come from the standard `groups` claim and are enforced with
  `@RolesAllowed` on every REST resource.

### Development tokens

The repository ships a **throw-away RSA key pair** for local development:

| File | Purpose |
| --- | --- |
| `scripts/jwt/dev-privateKey.pem` | signs tokens for local use |
| `*/src/main/resources/jwt/dev-publicKey.pem` | verification key compiled into the services |
| `*/src/test/resources/jwt/dev-privateKey.pem` | same dev key, used by the test token factory |

Mint a token with:

```bash
./scripts/mint-dev-token.sh admin
./scripts/mint-dev-token.sh doctor
./scripts/mint-dev-token.sh patient 42
```

Never deploy this key pair. Production requires a real IdP (Keycloak, Entra ID,
Auth0, …) and its public key.

## Roles and permissions

| Role | May do |
| --- | --- |
| `admin` | Full CRUD on every resource, including doctors, specializations and lab types. |
| `doctor` | Read all clinical data; CRUD appointments, medications, laboratories and medical history. May not create/update/delete doctors, specializations or lab types. |
| `patient` | Read **only their own** patient record, medical history, appointments, laboratories and medications. No writes, and no access to collection endpoints. |

Row-level scoping is implemented by `security/AccessGuard`:

* staff tokens (`admin`, `doctor`) bypass the check;
* a `patient` token must carry a `patientId` claim matching the requested
  patient id, otherwise the service answers **403**;
* the check runs *before* the record is looked up, so a 403 never reveals
  whether a record exists.

## CORS

`quarkus.http.cors.origins` is an explicit allow-list (`CORS_ORIGINS`, default
`http://localhost:3000`). Wildcard origins are not used. In production the
variable is mandatory.

## Secrets

* No database host, user or password is hard-coded in `application.properties`.
  Everything is `${ENV_VAR}` driven.
* `%prod` blocks use variables **without defaults**, so a misconfigured
  production deployment fails to start instead of silently using dev values.
* The previously committed password (`quarkus_pass`) is treated as compromised:
  rotate it everywhere it was ever used.

## Production checklist

This repository is still a demo. Before handling real PHI:

1. **Replace the dev key pair** with a managed IdP. Point
   `JWT_PUBLIC_KEY_LOCATION` at its JWKS endpoint and prefer key rotation.
2. **TLS everywhere** — terminate TLS at the ingress and reject plain HTTP.
3. **Separate database credentials per service**, with least privilege:
   `CREATE` on its own schema only, no access to the other schemas.
4. **Audit logging** for every read and write of patient data (who, what,
   when). The API currently logs nothing.
5. **Token lifetime and refresh** — short-lived access tokens; the SPA should
   use the authorization-code + PKCE flow rather than a localStorage token.
6. **Rate limiting and request size limits** on the ingress.
7. **Encryption at rest** for the database and backups; documented retention.
8. **PII handling review** against GDPR/HIPAA obligations before go-live.

## Reporting a problem

This is a personal demo project. Do not report vulnerabilities publicly; open a
private issue with the repository owner instead.
