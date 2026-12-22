import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires de la classe {@link Piege}.
 * @author Djamel
 */
public class PiegeTest {

    private Souris jerry;

    @BeforeEach
    void setUp() {
        jerry = new Souris("Jerry", 5, 0, 0, 0);
    }

    // testSymboleEtTraversabilite() : symbole 'X' et case traversable (on marche dessus)
    @Test
    void testSymboleEtTraversabilite() {
        Piege piege = new Piege(2, 2, 1);
        assertEquals('X', piege.getSymbole());
        assertTrue(piege.estTraversable(jerry));
    }

    // testDegatsSimples() : un piège de 1 dégât retire 1 PV
    @Test
    void testDegatsSimples() {
        new Piege(2, 2, 1).interagir(jerry);
        assertEquals(4, jerry.getPointsDeVie());
    }

    // testDegatsMultiples() : un piège de 3 dégâts retire 3 PV
    @Test
    void testDegatsMultiples() {
        new Piege(2, 2, 3).interagir(jerry);
        assertEquals(2, jerry.getPointsDeVie());
    }

    // testDegatsNuls() : un piège de 0 dégât ne fait rien
    @Test
    void testDegatsNuls() {
        new Piege(2, 2, 0).interagir(jerry);
        assertEquals(5, jerry.getPointsDeVie());
    }

    // testPiegesCumules() : plusieurs pièges s'additionnent
    @Test
    void testPiegesCumules() {
        new Piege(1, 1, 1).interagir(jerry);
        new Piege(2, 2, 2).interagir(jerry);
        assertEquals(2, jerry.getPointsDeVie());
    }

    // testPiegeMortel() : un piège qui dépasse les PV restants tue la souris et laisse 0 PV (jamais négatif)
    @Test
    void testPiegeMortel() {
        jerry.subirDegats(4); // 1 PV
        new Piege(2, 2, 3).interagir(jerry);
        assertFalse(jerry.estVivant());
        assertEquals(0, jerry.getPointsDeVie());
    }
}
