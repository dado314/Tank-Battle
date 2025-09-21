package game;

import static java.lang.Math.round;

import java.awt.*;
import java.awt.event.*;
import tank.Tank;
import scene.Scene;

/**
 * This class represents main window of the game. Game consists of two tank fighting against each other.
 * Tanks are controlled by players. Players are playing one after the other: if the first player is playing
 * the second can't do anything until the first one finishes its term. Every tank has some number of projectiles
 * in its disposal. Players can choose which projectile want to fire with chosen speed and angle.
 * Players can write the projectile velocity in {@link TextField} component, while changing cannon angle
 * can do in two ways: either by clicking on the label where current angle is displayed or on the buttons
 * which are left and right from this label (clicking one of those buttons will increase or decrease cannon
 * angle by one degree). Player which term is can move his tank; while it is moving controls are disabled
 * until it stops. Every tank has 4 number of moves (number of moves left is displayed). If the number of
 * moves is zero that tank cannot move anymore. Every tank has lives that are displayed at the top of the game
 * scene. The winner is the player who destroys tank which belongs to other player, i.e. that tank has no lives left.
 * Situation with no winner can occur if tanks are left without any available projectile to fire.
 */

public class Game extends Frame {
	
	// Buttons for movement, firing, weapon selection, and angle adjustment
	private Button forward = new TriangleButton(false, Color.GREEN); 
	private Button backward = new TriangleButton(true, Color.GREEN); 
	private Button fire = new Button("FIRE");
	private Button prevWeapon = new TriangleButton(true, Color.RED); 
	private Button nextWeapon = new TriangleButton(false, Color.RED);  
	private Button incAngle = new TriangleButton(false,Color.BLUE);   
	private Button decAngle = new TriangleButton(true, Color.BLUE);    

	// Labels and text fields for UI display and input
	private Label angleDisplay = new Label("0", Label.CENTER), weaponDisplay = new Label("Single Shot", Label.CENTER);
	private Label moves = new Label("4", Label.CENTER);
	private Label percent = new Label("%", Label.LEFT), velLabel = new Label("Power:", Label.RIGHT);
	private Label wepLabel = new Label("Weapons:", Label.RIGHT), movLabel = new Label("Moves:", Label.RIGHT);
	private Label angleLabel = new Label(":Angle", Label.LEFT);
	private TextField velocity = new TextField("50", 3);
	private Scene scene; // Main game scene (canvas, tanks, etc.)
	private Component[] components = { // Components to enable/disable during actions
										angleDisplay, forward, backward, fire, prevWeapon,
										nextWeapon, incAngle, decAngle,  weaponDisplay, velocity, moves
									  };
	private boolean flag = true, // Whether or not tank cannon should follow mouse pointer
					firstPlaying = true; // Whether or not first player is playing
	
