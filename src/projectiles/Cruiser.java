package projectiles;

import static java.lang.Math.*;
import java.awt.Graphics;
import scene.Scene;
import tank.Point;
import tank.Tank;
import terrain.Function;

/**
 * This type of projectile has two shapes: circle shape when flying (ballistic mode)
 * and when projectile has contact with terrain - rolling shape (rolling mode). When in rolling mode
 * this projectile will roll over terrain for no less than 2 seconds before scene deletes it (see {@link Cruiser#getCurrentPosition()}).
 * If enemy tank is hit by this type of projectile its lives will be decreased by 1.
 * For graphical representation see {@link Cruiser#draw(Graphics)}.
 */

public class Cruiser extends Projectile {
	
	private Function terrain; // Terrain which this cruiser will roll over.
	private Point[] initVertices = new Point[3], vertices = new Point[3]; // Initial and current characteristic points
	private double unit; // Measure unit - used for drawing purposes
	private boolean rolling = true; // True if this cruiser is in rolling mode
	private Point switchingPoint = new Point(); // Coordinates at which this cruiser hits the ground (terrain)
	private long switchingMoment; // Moment of time when cruiser hits the ground
	private double rollingSpeed = 2, omega = 7.5 * PI; // Speed at which cruiser travels while on the ground and rotation speed
	
	// The most important part is the initialization of measure unit as well as initial characteristic points
	private Cruiser(Tank tank, Scene scene, Point position, Point velocity) {
		super(tank, scene, position, velocity);
		terrain = scene.getTerrain();
		double x0 = position.getX(), y0 = position.getY();
		unit = tank.getCannonWidth();
		initVertices[0] = new Point(x0, y0 + unit);
		initVertices[1] = new Point(x0 - 0.5 * sqrt(3) * unit, y0 - 0.5 * unit);
		initVertices[2] = new Point(x0 + 0.5 * sqrt(3) * unit, y0 - 0.5 * unit);
		for(int i = 0; i < vertices.length; vertices[i++] = new Point());
	}
	
	
	/**
	 * This method creates object of this class with given initial position and velocity
	 * and adds it to a scene, where it will be drawn.
	 * @param owner tank that fired this projectile.
	 */
	public static void fireCruiser(Tank owner) {
		double cannonAngle = toRadians(owner.getCannonAngle()), v0 = owner.getProjectileVelocity();
		Point position = new Point(
					    owner.getBaseMeanPoint().getX() + owner.getCannonLength() * cos(cannonAngle),
					    owner.getBaseMeanPoint().getY() + owner.getCannonLength() * sin(cannonAngle)
					  ),
			  velocity = new Point(
						v0 * cos(cannonAngle),
						v0 * sin(cannonAngle)
						);
		owner.getScene().addProjectile(new Cruiser(owner, owner.getScene(), position, velocity));
	}

	@Override
	protected void draw(Graphics g) {
		if (terrain.valueAt(position.getX()) >= position.getY()) drawRollingShape(g);
		else drawShape(g);
	}
	
	// While on the ground cruiser will have another shape given by this method
	private void drawRollingShape(Graphics g) {
		double theta = -directionCoeff() * omega * (System.currentTimeMillis() - switchingMoment) / 1000.;
		rotate(initVertices, vertices, theta);
		for(int i = 0; i < vertices.length; i++) {
			double xi = vertices[i].getX(), yi = vertices[i].getY();
			int w = scene.getWidth(), h = scene.getHeight();
			g.fillOval(
					  scene.a(xi - unit),
					  scene.b(yi + unit),
					  (int)(2 * unit * ((scene.q() < 1 ? scene.q() : 1) * w - 1) / (Scene.Xmax - Scene.Xmin)),
					  (int)(2 * unit * ((scene.q() > 1 ? 1 / scene.q() : 1) * h - 1) / (Scene.Ymax - Scene.Ymin))
					);
		}
	}
	
	// While still flying cruiser fill have circle shape
	private void drawShape(Graphics g) {
		Point position = getCurrentPosition();
		double x = position.getX(), y = position.getY();
		int w = scene.getWidth(), h = scene.getHeight();
		g.fillOval(
				  scene.a(x - unit),
				  scene.b(y + unit),
				  (int)(2 * unit * ((scene.q() < 1 ? scene.q() : 1) * w - 1) / (Scene.Xmax - Scene.Xmin)),
				  (int)(2 * unit * ((scene.q() > 1 ? 1 / scene.q() : 1) * h - 1) / (Scene.Ymax - Scene.Ymin))
				);
	}
	
	// Depending on angle of a tank that fired a cruiser its rotation will be clockwise or counterclockwise.
	// This method takes that fact into account.
	private int directionCoeff() {
		int coeff = 1;
		double angle = owner.getCannonAngle();
		if (90 < angle && angle < 180 || -180 < angle && angle < -90 ) coeff = -1;
		if (angle == 90 || angle == -90)
			if (random() < 0.5) coeff = -1;
		return coeff;
	}
	
	private double currMoment, prevMoment; // Used when cruiser is in the rolling mode
	
	@Override
	public Point getCurrentPosition() {
		if (terrain.valueAt(position.getX()) < position.getY())
			ballisticMode();
		else 
			rollingMode();
		
		return position;
	}
	
	// Ballistic mode physics
	private void ballisticMode() {
		super.getCurrentPosition();
		switchingPoint.setX(position.getX()); switchingPoint.setY(position.getY());
		prevMoment = switchingMoment = System.currentTimeMillis();
	}
	
	// Physics of rolling mode
	private void rollingMode() {
		currMoment = System.currentTimeMillis();
		double dt = (currMoment - prevMoment) / 1000.;
		prevMoment = currMoment;
		if ((currMoment - switchingMoment) / 1000. > 2) rolling = false;
		double angle = atan2(terrain.derivativeAt(position.getX()), 1);
		position.setX(position.getX() + directionCoeff() * rollingSpeed * dt * cos(angle));
		position.setY(terrain.valueAt(position.getX()));
	}
	
	@Override
	public Point getCurrentVelocity() {
		if (terrain.valueAt(position.getX()) < position.getY()) 
			return super.getCurrentVelocity();
		return new Point(rollingSpeed, 0);
	}

	@Override
	public byte livesTaken() {
		return 1;
	}

	@Override
	public boolean hitSuccessful(Tank tank) {
		if (tank != owner) {
			boolean flag = false;
			for (int i = 0; i < vertices.length; flag |= Tank.belongs(vertices[i++], tank));
			return Tank.belongs(position, tank) || flag;
		}
		return false;
	}

	@Override
	public String getName() {
		return "Cruiser";
	}

	@Override
	public boolean canRemove() {
		return position.getX() > Scene.Xmax || position.getX() < Scene.Xmin ||
			   (scene.getTerrain().valueAt(position.getX()) >= position.getY() && !rolling) ||
			   hitSuccessful(owner.getEnemyTank());
	}
}
