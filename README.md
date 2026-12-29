# Cryndal Code

**Code smarter, anywhere.**

Cryndal Code is a native Android coding agent app: a local OpenCode runtime on your phone, with a native Jetpack Compose UI. Forked from [usermahiro/opencode](https://github.com/usermahiro/opencode) (CeloAgent / OpenCode Mobile) and maintained by [Cryndal Software](https://github.com/cryndal-software).

- **Package:** `dev.cryndal.code`
- **Platform:** Android 8+ (arm64)
- **License:** MIT (original license and attribution preserved)

## Features

- Native Android client with a local OpenCode runtime, no Ubuntu rootfs or proot required.
- Models and providers: OpenCode, 9Router, Google, GPT Xiangphi, DKEY.
- Chat, slash commands, skills, projects, file attachments, voice input and read-aloud.
- Plan mode and Build mode with session permissions.
- In-app updater from GitHub Releases of this repository.
- Phone tools (notifications, clipboard, reminders, files) through the built-in phone MCP bridge.

## Build

Local debug build:

```bash
./gradlew :app:assembleDebug
```

Release APKs are built, signed and published by GitHub Actions (`.github/workflows/release.yml`) on every push to `main`, using the shared Cryndal signing key stored in repository secrets.

> `targetSdk` is intentionally `28` so Android allows executing the native runtime binaries from the app's data directory, the same approach as Termux.

## Attribution

Cryndal Code is a fork of [usermahiro/opencode](https://github.com/usermahiro/opencode), which is based on [OpenCode](https://github.com/anomalyco/opencode) and the OpenCode Mobile project. The original MIT copyright notice is kept in [LICENSE](LICENSE). Cryndal Code is not affiliated with the OpenCode developers.

## License

MIT — see [LICENSE](LICENSE).
