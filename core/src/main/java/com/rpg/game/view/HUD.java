package com.rpg.game.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.rpg.game.model.Score;
import com.rpg.game.model.Timer;

//Affiche le score et le temps sans dépendre de la caméra du monde. 
public class HUD implements Disposable {

    private final Score score;
    private final Timer timer;
    private final SpriteBatch batch;
    private final BitmapFont font;
    private final GlyphLayout layout;
    private final ScreenViewport viewport;

    public HUD(Score score, Timer timer) {
        this.score = score;
        this.timer = timer;
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(1.3f);
        layout = new GlyphLayout();
        viewport = new ScreenViewport();
        resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    // Laisser les cœurs à gauche : temps au centre, score à droite.
    public void render() {
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        float largeur = viewport.getWorldWidth();
        float y = viewport.getWorldHeight() - 20;

        String texteTemps = "Temps : " + timer.getTempsAffiche();
        layout.setText(font, texteTemps);
        float xTemps = (largeur - layout.width) / 2f;

        String texteScore = "Score : " + score.getPoints();
        layout.setText(font, texteScore);
        float xScore = largeur - layout.width - 15;

        // Sur une fenêtre étroite, décaler les informations en dessous des cœurs.
        if (largeur < 460) {
            y -= 42;
            xTemps = 15;
        }

        Color couleurTemps = timer.getTempsRestant() <= 10
                ? Color.SALMON : Color.WHITE;

        batch.begin();
        dessinerTexte(texteTemps, xTemps, y, couleurTemps);
        dessinerTexte(texteScore, xScore, y, Color.WHITE);
        batch.end();
    }

    private void dessinerTexte(String texte, float x, float y, Color couleur) {
        // Ombre noire pour rester lisible sur le décor.
        font.setColor(Color.BLACK);
        font.draw(batch, texte, x + 2, y - 2);
        font.setColor(couleur);
        font.draw(batch, texte, x, y);
    }

    public void resize(int largeur, int hauteur) {
        viewport.update(largeur, hauteur, true);
    }

    @Override
    public void dispose() {
        font.dispose();
        batch.dispose();
    }
}
