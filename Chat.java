import java.util.List;

public class Chat extends Personnage {
    private int force;
    private boolean SeRepose;
    
    public Chat(String p_nom, int p_pointsDeVieMax, int p_xPosition, int p_yPosition, int p_force) {
        super(p_nom, p_pointsDeVieMax, p_xPosition, p_yPosition);
        this.force = p_force;
        this.SeRepose = false;
        this.PointsDeVie = p_pointsDeVieMax;
    }

    @Override 
    public void Attaquer(Personnage p_personnage) {
        if (p_personnage instanceof Souris) {
            Souris souris = (Souris) p_personnage;
            if (souris.estVivant()) {
                souris.subirDegats(this.force);
            }
            this.Fatigue();
        }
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

    public void poursuivre(Souris souris, Labyrinthe labyrinthe) {
        // Utilise un algorithme BFS pour suivre la souris via le chemin le plus court
        // Prend la position actuelle du chat
        Position depart = new Position(
            getXPosition(),
            getYPosition()
        );

        // Prend la position actuelle de la souris
        Position arrivee = new Position(
            souris.getXPosition(),
            souris.getYPosition()
        );

        // Recherche du chemin le plus court entre le chat et la souris
        List<Position> chemin =
            RechercheChemin.trouverChemin(
                labyrinthe, depart, arrivee
            );

        // Fait avancer le chat d'une case
        if (chemin.size() > 1) {

            Position prochaine = chemin.get(1);

            int dx = prochaine.x - getXPosition();
            int dy = prochaine.y - getYPosition();

            deplacer(dx, dy);
        }
    }
}
