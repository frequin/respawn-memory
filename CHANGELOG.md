## Unreleased
#### Fabric 26.3
- Project skeleton
- Respawn points set by beds, respawn anchors and `/spawnpoint` are remembered (3 per player, most recent first); the oldest is forgotten with a chat message
- "Respawn point memorized (n/3)" in the action bar replaces vanilla's "Respawn point set"
- A new respawn point replaces every remembered point less than 256 blocks away horizontally in the same dimension, with a "Respawn point moved" chat message for each
- A player who joins without a memory (new player, or mod added to an existing world) gets their vanilla respawn point as the first remembered point, silently
- Required on the client: a client without the mod is refused at connection with a clear message
