# Hidden-World-Inferno — NeoForge 1.21.1 port

Port du mod MCreator 1.20.1 Forge (modid `hiddenworlds`), reconstruit depuis le bytecode du jar (pas de sources disponibles).

Build : `gradle wrapper --gradle-version 8.10.2` puis `./gradlew build` (JDK 21) -> `build/libs/`. Test : `./gradlew runClient`.

## Etat
- Fait : 33 blocs, portail vers `hiddenworlds:hidden_world`, marqueurs de spawn (cow + dragons bookofdragons), item Inferno (machine d'etat clic droit), effets de dimension client, onglet creatif, donnees migrees au format 1.21.1 (dossiers singuliers, `neoforge:add_features`, biomes, pack_format 34).
- Non verifie : rien n'a pu etre compile ici (Maven/NeoForge bloques). Les versions du plugin ModDevGradle (2.0.78) et de NeoForge (21.1.172) sont dans build.gradle/gradle.properties : ajuste-les si Gradle ne les trouve pas.
- Non porte : rendu GeckoLib de l'Inferno (animations SwordEx/FlameSW/SwordRe, `assets/.../geo`), wingsuit, variables joueur MCreator (inutilisees), compat Curios.
- A verifier en jeu : sons des blocs (SoundType devine : AMETHYST/STONE), effet du portail, duree du cooldown (15 ticks lu dans le bytecode).
