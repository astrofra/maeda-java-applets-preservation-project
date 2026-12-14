# Rapport de première réactivation — 1 octobre 2026

## Identification et récupération

La page fournie porte le titre « do re mi-chi » et déclare `game1.class`, `CODEBASE=http://www.maedastudio.com/1998/shisgame1/`, 500 × 250 pixels. Le seul paramètre est `ticket=12157` ; aucun paramètre `sounds` ou `topgamers` n’est présent.

Le chemin du site situe l’œuvre en 1998. Le pied de page porte un copyright 2005. Les en-têtes des classes et des médias indiquent une modification le 7 janvier 2017. Ces dates ne permettent pas de dater la compilation originale. Les trois classes utilisent le format 45.3 et leur attribut SourceFile désigne `game1.java` ; ce fichier source original n’a pas été retrouvé.

Graphe applicatif fermé : `game1` → `game1panel` → `IdlePanel3`. Les autres références sont des classes de plateforme. L’inspection statique et la lecture des deux décompilations ne révèlent ni chargement par réflexion ni média graphique externe. Les fontes et signatures sont des tableaux embarqués.

33 noms audio sont construits dans `loadsnds` : 12 `a`, 8 `b`, 13 `x`. Les cases 20–23 du tableau intermédiaire de 37 sons restent vides mais ne sont jamais indexées par la table de lecture. Les 64 positions finales contiennent toutes une référence de son. Les 61 cases du parcours et les séquences musicales suffisent à utiliser les 33 fichiers.

Originaux manquants : `3a`, `6a`, `9a`, `11a`, `2b`, `5b`, `x1`, `x4`, `x7`, `x12` (extension `.au`). L’index HTTP du répertoire les omet également. Il contient trois autres notes `9b`, `10b`, `11b`, archivées comme références ; seules `9b` et `11b` sont nécessaires aux reconstructions actuelles. Voir le manifeste d’archive et `recovery-limitations.txt` pour les pistes explorées et les limites de la recherche Wayback.

Les téléchargements ont été vérifiés par format et structure, puis inventoriés avec SHA-256. Les sources CFR 0.152 et Procyon 0.6.0 sont conservées séparément. Le corps CFR du jeu sert de base au port ; héritage, constantes, construction du parcours et indexation audio ont été confrontés à Procyon et à `javap`. La comparaison dynamique avec les classes originales fournit une vérification indépendante des décompilateurs.

## Comportement conservé et adaptations

- Surface logique 500 × 250 ; agrandissement entier optionnel, interpolation au plus proche et coordonnées souris ramenées à la surface logique.
- Rectangles, couleurs AWT, tableaux de la fonte et des signatures, divisions entières, score, vies, largeur de difficulté 51 → 11 par pas de 2 et hasard `java.util.Random` conservés.
- Le moteur original redessine depuis un thread toutes les 10 ms environ, avec un pas immédiat à l’appui et au relâchement. Le port conserve cet intervalle nominal et ces pas supplémentaires, mais les exécute sur l’EDT. La cadence effective reste dépendante du système ; elle n’a pas été comparée à une machine de 1998.
- Le calcul et le dessin historiques restent réunis dans un pas de simulation sur une image tampon. L’exposition de la fenêtre ne fait que copier cette image et ne fait pas avancer le jeu.
- Souris moderne : déplacement, appui, glisser, relâchement et sortie. Une perte de focus libère le bouton pour éviter un glisser bloqué. Le temps de jeu continue à s’écouler lorsque la fenêtre perd le focus ou est réduite.
- Horloge monotone pour les durées ; horloge civile pour l’heure affichée. Dans les replays uniquement, les deux sont remplacées par des valeurs déterministes.
- `Thread.stop`, dessin direct via `getGraphics()` du composant et dépendances `java.applet` supprimés du port. Les ressources proviennent du JAR, les lignes audio d’un worker dédié qui se ferme avec la fenêtre.
- Le ticket reste 0 dans le port : dans l’applet, le panneau est construit avant la lecture de `ticket=12157` et la valeur lue n’est jamais transmise. Aucun classement n’est demandé par le HTML et aucun service en ligne n’a été ajouté.

### Correction de première partie

Le bytecode laisse `t_playstart=0` au tout premier GO. Au pas suivant, il teste l’expiration des 60 secondes avant de remettre l’horloge à jour pour l’animation d’ouverture. Une date actuelle provoque donc une perte de vie immédiate. `original-first-start.log` le confirme : état 4, deux vies restantes. Le port initialise `t_playstart` lors du premier GO ; le test de non-régression utilise une époque actuelle. Le replay comparatif commence à 1 000 ms pour permettre au bytecode inchangé de passer ce défaut.

