# Spec : Mémoire de réapparition (`respawn_memory`)

Mod maison du modpack nomade. Minecraft Java 26.3, Fabric, Java 25. Ce document se suffit à lui-même : avec le glossaire, il permet d'implémenter le mod.

## Vocabulaire

- **Mémoire de réapparition** : les trois derniers lieux de réapparition distincts définis par le joueur ; il réapparaît au plus récent encore utilisable. À éviter : historique de spawn, respawn multiple.
- **Point** : un lieu de réapparition mémorisé. Il garde sa position (dimension + bloc), son orientation et sa **sorte** : lit, ancre (ancre de réapparition) ou commande (`/spawnpoint`).
- **Point le plus récent** : la tête de la Mémoire. Les points sont rangés du plus récent au plus ancien.
- **Rayon de remplacement** : distance horizontale en dessous de laquelle un nouveau point remplace un point mémorisé.
- **Point valide** : point où la validation vanilla accepte de faire réapparaître le joueur à l'instant de la réapparition (bloc présent, ancre chargée, place libre).

## 1. But et périmètre

Un joueur nomade pose des lits partout. En vanilla, chaque nouveau lit efface le précédent : un lit cassé ou une ancre vide renvoie au spawn du monde, parfois à des milliers de blocs. La Mémoire garde les derniers lieux de réapparition et fait réapparaître au plus récent encore utilisable. Poser un lit en route ne coûte plus la base précédente, et perdre un lit ne renvoie pas au départ.

Le mod contient :
- la mémorisation des points (lit, ancre, `/spawnpoint`) et la règle de remplacement par rayon ;
- le choix du point à la réapparition ;
- les messages qui rendent la Mémoire lisible.

Le mod est **autonome**. Il ne dépend d'aucun autre mod maison du modpack (Cœurs max partagés, Capsule, Carte du fort) ni d'aucun mod tiers en dehors de Fabric API. Il se publie seul. Il suit les règles vanilla des modes de jeu : un joueur passé en spectateur par un autre mod est traité comme n'importe quel spectateur.

## 2. Règles de jeu

Les règles sont les mêmes à toutes les difficultés. Seul le hardcore change tout.

| Difficulté | Taille de la Mémoire | Rayon de remplacement |
|---|---|---|
| Paisible, facile, normal, difficile | 3 (`memory_size`) | 256 blocs (`replace_radius`) |
| Hardcore (drapeau du monde) | mod inactif | mod inactif |

### Création d'un point

- Trois sources créent un point : un **lit** (dormir, ou cliquer sur un lit quand vanilla définit le point de réapparition), une **ancre de réapparition** chargée (clic qui définit le point), la commande **`/spawnpoint`** (y compris sur un autre joueur : le point entre dans la Mémoire du joueur visé).
- Le nouveau point passe **en tête** de la Mémoire.
- **Remplacement** : tout point déjà mémorisé situé dans la **même dimension** et à moins du rayon de remplacement (distance horizontale, en blocs, sans conversion Nether ↔ Overworld) du nouveau point est retiré. Il est remplacé par le nouveau point, quelle que soit sa sorte et sa place dans la Mémoire. Plusieurs points peuvent être remplacés d'un coup.
- **Réutilisation** : redéfinir le point sur un lit ou une ancre déjà mémorisé (même dimension, même position) le remet en tête, sans doublon. Même règle pour un `/spawnpoint` à la position exacte d'un point mémorisé.
- **Oubli** : au-delà de la taille de la Mémoire, le point le plus ancien est oublié, avec un message.
- Le spawn du monde n'entre jamais dans la Mémoire.

### Choix à la réapparition

