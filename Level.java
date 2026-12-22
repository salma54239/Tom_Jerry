import java.util.ArrayList;
import java.util.Random;

/**
 * Représente un niveau du labyrinthe.
 * Un niveau contient une carte, des éléments (murs, portes, clés, pièges,
 * fromages) et éventuellement des chats.
 * @author Salma / Jean
 * @version 4.0
 * @since 1.0
 */
public class Level {

    /** Numéro du niveau. */
    private int numero;

    /** Largeur de la carte, en cases. */
    private int width;

    /** Hauteur de la carte, en cases. */
    private int heigth;

    /** Coordonnée horizontale du point de départ de Jerry. */
    private int departx;

    /** Coordonnée verticale du point de départ de Jerry. */
    private int departy;

    /** Éléments présents sur la carte. */
    private ArrayList<Element> elements = new ArrayList<>();

    /** Chats présents dans le niveau. */
    private ArrayList<Chat> chats = new ArrayList<>();

    /**
     * Crée un niveau de dimensions données.
     *
     * <p>Auteur : Jean
     * @param num numéro attribué au niveau
     * @param lar largeur de la carte, en cases
     * @param lon hauteur de la carte, en cases
     */
    public Level(int num, int lar, int lon){
        this.numero = num;
        this.width = lar;
        this.heigth = lon;
    }

    /**
     * Ajoute un chat à la liste des chats du niveau.
     *
     * <p>Auteur : Salma
     * @param c chat à ajouter
     */
    public void ajouterChat(Chat c){
        chats.add(c);
    }

    /**
     * Renvoie le numéro du niveau.
     *
     * <p>Auteur : Jean
     * @return numéro du niveau
     */
    public int getNumero(){
        return numero;
    }

    /**
     * Renvoie la largeur de la carte.
     *
     * <p>Auteur : Salma
     * @return largeur en cases
     */
    public int getWidth(){
        return width;
    }

    /**
     * Renvoie la hauteur de la carte.
     *
     * <p>Auteur : Jean
     * @return hauteur en cases
     */
    public int getHeight(){
        return heigth;
    }

    /**
     * Renvoie la liste des chats du niveau.
     *
     * <p>Auteur : Salma
     * @return liste des chats
     */
    public ArrayList<Chat> getChats(){
        return chats;
    }

    /**
     * Recherche le chat vivant qui occupe une case donnée.
     *
     * <p>Auteur : Jean
     * @param x coordonnée horizontale de la case
     * @param y coordonnée verticale de la case
     * @return chat trouvé, ou {@code null} si aucun chat vivant n'est présent
     */
    public Chat getChatEn(int x, int y){
        for (Chat c : chats) {
            if (c.estVivant() && c.getxPosition() == x && c.getyPosition() == y) {
                return c;
            }
        }
        return null;
    }

    /**
     * Définit la case sur laquelle Jerry apparaît au début du niveau.
     *
     * <p>Auteur : Salma
     * @param x coordonnée horizontale de départ
     * @param y coordonnée verticale de départ
     */
    public void setDepart(int x, int y){
        this.departx = x;
        this.departy = y;
    }

    /**
     * Ajoute un élément à la carte.
     *
     * <p>Auteur : Jean
     * @param e élément à ajouter
     */
    public void ajouterElement(Element e){
        elements.add(e);
    }

    /**
     * Retire un élément de la carte.
     *
     * <p>Auteur : Salma
     * @param e élément à retirer
     */
    public void removeElement(Element e){
        elements.remove(e);
    }

    /**
     * Vérifie que des coordonnées appartiennent aux limites de la carte.
     *
     * <p>Auteur : Jean
     * @param x coordonnée horizontale à vérifier
     * @param y coordonnée verticale à vérifier
     * @return {@code true} si la case est dans la carte, {@code false} sinon
     */
    public boolean estDansLaCarte(int x, int y){
        return (x >= 0 && x < width && y >= 0 && y < heigth);
    }

    /**
     * Recherche l'élément situé sur une case.
     *
     * <p>Auteur : Salma
     * @param x coordonnée horizontale de la case
     * @param y coordonnée verticale de la case
     * @return élément présent, ou {@code null} si la case ne contient aucun élément
     */
    public Element getElement(int x, int y){
        for (Element e : elements) {
            if (e.getX() == x && e.getY() == y) {
                return e;
            }
        }
        return null;
    }

