/**
 * Clé que Jerry peut ramasser. Plusieurs clés sont nécessaires
 * pour ouvrir la porte de fin de niveau.
 * @author Georges / Djamel
 * @version 1.0
 * @since 1.0
 */
public class Cle extends Element {

    /**
     * Crée une clé à une position donnée.
     *
     * <p>Auteur : Djamel
     * @param x coordonnée horizontale
     * @param y coordonnée verticale
     */
    public Cle(int x, int y) {
        super(x, y);
    }

    /**
     * La souris ramasse la clé : son nombre de clés augmente de un.
     *
     * <p>Auteur : Georges
     * @param souris personnage qui ramasse la clé
     */
    @Override
    public void interagir(Souris souris) {
        souris.GrabKey();
    }

    /**
     * Renvoie le symbole de la clé.
     *
     * <p>Auteur : Djamel
     * @return {@code 'K'}
     */
    @Override
    public char getSymbole() {
        return 'K';
    }
}
