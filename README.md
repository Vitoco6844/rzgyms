# RZGyms

![RZGyms icon](src/main/resources/assets/rzgyms/icon.png)

RZGyms is a Fabric mod for Minecraft 1.21.1 focused on adding Cobblemon gym progression, badges, gym structures, and trainer-related progression through integrations with Cobblemon and RCTrainer.

## Features

* Gym badge system.
* Badge storage and player progression.
* League progression tracking.
* Gym structure data for generated or placed arenas.
* Integration layer for RCTrainer/RCT progression.
* Custom resources for structures, assets, and data-driven content.

## Requirements

This project targets:

* Minecraft 1.21.1
* Java 21
* Fabric Loader
* Fabric API
* Cobblemon
* RCTrainer API / RCTMod

The full in-game dependency list is declared in:

* `src/main/resources/fabric.mod.json`

Some dependencies may be used locally during development and are intentionally not committed as `.jar` files.

Legendary Monuments is downloaded through Modrinth for development builds. The version used for compiling is configured in `gradle.properties`, while the runtime compatibility rule is `legendarymonuments >=8.0` in `fabric.mod.json`.

## Development

Clone the repository, open it with IntelliJ IDEA, and import it as a Gradle project.

Useful Gradle tasks:

```bash
./gradlew build
./gradlew runClient
```

On Windows:

```bash
gradlew.bat build
gradlew.bat runClient
```

## Repository Notes

The repository is intended to track source code and project configuration. Local game runs, Gradle caches, IntelliJ settings, generated builds, logs, worlds, screenshots, and local mod `.jar` files are ignored.

## Credits

Trainer skin credits and related attribution are listed in:

* `RZGYMS_TRAINER_SKIN_CREDITS.md`

## License

This project currently uses the CC0-1.0 license. See `LICENSE`.
