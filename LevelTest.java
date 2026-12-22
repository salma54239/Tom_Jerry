import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires de la classe {@link Level}.
 * @author Jean
 */
public class LevelTest {

    private Level level;
    private Souris jerry;

    @BeforeEach
    void setUp() {
        level = new Level(7, 5, 4);
        level.setDepart(1, 1);
        jerry = new Souris("Jerry", 5, 0, 0, 0);
    }

    // ---------- Construction et accesseurs ----------

    // testConstructeur() : numéro, largeur, hauteur et liste de chats vide
    @Test
    void testConstructeur() {
        assertEquals(7, level.getNumero());
        assertEquals(5, level.getWidth());
        assertEquals(4, level.getHeight());
        assertTrue(level.getChats().isEmpty());
    }

    // testEstDansLaCarte() : bords inclus, hors limites exclus (négatifs et trop grands)
    @Test
    void testEstDansLaCarte() {
        assertTrue(level.estDansLaCarte(0, 0));
        assertTrue(level.estDansLaCarte(4, 3));
        assertFalse(level.estDansLaCarte(5, 3));
        assertFalse(level.estDansLaCarte(4, 4));
        assertFalse(level.estDansLaCarte(-1, 0));
        assertFalse(level.estDansLaCarte(0, -1));
    }

    // testAjouterRetirerElement() : getElement renvoie null sur case vide, l'élément ajouté, puis null après retrait
    @Test
    void testAjouterRetirerElement() {
        assertNull(level.getElement(2, 2));
        Cle cle = new Cle(2, 2);
        level.ajouterElement(cle);
        assertSame(cle, level.getElement(2, 2));
        assertNull(level.getElement(2, 3));
        level.removeElement(cle);
        assertNull(level.getElement(2, 2));
        level.removeElement(cle); // retirer un élément absent ne plante pas
    }

    // testGetChatEn() : seul un chat vivant est trouvé sur sa case
    @Test
    void testGetChatEn() {
        Chat tom = new Chat("Tom", 3, 2, 2);
        level.ajouterChat(tom);
        assertSame(tom, level.getChatEn(2, 2));
        assertNull(level.getChatEn(1, 2));
        tom.setPointsDeVie(0);
        assertNull(level.getChatEn(2, 2));
        assertEquals(1, level.getChats().size());
    }

    // ---------- Placement ----------

    // testPlacerAuHasardRemplitToutesLesCasesLibres() : 8 éléments sur 8 cases libres (3x3 moins le départ),
    // sans doublon, sans case de départ, toujours dans la carte
    @Test
    void testPlacerAuHasardRemplitToutesLesCasesLibres() {
        for (long graine = 0; graine < 20; graine++) {
            Level l = new Level(1, 3, 3);
            l.setDepart(1, 1);
            Random r = new Random(graine);
            Set<Position> prises = new HashSet<>();
            for (int i = 0; i < 8; i++) {
                Cle cle = new Cle(0, 0);
                l.placerAuHasard(cle, r);
                assertTrue(l.estDansLaCarte(cle.getX(), cle.getY()));
                assertFalse(cle.getX() == 1 && cle.getY() == 1, "Élément placé sur le départ");
                assertTrue(prises.add(new Position(cle.getX(), cle.getY())), "Deux éléments sur la même case");
                assertSame(cle, l.getElement(cle.getX(), cle.getY()));
            }
            assertEquals(8, prises.size());
        }
    }

    // testPlacerAuHasardEviteLesChats() : un chat occupe une case, les éléments ne tombent pas dessus
    @Test
    void testPlacerAuHasardEviteLesChats() {
        for (long graine = 0; graine < 20; graine++) {
            Level l = new Level(1, 3, 3);
            l.setDepart(1, 1);
            l.ajouterChat(new Chat("Tom", 3, 0, 0));
            Random r = new Random(graine);
            for (int i = 0; i < 7; i++) {
                Cle cle = new Cle(0, 0);
                l.placerAuHasard(cle, r);
                assertFalse(cle.getX() == 0 && cle.getY() == 0, "Élément placé sous un chat");
            }
        }
    }

    // testPlacerChatAuHasard() : les chats vont dans le quart inférieur droit, sur des cases sans élément,
    // sans se superposer
    @Test
    void testPlacerChatAuHasard() {
        for (long graine = 0; graine < 20; graine++) {
            Level l = new Level(1, 6, 6);
            l.setDepart(1, 1);
            l.ajouterElement(new Mur(4, 4));
            Random r = new Random(graine);
            Set<Position> prises = new HashSet<>();
            for (int i = 0; i < 8; i++) { // 9 cases dans le quart, dont 1 occupée par le mur
                Chat c = new Chat("C" + i, 3, 0, 0);
                l.placerChatAuHasard(c, r);
                assertTrue(c.getxPosition() >= 3 && c.getyPosition() >= 3, "Chat hors du quart inférieur droit");
                assertFalse(c.getxPosition() == 4 && c.getyPosition() == 4, "Chat sur un mur");
                assertTrue(prises.add(new Position(c.getxPosition(), c.getyPosition())), "Deux chats superposés");
            }
            assertEquals(8, l.getChats().size());
        }
    }

