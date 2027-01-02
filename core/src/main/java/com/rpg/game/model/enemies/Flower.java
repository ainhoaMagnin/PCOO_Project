package com.rpg.game.model.enemies;

// Fleur immobile qui attaque en diffusant du pollen.
public class Flower extends Enemy {
    // Rayon de la zone de pollen et durée de diffusion.
    private float rayonPollen, dureePollen;
    private float temps = 0;
    private boolean pollenActif = false;
    // Empêche de toucher Flora plusieurs fois pendant le même cycle.
    private boolean dejaTouche = false;

    public Flower(float x, float y, float largeur, float hauteur,
                  int degats, float intervalleAttaque,
                  float rayonPollen, float dureePollen) {
        super(x, y, largeur, hauteur, degats, intervalleAttaque);
        this.rayonPollen = rayonPollen;
        this.dureePollen = dureePollen;
    }

    public float getRayonPollen() { return rayonPollen; }
    public float getDureePollen() { return dureePollen; }
    public boolean isPollenActif() { return pollenActif; }

    // Met à jour le cycle de pollen et indique si Flora est touchée.
    public boolean attaquer(float delta, float floraX, float floraY) {
        temps += delta;
        // Un cycle comprend une période d'attente suivie de la diffusion.
        float cycle = getIntervalleAttaque() + dureePollen;
        if (temps >= cycle) {
            // Recommence le cycle en conservant le temps écoulé en plus.
            temps %= cycle;
            dejaTouche = false;
        }
        // Le pollen devient actif lorsque la période d'attente est terminée.
        pollenActif = temps >= getIntervalleAttaque();
        if (pollenActif && !dejaTouche &&
            estDansZone(floraX, floraY, rayonPollen)) {
            dejaTouche = true;
            return true;
        }
        return false;
    }
 // Temps écoulé depuis le début du pollen
    public float getTempsPollen() {
        return Math.max(0, temps - getIntervalleAttaque());
    }
    @Override public String getType() { return "flower"; }
}
