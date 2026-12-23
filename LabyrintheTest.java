import static org.junit.jupiter.api.Assertions.*;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires de la classe {@link Labyrinthe}.
 * @author Salma
 */
public class LabyrintheTest {

    private Labyrinthe jeu;
    private Level level;
    private Souris jerry;

    @BeforeEach
    void setUp() {
        jeu = new Labyrinthe(new Random(3));
        level = jeu.getLevelActuel();
        OutilsTest.viderObjets(level); // niveau 1 sans clés : terrain neutre pour les tests
        jerry = jeu.getSouris();       // en (1,1)
    }

    private Chat chatEn(int x, int y, double tirage) {
        Chat c = new Chat("Tom", 3, x, y);
        c.setRandom(OutilsTest.aleaFixe(tirage));
        level.ajouterChat(c);
        return c;
    }

    private void allerAuDernierNiveau() {
        jeu.levelSuivant();
        jeu.levelSuivant();
        jeu.levelSuivant();
        level = jeu.getLevelActuel();
        OutilsTest.viderObjets(level);
        OutilsTest.neutraliserChats(level);
    }

    // ---------- État initial ----------

    // testEtatInitial() : Jerry (5 PV, 0 clé) en (1,1) au niveau 1, partie ni gagnée ni perdue
    @Test
    void testEtatInitial() {
        assertEquals("Jerry", jerry.getNom());
        assertEquals(5, jerry.getPointsDeVie());
        assertEquals(0, jerry.getCles());
        assertEquals(1, jerry.getxPosition());
        assertEquals(1, jerry.getyPosition());
        assertEquals(1, jeu.getLevelActuel().getNumero());
        assertFalse(jeu.estGagne());
        assertFalse(jeu.estPerdu());
    }

    // testTaillesMaximales() : le plus grand niveau (4) fait 17 x 15
    @Test
    void testTaillesMaximales() {
        assertEquals(17, jeu.getLargeurMax());
        assertEquals(15, jeu.getHauteurMax());
    }

    // ---------- Déplacements ----------

    // testDeplacementLibre() : déplacement valide -> message vide, position mise à jour
    @Test
    void testDeplacementLibre() {
        assertEquals("", jeu.jouerTour(1, 0));
        assertEquals(2, jerry.getxPosition());
        assertEquals(1, jerry.getyPosition());
        assertEquals("", jeu.jouerTour(-1, 0));
        assertEquals(1, jerry.getxPosition());
    }

    // testMurBloque() : le mur bloque, avec message, sans bouger
    @Test
    void testMurBloque() {
        assertEquals("Impossible : il y a un mur", jeu.jouerTour(-1, 0));
        assertEquals("Impossible : il y a un mur", jeu.jouerTour(0, -1));
        assertEquals(1, jerry.getxPosition());
        assertEquals(1, jerry.getyPosition());
    }

    // testHorsCarte() : sortir de la carte (4 côtés) est refusé avec message
    @Test
    void testHorsCarte() {
        jerry.setPosition(0, 0);
        assertEquals("Impossible : hors de la carte", jeu.jouerTour(-1, 0));
        assertEquals("Impossible : hors de la carte", jeu.jouerTour(0, -1));
        jerry.setPosition(9, 9);
        assertEquals("Impossible : hors de la carte", jeu.jouerTour(1, 0));
        assertEquals("Impossible : hors de la carte", jeu.jouerTour(0, 1));
        assertEquals(9, jerry.getxPosition());
        assertEquals(9, jerry.getyPosition());
    }

    // ---------- Portes et changement de niveau ----------

    // testPorteFermeeSansAssezDeCles() : 0 ou 2 clés sur 3 -> la porte reste fermée avec message
    @Test
    void testPorteFermeeSansAssezDeCles() {
        jerry.setPosition(8, 8);
        assertEquals("La porte est fermée : il faut 3 clés", jeu.jouerTour(1, 0));
        jerry.setNombreclé(2);
        assertEquals("La porte est fermée : il faut 3 clés", jeu.jouerTour(1, 0));
        assertEquals(8, jerry.getxPosition());
        assertEquals(1, jeu.getLevelActuel().getNumero());
    }

