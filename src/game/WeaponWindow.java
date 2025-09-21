package game;

import java.awt.*;
import java.awt.event.*;
import java.util.Random;

/**
 * This class extends {@link Frame} and represents a window where players can choose weapons they prefer.
 * Available weapons (which players can choose) are randomly chosen form the set of different weapons.
 * Player can choose a weapon by clicking on its name.
 * Also, there is an option of random distribution of available weapons to each player (that can be done by clicking on
 * button with a name "Quick Pick"). This can be done as long as there are available weapons. Once available weapons are no more,
 * players can initiate main game window (see {@link Game}) by clicking on button with a name "Start Game".
 * If one of the player wants to exit this window (by clicking on "X") the game won't start. The only way to start a game
 * is through button "Start Game".
 */

public class WeaponWindow extends Frame {
	
	// Cell dimensions where weapons names are displayed (CELL_WIDTH, CELL_HEIGHT)  
    private static final int CELL_WIDTH = 240; 
    private static final int CELL_HEIGHT = 40; 
    
    // Panel width where weapons will be added
    private static final int SIDE_PANEL_WIDTH = 260;
    
    // Font for titles (to mark which weapons are available and which weapons belong to each player)
    private static final Font TITLE_FONT = new Font("Dialog", Font.BOLD, 16); 
    
    // Font for weapons names
    private static final Font CELL_FONT = new Font("Dialog", Font.PLAIN, 14);

    private int numberOfWeapons = 10; // Number of weapons per player
    private Label[] playerWeapons = new Label[numberOfWeapons]; // Labels for weapons that belong to first player
    private Label[] player2Weapons = new Label[numberOfWeapons]; // Labels for weapons that belong to second player
    private Label[] availableWeapons = new Label[2 * numberOfWeapons]; // Labels where available weapons names are written
    
    // Array of names of all different kinds of weapons
    private String[] weaponNames = { "Single Shot", "Double Shot", "Triple Shot", "Sniper", "Rocket", "Cruiser", "Star" };

    private Button random = new Button("Quick Pick"); // Button for random choosing weapons for each player from given available weapons
    private Button start = new Button("Start Game"); // Button for initiating main game window

    // Content panels
    private Panel playerPanel = new Panel(new GridLayout(numberOfWeapons + 1, 1, 6, 6)); 
    private Panel player2Panel = new Panel(new GridLayout(numberOfWeapons + 1, 1, 6, 6));
    private Panel availWeapPan = new Panel(new GridLayout(2 * numberOfWeapons + 1, 1, 6, 6));
    
    private ScrollPane availScroll = new ScrollPane(ScrollPane.SCROLLBARS_AS_NEEDED); // Available weapons scroll pane

    // Player scroll panes
    private ScrollPane playerScrollLeft = new ScrollPane(ScrollPane.SCROLLBARS_AS_NEEDED);
    private ScrollPane playerScrollRight = new ScrollPane(ScrollPane.SCROLLBARS_AS_NEEDED);

    private int weaponsToChooseLeft = 2 * numberOfWeapons; // Number of weapons left for choosing
    private int idx1 = 0, idx2 = 0; // Indexes which point at the first free space of playerWeapons and player2Weapons arrays
    private boolean randomPressed = false; // Whether or not "Quick Pick" is pressed
    private volatile boolean startPressed = false; // Whether or not "Start Game" is pressed
    private volatile boolean exitPressed = false; // Whether or not "X" is pressed
    
    /**
     * Creates new object of this class.
     */
    WeaponWindow() {
        super("Weapon Choosing");
        initializeWindow();
    }
    
    // Initialization of this window
    private void initializeWindow() {
        setPreferredSize(new Dimension(860, 380));
        setLocation(530, 350);
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(240, 240, 245));
        setResizable(false);

        // Build content and bottom buttons
        add(createContentPanel(), BorderLayout.CENTER);
        add(createButtonsPanel(), BorderLayout.SOUTH);
        
        // Adding listeners to components
        addListeners();
        
        
        addWindowListener(new WindowAdapter() {
        	/*
        	 * Clicking "X" causes game to finish.
        	 */
            @Override
            public void windowClosing(WindowEvent we) {
                synchronized (WeaponWindow.this) {
                    exitPressed = true;
                    WeaponWindow.this.dispose();
                    WeaponWindow.this.notify();
                }
            }
        });

