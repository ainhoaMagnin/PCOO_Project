package com.rpg.game.controller;

import java.util.ArrayList;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Rectangle;
import com.rpg.game.model.Flora;

public class FloraMovement {

    private Flora flora;
    private ArrayList<Rectangle> plateformes;

    private float jumpForce = 550f;        // force du saut
    private float gravity = -900f;         // gravité qui attire Flora vers le sol
    private float velocityY = 0f;          // vitesse verticale de Flora
    private boolean onGround = false;      // Flora est sur le sol ou une plateforme ?

    // Constructeur avec les plateformes de la carte
    public FloraMovement(Flora flora, ArrayList<Rectangle> plateformes) {
        this.flora = flora;
        this.plateformes = plateformes;
    }

    // Constructeur sans plateformes (seulement le sol à y = 0)
    public FloraMovement(Flora flora) {
        this(flora, new ArrayList<Rectangle>());
    }

    public void update(float delta) {

        // Position précédente
        float ancienneX = flora.getX();
        float ancienneY = flora.getY();

        // Déplacement horizontal (Flora gère les limites gauche et droite de la carte)
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            flora.moveLeft(delta);
        }

        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            flora.moveRight(delta);
        }

        float nouvelleX = flora.getX();

        // Vérifier les collisions horizontales avec les plateformes
        float positionX = nouvelleX;

        for (Rectangle plateforme : plateformes) {

            boolean chevauchementVertical =
                ancienneY < plateforme.y + plateforme.height &&
                ancienneY + flora.getHeight() > plateforme.y;

            if (chevauchementVertical) {

                // Flora vient de la gauche : bloquée par le côté gauche du bloc
                if (nouvelleX + flora.getWidth() > plateforme.x &&
                    ancienneX + flora.getWidth() <= plateforme.x) {

                    positionX = Math.min(positionX,
                        plateforme.x - flora.getWidth());
                }

                // Flora vient de la droite : bloquée par le côté droit du bloc
                if (nouvelleX < plateforme.x + plateforme.width &&
                    ancienneX >= plateforme.x + plateforme.width) {

                    positionX = Math.max(positionX,
                        plateforme.x + plateforme.width);
                }
            }
        }

        flora.setX(positionX);

        // Saut
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && onGround) {
            velocityY = jumpForce;
            onGround = false;
        }

        // Gravité
        velocityY += gravity * delta;

        float nouvelleY = ancienneY + velocityY * delta;

        onGround = false;

        // Atterrissage sur les plateformes (seulement en descendant)
        if (velocityY <= 0) {

            float meilleurSol = -Float.MAX_VALUE;

            for (Rectangle plateforme : plateformes) {

                boolean chevauchementHorizontal =
                    flora.getX() + flora.getWidth() > plateforme.x &&
                    flora.getX() < plateforme.x + plateforme.width;

                float hauteurSol = plateforme.y + plateforme.height;

                boolean traverse =
                    ancienneY >= hauteurSol &&
                    nouvelleY <= hauteurSol;

                if (chevauchementHorizontal && traverse &&
                    hauteurSol > meilleurSol) {

                    meilleurSol = hauteurSol;
                }
            }

            if (meilleurSol != -Float.MAX_VALUE) {
                nouvelleY = meilleurSol;
                velocityY = 0;
                onGround = true;
            }
        }

        // Sol de la carte (y = 0) : Flora ne tombe jamais plus bas
        if (nouvelleY <= 0) {
            nouvelleY = 0;
            velocityY = 0;
            onGround = true;
        }

        flora.setY(nouvelleY);

        // Actualiser la zone de collision
        flora.updateBounds();
    }
}

