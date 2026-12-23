import java.util.List;
import java.util.Random;

/**
 * Chat ennemi qui poursuit Jerry par le plus court chemin et l'attaque
 * lorsqu'il est sur une case voisine.
 * @author Mohamed / Tom
 * @version 3.0
 * @since 1.0
 */
public class Chat extends Personnage {

    /** Probabilité que le chat reste immobile pendant un tour (7,5 %). */
    private static final double PROBA_IMMOBILE = 0.075;

    /** Probabilité que le chat avance de deux cases pendant un tour (10 %). */
    private static final double PROBA_DEUX_CASES = 0.10;
    // Sinon (75 %) : le chat avance d'une case

    /** Dégâts infligés à la souris à chaque attaque. */
    private int force;

    /** {@code true} si le chat se repose (il passe alors son prochain tour). */
    private boolean SeRepose;

    /** Générateur aléatoire déterminant le nombre de pas du chat. */
    private Random random = new Random();

    /**
     * Crée un chat.
     *
     * <p>Auteur : Mohamed
     * @param p_nom nom du chat
     * @param p_pointsDeVieMax points de vie maximum (et initiaux)
     * @param p_xPosition coordonnée horizontale initiale
     * @param p_yPosition coordonnée verticale initiale
     * @param p_force dégâts infligés à chaque attaque
     */
    public Chat(String p_nom, int p_pointsDeVieMax, int p_xPosition, int p_yPosition, int p_force) {
        super(p_nom, p_pointsDeVieMax, p_xPosition, p_yPosition);
        this.force = p_force;
        this.SeRepose = false;
    }

    /**
     * Crée un chat de force 1 (constructeur utilisé par {@code Level.creerLevel3}).
     *
     * <p>Auteur : Mohamed
     * @param p_nom nom du chat
     * @param p_pointsDeVieMax points de vie maximum (et initiaux)
     * @param p_xPosition coordonnée horizontale initiale
     * @param p_yPosition coordonnée verticale initiale
     */
    public Chat(String p_nom, int p_pointsDeVieMax, int p_xPosition, int p_yPosition) {
        this(p_nom, p_pointsDeVieMax, p_xPosition, p_yPosition, 1);
    }

    /**
     * Remplace le générateur aléatoire (utile pour les tests avec une graine fixe).
     *
     * <p>Auteur : Tom
     * @param p_random générateur à utiliser
     */
    public void setRandom(Random p_random) {
        this.random = p_random;
    }

    /**
     * Attaque une souris vivante : elle subit les dégâts égaux à la force
     * du chat, puis le chat se fatigue. Les autres cibles sont ignorées.
     *
     * <p>Auteur : Mohamed
     * @param p_personnage cible de l'attaque (seule une {@link Souris} est affectée)
     */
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

    /**
     * Attaque la souris (nom utilisé par {@code Labyrinthe.jouerTour}).
     *
     * <p>Auteur : Mohamed
     * @param souris souris attaquée
     */
    public void Attaque(Souris souris) {
        attaquer(souris);
    }

    /**
     * Renvoie la force du chat.
     *
     * <p>Auteur : Mohamed
     * @return dégâts infligés par attaque
     */
    public int getForce() {
        return force;
    }

    /**
     * Modifie la force du chat.
     *
     * <p>Auteur : Mohamed
     * @param p_force nouveaux dégâts par attaque
     */
    public void setForce(int p_force) {
        this.force = p_force;
    }

    /**
     * Met le chat en état de fatigue : il se reposera au prochain tour.
     *
     * <p>Auteur : Tom
     * @return {@code true} (nouvel état de fatigue)
     */
    public boolean Fatigue() {
        this.SeRepose = true;
        return this.SeRepose;
    }

    /**
     * Fait cesser la fatigue du chat.
     *
     * <p>Auteur : Tom
     * @return {@code false} (nouvel état de fatigue)
     */
    public boolean Repos() {
        this.SeRepose = false;
        return this.SeRepose;
    }

    /**
     * Indique si le chat est fatigué.
     *
     * <p>Auteur : Tom
     * @return {@code true} si le chat se repose
     */
    public boolean estFatigue() {
        return SeRepose;
    }

    /**
     * Joue le tour du chat : il suit la souris par le chemin le plus court (BFS).
     * À chaque tour il reste sur place (10 %), avance d'une case (75 %)
     * ou de deux cases (15 %). S'il arrive à côté de la souris, il l'attaque
     * et son tour s'arrête ; après une attaque il se repose un tour.
     * Rien ne se passe si le chat est mort ou s'il n'existe aucun chemin.
     *
     * <p>Auteur : Tom
     * @param souris souris poursuivie
     * @param labyrinthe jeu dont le niveau actuel sert à chercher le chemin
     */
    public void poursuivre(Souris souris, Labyrinthe labyrinthe) {
        if (!estVivant()) {
            return;
        }

        if (SeRepose) {
            Repos();
            return;
        }

        // Tirage du nombre de pas pour ce tour
        double tirage = random.nextDouble();
        int nbPas;
        if (tirage < PROBA_IMMOBILE) {
            nbPas = 0;
        } else if (tirage < PROBA_IMMOBILE + PROBA_DEUX_CASES) {
            nbPas = 2;
        } else {
            nbPas = 1;
        }

        for (int i = 0; i < nbPas; i++) {
            Position depart = new Position(getxPosition(), getyPosition());
            Position arrivee = new Position(souris.getxPosition(), souris.getyPosition());

            List<Position> chemin = RechercheChemin.trouverChemin(labyrinthe, depart, arrivee);

            if (chemin.size() > 2) {
                // Encore loin : avance d'une case (sans se poser sur la souris)
                Position prochaine = chemin.get(1);
                deplacer(prochaine.x - getxPosition(), prochaine.y - getyPosition());
            } else if (chemin.size() == 2) {
                // Case voisine : le chat attaque, puis son tour s'arrête
                attaquer(souris);
                return;
            } else {
                // Aucun chemin trouvé
                return;
            }
        }
    }
}
