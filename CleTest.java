import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires de la classe {@link Cle}.
 * @author Georges
 */
public class CleTest {

    private Souris jerry;
    private Cle cle;

    @BeforeEach
    void setUp() {
        jerry = new Souris("Jerry", 5, 0, 0, 0);
        cle = new Cle(3, 3);
    }
// TestSymboleEtTraversabilite() : vérifie que le symbole est 'K' et que la souris peut marcher sur la case
    @Test
    void testSymboleEtTraversabilite() {
        assertEquals('K', cle.getSymbole());
        assertTrue(cle.estTraversable(jerry));
    }
//  testRamasserUneCle() : vérifie qu'après interagir(jerry), le compteur de clés de Jerry augmente de 1
    @Test
    void testRamasserUneCle() {
        cle.interagir(jerry);
        assertEquals(1, jerry.getCles());
    }
// testRamasserPlusieursCles() : vérifie que le ramassage s'accumule correctement (1, 2, 3 clés)
    @Test
    void testRamasserPlusieursCles() {
        cle.interagir(jerry);
        cle.interagir(jerry);
        cle.interagir(jerry);
        assertEquals(3, jerry.getCles());
    }
}