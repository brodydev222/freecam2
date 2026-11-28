# Freecam Underground (Fabric, MC 1.21.4)

Build:   ./gradlew build     (needs JDK 21; gradle wrapper: run `gradle wrapper` once)
Output:  build/libs/freecam-underground-1.0.0.jar -> put in .minecraft/mods with Fabric API

Controls:
  G         toggle freecam (rebindable in Controls)
  WASD      fly in the direction you're looking
  Space     up      Shift  down      Sprint (Ctrl)  3x speed
Your real character stays frozen where it was.
Tweak SPEED / SPRINT_MULT in FreecamMod.java.

## Build with GitHub (no setup needed)
1. Create a new GitHub repo and upload everything in this folder
   (make sure the hidden `.github` folder goes up too).
2. Open the repo's **Actions** tab and wait for "Build mod" to finish (~2-3 min).
3. Click the finished run, scroll to **Artifacts**, download `freecam-underground`.
4. Unzip it and use the .jar in your mods folder with Fabric API.
(If a run fails, open it and read the error log.)
