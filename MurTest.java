import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires de la classe {@link Mur}.
 * @author Georges
 */
public class MurTest {

    private Souris jerry;
    private Mur mur;

    @BeforeEach
    void setUp() {
        jerry = new Souris("Jerry", 5, 0, 0, 0);
        mur = new Mur(1, 3);
    }
// testSymbole() : vérifie que le symbole du mur est bien '#'
    @Test
    void testSymbole() {
        assertEquals('#', mur.getSymbole());
    }
//testNonTraversable() : vérifie que la souris ne peut jamais traverser un mur (estTraversable renvoie false)
    @Test
    void testNonTraversable() {
        assertFalse(mur.estTraversable(jerry));
    }
// testInteragirSansEffet() : vérifie qu'interagir avec un mur ne modifie ni les PV ni les clés de la souris
    @Test
    void testInteragirSansEffet() {
        mur.interagir(jerry);
        assertEquals(5, jerry.getPointsDeVie());
        assertEquals(0, jerry.getCles());
    }
}