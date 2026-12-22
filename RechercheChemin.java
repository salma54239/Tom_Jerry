import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

/**
 * Recherche de chemin utilisée par les chats pour poursuivre Jerry.
 * @author Tom
 * @version 4.0
 * @since 1.0
 */
public class RechercheChemin {

    /**
     * Calcule le plus court chemin entre deux cases du niveau en cours
     * grâce à un parcours en largeur (BFS). Les déplacements se font dans
     * les quatre directions ; les murs et les portes sont infranchissables.
     *
     * <p>Auteur : Tom
     * @param labyrinthe jeu dont on utilise le niveau actuel
     * @param depart case de départ
     * @param arrivee case à atteindre
     * @return liste des positions de {@code depart} à {@code arrivee} (inclus),
     *         ou une liste vide si aucun chemin n'existe
     */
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
