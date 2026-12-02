import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PorteTest {

    private Souris jerry;
    private Porte porte;

    @BeforeEach
    void setUp() {
        jerry = new Souris("Jerry", 5, 0, 0, 0);
        porte = new Porte(9, 8, 3);
    }
// testEtatInitialFerme() : vérifie que la porte a le symbole 'D', qu'elle est fermée au départ (estOuverte() == false) et bloquée sans clé
    @Test
    void testEtatInitialFerme() {
        assertEquals('D', porte.getSymbole());
        assertFalse(porte.estOuverte());
        assertFalse(porte.estTraversable(jerry));
    }
// testBloqueeSiPasAssezDeCles() : vérifie qu'avec 2 clés sur 3 requises, la porte reste fermée et non traversable
    @Test
    void testBloqueeSiPasAssezDeCles() {
        jerry.GrabKey();
        jerry.GrabKey(); // 2 clés sur 3
        assertFalse(porte.estTraversable(jerry));
        assertFalse(porte.estOuverte());
    }
// testBloqueeSiPasAssezDeCles() : vérifie qu'avec 2 clés sur 3 requises, la porte reste fermée et non traversable.
    @Test
    void testOuvertureAvecBonNombreDeCles() {
        jerry.GrabKey();
        jerry.GrabKey();
        jerry.GrabKey(); // 3 clés
        assertTrue(porte.estTraversable(jerry));
        assertTrue(porte.estOuverte());
    }
// testOuvertureAvecBonNombreDeCles() : vérifie qu'avec 3 clés, estTraversable(jerry) ouvre automatiquement la porte et renvoie true
    @Test
    void testInteragirOuvreLaPorte() {
        jerry.GrabKey();
        jerry.GrabKey();
        jerry.GrabKey();
        porte.interagir(jerry);
        assertTrue(porte.estOuverte());
    }
// testOuvrirManuellement() : vérifie que la méthode ouvrir() rend la porte ouverte et traversable même sans clé.
    @Test
    void testOuvrirManuellement() {
        porte.ouvrir();
        assertTrue(porte.estOuverte());
        assertTrue(porte.estTraversable(jerry));
    }
}