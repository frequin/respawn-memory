# Mémoire de réapparition

Mod Minecraft (Fabric) qui garde les derniers lieux de réapparition d'un joueur et le fait réapparaître au plus récent encore utilisable.

## Langage

**Mémoire de réapparition**:
Les derniers lieux de réapparition distincts définis par le joueur (trois par défaut). Il réapparaît au plus récent encore utilisable.
_Avoid_: historique de spawn, respawn multiple

**Point**:
Un lieu de réapparition mémorisé. Il garde sa position (dimension + bloc), son orientation et sa sorte : lit, ancre (ancre de réapparition) ou commande (`/spawnpoint`).
_Avoid_: spawn, home, waypoint

**Point le plus récent**:
La tête de la Mémoire. Les Points sont rangés du plus récent au plus ancien.
_Avoid_: dernier point, point actif

**Rayon de remplacement**:
Distance horizontale, dans la même dimension, en dessous de laquelle un nouveau Point remplace un Point mémorisé.
_Avoid_: rayon de fusion, zone

**Point valide**:
Point où la validation vanilla accepte de faire réapparaître le joueur à l'instant de la réapparition (bloc présent, ancre chargée, place libre).
_Avoid_: point utilisable, point disponible