    // testPorteOuverteAvecTroisCles() : avec 3 clés, on franchit la porte -> niveau 2, départ (1,1), clés à 0
    @Test
    void testPorteOuverteAvecTroisCles() {
        jerry.setPosition(8, 8);
        jerry.setNombreclé(3);
        assertEquals("", jeu.jouerTour(1, 0));
        assertEquals(2, jeu.getLevelActuel().getNumero());
        assertEquals(1, jerry.getxPosition());
        assertEquals(1, jerry.getyPosition());
        assertEquals(0, jerry.getCles());
        assertFalse(jeu.estGagne());
    }

    // testPlusDeTroisClesSuffit() : 4 clés ouvrent aussi la porte
    @Test
    void testPlusDeTroisClesSuffit() {
        jerry.setPosition(8, 8);
        jerry.setNombreclé(4);
        jeu.jouerTour(1, 0);
        assertEquals(2, jeu.getLevelActuel().getNumero());
    }

    // testLevelSuivant() : levelSuivant replace Jerry au départ du niveau suivant et remet les clés à 0
    @Test
    void testLevelSuivant() {
        jerry.setNombreclé(2);
        jerry.setPosition(5, 5);
        jeu.levelSuivant();
        assertEquals(2, jeu.getLevelActuel().getNumero());
        assertEquals(1, jerry.getxPosition());
        assertEquals(1, jerry.getyPosition());
        assertEquals(0, jerry.getCles());
    }

    // testLevelSuivantBorne() : on ne dépasse jamais le niveau 4
    @Test
    void testLevelSuivantBorne() {
        for (int i = 0; i < 10; i++) {
            jeu.levelSuivant();
        }
        assertEquals(4, jeu.getLevelActuel().getNumero());
    }

    // testVictoire() : franchir la porte du niveau 4 avec 3 clés gagne la partie (clés remises à 0)
    @Test
    void testVictoire() {
        allerAuDernierNiveau();
        assertFalse(jeu.estGagne());
        jerry.setPosition(15, 13);
        jerry.setNombreclé(3);
        jeu.jouerTour(1, 0);
        assertTrue(jeu.estGagne());
        assertFalse(jeu.estPerdu());
        assertEquals(0, jerry.getCles());
        assertEquals(4, jeu.getLevelActuel().getNumero());
    }

    // testPasGagneAvantLaPorteDuDernierNiveau() : estGagne reste faux tant que Jerry n'est pas sur la porte ouverte
    @Test
    void testPasGagneAvantLaPorteDuDernierNiveau() {
        allerAuDernierNiveau();
        jerry.setPosition(15, 13);
        jerry.setNombreclé(2);
        assertEquals("La porte est fermée : il faut 3 clés", jeu.jouerTour(1, 0));
        assertFalse(jeu.estGagne());
    }

    // testPorteDuNiveau3SansCle() : la porte du niveau 3 s'ouvre sans clé (aucune clé requise dans ce niveau)
    @Test
    void testPorteDuNiveau3SansCle() {
        jeu.levelSuivant();
        jeu.levelSuivant();
        level = jeu.getLevelActuel();
        OutilsTest.viderObjets(level);
        OutilsTest.neutraliserChats(level);
        jerry.setPosition(14, 12);
        assertEquals("", jeu.jouerTour(1, 0));
        assertEquals(4, jeu.getLevelActuel().getNumero());
    }

    // ---------- Interactions avec les éléments ----------

    // testRamasserCle() : marcher sur une clé la ramasse et la retire de la carte
    @Test
    void testRamasserCle() {
        level.ajouterElement(new Cle(2, 1));
        jeu.jouerTour(1, 0);
        assertEquals(1, jerry.getCles());
        assertNull(level.getElement(2, 1));
    }

    // testPiegeBlesse() : un piège de 2 dégâts retire 2 PV et disparaît
    @Test
    void testPiegeBlesse() {
        level.ajouterElement(new Piege(2, 1, 2));
        jeu.jouerTour(1, 0);
        assertEquals(3, jerry.getPointsDeVie());
        assertNull(level.getElement(2, 1));
    }

