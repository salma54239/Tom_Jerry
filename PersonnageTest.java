import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Teste la classe abstraite Personnage au travers de Souris.
 * @author Mohamed
 */
public class PersonnageTest {

    private Souris jerry;

    @BeforeEach
    void setUp() {
        jerry = new Souris("Jerry", 5, 2, 3, 0);
    }

    // testConstructeur() : vérifie nom, PV (= PV max au départ) et position initiale
    @Test
    void testConstructeur() {
        assertEquals("Jerry", jerry.getNom());
        assertEquals(5, jerry.getPointsDeVie());
        assertEquals(5, jerry.getPointsDeVieMax());
        assertEquals(2, jerry.getxPosition());
        assertEquals(3, jerry.getyPosition());
        assertEquals(2, jerry.getXPosition());
        assertEquals(3, jerry.getYPosition());
        assertTrue(jerry.estVivant());
    }

    // testNomInvalide() : un nom null ou vide est refusé par le constructeur
    @Test
    void testNomInvalide() {
        assertThrows(IllegalArgumentException.class, () -> new Souris(null, 5, 0, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Souris("", 5, 0, 0, 0));
    }

    // testPVMaxNegatifRefuse() : des PV max négatifs sont refusés
    @Test
    void testPVMaxNegatifRefuse() {
        assertThrows(IllegalArgumentException.class, () -> new Souris("X", -1, 0, 0, 0));
    }

    // testPVMaxZero() : 0 PV max est accepté, mais le personnage naît mort
    @Test
    void testPVMaxZero() {
        Souris s = new Souris("X", 0, 0, 0, 0);
        assertEquals(0, s.getPointsDeVie());
        assertFalse(s.estVivant());
    }

    // testDeplacer() : deplacer ajoute dx/dy (positifs, négatifs ou nuls) à la position
    @Test
    void testDeplacer() {
        jerry.deplacer(1, 0);
        assertEquals(3, jerry.getxPosition());
        assertEquals(3, jerry.getyPosition());
        jerry.deplacer(-2, -1);
        assertEquals(1, jerry.getxPosition());
        assertEquals(2, jerry.getyPosition());
        jerry.deplacer(0, 0);
        assertEquals(1, jerry.getxPosition());
        assertEquals(2, jerry.getyPosition());
    }

    // testSetPosition() : setPosition, setXPosition et setYPosition modifient les coordonnées
    @Test
    void testSetPosition() {
        jerry.setPosition(8, 9);
        assertEquals(8, jerry.getxPosition());
        assertEquals(9, jerry.getyPosition());
        jerry.setXPosition(1);
        jerry.setYPosition(2);
        assertEquals(1, jerry.getXPosition());
        assertEquals(2, jerry.getYPosition());
    }

    // testSubirDegats() : les dégâts diminuent les PV
    @Test
    void testSubirDegats() {
        jerry.subirDegats(2);
        assertEquals(3, jerry.getPointsDeVie());
        assertTrue(jerry.estVivant());
    }

    // testSubirDegatsNulsOuNegatifs() : 0 ou négatif est ignoré (ne soigne pas)
    @Test
    void testSubirDegatsNulsOuNegatifs() {
        jerry.subirDegats(0);
        assertEquals(5, jerry.getPointsDeVie());
        jerry.subirDegats(-3);
        assertEquals(5, jerry.getPointsDeVie());
    }

    // testSubirDegatsMortels() : des dégâts exacts ou excessifs amènent à 0 PV, jamais en dessous
    @Test
    void testSubirDegatsMortels() {
        jerry.subirDegats(5);
        assertEquals(0, jerry.getPointsDeVie());
        assertFalse(jerry.estVivant());

        Souris autre = new Souris("Autre", 5, 0, 0, 0);
        autre.subirDegats(100);
        assertEquals(0, autre.getPointsDeVie());
        assertFalse(autre.estVivant());
    }

    // testSoigner() : le soin augmente les PV
    @Test
    void testSoigner() {
        jerry.subirDegats(3);
        jerry.soigner(2);
        assertEquals(4, jerry.getPointsDeVie());
    }

    // testSoignerPlafonne() : le soin ne dépasse jamais les PV max
    @Test
    void testSoignerPlafonne() {
        jerry.subirDegats(1);
        jerry.soigner(100);
        assertEquals(5, jerry.getPointsDeVie());
    }

    // testSoignerNulOuNegatif() : un soin nul ou négatif est ignoré
    @Test
    void testSoignerNulOuNegatif() {
        jerry.subirDegats(2);
        jerry.soigner(0);
        jerry.soigner(-4);
        assertEquals(3, jerry.getPointsDeVie());
    }

    // testSoignerUnMortSansEffet() : on ne ressuscite pas un personnage mort
    @Test
    void testSoignerUnMortSansEffet() {
        jerry.subirDegats(5);
        jerry.soigner(3);
        assertEquals(0, jerry.getPointsDeVie());
        assertFalse(jerry.estVivant());
    }

    // testSetPointsDeVie() : valeur valide acceptée, négative refusée
    @Test
    void testSetPointsDeVie() {
        jerry.setPointsDeVie(2);
        assertEquals(2, jerry.getPointsDeVie());
        jerry.setPointsDeVie(0);
        assertFalse(jerry.estVivant());
        assertThrows(IllegalArgumentException.class, () -> jerry.setPointsDeVie(-1));
    }

    // testSetNom() : nom valide accepté, null ou vide refusé (et l'ancien nom est conservé)
    @Test
    void testSetNom() {
        jerry.setNom("Mickey");
        assertEquals("Mickey", jerry.getNom());
        assertThrows(IllegalArgumentException.class, () -> jerry.setNom(null));
        assertThrows(IllegalArgumentException.class, () -> jerry.setNom(""));
        assertEquals("Mickey", jerry.getNom());
    }

    // testAttaquerParDefautSansEffet() : l'attaque d'un Personnage quelconque (Souris) ne fait rien
    @Test
    void testAttaquerParDefautSansEffet() {
        Souris autre = new Souris("Autre", 5, 0, 0, 0);
        jerry.attaquer(autre);
        assertEquals(5, autre.getPointsDeVie());
        assertEquals(5, jerry.getPointsDeVie());
    }
}
