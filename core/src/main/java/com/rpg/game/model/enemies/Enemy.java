package com.rpg.game.model.enemies;

// Classe mère qui regroupe les caractéristiques communes des ennemis.
public abstract class Enemy {
    // Position et dimensions de l'ennemi en pixels.
    private float x, y, largeur, hauteur;
    private int degats;
    // Temps d'attente entre deux attaques, en secondes.
    private float intervalleAttaque;

    // Initialise les paramètres communs, qui peuvent venir de Tiled.
    public Enemy(float x, float y, float largeur, float hauteur,
                 int degats, float intervalleAttaque) {
        this.x = x;
        this.y = y;
        this.largeur = largeur;
        this.hauteur = hauteur;
        this.degats = degats;
        this.intervalleAttaque = intervalleAttaque;
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public float getLargeur() { return largeur; }
    public float getHauteur() { return hauteur; }
    public int getDegats() { return degats; }
    public float getIntervalleAttaque() { return intervalleAttaque; }
    public float getCentreX() { return x + largeur / 2f; }
    public float getCentreY() { return y + hauteur / 2f; }

    // Vérifie si Flora se trouve dans la zone circulaire de l'ennemi.
    public boolean estDansZone(float floraX, float floraY, float rayon) {
        float dx = floraX - getCentreX();
        float dy = floraY - getCentreY();
        // Compare les distances au carré pour éviter une racine carrée.
        return dx * dx + dy * dy <= rayon * rayon;
    }

    // Chaque sous-classe indique son propre type d'ennemi.
    public abstract String getType();
}
