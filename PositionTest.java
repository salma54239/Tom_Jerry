import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires de la classe {@link Position}.
 * @author Tom
 */
public class PositionTest {

    // testCoordonnees() : vérifie que x et y contiennent les valeurs du constructeur (y compris négatives ou nulles)
    @Test
    void testCoordonnees() {
        Position p = new Position(3, 4);
        assertEquals(3, p.x);
        assertEquals(4, p.y);
        Position n = new Position(-2, 0);
        assertEquals(-2, n.x);
        assertEquals(0, n.y);
    }

    // testEgalite() : deux positions de mêmes coordonnées sont égales, et l'égalité est réflexive et symétrique
    @Test
    void testEgalite() {
        Position a = new Position(3, 4);
        Position b = new Position(3, 4);
        assertEquals(a, a);
        assertEquals(a, b);
        assertEquals(b, a);
    }

    // testInegalite() : des coordonnées différentes (ou inversées) donnent des positions différentes
    @Test
    void testInegalite() {
        Position a = new Position(3, 4);
        assertNotEquals(a, new Position(3, 5));
        assertNotEquals(a, new Position(4, 4));
        assertNotEquals(a, new Position(4, 3));
    }

    // testEgaliteAvecNullOuAutreType() : equals ne plante pas et renvoie false avec null ou un autre type
    @Test
    void testEgaliteAvecNullOuAutreType() {
        Position a = new Position(1, 1);
        assertNotEquals(null, a);
        assertNotEquals("(1, 1)", a);
        assertNotEquals(Integer.valueOf(1), a);
    }

    // testHashCodeCoherent() : deux positions égales ont le même hashCode
    @Test
    void testHashCodeCoherent() {
        assertEquals(new Position(7, 9).hashCode(), new Position(7, 9).hashCode());
        assertEquals(new Position(-3, -5).hashCode(), new Position(-3, -5).hashCode());
    }

    // testUtilisableDansUnSetEtUneMap() : une Position fonctionne comme clé de HashSet/HashMap (utilisé par le BFS)
    @Test
    void testUtilisableDansUnSetEtUneMap() {
        Set<Position> set = new HashSet<>();
        set.add(new Position(1, 2));
        set.add(new Position(1, 2));
        set.add(new Position(2, 1));
        assertEquals(2, set.size());
        assertTrue(set.contains(new Position(2, 1)));
        assertFalse(set.contains(new Position(0, 0)));

        Map<Position, String> map = new HashMap<>();
        map.put(new Position(5, 5), "a");
        assertEquals("a", map.get(new Position(5, 5)));
        assertNull(map.get(new Position(5, 6)));
    }

    // testToString() : format "(x, y)"
    @Test
    void testToString() {
        assertEquals("(3, 4)", new Position(3, 4).toString());
        assertEquals("(-1, 0)", new Position(-1, 0).toString());
    }
}
