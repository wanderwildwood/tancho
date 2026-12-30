<img src="screenshots/icon-512.png" width="96" alt="">

# Birding

Names birds by their song, listening through the microphone and working offline. For the [Mudita Kompakt](https://mudita.com/products/kompakt/) and other E Ink devices with Android 8 or later.

| | | | |
|---|---|---|---|
| ![Listening](screenshots/1-listening.png) | ![A bird's photograph with its credit](screenshots/2-species.png) | ![Settings](screenshots/3-settings.png) | ![About](screenshots/4-about.png) |

## Features

- **Listen:** birds are named on screen as they are heard.
- **On the phone:** recognition by BirdNET, with no network needed.
- **Likely birds:** your place and the time of year narrow the list, if you allow it.
- **Photographs:** see a bird, then open its eBird or Wikipedia page.
- **Your log:** view, export or delete what you have heard.
- **Recordings:** saved only if you turn them on.

Everything it does, in detail: [the guide](docs/GUIDE.md).

## Good to know

- The BirdNET models may not be used commercially.
- Identifying works offline; photographs need a connection.

## Install

Download [tancho.apk](https://github.com/wanderwildwood/tancho/releases/latest/download/tancho.apk) and open it on the phone. For updates, use [InkWell](https://github.com/kongeskog/inkwell) or [Obtainium](https://github.com/ImranR98/Obtainium).

## Privacy

The app never sends your recordings, detections or location anywhere on its own, and has no analytics or crash reporting. The internet permission is for bird photographs from Cornell, whose server sees your IP address and which species you looked at. The full list is in the [privacy policy](PRIVACY.md).

## Building

```
sh models/fetch.sh        # once: fetches the two BirdNET models and checks them
./gradlew assembleRelease
```

Without a signing key of your own in `signing/`, the APK comes out unsigned.

## Credits and license

A fork of [whoBIRD](https://github.com/woheller69/whoBIRD) by woheller69, whose icon is redrawn here; `misc/` holds its CC0 robin photograph. Built on the [BirdNET framework](https://github.com/kahst/BirdNET-Analyzer) by [@kahst](https://github.com/kahst) (CC BY-NC-SA 4.0), with models from [whoBIRD-TFlite](https://github.com/woheller69/whoBIRD-TFlite) (CC BY-NC-SA 4.0, no commercial use) and BirdNET label files used under GPLv3 with [permission](https://github.com/woheller69/whoBIRD/issues/1). Uses code from the [TensorFlow Lite examples](https://www.tensorflow.org/lite/examples) and [iirj](https://github.com/berndporr/iirj) (both Apache 2.0). Photographs belong to their photographers, through the Macaulay Library.

[GPL-3.0-only](LICENSE). Questions and ideas: [Discord](https://discord.gg/UMW8yJg7dQ).