## Audio et reconstructions

Les originaux AU sont mono, mu-law, 8 kHz, avec environ une demi-seconde de données. Ils restent inchangés. Java Sound les convertit en PCM 16 bits en mémoire, ouvre une voix `Clip` par fichier et redémarre cette voix à chaque demande. Les notes distinctes peuvent se superposer. Les motifs historiques sont servis toutes les 500 ms ; le mapping de 64 positions n’est pas modifié.

Les fréquences observées suggèrent une gamme chromatique `a` de do4 à si4, une gamme `b` à l’octave supérieure et des accords majeurs `x`. L’accordage réel varie légèrement d’un fichier à l’autre ; les rapports sont appliqués aux sons existants sans les réaccorder artificiellement sur un diapason exact.

| Ressources absentes | Source disponible | Rapport |
| --- | --- | --- |
| `3a`, `6a`, `9a`, `11a` | `3b`, `6b`, `9b`, `11b` | 1/2 |
| `2b`, `5b` | `2a`, `5a` | 2 |
| `x1` | `x13` | 1/2 |
| `x4`, `x7`, `x12` | `x3`, `x6`, `x11` | 2^(1/12) |

Cette correspondance est une **hypothèse de restitution** : transposer ne prouve pas le timbre original. Les fichiers `x` sont des accords, pas des notes isolées ; la transposition porte sur l’accord entier. Les sept rapports d’octave suivent des homologues disponibles ; aucun homologue à l’octave n’est disponible dans les fichiers récupérés pour les trois autres accords.

La génération conserve la durée, utilise Rubber Band avec une fenêtre longue et contrôle les crêtes en virgule flottante avant conversion PCM. Un fondu final de 10 ms évite les discontinuités de bord. Les gains nécessaires pour éviter la saturation sont consignés par fichier. Les réglages par défaut de Rubber Band produisaient une séparation indésirable du pic pour un son très court ; le réglage retenu passe les contrôles spectraux. Le résultat, les paramètres, les sources et leurs empreintes sont dans `reconstruction/manifest.json`.

Le contrôle spectral suit le pic dominant de la source et son homologue transposé. Il vérifie le rapport demandé, l’absence d’échantillons saturés et la durée ; **ce n’est pas une validation perceptuelle ni une estimation exhaustive des fondamentales des accords**. Les originaux ne sont jamais normalisés ni réécrits.

## Contrôles exécutés

1. Compilation Gradle ; inventaire des ressources originales et reconstituées ; décodage des 33 sons du mode restauré et des 23 sons du mode original.
2. Replay déterministe : 29 722 pas, 297,22 secondes simulées, 21 niveaux réussis, retour au niveau 1, glissers, trois pertes de vie, fin de partie, redémarrage et son coupé.
3. 1 335 demandes audio couvrant les 33 ressources, dont 422 demandes concernant les dix originaux absents. La trace est produite également par les `.class` originaux, sans modification, sur JDK 21.
4. Traces audio identiques et quatre PNG identiques octet par octet entre bytecode et port : attente, parcours, niveau réussi et fin de partie. L’hôte du bytecode remplace seulement le contexte Applet, les sorties audio par un journal, la création d’images et l’horloge.
5. Régression du premier GO, coordonnées souris à l’échelle 2, exposition sans avance du jeu, libération du glisser, arrêt du timer et fermeture de l’audio.
6. Fenêtre réelle sur macOS arm64 avec entrées synthétiques locales, animation, réduction/restauration et fermeture. Aucune automatisation du reste du bureau.
7. Ouverture des 33 lignes audio, soumission d’une note et fermeture des lignes depuis le lanceur installé, avec `/tmp` comme répertoire courant. Ce test confirme le fonctionnement de la sortie, pas une écoute humaine comparative.

Environnement : OpenJDK 25.0.2 pour le port (bytecode cible 21), OpenJDK 21.0.10 pour le bytecode historique, Gradle 9.4.0, macOS arm64. Versions audio détaillées dans les manifestes. Wrapper Gradle SHA-256 : `55243ef57851f12b070ad14f7f5bb8302daceeebc5bce5ece5fa6edb23e1145c`.

À valider : rendu et latence dans les autres environnements, écoute des sons reconstruits, comparaison avec une référence historique extérieure. Aucun package avec JVM embarquée, aucune validation Windows/Linux et aucun port natif ou web ne sont revendiqués.
