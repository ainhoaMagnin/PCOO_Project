package com.rpg.game;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.IdentityHashMap;
import java.util.Map;

// Importer les outils nécessaires de LibGDX
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.objects.TiledMapTileMapObject;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.JsonReader;

// Importer nos propres classes
import com.rpg.game.controller.FloraMovement;
import com.rpg.game.controller.EnemyLoader;
import com.rpg.game.model.Score;
import com.rpg.game.model.Timer;
import com.rpg.game.model.enemies.Enemy;
import com.rpg.game.view.HUD;
import com.rpg.game.model.Flora;
import com.rpg.game.model.Fruit;
import com.rpg.game.model.enemies.Flower;
import com.rpg.game.model.enemies.Rock;
import com.rpg.game.model.enemies.Tree;
import com.rpg.game.model.projectiles.Stone;

public class RPGGame extends ApplicationAdapter {

    // Permet de dessiner les images
    private SpriteBatch batch;

    // La carte de la forêt
    private TiledMap forestMap;
    private OrthogonalTiledMapRenderer mapRenderer;

    // Taille de la carte en pixels
    private int largeurCarte;
    private int hauteurCarte;

    // La caméra du jeu
    private OrthographicCamera camera;
    
    private boolean enPause = false;

    // Images
    private Texture floraTexture;
    private Texture heartTexture;
    private Texture flowerTexture;
    private Texture treeTexture;
    private Texture rockTexture;
    private Texture caillouTexture;
    private Texture fruitTexture;
    private Texture pollenTexture;
    private Texture brancheTexture;

    // Les 4 animations de déplacement
    private Animation<TextureRegion> walkUp;
    private Animation<TextureRegion> walkRight;
    private Animation<TextureRegion> walkDown;
    private Animation<TextureRegion> walkLeft;

    // Animation du pollen et de la branche
    private Animation<TextureRegion> animPollen;
    private Animation<TextureRegion> animBranche;

    // Temps écoulé pour faire défiler les images
    private float stateTime = 0f;

    // Image actuelle de Flora
    private TextureRegion currentFrame;

    // Flora et son déplacement
    private Flora flora;
    private FloraMovement floraMovement;

    // Rectangles de collision (couche "Collisions" de Tiled)
    private ArrayList<Rectangle> plateformes = new ArrayList<>();

    // Zone de victoire devant la maison
    private Rectangle maisonBounds;
    private boolean victoire = false;

    // Game Over
    private boolean gameOver = false;

    // Écran d’accueil
    private boolean ecranAccueil = true;

    // Les ennemis (plusieurs de chaque type, placés dans Tiled)
    private ArrayList<Flower> fleurs = new ArrayList<>();
    private ArrayList<Tree> arbres = new ArrayList<>();
    private ArrayList<Rock> rochers = new ArrayList<>();

    // Les cailloux lancés par les rochers
    private ArrayList<Stone> stones = new ArrayList<>();

    // Les fruits à ramasser
    private ArrayList<Fruit> fruits = new ArrayList<>();

    // Valeur en points de chaque fruit, sans modifier la classe Fruit des collègues.
    private final Map<Fruit, Integer> pointsFruits = new IdentityHashMap<>();

    // Score, compte à rebours et affichage (partie personnelle).
    private Score score;
    private Timer timer;
    private HUD hud;

    // Pour dessiner les zones d'attaque et le fond des écrans de fin
    private ShapeRenderer shapeRenderer;

