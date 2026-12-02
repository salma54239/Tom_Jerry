import java.util.ArrayList;
import java.util.Random;

public class Labyrinthe {

    /** Attribut */
    private ArrayList<Level> niveaux = new ArrayList<>();
    private Souris souris;
    private int actuellevel;
    private Random random;

    /** Méthode */

    // Crée la souris une seule fois, puis les levels, et place la souris au départ
    public Labyrinthe(Random random){
        this.random = random;
        this.souris = new Souris("Jerry", 5, 0, 0, 0);
        niveaux.add(Level.creerLevel1(random));
        niveaux.add(Level.creerLevel2(random));
        niveaux.add(Level.creerLevel3(random));
        niveaux.add(Level.creerLevel4(random));
        this.actuellevel = 0;
        getLevelActuel().ajouterSouris(souris);
    }

    // Renvoie le level en cours
    public Level getLevelActuel(){
        return niveaux.get(actuellevel);
    }

    // Dimensions du plus grand level (pour dimensionner la fenêtre)
    public int getLargeurMax(){
        int max = 0;
        for (Level l : niveaux) {
            max = Math.max(max, l.getWidth());
        }
        return max;
    }

    public int getHauteurMax(){
        int max = 0;
        for (Level l : niveaux) {
            max = Math.max(max, l.getHeight());
        }
        return max;
    }

    public Souris getSouris(){
        return souris;
    }
    

    // Un tour de jeu : renvoie "" si la souris a avancé, sinon un message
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
            cible.setPointsDeVie(cible.getPointsDeVie() - 1);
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

    // Vrai si un autre chat vivant est sur la même case que ce chat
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

    public void levelSuivant(){
        if (actuellevel < niveaux.size() - 1) {
            actuellevel++;
            souris.setNombreclé(0);
            getLevelActuel().ajouterSouris(souris);
        }
    }

    // Gagné quand le dernier level est terminé
    public boolean estGagne(){
        return actuellevel == niveaux.size() - 1 && getLevelActuel().niveauTermine(souris);
    }

    // Perdu quand la souris n'a plus de points de vie
    public boolean estPerdu(){
        return !souris.estVivant();
    }
}
