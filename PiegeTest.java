import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PiegeTest {

    private Souris jerry;

    @BeforeEach
    void setUp() {
        jerry = new Souris("Jerry", 5, 0, 0, 0);
    }
// testSymboleEtTraversabilite() : vérifie que le symbole est 'X' et que la case est traversable
    @Test
    void testSymboleEtTraversabilite() {
        Piege piege = new Piege(4, 2, 1);
        assertEquals('X', piege.getSymbole());
        assertTrue(piege.estTraversable(jerry));
    }
// testSubirDegatsPiege() : vérifie qu'un piège de 2 dégâts retire bien 2 PV à Jerry (de 5 à 3 PV)
    @Test
    void testSubirDegatsPiege() {
        Piege piege = new Piege(4, 2, 2);
        piege.interagir(jerry);
        assertEquals(3, jerry.getPointsDeVie());
        assertTrue(jerry.estVivant());
    }
// testPiegeMortel() : vérifie que si les dégâts dépassent les PV restants, Jerry tombe à 0 PV (pas de PV négatifs) et estVivant() devient false°
    @Test
    void testPiegeMortel() {
        Piege piegeMortel = new Piege(4, 2, 10);
        piegeMortel.interagir(jerry);
        assertEquals(0, jerry.getPointsDeVie());
        assertFalse(jerry.estVivant());
    }
}