- À chaque réapparition (mort, ou sortie de l'End par le portail de fin), le joueur réapparaît au **point le plus récent encore valide**. Le choix est automatique, sans écran.
- Les points sont testés du plus récent au plus ancien avec la **validation vanilla** :
  - lit : présent, place libre autour ;
  - ancre : présente, au moins une charge, place libre autour ;
  - commande : place libre à la position (pas de tolérance autour, comme vanilla).
- Point invalide : il est **ignoré** au profit du suivant, avec un message.
  - Il est **retiré** de la Mémoire seulement si son bloc a disparu (lit cassé, ancre détruite, ou dimension absente).
  - Une ancre vide ou une place obstruée **garde** son point, qui redevient utilisable quand on la recharge ou la dégage.
- Le choix ne réordonne pas la Mémoire : réapparaître sur le deuxième point ne le remet pas en tête.
- Aucun point valide : réapparition au spawn du monde, message vanilla conservé. Les points non retirés restent mémorisés.
- Mémoire vide : comportement vanilla.

### Dimensions

- Une seule Mémoire pour toutes les dimensions, sans priorité à la dimension de la mort. On peut mourir dans l'Overworld et réapparaître sur une ancre du Nether, et inversement.
- Les règles vanilla des blocs restent : un lit ne définit pas de point hors de l'Overworld (il explose), une ancre ne définit pas de point hors du Nether (elle explose).
- L'ancre consomme une charge par réapparition, selon les règles vanilla.

### Mondes existants et joueurs nouveaux

- Un joueur sans Mémoire (nouveau joueur, ou mod ajouté à un monde existant) dont le point de réapparition vanilla est défini reçoit ce point comme premier point de sa Mémoire, à sa connexion, sans message.
- Un joueur sans point défini commence avec une Mémoire vide.

### Contrôle

Aucune commande joueur, aucun écran, aucun oubli manuel. Pour vider sa Mémoire, on casse ses lits ; un op peut remplacer un point par `/spawnpoint`.

### Modes de jeu

| Mode | Création de points | Choix à la réapparition |
|---|---|---|
| Survie, aventure, créatif | oui | oui |
| Spectateur (y compris partie terminée par un autre mod) | par `/spawnpoint` seulement (un spectateur ne dort pas) | oui, si le joueur réapparaît |
| Hardcore (drapeau du monde) | mod inactif | mod inactif |

En hardcore, le mod lit lui-même le drapeau du monde et ne fait rien : la mort vanilla du hardcore s'applique (mort → spectateur), sans Mémoire, sans message.

### Interaction avec le reste du modpack

Aucune. Le mod ignore la fin de partie, la Capsule et la Carte du fort. Un point peut se trouver n'importe où, y compris dans une structure déjà pillée.

## 3. Objets, recettes, tags

Aucun objet, aucune recette, aucun tag.

## 4. Réglages

Aucun fichier de config, ni côté serveur ni côté client. Les valeurs d'équilibrage sont des gamerules namespacées, propres au monde, réglables en jeu par un op et visibles à la création du monde. Les défauts du mod sont ceux du modpack. Une valeur hors bornes est ramenée à la borne la plus proche. Aucune gamerule n'active ou ne désactive le mod : pour cela, on retire le mod.

| Gamerule | Défaut | Bornes | Sens |
|---|---|---|---|
| `respawn_memory:memory_size` | 3 | 1 à 9 | nombre de points mémorisés |
| `respawn_memory:replace_radius` | 256 | 0 à 4096 | rayon de remplacement, en blocs, distance horizontale (0 = pas de remplacement, sauf réutilisation du même lit, de la même ancre ou de la même position) |

Changement en cours de partie : effet immédiat, sans rattrapage.
- `memory_size` baissé : les points en trop restent jusqu'au prochain point créé. Ils sont alors oubliés, les plus anciens d'abord, avec le message habituel pour chacun. D'ici là, ils servent à la réapparition.
- `memory_size` relevé : la Mémoire peut grandir dès le prochain point.
- `replace_radius` : vaut pour les points créés ensuite. Les points déjà mémorisés ne sont pas fusionnés.

Datapack : rien.

### Commandes

Aucune commande propre au mod. `/spawnpoint` (vanilla) crée un point (section 2).

## 5. Retour au joueur

Le mod est **requis côté client et côté serveur**. Un client sans le mod est refusé à la connexion avec un message clair. Aucun son ajouté. Aucun HUD, aucun écran.

Tous les messages vont **au seul joueur concerné**. Les coordonnées sont celles du bloc du point. La dimension s'affiche par son nom traduit (« Overworld », « Nether », « End » ; pour une dimension moddée, son identifiant). Le libellé du point suit sa sorte : « lit », « ancre », « point fixé par commande ».

| Événement | Canal | Texte (fr_fr) |
|---|---|---|
| Point créé (ou réutilisé, remis en tête) | barre d'action, à la place du message vanilla « Point de réapparition défini » | « Point de réapparition mémorisé (2/3) » (points mémorisés après l'ajout / taille de la Mémoire) |
| Point remplacé (un message par point remplacé) | chat | « Point de réapparition déplacé (remplace le lit à x, z) » |
| Point oublié (un message par point oublié) | chat | « Point oublié : lit à x y z (Overworld) » |
| Point ignoré à la réapparition, bloc présent | chat, après la réapparition | « Lit à x y z obstrué : réapparition au point suivant » (ancre vide : « Ancre à x y z vide : réapparition au point suivant ») |
| Point ignoré et retiré, bloc disparu | chat, après la réapparition | « Lit à x y z détruit : réapparition au point suivant » |
| Aucun point valide | message vanilla conservé | (vanilla) |

