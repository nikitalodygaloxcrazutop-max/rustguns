# Rust Guns (Fabric 1.21.11)

## Получить jar без установки чего-либо (GitHub Actions)
1. Создай репозиторий на GitHub и залей туда содержимое этой папки (вместе с `.github/`).
2. Вкладка Actions -> build -> дождись зелёной галочки -> Artifacts -> `rustguns-jar`.
3. В архиве лежит `rustguns-fabric-1.21.11-1.0.0.jar`. Ставь в `mods/` вместе с Fabric API.

## Локально
JDK 21 + Gradle 9.2.1: `gradle build` -> `build/libs/`.

## Управление
ПКМ: выстрел (АК, MP5, Томпсон: зажать для очереди). R: перезарядка. G: осмотр.
Всё в креативе, вкладка "Rust Guns".

## Если не компилируется
Версии API Minecraft 1.21.x меняются часто, а я не мог проверить сборку. Наиболее вероятные места:
- `WorldUtil.java` (getEntityWorld / getWorld)
- `GunItem.inventoryTick` и `appendTooltip` (сигнатуры)
- `RustGunsClient`: KeyBinding.Category и HudRenderCallback