    // testPiegeMortel() : un piège qui tue Jerry -> partie perdue
    @Test
    void testPiegeMortel() {
        jerry.setPointsDeVie(1);
        level.ajouterElement(new Piege(2, 1, 1));
        jeu.jouerTour(1, 0);
        assertTrue(jeu.estPerdu());
        assertEquals(0, jerry.getPointsDeVie());
    }

    // testFromageSoigne() : un fromage soigne Jerry et disparaît
    @Test
    void testFromageSoigne() {
        jerry.subirDegats(2);
        level.ajouterElement(new Fromage(2, 1, 1));
        jeu.jouerTour(1, 0);
        assertEquals(4, jerry.getPointsDeVie());
        assertNull(level.getElement(2, 1));
    }

    // testFromagePlafonne() : un gros fromage ne fait pas dépasser 5 PV
    @Test
    void testFromagePlafonne() {
        jerry.subirDegats(1);
        level.ajouterElement(new Fromage(2, 1, 3));
        jeu.jouerTour(1, 0);
        assertEquals(5, jerry.getPointsDeVie());
    }

    // testEstPerdu() : perdu seulement quand Jerry n'a plus de PV
    @Test
    void testEstPerdu() {
        assertFalse(jeu.estPerdu());
        jerry.subirDegats(4);
        assertFalse(jeu.estPerdu());
        jerry.subirDegats(1);
        assertTrue(jeu.estPerdu());
    }

    // ---------- Combat contre un chat ----------

    // testCombatContreUnChat() : viser un chat l'attaque : Jerry perd 1 PV, le chat perd 1 PV, Jerry ne bouge pas
    @Test
    void testCombatContreUnChat() {
        Chat tom = chatEn(2, 1, OutilsTest.TIRAGE_UNE_CASE);
        assertEquals("Tom te griffe ! Il reste 2 PV à Tom", jeu.jouerTour(1, 0));
        assertEquals(4, jerry.getPointsDeVie());
        assertEquals(2, tom.getPointsDeVie());
        assertEquals(1, jerry.getxPosition());
    }

    // testVaincreUnChat() : le dernier coup tue le chat, message "est vaincu"
    @Test
    void testVaincreUnChat() {
        Chat tom = chatEn(2, 1, OutilsTest.TIRAGE_UNE_CASE);
        tom.setPointsDeVie(1);
        assertEquals("Tom est vaincu !", jeu.jouerTour(1, 0));
        assertFalse(tom.estVivant());
    }

    // testTroisCoupsTuentUnChatDeTroisPV() : après la mort du chat, la case est de nouveau franchissable
    @Test
    void testTroisCoupsTuentUnChatDeTroisPV() {
        Chat tom = chatEn(2, 1, OutilsTest.TIRAGE_UNE_CASE);
        jeu.jouerTour(1, 0);
        jeu.jouerTour(1, 0);
        assertEquals("Tom est vaincu !", jeu.jouerTour(1, 0));
        assertFalse(tom.estVivant());
        assertEquals("", jeu.jouerTour(1, 0));
        assertEquals(2, jerry.getxPosition());
    }

    // testChatMortNeBloquePas() : un chat mort sur la case visée ne bloque pas Jerry
    @Test
    void testChatMortNeBloquePas() {
        Chat tom = chatEn(2, 1, OutilsTest.TIRAGE_UNE_CASE);
        tom.setPointsDeVie(0);
        assertEquals("", jeu.jouerTour(1, 0));
        assertEquals(2, jerry.getxPosition());
    }

    // ---------- Tour des chats ----------

    // testLesChatsSApprochent() : après le déplacement de Jerry, un chat éloigné avance d'une case
    @Test
    void testLesChatsSApprochent() {
        Chat tom = chatEn(5, 1, OutilsTest.TIRAGE_UNE_CASE);
        assertEquals("", jeu.jouerTour(1, 0)); // Jerry en (2,1)
        assertEquals(4, tom.getxPosition());
        assertEquals(1, tom.getyPosition());
    }

    // testLeChatAttaqueApresLeDeplacement() : chat qui avance de 2 cases et atteint Jerry -> message d'attaque
    @Test
    void testLeChatAttaqueApresLeDeplacement() {
        Chat tom = chatEn(4, 1, OutilsTest.TIRAGE_DEUX_CASES);
        assertEquals("Tom t'attaque ! Il te reste 4 PV", jeu.jouerTour(1, 0));
        assertEquals(4, jerry.getPointsDeVie());
        assertEquals(3, tom.getxPosition());
    }

