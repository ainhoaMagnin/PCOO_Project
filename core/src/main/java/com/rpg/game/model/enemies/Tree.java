package com.rpg.game.model.enemies;

// Arbre immobile qui prépare un coup de branche lorsque Flora est proche.
public class Tree extends Enemy {
    // Portée du coup en pixels et durée de préparation en secondes.
    private float porteeAttaque, dureePreparation;
    // Temps écoulé pendant la préparation et temps restant avant la prochaine attaque.
    private float tempsPreparation = 0, tempsAttente = 0;
    private boolean enPreparation = false;
    // Permet à la vue de suivre la progression de l'animation.
    public float getTempsPreparation() { return tempsPreparation; }
    public Tree(float x, float y, float largeur, float hauteur,
                int degats, float intervalleAttaque,
                float porteeAttaque, float dureePreparation) {
        super(x, y, largeur, hauteur, degats, intervalleAttaque);
        this.porteeAttaque = porteeAttaque;
        this.dureePreparation = dureePreparation;
    }

    public float getPorteeAttaque() { return porteeAttaque; }
    public float getDureePreparation() { return dureePreparation; }
    public boolean isEnPreparation() { return enPreparation; }

    // Vérifie si Flora se trouve à portée du coup de branche.
    public boolean estProche(float floraX, float floraY) {
        return estDansZone(floraX, floraY, porteeAttaque);
    }

    // Gère les phases d'attente, de préparation puis d'attaque.
    public boolean attaquer(float delta, float floraX, float floraY) {
        // Diminue le temps d'attente, sans descendre sous zéro.
        tempsAttente = Math.max(0, tempsAttente - delta);
        if (enPreparation) {
            tempsPreparation += delta;
            if (tempsPreparation >= dureePreparation) {
                enPreparation = false;
                tempsPreparation = 0;
                tempsAttente = getIntervalleAttaque();
                // Flora est touchée seulement si elle est encore à portée.
                return estProche(floraX,floraY);
            }
        // Lance la préparation si Flora est proche et si l'arbre peut attaquer.
        } else if (tempsAttente == 0 && estProche(floraX, floraY)) {
            enPreparation = true;
            tempsPreparation = 0;
        }
        return false;
    }

    @Override public String getType() { return "tree"; }
}
