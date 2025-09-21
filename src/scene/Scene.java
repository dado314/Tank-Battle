package scene;

import java.awt.*;
import tank.*;
import terrain.*;

import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.LinkedList;
import projectiles.Projectile;
import projectiles.Star;

import java.util.Random;
import tank.Point;
import game.Game;

/**
 * This class is used for drawing things that are crucial for the game itself: two tanks,
 * terrain over which they are moving, projectiles (objects of classes that extend {@link Projectile} class), as well as 
 * graphic representation of lives that each tank has.
 */

public class Scene extends Canvas implements Runnable {
	
	public static final double Xmin = 0, Xmax = 16, Ymin = 0, Ymax = 9; // Scene bounds
	private double width = Xmax - Xmin, height = Ymax - Ymin; // Width and height of a scene
	private Function curve; // Terrain
	private Tank tank, tank2; // Players
	private Thread thread; // Thread in charge of drawing scene
	private LinkedList<Projectile> list = new LinkedList<>(); // Linked list for drawing weapons that are on the scene
	private boolean followMouse = false, // Whether or not should tank follow mouse pointer
					playerPlaying = true; // Who is playing, true if it is first player
	private byte numberOfLives = 20; // Number of lives that each tank has
	private Deltoid[] deltoids = new Deltoid[numberOfLives], deltoids2 = new Deltoid[numberOfLives]; // Indicators of lives left for each tank
	private Game game; // Reference to a main game window
	private Graphics graphics; // Graphics object that is used for drawing
	private volatile BufferedImage buffer; // BufferedImage object used in paint(Graphics g) method to prevent flickering
	
	// Class in charge of cannon rotation
	private class CannonRotation extends Thread { 
		@Override
		public void run() {
			Tank tmp = playerPlaying ? tank : tank2;
			double angle = Math.toDegrees(  
									Math.atan2(
											y(getMousePosition().getY()) - tmp.getBaseMeanPoint().getY(),
											x(getMousePosition().getX()) - tmp.getBaseMeanPoint().getX()
										)
								);
			tmp.setCannonAngle(angle);
		}
	}
	
