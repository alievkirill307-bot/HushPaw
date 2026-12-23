<div align="center">
  <p>
    <img src="photo_LOGO.jpg" alt="HushPaw logo" width="220" />
  </p>
  <h1>HushPaw</h1>
  <p>
    <a href="README.md">Русский</a> |
    English
  </p>
</div>

**HushPaw** is an independent Android project that combines two tools in a single app: a local DPI bypass powered by ByeDPI and a local Telegram WS/MTProto proxy.

The app runs entirely on the device and does not send traffic to remote servers. It is not a VPN, it does not encrypt your traffic and does not hide your IP address — Android's VPN mode is used only to route traffic inside the device.

<p align="center">
  <img src="Screenshot_2026_demo.jpg" alt="HushPaw main screen" width="320" />
</p>

<p align="center"><sub>HushPaw main screen: connection control, Telegram WS Proxy status and quick access to settings</sub></p>

---

### Features

<table>
<tr>
<td valign="top">

* Runs ByeDPI locally and redirects traffic through it
* Built-in local Telegram WS/MTProto proxy
* Automatically starts the service on device boot
* Saves command-line parameter lists

</td>
<td valign="top">

* Per-app split tunneling
* Settings import and export
* Improved compatibility with Android TV/BOX devices
* Parameter editor, strategy finder and saved lists

</td>
</tr>
</table>

### Usage

* Enable the corresponding option in the settings to use automatic startup.
* It is recommended to connect to the VPN once to accept the system permission request.
* After that, the app starts the service automatically on boot according to the selected mode (VPN/Proxy).
* ByeDPI options are described in the [ByeDPI documentation](https://github.com/hufrea/byedpi/blob/main/README.md).

### Building

1. Clone the repository (all dependencies, including ByeDPI and hev-socks5-tunnel, are already vendored):

```bash
git clone https://github.com/alievkirill307-bot/HushPaw.git
```

2. Run the build from the repository root:

```bash
./gradlew assembleRelease
```

3. The APK will be located in `app/build/outputs/apk/release/`

> Note: to build the embedded Python proxy (Chaquopy), set the path to your own Python 3.11 interpreter via the Gradle property `chaquopy.buildPython` (for example, `./gradlew assembleRelease -Pchaquopy.buildPython=C:/Python311/python.exe`) or the `CHAQUOPY_BUILD_PYTHON` environment variable. By default, `python` from `PATH` is used. `hev-socks5-tunnel` cannot be built on Windows — use WSL.

### License

This project is licensed under the **GNU GPL v3** — see the [LICENSE](LICENSE) file.

### Based on and acknowledgements

HushPaw is an independent project assembled from the source code of two open-source projects, with the idea taken from a third:

* [romanvht/ByeByeDPI](https://github.com/romanvht/ByeByeDPI) — the Android app base and the local DPI bypass engine.
* [Flowseal/tg-ws-proxy](https://github.com/Flowseal/tg-ws-proxy) — the source code of the local Telegram WS/MTProto proxy (MIT License, © Flowseal).
* [amurcanov/tg-ws-proxy-android](https://github.com/amurcanov/tg-ws-proxy-android) — the idea of an Android app with an embedded proxy. The repository is abandoned and archived.

Also used:

* [hufrea/byedpi](https://github.com/hufrea/byedpi) — the DPI bypass engine.
* [heiher/hev-socks5-tunnel](https://github.com/heiher/hev-socks5-tunnel) — the SOCKS5 tunnel.
* [dovecoteescapee/ByeDPIAndroid](https://github.com/dovecoteescapee/ByeDPIAndroid) — the original implementation of the ByeDPI-based Android app.

