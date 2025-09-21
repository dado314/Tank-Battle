package tank;

import scene.Scene;
import static java.lang.Math.*;
import terrain.Function;
import projectiles.*;
import java.awt.*;

/**
 * This class represents tank. Objects of this class have graphical representation
 * given by {@link Tank#draw()} method. Tank can move from left to right and vice versa, on a given 
 * terrain represented by one of classes that implements {@link Function} interface.
 * Tank has some number of different projectiles (see {@link Projectile}) that can fire with different speeds and angles.
 * Angles are given by the tank's cannon angle.
 */

public class Tank implements Runnable {
	
	private TankHull hull; // Tank hull
	private Cannon cannon; // Tank cannon
	private Turret turret; // Tank turret
	private Scene scene; // Scene where tank should be drawn
	private Function curve; // Terrain or curve on which the tank moves
	private Color color; // Color of the tank
	private byte lives = 5; // Number of lives
	
	private Point baseMean = new Point();// Midpoint of the longer base of the hull
	private double inclination, prevInclination; // Current and previous angle of inclination
	private double cannonAngle = 75; // Cannon angle
	private volatile Thread thread; // Thread in charge of moving a tank
	private double v0 = 1.25; // Velocity of a moving tank
	private String name; // Tank name
	private String[] weaponNames; // Names of weapons that tank has on its disposal
	
	public static final double PROJECTILE_MAX_VELOCITY = sqrt(10 * (Scene.Xmax - Scene.Xmin) / sin(2 * toRadians(75))), // Max velocity of a projectile
							   PROJECTILE_MIN_VELOCITY = 0.02 * PROJECTILE_MAX_VELOCITY; // min velocity of a projectile
	public static final int NUMBER_OF_MOVES = 4; // Max number of moves tank can have
	private volatile int currNumOfMoves = 0; // Number of moves tank used 
	private Tank enemy; // Enemy tank
	
	private Label writeAngle; // Label for writing a cannon Angle
	private Label readWeapon; // Label for reading and writing weapons 
	
	// Sets baseMean point between points A and B
	private void setBaseMean(Point A, Point B) {
		baseMean.setX(0.5 * (A.getX() + B.getX()));
		baseMean.setY(0.5 * (A.getY() + B.getY()));
	}
	
	// Setting origin of the turret based on inclination
	private void setTurretOrigin() {
		inclination = toRadians(inclination); 
		turret.origin.setX(baseMean.getX() - turret.radius * cos(30. / 2) * sin(inclination));
		turret.origin.setY(baseMean.getY() + turret.radius * cos(30. / 2) * cos(inclination));
		inclination = toDegrees(inclination);
	}
	
	/**
	 * @param name name of this {@link Tank} object.
	 * @param color color of this {@link Tank} object.
	 * @param scene scene where this {@link Tank} object should be drawn.
	 * @param curve terrain which tank moves over.
	 * @param position x-coordinate of this {@link Tank} object center (hull center).
	 * @param base1 length of the upper base.
	 * @param base2 length of the lower base.
	 * @param height distance between the upper and lower base.
	 * @param r radius of a tank turret.
	 * @param cannonAngle initial angle of the tank measured with respect to x-axis of the scene object.
	 * @param lives number of initial lives this {@link Tank} object has.
	 * @param weaponNames weapon names that this {@link Tank} object has in its disposal.
	 */
	public Tank(String name, Color color, Scene scene, Function curve,
				double position, double base1, double base2, double height,
				double r, double cannonAngle, byte lives, String[] weaponNames) {
		this.name = name;
		this.scene = scene;
		this.curve = curve;
		this.color = color;
		this.lives = lives;
		this.weaponNames = weaponNames;
		projectilesLeft = weaponNames.length;
		double y = curve.valueAt(position); // Y-corrdinate of tank center
		inclination = atan2(curve.derivativeAt(position), 1);
		hull = new TankHull(
					this.scene, color,
					new Point(
								position - height / 2 * sin(inclination),
								y + height / 2 * cos(inclination)
							),
					base1, base2, height
				);
		inclination = toDegrees(inclination);
		prevInclination = inclination;
		hull.rotate(inclination); // Rotation is necessary in order for the tank to be "lined up" with terrain
		setBaseMean(hull.getA(), hull.getB()); 
		turret = new Turret(scene, color, new Point(), r);
		setTurretOrigin();
		this.cannonAngle = cannonAngle;
		cannon = new Cannon(scene, baseMean, (base1 + base2) / 2, (base1 + base2) / 20);
	}
	
