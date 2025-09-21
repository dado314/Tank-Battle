package projectiles;

import tank.Point; // Here class Point is used like a vector
import tank.Tank;
import scene.Scene;

import static java.lang.Math.cos;
import static java.lang.Math.sin;

import java.awt.Color;
import java.awt.Graphics;

/**
 * This abstract class provides basic functions that needs to be further refined by the subclasses.
 * For example, different types of projectiles (objects which classes extend {@link Projectile}) are moving or flying 
 * differently. Objects of classes that extend this class can be created only through {@link Projectile#fire(Tank, String)} method.
 */

public abstract class Projectile {
	
	protected Point initialPosition, initialVelocity; // Initial position and velocity at the moment of creation
	protected Point position; // Current position
	protected Scene scene; // Scene where this projectile needs to be drawn
	protected Color color; // Color of this projectiles
	protected long timeCreated = System.currentTimeMillis(); // Moment of creation
	protected Tank owner; // Tank that created this projectile
	
	/**
	 * Instances of the classes that extend {@link Projectile} class can only be created using this method.
	 * @param tank tank that fired this projectile
	 * @param name name of this projectile
	 */
	public static void fire(Tank tank, String name) {
		switch(name) {
			case "Single Shot" -> SingleShot.fireSingleShot(tank, 0);
			case "Double Shot" -> {
				SingleShot.fireSingleShot(tank, 5);
				SingleShot.fireSingleShot(tank, -5);
			}
			case "Triple Shot" -> {
				SingleShot.fireSingleShot(tank, 5);
				SingleShot.fireSingleShot(tank, 0);
				SingleShot.fireSingleShot(tank, -5);
			}
			case "Sniper" -> Sniper.fireSniper(tank);
			case "Rocket" -> Rocket.fireRocket(tank);
			case "Cruiser" -> Cruiser.fireCruiser(tank);
			case "Star" -> Star.fireStar(tank);
		}
	}
	
	/**
	 * Different types of projectiles has different shapes. In many cases projectiles, for the purpose of better animation,
	 * are rotating around the projectile center (center is given by {@link Projectile#getCurrentPosition()}) while flying.
	 * So, this method does just that. In order to draw or rotate a projectile, there are some characteristic points. For example, if we
	 * want to draw a triangle shape, the characteristic points might be its vertices, and knowing their initial coordinates
	 * triangle can be rotated by arbitrary angle around its center or one of those vertices etc.
	 * @param initVer characteristic points coordinates at the moment of creation.
	 * @param currVer characteristic points coordinates at the moment of invoking this method.
	 * @param angl angle which this projectile should be rotated for. If this parameter is array of length 0, than projectile
	 * will rotate by the angle given by its speed components.
	 */
	protected void rotate(Point[] initVer, Point[] currVer, double... angl) {
		Point M = getCurrentPosition(), velocity = getCurrentVelocity();
		double xM = M.getX(), yM = M.getY(),
			   x0 = initialPosition.getX(),
			   y0 = initialPosition.getY(),
			   angle = angl.length == 0 ? Math.atan2(velocity.getY(), velocity.getX()) : angl[0];
		for (int i = 0; i < currVer.length; i++) {
			double x = initVer[i].getX(), y = initVer[i].getY();
			currVer[i].setX(xM + (x - x0) * cos(angle) - (y - y0) * sin(angle));
			currVer[i].setY(yM + (x - x0) * sin(angle) + (y - y0) * cos(angle));
		}
	}
	
	/**
	 * @param tank object that created this {@link Projectile} object.
	 * @param scene tells where this {@link Projectile} object should be drawn.
	 * @param position initial position of this {@link Projectile} object (at the moment of creation).
	 * @param velocity initial velocity of this {@link Projectile} (at the moment of creation).
	 */
	public Projectile(Tank tank, Scene scene, Point position, Point velocity) {
		owner = tank;
		this.scene = scene; this.color = tank.getColor();
		this.position = position;
		initialPosition = new Point(position.getX(), position.getY());
		initialVelocity = velocity;
	}
	
	/**
	 * This constructor should be used only by projectiles that can create another projectiles (for example {@link Star}).
	 * @param color color of this {@link Projectile} object.
	 * @param scene tells where this {@link Projectile} object should be drawn.
	 * @param position initial position of this {@link Projectile} object (at the moment of creation).
	 * @param velocity initial velocity of this {@link Projectile} object (at the moment of creation).
	 */
	protected Projectile(Color color, Scene scene, Point position, Point velocity) {
		owner = null;
		this.scene = scene; this.color = color;
		this.position = position;
		initialPosition = new Point(position.getX(), position.getY());
		initialVelocity = velocity;
	}
	
	/**
	 * @return initial position of this projectile (at the moment of creation).
	 */
	public Point getInitialPosition() {
		return initialPosition;
	}
	
	/**
	 * @return initial velocity of this projectile (at the moment of creation).
	 */
	public Point getInitialVelocity() {
		return initialVelocity;
	}
	
	/**
	 * @return {@link Tank} object that fired this projectile.
	 */
	public Tank getOwner() {
		return owner;
	}
	
	/**
	 * Point returned by this method differs depending for which kind of projectile this method is called.
	 * For example, if the projectile has circle shape, the value of this method will be coordinates of the center of 
	 * circle. If the shape is different this might not be the case (because calculation of characteristic points are
	 * much easier for picking some other point than the center of projectile that needs to be rotated or drawn).
	 * Within this method it is implemented physics for ballistic projectile. If there is some other type of projectile
	 * motion than subclass should override this method.
	 * @return current position of this projectile (at the moment of invoking this method).
	 */
	public Point getCurrentPosition() {
		long dt = System.currentTimeMillis() - timeCreated;
		position = new Point(
				initialPosition.getX() + initialVelocity.getX() * dt / 1000.,
				initialPosition.getY() + initialVelocity.getY() * dt / 1000. - 0.5 * 10 * dt / 1000. * dt / 1000.
			);
		return position;
	}
	
	/**
	 * @return current velocity of this projectile (at the moment of invoking this method).
	 */
	public Point getCurrentVelocity() {
		long dt = System.currentTimeMillis() - timeCreated;
		return new Point(
					initialVelocity.getX(),
					initialVelocity.getY() - 10 * dt / 1000.
				);
	}
	
	/**
	 * This method draws projectile on the given scene (given at the moment of creation).
	 */
	public void draw() {
		Graphics g = scene.getBuffGraphics();
		g.setColor(color);
		draw(g); 
	} 
	
	/**
	 * @return "true" if this projectile can be safely removed from the scene (not to be drawn again).
	 */
	public boolean canRemove() {
		return position.getX() > Scene.Xmax || position.getX() < Scene.Xmin ||
			   scene.getTerrain().valueAt(position.getX()) >= position.getY() ||
			   hitSuccessful(owner.getEnemyTank());
	}
	
	/**
	 * This method draws specific types of projectiles.
	 * @param g graphics context of the component where the projectile should be drawn.
	 */
	protected abstract void draw(Graphics g);
	
	/**
	 * @return number of lives that are taken from enemy tank if it is being hit by this projectile. 
	 */
	public abstract byte livesTaken();
	
	/**
	 * @param tank the enemy tank. 
	 * @return "true" if this projectile has hit the enemy tank.
	 */
	public abstract boolean hitSuccessful(Tank tank);
	
	/**
	 * @return name of this projectile.
	 */
	public abstract String getName();
}
