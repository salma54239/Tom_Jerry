public abstract class Personnage {
    protected String nom;
    protected int pointsDeVieMax;
    protected int xPosition;
    protected int yPosition;
    protected int pointsDeVie;

    public Personnage(String p_nom, int p_pointsDeVieMax, int p_xPosition, int p_yPosition) {
        if (p_nom == null || p_nom.isEmpty()) {
            throw new IllegalArgumentException("Le nom ne peut pas être vide.");
        }
        if (p_pointsDeVieMax < 0) {
            throw new IllegalArgumentException("Les points de vie max ne peuvent pas être négatifs.");
        }

        this.nom = p_nom;
        this.pointsDeVieMax = p_pointsDeVieMax;
        this.pointsDeVie = p_pointsDeVieMax;
        this.xPosition = p_xPosition;
        this.yPosition = p_yPosition;
    }

    public void deplacer(int p_dx, int p_dy) {
        xPosition += p_dx;
        yPosition += p_dy;
    }

    // Place le personnage sur une case (utilisé par Level.ajouterSouris)
    public void setPosition(int p_x, int p_y) {
        this.xPosition = p_x;
        this.yPosition = p_y;
    }

    public void subirDegats(int p_degats) {
        if (p_degats > 0) {
            pointsDeVie = pointsDeVie - p_degats;
            if (pointsDeVie < 0) {
                pointsDeVie = 0;
            }
        }
    }

    public void soigner(int p_soin) {
        if (p_soin > 0 && estVivant()) {
            pointsDeVie = pointsDeVie + p_soin;
            if (pointsDeVie > pointsDeVieMax) {
                pointsDeVie = pointsDeVieMax;
            }
        }
    }

    public boolean estVivant() {
        return pointsDeVie > 0;
    }

    // Par défaut ne fait rien : seule la classe Chat attaque vraiment
    public void attaquer(Personnage cible) {
    }

    public String getNom() {
        return nom;
    }

    public int getPointsDeVie() {
        return pointsDeVie;
    }

    public int getPointsDeVieMax() {
        return pointsDeVieMax;
    }

    public int getXPosition() {
        return xPosition;
    }

    public int getYPosition() {
        return yPosition;
    }

    public void setNom(String nom) {
        if (nom == null || nom.isEmpty()) {
            throw new IllegalArgumentException("Nom invalide.");
        }
        this.nom = nom;
    }

    public void setPointsDeVie(int pointsDeVie) {
        if (pointsDeVie < 0) {
            throw new IllegalArgumentException("Points de vie invalides.");
        }
        this.pointsDeVie = pointsDeVie;
    }

    public void setXPosition(int xPosition) {
        this.xPosition = xPosition;
    }

    public void setYPosition(int yPosition) {
        this.yPosition = yPosition;
    }
}