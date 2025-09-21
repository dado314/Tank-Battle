package projectiles;

import java.awt.Color;
import java.awt.Graphics;
import scene.Scene;
import tank.Point;
import tank.Tank;
import static java.lang.Math.*;

/**
 * This type of projectile has graphical representation. It is drawn as a circle with 
 * some radius (see {@link SingleShot#draw(Graphics)}. Here method {@link Projectile#getCurrentPosition()}) is not 
 * overridden (ballistic mode only). If enemy tank has been hit number of lives is decreased by 1. 
 */

public class SingleShot extends Projectile {
	
	protected double radius = (Scene.Xmax - Scene.Xmin) / 200; // Radius of this projectile
	
	private SingleShot(Tank tank, Scene scene, Point position, Point velocity) {
		super(tank, scene, position, velocity);
		radius = tank.getCannonWidth();
	}
	
	/**
	 * This constructor should be used only by projectiles that can create another projectiles (for example {@link Star}) and
	 * that are subclasses of this class.
	 * @param color color of this {@link Projectile} object.
	 * @param scene tells where this {@link Projectile} object should be drawn.
	 * @param position initial position of this {@link Projectile} object (at the moment of creation).
	 * @param velocity initial velocity of this {@link Projectile} object (at the moment of creation).
	 */
	protected SingleShot(Color color, Scene scene, Point position, Point velocity) {
		super(color, scene, position, velocity);
	}
	
	// Drawing of a single shot
	@Override
	protected void draw(Graphics g) {
		Point position = getCurrentPosition();
		double x = position.getX(), y = position.getY();
		int w = scene.getWidth(), h = scene.getHeight();
		g.fillOval(
				scene.a(x - radius),
				scene.b(y + radius),
				(int)(2 * radius * ((scene.q() < 1 ? scene.q() : 1) * w - 1) / (Scene.Xmax - Scene.Xmin)),
				(int)(2 * radius * ((scene.q() > 1 ? 1 / scene.q() : 1) * h - 1) / (Scene.Ymax - Scene.Ymin))
				);
	}
	
	/**
	 * @return radius of single shot.
	 */
	public double getRadius() {
		return radius;
	}
	
	/**
	 * This method creates object of this class with given initial position and velocity
	 *  and adds it to a scene, where it will be drawn.
	 * @param owner tank that fired this projectile.
	 * @param deviation angle of deviation.
	 */
	static void fireSingleShot(Tank owner, double deviation) {
		double cannonAngle = toRadians(owner.getCannonAngle()), v0 = owner.getProjectileVelocity();
		deviation = toRadians(deviation);
		Point position = new Point(
					    owner.getBaseMeanPoint().getX() + owner.getCannonLength() * cos(cannonAngle),
					    owner.getBaseMeanPoint().getY() + owner.getCannonLength() * sin(cannonAngle)
					  ),
			  velocity = new Point(
						v0 * cos(cannonAngle + deviation / 2),
						v0 * sin(cannonAngle + deviation / 2)
						);
		owner.getScene().addProjectile(new SingleShot(owner, owner.getScene(), position, velocity));
	}
	
	@Override
	public byte livesTaken() {
		return 1;
	}
	
	// Tank is hit if center of a projectile lies within tank hull.
	@Override
	public boolean hitSuccessful(Tank tank) {
		if (tank != owner)
			return Tank.belongs(getCurrentPosition(), tank);
		return false;
	}
	
	@Override
	public String getName() {
		return "Single Shot";
	}
}
