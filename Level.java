import java.util.ArrayList;
import java.util.Random;

/**
 * Représente un niveau du labyrinthe.
 * Un niveau contient une carte, des éléments (murs, portes, clés, pièges,
 * fromages) et éventuellement des chats.
 */
public class Level {

    private int numero;
    private int width;
    private int heigth;
    private int departx;
    private int departy;
    private ArrayList<Element> elements = new ArrayList<>();
    private ArrayList<Chat> chats = new ArrayList<>();

    public Level(int num, int lar, int lon) {
        this.numero = num;
        this.width = lar;
        this.heigth = lon;
    }

    public void ajouterChat(Chat c) {
        chats.add(c);
    }

    public int getNumero() {
        return numero;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return heigth;
    }

    public ArrayList<Chat> getChats() {
        return chats;
    }

    public Chat getChatEn(int x, int y) {
        for (Chat c : chats) {
            if (c.estVivant() && c.getXPosition() == x && c.getYPosition() == y) {
                return c;
            }
        }
        return null;
    }

    public void setDepart(int x, int y) {
        this.departx = x;
        this.departy = y;
    }

    public void ajouterElement(Element e) {
        elements.add(e);
    }

    public void removeElement(Element e) {
        elements.remove(e);
    }

    public boolean estDansLaCarte(int x, int y) {
        return (x >= 0 && x < width && y >= 0 && y < heigth);
    }

    public Element getElement(int x, int y) {
        for (Element e : elements) {
            if (e.getX() == x && e.getY() == y) {
                return e;
            }
        }
        return null;
    }

    public void placerAuHasard(Element e, Random r) {
        int x = r.nextInt(width);
        int y = r.nextInt(heigth);
        while (getElement(x, y) != null || getChatEn(x, y) != null || (x == departx && y == departy)) {
            x = r.nextInt(width);
            y = r.nextInt(heigth);
        }
        e.setPosition(x, y);
        ajouterElement(e);
    }

    public void placerChatAuHasard(Chat c, Random r) {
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

    public void ajouterSouris(Souris s) {
        s.setPosition(departx, departy);
    }

    public void interagirAvec(Souris s) {
        Element e = getElement(s.getXPosition(), s.getYPosition());
        if (e != null) {
            e.interagir(s);
            if (e instanceof Cle || e instanceof Fromage || e instanceof Piege) {
                removeElement(e);
            }
        }
    }

    public boolean niveauTermine(Souris s) {
        Element e = getElement(s.getXPosition(), s.getYPosition());
        if (e instanceof Porte) {
            Porte p = (Porte) e;
            return p.estOuverte();
        }
        return false;
    }

    public void afficher(Souris s) {
        for (int y = 0; y < heigth; y++) {
            String ligne = "";
            for (int x = 0; x < width; x++) {
                Element e = getElement(x, y);
                if (s.getXPosition() == x && s.getYPosition() == y) {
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

    private void construireDepuisPlan(String[] plan, int clesRequises) {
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

    public static Level creerLevel1(Random r) {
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

    public static Level creerLevel2(Random r) {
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
            l.placerAuHasard(new Fromage(0, 0, 1), r);
        }
        for (int i = 0; i < 3; i++) {
            l.placerAuHasard(new Cle(0, 0), r);
        }
        return l;
    }

    public static Level creerLevel3(Random r) {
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
        // Correction : 3 clés requises au lieu de 0
        l.construireDepuisPlan(plan, 3);
        l.placerChatAuHasard(new Chat("Tom", 3, 0, 0), r);
        for (int i = 0; i < 10; i++) {
            l.placerAuHasard(new Piege(0, 0, 1), r);
        }
        for (int i = 0; i < 4; i++) {
            l.placerAuHasard(new Fromage(0, 0, 1), r);
        }
        for (int i = 0; i < 3; i++) {
            l.placerAuHasard(new Cle(0, 0), r);
        }
        return l;
    }

    public static Level creerLevel4(Random r) {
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
        l.placerChatAuHasard(new Chat("Tom", 4, 0, 0, 1), r);
        l.placerChatAuHasard(new Chat("Sylvestre", 4, 0, 0, 2), r);
        for (int i = 0; i < 12; i++) {
            l.placerAuHasard(new Piege(0, 0, 1), r);
        }
        for (int i = 0; i < 2; i++) {
            l.placerAuHasard(new Fromage(0, 0, 1), r);
        }
        for (int i = 0; i < 3; i++) {
            l.placerAuHasard(new Cle(0, 0), r);
        }
        return l;
    }
}