import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires de la classe {@link Element}.
 * @author Djamel
 */
public class ElementTest {
// testPositionInitiale() : vérifie que getX() et getY() renvoient bien les coordonnées passées au constructeur.
    @Test
    void testPositionInitiale() {
        Element elem = new Cle(2, 4);
        assertEquals(2, elem.getX());
        assertEquals(4, elem.getY());
    }
// testChangerPosition() : vérifie que setPosition(x, y) met bien à jour les coordonnées de l'élément.
    @Test
    void testChangerPosition() {
        Element elem = new Cle(2, 4);
        elem.setPosition(7, 9);
        assertEquals(7, elem.getX());
        assertEquals(9, elem.getY());
    }
// testTraversableParDefaut() : vérifie qu'un élément standard renvoie true pour estTraversable(souris)
    @Test
    void testTraversableParDefaut() {
        Souris jerry = new Souris("Jerry", 5, 0, 0, 0);
        Element elem = new Cle(2, 4);
        assertTrue(elem.estTraversable(jerry));
    }
}