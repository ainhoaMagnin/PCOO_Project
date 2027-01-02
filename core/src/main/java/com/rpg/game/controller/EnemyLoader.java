package com.rpg.game.controller;

import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.math.Rectangle;
import com.rpg.game.model.enemies.Enemy;
import com.rpg.game.model.enemies.Flower;
import com.rpg.game.model.enemies.Rock;
import com.rpg.game.model.enemies.Tree;

// Fabrique les ennemis à partir des rectangles nommés dans Tiled.
//Les valeurs par défaut correspondent aux réglages du jeu d'origine.
 
public final class EnemyLoader {

    private EnemyLoader() { }

    // Retourne un ennemi si le rectangle porte le nom flower, tree ou rock.
    //Les autres objets de la carte (fruits, départ, collisions...) sont ignorés.
     
    public static Enemy creer(MapObject objet) {
        if (!(objet instanceof RectangleMapObject)) {
            return null;
        }

        String type = objet.getName();
        if (!"flower".equals(type) && !"tree".equals(type) && !"rock".equals(type)) {
            return null;
        }

        Rectangle zone = ((RectangleMapObject) objet).getRectangle();

        // Les dégâts et la fréquence sont propres à chaque objet de Tiled.
        int degats = lireDegats(objet);
        float intervalle = lirePositif(objet, "intervalleAttaque",
                "rock".equals(type) ? 4f : 3f);

        float largeur = zone.width;
        float hauteur = zone.height;
        if (largeur <= 0 || hauteur <= 0) {
            throw new IllegalArgumentException("Un ennemi doit avoir une taille positive : " + type);
        }

        // Les propriétés spécifiques sélectionnent les réglages de l'attaque.
        switch (type) {
            case "flower":
                return new Flower(zone.x, zone.y, largeur, hauteur, degats, intervalle,
                        lirePositif(objet, "rayonPollen", 120f),
                        lirePositif(objet, "dureePollen", 1f));
            case "tree":
                return new Tree(zone.x, zone.y, largeur, hauteur, degats, intervalle,
                        lirePositif(objet, "porteeAttaque", 100f),
                        lirePositif(objet, "dureePreparation", 1f));
            case "rock":
                return new Rock(zone.x, zone.y, largeur, hauteur, degats, intervalle,
                        lirePositif(objet, "vitesseCaillou", 150f),
                        lirePositif(objet, "largeurCaillou", 24f),
                        lirePositif(objet, "hauteurCaillou", 24f),
                        lirePositif(objet, "distanceLancer", 700f));
            default:
                return null;
        }
    }

    // Accepter les valeurs numériques (int ou float) définies dans Tiled.
    // Une propriété absente utilise le réglage de départ.
    private static float lirePositif(MapObject objet, String nom, float defaut) {
        Object valeur = objet.getProperties().get(nom);
        if (valeur == null) return defaut;
        if (valeur instanceof Number) {
            float nombre = ((Number) valeur).floatValue();
            if (Float.isFinite(nombre) && nombre > 0) return nombre;
        }
        throw new IllegalArgumentException("Propriété Tiled invalide : "
                + objet.getName() + " / " + nom + " (nombre strictement positif attendu)");
    }

    private static int lireDegats(MapObject objet) {
        Object valeur = objet.getProperties().get("degats");
        if (valeur == null) return 1;
        if (valeur instanceof Integer && (Integer) valeur >= 0) {
            return (Integer) valeur;
        }
        throw new IllegalArgumentException("Propriété Tiled degats : entier positif ou nul attendu.");
    }
}