	// Return label filled with buttons and velocities mentioned above
	private Panel components() {
		// Adding labels to tanks where they can read/write weapons and writing angle o their cannons.
		scene.getPlayer2().setWritingLabel(angleDisplay);
	    scene.getPlayer().setWritingLabel(angleDisplay);
	    scene.getPlayer2().setWeaponLabel(weaponDisplay);
	    scene.getPlayer().setWeaponLabel(weaponDisplay);
	    scene.getPlayer().currWeapon();
	    moves.setText(Tank.NUMBER_OF_MOVES+ "");
	    weaponDisplay.setPreferredSize(new Dimension(77, 23));

	    // Style labels
	    angleDisplay.setBackground(Color.LIGHT_GRAY);
	    weaponDisplay.setBackground(Color.LIGHT_GRAY);
	    moves.setBackground(Color.LIGHT_GRAY);
	    velocity.setBackground(Color.LIGHT_GRAY);

	    fire.setBackground(Color.ORANGE);
	    fire.setForeground(Color.BLACK);

	    // Sub-panel for angle controls (centered)
	    Panel anglePanel = new Panel(new FlowLayout(FlowLayout.CENTER, 10, 0));
	    anglePanel.add(decAngle);
	    anglePanel.add(angleDisplay);
	    anglePanel.add(incAngle);

	    Panel mainPan = new Panel(new GridBagLayout());
	    mainPan.setBackground(new Color(230, 230, 230));
	    GridBagConstraints gbc = new GridBagConstraints();
	    gbc.insets = new Insets(5, 5, 5, 5);
	    gbc.anchor = GridBagConstraints.CENTER;
	    gbc.fill = GridBagConstraints.NONE;

	    // Weapons row
	    gbc.gridy = 0;
	    gbc.gridx = 0; mainPan.add(wepLabel, gbc);
	    gbc.gridx = 1; mainPan.add(prevWeapon, gbc);
	    gbc.gridx = 2; mainPan.add(weaponDisplay, gbc);
	    gbc.gridx = 3; mainPan.add(nextWeapon, gbc);

	    // Velocity row
	    gbc.gridx = 4; mainPan.add(velLabel, gbc);
	    gbc.gridx = 5; mainPan.add(velocity, gbc);
	    gbc.gridx = 6; mainPan.add(percent, gbc);

	    // Movement + Fire row
	    gbc.gridy = 1;
	    gbc.gridx = 0; mainPan.add(movLabel, gbc);
	    gbc.gridx = 1; mainPan.add(backward, gbc);
	    gbc.gridx = 2; mainPan.add(moves, gbc);
	    gbc.gridx = 3; mainPan.add(forward, gbc);
	    gbc.gridx = 4; mainPan.add(fire, gbc);

	    // Angle controls centered in their own group
	    gbc.gridx = 5; gbc.gridwidth = 3;
	    mainPan.add(anglePanel, gbc);
	    gbc.gridwidth = 1;

	    // Angle label
	    gbc.gridx = 8;
	    mainPan.add(angleLabel, gbc);
	    
	    return mainPan;
	}
	
	// Thread to wait until tank finishes moving, then re-enable UI components
	private class TankMoves extends Thread {
		
		@Override
		public void run() {
			Tank tank = firstPlaying ? scene.getPlayer() : scene.getPlayer2();
			try {
				synchronized(tank) {
					while(tank.isMoving()) tank.wait();
					for(Component comp : components) comp.setEnabled(true);
					forward.setEnabled(tank.movesLeft() > 0);
					backward.setEnabled(tank.movesLeft() > 0);
				}
			}
			catch(InterruptedException e) {}
		}
	}
	
	// Thread to wait until there are no projectiles on the scene, then re-enable UI
	private class ProjectilesOnScene extends Thread {
		
		@Override
		public void run() {
			try {
				synchronized(scene) {
					while(scene.hasProjectiles()) scene.wait();
					for(Component comp : components) comp.setEnabled(true);
					Tank tank = firstPlaying ? scene.getPlayer() : scene.getPlayer2();
					forward.setEnabled(tank.movesLeft() > 0);
					backward.setEnabled(tank.movesLeft() > 0);
				}
			}
			catch(InterruptedException e) {}
		}
	}
	
	private String winnerName; // Stores winner name for display
	
	// Thread continuously monitoring game end conditions (lives, ammo)
	private class GameFollower extends Thread {
		
		@Override
		public void run() {
			Tank tank = scene.getPlayer(), tank2 = scene.getPlayer2();
			try {
				while(!interrupted() ) {
					if (tank.getLivesLeft() <= 0 || tank2.getLivesLeft() <= 0 ||
							tank2.projectilesLeft() == 0 && !scene.hasProjectiles())
					{
						Graphics g = scene.getGraphics();
						if (tank.getLivesLeft() <= 0) {
							winnerName = "RED";
							g.setColor(Color.RED);
						}
						else if (tank2.getLivesLeft() <= 0) {
							winnerName = "BLUE";
							g.setColor(Color.BLUE);
						}
						else
							if (tank.projectilesLeft() <= 0 || tank2.projectilesLeft() <= 0) winnerName = "draw";
						for (Component comp : components) comp.setEnabled(false);
						scene.finishDrawing();
						switch(winnerName) {
							case "RED", "BLUE" -> drawCenteredString("Winner is " + winnerName, scene, g);
							case "draw" -> drawCenteredString("DRAW", scene, g);
						}
						interrupt();
					}
					sleep(10);
				}
			}
			catch(InterruptedException e) {}
		}
		
