Setup: Add Firebase `google-services.json`

1) Create a Firebase project at https://console.firebase.google.com
2) Add an Android app to that project with package name: `com.example.publiccomplaintreporter`
3) Download `google-services.json` from the Firebase console
4) Place the file in the `app/` directory of this project (so the path is `app/google-services.json`).

Optional: a helper PowerShell script is provided to copy `google-services.json` from your Downloads folder into the `app/` folder if present.

Build & Install (PowerShell):

```powershell
# From repository root
.\gradlew.bat clean assembleDebug
.\gradlew.bat installDebug
```

Notes:
- Firestore and Storage will only work at runtime after you add `google-services.json` and enable Firestore + Storage in the Firebase console.
- For quick testing without Firebase you can use the app UI but data operations will fail until Firebase is configured.
