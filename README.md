# 2024-YJ2-A-Dungeon Exit

Ce projet a été réalisé pour le cours de L2 Projet Informatique durant l'année universitaire 2024-2025, et est inspiré du jeu de société Dungeon Exit.

## Dungeon Exit

Dungeon Exit est un jeu de société consistant à placer des pièces afin de créer un chemin vers un certain nombre d'objectifs avant de s'échapper.

## Auteurs

- FONG Tommy
- CHAN Parfait
- FRAJKOWSKI Maxime
- MALATY Maxime
- COUETOUX Etienne

## Pré-réquis

Java version **21** ou supérieure.

## Installation

Pour compiler et exécuter le jeu, exécuter les commandes suivantes dans la racine du projet selon votre OS:

Windows (via Windows Powershell):
```
javac -d ./out/src/java -cp ./libs/* --source-path ./src/ $(ls -r -n . *.java)
java -cp "./libs/*;./src/ressources/;./out/src/java/" lancement.Main
```

Linux:
```
javac -d ./out/src/java -cp ./libs/* --source-path ./src/ $(find ./src/ -type f -name "*.java")
java -cp "./libs/*:./src/ressources/:./out/src/java/" lancement.Main
```

## Utilisation

Voir [Utilisation.md](Utilisation.md)

## Fonctionnalités

- 11 différents niveaux, et des niveaux générés aléatoirement
- Un éditeur de niveau, pour créer ses propres niveaux
- Un mode solo, et un mode multijoueur
- Un module d'aide se basant sur le chemin du joueur
- Différents thèmes et paramètres pour customiser le jeu
- Une sauvegarde pour sauvegarder ses records et pouvoir les battres

## Rapport

Voir [ici](soutenance/Rapport%20PI4%20groupe%20YJ2a.pdf)