		// Helper method to draw centered text on a Canvas or Scene
		private void drawCenteredString(String text, Canvas comp, Graphics g) {
			// Set font first so metrics are correct
		    g.setFont(new Font("Dialog", Font.BOLD | Font.ITALIC, 30));

		    FontMetrics fm = g.getFontMetrics();
		    int textWidth = fm.stringWidth(text);

		    // Center horizontally
		    int x = (comp.getWidth() - textWidth) / 2;

		    // Position Y: distance from top + ascent so it's fully visible
		    int topMargin = 30; // adjust as needed
		    int y = topMargin + fm.getAscent();

		    g.drawString(text, x, y);
		}

	}
	
	private GameFollower follower = new GameFollower();
	private ProjectilesOnScene p;
	private TankMoves t;
	
	// This method will be executed when "Fire" button is pressed.
	private void fireButtonPressed(ActionEvent ae) {
		new Thread() {
			public void run() {
				Tank tank = firstPlaying ? scene.getPlayer() : scene.getPlayer2();
				try {
					tank.setProjectileVelocity(Double.parseDouble(velocity.getText()));
				}
				catch(NumberFormatException e) {
					tank.setProjectileVelocity(Tank.PROJECTILE_MIN_VELOCITY);
				}
				tank.fire();
			}
		}.start();
		for (Component comp : components) comp.setEnabled(false);
		(p = new ProjectilesOnScene()).start();
		firstPlaying = !firstPlaying;
		Tank tank = firstPlaying ? scene.getPlayer() : scene.getPlayer2();
		tank.currWeapon();
		angleDisplay.setText(round(tank.getCannonAngle()) + Character.toString('\u00B0'));
		velocity.setText(String.format("%.0f", tank.getProjectileVelocityInPercents()));
		moves.setText(tank.movesLeft() + "");
	}
	
