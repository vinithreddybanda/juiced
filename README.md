# Juiced

A native Android music player with an iOS-inspired Liquid Glass interface.

## Playback engine

Juiced integrates the pinned [SimpMusic Core](https://github.com/vinithreddybanda/core) source as a Git submodule. The engine provides YouTube Music search, metadata, stream resolution, queue management, and Media3 background playback. Juiced owns the Android Compose interface.

The Core source is pinned at the commit recorded by the `core` submodule. Update it deliberately and test the full Android build before changing the pin.

## Build requirements

- JDK 21
- Gradle 9.8.1
- Gradle 9.8.1 installed on PATH
- Android SDK 37
- Android platform tools and build tools

Clone with submodules:

```bash
git clone --recurse-submodules https://github.com/vinithreddybanda/juiced.git
cd juiced
gradle --no-daemon :app:assembleDebug
```

If the repository was cloned without submodules:

```bash
git submodule update --init --recursive
```

## Continuous integration

Pull requests to `main` build a debug APK. Successful builds upload the APK as a GitHub Actions artifact for three days. A release download is published only after a successful push to `main`.

## License

Juiced is distributed under the GNU General Public License v3.0. The integrated SimpMusic Core source is also GPL-3.0. See [LICENSE](LICENSE) and the Core submodule's license for the complete terms.

This project is an independent interface built on the SimpMusic Core codebase. It is not affiliated with Apple or YouTube.
