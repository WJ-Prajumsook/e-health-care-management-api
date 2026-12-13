#!/usr/bin/env bash
#
# Mints an RS256 development JWT signed with scripts/jwt/dev-privateKey.pem.
# The signature is verified by every service against
# src/main/resources/jwt/dev-publicKey.pem.
#
# THIS IS A LOCAL DEVELOPMENT HELPER. The key pair is a throw-away key that is
# deliberately committed; production tokens must come from the real IdP.
#
# Usage:
#   ./scripts/mint-dev-token.sh                       # admin token
#   ./scripts/mint-dev-token.sh doctor                # doctor token
#   ./scripts/mint-dev-token.sh patient 42            # patient 42 token
#   ./scripts/mint-dev-token.sh patient 42 alice      # custom subject
#
set -euo pipefail

ROLE="${1:-admin}"
PATIENT_ID="${2:-}"
SUBJECT="${3:-${ROLE}-dev}"
ISSUER="${JWT_ISSUER:-ehealthcare-dev}"
KEY="${DEV_PRIVATE_KEY:-$(cd "$(dirname "$0")" && pwd)/jwt/dev-privateKey.pem}"

if [[ ! -f "$KEY" ]]; then
  echo "Missing dev signing key: $KEY" >&2
  exit 1
fi

NOW="$(date +%s)"
EXP="$((NOW + 3600))"

CLAIMS="$(python3 - "$ROLE" "$PATIENT_ID" "$ISSUER" "$SUBJECT" "$NOW" "$EXP" <<'PY'
import json, sys
role, patient_id, issuer, subject, now, exp = sys.argv[1:7]
claims = {
    "iss": issuer,
    "sub": subject,
    "iat": int(now),
    "exp": int(exp),
    "groups": [role],
}
if patient_id:
    claims["patientId"] = int(patient_id)
print(json.dumps(claims, separators=(",", ":")))
PY
)"

b64url() { openssl base64 -A | tr '+/' '-_' | tr -d '='; }

HEADER='{"alg":"RS256","typ":"JWT"}'
ENCODED_HEADER="$(printf '%s' "$HEADER" | b64url)"
ENCODED_CLAIMS="$(printf '%s' "$CLAIMS" | b64url)"
SIGNATURE="$(printf '%s' "$ENCODED_HEADER.$ENCODED_CLAIMS" \
  | openssl dgst -sha256 -sign "$KEY" | b64url)"

printf '%s.%s.%s\n' "$ENCODED_HEADER" "$ENCODED_CLAIMS" "$SIGNATURE"
