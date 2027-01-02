package com.rpg.game.model.projectiles;

// Classe mère qui regroupe les caractéristiques communes des projectiles.
public abstract class Projectile {
    // Position, dimensions en pixels et vitesse en pixels par seconde.
    private float x, y, largeur, hauteur, vitesse;
    // Dégâts et sens du déplacement : -1 à gauche, 1 à droite.
    private int degats, direction;

    public Projectile(float x, float y, float largeur, float hauteur,
                      float vitesse, int degats, int direction) {
        this.x = x; this.y = y;
        this.largeur = largeur; this.hauteur = hauteur;
        this.vitesse = vitesse; this.degats = degats;
        this.direction = direction;
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public float getLargeur() { return largeur; }
    public float getHauteur() { return hauteur; }
    public float getVitesse() { return vitesse; }
    public int getDegats() { return degats; }
    public int getDirection() { return direction; }
    protected void setX(float x) { this.x = x; }
    protected void setY(float y) { this.y = y; }

    // Vérifie si le projectile est entièrement sorti de la carte horizontalement.
    public boolean estHorsCarte(float largeurCarte) {
        return x + largeur <= 0 || x >= largeurCarte;
    }

    // Détecte une collision si les rectangles se chevauchent sur les deux axes.
    public boolean toucheFlora(float floraX, float floraY,
                               float floraLargeur, float floraHauteur) {
        return x < floraX + floraLargeur && x + largeur > floraX
            && y < floraY + floraHauteur && y + hauteur > floraY;
    }

    // Chaque type de projectile définit son déplacement selon le temps écoulé.
    public abstract void update(float delta);
    public abstract String getType();
}
