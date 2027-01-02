package com.rpg.game.model.projectiles;

// Caillou lancé par le rocher, avec une trajectoire horizontale.
public class Stone extends Projectile {
    public Stone(float x, float y, float largeur, float hauteur,
                 float vitesse, int degats, int direction) {
        super(x, y, largeur, hauteur, vitesse, degats, direction);
    }

    // Met à jour la position horizontale selon la vitesse, le sens et le temps.
    @Override public void update(float delta) {
        // La position verticale reste inchangée.
        setX(getX() + getVitesse() * getDirection() * delta);
    }

    @Override public String getType() { return "stone"; }
}
