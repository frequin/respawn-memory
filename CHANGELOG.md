## Unreleased
#### Fabric 26.3
- Project skeleton
- Respawn points set by beds, respawn anchors and `/spawnpoint` are remembered (3 per player, most recent first); the oldest is forgotten with a chat message
- "Respawn point memorized (n/3)" in the action bar replaces vanilla's "Respawn point set"
- A new respawn point replaces every remembered point less than 256 blocks away horizontally in the same dimension, with a "Respawn point moved" chat message for each
- Gamerules `respawn_memory:memory_size` (default 3, 1 to 9) and `respawn_memory:replace_radius` (default 256, 0 to 4096), in the "Player" category of the world creation screen; changes apply from the next respawn point
- On respawn (death, or leaving the End), the player respawns at the most recent valid respawn point, in any dimension. Skipped points get a chat message; a point whose bed or anchor is gone (or whose dimension no longer exists) is removed, an obstructed point or an empty anchor is kept. No valid point: vanilla world spawn and message
- A player who joins without a memory (new player, or mod added to an existing world) gets their vanilla respawn point as the first remembered point, silently
- Inactive in Hardcore worlds: vanilla behaviour and messages, no memory
- Required on the client: a client without the mod is refused at connection with a clear message
