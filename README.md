# English Speaking Practice App

Android MVP for guided English speaking practice built with Kotlin, Jetpack Compose, Firebase Auth, Firestore, Room, and Firebase Functions.

## What is included

- Email/password auth
- Google sign-in flow
- Profile editing with optional default CEFR level
- Practice flow:
  participants -> level -> 5 generated topics -> paragraph or conversation prompt -> save to history
- Local history caching with Room
- Firestore sync for history and profile
- Firebase Functions scaffold for Gemini-backed topic and prompt generation

## Local setup

This repository does not commit `local.properties` or `app/google-services.json`, because those files contain machine-specific paths and Firebase project configuration.

Create `local.properties` in the project root and add:

```properties
sdk.dir=C\\:\\Users\\pyaes\\AppData\\Local\\Android\\Sdk
firebase.apiKey=YOUR_FIREBASE_API_KEY
firebase.appId=YOUR_FIREBASE_APP_ID
firebase.projectId=YOUR_FIREBASE_PROJECT_ID
firebase.storageBucket=YOUR_FIREBASE_STORAGE_BUCKET
firebase.gcmSenderId=YOUR_FIREBASE_GCM_SENDER_ID
google.webClientId=YOUR_GOOGLE_WEB_CLIENT_ID
```

The app initializes Firebase manually from these values, so `google-services.json` is optional for local development. If you prefer Firebase's generated file, keep it at `app/google-services.json`, but do not commit it to a public repository.

Build the debug APK with:

```powershell
$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'
$env:Path="$env:JAVA_HOME\bin;" + $env:Path
.\gradlew.bat assembleDebug
```

## Firebase Functions

The `functions/` folder contains callable functions:

- `generateTopics`
- `generatePrompt`

Deploy them with Firebase CLI after configuring your Firebase project and enabling Vertex AI / Gemini access in Google Cloud.

## Notes

- If Firebase is not configured, the app still shows the full UI, local topic generation fallback, and local history caching once a signed-in user exists.
- Google sign-in requires a valid `google.webClientId`.
