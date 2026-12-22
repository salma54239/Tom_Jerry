import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires de la classe {@link Souris}.
 * @author Mohamed
 */
public class SourisTest {

    private Souris jerry;

    @BeforeEach
    void setUp() {
        jerry = new Souris("Jerry", 5, 4, 4, 0);
    }

    // testClesInitiales() : le nombre de clés du constructeur est lu par getCles et getNombreclé
    @Test
    void testClesInitiales() {
        Souris s = new Souris("S", 5, 0, 0, 2);
        assertEquals(2, s.getCles());
        assertEquals(2, s.getNombreclé());
    }

    // testGrabKeyEtLoseKey() : ramasser +1, perdre -1
    @Test
    void testGrabKeyEtLoseKey() {
        jerry.GrabKey();
        jerry.GrabKey();
        assertEquals(2, jerry.getCles());
        jerry.LoseKey();
        assertEquals(1, jerry.getCles());
    }

    // testSetNombreCle() : on peut remettre le compteur à n'importe quelle valeur (ex. 0 en fin de niveau)
    @Test
    void testSetNombreCle() {
        jerry.GrabKey();
        jerry.setNombreclé(0);
        assertEquals(0, jerry.getCles());
        jerry.setNombreclé(7);
        assertEquals(7, jerry.getCles());
    }

    // testLoseLifeEtGainLife() : -1 PV puis +1 PV
    @Test
    void testLoseLifeEtGainLife() {
        jerry.LoseLife();
        assertEquals(4, jerry.getPointsDeVie());
        jerry.GainLife();
        assertEquals(5, jerry.getPointsDeVie());
    }

    // testMortParLoseLife() : après 5 pertes de vie, la souris est morte avec 0 PV
    @Test
    void testMortParLoseLife() {
        for (int i = 0; i < 5; i++) {
            jerry.LoseLife();
        }
        assertEquals(0, jerry.getPointsDeVie());
        assertFalse(jerry.estVivant());
    }

    // testLoseLifeNeDescendPasSousZero() : les PV ne deviennent jamais négatifs (comme subirDegats)
    @Test
    void testLoseLifeNeDescendPasSousZero() {
        for (int i = 0; i < 8; i++) {
            jerry.LoseLife();
        }
        assertEquals(0, jerry.getPointsDeVie());
    }

    // testGainLifeNeDepassePasLeMax() : GainLife ne dépasse pas les PV max (5)
    @Test
    void testGainLifeNeDepassePasLeMax() {
        jerry.GainLife();
        jerry.GainLife();
        assertEquals(5, jerry.getPointsDeVie());
    }

    // testMouvements() : MouvementAvant/Arriere modifient x, MouvementGauche/Droite modifient y (comportement actuel)
    @Test
    void testMouvements() {
        jerry.MouvementAvant();
        assertEquals(5, jerry.getxPosition());
        jerry.MouvementArriere();
        jerry.MouvementArriere();
        assertEquals(3, jerry.getxPosition());
        jerry.MouvementGauche();
        assertEquals(3, jerry.getyPosition());
        jerry.MouvementDroite();
        jerry.MouvementDroite();
        assertEquals(5, jerry.getyPosition());
    }

    // testToString() : la description contient le nom, les PV, la position et les clés
    @Test
    void testToString() {
        String s = jerry.toString();
        assertTrue(s.contains("Jerry"));
        assertTrue(s.contains("PointsDeVie=5"));
        assertTrue(s.contains("xPosition=4"));
        assertTrue(s.contains("yPosition=4"));
        assertTrue(s.contains("nombreclé=0"));
    }
}
