# Notes: Parcel locker

## Privacy

- Images and templates stay on the device in app-private storage. `allowBackup` is off so they do not end up in cloud backups.
- Do not log images or templates. If you add logging, keep it to ids and scores.
- Biometric data is special-category data in many places. Get consent and decide how long you keep it.

## Something specific to this use case

Lockers are outdoors, so glare and rain decide your accuracy. Keep a PIN fallback for those days.

## Picking thresholds

The defaults (0.80 match, 0.55 liveness) are a starting point. Measure on the phones and lighting you will actually deploy, with people who are not on the team. The tuner project in this family does that sweep for you.

## SDK

The SDK reference for the Android kit (engine lifecycle, detection, gallery, limits, capture) is in the FaceOnLive repo: https://github.com/FaceOnLive/Face-Recognition-SDK-Android