    // testAjouterSouris() : la souris est placée sur le point de départ du niveau
    @Test
    void testAjouterSouris() {
        level.setDepart(3, 2);
        level.ajouterSouris(jerry);
        assertEquals(3, jerry.getxPosition());
        assertEquals(2, jerry.getyPosition());
    }

    // ---------- Interactions ----------

    // testInteragirCle() : la clé est ramassée puis retirée de la carte
    @Test
    void testInteragirCle() {
        level.ajouterElement(new Cle(2, 2));
        jerry.setPosition(2, 2);
        level.interagirAvec(jerry);
        assertEquals(1, jerry.getCles());
        assertNull(level.getElement(2, 2));
        level.interagirAvec(jerry); // plus rien : pas de double ramassage
        assertEquals(1, jerry.getCles());
    }

    // testInteragirFromage() : le fromage soigne puis disparaît
    @Test
    void testInteragirFromage() {
        level.ajouterElement(new Fromage(2, 2, 1));
        jerry.subirDegats(2);
        jerry.setPosition(2, 2);
        level.interagirAvec(jerry);
        assertEquals(4, jerry.getPointsDeVie());
        assertNull(level.getElement(2, 2));
    }

    // testInteragirPiege() : le piège blesse puis disparaît
    @Test
    void testInteragirPiege() {
        level.ajouterElement(new Piege(2, 2, 2));
        jerry.setPosition(2, 2);
        level.interagirAvec(jerry);
        assertEquals(3, jerry.getPointsDeVie());
        assertNull(level.getElement(2, 2));
    }

    // testInteragirPorteResteEnPlace() : la porte n'est pas retirée, elle s'ouvre seulement avec assez de clés
    @Test
    void testInteragirPorteResteEnPlace() {
        Porte porte = new Porte(2, 2, 2);
        level.ajouterElement(porte);
        jerry.setPosition(2, 2);
        level.interagirAvec(jerry);
        assertSame(porte, level.getElement(2, 2));
        assertFalse(porte.estOuverte());
        jerry.setNombreclé(2);
        level.interagirAvec(jerry);
        assertTrue(porte.estOuverte());
        assertSame(porte, level.getElement(2, 2));
    }

    // testInteragirMurEtCaseVide() : un mur reste en place, une case vide ne plante pas
    @Test
    void testInteragirMurEtCaseVide() {
        Mur mur = new Mur(2, 2);
        level.ajouterElement(mur);
        jerry.setPosition(2, 2);
        level.interagirAvec(jerry);
        assertSame(mur, level.getElement(2, 2));
        jerry.setPosition(3, 3);
        level.interagirAvec(jerry);
        assertEquals(5, jerry.getPointsDeVie());
        assertEquals(0, jerry.getCles());
    }

    // testNiveauTermine() : vrai seulement sur une porte OUVERTE
    @Test
    void testNiveauTermine() {
        jerry.setPosition(2, 2);
        assertFalse(level.niveauTermine(jerry)); // case vide
        level.ajouterElement(new Cle(2, 2));
        assertFalse(level.niveauTermine(jerry)); // clé
        level.removeElement(level.getElement(2, 2));
        Porte porte = new Porte(2, 2, 1);
        level.ajouterElement(porte);
        assertFalse(level.niveauTermine(jerry)); // porte fermée
        porte.ouvrir();
        assertTrue(level.niveauTermine(jerry));  // porte ouverte
    }

    // ---------- Affichage ----------

    private String capturerAffichage(Level l, Souris s) {
        PrintStream ancien = System.out;
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        System.setOut(new PrintStream(sortie));
        try {
            l.afficher(s);
        } finally {
            System.setOut(ancien);
        }
        return sortie.toString().replace("\r\n", "\n");
    }

    // testAfficher() : mur '#', clé 'K', souris 'S', chat 'C', case vide '.', puis la ligne PV / clés
    @Test
    void testAfficher() {
        Level l = new Level(1, 3, 2);
        l.setDepart(0, 1);
        l.ajouterElement(new Mur(0, 0));
        l.ajouterElement(new Cle(1, 0));
        l.ajouterChat(new Chat("Tom", 3, 2, 1));
        jerry.setPosition(0, 1);
        String attendu = "# K . \n"
                       + "S . C \n"
                       + "Points de vie : 5   Cles : 0\n";
        assertEquals(attendu, capturerAffichage(l, jerry));
    }

