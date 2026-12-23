import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.Random;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Vue graphique du jeu « Jerry et le Labyrinthe ».
 * Cette classe affiche le niveau courant et permet au joueur de déplacer Jerry
 * à l'aide des flèches directionnelles ou des touches ZQSD/WASD.
 * @author Salma / Jean
 * @version 2.0
 * @since 1.0
 */
public class Main extends JPanel {

    /** Taille, en pixels, d'une case du labyrinthe. */
    private static final int TAILLE = 50;

    /** Objet qui gère les règles et l'état du jeu. */
    private Labyrinthe jeu;

    /** Message affiché au début de chaque partie. */
    private static final String MESSAGE_DEPART = "Ramasse les clés puis va à la porte";

    /** Texte affiché sous la carte pour informer le joueur. */
    private String message = MESSAGE_DEPART;

    /**
     * Crée la fenêtre de jeu et associe les commandes clavier au déplacement.
     *
     * <p>Auteur : Salma
     * @param jeu instance du labyrinthe à afficher et à contrôler
     */
    public Main(Labyrinthe jeu){
        this.jeu = jeu;
        setPreferredSize(new Dimension(jeu.getLargeurMax() * TAILLE, jeu.getHauteurMax() * TAILLE + 60));
        setFocusable(true);

        addKeyListener(new KeyAdapter() {
            /**
             * Déplace Jerry selon la touche enfoncée.
             *
             * <p>Auteur : Jean
             *
             * @param ev événement clavier reçu
             */
            @Override
            public void keyPressed(KeyEvent ev){
                int touche = ev.getKeyCode();
                // R : recommencer une fois la partie terminée
                if (touche == KeyEvent.VK_R && (Main.this.jeu.estGagne() || Main.this.jeu.estPerdu())) recommencer(false);
                if (touche == KeyEvent.VK_UP || touche == KeyEvent.VK_W) bouger(0, -1);
                if (touche == KeyEvent.VK_DOWN || touche == KeyEvent.VK_S) bouger(0, 1);
                if (touche == KeyEvent.VK_LEFT || touche == KeyEvent.VK_A) bouger(-1, 0);
                if (touche == KeyEvent.VK_RIGHT || touche == KeyEvent.VK_D) bouger(1, 0);
            }
        });
    }

    /**
     * Fait jouer un tour, actualise le message d'information puis demande
     * le rafraîchissement de l'affichage.
     *
     * <p>Auteur : Jean
     * @param dx déplacement horizontal (-1 à gauche, 1 à droite, 0 sinon)
     * @param dy déplacement vertical (-1 vers le haut, 1 vers le bas, 0 sinon)
     */
    private void bouger(int dx, int dy){
        if (jeu.estGagne() || jeu.estPerdu()) {
            return;
        }
        int levelAvant = jeu.getLevelActuel().getNumero();
        String erreur = jeu.jouerTour(dx, dy);

        if (!erreur.equals("")) {
            message = erreur;
        } else if (jeu.getLevelActuel().getNumero() != levelAvant) {
            message = "Level " + levelAvant + " terminé ! Voici le level " + jeu.getLevelActuel().getNumero();
        } else {
            message = "Clés : " + jeu.getSouris().getCles();
        }

        if (jeu.estGagne()) {
            message = "Bravo, Jerry a gagné !";
        } else if (jeu.estPerdu()) {
            message = "Perdu, Jerry n'a plus de vie...";
        }
        repaint();

        if (jeu.estGagne() || jeu.estPerdu()) {
            proposerRecommencer();
        }
    }

    /**
     * Affiche une fenêtre de fin de partie permettant de rejouer ou de quitter.
     * Si le joueur la ferme sans choisir, la touche R permet encore de rejouer.
     */
    private void proposerRecommencer(){
        String[] options = { "Recommencer", "Mode triche", "Quitter" };
        int choix = JOptionPane.showOptionDialog(this, message, "Fin de partie",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, options, options[0]);

        if (choix == 0) {
            recommencer(false);
        } else if (choix == 1) {
            recommencer(true);
        } else if (choix == 2) {
            System.exit(0);
        } else {
            message += "  (R pour recommencer)";
            repaint();
        }
    }

