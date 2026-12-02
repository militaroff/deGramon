# Telegram API credentials for DeGram

## Why sign-in currently fails

The Android project inherits the sample Telegram API credentials from the upstream open-source client. Those credentials are for testing only. Telegram explicitly says that distributing an app with the sample API ID causes users to receive `API_ID_PUBLISHED_FLOOD`.

This is a Telegram-side restriction. A VPN, changing the phone number, reinstalling the APK, or rebuilding with the same sample values will not fix it.

## What DeGram needs

The DeGram maintainer must obtain an API ID and API hash for this application through Telegram's official [Creating your Telegram Application](https://core.telegram.org/api/obtaining_api_id) process. The credentials belong to the application, not to each end user. DeGram users should only need their phone number and Telegram's normal verification flow.

Once legitimate DeGram credentials are available, configure them as GitHub Actions repository secrets:

- `DEGRAM_TG_API_ID` — numeric API ID
- `DEGRAM_TG_API_HASH` — API hash

The build workflow passes these values into Gradle. Never commit the API hash to source control or ask end users to paste it into the app.

## If the developer portal is inaccessible

Do not replace the sample credentials with credentials copied from Telegram, Telegram X, or another third-party client. Telegram requires client developers to obtain their own API ID, and reusing another application's credentials can lead to restrictions or account risk.

Until DeGram has its own approved credentials, APK builds can be produced for UI and installation testing, but production Telegram sign-in cannot be promised.

## Official references

- [Telegram: Creating your Telegram Application](https://core.telegram.org/api/obtaining_api_id)
- [Telegram API Terms of Service](https://core.telegram.org/api/terms)
