# Xulu 1.5.2 (Buildable Source)

Clean, buildable ForgeGradle source code reconstructed from a raw decompiled dump of **Xulu 1.5.2** (originally created by **Keplerqq**).

All shaded dependencies (`discord-rpc`, `alpine`, `typetools`, etc.) have been stripped from the source tree and moved to proper Gradle dependencies, decompilation errors fixed, and Mixin/Forge configurations restored so the project compiles cleanly out of the box.

## Download

If you don't want to compile it yourself, grab the pre-built mod directly from Releases:
- **[xulu-1.5.2.jar](https://github.com/Megalodon555/Xulu-1.5.2-src/releases/download/1.5.2/xulu-1.5.2.jar)**

## Building from Source

Requires **JDK 8**. Clone the repository and run the build command for your terminal:

**Windows (CMD):**
```cmd
git clone https://github.com/Megalodon555/Xulu-1.5.2-src.git
cd Xulu-1.5.2-src
gradlew build
```

**Windows (PowerShell):**
```powershell
git clone https://github.com/Megalodon555/Xulu-1.5.2-src.git
cd Xulu-1.5.2-src
.\gradlew build
```

**macOS / Linux:**
```bash
git clone https://github.com/Megalodon555/Xulu-1.5.2-src.git
cd Xulu-1.5.2-src
chmod +x gradlew
./gradlew build
```

The compiled JAR will be output to `build/libs/`.

## Credits

- **Original Client:** Keplerqq
- **Source Reconstruction & Gradle Setup:** [Megalodon555](https://github.com/Megalodon555)
