# Create Big Cannons Separator Addon

Target: Minecraft 1.21.1, NeoForge 21.1.228, Create Big Cannons 5.11.7.

This addon adds material-matched cannon separator blocks. Place one between a barrel and a chamber. The block's `FACING` points toward the barrel side; the opposite side is treated as the chamber side.

Behavior:

- Redstone ON disconnects the separator from the chamber side.
- Redstone OFF reconnects the chamber side if the adjacent block is a compatible Create Big Cannons cannon block.
- The separator itself remains connected to the barrel side.

Build from this workspace:

```powershell
.\gradlew.bat build
```

Requires a Java 21 JDK on `PATH` or `JAVA_HOME`.

The project uses `../../work/CreateBigCannons` as an included build so the addon compiles against the checked-out CBC source. If this folder is moved elsewhere, replace the included build with a published CBC dependency or adjust the relative path in `settings.gradle`.

## Publishing to GitHub

Commit only this addon project. Do not commit `.gradle/`, `.idea/`, `build/`, `run/`, or the local `work/CreateBigCannons` checkout.

Recommended first publish flow:

```powershell
git branch -M main
git add .
git commit -m "Initial CBC separator addon"
git remote add origin https://github.com/<your-name>/<repo-name>.git
git push -u origin main
```

If the remote already exists, use `git remote set-url origin https://github.com/<your-name>/<repo-name>.git` instead of `git remote add origin ...`.

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.