	/**
	 * @return this {@link Tank} object name.
	 */
	public String getName() {
		return name;
	}
	
	/**
	 * @return this {@link Tank} object color.
	 */
	public Color getColor() {
		return color;
	}
	
	/**
	 * @param cannonAngle angle in degrees to which this {@link Tank} cannon angle should be set.
	 */
	public synchronized void setCannonAngle(double cannonAngle) {
		this.cannonAngle = cannonAngle;
		writeAngle.setText(round(cannonAngle) + Character.toString('\u00B0'));
	}
	
	/**
	 * @return current cannon angle in degrees with respect to x-axis of a given {@link Scene} object at initialization.
	 */
	public double getCannonAngle() {
		return cannonAngle;
	}
	
	/**
	 * This method must be called only once, at the game initialization.
	 * @param label where this {@link Tank} objects writes its current cannon angle.
	 */
	public void setWritingLabel(Label label) {
		this.writeAngle = label;
		this.writeAngle.setText(round(cannonAngle) + Character.toString('\u00B0'));
	}
	
	/**
	 * @return {@link java.awt.Label} which is used to display a cannon angle.
	 */
	public Label getWritingLabel() {
		return writeAngle;
	}
	
	/**
	 * This method has to be called only once, at the game initialization.
	 * @param label is used to read and display weapons from disposal.
	 */
	public void setWeaponLabel(Label label) {
		readWeapon = label;
	}
	
	/**
	 * @return {@link Label} object that is used for reading and writing weapons from disposal.
	 */
	public Label getWeaponLabel() {
		return readWeapon;
	}
	
	/**
	 * @return {@link Point} object that represents point in a middle of upper hull base.
	 */
	public Point getBaseMeanPoint() {
		return baseMean;
	}
	
	/**
	 * @return length of this {@link Tank} object's cannon length.
	 */
	public double getCannonLength() {
		return cannon.length;
	}
	
	/**
	 * @return length of this {@link Tank} object's cannon width.
	 */
	public double getCannonWidth() {
		return cannon.width;
	}
	
	/**
	 * @return {@link Scene} object that is used for drawing of this {@link Tank} object.
	 */
	public Scene getScene() {
		return scene;
	}
	
	/**
	 * @param enemy enemy tank of this {@link Tank} object.
	 */
	public void setEnemy(Tank enemy) {
		if (this != enemy) this.enemy = enemy;
	}
	
	/**
	 * @return enemy enemy {@link Tank} object of this {@link Tank} object.
	 */
	public Tank getEnemyTank() {
		return enemy;
	}
	
	/**
	 * @param p
	 * @param tank
	 * @return "true" if object p of type {@link Point} belongs to a given {@link Tank} object.
	 * 			Point p belongs to a given tank if it is within its hull with some small toleration.
	 */
	public static boolean belongs(Point p, Tank tank) {
		double ca = (tank.getB().getX() - tank.getA().getX()) * (p.getY() - tank.getA().getY()) -
					(tank.getB().getY() - tank.getA().getY()) * (p.getX() - tank.getA().getX()),
			   cb = (tank.getC().getX() - tank.getB().getX()) * (p.getY() - tank.getB().getY()) -
					(tank.getC().getY() - tank.getB().getY()) * (p.getX() - tank.getB().getX()),
			   cc = (tank.getD().getX() - tank.getC().getX()) * (p.getY() - tank.getC().getY()) -
					(tank.getD().getY() - tank.getC().getY()) * (p.getX() - tank.getC().getX()),
			   cd = (tank.getA().getX() - tank.getD().getX()) * (p.getY() - tank.getD().getY()) -
					(tank.getA().getY() - tank.getD().getY()) * (p.getX() - tank.getD().getX()),
		   eps = 1e-3;
	return ca < eps && cb < eps && cc < eps && cd < eps;
	}
	
