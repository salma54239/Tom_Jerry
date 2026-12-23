import java.util.ArrayList;
import java.util.Random;

/**
 * Gère le déroulement du jeu : les niveaux, les déplacements de Jerry,
 * les interactions avec les éléments et les actions des chats.
 * @author Salma / Jean
 * @version 3.0
 * @since 1.0
 */
public class Labyrinthe {

    /** Liste des niveaux parcourus dans l'ordre. */
    private ArrayList<Level> niveaux = new ArrayList<>();

    /** Personnage contrôlé par le joueur. */
    private Souris souris;

    /** Indice du niveau actuellement joué dans la liste {@code niveaux}. */
    private int actuellevel;

    /** Générateur utilisé pour placer aléatoirement les éléments des niveaux. */
    private Random random;

    /** {@code true} si la partie se joue en mode triche. */
    private boolean triche;

    /**
     * Construit une nouvelle partie composée de quatre niveaux et place
     * Jerry au point de départ du premier niveau.
     *
     * <p>Auteur : Salma
     * @param random générateur de nombres aléatoires utilisé pour créer les niveaux
     */
    public Labyrinthe(Random random){
        this(random, false);
    }

    /**
     * Construit une nouvelle partie, avec ou sans le mode triche.
     * En mode triche, Jerry a 100 PV et bat un chat en un seul coup.
     *
     * @param random générateur de nombres aléatoires utilisé pour créer les niveaux
     * @param triche {@code true} pour activer le mode triche
     */
    public Labyrinthe(Random random, boolean triche){
        this.random = random;
        this.triche = triche;
        this.souris = new Souris("Jerry", triche ? 100 : 5, 0, 0, 0);
        niveaux.add(Level.creerLevel1(random));
        niveaux.add(Level.creerLevel2(random));
        niveaux.add(Level.creerLevel3(random));
        niveaux.add(Level.creerLevel4(random));
        this.actuellevel = 0;
        getLevelActuel().ajouterSouris(souris);
    }

    /**
     * Renvoie le niveau actuellement joué.
     *
     * <p>Auteur : Jean
     * @return niveau correspondant à l'indice courant
     */
    public Level getLevelActuel(){
        return niveaux.get(actuellevel);
    }

    /**
     * Calcule la largeur maximale parmi tous les niveaux.
     *
     * <p>Auteur : Salma
     * @return largeur maximale, exprimée en cases
     */
    public int getLargeurMax(){
        int max = 0;
        for (Level l : niveaux) {
            max = Math.max(max, l.getWidth());
        }
        return max;
    }

    /**
     * Calcule la hauteur maximale parmi tous les niveaux.
     *
     * <p>Auteur : Jean
     * @return hauteur maximale, exprimée en cases
     */
    public int getHauteurMax(){
        int max = 0;
        for (Level l : niveaux) {
            max = Math.max(max, l.getHeight());
        }
        return max;
    }

    /**
     * Renvoie le personnage contrôlé par le joueur.
     *
     * <p>Auteur : Salma
     * @return instance de Jerry
     */
    public Souris getSouris(){
        return souris;
    }

    /**
     * Effectue un tour de jeu à partir du déplacement demandé.
     * Le déplacement peut être bloqué, déclencher un combat ou faire
     * interagir Jerry avec une case. Si Jerry ne termine pas le niveau,
     * les chats vivants jouent ensuite leur tour.
     *
     * <p>Auteur : Jean
     * @param dx variation horizontale de la position (-1, 0 ou 1)
     * @param dy variation verticale de la position (-1, 0 ou 1)
     * @return chaîne vide si aucune information particulière n'est à afficher,
     *         sinon un message décrivant le résultat de l'action
     */
    public String jouerTour(int dx, int dy){
        Level level = getLevelActuel();
        int nx = souris.getxPosition() + dx;
        int ny = souris.getyPosition() + dy;

        if (!level.estDansLaCarte(nx, ny)) {
            return "Impossible : hors de la carte";
        }

        Element e = level.getElement(nx, ny);
        if (e instanceof Mur) {
            return "Impossible : il y a un mur";
        }
        if (e instanceof Porte && !e.estTraversable(souris)) {
            return "La porte est fermée : il faut 3 clés";
        }

        // Si un chat est sur la case visée, la souris le combat au lieu d'avancer
        Chat cible = level.getChatEn(nx, ny);
        if (cible != null) {
            cible.Attaque(souris);
            cible.setPointsDeVie(triche ? 0 : cible.getPointsDeVie() - 1);
            if (!cible.estVivant()) {
                return cible.getNom() + " est vaincu !";
            }
            return cible.getNom() + " te griffe ! Il reste " + cible.getPointsDeVie() + " PV à " + cible.getNom();
        }

        souris.deplacer(dx, dy);
        level.interagirAvec(souris);
        if (level.niveauTermine(souris)) {
            // Fin de niveau : les clés sont remises à zéro (aussi au dernier level)
            souris.setNombreclé(0);
            if (!estGagne()) {
                levelSuivant();
            }
            return "";
        }

        // Tour des chats : chacun poursuit la souris (ou l'attaque s'il est à côté)
        String message = "";
        for (Chat chat : level.getChats()) {
            if (!chat.estVivant() || !souris.estVivant()) {
                continue;
            }
            int pvAvant = souris.getPointsDeVie();
            int ancienX = chat.getxPosition();
            int ancienY = chat.getyPosition();

            chat.poursuivre(souris, this);

            // Deux chats ne peuvent pas être sur la même case
            if (autreChatSurLaCase(level, chat)) {
                chat.setPosition(ancienX, ancienY);
            }
            if (souris.getPointsDeVie() < pvAvant) {
                message = chat.getNom() + " t'attaque ! Il te reste " + souris.getPointsDeVie() + " PV";
            }
        }
        return message;
    }

    /**
     * Vérifie si un autre chat vivant occupe la même case que le chat indiqué.
     *
     * <p>Auteur : Salma
     * @param level niveau dans lequel effectuer la vérification
     * @param chat chat dont on vérifie la position
     * @return {@code true} si un autre chat vivant partage sa case,
     *         {@code false} sinon
     */
    private boolean autreChatSurLaCase(Level level, Chat chat){
        for (Chat c : level.getChats()) {
            if (c != chat && c.estVivant()
                    && c.getxPosition() == chat.getxPosition()
                    && c.getyPosition() == chat.getyPosition()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Passe au niveau suivant lorsqu'il en reste un et replace Jerry
     * sur le point de départ de ce nouveau niveau.
     *
     * <p>Auteur : Jean
     */
    public void levelSuivant(){
        if (actuellevel < niveaux.size() - 1) {
            actuellevel++;
            souris.setNombreclé(0);
            getLevelActuel().ajouterSouris(souris);
        }
    }

    /**
     * Vérifie si Jerry a terminé le dernier niveau.
     *
     * <p>Auteur : Salma
     * @return {@code true} si le dernier niveau est terminé, {@code false} sinon
     */
    public boolean estGagne(){
        return actuellevel == niveaux.size() - 1 && getLevelActuel().niveauTermine(souris);
    }

    /**
     * Vérifie si Jerry est encore en vie.
     *
     * <p>Auteur : Jean
     * @return {@code true} si Jerry n'a plus de points de vie, {@code false} sinon
     */
    public boolean estPerdu(){
        return !souris.estVivant();
    }
}