    // testDeuxChatsJamaisSurLaMemeCase() : un chat qui finirait sur la case d'un autre chat revient à sa place
    @Test
    void testDeuxChatsJamaisSurLaMemeCase() {
        Chat a = chatEn(5, 1, OutilsTest.TIRAGE_UNE_CASE);
        Chat b = chatEn(4, 1, OutilsTest.TIRAGE_UNE_CASE);
        jeu.jouerTour(1, 0); // Jerry en (2,1)
        assertEquals(5, a.getxPosition()); // a voulait aller en (4,1), occupée par b : annulé
        assertEquals(3, b.getxPosition()); // b avance normalement
    }

    // testChatsMortsNeJouentPas() : un chat mort ne bouge pas et n'attaque pas
    @Test
    void testChatsMortsNeJouentPas() {
        Chat tom = chatEn(3, 1, OutilsTest.TIRAGE_UNE_CASE);
        tom.setPointsDeVie(0);
        jeu.jouerTour(1, 0);
        assertEquals(3, tom.getxPosition());
        assertEquals(5, jerry.getPointsDeVie());
    }

    // testChatsSArretentQuandJerryMeurt() : une fois Jerry mort, les chats suivants ne jouent plus
    @Test
    void testChatsSArretentQuandJerryMeurt() {
        jerry.setPointsDeVie(1);
        Chat proche = chatEn(3, 1, OutilsTest.TIRAGE_UNE_CASE);
        Chat loin = chatEn(6, 1, OutilsTest.TIRAGE_UNE_CASE);
        assertEquals("Tom t'attaque ! Il te reste 0 PV", jeu.jouerTour(1, 0));
        assertTrue(jeu.estPerdu());
        assertEquals(3, proche.getxPosition());
        assertEquals(6, loin.getxPosition());
    }

    // testLesChatsNeJouentPasQuandLeNiveauEstTermine() : si Jerry franchit la porte, le tour des chats est sauté
    @Test
    void testLesChatsNeJouentPasQuandLeNiveauEstTermine() {
        Chat tom = chatEn(5, 7, OutilsTest.TIRAGE_UNE_CASE);
        jerry.setPosition(8, 8);
        jerry.setNombreclé(3);
        jeu.jouerTour(1, 0);
        assertEquals(2, jeu.getLevelActuel().getNumero());
        assertEquals(5, tom.getxPosition());
        assertEquals(7, tom.getyPosition());
    }

    // ---------- Robustesse ----------

    // testMarcheAleatoire() : 3000 déplacements aléatoires sur plusieurs parties -> aucune exception et invariants respectés
    @Test
    void testMarcheAleatoire() {
        int[][] dirs = { {1, 0}, {-1, 0}, {0, 1}, {0, -1} };
        for (long graine = 0; graine < 30; graine++) {
            Random alea = new Random(graine);
            Labyrinthe partie = new Labyrinthe(new Random(graine));
            Souris s = partie.getSouris();
            for (int i = 0; i < 3000 && !partie.estGagne() && !partie.estPerdu(); i++) {
                int[] d = dirs[alea.nextInt(4)];
                partie.jouerTour(d[0], d[1]);

                Level l = partie.getLevelActuel();
                String ctx = " (graine " + graine + ", tour " + i + ")";
                assertTrue(l.estDansLaCarte(s.getxPosition(), s.getyPosition()), "Jerry hors carte" + ctx);
                assertFalse(l.getElement(s.getxPosition(), s.getyPosition()) instanceof Mur, "Jerry dans un mur" + ctx);
                assertTrue(s.getPointsDeVie() >= 0, "PV négatifs" + ctx);
                assertTrue(s.getPointsDeVie() <= s.getPointsDeVieMax(), "PV au-dessus du max" + ctx);
                assertTrue(s.getCles() >= 0 && s.getCles() <= 3, "Nombre de clés incohérent" + ctx);
                assertNull(l.getChatEn(s.getxPosition(), s.getyPosition()), "Jerry sur un chat" + ctx);
                for (Chat c1 : l.getChats()) {
                    if (!c1.estVivant()) {
                        continue;
                    }
                    Element e = l.getElement(c1.getxPosition(), c1.getyPosition());
                    assertFalse(e instanceof Mur || e instanceof Porte, "Chat sur un mur/une porte" + ctx);
                    for (Chat c2 : l.getChats()) {
                        if (c1 != c2 && c2.estVivant()) {
                            assertFalse(c1.getxPosition() == c2.getxPosition() && c1.getyPosition() == c2.getyPosition(),
                                    "Deux chats superposés" + ctx);
                        }
                    }
                }
            }
        }
    }

