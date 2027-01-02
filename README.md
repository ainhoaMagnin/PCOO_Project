# PCOO_Project

<img width="630" height="475" alt="image" src="https://github.com/user-attachments/assets/75c3523b-4ce2-47b6-b9d3-e4302d325bde" />
<img width="631" height="467" alt="image" src="https://github.com/user-attachments/assets/86481206-8424-4a6a-b076-d93f8a6509a5" />


ET TAYEB NADIA (22214954)
MAGNIN AINHOA (22201247)
KIHAL AYA (22410519)


# 🌸 L'aventure de Flora

## 1. Présentation du projet

**L'aventure de Flora** est un jeu vidéo 2D de type RPG (Role-Playing Game), développé en Java avec la bibliothèque **LibGDX** dans le cadre d'un projet universitaire.

Le joueur incarne Flora, un personnage qui doit traverser un environnement rempli d'obstacles et d'ennemis afin de retrouver son chemin vers la maison.

Le jeu met en pratique les concepts de programmation orientée objet, la gestion des collisions, les déplacements des personnages et l'utilisation d'une carte créée avec l'éditeur Tiled.

## 2. Objectif du jeu

L'objectif principal est de permettre à Flora d'atteindre sa maison dans un temps limité de **2 minutes**.

Pendant son parcours, Flora doit éviter les ennemis et faire attention aux dangers présents sur la carte.

- Si Flora atteint sa maison avant la fin du temps, le joueur gagne.
- Si le temps est écoulé avant d'atteindre la maison, le joueur perd.
- Si Flora perd tous ses cœurs, la partie est terminée.

## 3. Les personnages et les ennemis

### Flora
Flora est le personnage principal du jeu.

Elle peut :
- Se déplacer dans les différentes directions.
- Sauter pour éviter certains obstacles.
- Éviter les ennemis et leurs attaques.
- Perdre de ma vie si collision avec ennemie.

### Les ennemis

Trois types d'ennemis sont présents dans le jeu :

- **La fleur :** un ennemi dangereux et toxique. Le contact avec elle fait perdre un cœur à Flora.
- **L'arbre :** un ennemi qui attaque avec ses branches pendant le parcours.
- **Le rocher :** un ennemi capable de lancer des pierres que Flora doit éviter.

## 4. Technologies utilisées

- **Java :** langage de programmation principal.
- **LibGDX :** bibliothèque utilisée pour développer le jeu 2D.
- **Eclipse :** environnement de développement.
- **Tiled :** éditeur utilisé pour créer et organiser la carte du jeu.
- **Git et GitHub :** gestion des versions et partage du code source.

## 5. Organisation du projet

Le projet est organisé en plusieurs classes afin de séparer les responsabilités et de faciliter la maintenance du code.

Les principales parties sont :

- **Flora :** gestion du personnage principal.
- **FloraMovement :** gestion des déplacements et des sauts de Flora.
- **Enemy :** classe de base pour les ennemis.
- **Flower, Tree et Rock :** classes représentant les différents ennemis.
- **Movement :** interface permettant de définir les comportements de déplacement.
- **RPGGame :** gestion principale du jeu, de l'affichage et des ressources graphiques.
- **HUD :** affichage de score et chronometre
- **Fruit :** ajute de vies à Flora et augmente le score
- **Timer et Score :** classe qui permet au joueur de progresser
- **Projectile et Stone :** utlisés que par la classe Rock (attaque) 

Les classes sont organisées de manière à favoriser la réutilisation du code et à respecter les principes de la programmation orientée objet.

## 6. Répartition du travail

Le projet est réalisé en groupe de trois personnes.

| Membre | Contribution |
|---|---|
| Nadia | Création de la classe Flora, gestion des déplacements du personnage avec la collision des obstacle, gestion de 3 coeur ,ecran Pause, camera et monde , ecran Victoire et Perte (en collaboration avec Ainhoa) , choisi du visuel du jeu (décoration), ajouter la collision des obstacle sur Tiled , UML. |
| Aya | Développement des trois ennemis : Flower, Tree et Rock; gestion de projectile, gestion stone , classe score et Timer et son affichage avec classe HUD, gerer la zone de victoire et la durée du niveau , chargement et manipulation de carte avec fichier JSON , configuration des ennemi Depuis Tiled et la valeur des fruit depuis Tiled. |
| Ainhoa | Création de la classe Enemy et de l'interface Movement, ecran Game Over, classe fruit et sa relation avec les vies de Flora, union entre ennemis/fruits/Flora dans la carte, interface des ennemies, affichage des animation des attaques , camera et monde, ecran menu (en collaboration avec Nadia), mise en place du niveau depuis Tiled. |

En total environ 40 heures.

## 7. Installation et exécution

### Prérequis

Pour exécuter le projet, il faut disposer de :

- Java JDK 21.
- Eclipse IDE.
- Les dépendances LibGDX du projet.
- Les fichiers de ressources graphiques et la carte Tiled.

### Lancement du jeu

1. Ouvrir Eclipse.
2. Importer le projet dans l'environnement de développement.
3. Vérifier la configuration Java et les dépendances LibGDX.
4. Ouvrir la classe principale de lancement du jeu.
5. Exécuter le programme avec **Run As → Java Application**.
6. Si l'étape 5 ne marche pas **faire Lwjgl3Launcher.java->Run as-> Java application**
## 8. Carte et collisions

La carte du jeu a été créée avec l'éditeur Tiled.

Elle contient différents éléments du décor ainsi qu'une couche dédiée aux collisions.

Les rectangles de collision permettent de détecter les obstacles et d'empêcher Flora de traverser certains éléments du décor.

## 9. Gestion du code source

Le projet utilise GitHub pour suivre les modifications du code et permettre aux membres du groupe de travailler ensemble.

**Lien vers le dépôt GitHub :** https://github.com/ainhoaMagnin/PCOO_Project

## 10. Conclusion

Ce projet nous permet de mettre en pratique les notions étudiées en programmation orientée objet avec Java.

Il nous permet également de découvrir LibGDX de manière autonome, de travailler en équipe et de développer un jeu vidéo 2D en respectant une organisation claire du code.

**Projet universitaire : L'aventure de Flora**  
**Langage : Java**  
**Bibliothèque : LibGDX**
