# Stable Android signing

Keep the original signing key offline with encrypted backups. Never commit JKS, passwords or base64 key data.

To create a new key only if the original key is unavailable:

```sh
keytool -genkeypair -keystore mine-release.jks -alias mine -keyalg RSA -keysize 3072 -validity 10000
```

Configure repository Actions secrets: MINE_KEYSTORE_B64 (base64 of JKS), MINE_KEYSTORE_PASSWORD, MINE_KEY_ALIAS, MINE_KEY_PASSWORD. Use the same key for every release and Bazaar upload. Download mine-empire-signed-update, not mine-empire-debug. Increment versionCode each release. Old APKs signed with a different key cannot be updated in place. Recover the original key if available; otherwise a one-time migration/reinstall is necessary. Test with adb install -r and verify saved progress. Never delete existing app data before backup.
