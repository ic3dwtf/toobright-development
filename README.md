# TooBright

TooBright is a client-side accessibility mod for Minecraft. It provides adjustable world brightness, contrast, and saturation, plus a few controls for intense visual effects.

## Supported versions

Each Minecraft version has its own branch:

| Branch | Minecraft |
| --- | --- |
| `1.21.11` | 1.21.11 |
| `26.1.1` | 26.1.1 |
| `26.1.2` | 26.1.2 |
| `26.2` | 26.2 |
| `26.3` | 26.3 |

The `1.21.11` branch is the default branch. Use a jar built for the exact Minecraft version you launch.

## Configuration

The settings screen uses YACL and is available through Mod Menu. The mod does not add a button to Minecraft's Options screen.

## Build all versions

Install JDK 25 or newer and make it available in `PATH` or `JAVA_HOME`. From the repository root, run:

```powershell
.\build-all.ps1
```

The script builds each local version branch and copies its jar to `dist/<version>`. To also launch each test client, run `.\build-all.ps1 -Launch` and close each Minecraft window when finished.

To build selected branches, pass their version numbers with `-Versions`, for example `.\build-all.ps1 -Versions 26.2,26.3`.

Jars use the configured archive name, loader, mod version, and Minecraft version; for example, `toobright-fabric-1.0.0+mc1.21.11.jar`.

## Compatibility

The color adjustments run as a post effect after the world render. Shader packs and Iris are unsupported.
