import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Plan du niveau 1 utilisé ici (x vers la droite, y vers le bas) :
 * ##########
 * #........#
 * #.##.###.#
 * #.#....#.#
 * #.#.##.#.#
 * #...#..#.#
 * ###.#.##.#
 * #...#....#
 * #.#####..P
 * ##########
 *
 * @author Tom
 */
public class RechercheCheminTest {

    private Labyrinthe jeu;
    private Level level;

    @BeforeEach
    void setUp() {
        jeu = new Labyrinthe(new Random(1));
        level = jeu.getLevelActuel();
        OutilsTest.viderObjets(level);
    }

    private List<Position> chemin(int x1, int y1, int x2, int y2) {
        return RechercheChemin.trouverChemin(jeu, new Position(x1, y1), new Position(x2, y2));
    }

    // testMemeCase() : départ = arrivée -> chemin d'une seule position
    @Test
    void testMemeCase() {
        List<Position> c = chemin(1, 1, 1, 1);
        assertEquals(1, c.size());
        assertEquals(new Position(1, 1), c.get(0));
    }

    // testCaseVoisine() : deux cases voisines -> chemin de 2 positions
    @Test
    void testCaseVoisine() {
        List<Position> c = chemin(1, 1, 2, 1);
        assertEquals(2, c.size());
        assertEquals(new Position(1, 1), c.get(0));
        assertEquals(new Position(2, 1), c.get(1));
    }

    // testLigneDroite() : chemin direct sur un couloir
    @Test
    void testLigneDroite() {
        List<Position> c = chemin(1, 1, 3, 1);
        assertEquals(List.of(new Position(1, 1), new Position(2, 1), new Position(3, 1)), c);
    }

    // testContournement() : (1,1) -> (4,2) doit passer par la rangée du haut (5 positions, le plus court)
    @Test
    void testContournement() {
        List<Position> c = chemin(1, 1, 4, 2);
        assertEquals(5, c.size());
        assertEquals(new Position(4, 2), c.get(c.size() - 1));
    }

    // testArriveeSurUnMur() : aucune route vers un mur
    @Test
    void testArriveeSurUnMur() {
        assertTrue(chemin(1, 1, 0, 1).isEmpty());
        assertTrue(chemin(1, 1, 2, 2).isEmpty());
    }

    // testArriveeSurLaPorte() : le chat ne traverse ni n'atteint la porte -> aucun chemin
    @Test
    void testArriveeSurLaPorte() {
        assertTrue(chemin(1, 1, 9, 8).isEmpty());
    }

    // testHorsCarte() : arrivée hors de la carte -> aucun chemin
    @Test
    void testHorsCarte() {
        assertTrue(chemin(1, 1, 50, 50).isEmpty());
        assertTrue(chemin(1, 1, -1, 1).isEmpty());
    }

    // testDepartDansUnMur() : départ dans un mur entouré de murs -> aucun chemin
    @Test
    void testDepartDansUnMur() {
        assertTrue(chemin(0, 0, 1, 1).isEmpty());
    }

    // testZoneIsolee() : on emmure la case (1,1) -> aucun chemin vers le reste du niveau
    @Test
    void testZoneIsolee() {
        level.ajouterElement(new Mur(2, 1));
        level.ajouterElement(new Mur(1, 2));
        assertTrue(chemin(1, 1, 5, 5).isEmpty());
        assertTrue(chemin(5, 5, 1, 1).isEmpty());
    }

    // testNouveauMurAllongeLeChemin() : un mur ajouté force un détour (plus long, sans passer par le mur)
    @Test
    void testNouveauMurAllongeLeChemin() {
        level.ajouterElement(new Mur(2, 1));
        List<Position> c = chemin(1, 1, 3, 1);
        assertFalse(c.isEmpty());
        assertTrue(c.size() > 3);
        assertFalse(c.contains(new Position(2, 1)));
        assertEquals(new Position(3, 1), c.get(c.size() - 1));
    }

    // testObjetsEtChatsNeBloquentPas() : clés, pièges, fromages et chats ne gênent pas le chemin
    @Test
    void testObjetsEtChatsNeBloquentPas() {
        level.ajouterElement(new Cle(2, 1));
        level.ajouterChat(new Chat("Tom", 3, 3, 1));
        assertEquals(3, chemin(1, 1, 3, 1).size());
    }

    // testUtiliseLeNiveauCourant() : la case (7,1) est libre au niveau 1 et un mur au niveau 2
    @Test
    void testUtiliseLeNiveauCourant() {
        assertFalse(chemin(1, 1, 7, 1).isEmpty());
        jeu.levelSuivant();
        assertTrue(chemin(1, 1, 7, 1).isEmpty());
    }

    // testCheminsValidesEtSymetriques() : depuis (1,1), chaque chemin trouvé vers une case libre est continu,
    // sans mur, et a la même longueur dans les deux sens
    @Test
    void testCheminsValidesEtSymetriques() {
        for (int y = 0; y < level.getHeight(); y++) {
            for (int x = 0; x < level.getWidth(); x++) {
                if (level.getElement(x, y) != null) {
                    continue;
                }
                List<Position> aller = chemin(1, 1, x, y);
                List<Position> retour = chemin(x, y, 1, 1);
                assertEquals(aller.size(), retour.size(), "Longueurs différentes pour (" + x + "," + y + ")");
                if (aller.isEmpty()) {
                    continue;
                }
                assertEquals(new Position(1, 1), aller.get(0));
                assertEquals(new Position(x, y), aller.get(aller.size() - 1));
                for (int i = 1; i < aller.size(); i++) {
                    Position a = aller.get(i - 1);
                    Position b = aller.get(i);
                    assertEquals(1, Math.abs(a.x - b.x) + Math.abs(a.y - b.y), "Pas non adjacent");
                    assertFalse(level.getElement(b.x, b.y) instanceof Mur, "Chemin dans un mur");
                }
            }
        }
    }
}
