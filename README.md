# Load My Fxxking Books (`lmfb`)

Minecraft 1.20.1 Architectury (Fabric + Forge) Kotlin mod skeleton targeting Patchouli (`1.20.1-84`).

> Skeleton only — ready for your own Patchouli interception Mixins and error-handling logic.

## Build

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
.\gradlew.bat :common:build :fabric:build :forge:build
```

## Run Client (Dev)

```powershell
.\gradlew.bat :fabric:runClient
.\gradlew.bat :forge:runClient
```
