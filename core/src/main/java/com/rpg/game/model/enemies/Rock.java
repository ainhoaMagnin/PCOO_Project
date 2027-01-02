package com.rpg.game.model.enemies;

import com.rpg.game.model.projectiles.Stone;

// Rocher immobile qui lance des cailloux vers Flora.
public class Rock extends Enemy {
    // Vitesse (pixels/seconde) et dimensions des cailloux.
    private float vitesseCaillou, largeurCaillou, hauteurCaillou;
    private float temps = 0;
    // Distance horizontale maximale utilisée par le jeu pour déclencher le tir.
    private final float distanceLancer;

    public Rock(float x, float y, float largeur, float hauteur,
                int degats, float intervalleAttaque,
                float vitesseCaillou, float largeurCaillou,
                float hauteurCaillou) {
        // Conserver l'ancien constructeur et sa distance d'attaque par défaut.
        this(x, y, largeur, hauteur, degats, intervalleAttaque,
                vitesseCaillou, largeurCaillou, hauteurCaillou, 700f);
    }

    // Constructeur permettant de configurer aussi la distance de déclenchement dans Tiled.
    public Rock(float x, float y, float largeur, float hauteur,
                int degats, float intervalleAttaque,
                float vitesseCaillou, float largeurCaillou,
                float hauteurCaillou, float distanceLancer) {
        super(x, y, largeur, hauteur, degats, intervalleAttaque);
        this.distanceLancer = distanceLancer;
        this.vitesseCaillou = vitesseCaillou;
        this.largeurCaillou = largeurCaillou;
        this.hauteurCaillou = hauteurCaillou;
    }

    public float getDistanceLancer() { return distanceLancer; }

    public float getVitesseCaillou() { return vitesseCaillou; }
    public float getLargeurCaillou() { return largeurCaillou; }
    public float getHauteurCaillou() { return hauteurCaillou; }

    // Détermine si le temps d'attente avant le prochain tir est écoulé.
    public boolean attaquer(float delta) {
        temps += delta;
        if (temps >= getIntervalleAttaque()) {
            temps %= getIntervalleAttaque();
            return true;
        }
        return false;
    }

    // -1 pour tirer à gauche, 1 pour tirer à droite selon la position de Flora.
    public int directionAttaque(float floraX) {
        return floraX < getCentreX() ? -1 : 1;
    }

    // Crée un caillou uniquement lorsque le rocher peut attaquer.
    public Stone lancerCaillou(float delta, float floraX) {
        if (!attaquer(delta)) return null;
        int direction = directionAttaque(floraX);
        // Place le caillou en dehors du rocher, du côté du tir.
        float positionX = direction == 1? getX() + getLargeur() : getX() - largeurCaillou;
        // Aligne le caillou sur le centre vertical du rocher.
        float positionY = getCentreY() - hauteurCaillou / 2f;
        return new Stone(positionX, positionY, largeurCaillou,
                hauteurCaillou, vitesseCaillou, getDegats(), direction);
    }

    @Override public String getType() { return "rock"; }
}
