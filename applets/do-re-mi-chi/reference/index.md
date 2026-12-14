# Références visuelles

Aucune capture historique du jeu dans son navigateur d’origine n’a été récupérée. Toutes les images ci-dessous ont été produites le **1 octobre 2026** pendant cette réactivation ; ce sont des rendus logiciels ou des captures de la surface du port, pas des photographies ni des documents d’époque.

| Emplacement | Origine et conditions |
| --- | --- |
| `java/initial-preview.png` | Première prévisualisation du port, 500 × 250, horloge civile locale, écran d’attente ; état préliminaire conservé |
| `java/gui-smoke-2026-10-01.png` | Surface du port réellement affiché en fenêtre, JDK 25.0.2, macOS arm64, taille logique 500 × 250, échelle 1, début de partie après clic synthétique GO puis déplacement à (90,116) |
| `../evidence/runtime-desktop/01-waiting.png` à `04-game-over.png` | Port Java, images tampon 500 × 250, échelle 1, hasard 1998, horloge contrôlée et UTC, scénario `RuntimeProbe` |
| `../evidence/runtime-bytecode/01-waiting.png` à `04-game-over.png` | Classes originales hébergées pour le test sur JDK 21.0.10 ; mêmes entrées et conditions ; aucune capture de navigateur historique |

Les quatre paires du replay sont identiques octet par octet. Le scénario et les substitutions de l’hôte sont conservés dans `desktop/src/test/java/RuntimeProbe.java` et `scripts/original-harness/ProbePanel.java`. La trace audio précise les temps simulés.

Version : travail local non commité, issu du commit initial `a9e63de`. Les empreintes du code et des références à la fin de cette étape sont consignées dans `evidence/validation-manifest.json` ; la première prévisualisation précède les dernières corrections. Les scripts de vérification régénèrent leurs sorties ; conserver une copie datée avant une future comparaison.
