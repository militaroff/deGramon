import json
import os
import re
import sys

raw = os.environ.get("ALL_SECRETS", "{}")
try:
    secrets = json.loads(raw)
except ValueError:
    secrets = {}

names = sorted(k for k in secrets if k.lower() != "github_token")
api_id = None
api_hash = None
id_name = None
hash_name = None

for key in names:
    value = str(secrets[key]).strip()
    upper = key.upper()
    if api_id is None and re.fullmatch(r"\d{4,10}", value) and "ID" in upper:
        api_id, id_name = value, key
    if api_hash is None and re.fullmatch(r"[0-9a-fA-F]{32}", value):
        api_hash, hash_name = value.lower(), key

lines = ["## Build credentials", "", "Secrets visible to this build: " + (", ".join(names) if names else "none")]
lines.append("API id found: " + (id_name or "NO"))
lines.append("API hash found: " + (hash_name or "NO"))
open("secrets-report.md", "w").write("\n".join(lines) + "\n")

if api_id and api_hash:
    print("::add-mask::" + api_id)
    print("::add-mask::" + api_hash)
    with open(os.environ["GITHUB_ENV"], "a") as env:
        env.write("DEGRAM_TG_API_ID=" + api_id + "\n")
        env.write("DEGRAM_TG_API_HASH=" + api_hash + "\n")
    print("credentials resolved")
else:
    print("credentials NOT found")
    sys.exit(0)
