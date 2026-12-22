/**
 * Porte de sortie d'un niveau. Elle s'ouvre lorsque Jerry possède
 * assez de clés et reste ouverte ensuite.
 * @author Georges / Djamel
 * @version 1.0
 * @since 1.0
 */
public class Porte extends Element {

    /** Nombre de clés nécessaires pour ouvrir la porte. */
    private int clesRequises;

    /** {@code true} si la porte a déjà été ouverte. */
    private boolean ouverte;

    /**
     * Crée une porte fermée à une position donnée.
     *
     * <p>Auteur : Georges
     * @param x coordonnée horizontale
     * @param y coordonnée verticale
     * @param clesRequises nombre de clés nécessaires pour l'ouvrir
     */
    public Porte(int x, int y, int clesRequises) {
        super(x, y);
        this.clesRequises = clesRequises;
        this.ouverte = false;
    }

    /**
     * Ouvre la porte.
     *
     * <p>Auteur : Djamel
     */
    public void ouvrir() {
        ouverte = true;
    }

    /**
     * Indique si la porte est ouverte.
     *
     * <p>Auteur : Georges
     * @return {@code true} si la porte est ouverte, {@code false} sinon
     */
    public boolean estOuverte() {
        return ouverte;
    }

    /**
     * Indique si la souris peut passer. Si la porte est fermée mais que
     * la souris a assez de clés, la porte s'ouvre.
     *
     * <p>Auteur : Djamel
     * @param souris personnage qui tente de franchir la porte
     * @return {@code true} si la porte est ouverte (ou vient de s'ouvrir),
     *         {@code false} si les clés sont insuffisantes
     */
    @Override
    public boolean estTraversable(Souris souris) {

        if(ouverte) {
            return true;
        }

        if(souris.getCles() >= clesRequises) {
            ouvrir();
            return true;
        }

        return false;
    }

    /**
     * Tente d'ouvrir la porte avec les clés de la souris.
     *
     * <p>Auteur : Georges
     * @param souris personnage qui se trouve sur la porte
     */
    @Override
    public void interagir(Souris souris) {
        estTraversable(souris);
    }

    /**
     * Renvoie le symbole de la porte.
     *
     * <p>Auteur : Djamel
     * @return {@code 'D'}
     */
    @Override
    public char getSymbole() {
        return 'D';
    }
}