    // ---------- Mode triche ----------

    private void activerTriche() {
        jeu = new Labyrinthe(new Random(3), true);
        level = jeu.getLevelActuel();
        OutilsTest.viderObjets(level);
        jerry = jeu.getSouris();
    }

    // testModeTricheEtatInitial() : en mode triche, Jerry commence avec 100 PV
    @Test
    void testModeTricheEtatInitial() {
        activerTriche();
        assertEquals(100, jerry.getPointsDeVie());
        assertEquals(100, jerry.getPointsDeVieMax());
        assertEquals(0, jerry.getCles());
        assertEquals(1, jeu.getLevelActuel().getNumero());
    }

    // testModeTricheDesactive() : avec triche = false, les règles normales s'appliquent
    @Test
    void testModeTricheDesactive() {
        jeu = new Labyrinthe(new Random(3), false);
        level = jeu.getLevelActuel();
        OutilsTest.viderObjets(level);
        jerry = jeu.getSouris();
        Chat tom = chatEn(2, 1, OutilsTest.TIRAGE_UNE_CASE);
        jeu.jouerTour(1, 0);
        assertEquals(5, jerry.getPointsDeVieMax());
        assertEquals(2, tom.getPointsDeVie());
    }

    // testTricheChatVaincuEnUnCoup() : un seul coup suffit, Jerry reçoit quand même un coup de griffe
    @Test
    void testTricheChatVaincuEnUnCoup() {
        activerTriche();
        Chat tom = chatEn(2, 1, OutilsTest.TIRAGE_UNE_CASE);
        assertEquals("Tom est vaincu !", jeu.jouerTour(1, 0));
        assertFalse(tom.estVivant());
        assertEquals(99, jerry.getPointsDeVie());
        assertEquals(1, jerry.getxPosition());
    }

    // testTricheFromagePlafonne() : le fromage ne fait pas dépasser 100 PV
    @Test
    void testTricheFromagePlafonne() {
        activerTriche();
        jerry.subirDegats(1);
        level.ajouterElement(new Fromage(2, 1, 3));
        jeu.jouerTour(1, 0);
        assertEquals(100, jerry.getPointsDeVie());
    }

    // testTricheNiveauSuivant() : les PV sont conservés d'un niveau à l'autre
    @Test
    void testTricheNiveauSuivant() {
        activerTriche();
        jerry.subirDegats(10);
        jeu.levelSuivant();
        assertEquals(90, jerry.getPointsDeVie());
        assertEquals(100, jerry.getPointsDeVieMax());
    }

    // testTricheClesToujoursRequises() : la triche n'ouvre pas la porte sans les 3 clés
    @Test
    void testTricheClesToujoursRequises() {
        activerTriche();
        jerry.setPosition(8, 8);
        assertEquals("La porte est fermée : il faut 3 clés", jeu.jouerTour(1, 0));
    }

    // ---------- Recommencer ----------

    // testNouvellePartieApresTriche() : une nouvelle partie normale ne garde rien de la précédente
    @Test
    void testNouvellePartieApresTriche() {
        activerTriche();
        jeu.levelSuivant();
        jerry.setNombreclé(2);

        Labyrinthe nouvelle = new Labyrinthe(new Random(3));
        assertEquals(1, nouvelle.getLevelActuel().getNumero());
        assertEquals(5, nouvelle.getSouris().getPointsDeVie());
        assertEquals(0, nouvelle.getSouris().getCles());
        assertFalse(nouvelle.estGagne());
        assertFalse(nouvelle.estPerdu());
    }
}