	// Attach all button listeners and start game logic threads
	private void addListeners() {
		scene.startDrawing();
		
		follower.start();
		
		// Choosing previous weapon with respect to current one
		prevWeapon.addActionListener(ae -> {
			if (firstPlaying) scene.getPlayer().prevWeapon();
			else scene.getPlayer2().prevWeapon();
		});
		
		// Choosing next weapon with respect to current one
		nextWeapon.addActionListener(ae -> {
			if (firstPlaying) scene.getPlayer().nextWeapon();
			else scene.getPlayer2().nextWeapon();
		});
		
		// Start moving tank forward while disabling some components
		forward.addActionListener(ae -> {
			Tank tank = firstPlaying ? scene.getPlayer() : scene.getPlayer2();
			if (tank.movesLeft() > 0) {
				for(Component comp : components) comp.setEnabled(false);
				tank.moveForward();
				moves.setText(tank.movesLeft() + "");
				(t = new TankMoves()).start();
			}
		});
		
		// Start moving tank backward while disabling some components
		backward.addActionListener(ae -> {
			Tank tank = firstPlaying ? scene.getPlayer() : scene.getPlayer2();
			if (tank.movesLeft() > 0) {
				for(Component comp : components) comp.setEnabled(false);
				tank.moveBackward();
				moves.setText(tank.movesLeft() + "");
				(t = new TankMoves()).start();
			}
		});
		
		// Fire action will cause executing fireButttonPressed
		fire.addActionListener(this::fireButtonPressed);
		
		// Toggle whether tank follows mouse for aiming on angleDisplay click
		angleDisplay.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent me) {
				scene.followMouse(flag);
				if (firstPlaying) scene.firstPlaying(true);
				else scene.firstPlaying(false);
				for (int i = 1; i < components.length; components[i++].setEnabled(!flag));
				flag = !flag;
			}
		});
		
		// Increment angle by 1 degree
		incAngle.addActionListener(ae -> {
			Tank tank = firstPlaying ? scene.getPlayer() : scene.getPlayer2();
			tank.setCannonAngle(tank.getCannonAngle() + 1);
		});
		
		// Decrease angle by 1 degree
		decAngle.addActionListener(ae -> {
			Tank tank = firstPlaying ? scene.getPlayer() : scene.getPlayer2();
			tank.setCannonAngle(tank.getCannonAngle() - 1);
		});
	}
	
	/**
	 * Enabling components with functions of firing a projectile, changing weapons, moving a tank and adjusting cannon angle
	 */
	public void enableComponents() {
		for (int i = 1; i < components.length; components[i++].setEnabled(true));
		flag = !flag;
	}
	
	/**
	 * @param title title of the game.
	 * @param playerWeapons names of weapons that first player (blue) has.
	 * @param player2Weapons names of weapons that second player (red) has.
	 */
	private Game(String title, String[] playerWeapons, String[] player2Weapons) {
		super(title);
		setPreferredSize(new Dimension(1074, 700));
		setResizable(false);
		setLocation(550, 200);
		scene = new Scene(this, playerWeapons, player2Weapons);
		add(components(), "South");
		add(scene, "Center");
		pack();
		addListeners();
		
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent we) {
				stopGame(true);
			}
		});
		setVisible(true);
	}
	
	private volatile boolean aborted = false; // True when user requested quit mid-match
	
	/**
	 * @param abortedByUser if it is "true" the game will end, either at the mid-run or by pressing on "Quit Game" in window
	 * that opens after one player wins or if there is a draw.
	 */
	public void stopGame(boolean abortedByUser) {
	    this.aborted = abortedByUser;
	    scene.finishDrawing();
	    if (scene.getPlayer().isMoving()) scene.getPlayer().finishMoving();
	    if (scene.getPlayer2().isMoving()) scene.getPlayer2().finishMoving();
	    if (follower != null && follower.isAlive()) {
	        follower.interrupt();
	    }
	    
	    if (t != null) 
	        t.interrupt();
	    if (p != null) p.interrupt();
	    dispose();
	   
	}

	public boolean isAborted() {
	    return aborted;
	}
	
	public static void main(String[] args) {
		try {
			while(true) {
				//Creation of weapon window and waiting for the weapons to be chosen
				WeaponWindow ww = new WeaponWindow();
				synchronized(ww) {
					while(!ww.startPressed() && !ww.exitPressed()) ww.wait();
				}
				
				// If "X" is pressed in weapon window, main thread finishes (program stops)
				if (ww.exitPressed()) break;
				
				// Creation of the main game window
			    Game g = new Game("Tank Battle", ww.getPlayerWeapons(), ww.getPlayer2Weapons());
			    g.follower.join(); // Wait until game finishes or is interrupted

			    // If game was aborted by user (quit mid-match), break/stop loop
			    if (g.isAborted()) 
			        break; // Exit before game ends

			     // Otherwise show NewGameWindow dialog only when the game ended normally
			    NewGameWindow ngw = new NewGameWindow(g, "", true);
			     synchronized(ngw) {
			        while(ngw.getStartGame() == 0) ngw.wait();
			    }
			    if (ngw.getStartGame() == -1) {
			    	break;
			    }
			    else {
			    	ngw.dispose();
			        if (g != null) g.dispose();
			    }
			}
		} catch(Exception e) {e.printStackTrace();}
	}
}



