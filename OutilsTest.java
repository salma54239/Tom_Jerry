import java.util.Random;

/**
 * Outils partagés par les classes de test (ce n'est pas une classe de test).
 *
 * @author Djamel
 */
public class OutilsTest {

    // Valeurs de tirage pour Chat.poursuivre (PROBA_IMMOBILE = 0.10, PROBA_DEUX_CASES = 0.15)
    public static final double TIRAGE_IMMOBILE = 0.05;   // < 0.10          -> 0 case
    public static final double TIRAGE_DEUX_CASES = 0.20; // 0.10 <= t < 0.25 -> 2 cases
    public static final double TIRAGE_UNE_CASE = 0.50;   // >= 0.25         -> 1 case

    /** Random dont nextDouble() renvoie toujours la même valeur (tirage contrôlé). */
    public static Random aleaFixe(final double valeur) {
        return new Random() {
            @Override
            public double nextDouble() {
                return valeur;
            }
        };
    }

    /** Retire clés, fromages et pièges du niveau (garde les murs et la porte). */
    public static void viderObjets(Level level) {
        for (int y = 0; y < level.getHeight(); y++) {
            for (int x = 0; x < level.getWidth(); x++) {
                Element e = level.getElement(x, y);
                if (e != null && !(e instanceof Mur) && !(e instanceof Porte)) {
                    level.removeElement(e);
                }
            }
        }
    }

    /** Retire uniquement les pièges du niveau. */
    public static void retirerPieges(Level level) {
        for (int y = 0; y < level.getHeight(); y++) {
            for (int x = 0; x < level.getWidth(); x++) {
                Element e = level.getElement(x, y);
                if (e instanceof Piege) {
                    level.removeElement(e);
                }
            }
        }
    }

    /** Tue tous les chats du niveau. */
    public static void neutraliserChats(Level level) {
        for (Chat c : level.getChats()) {
            c.setPointsDeVie(0);
        }
    }

    /** Compte les éléments d'un type donné dans le niveau. */
    public static int compter(Level level, Class<?> type) {
        int n = 0;
        for (int y = 0; y < level.getHeight(); y++) {
            for (int x = 0; x < level.getWidth(); x++) {
                if (type.isInstance(level.getElement(x, y))) {
                    n++;
                }
            }
        }
        return n;
    }

    /** Position du premier élément d'un type donné, ou null. */
    public static Position trouver(Level level, Class<?> type) {
        for (int y = 0; y < level.getHeight(); y++) {
            for (int x = 0; x < level.getWidth(); x++) {
                if (type.isInstance(level.getElement(x, y))) {
                    return new Position(x, y);
                }
            }
        }
        return null;
    }

    /**
     * Parcours en largeur indépendant de RechercheChemin : cases atteignables depuis (sx, sy)
     * sans traverser de mur. Une porte est atteignable (on peut s'y poser) mais on ne la franchit pas.
     */
    public static boolean[][] accessibles(Level level, int sx, int sy) {
        boolean[][] vu = new boolean[level.getWidth()][level.getHeight()];
        java.util.ArrayDeque<int[]> file = new java.util.ArrayDeque<>();
        vu[sx][sy] = true;
        file.add(new int[] { sx, sy });
        int[][] dirs = { {1, 0}, {-1, 0}, {0, 1}, {0, -1} };
        while (!file.isEmpty()) {
            int[] c = file.poll();
            Element courant = level.getElement(c[0], c[1]);
            if (courant instanceof Porte) {
                continue; // on ne ressort pas d'une porte
            }
            for (int[] d : dirs) {
                int nx = c[0] + d[0];
                int ny = c[1] + d[1];
                if (!level.estDansLaCarte(nx, ny) || vu[nx][ny]) {
                    continue;
                }
                if (level.getElement(nx, ny) instanceof Mur) {
                    continue;
                }
                vu[nx][ny] = true;
                file.add(new int[] { nx, ny });
            }
        }
        return vu;
    }
}
