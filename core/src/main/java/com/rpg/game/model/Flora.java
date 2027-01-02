package com.rpg.game.model;
import com.badlogic.gdx.math.Rectangle;

public class Flora {

    // Position du personage
    private float x;       //position horizontale
    private float y;        //position verticale

    // Dimensions du personage
    private float width;          //largeur
    private float height;          //hauteur

    // Vitesse de déplacement
    private float speed;

    // Nombre de vies
    private int lives;
    
    private Rectangle bounds;      // Zone de collision du personnage

    private boolean invulnerable = false;     // Indique si Flora est temporairement invulnérable
    private float invulnerabilityTimer = 0f;     // Temps restant avant la fin de l'invulnérabilité
    
    // Limites du monde (en pixels) : sans limite tant que setLimites n'est pas appelée
    private float limiteX = Float.MAX_VALUE;
    
    // Constructeur
    public Flora(float x, float y) {
        this.x = x;
        this.y = y;

        this.width = 96;
        this.height = 144;
        this.speed = 200;
        this.lives = 3;
        this.bounds = new Rectangle(x, y, width, height);     // Création de la zone de collision de Flora
    }

    // Définir la taille du monde
    public void setLimites(float largeurMonde) {
        this.limiteX = largeurMonde;
    }

    // Déplacer Flora vers la gauche
    public void moveLeft(float delta) {

        x -= speed * delta;

        // Empêcher Flora de sortir à gauche
        if (x < 0) {
            x = 0;
        }
    }

    // Déplacer Flora vers la droite
    public void moveRight(float delta) {

        x += speed * delta;

        // Empêcher Flora de sortir à droite de la carte
        if (x + width > limiteX) {
            x = limiteX - width;
        }
    }

    // Récupérer la position verticale de Flora
    public float getY() {
        return y;
    }

    // Modifier la position verticale de Flora
    public void setY(float y) {
        this.y = y;
    }

    // Récupérer la position horizontale de Flora
    public float getX() {
        return x;
    }
    
    // Modifier la position horizontale de Flora
    public void setX(float x) {
        this.x = x;
    }

    // Récupérer la largeur de Flora
    public float getWidth() {
        return width;
    }

    // Récupérer la hauteur de Flora
    public float getHeight() {
        return height;
    }

    // Récupérer le nombre de vies de Flora
    public int getLives() {
        return lives;
    }
    
    // Récupérer la zone de collision de Flora
    public Rectangle getBounds() {
        return bounds;
    }

    // Actualiser la zone de collision après un déplacement
    public void updateBounds() {

        // On replace le rectangle à la position actuelle de Flora
        bounds.setPosition(x, y);
    }

    // Faire perdre un cœur à Flora
    public void loseLife() {

        if (lives > 0) {      // On vérifie qu'il reste au moins un cœur
            lives--;           // On enlève un cœur
        }
    }

    // Gagner un cœur (maximum 3)
    public void gainLife() {
        if (lives < 3) {
            lives++;
        }
    }

    // Vérifier si Flora est encore vivante
    public boolean isAlive() {
        return lives > 0;    //flora est vivant si possede au moins un couer
    }

    // Vérifier si Flora est invulnérable
    public boolean isInvulnerable() {
        return invulnerable;
    }

    // Activer ou désactiver l'invulnérabilité
    public void setInvulnerable(boolean invulnerable) {
        this.invulnerable = invulnerable;
    }
    
    // Activer l'invulnérabilité pendant 2 secondes
    public void activateInvulnerability() {
        invulnerable = true;
        invulnerabilityTimer = 2f;    //2 seconde
    }

    // Actualiser le temps d'invulnérabilité
    public void updateInvulnerability(float delta) {

        // Si Flora est protégée, on diminue le chronomètre
        if (invulnerable) {
            invulnerabilityTimer -= delta;

            // Si les 2 secondes sont écoulées
            if (invulnerabilityTimer <= 0) {
                invulnerable = false;
            }
        }
    }
}

