package com.rpg.game.model;

import java.util.Locale;

public class Timer {

    // Durées en secondes
    private final float dureeInitiale;
    private double tempsRestant;

    // La durée peut être fournie par la configuration du jeu
    public Timer(float dureeInitiale) {
        if (!Float.isFinite(dureeInitiale) || dureeInitiale <= 0) {
            throw new IllegalArgumentException("La durée doit être strictement positive.");
        }
        this.dureeInitiale = dureeInitiale;
        this.tempsRestant = dureeInitiale;
    }

    // Faire avancer le compte à rebours à chaque mise à jour du jeu
    public void update(float delta) {
        if (!Float.isFinite(delta) || delta < 0) {
            throw new IllegalArgumentException("Delta doit être positif ou nul.");
        }
        tempsRestant = Math.max(0, tempsRestant - delta);
    }

    public float getTempsRestant() {
        return (float) tempsRestant;
    }

    // Indiquer au contrôleur que le temps est écoulé
    public boolean estTermine() {
        return tempsRestant <= 0;
    }

    // Retourner le temps au format minutes:secondes
    public String getTempsAffiche() {
        long secondes = (long) Math.ceil(tempsRestant);
        return String.format(Locale.ROOT, "%02d:%02d",
                             secondes / 60, secondes % 60);
    }

    // Recommencer le chronomètre avec sa durée initiale
    public void reinitialiser() {
        tempsRestant = dureeInitiale;
    }
}
