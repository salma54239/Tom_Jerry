/**
 * Élément générique posé sur une case de la carte (mur, porte, clé, piège, fromage).
 * Chaque sous-classe définit son symbole d'affichage et l'effet produit
 * lorsque Jerry arrive sur sa case.
 * @author Georges / Djamel
 * @version 3.0
 * @since 1.0
 */
public abstract class Element {

    /** Coordonnée horizontale de l'élément, en cases. */
    protected int x;

    /** Coordonnée verticale de l'élément, en cases. */
    protected int y;

    /**
     * Crée un élément à une position donnée.
     *
     * <p>Auteur : Georges
     * @param x coordonnée horizontale
     * @param y coordonnée verticale
     */
    public Element(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Renvoie la coordonnée horizontale de l'élément.
     *
     * <p>Auteur : Djamel
     * @return coordonnée x, en cases
     */
    public int getX() {
        return x;
    }

    /**
     * Renvoie la coordonnée verticale de l'élément.
     *
     * <p>Auteur : Georges
     * @return coordonnée y, en cases
     */
    public int getY() {
        return y;
    }

    /**
     * Change la position de l'élément.
     *
     * <p>Auteur : Djamel
     * @param x nouvelle coordonnée horizontale
     * @param y nouvelle coordonnée verticale
     */
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Indique si la souris peut marcher sur cette case.
     * Par défaut, toutes les cases sont traversables.
     *
     * <p>Auteur : Georges
     * @param souris personnage qui souhaite traverser la case
     * @return {@code true} si la case est traversable, {@code false} sinon
     */
    public boolean estTraversable(Souris souris) {
        return true;
    }

    /**
     * Applique l'effet de l'élément sur la souris lorsqu'elle se trouve sur sa case.
     *
     * <p>Auteur : Djamel
     * @param souris personnage qui interagit avec l'élément
     */
    public abstract void interagir(Souris souris);

    /**
     * Renvoie le caractère utilisé pour afficher l'élément en mode texte.
     *
     * <p>Auteur : Georges
     * @return symbole de l'élément
     */
    public abstract char getSymbole();

}