    // testAfficherSymbolesDesElements() : porte 'D', fromage 'F', piège 'X'
    @Test
    void testAfficherSymbolesDesElements() {
        Level l = new Level(1, 3, 1);
        l.ajouterElement(new Porte(0, 0, 1));
        l.ajouterElement(new Fromage(1, 0, 1));
        l.ajouterElement(new Piege(2, 0, 1));
        jerry.setPosition(0, 5); // hors carte : pas affichée
        assertEquals("D F X \nPoints de vie : 5   Cles : 0\n", capturerAffichage(l, jerry));
    }

    // testAfficherPrioriteSouris() : la souris est affichée par-dessus un élément, un chat par-dessus un élément
    @Test
    void testAfficherPrioriteSouris() {
        Level l = new Level(1, 2, 1);
        l.ajouterElement(new Cle(0, 0));
        l.ajouterElement(new Cle(1, 0));
        l.ajouterChat(new Chat("Tom", 3, 1, 0));
        jerry.setPosition(0, 0);
        assertEquals("S C \nPoints de vie : 5   Cles : 0\n", capturerAffichage(l, jerry));
    }

    // testAfficherChatMortInvisible() : un chat mort n'est plus affiché
    @Test
    void testAfficherChatMortInvisible() {
        Level l = new Level(1, 2, 1);
        Chat tom = new Chat("Tom", 3, 1, 0);
        l.ajouterChat(tom);
        tom.setPointsDeVie(0);
        jerry.setPosition(0, 0);
        assertEquals("S . \nPoints de vie : 5   Cles : 0\n", capturerAffichage(l, jerry));
    }

    // ---------- Niveaux prédéfinis (plusieurs graines aléatoires) ----------

    private static final int NB_GRAINES = 60;

    private void verifierNiveau(Level l, int numero, int largeur, int hauteur,
                                int cles, int pieges, int fromages, int chats, long graine) {
        String ctx = " (graine " + graine + ")";
        assertEquals(numero, l.getNumero());
        assertEquals(largeur, l.getWidth());
        assertEquals(hauteur, l.getHeight());
        assertEquals(cles, OutilsTest.compter(l, Cle.class), "Clés" + ctx);
        assertEquals(pieges, OutilsTest.compter(l, Piege.class), "Pièges" + ctx);
        assertEquals(fromages, OutilsTest.compter(l, Fromage.class), "Fromages" + ctx);
        assertEquals(1, OutilsTest.compter(l, Porte.class), "Portes" + ctx);
        assertEquals(chats, l.getChats().size(), "Chats" + ctx);

        // Le départ de Jerry est (1,1), libre de tout élément et de tout chat
        Souris s = new Souris("Jerry", 5, 0, 0, 0);
        l.ajouterSouris(s);
        assertEquals(1, s.getxPosition());
        assertEquals(1, s.getyPosition());
        assertNull(l.getElement(1, 1), "Élément sur le départ" + ctx);
        assertNull(l.getChatEn(1, 1), "Chat sur le départ" + ctx);

        // Le contour de la carte est fait de murs (et d'une porte)
        for (int x = 0; x < largeur; x++) {
            assertInstanceOf(Mur.class, l.getElement(x, 0));
            assertInstanceOf(Mur.class, l.getElement(x, hauteur - 1));
        }
        for (int y = 1; y < hauteur - 1; y++) {
            assertInstanceOf(Mur.class, l.getElement(0, y));
            Element droite = l.getElement(largeur - 1, y);
            assertTrue(droite instanceof Mur || droite instanceof Porte);
        }

        // Les chats sont dans le quart inférieur droit, sur des cases libres, tous distincts
        Set<Position> posChats = new HashSet<>();
        for (Chat c : l.getChats()) {
            assertTrue(c.getxPosition() >= largeur / 2 && c.getyPosition() >= hauteur / 2, "Chat mal placé" + ctx);
            assertNull(l.getElement(c.getxPosition(), c.getyPosition()), "Chat sur un élément" + ctx);
            assertTrue(posChats.add(new Position(c.getxPosition(), c.getyPosition())), "Chats superposés" + ctx);
        }

        // Tout est accessible depuis le départ : objets, chats, et case devant la porte
        boolean[][] acc = OutilsTest.accessibles(l, 1, 1);
        for (int y = 0; y < hauteur; y++) {
            for (int x = 0; x < largeur; x++) {
                Element e = l.getElement(x, y);
                if (e instanceof Cle || e instanceof Fromage || e instanceof Piege) {
                    assertTrue(acc[x][y], "Objet inaccessible en (" + x + "," + y + ")" + ctx);
                }
            }
        }
        for (Chat c : l.getChats()) {
            assertTrue(acc[c.getxPosition()][c.getyPosition()], "Chat inaccessible" + ctx);
        }
        Position porte = OutilsTest.trouver(l, Porte.class);
        assertTrue(acc[porte.x][porte.y], "Porte inaccessible" + ctx);
    }