    /**
     * Place un élément sur une case libre choisie aléatoirement.
     * Le point de départ de Jerry et les cases déjà occupées sont évités.
     *
     * <p>Auteur : Jean
     * @param e élément à placer
     * @param r générateur de nombres aléatoires
     */
    public void placerAuHasard(Element e, Random r){
        int x = r.nextInt(width);
        int y = r.nextInt(heigth);
        while (getElement(x, y) != null || getChatEn(x, y) != null || (x == departx && y == departy)) {
            x = r.nextInt(width);
            y = r.nextInt(heigth);
        }
        e.setPosition(x, y);
        ajouterElement(e);
    }

    /**
     * Place un chat aléatoirement sur une case libre du quart inférieur droit
     * de la carte.
     *
     * <p>Auteur : Salma
     * @param c chat à placer
     * @param r générateur de nombres aléatoires
     */
    public void placerChatAuHasard(Chat c, Random r){
        ArrayList<Position> libres = new ArrayList<>();
        for (int x = width / 2; x < width; x++) {
            for (int y = heigth / 2; y < heigth; y++) {
                if (getElement(x, y) == null && getChatEn(x, y) == null) {
                    libres.add(new Position(x, y));
                }
            }
        }
        Position p = libres.get(r.nextInt(libres.size()));
        c.setPosition(p.x, p.y);
        chats.add(c);
    }

    /**
     * Place Jerry sur le point de départ défini pour ce niveau.
     *
     * <p>Auteur : Jean
     * @param s personnage à placer
     */
    public void ajouterSouris(Souris s){
        s.setPosition(departx, departy);
    }

    /**
     * Déclenche l'interaction avec l'élément présent sur la case de Jerry.
     * Les clés, fromages et pièges sont retirés de la carte après interaction.
     *
     * <p>Auteur : Salma
     * @param s personnage qui interagit avec la case
     */
    public void interagirAvec(Souris s){
        Element e = getElement(s.getxPosition(), s.getyPosition());
        if (e != null) {
            e.interagir(s);
            if (e instanceof Cle || e instanceof Fromage || e instanceof Piege) {
                removeElement(e);
            }
        }
    }

    /**
     * Vérifie si le personnage se trouve sur une porte ouverte.
     *
     * <p>Auteur : Jean
     * @param s personnage dont on vérifie la position
     * @return {@code true} si le personnage est sur une porte ouverte,
     *         {@code false} sinon
     */
    public boolean niveauTermine(Souris s){
        Element e = getElement(s.getxPosition(), s.getyPosition());
        if (e instanceof Porte) {
            Porte p = (Porte) e;
            return p.estOuverte();
        }
        return false;
    }

    /**
     * Affiche la représentation textuelle de la carte dans la console.
     * Les symboles utilisés représentent Jerry, les chats, les éléments
     * et les cases vides.
     *
     * <p>Auteur : Salma
     * @param s personnage dont la position et les caractéristiques sont affichées
     */
    public void afficher(Souris s){
        for (int y = 0; y < heigth; y++) {
            String ligne = "";
            for (int x = 0; x < width; x++) {
                Element e = getElement(x, y);
                if (s.getxPosition() == x && s.getyPosition() == y) {
                    ligne += "S ";
                } else if (getChatEn(x, y) != null) {
                    ligne += "C ";
                } else if (e != null) {
                    ligne += e.getSymbole() + " ";
                } else {
                    ligne += ". ";
                }
            }
            System.out.println(ligne);
        }
        System.out.println("Points de vie : " + s.getPointsDeVie() + "   Cles : " + s.getCles());
    }

    /**
     * Construit les murs et la porte du niveau à partir d'un plan textuel.
     * Le caractère {@code '#'} représente un mur et {@code 'P'} une porte.
     *
     * <p>Auteur : Jean
     * @param plan lignes décrivant la carte
     * @param clesRequises nombre de clés nécessaires pour ouvrir la porte
     */
    private void construireDepuisPlan(String[] plan, int clesRequises){
        for (int y = 0; y < plan.length; y++) {
            for (int x = 0; x < plan[y].length(); x++) {
                char c = plan[y].charAt(x);
                if (c == '#') {
                    ajouterElement(new Mur(x, y));
                } else if (c == 'P') {
                    ajouterElement(new Porte(x, y, clesRequises));
                }
            }
        }
    }

    /**
     * Crée le premier niveau avec trois clés placées aléatoirement.
     *
     * <p>Auteur : Salma
     * @param r générateur de nombres aléatoires
     * @return niveau 1 construit et initialisé
     */
    public static Level creerLevel1(Random r){
        String[] plan = {
            "##########",
            "#........#",
            "#.##.###.#",
            "#.#....#.#",
            "#.#.##.#.#",
            "#...#..#.#",
            "###.#.##.#",
            "#...#....#",
            "#.#####..P",
            "##########"
        };
        Level l = new Level(1, 10, 10);
        l.setDepart(1, 1);
        l.construireDepuisPlan(plan, 3);
        for (int i = 0; i < 3; i++) {
            l.placerAuHasard(new Cle(0, 0), r);
        }
        return l;
    }

