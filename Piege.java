/**
 * Piège qui fait perdre des points de vie à Jerry lorsqu'il marche dessus.
 * @author Georges / Djamel
 * @version 1.0
 * @since 1.0
 */
public class Piege extends Element {

    /** Nombre de points de vie retirés à la souris. */
    private int degats;

    /**
     * Crée un piège à une position donnée.
     *
     * <p>Auteur : Georges
     * @param x coordonnée horizontale
     * @param y coordonnée verticale
     * @param degats nombre de points de vie retirés à la souris
     */
    public Piege(int x, int y, int degats) {
        super(x, y);
        this.degats = degats;
    }

    /**
     * La souris perd autant de points de vie que les dégâts du piège
     * (sans descendre sous zéro).
     *
     * <p>Auteur : Djamel
     * @param souris personnage qui subit le piège
     */
    @Override
    public void interagir(Souris souris) {
        for (int i = 0; i < degats; i++) {
            souris.LoseLife();
        }
    }

    /**
     * Renvoie le symbole du piège.
     *
     * <p>Auteur : Georges
     * @return {@code 'X'}
     */
    @Override
    public char getSymbole() {
        return 'X';
    }
}
