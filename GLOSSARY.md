# Respawn Memory

Minecraft (Fabric) mod that remembers a player's last respawn locations and respawns them at the most recent one still usable.

## Language

**Respawn Memory**:
The last distinct respawn locations set by a player (three by default), ordered from most recent to oldest. The player respawns at the most recent **Valid Point**.
_Avoid_: spawn history, multi-respawn

**Point**:
A remembered respawn location. It keeps its position (dimension + block), its orientation and its kind: bed, anchor (respawn anchor) or command (`/spawnpoint`).
_Avoid_: spawn, home, waypoint

**Most recent Point**:
The head of the **Respawn Memory**.
_Avoid_: last point, active point

**Replace radius**:
Horizontal distance, within the same dimension, below which a new **Point** replaces a remembered **Point**.
_Avoid_: merge radius, zone

**Valid Point**:
A **Point** where vanilla validation accepts to respawn the player at the moment of respawning (block present, anchor charged, room to stand).
_Avoid_: usable point, available point
