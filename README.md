# Cryndal Code

<img src="docs/icon.png" width="96" alt="Cryndal Code icon">

**Code smarter, anywhere.**

[![Release APK](https://github.com/cryndal-software/Cryndal-Code/actions/workflows/release.yml/badge.svg)](https://github.com/cryndal-software/Cryndal-Code/actions/workflows/release.yml)
[![CI](https://github.com/cryndal-software/Cryndal-Code/actions/workflows/ci.yml/badge.svg)](https://github.com/cryndal-software/Cryndal-Code/actions/workflows/ci.yml)

Cryndal Code is a native Android coding agent app: a local OpenCode runtime on your phone, with a
native Jetpack Compose UI. Forked from [usermahiro/opencode](https://github.com/usermahiro/opencode)
(OpenCode Mobile) and maintained by [Cryndal Software](https://github.com/cryndal-software).

- **Package:** `dev.cryndal.code`
- **Platform:** Android 8+ (arm64)
- **Version:** 1.1.0
- **License:** MIT (original license and attribution preserved)

## Screenshots

| Home | Drawer | Providers | Skills |
| --- | --- | --- | --- |
| <img src="docs/screenshots/home.jpg" width="180" alt="Home screen"> | <img src="docs/screenshots/drawer.jpg" width="180" alt="Drawer"> | <img src="docs/screenshots/providers.jpg" width="180" alt="Providers"> | <img src="docs/screenshots/skills.jpg" width="180" alt="Skills"> |

## Features

### Agent and chat
- Native Android client with a local OpenCode runtime, no Ubuntu rootfs or proot required.
- Plan mode and Build mode with per-session permissions and live Allow / Deny prompts.
- Slash commands, file attachments, voice input and read-aloud.
- Attached images and files are saved locally so the agent can inspect or upload the original file,
  with inline image parts when the selected model supports images.
- Streaming messages, tool steps, thinking blocks, code blocks with a monospace font and usage ring.

### Models and providers
- OpenCode, Google, GPT Xiangphi, DKEY and any number of custom OpenAI-compatible providers can stay
  connected at the same time.
- Provider search, active model and a small helper model for cheap background work.
- Team helpers: pick up to 5 helper models to work on parts of a task in parallel.

### Local runtime and terminal
- The OpenCode bundle and Termux CLI tools (git, gh, shell tools and more) install into the app's
  own data directory; nothing needs root.
- Terminal dev-tools console with a full shell, installed on the native runtime.
- Background server with watchdog, auto restart and a foreground notification.
- One-tap environment setup, runtime reset and a startup smoke test.

### Skills, memory and projects
- Bundled default skills (caveman, ponytail, superpowers and the engineering skill set) that are
  seeded into the native home on first install, plus user skills from files.
- Memory shelves: facts, rules and notes the agent keeps between sessions.
- Projects, Recents, Artifacts, scheduled tasks and a usage screen.
- Backup and restore, export or import settings, config (`opencode.json`) viewer.

### Phone tools and devices
- Phone tools (notifications, clipboard, reminders, files, camera) through the built-in phone MCP
  bridge.
- Remote devices: connect the phone to an OpenCode server on a computer with
  `tools/connect-qr.sh` and a QR code.
- GitHub sign in through `gh` for git, repositories and pull requests.
- In-app updater from GitHub Releases of this repository.

### Look and feel
- Cloud look and mascot UI from the CeloAgent-era feature set, dynamic color, light and dark theme
  and adjustable typography.

## Download

Get the latest signed APK from [GitHub Releases](https://github.com/cryndal-software/Cryndal-Code/releases/latest).
Each release includes the APK and a matching `.sha256` checksum.

## Build

Requirements: JDK 21 and the Android SDK (compileSdk 37). The project builds the arm64-only APK.

Local debug build:

```bash
./gradlew :app:assembleDebug
```

Unit tests:

```bash
./gradlew :app:testDebugUnitTest
```

Release APKs are built, signed and published by GitHub Actions
(`.github/workflows/release.yml`) on every push to `main`, using the shared Cryndal signing key
stored in repository secrets. A local signed build reads `keystore/keystore.properties` (git
ignored); see [keystore/README.md](keystore/README.md) for the secret names and environment
variables.

PRs run tests and a debug build through `.github/workflows/ci.yml`. Pushes to work branches build
through `.github/workflows/build.yml`.

> `targetSdk` is intentionally `28` so Android allows executing the native runtime binaries from
> the app's data directory, the same approach as Termux. The APK is distributed as a file, not
> through Play.

## Repository layout

```
app/                       Android app module (Kotlin, Jetpack Compose)
  src/main/java/com/celoext/
    api/                   OpenCode API client, event hub, models
    data/                  prefs, chats, providers, skills, memory, backup, updater
    runtime/               install, runtime environment, server service, extractors
    ui/                    Compose theme, components and screens
  src/main/assets/         default skills, CA bundle
  src/test/                JVM unit tests
.github/workflows/         CI, work-branch build and signed release workflows
docs/                      icon, banner and screenshots
keystore/                  signing notes (key and passwords never committed)
tools/                     helper scripts (QR connect, skill fetch)
gradle/                    version catalog and wrapper
```

## Tools

- `tools/connect-qr.sh` starts `opencode serve` on your computer and shows a QR code for
  Remote devices.
- `tools/fetch-default-skills.sh` refreshes the default skills from their upstream repositories.
  Run it on a computer, review the diff, then commit.

## Troubleshooting

- **Setup fails or the server keeps crashing:** open Settings → Local server and reinstall the
  environment, or reset the runtime. A fresh setup needs internet.
- **Port already in use:** the app finds leftover `bun` server processes and kills them on start.
  Restart the server from Settings if needed.
- **No models listed:** pick a provider under AI & Providers and connect it.

## Contributing

Issues and pull requests are welcome. Keep changes small and focused, run the unit tests before
opening a PR, and do not commit keystores or secrets.

## Attribution

Cryndal Code is a fork of [usermahiro/opencode](https://github.com/usermahiro/opencode) (OpenCode
Mobile), which is based on [OpenCode](https://github.com/anomalyco/opencode) and the OpenCode Mobile
project. The original MIT copyright notice is kept in [LICENSE](LICENSE). Cryndal Code is not
affiliated with the OpenCode developers.

## License

MIT. See [LICENSE](LICENSE).

Cryndal Code is a Cryndal Software project. Cryndal Software trademarks, logos, icons and brand assets are not covered by the MIT source code license. See [`TRADEMARK.md`](TRADEMARK.md) and the [Cryndal brand repository](https://github.com/cryndal-software/brand) for the brand guidelines and trademark policy.
