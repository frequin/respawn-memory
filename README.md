# Respawn Memory

Respawn Memory is a Minecraft (Fabric) mod that remembers your last respawn points and respawns you at the most recent one still usable.

- Remembers the last 3 distinct respawn points set by a bed, a respawn anchor or `/spawnpoint` (gamerule `respawn_memory:memory_size`).
- A new point replaces any remembered point within 256 blocks in the same dimension (gamerule `respawn_memory:replace_radius`).
- On respawn, points are tried from the most recent to the oldest. A broken bed is forgotten; an obstructed bed or an empty anchor is skipped and kept.
- No valid point: vanilla world spawn.
- One memory for all dimensions. No command, no screen; short messages explain what happens.
- Inactive in Hardcore worlds.

Status: in development. Design decisions are recorded in [docs/adr](docs/adr/).

## Requirements

Minecraft 26.3 with [Fabric Loader](https://fabricmc.net/use/) and [Fabric API](https://modrinth.com/mod/fabric-api). Required on both the server and every client.

## License

MIT