	private double projectileVelocity = 0.5 * PROJECTILE_MAX_VELOCITY; // Projectile velocity that will be fired by tank
	
	/**
	 * Sets the velocity of  {@link Projectile} objects that are created in {@link Tank#fire()} method
	 * as percents of {@link Tank#PROJECTILE_MAX_VELOCITY}
	 * @param v percents of  {@link Tank#PROJECTILE_MAX_VELOCITY}
	 */
	public void setProjectileVelocity(double v) {
		projectileVelocity = v * PROJECTILE_MAX_VELOCITY / 100.;
		if (v > 100) projectileVelocity = PROJECTILE_MAX_VELOCITY;
		if (v <= 0) projectileVelocity = PROJECTILE_MIN_VELOCITY;
	}
	
	/**
	 * @return velocity of {@link Projectile} objects that are created in {@link Tank#fire()} method
	 */
	public double getProjectileVelocity() {
		return projectileVelocity;
	}
	
	/**
	 * @return the velocity of  {@link Projectile} objects that are created in {@link Tank#fire()} method
	 * as percents of {@link Tank#PROJECTILE_MAX_VELOCITY}
	 */
	public double getProjectileVelocityInPercents() {
		return 100 * projectileVelocity / PROJECTILE_MAX_VELOCITY;
	}
	
	private int projectilesLeft = 5, currWeaponIndex = 0; // Number of projectiles in disposal and index of the current weapon
	
	/**
	 * This method displays currently chosen weapon on {@link java.awt.Label}.
	*/
	public void currWeapon() {
		if (projectilesLeft == 0) {
			readWeapon.setText("No Weapons");
			return;
		}
		readWeapon.setText(weaponNames[currWeaponIndex]);
	}
	
	/**
	 * This method chooses next weapon in disposal.
	*/
	public void nextWeapon() {
		int startIndex = currWeaponIndex;
		while(true) {
			currWeaponIndex = (currWeaponIndex + 1) % weaponNames.length;
			if (weaponNames[currWeaponIndex] != null) {
				readWeapon.setText(weaponNames[currWeaponIndex]);
				break;
			}
			if (currWeaponIndex == startIndex) {
				readWeapon.setText("No weapons");
				break;
			}
		}
	}
	
	/**
	 * This method chooses previous weapon in disposal.
	*/
	public void prevWeapon() {
		int startIndex = currWeaponIndex;
		while(true) {
			currWeaponIndex = (currWeaponIndex - 1 + weaponNames.length) % weaponNames.length;
			if (weaponNames[currWeaponIndex] != null) {
				readWeapon.setText(weaponNames[currWeaponIndex]);
				break;
			}
			if (currWeaponIndex == startIndex) {
				readWeapon.setText("No weapons");
				break;
			}
		}
	}
	
	/**
	 * This method creates specific {@link Projectile} object based on its name (that is, currently chosen weapon),
	 * with a given velocity and adding it to {@link Scene} object, where will be drawn.
	*/
	public synchronized void fire() {
	    if (projectilesLeft == 0) {
	        readWeapon.setText("No Weapons");
	        return;
	    }
	    int idx = currWeaponIndex;
	    if (weaponNames[idx] == null) {
	        idx = -1;
	        for (int i = 0; i < weaponNames.length; i++) {
	            if (weaponNames[i] != null) { 
	            	idx = i; break;
	            }
	        }
	        if (idx == -1) { 
	        	readWeapon.setText("No Weapons");
	        	return; 
	        }
	    }
	    
	    Projectile.fire(this, weaponNames[idx]);
	    weaponNames[idx] = null;
	    projectilesLeft--;
	    
	    // Update current weapon index and label to next non-null or "No Weapons"
	    currWeaponIndex = -1;
	    for (int i = 0; i < weaponNames.length; i++) {
	        if (weaponNames[i] != null) { currWeaponIndex = i; readWeapon.setText(weaponNames[i]); break; }
	    }
	    if (projectilesLeft == 0 || currWeaponIndex == -1) {
	        readWeapon.setText("No Weapons");
	    }
	}
	
