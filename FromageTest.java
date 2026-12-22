import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires de la classe {@link Fromage}.
 * @author Georges
 */
public class FromageTest {

    private Souris jerry;

    @BeforeEach
    void setUp() {
        jerry = new Souris("Jerry", 5, 0, 0, 0);
    }
// testSymboleEtTraversabilite() : vérifie que le symbole est 'F' et que la case est traversable
    @Test
    void testSymboleEtTraversabilite() {
        Fromage fromage = new Fromage(5, 5, 1);
        assertEquals('F', fromage.getSymbole());
        assertTrue(fromage.estTraversable(jerry));
    }
// testSoinFromage() : vérifie qu'une souris blessée (2 PV) récupère bien ses points de vie (passe à 4 PV avec un fromage de +2
    @Test
    void testSoinFromage() {
        jerry.subirDegats(3); // Jerry tombe à 2 PV
        Fromage fromage = new Fromage(5, 5, 2);
        fromage.interagir(jerry);
        assertEquals(4, jerry.getPointsDeVie());
    }
// testPlafondPVMax() : vérifie qu'un fromage ne fait pas dépasser les pointsDeVieMax de Jerry (plafonné à 5 PV)
    @Test
    void testPlafondPVMax() {
        jerry.subirDegats(1); // Jerry est à 4 PV sur 5 max
        Fromage grosFromage = new Fromage(5, 5, 3);
        grosFromage.interagir(jerry);
        assertEquals(5, jerry.getPointsDeVie());
    }
}