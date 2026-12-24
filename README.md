# complead Signals Android example

A small bank app (sign up, log in, transfer, sign out) that shows how to use the
[complead Signals SDK for Android](https://docs.complead.ai/signals-android/) together with your own backend.

The app talks only to the bank's own API. It holds no OAuth credential: the backend calls complead with its client
credentials and receives the session id from the app in the `X-Session-Id` header.

## What it shows

- `BankApplication`: `CompleadSignals.init(...)` once in `Application.onCreate`, then the stored consent is applied.
- `ConsentPrefs` and the banner in `MainActivity`: the user's choice is kept in `SharedPreferences` and passed to
  `CompleadSignals.setConsent(...)`.
- `BankApi`:
  - calls `CompleadSignals.flush()` right before sign-up, login and transfer;
  - sends `X-Session-Id` with `CompleadSignals.sessionId` on every request, and leaves the header out while the SDK
    has no session id yet (it is `null` right after `init`);
  - on sign-out calls the bank's `POST /logout`, then `CompleadSignals.logout()` (also when the bank call fails),
    which starts a new session id.

## Requirements

- JDK 17 or newer, Android SDK with platform 37 and build-tools 37.0.0 (`ANDROID_HOME` set, or `sdk.dir` in
  `local.properties`).
- An emulator or device with Android 8.0 (API 26) or newer.
- One of the complead example backends running on port 5000 (see below).

## Dependency

```kotlin
implementation("ai.complead:complead-signals-android:1.1.0")
```

Maven Central is enough: `mavenCentral()` in the repositories.

## Permissions

The app declares `INTERNET`. The SDK's own manifest adds `ACCESS_NETWORK_STATE` and `DETECT_SCREEN_RECORDING`
(Android 15 screen recording detection) and a few `<queries>` entries for its root check; they merge in
automatically. There are no runtime permission dialogs. Add the app's package name (`ai.complead.examples.bank`, also
for debug builds) under Mobile App Ids in the complead dashboard, otherwise the SDK stays off.

## Configure

Copy `local.properties.example` to `local.properties` (git-ignored):

| Property | Meaning | Default |
|---|---|---|
| `bank.api.url` | Base URL of the bank backend | `http://10.0.2.2:5000` (the host machine from the emulator) |
| `signals.key` | Your publishable key (`pk_test_...` for the sandbox) | `pk_test_...` placeholder |
| `signals.region` | `SANDBOX` for `pk_test_` keys, `DEFAULT` or `EU` for `pk_live_` keys | `SANDBOX` |

All three end up in `BuildConfig` (`BANK_API_URL`, `SIGNALS_KEY`, `SIGNALS_REGION`). `BankApplication` passes the
region to `CompleadSignals.init`; the default `SANDBOX` belongs to `pk_test_` keys, so set `signals.region` to `DEFAULT` or
`EU` when you use a `pk_live_` key.

Cleartext HTTP to the local backend is allowed in the debug build only (`app/src/debug`); release builds use HTTPS only.

## Run

```
./gradlew assembleDebug testDebugUnitTest
./gradlew installDebug
```

Start one of the four example backends first (Node, Python, .NET or Java). They all listen on port 5000 and expose
the same endpoints. The emulator reaches them at `http://10.0.2.2:5000`. A physical device needs `bank.api.url` set to
your computer's LAN address and a backend that listens on all interfaces (the Node and Java examples do; the .NET and
Python examples bind localhost by default):

| Method, path | Purpose |
|---|---|
| `POST /customers` | Sign up (screening, risk assessment) |
| `POST /login` | Log in, returns a bearer token |
| `POST /logout` | Log out (bearer token) |
| `POST /transfers` | Send a transfer (transaction monitoring) |

The unit tests (`BankApiTest`) run `BankApi` against a local mock web server and need no complead account.

## Links

- [Signals for Android](https://docs.complead.ai/signals-android/)
- [complead documentation](https://docs.complead.ai/)

## Other examples

- [complead-dotnet-examples](https://github.com/compleadai/complead-dotnet-examples)
- [complead-node-examples](https://github.com/compleadai/complead-node-examples)
- [complead-java-examples](https://github.com/compleadai/complead-java-examples)
- [complead-python-examples](https://github.com/compleadai/complead-python-examples)
- [complead-signals-web-examples](https://github.com/compleadai/complead-signals-web-examples)
- [complead-signals-android-examples](https://github.com/compleadai/complead-signals-android-examples)

## License

Apache-2.0, see [LICENSE](LICENSE).
