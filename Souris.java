/**
 * Souris contrôlée par le joueur (Jerry). Elle ramasse des clés,
 * subit des dégâts et se soigne en mangeant du fromage.
 * @author Mohamed / Tom
 * @version 4.0
 * @since 1.0
 */
public class Souris extends Personnage {

    /** Nombre de clés actuellement possédées. */
    private int nombreclé;

    /**
     * Crée une souris.
     *
     * <p>Auteur : Mohamed
     * @param p_nom nom de la souris
     * @param p_pointsDeVie points de vie maximum (et initiaux)
     * @param p_xPosition coordonnée horizontale initiale
     * @param p_yPosition coordonnée verticale initiale
     * @param p_nombreclé nombre de clés possédées au départ
     */
    public Souris(String p_nom, int p_pointsDeVie, int p_xPosition, int p_yPosition, int p_nombreclé) {
        super(p_nom, p_pointsDeVie, p_xPosition, p_yPosition);
        this.nombreclé = p_nombreclé;
    }

    /**
     * Renvoie le nombre de clés possédées.
     *
     * <p>Auteur : Mohamed
     * @return nombre de clés
     */
    public int getNombreclé() {
        return nombreclé;
    }

    /**
     * Modifie le nombre de clés possédées.
     *
     * <p>Auteur : Mohamed
     * @param p_nombreclé nouveau nombre de clés
     */
    public void setNombreclé(int p_nombreclé) {
        this.nombreclé = p_nombreclé;
    }

    /**
     * Avance d'une case vers les x croissants.
     *
     * <p>Auteur : Tom
     */
    public void MouvementAvant() {
        xPosition += 1;
    }

    /**
     * Recule d'une case vers les x décroissants.
     *
     * <p>Auteur : Tom
     */
    public void MouvementArriere() {
        xPosition -= 1;
    }

    /**
     * Se déplace d'une case vers les y décroissants.
     *
     * <p>Auteur : Tom
     */
    public void MouvementGauche() {
        yPosition -= 1;
    }

    /**
     * Se déplace d'une case vers les y croissants.
     *
     * <p>Auteur : Tom
     */
    public void MouvementDroite() {
        yPosition += 1;
    }

    /**
     * Ramasse une clé : le nombre de clés augmente de un.
     *
     * <p>Auteur : Mohamed
     */
    public void GrabKey() {
        nombreclé += 1;
    }

    /**
     * Perd une clé : le nombre de clés diminue de un.
     *
     * <p>Auteur : Mohamed
     */
    public void LoseKey() {
        nombreclé -= 1;
    }

    /**
     * Perd un point de vie, sans descendre sous zéro.
     *
     * <p>Auteur : Mohamed
     */
    public void LoseLife() {
        if (PointsDeVie > 0) {
            PointsDeVie -= 1;
        }
    }

    /**
     * Gagne un point de vie, sans dépasser le maximum.
     *
     * <p>Auteur : Mohamed
     */
    public void GainLife() {
        if (PointsDeVie < PointsDeVieMax) {
            PointsDeVie += 1;
        }
    }

    /**
     * Renvoie une description textuelle de la souris (nom, vie, position, clés).
     *
     * <p>Auteur : Tom
     * @return représentation textuelle de la souris
     */
    public String toString() {
        return "Souris{" +
                "Nom='" + Nom + '\'' +
                ", PointsDeVie=" + PointsDeVie +
                ", xPosition=" + xPosition +
                ", yPosition=" + yPosition +
                ", nombreclé=" + nombreclé +
                '}';
    }

    /**
     * Renvoie le nombre de clés possédées (même valeur que {@link #getNombreclé()}).
     *
     * <p>Auteur : Mohamed
     * @return nombre de clés
     */
    public int getCles() {
        return nombreclé;
    }

}
