package com.rpg.game.model;

import com.badlogic.gdx.math.Rectangle;

public class Fruit {

    // Position et taille de la fruit
    private float x, y, largeur, hauteur;

    // La fruit disparaît une fois ramassé
    private boolean ramassee = false;

    private Rectangle zone; //zone de fruit

    public Fruit(float x, float y, float largeur, float hauteur) {
        this.x = x;
        this.y = y;
        this.largeur = largeur;
        this.hauteur = hauteur;
        this.zone = new Rectangle(x, y, largeur, hauteur);
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public float getLargeur() { return largeur; }
    public float getHauteur() { return hauteur; }
    public Rectangle getZone() { return zone; }

    public boolean isRamassee() { return ramassee; } //fruit ramassé ou pas
    public void ramasser() { ramassee = true; }
}