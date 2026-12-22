/**
 * Position immuable sur la carte, définie par deux coordonnées.
 * Elle peut servir de clé dans une table de hachage.
 * @author Mohamed / Tom
 * @version 2.0
 * @since 1.0
 */
public class Position {

    /** Coordonnée horizontale, en cases. */
    public final int x;

    /** Coordonnée verticale, en cases. */
    public final int y;

    /**
     * Crée une position.
     *
     * <p>Auteur : Tom
     * @param x coordonnée horizontale
     * @param y coordonnée verticale
     */
    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Compare cette position à un autre objet : deux positions sont égales
     * si elles ont les mêmes coordonnées.
     *
     * <p>Auteur : Tom
     * @param obj objet à comparer
     * @return {@code true} si {@code obj} est une position de mêmes coordonnées
     */
    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Position)) {
            return false;
        }

        Position autre = (Position) obj;

        return x == autre.x && y == autre.y;
    }

    /**
     * Calcule un code de hachage cohérent avec {@link #equals(Object)}.
     *
     * <p>Auteur : Tom
     * @return code de hachage de la position
     */
    @Override
    public int hashCode() {
        return 31 * x + y;
    }

    /**
     * Renvoie la position sous la forme {@code (x, y)}.
     *
     * <p>Auteur : Tom
     * @return représentation textuelle de la position
     */
    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }
}
