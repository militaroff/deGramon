echo "== where the credentials are read"
grep -rn "DEGRAM_TG_API" . --include=*.gradle --include=*.java --include=*.yml --include=*.properties --include=*.kts --include=*.md 2>/dev/null | cut -c1-220 | head -40

echo "== BuildVars API lines"
grep -n "APP_ID\|APP_HASH\|DEMO\|demo\|PUBLISHED_FLOOD" TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java | cut -c1-200 | head -30

echo "== workflow env"
grep -n "TG_API\|secrets" .github/workflows/*.yml | cut -c1-220