	/**
	 * @param game reference to a main game window ({@link Game}).
	 * @param playerWeapons names of weapons for the blue tank.
	 * @param player2Weapons names of weapons for the red tank.
	 */
	public Scene(Game game, String[] playerWeapons, String[] player2Weapons) {
		this.game = game;
		
		// whenever mouse is moved and there is permission to follow mouse pointer 
		// cannon of tank that is next to play will be "lined up" with mouse pointer
		this.addMouseMotionListener(new MouseAdapter() {
			@Override
			public void mouseMoved(MouseEvent me) {
				if (followMouse)
					new CannonRotation().start();
			}
		});
		
		// by clicking on the scene tank cannon looses permission to follow mouse pointer
		this.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent me) {
				followMouse = false;
				Scene.this.game.enableComponents();
			}
			
		});
		
		// generating terrain using object of type java.util.Random
		var rnd = new Random();
		double n = rnd.nextDouble();
		if (n <= 1 / 3.)
			curve = new ConstantFunction(rnd.nextDouble(0.6 * Ymax));
		else 
			if (n > 1 / 3. && n <= 2 / 3.) {
				double H = (0.1 + 0.5 * rnd.nextDouble()) * Ymax,
					   m = (0.2 + 0.6 * rnd.nextDouble()) * Xmax,
					   s = 5 + 5 * rnd.nextDouble();
				curve = new BellCurve(H, m, s);
			}
			else {
				double H1 = (0.1 + 0.3 * rnd.nextDouble()) * Ymax,
					   m1 = (0.2 + 0.6 * rnd.nextDouble()) * Xmax,
					   s1 = 0.5 + 9.5 * rnd.nextDouble(),
					   H2 = (0.1 + 0.3 * rnd.nextDouble()) * Ymax,
					   m2 = (0.2 + 0.6 * rnd.nextDouble()) * Xmax,
					   s2 = 0.5 + 9.5 * rnd.nextDouble();
				if (Math.abs(m1 - m2) < 1.e-3 && H1 + H2 > 0.6 * Scene.Ymax) H1 = H2 = Scene.Ymax / 4;
				curve = new BimodalBellCurve(H1, m1, s1, H2, m2, s2);
			}
		
		// Creating two tanks
		double tmp = width / 20; //length of the upper base of a tank
		tank = new Tank(
					"BLUE", new Color(23, 103, 230), this, curve,
					(0.02 + 0.45 * rnd.nextDouble()) * Xmax, tmp,
					0.6 * tmp, 0.3 * tmp, 0.4 * tmp, 30, numberOfLives, playerWeapons
				);
		tank2 = new Tank(
					"RED", new Color(224, 32, 35), this, curve,
					Xmax - (0.02 + 0.45 * rnd.nextDouble()) * Xmax, tmp,
					0.6 * tmp, 0.3 * tmp, 0.4 * tmp, 150, numberOfLives, player2Weapons
				);
		
		// Setting enemies
		tank.setEnemy(tank2);
		tank2.setEnemy(tank);
		
		// Creating indicators of how many lives each tank has
		double step = width / 40, x = step;
		for (int i = 0; i < deltoids.length; i++) {
			deltoids[i] = new Deltoid(this, new Point(x - step/2, Ymax - height / 20), height / 40, width / 40, tank.getColor());
			deltoids2[i] = new Deltoid(this, new Point(Xmax - (x - step / 2), Ymax - height / 20), height / 40, width / 40, tank2.getColor());
			x += step;
		}
		
		// Creating and starting a thread which draws everything that needs to be drawn on the scene.
		thread = new Thread(this); thread.start();
	}
	
	// Method which draws everything that needs to be drawn on the scene
	private void draw() {
		// Erasing what has previously been drawn by graphics object
		graphics.fillRect(0, 0, getWidth(), getHeight());
		
		// Drawing sky
		graphics.setColor(new Color(176, 230, 252));
		graphics.fillRect(0, 0, getWidth(), getHeight());
		
		// Drawing terrain
		graphics.setColor(new Color(124, 219, 30));
		int N = 302;
		double dx = (Scene.Xmax - Scene.Xmin) / (N - 2); 
		int[] x = new int[N + 2], y = new int[N + 2];

		double tmp = Scene.Xmin;
		for (int i = 0; i < N; i++) {
		    x[i] = a(tmp);
		    y[i] = b(curve.valueAt(tmp));
		    tmp += dx; 
		}

		x[N]   = a(Scene.Xmax) + 1; 
		y[N]   = getHeight() + 1;
		x[N+1] = a(Scene.Xmin); 
		y[N+1] = getHeight() + 1;

		graphics.fillPolygon(x, y, N + 2);
		
		// Synchronize on scene while iterating and updating projectiles as well as drawing them if necessary
		synchronized(this) {
			var iter = list.iterator();
			while(iter.hasNext()) {
				Projectile pro = iter.next();
				if (pro.canRemove()) {
					if (pro.hitSuccessful(tank)) {
						tank.decreaseLivesBy(pro.livesTaken());
					}
					if (pro.hitSuccessful(tank2)) {
						tank2.decreaseLivesBy(pro.livesTaken());
					}
					if (pro instanceof Star) ((Star)pro).finishMovement();
					iter.remove();
				}
				else pro.draw();
			}
			if (list.isEmpty()) notifyAll();
		}
		
		// Draw remaining lives indicators (deltoids) for both tanks
		((Graphics2D) graphics).setStroke(new BasicStroke(2));
		for (int i = 0; i < tank.getLivesLeft(); deltoids[i++].draw());
		for (int i = 0; i < tank2.getLivesLeft(); deltoids2[i++].draw());
		((Graphics2D) graphics).setStroke(new BasicStroke(1));
		
		// Drawing tanks
		tank.draw();
		tank2.draw();
	}
	
	/**
	 * @return first player, i.e. blue tank
	 */
	public Tank getPlayer() {
		return tank;
	}
	
	/**
	 * @return second player, i.e. red tank
	 */
	public Tank getPlayer2() {
		return tank2;
	}
	
	/** 
	 * @return terrain which tanks are moving over
	 */
	public Function getTerrain() {
		return curve;
	}
	
	/**
	 * This method sets whether or not mouse pointer should be followed by cannon of whichever tank is playing
	 * @param followMouse permission for cannon to follow or not to follow mouse pointer
	 */
	public void followMouse(boolean followMouse) {
		this.followMouse = followMouse;
	}
	
	/**
	 * @param t if t is "true" then the first player is playing, otherwise it's the second player
	 */
	public void firstPlaying(boolean t) {
		playerPlaying = t;
	}
	
	/**
	 * @return graphics context which is used for drawing
	 */
	public Graphics getBuffGraphics() {
		return graphics;
	}
	
	
	/**
	 * This method adds a new projectile (see {@link Projectile}) that should be drawn on this {@link Scene} object.
	 * @param projectile a new projectile that should be drawn
	 */
	public synchronized void addProjectile(Projectile projectile) {
		list.add(projectile);
	}
	
	/**
	 * @return number of projectiles that should be drawn on this {@link Scene}.
	 */
	public synchronized int projectileNumber() {
		return list.isEmpty() ? 0 : list.size();
	}
	
	/**
	 * @return scale factor between logic and physical coordinate system
	 *  of this {@link Scene} object that prevents distortion
	 */
	public double q() {
		return width * getHeight() / (height * getWidth());
	}
	
	/**
	 * @param x x-coordinate of world coordinate system
	 * @return a-coordinate of device coordinate system
	 */
	public int a(double x) {
		double q = q();
		return (int)(Math.round(((x - Xmin) / (Xmax - Xmin) * ((q < 1 ? q : 1) * getWidth() - 1))));
	}
	
	/**
	 * @param y y-coordinate of world coordinate system
	 * @return b-coordinate of device coordinate system
	 */
	public int b(double y) {
		double q = q();
		return (int)(Math.round(((Ymax - y) / (Ymax - Ymin) * ((q > 1 ? 1 / q : 1) * getHeight() - 1))));
	}
	
	/**
	 * @param a a-coordinate of device coordinate system
	 * @return x x-coordinate of world coordinate system
	 */
	public double x(double a) {
		double q = q();
		return Xmin + a * (Xmax - Xmin) / ((q < 1 ? q : 1) * getWidth() - 1);
	}
	
	/**
	 * @param b b-coordinate of device coordinate system
	 * @return y y-coordinate of world coordinate system
	 */
	public double y(double b) {
		double q = q();
		return Ymax - b * (Ymax - Ymin) / ((q > 1 ? 1 / q : 1) * getHeight() - 1);
	}
	
	/**
	 * This method stops this {@link Scene} object of drawing anything else.
	 * By calling this method this {@link Scene} can no longer draw any object.
	 */
	public void finishDrawing() {
		thread.interrupt();
		for(Projectile p : list) 
			if (p instanceof Star) ((Star)p).finishMovement();
	}
	
	private boolean drawing = false; // Drawing permission
	
	/**
	 * This method gives permission to this {@link Scene} object to start drawing what's need to be drawn.
	 */
	public synchronized void startDrawing() {
		drawing = true;
		notify();
	}
	
	/**
	 * This method pauses this {@link Scene}, i.e. this {@link Scene} object can proceed drawing if given a permission.
	 */
	public void stopDrawing() {
		drawing = false;
	}
	
	@Override
	public void run() {
		try {
			// Cyclic drawing
			while(!Thread.interrupted()) {
				synchronized(this) {
					while(!drawing) wait();
				}
				if (buffer == null || buffer.getWidth() != getWidth() || buffer.getHeight() != getHeight())
					buffer = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
				// Important: graphics is initialized not by graphics context of this scene but by buffer's graphics context
				graphics = buffer.createGraphics(); 
				draw();
				graphics.dispose();
				repaint();
				Thread.sleep(16);
			}
		}
		catch(InterruptedException e) {}
	}
	
	@Override
	public void paint(Graphics g) {
		BufferedImage img = buffer;
		if (img != null) g.drawImage(img, 0, 0, null);
	}
	
	@Override
	public void update(Graphics g) {
		paint(g);
	}
	
	/**
	 * @return "true" if there is at least one projectile (see {@link Projectile}) on scene that has to be drawn.
	 */
	public boolean hasProjectiles() {
		return !list.isEmpty();
	}
}