    // Texte des écrans de fin
    private BitmapFont font;
    private GlyphLayout layout;
    private BitmapFont fontPresentation;
    @Override
    public void create() {

        shapeRenderer = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();
        layout = new GlyphLayout();

        // Lire le nom de la carte dans le fichier JSON, puis charger la carte Tiled.
        String nomCarte = new JsonReader().parse(Gdx.files.internal("config.json"))
                .getString("carte");
        if (nomCarte == null || nomCarte.trim().isEmpty()) {
            throw new IllegalArgumentException("La propriété carte de config.json est obligatoire.");
        }
        forestMap = new TmxMapLoader().load(nomCarte);
        mapRenderer = new OrthogonalTiledMapRenderer(forestMap);

        // Durée en secondes, configurable dans les propriétés de la carte Tiled.
        int dureeNiveau = forestMap.getProperties().get("dureeNiveau", 120, Integer.class);
        score = new Score();
        timer = new Timer(dureeNiveau);
        hud = new HUD(score, timer);

        // Calculer la taille de la carte en pixels
        largeurCarte = forestMap.getProperties().get("width", Integer.class)
                     * forestMap.getProperties().get("tilewidth", Integer.class);
        hauteurCarte = forestMap.getProperties().get("height", Integer.class)
                     * forestMap.getProperties().get("tileheight", Integer.class);

        // Charger la zone de victoire depuis le calque d'objets victoire de Tiled.
        MapLayer coucheVictoire = forestMap.getLayers().get("victoire");
        MapObject objetVictoire = coucheVictoire == null
                ? null : coucheVictoire.getObjects().get("victoire");
        if (!(objetVictoire instanceof RectangleMapObject)) {
            throw new IllegalArgumentException("La carte " + nomCarte
                    + " doit contenir un rectangle victoire dans le calque victoire.");
        }
        maisonBounds = new Rectangle(((RectangleMapObject) objetVictoire).getRectangle());
        if (maisonBounds.width <= 0 || maisonBounds.height <= 0) {
            throw new IllegalArgumentException("La zone de victoire doit avoir une taille positive.");
        }

        // Récupérer les rectangles de collision créés dans Tiled
        MapLayer collisionLayer = forestMap.getLayers().get("Collisions");

        if (collisionLayer != null) {
            for (MapObject object : collisionLayer.getObjects()) {
                if (object instanceof RectangleMapObject) {
                    Rectangle rectangle = ((RectangleMapObject) object).getRectangle();
                    plateformes.add(new Rectangle(rectangle));
                }
            }
        }
        System.out.println("Nombre de collisions : " + plateformes.size());

        // Créer la caméra
        camera = new OrthographicCamera();
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        camera.update();

        // Charger les images
        floraTexture = new Texture(Gdx.files.internal("flora_walk.png"));
        heartTexture = new Texture(Gdx.files.internal("heart.png"));
        flowerTexture = new Texture(Gdx.files.internal("fleur.png"));
        treeTexture = new Texture(Gdx.files.internal("arbre.png"));
        rockTexture = new Texture(Gdx.files.internal("rocher.png"));
        caillouTexture = new Texture(Gdx.files.internal("caillou.png"));
        fruitTexture = new Texture(Gdx.files.internal("fruit.png"));

        // Découper la spritesheet en 4 lignes et 4 colonnes
        TextureRegion[][] frames = TextureRegion.split(
            floraTexture,
            floraTexture.getWidth() / 4,
            floraTexture.getHeight() / 4
        );

        walkUp = new Animation<TextureRegion>(0.15f, frames[0]);
        walkRight = new Animation<TextureRegion>(0.15f, frames[1]);
        walkDown = new Animation<TextureRegion>(0.15f, frames[2]);
        walkLeft = new Animation<TextureRegion>(0.15f, frames[3]);

        // Animation du pollen (spritesheet 8 colonnes x 3 lignes) ----
        pollenTexture = new Texture(Gdx.files.internal("pollen.png"));

        int colonnes = 8;
        int lignes = 3;

        TextureRegion[][] tableau = TextureRegion.split(
            pollenTexture,
            pollenTexture.getWidth() / colonnes,
            pollenTexture.getHeight() / lignes
        );

        // Mettre les 24 images dans une seule liste, dans l'ordre
        TextureRegion[] imagesPollen = new TextureRegion[colonnes * lignes];
        int k = 0;
        for (int l = 0; l < lignes; l++) {
            for (int c = 0; c < colonnes; c++) {
                imagesPollen[k++] = tableau[l][c];
            }
        }

        // 24 images en 1 seconde (la durée du pollen)
        animPollen = new Animation<TextureRegion>(1f / 24, imagesPollen);
        brancheTexture = new Texture(Gdx.files.internal("branche.png"));

        int nbImagesBranche = 8;
        TextureRegion[][] imagesBranche = TextureRegion.split(
            brancheTexture,
            brancheTexture.getWidth() / nbImagesBranche,
            brancheTexture.getHeight()
        );

        // 8 images pendant 1 s (la durée de préparation de l'arbre)
        animBranche = new Animation<TextureRegion>(1f / 8, imagesBranche[0]);
        // Créer Flora, les ennemis et les fruits
        demarrerPartie();
    }

