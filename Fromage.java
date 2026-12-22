/**
 * Fromage qui rend des points de vie à Jerry lorsqu'il le mange.
 * @author Georges / Djamel
 * @version 1.0
 * @since 1.0
 */
public class Fromage extends Element {

    /** Nombre de points de vie rendus à la souris. */
    private int soin;

    /**
     * Crée un fromage à une position donnée.
     *
     * <p>Auteur : Georges
     * @param x coordonnée horizontale
     * @param y coordonnée verticale
     * @param soin nombre de points de vie rendus à la souris
     */
    public Fromage(int x, int y, int soin) {
        super(x, y);
        this.soin = soin;
    }

    /**
     * La souris regagne des points de vie, sans dépasser son maximum.
     *
     * <p>Auteur : Djamel
     * @param souris personnage qui mange le fromage
     */
    @Override
    public void interagir(Souris souris) {
        for (int i = 0; i < soin; i++) {
            souris.GainLife();
        }
    }

    /**
     * Renvoie le symbole du fromage.
     *
     * <p>Auteur : Georges
     * @return {@code 'F'}
     */
    @Override
    public char getSymbole() {
        return 'F';
    }
}