    // testCreerLevel1() : 10x10, 3 clés, rien d'autre
    @Test
    void testCreerLevel1() {
        for (long g = 0; g < NB_GRAINES; g++) {
            Level l = Level.creerLevel1(new Random(g));
            verifierNiveau(l, 1, 10, 10, 3, 0, 0, 0, g);
            assertEquals(new Position(9, 8), OutilsTest.trouver(l, Porte.class));
        }
    }

    // testCreerLevel2() : 12x10, 3 clés, 5 pièges, 3 fromages
    @Test
    void testCreerLevel2() {
        for (long g = 0; g < NB_GRAINES; g++) {
            Level l = Level.creerLevel2(new Random(g));
            verifierNiveau(l, 2, 12, 10, 3, 5, 3, 0, g);
            assertEquals(new Position(11, 8), OutilsTest.trouver(l, Porte.class));
        }
    }

    // testCreerLevel3() : 16x14, 3 clés, 10 pièges, 4 fromages, 1 chat (Tom, 3 PV, force 1)
    @Test
    void testCreerLevel3() {
        for (long g = 0; g < NB_GRAINES; g++) {
            Level l = Level.creerLevel3(new Random(g));
            verifierNiveau(l, 3, 16, 14, 3, 10, 4, 1, g);
            assertEquals(new Position(15, 12), OutilsTest.trouver(l, Porte.class));
            Chat tom = l.getChats().get(0);
            assertEquals("Tom", tom.getNom());
            assertEquals(3, tom.getPointsDeVie());
            assertEquals(1, tom.getForce());
        }
    }

    // testCreerLevel4() : 17x15, 3 clés, 12 pièges, 2 fromages, Tom (4 PV, force 1) et Sylvestre (4 PV, force 2)
    @Test
    void testCreerLevel4() {
        for (long g = 0; g < NB_GRAINES; g++) {
            Level l = Level.creerLevel4(new Random(g));
            verifierNiveau(l, 4, 17, 15, 3, 12, 2, 2, g);
            assertEquals(new Position(16, 13), OutilsTest.trouver(l, Porte.class));
            Chat tom = l.getChats().get(0);
            Chat sylvestre = l.getChats().get(1);
            assertEquals("Tom", tom.getNom());
            assertEquals(4, tom.getPointsDeVie());
            assertEquals(1, tom.getForce());
            assertEquals("Sylvestre", sylvestre.getNom());
            assertEquals(4, sylvestre.getPointsDeVie());
            assertEquals(2, sylvestre.getForce());
        }
    }

    // testClesRequisesParPorte() : niveaux 1, 2 et 4 exigent 3 clés ; la porte du niveau 3 n'exige aucune clé
    @Test
    void testClesRequisesParPorte() {
        Level[] niveaux = {
            Level.creerLevel1(new Random(1)), Level.creerLevel2(new Random(1)),
            Level.creerLevel3(new Random(1)), Level.creerLevel4(new Random(1))
        };
        int[] attendu = { 3, 3, 0, 3 };
        for (int i = 0; i < niveaux.length; i++) {
            Position p = OutilsTest.trouver(niveaux[i], Porte.class);
            Porte porte = (Porte) niveaux[i].getElement(p.x, p.y);
            Souris s = new Souris("Jerry", 5, 0, 0, 0);
            s.setNombreclé(attendu[i] - 1);
            if (attendu[i] > 0) {
                assertFalse(porte.estTraversable(s), "Niveau " + (i + 1) + " : porte ouverte avec trop peu de clés");
            }
            s.setNombreclé(attendu[i]);
            assertTrue(porte.estTraversable(s), "Niveau " + (i + 1) + " : porte fermée avec assez de clés");
        }
    }

    // testGenerationReproductible() : même graine -> même niveau (positions identiques)
    @Test
    void testGenerationReproductible() {
        Level a = Level.creerLevel4(new Random(99));
        Level b = Level.creerLevel4(new Random(99));
        for (int y = 0; y < a.getHeight(); y++) {
            for (int x = 0; x < a.getWidth(); x++) {
                Element ea = a.getElement(x, y);
                Element eb = b.getElement(x, y);
                assertEquals(ea == null, eb == null);
                if (ea != null) {
                    assertEquals(ea.getClass(), eb.getClass());
                }
            }
        }
        assertEquals(a.getChats().get(0).getxPosition(), b.getChats().get(0).getxPosition());
        assertEquals(a.getChats().get(1).getyPosition(), b.getChats().get(1).getyPosition());
    }
}
