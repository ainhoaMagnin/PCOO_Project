package com.rpg.game.model;

public class Score {

    // Nombre de points de Flora
    private int points = 0;

    // Ajouter les points d'un fruit collecté
    public void ajouterPoints(int valeur) {
        if (valeur < 0) {
            throw new IllegalArgumentException("La valeur doit être positive ou nulle.");
        }
        points = Math.addExact(points, valeur);
    }

    // Retourner le score actuel
    public int getPoints() {
        return points;
    }

    // Remettre le score à zéro pour une nouvelle partie
    public void reinitialiser() {
        points = 0;
    }
}
