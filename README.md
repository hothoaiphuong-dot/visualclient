# Visual Client (Fabric 1.21.11)

HUD + ClickGUI (Right Shift). Chi co tinh nang hien thi, khong co cheat.

## Build
1. Cai JDK 21.
2. Vao https://fabricmc.net/develop , chon Minecraft 1.21.11 va cap nhat
   `yarn_mappings`, `loader_version`, `fabric_version` trong gradle.properties.
3. Trong thu muc nay chay:  `gradle wrapper`  (can Gradle 9.x)  roi  `./gradlew build`
   (Windows: `gradlew.bat build`)
4. File mod nam o `build/libs/visualclient-1.0.0.jar` -> bo vao thu muc `mods`.

## Dung
- Right Shift: mo/dong ClickGUI
- Chuot trai: bat/tat module, keo slider
- Chuot phai: mo cai dat cua module
- Config tu luu o `config/visualclient.properties`
