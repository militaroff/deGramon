import os
import re
import sys

path = "TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java"
source = open(path, encoding="utf-8").read()


def replace(pattern, value, text):
    result, count = re.subn(pattern, value, text, count=1)
    if count != 1:
        sys.exit("not found: " + pattern)
    return result


source = replace(r"SUPPORTS_PASSKEYS = true;", "SUPPORTS_PASSKEYS = false;", source)
source = replace(r"SUPPORTS_FPNV = true;", "SUPPORTS_FPNV = false;", source)

api_id = os.environ.get("TG_API_ID", "").strip()
api_hash = os.environ.get("TG_API_HASH", "").strip()
if api_id and api_hash:
    source = replace(r"APP_ID = \d+;", "APP_ID = " + api_id + ";", source)
    source = replace(r'APP_HASH = "[0-9a-f]+";', 'APP_HASH = "' + api_hash + '";', source)
    print("custom api id applied")

open(path, "w", encoding="utf-8").write(source)
print("patched")
