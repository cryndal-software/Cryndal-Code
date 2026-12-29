# Release signing

Release APKs are signed with the shared Cryndal Software Android key, stored only in GitHub Actions secrets:

- `CRYNDAL_KEYSTORE_BASE64` — base64 of the PKCS12/JKS keystore
- `CRYNDAL_KEYSTORE_PASSWORD` — keystore password
- `CRYNDAL_KEY_ALIAS` — key alias
- `CRYNDAL_KEY_PASSWORD` — key password

The same secrets are used by the other Cryndal Android repositories. Never commit the keystore or its passwords to this public repository.

For a local signed build, create `keystore/release.jks` and `keystore/keystore.properties` (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`) — both are git-ignored — or export the `CRYNDAL_STORE_FILE`, `CRYNDAL_STORE_PASSWORD`, `CRYNDAL_KEY_ALIAS` and `CRYNDAL_KEY_PASSWORD` environment variables.