        pack();
        setVisible(true);
    }
    
    // This method returns content panel, i.e. panel which is filled with components that will be shown
    private Panel createContentPanel() {
        // Left player (Blue)
        Panel leftWrapper = new Panel(new BorderLayout());
        Label leftTitle = new Label("Blue", Label.CENTER);
        leftTitle.setFont(TITLE_FONT);
        leftTitle.setBackground(new Color(200, 230, 255));
        leftTitle.setPreferredSize(new Dimension(SIDE_PANEL_WIDTH, CELL_HEIGHT));
        leftWrapper.add(leftTitle, BorderLayout.NORTH);

        Panel leftList = new Panel(new GridLayout(numberOfWeapons + 1, 1, 4, 4));
        leftList.setBackground(new Color(220, 240, 255));
        leftList.add(new Label()); // filler

        // Attach leftList to its ScrollPane
        playerPanel = leftList;
        playerScrollLeft.add(playerPanel);
        playerScrollLeft.setPreferredSize(new Dimension(SIDE_PANEL_WIDTH, CELL_HEIGHT * Math.min(6, numberOfWeapons + 1)));
        leftWrapper.add(playerScrollLeft, BorderLayout.CENTER);

        // Center available weapons
        Panel centerWrapper = new Panel(new BorderLayout());
        Label centerTitle = new Label("Available Weapons", Label.CENTER);
        centerTitle.setFont(TITLE_FONT);
        centerTitle.setBackground(new Color(235, 235, 210));
        centerTitle.setPreferredSize(new Dimension(SIDE_PANEL_WIDTH, CELL_HEIGHT)); /*CELL_WIDTH + 40*/
        centerWrapper.add(centerTitle, BorderLayout.NORTH);

        availWeapPan = new Panel(new GridLayout(2 * numberOfWeapons + 1, 1, 4, 4));
        availWeapPan.setBackground(new Color(250, 250, 245));
        weaponChoosing(availWeapPan);

        availScroll = new ScrollPane(ScrollPane.SCROLLBARS_AS_NEEDED);
        availScroll.add(availWeapPan);
        availScroll.setPreferredSize(new Dimension(SIDE_PANEL_WIDTH + 20, CELL_HEIGHT * Math.min(6, numberOfWeapons + 1)));
        centerWrapper.add(availScroll, BorderLayout.CENTER);

        // Right player (Red)
        Panel rightWrapper = new Panel(new BorderLayout());
        Label rightTitle = new Label("Red", Label.CENTER);
        rightTitle.setFont(TITLE_FONT);
        rightTitle.setBackground(new Color(255, 210, 210));
        rightTitle.setPreferredSize(new Dimension(SIDE_PANEL_WIDTH, CELL_HEIGHT));
        rightWrapper.add(rightTitle, BorderLayout.NORTH);

        Panel rightList = new Panel(new GridLayout(numberOfWeapons + 1, 1, 4, 4));
        rightList.setBackground(new Color(255, 230, 230));
        rightList.add(new Label());

        player2Panel = rightList;
        playerScrollRight.add(player2Panel);
        playerScrollRight.setPreferredSize(new Dimension(SIDE_PANEL_WIDTH, CELL_HEIGHT * Math.min(6, numberOfWeapons + 1)));
        rightWrapper.add(playerScrollRight, BorderLayout.CENTER);

        // Assemble columns
        Panel main = new Panel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        main.setBackground(getBackground());
        main.add(leftWrapper);
        main.add(centerWrapper);
        main.add(rightWrapper);

        return main;
    }
    
    // Returns panel where will be buttons for "Quick Pick" and "Start Game"
    private Panel createButtonsPanel() {
        start.setEnabled(false);
        Panel pan = new Panel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        random.setBackground(new Color(200, 230, 200));
        start.setBackground(new Color(200, 200, 255));
        pan.add(random);
        pan.add(start);
        pan.setBackground(getBackground());
        return pan;
    }
    
    // This method will choose some random weapons from the set of different weapons (weaponNames array)
    private void weaponChoosing(Panel panel) {
        Random rnd = new Random();
        for (int i = 0; i < availableWeapons.length; i++) {
            Label l = new Label(weaponNames[rnd.nextInt(weaponNames.length)], Label.CENTER);
            l.setFont(CELL_FONT);
            l.setPreferredSize(new Dimension(CELL_WIDTH, CELL_HEIGHT - 6));
            l.setBackground(new Color(245, 245, 245));
            l.setForeground(Color.BLACK);
            availableWeapons[i] = l;
            panel.add(l);
        }
    }
    
    /* 
     * This method will be executed if "Quick Pick" is pressed.
     * Method below will shuffle available weapons and then distribute to each player
     * through separate thread.
     */
    private void quickPick(ActionEvent ae) {
        random.setEnabled(false);
        randomPressed = true;
        int[] arr = new int[weaponsToChooseLeft];
        // Remembering indexes of available weapons that are not being chosen yet.
        for (int i = 0, k = 0; i < availableWeapons.length; i++)
            if (availableWeapons[i].isEnabled()) arr[k++] = i;
        // Fisher-Yates shuffling algorithm.
        var rnd = new Random();
        for (int i = arr.length - 1; i >= 1; i--) {
            int j = rnd.nextInt(i + 1);
            int tmp = arr[i];
            arr[i] = arr[j];
            arr[j] = tmp;
        }
        
        // distributing weapons to players
        new Thread() {
            @Override
            public void run() {
                int k = 0;
                while (weaponsToChooseLeft > 0) {
                    if (k >= arr.length) break;
                    int index = arr[k++];
                    Label picked = new Label(availableWeapons[index].getText(), Label.CENTER);
                    picked.setFont(CELL_FONT);
                    picked.setPreferredSize(new Dimension(CELL_WIDTH - 20, CELL_HEIGHT - 8));
                    if (weaponsToChooseLeft % 2 == 0) {
                        picked.setBackground(new Color(200, 230, 255));
                        playerPanel.add(picked);
                        playerWeapons[idx1++] = picked;
                    } 
                    else {
                        picked.setBackground(new Color(255, 220, 220));
                        player2Panel.add(picked);
                        player2Weapons[idx2++] = picked;
                    }
                    availableWeapons[index].setEnabled(false);
                    availWeapPan.remove(availableWeapons[index]);
                    availWeapPan.revalidate();
                    weaponsToChooseLeft--;
                    try {
                        Thread.sleep(120); // Sleeping for the purpose of animation
                    } catch (InterruptedException e) {}
                }
                start.setEnabled(true);
            }
        }.start();
    }
    
    // Adding listeners to buttons and labels which contain names of weapons.
    private void addListeners() {
        random.addActionListener(this::quickPick); // Pressing "Quick Pick" will result in invoking quickPick() method
        /* Pressing "Start Game" will result in disposing this window as well as notifying main game thread to
         proceed its execution if it is being blocked on this window's monitor.*/
        start.addActionListener(ae -> {
            synchronized (WeaponWindow.this) {
                startPressed = true;
                WeaponWindow.this.dispose();
                WeaponWindow.this.notify();
            }
        });
        
        // Adding the same mouse listener to all available weapons labels
        MouseListener listener = new ManualChoosing();
        for (int i = 0; i < availableWeapons.length; availableWeapons[i++].addMouseListener(listener));
    }
    
    /**
     * @return "true" if "Start Game" has been pressed.
     */
    public boolean startPressed() {
        return startPressed;
    }
    
    /* 
     * Class for manual choosing of weapons. Clicking on available weapon label
     * will cause for that weapon name to be added to player's weapons who is choosing at the moment.
    */
    private class ManualChoosing extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent me) {
            Object obj = me.getSource();
            if (obj instanceof Label && !randomPressed) {
                Label label = (Label) obj;
                Label picked = new Label(label.getText(), Label.CENTER);
                picked.setFont(CELL_FONT);
                picked.setPreferredSize(new Dimension(CELL_WIDTH - 20, CELL_HEIGHT - 8));

                if (weaponsToChooseLeft % 2 == 0) {
                    picked.setBackground(new Color(200, 230, 255));
                    playerPanel.add(picked);
                    playerWeapons[idx1++] = picked;
                } 
                else {
                    picked.setBackground(new Color(255, 220, 220));
                    player2Panel.add(picked);
                    player2Weapons[idx2++] = picked;
                }

                weaponsToChooseLeft--;
                label.setEnabled(false);
                availWeapPan.remove(label);
                availWeapPan.revalidate();

                if (weaponsToChooseLeft == 0) {
                    start.setEnabled(true);
                    random.setEnabled(false);
                }
            }
        }
    }
    
    /**
     * @return "true" if "X" has been pressed
     */
    public boolean exitPressed() {
        return exitPressed;
    }
    
    /**
     * @return weapons names for the first player (blue).
     */
    public String[] getPlayerWeapons() {
        if (idx1 == 0) return null;
        String[] weaponNames = new String[playerWeapons.length];
        for (int i = 0; i < weaponNames.length; i++) {
            weaponNames[i] = playerWeapons[i].getText();
        }
        return weaponNames;
    }
    
    /**
     * @return weapons names for the second player (red).
     */
    public String[] getPlayer2Weapons() {
        if (idx2 == 0) return null;
        String[] weaponNames = new String[player2Weapons.length];
        for (int i = 0; i < weaponNames.length; i++)
            weaponNames[i] = player2Weapons[i].getText();
        return weaponNames;
    }
}

