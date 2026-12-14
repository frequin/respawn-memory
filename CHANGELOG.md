## Version 1.0.0
#### Fabric 26.3
First release.
- Remembers the last 3 distinct respawn points set by a bed, a respawn anchor or `/spawnpoint`, most recent first; the oldest is forgotten with a chat message.
- "Respawn point memorized (n/3)" in the action bar replaces vanilla's "Respawn point set".
- A new respawn point replaces every remembered point less than 256 blocks away horizontally in the same dimension, with a "Respawn point moved" chat message for each.
- On respawn (death, or leaving the End), the player respawns at the most recent valid point, in any dimension. Skipped points get a chat message: a point whose bed or anchor is gone (or whose dimension no longer exists) is forgotten; an obstructed point or an empty anchor is kept. No valid point: vanilla world spawn, with a message.
- Gamerules `respawn_memory:memory_size` (default 3, 1 to 9) and `respawn_memory:replace_radius` (default 256, 0 to 4096), in the "Player" category of the world creation screen; changes apply from the next respawn point.
- A player who joins without a memory (new player, or mod added to an existing world) gets their vanilla respawn point as the first remembered point, silently.
- Inactive in Hardcore worlds: vanilla behaviour and messages, no memory.
- Required on both the server and every client: a client without the mod is refused at connection with a clear message.
