# Balance values are gamerules, not config files

The mod has no config file, server or client side; its balance values (`respawn_memory:memory_size`, `respawn_memory:replace_radius`) are namespaced gamerules. Gamerules are per world, editable in game by an op without a restart, and visible at world creation, which suits values meant to be tuned through playtesting; a config file would apply to the whole server and need a restart.
