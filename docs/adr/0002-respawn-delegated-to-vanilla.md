# Respawn is delegated to vanilla; the Respawn Memory sits beside its respawn config

The **Respawn Memory** is a persistent, `copyOnDeath` player attachment kept beside vanilla's single respawn config rather than replacing it. **Points** are created by wrapping the `setRespawnPosition` call in its three sources (bed, respawn anchor, `/spawnpoint`), not by hooking the setter itself, which vanilla also calls on every respawn. At respawn, a hook at the head of `ServerPlayer.findRespawnPositionAndUseSpawnBlock` tests Points with vanilla's own side-effect-free validation, puts the first **Valid Point**'s config on the player, and lets vanilla perform the respawn (anchor charge, world-spawn fallback and its message included) instead of teleporting the player ourselves.

## Consequences

- Hooking `findRespawnPositionAndUseSpawnBlock` rather than `PlayerList.respawn` also covers leaving the End through the exit portal once the credits have been seen, which never goes through `respawn`.
- The mod's own `setRespawnPosition` call goes through none of the wrapped sources, so no reentrancy flag is needed; the `forced` boolean could not tell them apart anyway, since `/spawnpoint` sets it.
- Vanilla's config is not always the **Most recent Point** (after respawning at an older Point, or after a failed respawn), so an anchor that vanilla sees as already set still goes through the creation rule.
- When no Point is valid, the mod hands vanilla a config it will refuse, so that vanilla's own message and world-spawn fallback apply.
