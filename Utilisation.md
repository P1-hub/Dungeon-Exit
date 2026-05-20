# Utilisation

## Menu Principal

![Le menu principal](images/menu_principal.png)

Onglets:
- Niveaux: Permet de charger un niveau
- Règles: Voir les règles du jeu
- Plateau: Permet d'accéder au plateau de jeu
- Paramètre: Permet de changer les paramètres du jeu
- Editeur: Permet de créer son propre niveau
- Aide: Accéder au menu d'aides

## Les niveaux

![Le menu des niveaux](images/niveaux.png)

1. Un niveau, cliquer sur le bouton du niveau va le charger et le lancer.
2. Un niveau terminé, agit comme un niveau classique. Pour voir votre record, maintenir votre souris sur le bouton

Il y a 4 types de niveaux:
- Niveau: Les niveaux classiques
- Defi: Les niveaux avec une limite globale de pièces qui peuvent être posées
- Duel: Les niveaux en multijoueur, 2 joueurs s'affrontent pour terminer le niveau avec le plus petit chronomètre.
  - Les tours alternent entre les deux joueurs, et change dès que le joueur actuel place ou retire une pièce.
  - Le chronomètre d'un joueur n'incrément que pendant son tour
- Special: Les niveaux spéciaux
  - Aléatoire: Un niveau généré aléatoirement.

### Les records

![Un record du niveau, affichant le temps mis, le nombre de pièces utilisés, et le nombre de tours pour terminer le niveau](images/record.png)

Les records se divisent en 3 parties,
- Temps: Représente le plus petit temps mis pour terminer ce niveau
- Nombre de pièces: Le plus petit nombre de pièces utilisés pour terminer ce niveau
- Nombre de tours: Le plus petit nombre de placement/retrait de pièces pour terminer ce niveau

_Ces 3 records sont enregistrés séparément, et peuvent être battu séparément._

## Le plateau

![Le plateau](images/plateau.png)

1. Le plateau principal, contenant les diverses pièces du jeu
2. Une case du plateau
   - Cliquer dessus avec une pièce permet de la placer si le placement est valide.
3. Une pièce du jeu
   - Cliquer sur l'une des case formant la pièce la récupère.
4. Un case objectif (Ici, l'objectif porte)
5. Les différentes pièces disponibles
   - Chaque pièce est affichée sous forme "Nom (quantité restante)", le bouton associé disparait une fois que la quantité restante atteint 0.
6. Le menu de rotation
   - Rotation: Effectue une rotation de 90°
   - Sym horizontale: Effectue une symétrie de la pièce, par rapport à son axe horizontal
   - Sym verticale: Effectue une symétrie de la pièce, par rapport à son axe vertical
7. La limite globale de pièce

Pour changer d'étage, cliquer sur la case escalier. Un click gauche permet de monter, et un click droit de descendre

![Case escalier](src/ressources/styles/clair/stairs.png)

### Le placement des pièces

![Démonstration du placement d'une pièce](images/placement.gif)

Après avoir sélectionné une pièce, elle s'affichera en transparent sur le plateau.
- En rouge si le placement est invalide
- En bleu si le placement est valide.

Si le placement est valide, il suffit de cliquer pour que la pièce se place. Cliquer sur une pièce déjà placée la récupère

## L'éditeur de niveau

L'éditeur de niveau se décompose en plusieurs parties, qui sont tous des formulaires:

1. Les détails du niveau
   - Le nombre d'étages (Entre 1 et 5)
   - La taille des plateaux (Entre 5 et 26)


2. Les placement des objectifs
   - L'objectif à placer
     - Sur quel étage le placer
     - Les coordonnées sur lequel se placer

*Chaque case ne peut avoir qu'un seul objectif au maximum, et tous doivent être dans les limites du plateau.*

3. Les pièces
   - Pour chaque pièce, définir sa quantité.
   - *Si la quantité n'a pas été défini pour toutes les pièces, elle sera par défaut mise à 1 pour toutes les pièces*


4. La limite globale
    - La limite de pièces globale, elle est désactivée si non défini.

Une fois le niveau créé, il peut être chargé à partir du bouton "Niveau 0" de l'onglet Niveaux.

## Les aides

![Le menu des aides](images/aides.png)

1. Le nombre d'aides disponibles, et le temps restant avant l'ajout d'une aide
2. Les différentes aides disponibles
    - Existe-il une solution? -> Indique au joueur si le niveau peut être résolu à partir de la position actuelle
    - Prochain placement -> Montre la case sur laquelle la prochaine pièce doit  être placée
    - Prochaine piece -> Affiche la prochaine pièce à poser
3. Le résultat de l'aide
    - *Note: Pour l'aide prochain placement, la case sur laquelle placer la prochaine pièce sera affichée en vert sur le plateau*

L'aide n'est disponible uniquement si le joueur possède un chemin non fragmenté, c'est un dire un chemin continu entre la case porte et la dernière case atteinte, sans aucune autre pièce en dehors de ce chemin.
