import java.util.List;

public class Chat extends Personnage {
    private int force;
    private boolean seRepose;

    public Chat(String p_nom, int p_pointsDeVieMax, int p_xPosition, int p_yPosition, int p_force) {
        super(p_nom, p_pointsDeVieMax, p_xPosition, p_yPosition);
        this.force = p_force;
        this.seRepose = false;
    }

    // Constructeur utilisé par Level.creerLevel3 : force de 1 par défaut
    public Chat(String p_nom, int p_pointsDeVieMax, int p_xPosition, int p_yPosition) {
        this(p_nom, p_pointsDeVieMax, p_xPosition, p_yPosition, 1);
    }

    @Override
    public void attaquer(Personnage p_personnage) {
        if (p_personnage instanceof Souris) {
            Souris souris = (Souris) p_personnage;
            if (souris.estVivant()) {
                souris.subirDegats(this.force);
            }
            this.fatiguer();
        }
    }

    public int getForce() {
        return force;
    }

    public void setForce(int p_force) {
        this.force = p_force;
    }

    public boolean fatiguer() {
        this.seRepose = true;
        return this.seRepose;
    }

    public boolean reposer() {
        this.seRepose = false;
        return this.seRepose;
    }

    public boolean estFatigue() {
        return seRepose;
    }

    // Le chat suit la souris par le chemin le plus court (BFS).
    // Après une attaque il se repose un tour.
    public void poursuivre(Souris souris, Labyrinthe labyrinthe) {
        if (!estVivant()) {
            return;
        }

        if (seRepose) {
            reposer();
            return;
        }

        Position depart = new Position(getXPosition(), getYPosition());
        Position arrivee = new Position(souris.getXPosition(), souris.getYPosition());

        List<Position> chemin = RechercheChemin.trouverChemin(labyrinthe, depart, arrivee);

        if (chemin.size() > 2) {
            // Encore loin : avance d'une case (sans se poser sur la souris)
            Position prochaine = chemin.get(1);
            deplacer(prochaine.x - getXPosition(), prochaine.y - getYPosition());
        } else if (chemin.size() == 2) {
            // Case voisine : le chat attaque
            attaquer(souris);
        }
    }
}