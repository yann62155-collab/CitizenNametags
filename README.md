# CitizenNametags

Mod serveur pour Minecraft 1.21.1 / NeoForge 21.1.215.

## Fonctionnalité
Masque les nametags au-dessus de la tête des joueurs en utilisant la visibilité des noms des équipes du scoreboard. Aucun mod client n'est requis.

## Compilation
Prérequis : JDK 21.

```bash
gradle build
```

Le JAR est généré dans `build/libs/citizennametags-1.0.0.jar`.

## Installation
Déposer le JAR dans le dossier `mods` du serveur NeoForge, puis redémarrer.

**Note :** la visibilité des nametags est une propriété des équipes du scoreboard. Le mod la règle sur NEVER pour les équipes existantes et place les joueurs sans équipe dans une équipe dédiée. Cela peut interagir avec les plugins/mods qui gèrent le scoreboard ou les équipes.