    /**
     * Crée le deuxième niveau avec cinq pièges, trois fromages et trois clés
     * placés aléatoirement.
     *
     * <p>Auteur : Jean
     * @param r générateur de nombres aléatoires
     * @return niveau 2 construit et initialisé
     */
    public static Level creerLevel2(Random r){
        String[] plan = {
            "############",
            "#......#...#",
            "#.####.#.#.#",
            "#.#....#.#.#",
            "#.#.####.#.#",
            "#.#......#.#",
            "#.####.###.#",
            "#......#...#",
            "#.####...#.P",
            "############"
        };
        Level l = new Level(2, 12, 10);
        l.setDepart(1, 1);
        l.construireDepuisPlan(plan, 3);
        for (int i = 0; i < 5; i++) {
            l.placerAuHasard(new Piege(0, 0, 1), r);
        }
        for (int i = 0; i < 3; i++) {
            l.placerAuHasard(new Fromage(0, 0, 2), r);
        }
        for (int i = 0; i < 3; i++) {
            l.placerAuHasard(new Cle(0, 0), r);
        }
        return l;
    }

    // Crée le combat entre la souris et le chat du level
    // public Combat lancerCombat(Souris s){
    //     return new Combat(s, chat);
    // }

    /**
     * Crée le troisième niveau, dans lequel un chat garde la porte.
     *
     * <p>Auteur : Salma
     * @param r générateur de nombres aléatoires
     * @return niveau 3 construit et initialisé
     */
    public static Level creerLevel3(Random r){
        String[] plan = {
            "################",
            "#..............#",
            "#.############.#",
            "#.#..........#.#",
            "#.#.########.#.#",
            "#...#......#.#.#",
            "###.#.####.#...#",
            "#...#.#..#.###.#",
            "#.###.#.##...#.#",
            "#.....#.....##.#",
            "#.#####.###.#..#",
            "#.#.....#...#.##",
            "#.#.###...#....P",
            "################"
        };
        Level l = new Level(3, 16, 14);
        l.setDepart(1, 1);
        l.construireDepuisPlan(plan, 0);
        // Les chats sont placés avant les objets pour que rien ne tombe sur eux
        l.placerChatAuHasard(new Chat("Tom", 3, 0, 0), r);
        for (int i = 0; i < 10; i++) {
            l.placerAuHasard(new Piege(0, 0, 1), r);
        }
        for (int i = 0; i < 4; i++) {
            l.placerAuHasard(new Fromage(0, 0, 2), r);
        }
        for (int i = 0; i < 3; i++) {
            l.placerAuHasard(new Cle(0, 0), r);
        }
        return l;
    }

    /**
     * Crée le quatrième niveau, le plus grand et le plus difficile,
     * avec deux chats, douze pièges, deux fromages et trois clés.
     *
     * <p>Auteur : Jean
     * @param r générateur de nombres aléatoires
     * @return niveau 4 construit et initialisé
     */
    public static Level creerLevel4(Random r){
        String[] plan = {
            "#################",
            "#.#...........#.#",
            "#.#.###.#.#...#.#",
            "#.#.#.......#...#",
            "#...#..#.######.#",
            "#.#.#...........#",
            "#.#.#####.#.#####",
            "#.#...#...#.....#",
            "#.###.#.#.#####.#",
            "#.#...#.........#",
            "#.##.##.#.#.#.###",
            "#.#...#.#...#...#",
            "#.#.#...###.#.#.#",
            "#.............#.P",
            "#################"
        };
        Level l = new Level(4, 17, 15);
        l.setDepart(1, 1);
        l.construireDepuisPlan(plan, 3);
        // Les chats sont placés avant les objets pour que rien ne tombe sur eux
        l.placerChatAuHasard(new Chat("Tom", 4, 0, 0, 1), r);
        l.placerChatAuHasard(new Chat("Sylvestre", 4, 0, 0, 2), r);
        for (int i = 0; i < 12; i++) {
            l.placerAuHasard(new Piege(0, 0, 1), r);
        }
        for (int i = 0; i < 2; i++) {
            l.placerAuHasard(new Fromage(0, 0, 2), r);
        }
        for (int i = 0; i < 3; i++) {
            l.placerAuHasard(new Cle(0, 0), r);
        }
        return l;
    }
}
