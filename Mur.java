/**
 * Mur du labyrinthe : une case infranchissable qui n'a aucun effet.
 * @author Georges / Djamel
 * @version 1.0
 * @since 1.0
 */
public class Mur extends Element {

    /**
     * Crée un mur à une position donnée.
     *
     * <p>Auteur : Georges
     * @param x coordonnée horizontale
     * @param y coordonnée verticale
     */
    public Mur(int x, int y) {
        super(x, y);
    }

    /**
     * Ne fait rien : on ne peut jamais se trouver sur un mur.
     *
     * <p>Auteur : Djamel
     * @param souris personnage concerné (non utilisé)
     */
    @Override
    public void interagir(Souris souris) {  // Rien ne se passe, Pour etre claire, mettre sans paramettre    
    }

    /**
     * Renvoie le symbole du mur.
     *
     * <p>Auteur : Georges
     * @return {@code '#'}
     */
    @Override
    public char getSymbole() {
        return '#';
    }

    /**
     * Un mur n'est jamais traversable.
     *
     * <p>Auteur : Djamel
     * @param souris personnage qui tente de passer (non utilisé)
     * @return toujours {@code false}
     */
    public boolean estTraversable(Souris souris) {
        return false;
    }
}