    /**
     * Démarre une nouvelle partie depuis le premier niveau.
     *
     * @param triche {@code true} pour jouer en mode triche
     */
    private void recommencer(boolean triche){
        jeu = new Labyrinthe(new Random(), triche);
        message = triche ? "Mode triche activé : 100 PV, chats vaincus en un coup" : MESSAGE_DEPART;
        repaint();
        requestFocusInWindow();
    }

    /**
     * Dessine le niveau courant, ses éléments, les chats, Jerry et les
     * informations de progression.
     *
     * <p>Auteur : Salma
     * @param g contexte graphique utilisé pour dessiner le panneau
     */
    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Level level = jeu.getLevelActuel();
        Souris souris = jeu.getSouris();

        for (int y = 0; y < level.getHeight(); y++) {
            for (int x = 0; x < level.getWidth(); x++) {
                Element e = level.getElement(x, y);
                if (e instanceof Mur)
                    g.setColor(new Color(60, 60, 70));
                else if (e instanceof Porte)
                    g.setColor(new Color(150, 90, 40));
                else g.setColor(new Color(235, 230, 215));
                g.fillRect(x * TAILLE, y * TAILLE, TAILLE, TAILLE);
                g.setColor(new Color(200, 195, 180));
                g.drawRect(x * TAILLE, y * TAILLE, TAILLE, TAILLE);

                if (e instanceof Cle) {
                    g.setColor(new Color(230, 180, 20));
                    g.fillOval(x * TAILLE + 15, y * TAILLE + 15, 20, 20);
                }
                if (e instanceof Piege) {
                    g.setColor(new Color(200, 50, 50));
                    g.fillRect(x * TAILLE + 15, y * TAILLE + 15, 20, 20);
                }
                if (e instanceof Fromage) {
                    g.setColor(new Color(250, 210, 60));
                    g.fillRect(x * TAILLE + 12, y * TAILLE + 18, 26, 16);
                }
            }
        }

        // Un chat par couleur : Tom en bleu, Sylvestre en violet
        Color[] couleursChats = { new Color(70, 110, 200), new Color(140, 80, 180) };
        for (int i = 0; i < level.getChats().size(); i++) {
            Chat c = level.getChats().get(i);
            if (c.estVivant()) {
                g.setColor(couleursChats[i % couleursChats.length]);
                g.fillOval(c.getxPosition() * TAILLE + 4, c.getyPosition() * TAILLE + 4, TAILLE - 8, TAILLE - 8);
            }
        }

        g.setColor(new Color(130, 130, 140));
        g.fillOval(souris.getxPosition() * TAILLE + 8, souris.getyPosition() * TAILLE + 8, TAILLE - 16, TAILLE - 16);

        g.setColor(Color.BLACK);
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        int bas = level.getHeight() * TAILLE;
        g.drawString("Level " + level.getNumero() + "    Points de vie : " + souris.getPointsDeVie(), 10, bas + 25);
        g.drawString(message, 10, bas + 48);
    }

    /**
     * Point d'entrée du programme : initialise le jeu et crée sa fenêtre.
     *
     * <p>Auteur : Jean
     * @param args arguments de la ligne de commande (non utilisés)
     */
    public static void main(String[] args){
        Labyrinthe jeu = new Labyrinthe(new Random());

        JFrame fenetre = new JFrame("Jerry et le Labyrinthe");
        Main vue = new Main(jeu);
        fenetre.add(vue);
        fenetre.pack();
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.setLocationRelativeTo(null);
        fenetre.setVisible(true);
        vue.requestFocusInWindow();
    }
}