	/**
	 * @return how many weapons tank has in its disposal.
	 */
	public synchronized int projectilesLeft() {
		return projectilesLeft;
	}
	
	/**
	 * This method allows to this {@link Tank} object to move forward.
	*/
	public void moveForward() {
		if (currNumOfMoves < NUMBER_OF_MOVES) {
			v0 = (Scene.Xmax - Scene.Xmin) / 16;
			thread = new Thread(this); thread.start();
			currNumOfMoves++;
		}
	}
	
	/**
	 * This method allows to this {@link Tank} object to move backward.
	*/
	public void moveBackward() {
		if (currNumOfMoves < NUMBER_OF_MOVES) {
			v0 = -(Scene.Xmax - Scene.Xmin) / 16;
			thread = new Thread(this); thread.start();
			currNumOfMoves++;
		}
	}
	
	/**
	 * @return number of moves left this tank can make
	 */
	public int movesLeft() {
		return NUMBER_OF_MOVES - currNumOfMoves;
	}
	
	/**
	 * 
	 * @return "true" if this {@link Tank} object is moving.
	*/
	public boolean isMoving() {
		return thread != null;
	}
	
	/**
	 * @return hull vertex A of type {@link Point} of this {@link Tank} object.
	 */
	public Point getA() {
		return hull.getA();
	}
	
	/**
	 * @return hull vertex B of type {@link Point} of this {@link Tank} object.
	 */
	public Point getB() {
		return hull.getB();
	}
	
	/**
	 * @return hull vertex C of type {@link Point} of this {@link Tank} object.
	 */
	public Point getC() {
		return hull.getC();
	}
	
	/**
	 * @return hull vertex D of type {@link Point} of this {@link Tank} object.
	 */
	public Point getD() {
		return hull.getD();
	}
	
	/**
	 * @return hull's center of this {@link Tank} object.
	 */
	public Point getCenter() {
		return hull.center;
	}
	
	// run() method in charge of moving a tank
	@Override
	public void run() {
		long t1 = 0, t2 = 5, timePassed = 0;
		try {
			while(!Thread.interrupted() && timePassed <= 2000) {
				synchronized(this) {
					if (v0 > 0 && hull.center.getX() < Scene.Xmax || v0 < 0 && hull.center.getX() > Scene.Xmin) {
						hull.moveCenter(t2 - t1, v0, prevInclination);
						inclination = toDegrees(atan2(curve.derivativeAt(hull.center.getX()), 1));
						prevInclination = inclination;
						hull.rotate(inclination);
						setBaseMean(hull.getA(), hull.getB());
						setTurretOrigin();
					}
					t1 = System.currentTimeMillis();
				}
				Thread.sleep(5);
				t2 = System.currentTimeMillis();
				timePassed += t2 - t1;
			}
		} 
		catch(InterruptedException e) {}
		finally {
			synchronized(this) {
				thread = null;
				notifyAll();
			}
		}
	}
	
	/**
	 * Making this {@link Tank} object to finish moving as soon as possible.
	 */
	public void finishMoving() {
		thread.interrupt();
	}
	
	/**
	 * This method draws this {@link Tank} object on a {@link Scene} object that has been used during initialization.
	 */
	public synchronized void draw() {
		cannon.draw(cannonAngle);
		((Graphics2D)scene.getBuffGraphics()).setStroke(new BasicStroke(2));
		turret.draw(inclination, 45);
		hull.draw();
		((Graphics2D)scene.getBuffGraphics()).setStroke(new BasicStroke(1));
		
	}
	
	/**
	 * @param number of lives that should be taken away to this {@link Tank} object.
	 */
	public synchronized void decreaseLivesBy(byte number) {
		lives -= number;
	}
	
	/**
	 * @return the number of lives this {@link Tank} object has.
	 */
	public synchronized byte getLivesLeft() {
		return lives;
	}
}