- Quand un même événement crée un point et en remplace ou oublie d'autres, le message de création vient en barre d'action et les autres en chat.
- Pour `/spawnpoint` : le retour de commande vanilla est conservé pour l'appelant ; le joueur visé reçoit les messages ci-dessus.
- « Point suivant » vaut aussi quand le joueur finit au spawn du monde : le dernier message est alors le message vanilla.

Localisation : le mod livre `en_us` (source et repli) et `fr_fr`. Tous les textes ci-dessus passent par des clés de traduction (préfixe `respawn_memory.`). Le texte anglais est la traduction directe du français.

## 6. Approche technique

Fabric API + quelques mixins. Références de hooks à jour sur 26.3 : Save Point (MIT) et Better Respawn (ARR : s'inspirer, ne pas copier). Remember Me (MIT, 1.21.1) fait déjà une Mémoire avec repli sur le dernier point valide.

- **Stockage** : un `AttachmentType` sur le joueur, `persistent(Codec)` + `copyOnDeath()`. Valeur immuable : une liste ordonnée d'entrées `{ RespawnConfig, sorte }` (`ServerPlayer.RespawnConfig(LevelData.RespawnData(GlobalPos, yaw, pitch), forced)`, codec `RespawnConfig.CODEC`). La sorte est fixée à la création, d'après le bloc à la position (lit si `#minecraft:beds`, ancre si `respawn_anchor`, commande sinon). Remplacée par `setAttached` / `modifyAttached` à chaque changement.
- **Définition d'un point** : `@WrapOperation` sur l'appel de `ServerPlayer.setRespawnPosition(RespawnConfig, boolean showMessage)` dans les trois sources (`ServerPlayer.startSleepInBed`, `RespawnAnchorBlock.useWithoutItem`, `SetSpawnCommand.setSpawn`), et non en `HEAD` du setter : vanilla l'appelle aussi pendant chaque réapparition (`copyRespawnPosition` sur le nouveau joueur, avec `showMessage = false` comme `/spawnpoint`, avant la copie des attachments par Fabric), qu'il ne faut pas prendre pour un nouveau point.
  - Appliquer la règle de création (remplacement, réutilisation, oubli), envoyer nos messages, et laisser vanilla enregistrer la config avec `showMessage` forcé à `false` (le message vanilla est remplacé). Nos messages sont envoyés quel que soit `showMessage` (`/spawnpoint` passe `false`).
  - Une config nulle (vanilla efface le point) ne passe par aucune des trois sources : la Mémoire n'est pas touchée.
  - Les appels faits par le mod lui-même (choix à la réapparition, qui appelle `setRespawnPosition` directement) n'appellent pas ces trois sources : pas besoin de drapeau de réentrance pour les distinguer. Le booléen `forced` ne peut pas servir à les reconnaître : `/spawnpoint` le pose déjà.
- **Réutilisation** (vérifié sur 26.3) : le lit (`startSleepInBed`) et `/spawnpoint` appellent toujours `setRespawnPosition`, même sur la position déjà enregistrée ; la réutilisation de la tête passe donc par le hook et envoie le message de création. L'ancre, elle, ne l'appelle pas quand la position est celle de la config vanilla (retour `CONSUME` muet). Or la config vanilla n'est pas toujours la tête de la Mémoire (après une réapparition sur un point plus ancien, ou une réapparition ratée qui la laisse nulle). On enveloppe donc aussi l'appel `isSamePosition` de `useWithoutItem` : quand il répond vrai, la règle de création s'applique quand même (remise en tête, message), sans le son vanilla.
- **Choix à la réapparition** : en `HEAD` de `ServerPlayer.findRespawnPositionAndUseSpawnBlock(boolean, PostTeleportTransition)`, et non de `PlayerList.respawn`. Vérifié sur 26.3 : cette méthode a exactement deux appelants, `PlayerList.respawn` (mort, et première sortie de l'End après le générique, `wonGame`) et `EndPortalBlock.getPortalDestination` (sorties de l'End suivantes, `seenCredits` : simple téléportation du même joueur, sans `respawn` ni `AFTER_RESPAWN`). Un hook sur `respawn` raterait ce second chemin.
  - Parcourir la Mémoire du plus récent au plus ancien, en s'arrêtant au premier point valide (les plus anciens ne sont pas testés). Pour chaque point : si la dimension n'existe pas, ou si le bloc attendu n'est plus là selon la sorte (lit : `#minecraft:beds` ; ancre : `respawn_anchor` ; commande : jamais), le point est ignoré et retiré. Sinon la validation vanilla tranche : `ServerPlayer.findRespawnAndUseSpawnBlock(ServerLevel, RespawnConfig, false)` (privée statique, appelée par un `@Invoker`), qui ne lit pas la config du joueur. Refus : ancre non forcée à 0 charge = « vide », sinon « obstrué » ; le point est gardé.
  - Retirer de la Mémoire les points disparus, puis poser la config du premier point valide sur le joueur (`setRespawnPosition(config, false)` appelé directement : il ne passe par aucune des trois sources enveloppées, donc ni message de création ni changement de Mémoire, sans drapeau de réentrance) et laisser vanilla faire la réapparition, qui consomme la charge d'ancre selon ses règles.
  - Aucun point valide : poser la config du point le plus récent testé (même s'il vient d'être retiré) ; vanilla échoue (`missingRespawnBlock`), envoie son message et utilise le spawn du monde ; le nouveau joueur n'hérite d'aucune config. Mémoire vide : on ne touche à rien.
  - Envoyer les messages des points ignorés depuis ce hook, au joueur qui réapparaît (`sendSystemMessage`, même connexion que le nouveau joueur). Ils partent ainsi avant le paquet `NO_RESPAWN_BLOCK_AVAILABLE` que vanilla envoie pendant `respawn` (le message vanilla est donc le dernier), ce que `AFTER_RESPAWN` (en fin de `respawn`) ne permettrait pas.
  - Clés des messages : `respawn_memory.skipped.<sorte>.<raison>` avec la sorte `bed`, `anchor`, `command` et la raison `obstructed`, `empty` (ancre seulement), `gone` (bloc ou dimension disparu). Les combinaisons hors du tableau de la section 5 suivent le même modèle (« Ancre à x y z obstruée », « Ancre à x y z détruite », « Point fixé par commande à x y z obstrué », « Point fixé par commande à x y z introuvable » quand sa dimension n'existe plus).
  - **Vérifié sur 26.3** : le booléen de `findRespawnPositionAndUseSpawnBlock` (`consumeSpawnBlock`) ne fait qu'une chose : à `true`, retirer une charge à une ancre non forcée quand une place pour se relever existe. À `false`, aucune modification du monde ; la lecture du bloc charge le chunk dans tous les cas. La mort passe `true`, les deux sorties de l'End passent `false` (pas de charge consommée en sortant de l'End, comme vanilla).
  - Limites connues : un point de dimension absente gardé pour vanilla en dernier recours ne donne pas le message vanilla (vanilla ne l'envoie pas quand la dimension manque) ; sur le chemin du portail de l'End, vanilla n'envoie jamais son message.
- **Import au premier chargement** : à `ServerPlayConnectionEvents.JOIN`, si l'attachment est absent et que `getRespawnConfig()` est non nul, créer la Mémoire avec ce point.
- **Hardcore** : lire le drapeau du monde et court-circuiter tous les hooks (définition d'un point, y compris la branche muette de l'ancre ; choix à la réapparition ; import). Vanilla reste intact : son message « Point de réapparition défini » n'est plus remplacé, et sa mort hardcore (réapparition puis spectateur) s'applique. Le code est dupliqué dans chaque mod maison, sans contrat commun.
  - **Vérifié sur 26.3** : `MinecraftServer#isHardcore()` (lit `worldData.isHardcore()`), appelé depuis le joueur par `player.level().getServer().isHardcore()`. C'est aussi ce que lit vanilla pour passer le joueur en spectateur après la réapparition (`ServerGamePacketListenerImpl.handleClientCommand`). Le serveur de game tests le surcharge à `false`.
- **Gamerules** : enregistrées par l'API de gamerules de Fabric, catégorie « joueur ».
- **Client requis** : refus à la connexion d'un client sans le mod (vérification de canal réseau ou de version du mod). Le client ne porte que les traductions et les noms de dimension.
- **À tester** : cohabitation avec un mod qui modifie aussi la réapparition (aucun n'est prévu dans le modpack) ; un lit de couleur, un lit en partie cassé (pied seul) ; une ancre explosée par un autre joueur.

## 7. Critères d'acceptation

1. Nouveau monde : dormir dans un lit affiche « Point de réapparition mémorisé (1/3) » en barre d'action, à la place du message vanilla.
2. Poser et utiliser trois lits à plus de 256 blocs les uns des autres donne « (3/3) ». Un quatrième lit lointain affiche « (3/3) » et, dans le chat, « Point oublié : lit à x y z (Overworld) » pour le premier.
3. Avec trois lits mémorisés A (ancien), B, C (récent), mourir réapparaît en C.
4. Casser le lit C puis mourir : réapparition en B, message « Lit à x y z détruit : réapparition au point suivant » ; C n'est plus dans la Mémoire (un nouveau lit affiche « (3/3) » sans oublier A).
5. Obstruer le lit C (blocs autour) puis mourir : réapparition en B, message « Lit à x y z obstrué : réapparition au point suivant » ; dégager C puis mourir : réapparition en C.
6. Dormir dans un lit à 100 blocs de B : B est remplacé, message « Point de réapparition déplacé (remplace le lit à x, z) », la Mémoire garde 3 points au plus sans oublier A.
7. Un lit dans l'Overworld à x = 100 et une ancre dans le Nether à x = 100 ne se remplacent pas (dimensions différentes).
8. Redormir dans le lit A (le plus ancien) le remet en tête : la mort suivante réapparaît en A ; aucun doublon.
9. Ancre chargée dans le Nether en tête, mort dans l'Overworld : réapparition sur l'ancre, une charge consommée. Ancre vide : point ignoré avec « Ancre à x y z vide : réapparition au point suivant », point conservé.
10. Tous les points invalides : réapparition au spawn du monde avec le message vanilla.
11. `/spawnpoint Alex` crée un point de sorte commande dans la Mémoire d'Alex, qui reçoit le message de création.
12. Gamerule `replace_radius` à 0 : deux lits voisins sont tous deux mémorisés ; redormir dans le même lit ne crée pas de doublon.
13. Gamerule `memory_size` passée de 3 à 1 : les points restent jusqu'au prochain lit, qui fait oublier les deux plus anciens avec deux messages.
14. Sortie de l'End par le portail de fin : arrivée au point le plus récent valide.
15. Mod ajouté à un monde existant : un joueur qui avait un lit le garde comme premier point.
16. Multi : chaque joueur a sa propre Mémoire ; les messages ne vont qu'au joueur concerné.
17. Mémoire conservée après déconnexion, redémarrage du serveur et plusieurs morts.
18. Monde hardcore : aucun message du mod, mort vanilla du hardcore.
19. Le mod seul (sans autre mod maison ni Couche d'intégration) se lance et fonctionne. Les autres mods du modpack se lancent sans lui.
20. Client sans le mod : refusé à la connexion avec un message clair.
21. Client en anglais : tous les textes sont en anglais, sans clé brute visible.

## 8. Hors périmètre et réglages laissés au playtest

Hors périmètre :
- écran de choix du point à la réapparition ;
- commande pour lister ou oublier des points ;
- priorité à la dimension de la mort ou au point le plus proche ;
- affichage des points (HUD, carte, boussole) ;
- point de réapparition partagé entre joueurs ;
- tout lien avec la fin de partie, la Capsule ou les structures.

Laissé au playtest (valeurs de départ ci-dessus) :
- la taille de la Mémoire ;
- le rayon de remplacement.

## 9. Dépôt

- Dépôt GitHub public `frequin/respawn-memory`, licence MIT.
- Squelette calqué sur `frequin/adventurers-compass` : branche par défaut `fabric-26.3`, Gradle (Fabric Loom), `README.md`, `CHANGELOG.md`, `AGENTS.md`, `GLOSSARY.md` restreint aux termes du mod (Mémoire de réapparition, Point, Point le plus récent, Rayon de remplacement, Point valide), `docs/`, CI `build.yml`.
- Identifiant du mod : `respawn_memory`.
- Le dépôt est créé au début de l'implémentation, pas avant. Cette spec y est alors copiée en `docs/spec.md`, qui fait foi ensuite. La copie de ce dépôt du modpack est alors figée.
