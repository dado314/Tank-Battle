package projectiles;

import static java.lang.Math.*;
import java.awt.Graphics;
import scene.Scene;
import tank.Point;
import tank.Tank;

/**
 * This type of projectile has graphical representation. It is drawn as a isosceles triangle with 
 * with small base when compared to its height (see {@link Sniper#draw(Graphics)} and {@link Sniper#Sniper(Tank, Scene, Point, Point)}).
 * Here method {@link Projectile#getCurrentPosition()} is not overridden (ballistic mode only).
 * If enemy tank has been hit, number of lives is decreased by 3. 
 */

public class Sniper extends Projectile {
	private Point[] initVertices = new Point[3], vertices = new Point[3]; // Initial and current characteristic points
	private double baseLength, baseHeight; // Length of base and base height of this projectile

	private Sniper(Tank tank, Scene scene, Point position, Point velocity) {
		super(tank, scene, position, velocity);
		baseLength = 1.2 * tank.getCannonWidth(); baseHeight = 3 * baseLength;
		double x0 = position.getX(), y0 = position.getY();
		initVertices[0] = new Point(x0, y0 + baseLength / 2);
		initVertices[1] = new Point(x0, y0 - baseLength / 2);
		initVertices[2] = new Point(x0 + baseHeight, y0);
		for(int i = 0; i < vertices.length; vertices[i++] = new Point()) ;
	}
	
	/**
	 * This method creates object of this class with given initial position and velocity
	 * and adds it to a scene, where it will be drawn.
	 * @param owner tank that fired this projectile.
	 */
	public static void fireSniper(Tank owner) {
		double cannonAngle = toRadians(owner.getCannonAngle()), v0 = owner.getProjectileVelocity();
		Point position = new Point(
					    owner.getBaseMeanPoint().getX() + owner.getCannonLength() * cos(cannonAngle),
					    owner.getBaseMeanPoint().getY() + owner.getCannonLength() * sin(cannonAngle)
					  ),
			  velocity = new Point(
						v0 * cos(cannonAngle),
						v0 * sin(cannonAngle)
						);
		owner.getScene().addProjectile(new Sniper(owner, owner.getScene(), position, velocity));
	}

	@Override
	protected void draw(Graphics g) {
		super.rotate(initVertices, vertices);
		int[] x = new int[vertices.length], y = new int[vertices.length];
		for(int i = 0; i < vertices.length; i++) {
			x[i] = scene.a(vertices[i].getX());
			y[i] = scene.b(vertices[i].getY());
		}
		g.fillPolygon(x, y, x.length);
	}

	@Override
	public byte livesTaken() {
		return 3;
	}

	@Override
	public boolean hitSuccessful(Tank tank) {
		if (tank != owner) {
			boolean hit = false;
			for(int i = 0; i < vertices.length; i++)
				hit |= Tank.belongs(vertices[i], tank);
			return hit;
		}
		return false;
	}

	@Override
	public String getName() {
		return "Sniper";
	}
}
