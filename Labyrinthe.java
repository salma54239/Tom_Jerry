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
        this.actuellevel = 0;
        getLevelActuel().ajouterSouris(souris);
    }

    // Renvoie le level en cours
    public Level getLevelActuel(){
        return niveaux.get(actuellevel);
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

        Chat chat = level.getChat();
        if (chat != null && chat.estVivant() && chat.getxPosition() == nx && chat.getyPosition() == ny) {
            chat.Attaque(souris);
            chat.setPointsDeVie(chat.getPointsDeVie() - 1);
            if (!chat.estVivant()) {
                return "Tom est vaincu !";
            }
            return "Tom te griffe ! Il reste " + chat.getPointsDeVie() + " PV à Tom";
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

        // Tour du chat : il poursuit la souris (ou l'attaque s'il est à côté)
        if (chat != null && chat.estVivant() && souris.estVivant()) {
            int pvAvant = souris.getPointsDeVie();
            chat.poursuivre(souris, this);
            if (souris.getPointsDeVie() < pvAvant) {
                return "Tom t'attaque ! Il te reste " + souris.getPointsDeVie() + " PV";
            }
        }
        return "";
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
