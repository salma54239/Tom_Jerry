import java.util.List;

public class Chat extends Personnage {
    private int force;
    private boolean SeRepose;

    public Chat(String p_nom, int p_pointsDeVieMax, int p_xPosition, int p_yPosition, int p_force) {
        super(p_nom, p_pointsDeVieMax, p_xPosition, p_yPosition);
        this.force = p_force;
        this.SeRepose = false;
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
            this.Fatigue();
        }
    }

    // Nom utilisé par Labyrinthe.jouerTour
    public void Attaque(Souris souris) {
        attaquer(souris);
    }

    public int getForce() {
        return force;
    }

    public void setForce(int p_force) {
        this.force = p_force;
    }

    public boolean Fatigue() {
        this.SeRepose = true;
        return this.SeRepose;
    }

    public boolean Repos() {
        this.SeRepose = false;
        return this.SeRepose;
    }

    public boolean estFatigue() {
        return SeRepose;
    }

    // Le chat suit la souris par le chemin le plus court (BFS).
    // Après une attaque il se repose un tour.
    public void poursuivre(Souris souris, Labyrinthe labyrinthe) {
        if (!estVivant()) {
            return;
        }

        if (SeRepose) {
            Repos();
            return;
        }

        Position depart = new Position(getxPosition(), getyPosition());
        Position arrivee = new Position(souris.getxPosition(), souris.getyPosition());

        List<Position> chemin = RechercheChemin.trouverChemin(labyrinthe, depart, arrivee);

        if (chemin.size() > 2) {
            // Encore loin : avance d'une case (sans se poser sur la souris)
            Position prochaine = chemin.get(1);
            deplacer(prochaine.x - getxPosition(), prochaine.y - getyPosition());
        } else if (chemin.size() == 2) {
            // Case voisine : le chat attaque
            attaquer(souris);
        }
    }
}
