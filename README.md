# Buds Together

Keep Galaxy Buds connected to a Samsung phone and a computer at the same time.

讓 Galaxy Buds 同時連著三星手機和電腦，不用一直重新配對。

## Why

Galaxy Buds can hold two connections, but a Samsung phone keeps a private channel open to the buds. When the phone plays audio while that channel is open, the buds drop the computer.

Each time the buds connect, this app marks the phone as ready for two connections and takes over that channel once. It then stops until the next connection.

## Install

1. Download `BudsTogether.apk` from [Releases](../../releases/latest).
2. Install it, open it once and allow access to nearby devices.
3. Take the buds out of the case.

The computer side must also be marked as ready. On a Mac, use the `multipoint-peer-records` branch of [GalaxyBudsClient](https://github.com/CH-Chang/GalaxyBudsClient/tree/multipoint-peer-records).

## Features

- Runs only when the buds connect, with nothing left in the background
- One switch turns everything off
- Traditional Chinese and English
- Light and dark appearance
- No internet permission and no root

## Tested with

Galaxy Buds3 Pro, Galaxy S23 Ultra and macOS. Other models are untested.

Samsung's own automatic switching between Galaxy devices may stop working while this app is on.

## Build

Requires JDK 17 or later, Android build tools 36.0.0 and platform 36.

```bash
ANDROID_HOME=~/Library/Android/sdk bash build.sh
```

## Release

Raise `versionCode` and `versionName` in `AndroidManifest.xml`, then push a matching tag such as `v2.0`. The workflow signs the APK and publishes it.

## License

Copyright 2026 CH-Chang. Licensed under the [GNU General Public License v3.0](LICENSE).

This project is not affiliated with Samsung.