    // Démarre (ou redémarre) une partie : remet tout à zéro
    private void demarrerPartie() {
    	
    	enPause = false;
    	fontPresentation = new BitmapFont(
    		    Gdx.files.internal("fonts/ChristmasMatcha.fnt")
    		);
        // Vider les listes
        fleurs.clear();
        arbres.clear();
        rochers.clear();
        stones.clear();
        fruits.clear();
        pointsFruits.clear();


        score.reinitialiser();
        timer.reinitialiser();

        // Créer Flora
        flora = new Flora(100, 100);
        flora.setLimites(largeurCarte);
        floraMovement = new FloraMovement(flora, plateformes);

        // Lire les rectangles nommés placés dans Tiled (toutes les couches d'objets)
        for (MapLayer couche : forestMap.getLayers()) {

            for (MapObject objet : couche.getObjects()) {
                if (!(objet instanceof RectangleMapObject)) continue;

                Rectangle zone = ((RectangleMapObject) objet).getRectangle();
                String nom = objet.getName();

                if ("flora".equals(nom)) {
                    flora.setX(zone.x);
                    flora.setY(zone.y);
                } else if ("fruit".equals(nom)) {
                    // Conserver la classe Fruit et sa création d'origine.
                    Fruit fruit = new Fruit(zone.x, zone.y, 48, 48);
                    fruits.add(fruit);
                    int pointsFruit = objet.getProperties().get("points", 10, Integer.class);
                    if (pointsFruit < 0) {
                        throw new IllegalArgumentException("La propriété points doit être positive ou nulle.");
                    }
                    pointsFruits.put(fruit, pointsFruit);
                } else {
                    // Les ennemis sont créés à partir des paramètres de Tiled.
                    Enemy ennemi = EnemyLoader.creer(objet);
                    // Conserver les listes utilisées par les attaques et les animations existantes.
                    if (ennemi instanceof Flower) fleurs.add((Flower) ennemi);
                    else if (ennemi instanceof Tree) arbres.add((Tree) ennemi);
                    else if (ennemi instanceof Rock) rochers.add((Rock) ennemi);
                }
            }
        }

        stateTime = 0f;
        currentFrame = walkDown.getKeyFrame(0);
        victoire = false;
        gameOver = false;
    }

