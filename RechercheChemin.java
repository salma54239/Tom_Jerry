import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class RechercheChemin {

    // Plus court chemin (BFS) entre deux cases du level en cours.
    // Renvoie la liste des positions depart -> arrivee, ou une liste vide si aucun chemin.
    public static List<Position> trouverChemin(Labyrinthe labyrinthe, Position depart, Position arrivee) {
        Level level = labyrinthe.getLevelActuel();

        Queue<Position> file = new ArrayDeque<>();
        Map<Position, Position> parent = new HashMap<>();

        file.add(depart);
        parent.put(depart, null);

        int[][] directions = { {1, 0}, {-1, 0}, {0, 1}, {0, -1} };

        while (!file.isEmpty()) {
            Position courante = file.poll();

            if (courante.equals(arrivee)) {
                List<Position> chemin = new ArrayList<>();
                for (Position p = courante; p != null; p = parent.get(p)) {
                    chemin.add(p);
                }
                Collections.reverse(chemin);
                return chemin;
            }

            for (int[] d : directions) {
                Position voisine = new Position(courante.x + d[0], courante.y + d[1]);

                if (parent.containsKey(voisine)) {
                    continue;
                }
                if (!level.estDansLaCarte(voisine.x, voisine.y)) {
                    continue;
                }

                // Le chat ne traverse ni les murs ni la porte
                Element e = level.getElement(voisine.x, voisine.y);
                if (e instanceof Mur || e instanceof Porte) {
                    continue;
                }

                parent.put(voisine, courante);
                file.add(voisine);
            }
        }

        return new ArrayList<>();
    }
}