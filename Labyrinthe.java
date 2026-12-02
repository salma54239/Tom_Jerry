import java.util.ArrayList;
import java.util.Random;

/**
 * Gère le déroulement du jeu : les niveaux, les déplacements de Jerry,
 * les interactions avec les éléments et les actions des chats.
 */
public class Labyrinthe {

    private ArrayList<Level> niveaux = new ArrayList<>();
    private Souris souris;
    private int actuellevel;
    private Random random;

    public Labyrinthe(Random random) {
        this.random = random;
        this.souris = new Souris("Jerry", 5, 0, 0, 0);
        niveaux.add(Level.creerLevel1(random));
        niveaux.add(Level.creerLevel2(random));
        niveaux.add(Level.creerLevel3(random));
        niveaux.add(Level.creerLevel4(random));
        this.actuellevel = 0;
        getLevelActuel().ajouterSouris(souris);
    }

    public Level getLevelActuel() {
        return niveaux.get(actuellevel);
    }

    public int getLargeurMax() {
        int max = 0;
        for (Level l : niveaux) {
            max = Math.max(max, l.getWidth());
        }
        return max;
    }

    public int getHauteurMax() {
        int max = 0;
        for (Level l : niveaux) {
            max = Math.max(max, l.getHeight());
        }
        return max;
    }

    public Souris getSouris() {
        return souris;
    }

    public String jouerTour(int dx, int dy) {
        Level level = getLevelActuel();
        int nx = souris.getXPosition() + dx;
        int ny = souris.getYPosition() + dy;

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
            cible.attaquer(souris);
            cible.subirDegats(1); // Correction : évite l'exception si PV < 0
            if (!cible.estVivant()) {
                return cible.getNom() + " est vaincu !";
            }
            return cible.getNom() + " te griffe ! Il reste " + cible.getPointsDeVie() + " PV à " + cible.getNom();
        }

        String message = "";
        if (e instanceof Cle) {
            message = "Clé ramassée ! (" + (souris.getCles() + 1) + "/3)";
        } else if (e instanceof Fromage) {
            message = "Miam ! Un fromage (+1 PV)";
        } else if (e instanceof Piege) {
            message = "Aïe ! Un piège (-1 PV)";
        }

        souris.deplacer(dx, dy);
        level.interagirAvec(souris);

        if (level.niveauTermine(souris)) {
            souris.setNombreclé(0);
            if (!estGagne()) {
                levelSuivant();
            }
            return "";
        }

        // Tour des chats : chacun poursuit la souris (ou l'attaque s'il est à côté)
        for (Chat chat : level.getChats()) {
            if (!chat.estVivant() || !souris.estVivant()) {
                continue;
            }
            int pvAvant = souris.getPointsDeVie();
            int ancienX = chat.getXPosition();
            int ancienY = chat.getYPosition();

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

    private boolean autreChatSurLaCase(Level level, Chat chat) {
        for (Chat c : level.getChats()) {
            if (c != chat && c.estVivant()
                    && c.getXPosition() == chat.getXPosition()
                    && c.getYPosition() == chat.getYPosition()) {
                return true;
            }
        }
        return false;
    }

    public void levelSuivant() {
        if (actuellevel < niveaux.size() - 1) {
            actuellevel++;
            souris.setNombreclé(0);
            getLevelActuel().ajouterSouris(souris);
        }
    }

    public boolean estGagne() {
        return actuellevel == niveaux.size() - 1 && getLevelActuel().niveauTermine(souris);
    }

    public boolean estPerdu() {
        return !souris.estVivant();
    }
}