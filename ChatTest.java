import static org.junit.jupiter.api.Assertions.*;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires de la classe {@link Chat}.
 * @author Tom
 */
public class ChatTest {

    private Labyrinthe jeu;
    private Level level;
    private Souris jerry;

    @BeforeEach
    void setUp() {
        jeu = new Labyrinthe(new Random(1));
        level = jeu.getLevelActuel();
        OutilsTest.viderObjets(level);
        jerry = jeu.getSouris(); // en (1,1) dans le niveau 1
    }

    private Chat chatEn(int x, int y, double tirage) {
        Chat c = new Chat("Tom", 3, x, y);
        c.setRandom(OutilsTest.aleaFixe(tirage));
        level.ajouterChat(c);
        return c;
    }

    // testConstructeurs() : force par défaut = 1, force donnée respectée, validations héritées
    @Test
    void testConstructeurs() {
        assertEquals(1, new Chat("Tom", 3, 0, 0).getForce());
        assertEquals(2, new Chat("Sylvestre", 4, 0, 0, 2).getForce());
        assertThrows(IllegalArgumentException.class, () -> new Chat("", 3, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Chat("Tom", -1, 0, 0));
    }

    // testSetForce() : setForce modifie la force
    @Test
    void testSetForce() {
        Chat c = new Chat("Tom", 3, 0, 0);
        c.setForce(4);
        assertEquals(4, c.getForce());
    }

    // testFatigueEtRepos() : fatigue au départ false, Fatigue() -> true, Repos() -> false
    @Test
    void testFatigueEtRepos() {
        Chat c = new Chat("Tom", 3, 0, 0);
        assertFalse(c.estFatigue());
        assertTrue(c.Fatigue());
        assertTrue(c.estFatigue());
        assertFalse(c.Repos());
        assertFalse(c.estFatigue());
    }

    // testAttaquerInflige() : attaquer retire "force" PV à la souris et fatigue le chat
    @Test
    void testAttaquerInflige() {
        Chat c = new Chat("Sylvestre", 4, 0, 0, 2);
        c.attaquer(jerry);
        assertEquals(3, jerry.getPointsDeVie());
        assertTrue(c.estFatigue());
    }

    // testAttaqueEquivalentAAttaquer() : Attaque(souris) (nom utilisé par Labyrinthe) fait la même chose
    @Test
    void testAttaqueEquivalentAAttaquer() {
        Chat c = new Chat("Tom", 3, 0, 0);
        c.Attaque(jerry);
        assertEquals(4, jerry.getPointsDeVie());
        assertTrue(c.estFatigue());
    }

    // testAttaqueTropForte() : une force supérieure aux PV laisse la souris à 0 PV (jamais négatif)
    @Test
    void testAttaqueTropForte() {
        Chat c = new Chat("Tom", 3, 0, 0, 10);
        c.attaquer(jerry);
        assertEquals(0, jerry.getPointsDeVie());
        assertFalse(jerry.estVivant());
    }

    // testAttaqueSourisMorte() : attaquer une souris déjà morte ne change rien
    @Test
    void testAttaqueSourisMorte() {
        jerry.setPointsDeVie(0);
        new Chat("Tom", 3, 0, 0).attaquer(jerry);
        assertEquals(0, jerry.getPointsDeVie());
    }

    // testAttaquerUnAutreChat() : un chat n'attaque que les souris (aucun effet sur un autre chat, pas de fatigue)
    @Test
    void testAttaquerUnAutreChat() {
        Chat a = new Chat("A", 3, 0, 0);
        Chat b = new Chat("B", 3, 1, 1);
        a.attaquer(b);
        assertEquals(3, b.getPointsDeVie());
        assertFalse(a.estFatigue());
    }

    // testAvanceUneCase() : tirage "une case" -> le chat se rapproche d'un pas
    @Test
    void testAvanceUneCase() {
        Chat c = chatEn(4, 1, OutilsTest.TIRAGE_UNE_CASE);
        c.poursuivre(jerry, jeu);
        assertEquals(3, c.getxPosition());
        assertEquals(1, c.getyPosition());
    }

    // testAvanceDeuxCases() : tirage "deux cases" -> le chat se rapproche de deux pas
    @Test
    void testAvanceDeuxCases() {
        Chat c = chatEn(5, 1, OutilsTest.TIRAGE_DEUX_CASES);
        c.poursuivre(jerry, jeu);
        assertEquals(3, c.getxPosition());
        assertEquals(1, c.getyPosition());
        assertEquals(5, jerry.getPointsDeVie());
    }

    // testImmobile() : tirage "immobile" -> le chat ne bouge pas
    @Test
    void testImmobile() {
        Chat c = chatEn(5, 1, OutilsTest.TIRAGE_IMMOBILE);
        c.poursuivre(jerry, jeu);
        assertEquals(5, c.getxPosition());
        assertEquals(1, c.getyPosition());
    }

    // testImmobileAdjacentNAttaquePas() : immobile, même collé à la souris, il n'attaque pas
    @Test
    void testImmobileAdjacentNAttaquePas() {
        Chat c = chatEn(2, 1, OutilsTest.TIRAGE_IMMOBILE);
        c.poursuivre(jerry, jeu);
        assertEquals(5, jerry.getPointsDeVie());
        assertFalse(c.estFatigue());
    }

    // testAttaqueQuandAdjacent() : chat voisin avec tirage "une case" -> il attaque au lieu d'avancer
    @Test
    void testAttaqueQuandAdjacent() {
        Chat c = chatEn(2, 1, OutilsTest.TIRAGE_UNE_CASE);
        c.poursuivre(jerry, jeu);
        assertEquals(4, jerry.getPointsDeVie());
        assertTrue(c.estFatigue());
        assertEquals(2, c.getxPosition());
        assertEquals(1, c.getyPosition());
    }

    // testDeuxCasesAvancePuisAttaque() : à 2 cases de distance, tirage "deux cases" -> avance puis attaque
    @Test
    void testDeuxCasesAvancePuisAttaque() {
        Chat c = chatEn(3, 1, OutilsTest.TIRAGE_DEUX_CASES);
        c.poursuivre(jerry, jeu);
        assertEquals(2, c.getxPosition());
        assertEquals(4, jerry.getPointsDeVie());
        assertTrue(c.estFatigue());
    }

    // testDeuxCasesAdjacentUneSeuleAttaque() : déjà voisin avec tirage "deux cases" -> une seule attaque (pas deux)
    @Test
    void testDeuxCasesAdjacentUneSeuleAttaque() {
        Chat c = chatEn(2, 1, OutilsTest.TIRAGE_DEUX_CASES);
        c.poursuivre(jerry, jeu);
        assertEquals(4, jerry.getPointsDeVie());
    }

    // testReposApresAttaque() : après une attaque, le chat saute un tour puis réattaque au suivant
    @Test
    void testReposApresAttaque() {
        Chat c = chatEn(2, 1, OutilsTest.TIRAGE_UNE_CASE);
        c.poursuivre(jerry, jeu); // attaque : 4 PV
        c.poursuivre(jerry, jeu); // repos
        assertEquals(4, jerry.getPointsDeVie());
        assertFalse(c.estFatigue());
        c.poursuivre(jerry, jeu); // attaque de nouveau : 3 PV
        assertEquals(3, jerry.getPointsDeVie());
    }

    // testChatFatigueNeBougePas() : un chat fatigué loin de la souris ne bouge pas ce tour-là
    @Test
    void testChatFatigueNeBougePas() {
        Chat c = chatEn(5, 1, OutilsTest.TIRAGE_UNE_CASE);
        c.Fatigue();
        c.poursuivre(jerry, jeu);
        assertEquals(5, c.getxPosition());
        assertFalse(c.estFatigue());
        c.poursuivre(jerry, jeu);
        assertEquals(4, c.getxPosition());
    }

    // testChatMortNeBougePasEtNAttaquePas() : un chat mort ne fait rien
    @Test
    void testChatMortNeBougePasEtNAttaquePas() {
        Chat loin = chatEn(5, 1, OutilsTest.TIRAGE_UNE_CASE);
        loin.setPointsDeVie(0);
        loin.poursuivre(jerry, jeu);
        assertEquals(5, loin.getxPosition());

        Chat proche = chatEn(2, 1, OutilsTest.TIRAGE_UNE_CASE);
        proche.setPointsDeVie(0);
        proche.poursuivre(jerry, jeu);
        assertEquals(5, jerry.getPointsDeVie());
    }

    // testChatSurLaCaseDeLaSouris() : chat déjà sur la même case que la souris -> ne bouge pas, n'attaque pas
    @Test
    void testChatSurLaCaseDeLaSouris() {
        Chat c = chatEn(1, 1, OutilsTest.TIRAGE_UNE_CASE);
        c.poursuivre(jerry, jeu);
        assertEquals(1, c.getxPosition());
        assertEquals(1, c.getyPosition());
        assertEquals(5, jerry.getPointsDeVie());
    }

    // testAucunCheminPossible() : souris inaccessible (coin entouré de murs) -> le chat reste sur place
    @Test
    void testAucunCheminPossible() {
        jerry.setPosition(0, 0);
        Chat c = chatEn(5, 1, OutilsTest.TIRAGE_DEUX_CASES);
        c.poursuivre(jerry, jeu);
        assertEquals(5, c.getxPosition());
        assertEquals(1, c.getyPosition());
        assertEquals(5, jerry.getPointsDeVie());
    }

    // testChatNeTraverseNiMursNiPorteEtNeMarchePasSurLaSouris() :
    // sur 300 tours aléatoires, le chat reste sur des cases libres, avance d'au plus 2 cases par tour
    // et ne se pose jamais sur la souris
    @Test
    void testTrajetValide() {
        Chat c = new Chat("Tom", 3, 8, 7);
        c.setRandom(new Random(7));
        level.ajouterChat(c);
        for (int tour = 0; tour < 300; tour++) {
            int ax = c.getxPosition();
            int ay = c.getyPosition();
            c.poursuivre(jerry, jeu);
            int pas = Math.abs(c.getxPosition() - ax) + Math.abs(c.getyPosition() - ay);
            assertTrue(pas <= 2, "Le chat a avancé de " + pas + " cases");
            Element e = level.getElement(c.getxPosition(), c.getyPosition());
            assertFalse(e instanceof Mur || e instanceof Porte, "Chat sur un mur ou une porte");
            assertFalse(c.getxPosition() == jerry.getxPosition() && c.getyPosition() == jerry.getyPosition(),
                    "Le chat est sur la souris");
        }
    }

    // testDistributionDesTirages() : sur 10 000 tours loin de la souris,
    // ~10 % immobile, ~15 % deux cases, ~75 % une case (tolérance 3 points)
    @Test
    void testDistributionDesTirages() {
        Chat c = new Chat("Tom", 3, 8, 7);
        c.setRandom(new Random(123));
        level.ajouterChat(c);
        int[] compte = new int[3];
        int essais = 10000;
        for (int i = 0; i < essais; i++) {
            c.setPosition(8, 7);
            c.Repos();
            c.poursuivre(jerry, jeu);
            int pas = Math.abs(c.getxPosition() - 8) + Math.abs(c.getyPosition() - 7);
            assertTrue(pas <= 2);
            compte[pas]++;
        }
        assertEquals(0.10, compte[0] / (double) essais, 0.03);
        assertEquals(0.75, compte[1] / (double) essais, 0.03);
        assertEquals(0.15, compte[2] / (double) essais, 0.03);
    }
}