    // Met à jour la logique du jeu (pas appelée pendant la victoire ni le Game Over)
    private void mettreAJour(float delta) {

        // Le chronomètre avance seulement durant une partie en cours.
        timer.update(delta);
        if (timer.estTermine()) {
            gameOver = true;
            return;
        }

        // Déplacer Flora (marche, saut, collisions avec les plateformes)
        floraMovement.update(delta);
        flora.updateInvulnerability(delta);
        flora.updateBounds();

        // Flora tombe hors de la carte : Game Over
        if (flora.getY() < -300) {
            gameOver = true;
            return;
        }

        // Victoire : Flora touche la maison
        if (flora.getBounds().overlaps(maisonBounds)) {
            victoire = true;
            return;
        }

        // Ramasser les fruits
        for (Fruit fr : fruits) {
            if (!fr.isRamassee() && fr.getZone().overlaps(flora.getBounds())) {
                fr.ramasser();
                flora.gainLife();
                score.ajouterPoints(pointsFruits.getOrDefault(fr, 10)); // Une seule fois par fruit.
            }
        }

        float floraCentreX = flora.getX() + flora.getWidth() / 2;
        float floraCentreY = flora.getY() + flora.getHeight() / 2;

        // Attaque des fleurs
        for (Flower f : fleurs) {
            if (f.attaquer(delta, floraCentreX, floraCentreY)) {
                infligerDegats(f.getDegats());
            }
        }

        // Attaque des arbres
        for (Tree a : arbres) {
            if (a.attaquer(delta, floraCentreX, floraCentreY)) {
                infligerDegats(a.getDegats());
            }
        }
        

        // Les rochers lancent des cailloux (seulement si Flora est assez proche)
        for (Rock r : rochers) {
            if (Math.abs(floraCentreX - r.getCentreX()) > r.getDistanceLancer()) continue;

            Stone nouveau = r.lancerCaillou(delta, floraCentreX);
            if (nouveau != null) {
                stones.add(nouveau);
            }
        }

        // Déplacer les cailloux et vérifier s'ils touchent Flora
        Iterator<Stone> it = stones.iterator();
        while (it.hasNext()) {
            Stone s = it.next();
            s.update(delta);

            boolean sorti = s.getX() < -100 || s.getX() > largeurCarte + 100;

            Rectangle zoneCaillou = new Rectangle(
                s.getX(), s.getY(), s.getLargeur(), s.getHauteur());
            boolean touche = zoneCaillou.overlaps(flora.getBounds());

            if (touche) {
                infligerDegats(s.getDegats());
            }
            if (touche || sorti) {
                it.remove();
            }
        }

        // Animation de Flora selon la touche utilisée
        stateTime += delta;

        if (Gdx.input.isKeyPressed(Input.Keys.UP)) {
            currentFrame = walkUp.getKeyFrame(stateTime, true);
        } else if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            currentFrame = walkRight.getKeyFrame(stateTime, true);
        } else if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            currentFrame = walkDown.getKeyFrame(stateTime, true);
        } else if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            currentFrame = walkLeft.getKeyFrame(stateTime, true);
        } else {
            currentFrame = walkDown.getKeyFrame(0);
        }

        // Plus de cœurs : Game Over
        if (!flora.isAlive()) {
            gameOver = true;
        }
    }

    // Utiliser les dégâts de chaque ennemi ou projectile, lus depuis Tiled.
    // L'invulnérabilité et le nombre maximal de cœurs restent gérés par Flora.
    private void infligerDegats(int degats) {
        if (degats <= 0 || flora.isInvulnerable() || !flora.isAlive()) return;
        for (int i = 0; i < degats && flora.isAlive(); i++) {
            flora.loseLife();
        }
        flora.activateInvulnerability();
    }

    @Override
    public void render() {

        // Afficher le menu avant de commencer le jeu
        if (ecranAccueil) {
            dessinerEcranAccueil();

            if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                ecranAccueil = false;
                demarrerPartie();
            }
            return;
        }

        float delta = Gdx.graphics.getDeltaTime();

     // Mettre en pause ou reprendre avec ECHAP
     if (!victoire && !gameOver &&
             Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
         enPause = !enPause;
     }

     // Si le jeu est en pause
     if (enPause) {
         dessinerEcranPause();
         return;
     }

     if (victoire || gameOver) {
         if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
             demarrerPartie();
         }
     } else {
         mettreAJour(delta);
     }

        // Caméra qui suit Flora sans sortir de la carte
        float cameraX = flora.getX() + flora.getWidth() / 2;
        float cameraY = flora.getY() + flora.getHeight() / 2;

        cameraX = Math.max(camera.viewportWidth / 2,
            Math.min(cameraX, largeurCarte - camera.viewportWidth / 2));
        cameraY = Math.max(camera.viewportHeight / 2,
            Math.min(cameraY, hauteurCarte - camera.viewportHeight / 2));

        camera.position.set(cameraX, cameraY, 0);
        camera.update();

        // Effacer l'écran
        Gdx.gl.glClearColor(0.7f, 0.8f, 1f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Dessiner la carte
        mapRenderer.setView(camera);
        mapRenderer.render();

        // Zone d'attaque de l'arbre (cercle rouge provisoire, en attendant son animation)
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Zone d’attaque du pollen des fleurs
        for (Flower f : fleurs) {
            if (f.isPollenActif()) {
                shapeRenderer.setColor(1f, 1f, 0f, 0.3f);   
                shapeRenderer.circle(f.getCentreX(), f.getCentreY(), f.getRayonPollen());
            }
        }

        shapeRenderer.end();

        // Dessin des images
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        // Objets décoratifs (images placées dans Tiled)
        for (MapLayer layer : forestMap.getLayers()) {

            if (layer.getName() != null
                    && layer.getName().startsWith("Calque d'Objets")
                    && layer.isVisible()) {

                for (MapObject object : layer.getObjects()) {

                    if (object instanceof TiledMapTileMapObject) {

                        TiledMapTileMapObject tileObject = (TiledMapTileMapObject) object;
                        TextureRegion region = tileObject.getTextureRegion();

                        batch.draw(
                            region,
                            tileObject.getX(),
                            tileObject.getY(),
                            0,
                            0,
                            region.getRegionWidth(),
                            region.getRegionHeight(),
                            tileObject.getScaleX(),
                            tileObject.getScaleY(),
                            tileObject.getRotation()
                        );
                    }
                }
            }
        }

        // Animation du pollen (dessinée sous la fleur)
        for (Flower f : fleurs) {
            if (f.isPollenActif()) {
                // Adapter l'animation existante à la durée du pollen choisie dans Tiled.
                float progression = f.getTempsPollen() / f.getDureePollen();
                TextureRegion image = animPollen.getKeyFrame(progression, false);
                float diametre = f.getRayonPollen() * 2.4f;
                batch.draw(image,
                           f.getCentreX() - diametre / 2,
                           f.getCentreY() - diametre / 2,
                           diametre, diametre);
            }
        }

        // Ennemis
        for (Flower f : fleurs) {
            batch.draw(flowerTexture, f.getX(), f.getY(), f.getLargeur(), f.getHauteur());
        }
        for (Tree a : arbres) {
            batch.draw(treeTexture, a.getX(), a.getY(), a.getLargeur(), a.getHauteur());
        }
     // Branche de l'arbre : elle balaie du côté où se trouve Flora
        float floraCentreXBranche = flora.getX() + flora.getWidth() / 2;

        for (Tree a : arbres) {
            if (a.isEnPreparation()) {

                // Progression de 0 à 1 pendant la préparation, puis image de l'animation (1 s au total)
                float progression = a.getTempsPreparation() / a.getDureePreparation();
                TextureRegion imageBranche = animBranche.getKeyFrame(progression, false);

                // Taille : la branche doit atteindre environ la portée d'attaque
                float echelle = (a.getPorteeAttaque() + a.getLargeur() / 2) / 138f;
                float largeurB = 192f * echelle;
                float hauteurB = 168f * echelle;

                // Point d'attache de la branche : au milieu de l'arbre
                float pivotX = a.getCentreX();
                float pivotY = a.getCentreY();

                if (floraCentreXBranche < a.getCentreX()) {
                    // Flora est à gauche : la branche va vers la gauche (image telle quelle)
                    batch.draw(imageBranche,
                               pivotX - 0.906f * largeurB,
                               pivotY - 0.143f * hauteurB,
                               largeurB, hauteurB);
                } else {
                    // Flora est à droite : image retournée (largeur négative)
                    batch.draw(imageBranche,
                               pivotX + 0.906f * largeurB,
                               pivotY - 0.143f * hauteurB,
                               -largeurB, hauteurB);
                }
            }
        }
        for (Rock r : rochers) {
            batch.draw(rockTexture, r.getX(), r.getY(), r.getLargeur(), r.getHauteur());
        }

        // Fruits (seulement ceux qui ne sont pas ramassés)
        for (Fruit fr : fruits) {
            if (!fr.isRamassee()) {
                batch.draw(fruitTexture, fr.getX(), fr.getY(),
                           fr.getLargeur(), fr.getHauteur());
            }
        }

        // Flora
        batch.draw(currentFrame, flora.getX(), flora.getY(),
                   flora.getWidth(), flora.getHeight());

        // Cailloux
        for (Stone s : stones) {
            batch.draw(caillouTexture, s.getX(), s.getY(),
                       s.getLargeur(), s.getHauteur());
        }

        // Cœurs fixes en haut à gauche de l'écran
        for (int i = 0; i < flora.getLives(); i++) {
            batch.draw(
                heartTexture,
                camera.position.x - camera.viewportWidth / 2 + 20 + i * 40,
                camera.position.y + camera.viewportHeight / 2 - 50,
                30,
                30
            );
        }

        batch.end();

        // Écrans de fin par-dessus le jeu
        if (victoire) {
            dessinerEcranFin("FLORA EST ARRIVE CHEZ ELLE! :D", Color.GREEN);
        } else if (gameOver) {
            dessinerEcranFin(timer.estTermine() ? "GAME OVER - TEMPS ECOULE" : "GAME OVER :(", Color.RED);
        }

        // Afficher le score et le temps par-dessus le monde, même à la fin.
        hud.render();
        
    }

    private void dessinerEcranPause() {

        Gdx.gl.glEnable(GL20.GL_BLEND);

        // Dessiner un fond noir transparent
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0, 0, 0, 0.7f);

        shapeRenderer.rect(
            camera.position.x - camera.viewportWidth / 2,
            camera.position.y - camera.viewportHeight / 2,
            camera.viewportWidth,
            camera.viewportHeight
        );

        shapeRenderer.end();

        // Afficher les textes
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

     // Titre PAUSE
        font.getData().setScale(2);
        font.draw(batch, "PAUSE",
            camera.position.x - 50,
            camera.position.y + 80);

        // Temps restant
        font.getData().setScale(1.3f);
        font.draw(batch, "TEMPS RESTANT : " + timer.getTempsAffiche(),
            camera.position.x - 110,
            camera.position.y + 30);

        // Reprendre
        font.getData().setScale(1);
        font.draw(batch, "ECHAP : REPRENDRE",
            camera.position.x - 90,
            camera.position.y - 20);

        // Recommencer
        font.draw(batch, "R : RECOMMENCER",
            camera.position.x - 90,
            camera.position.y - 60);

        batch.end();

        // Recommencer la partie
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            demarrerPartie();
        }
    }
    
    // Écran d’accueil du jeu
    private void dessinerEcranAccueil() {

        float centreX = camera.position.x;
        float centreY = camera.position.y;
        float gauche = centreX - camera.viewportWidth / 2f;
        float bas = centreY - camera.viewportHeight / 2f;

        Gdx.gl.glClearColor(0.03f, 0.12f, 0.08f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Panneau sombre
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0f, 0f, 0f, 0.85f);
        shapeRenderer.rect(gauche + 205f, centreY - 130f, 350f, 250f);
        shapeRenderer.setColor(1f, 0.91f, 0.65f, 0.85f);
        shapeRenderer.ellipse(gauche+50f, centreY-100f,140f,190f);
        shapeRenderer.end();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        // Titre
        fontPresentation.setColor(1f, 1f, 1f, 1f);
        fontPresentation.getData().setScale(1.15f);
        String titre = " * L'AVENTURE DE FLORA * ";
        layout.setText(fontPresentation, titre);
        fontPresentation.draw(batch, titre, centreX - layout.width / 2f,bas + camera.viewportHeight - 40f);
        
        // Image de Flora
        TextureRegion imageFlora = walkDown.getKeyFrame(0f);
        float largeur = 165f;
        float hauteur = largeur * imageFlora.getRegionHeight() / imageFlora.getRegionWidth();
        batch.draw(imageFlora, gauche + 35f, centreY - hauteur / 2f, largeur, hauteur);
        //Texte d'histoire
        font.setColor(1f, 1f, 1f, 1f);
        String histoire = " La petite Flora est perdue, retrouvera-t-elle sa maison? ";
        layout.setText(fontPresentation, histoire);
        font.draw(batch, histoire, centreX - layout.width / 4.75f,bas + camera.viewportHeight - 85f);
        //Texte nom flora
        fontPresentation.setColor(1f, 0.85f, 0.1f, 1f);
        String nom = " Voici *Flora* :";
        fontPresentation.getData().setScale(0.6f);
        layout.setText(fontPresentation, nom);
        fontPresentation.draw(batch, nom, centreX - layout.width / 0.50f,bas + camera.viewportHeight - 120f);
        // Instructions
        float texteX = gauche + 210f;
        fontPresentation.setColor(1f, 0.85f, 0.1f, 1f);
        fontPresentation.getData().setScale(0.6f);
        fontPresentation.draw(batch, "COMMENT JOUER ?", texteX+65F, centreY + 105f);

        font.setColor(0.9f, 0.9f, 0.9f, 1f);
        font.draw(batch, " - Déplacer Flora: <-- et -->", texteX, centreY + 60f);
        font.draw(batch, " - Sauter:  [ESPACE]", texteX, centreY + 20f);
        
        fontPresentation.setColor(1f, 0.85f, 0.1f, 1f);
        fontPresentation.getData().setScale(0.6f);
        fontPresentation.draw(batch, "OBJECTIFS:", texteX+100F, centreY - 20f);

        font.setColor(0.9f, 0.9f, 0.9f, 1f);
        font.draw(batch, " - Eviter les ennemis! Ils peuvent vous blesser!", texteX, centreY - 60f);
        font.draw(batch, " - Atteindre la maison avant que le temps s'écoule!", texteX, centreY - 100f);

        // Présentation
        fontPresentation.setColor(1f, 1f, 1f, 1f);
        fontPresentation.getData().setScale(0.85f);
        String description = "Aide Flora a retrouver sa maison !";
        layout.setText(fontPresentation, description);
        fontPresentation.draw(batch,description,centreX - layout.width / 2f, bas + 85f);
        
        // Invitation à jouer
        font.setColor(1f, 0.85f, 0.3f, 1f);
        font.getData().setScale(1.2f);
        String commencer = "POUR COMMENER à JOUER, APPUYEZ [ESPACE]";
        layout.setText(font, commencer);
        font.draw(batch, commencer, centreX - layout.width / 2f, bas + 40f);

        batch.end();
    }

    // Dessine un fond sombre avec un titre et le message pour rejouer
    private void dessinerEcranFin(String titre, Color couleur) {

        float gauche = camera.position.x - camera.viewportWidth / 2;
        float bas = camera.position.y - camera.viewportHeight / 2;
        float centreX = camera.position.x;
        float centreY = camera.position.y;

        // Fond noir semi-transparent
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0f, 0f, 0f, 0.7f);
        shapeRenderer.rect(gauche, bas, camera.viewportWidth, camera.viewportHeight);
        shapeRenderer.end();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        // Titre
        fontPresentation.setColor(couleur);
        fontPresentation.getData().setScale(1.0f);
        layout.setText(fontPresentation, titre);
        fontPresentation.draw(batch, titre, centreX - layout.width / 2, centreY + 40);

        // Message pour rejouer
        fontPresentation.setColor(Color.WHITE);
        fontPresentation.getData().setScale(0.8f);
        String message = "Appuie sur ENTREE pour rejouer";
        layout.setText(fontPresentation, message);
        fontPresentation.draw(batch, message, centreX - layout.width / 2, centreY - 30);

        batch.end();
    }

    @Override
    public void resize(int largeur, int hauteur) {
        if (hud != null && largeur > 0 && hauteur > 0) {
            hud.resize(largeur, hauteur);
        }
    }

    // Libérer les ressources à la fermeture
    @Override
    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        font.dispose();
        floraTexture.dispose();
        heartTexture.dispose();
        mapRenderer.dispose();
        forestMap.dispose();
        flowerTexture.dispose();
        treeTexture.dispose();
        rockTexture.dispose();
        caillouTexture.dispose();
        fruitTexture.dispose();
        pollenTexture.dispose();
        brancheTexture.dispose();
        fontPresentation.dispose();
        hud.dispose();
    }
}
