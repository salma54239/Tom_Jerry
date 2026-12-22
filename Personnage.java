/**
 * Personnage générique du jeu (souris ou chat) : il a un nom, des points de vie
 * et une position sur la carte.
 * @author Mohamed / Tom
 * @version 3.0
 * @since 1.0
 */
public abstract class Personnage {

    /** Nom du personnage. */
    protected String Nom;

    /** Points de vie maximum. */
    protected int PointsDeVieMax;

    /** Coordonnée horizontale, en cases. */
    protected int xPosition;

    /** Coordonnée verticale, en cases. */
    protected int yPosition;

    /** Points de vie actuels. */
    protected int PointsDeVie;

    /**
     * Crée un personnage avec tous ses points de vie.
     *
     * <p>Auteur : Mohamed
     * @param p_nom nom du personnage (non vide)
     * @param p_pointsDeVieMax points de vie maximum (positifs ou nuls)
     * @param p_xPosition coordonnée horizontale initiale
     * @param p_yPosition coordonnée verticale initiale
     * @throws IllegalArgumentException si le nom est vide ou si les points de vie sont négatifs
     */
    public Personnage(String p_nom, int p_pointsDeVieMax, int p_xPosition, int p_yPosition) {

        if (p_nom == null || p_nom.isEmpty()) {
            throw new IllegalArgumentException("Le nom ne peut pas être vide.");
        }

        if (p_pointsDeVieMax < 0) {
            throw new IllegalArgumentException("Les points de vie max ne peuvent pas être négatifs.");
        }

        this.Nom = p_nom;
        this.PointsDeVieMax = p_pointsDeVieMax;
        this.PointsDeVie = p_pointsDeVieMax;
        this.xPosition = p_xPosition;
        this.yPosition = p_yPosition;
    }

    /**
     * Déplace le personnage de façon relative.
     *
     * <p>Auteur : Tom
     * @param p_dx variation horizontale
     * @param p_dy variation verticale
     */
    public void deplacer(int p_dx, int p_dy) {
        xPosition += p_dx;
        yPosition += p_dy;
    }

    /**
     * Place le personnage sur une case donnée (utilisé par
     * {@code Level.ajouterSouris}).
     *
     * <p>Auteur : Tom
     * @param p_x nouvelle coordonnée horizontale
     * @param p_y nouvelle coordonnée verticale
     */
    public void setPosition(int p_x, int p_y) {
        this.xPosition = p_x;
        this.yPosition = p_y;
    }

    /**
     * Retire des points de vie au personnage, sans descendre sous zéro.
     * Une valeur négative ou nulle est ignorée.
     *
     * <p>Auteur : Mohamed
     * @param p_degats nombre de points de vie perdus
     */
    public void subirDegats(int p_degats) {
        if (p_degats > 0) {
            PointsDeVie = PointsDeVie - p_degats;

            if (PointsDeVie < 0) {
                PointsDeVie = 0;
            }
        }
    }

    /**
     * Rend des points de vie au personnage, sans dépasser son maximum.
     * Un personnage mort ne peut pas être soigné.
     *
     * <p>Auteur : Mohamed
     * @param p_soin nombre de points de vie rendus
     */
    public void soigner(int p_soin) {
        if (p_soin > 0 && estVivant()) {
            PointsDeVie = PointsDeVie + p_soin;
            if (PointsDeVie > PointsDeVieMax) {
                PointsDeVie = PointsDeVieMax;
            }
        }
    }

    /**
     * Indique si le personnage est encore en vie.
     *
     * <p>Auteur : Mohamed
     * @return {@code true} s'il lui reste des points de vie
     */
    public boolean estVivant() {
        return PointsDeVie > 0;
    }

    /**
     * Attaque une cible. Par défaut ne fait rien : seule la classe
     * {@link Chat} attaque vraiment (la {@link Souris} n'a pas besoin de la redéfinir).
     *
     * <p>Auteur : Mohamed
     * @param cible personnage attaqué
     */
    public void attaquer(Personnage cible) {
    }

    /**
     * Renvoie le nom du personnage.
     *
     * <p>Auteur : Mohamed
     * @return nom du personnage
     */
    public String getNom() {
        return Nom;
    }

    /**
     * Renvoie les points de vie actuels.
     *
     * <p>Auteur : Mohamed
     * @return points de vie actuels
     */
    public int getPointsDeVie() {
        return PointsDeVie;
    }

    /**
     * Renvoie les points de vie maximum.
     *
     * <p>Auteur : Mohamed
     * @return points de vie maximum
     */
    public int getPointsDeVieMax() {
        return PointsDeVieMax;
    }

    /**
     * Renvoie la coordonnée horizontale (utilisé par Labyrinthe, Level et Main).
     *
     * <p>Auteur : Tom
     * @return coordonnée x, en cases
     */
    public int getxPosition() {
        return xPosition;
    }

    /**
     * Renvoie la coordonnée verticale (utilisé par Labyrinthe, Level et Main).
     *
     * <p>Auteur : Tom
     * @return coordonnée y, en cases
     */
    public int getyPosition() {
        return yPosition;
    }

    /**
     * Variante de {@link #getxPosition()} avec majuscule (utilisée dans Chat).
     *
     * <p>Auteur : Tom
     * @return coordonnée x, en cases
     */
    public int getXPosition() {
        return xPosition;
    }

    /**
     * Variante de {@link #getyPosition()} avec majuscule (utilisée dans Chat).
     *
     * <p>Auteur : Tom
     * @return coordonnée y, en cases
     */
    public int getYPosition() {
        return yPosition;
    }

    /**
     * Modifie le nom du personnage.
     *
     * <p>Auteur : Mohamed
     * @param nom nouveau nom (non vide)
     * @throws IllegalArgumentException si le nom est vide
     */
    public void setNom(String nom) {
        if (nom == null || nom.isEmpty()) {
            throw new IllegalArgumentException("Nom invalide.");
        }
        this.Nom = nom;
    }

    /**
     * Modifie les points de vie actuels.
     *
     * <p>Auteur : Mohamed
     * @param pointsDeVie nouveaux points de vie (positifs ou nuls)
     * @throws IllegalArgumentException si la valeur est négative
     */
    public void setPointsDeVie(int pointsDeVie) {
        if (pointsDeVie < 0) {
            throw new IllegalArgumentException("Points de vie invalides.");
        }
        this.PointsDeVie = pointsDeVie;
    }

    /**
     * Modifie la coordonnée horizontale.
     *
     * <p>Auteur : Tom
     * @param xPosition nouvelle coordonnée x
     */
    public void setXPosition(int xPosition) {
        this.xPosition = xPosition;
    }

    /**
     * Modifie la coordonnée verticale.
     *
     * <p>Auteur : Tom
     * @param yPosition nouvelle coordonnée y
     */
    public void setYPosition(int yPosition) {
        this.yPosition = yPosition;
    }
}
