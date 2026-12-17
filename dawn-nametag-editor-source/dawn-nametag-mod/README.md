# Dawn Nametag Editor (Fabric 1.21.11, Gradle 9.2.0)

Build:   ./gradlew build        (Windows: .\gradlew.bat build)
Output:  build/libs/dawn-nametag-editor-1.0.0.jar  -> put in .minecraft/mods with Dawn, Fabric API and Mod Menu.
Config:  Mod Menu -> Dawn Nametag Editor (saved to config/dawnnametag.json).

How animation works: the mod keeps one normal 522x577 texture registered as feather:textures/gui/dawn_icon.png
and repaints it every tick, so Dawn never sees a frame sheet.
