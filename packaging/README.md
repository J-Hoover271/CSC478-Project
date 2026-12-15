# Building the Windows installer

`build-installer.ps1` compiles the game, packs it into a jar, and runs `jpackage`. The result
bundles its own Java and JavaFX runtime, so players don't need anything installed.

## One-time setup

1. **JDK 25** with its `bin` folder on your `PATH` (`jpackage --version` should print 25.x).
2. **JavaFX 25.0.2 for Windows x64**, from <https://gluonhq.com/products/javafx/>. You need two downloads:
   - the **SDK** (used to compile), unzipped to `%USERPROFILE%\javafx\javafx-sdk-25.0.2`
   - the **jmods** (bundled into the app), unzipped to `%USERPROFILE%\javafx\javafx-jmods-25.0.2`

   If you put them somewhere else, set the `JAVAFX_SDK` and `JAVAFX_JMODS` environment variables
   to those folders.
3. **WiX** (only needed for `-Type msi` or `-Type exe`). Install either:
   - **WiX 3.14** (simplest, no .NET needed): download the binaries zip from
     <https://github.com/wixtoolset/wix3/releases>, unzip it, and add that folder to your `PATH`
     (`candle -?` should work), **or**
   - **WiX 4 or 5** (needs the .NET SDK):
     ```
     dotnet tool install --global wix --version 5.0.2
     wix extension add --global WixToolset.UI.wixext/5.0.2
     wix extension add --global WixToolset.Util.wixext/5.0.2
     ```

## Building

Run from the project folder:

```
# Test build: a folder you can run directly (no WiX needed)
powershell -ExecutionPolicy Bypass -File packaging\build-installer.ps1

# Installer
powershell -ExecutionPolicy Bypass -File packaging\build-installer.ps1 -Type msi -Version 1.0.0
```

Output goes to `dist\`: `dist\UNO\UNO.exe` for the test build, `dist\UNO-1.0.0.msi` for the
installer. Don't commit anything from `dist\` or `build\`; attach installers to a GitHub
Release instead.

## Notes

- **Raise `-Version` for every release you hand out** (`1.0.0`, `1.0.1`, ...). It must be three
  numbers. Windows only upgrades an installed copy to a higher version.
- The installer installs for the current user only, so it doesn't ask for administrator rights.
  It adds a Start menu entry and a desktop shortcut and lets the user pick the install folder.
- To give the app an icon, put a `uno.ico` file in this folder; the script picks it up
  automatically.
- The installer is not code-signed, so Windows SmartScreen will warn "Windows protected your PC"
  the first time. Click **More info → Run anyway**.
