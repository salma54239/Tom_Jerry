public class Souris extends Personnage {
    private int nombreCles;

    public Souris(String p_nom, int p_pointsDeVie, int p_xPosition, int p_yPosition, int p_nombreCles) {
        super(p_nom, p_pointsDeVie, p_xPosition, p_yPosition);
        this.nombreCles = p_nombreCles;
    }

    public int getCles() {
        return nombreCles;
    }

    // Conservé pour compatibilité avec Labyrinthe.java
    public void setNombreclé(int p_nombreCles) {
        this.nombreCles = Math.max(0, p_nombreCles);
    }

    public void GrabKey() {
        nombreCles += 1;
    }

    public void LoseKey() {
        if (nombreCles > 0) {
            nombreCles -= 1;
        }
    }

    public void LoseLife() {
        subirDegats(1); // Utilise la méthode de Personnage (empêche de passer sous 0)
    }

    public void GainLife() {
        soigner(1); // Utilise la méthode de Personnage (empêche de dépasser pointsDeVieMax)
    }

    @Override
    public String toString() {
        return "Souris{" +
                "nom='" + nom + '\'' +
                ", pointsDeVie=" + pointsDeVie +
                ", xPosition=" + xPosition +
                ", yPosition=" + yPosition +
                ", nombreCles=" + nombreCles +
                '}';
    }
}