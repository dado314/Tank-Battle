package projectiles;

import static java.lang.Math.*;
import java.awt.Color;
import java.awt.Graphics;
import scene.Scene;
import tank.Point;
import tank.Tank;

/**
 * This type of projectile has graphical representation (see {@link Rocket#Rocket(Tank, Scene, Point, Point)}
 * and {@link Rocket#draw(Graphics)). In this class method {@link Projectile#getCurrentPosition()} is overridden
 * as well as {@link Projectile#getCurrentVelocity()}. They are overridden in such a way that the rocket has two modes
 * of motion: ballistic and homing mode. Rocket will switch to homing mode when the enemy tank is close enough.
 * If enemy tank is hit its lives will be decreased by 1.
 */

public class Rocket extends Projectile {
	
	private Point[] initVertices = new Point[12], vertices = new Point[12]; // Initial and current characteristic points
	private double unit; // Unit of measure, used for drawing a rocket		   
	private double alpha = 0.5; // Means that in homing mode rocket will fly at the alpha * maximum speed
	private double threshold = 0.2 * max(Scene.Xmax - Scene.Xmin, Scene.Ymax - Scene.Ymin); // Threshold for switching into homing mode
	
	// The most important thing that happens within constructor is initialization of initial characteristic points
	private Rocket(Tank tank, Scene scene, Point position, Point velocity) {
		super(tank, scene, position, velocity);
		for(int i = 0; i < vertices.length; vertices[i++] = new Point());
		unit = tank.getCannonWidth();
		double x0 = position.getX(), y0 = position.getY();
		initVertices[0] = new Point(x0, y0 + unit); // A
		initVertices[1] = new Point(x0, y0 - unit); // B
		initVertices[2] = new Point(x0 + 3 * unit, y0); // C
		initVertices[3] = new Point(x0 - 2 * unit, y0); // V
		initVertices[4] = new Point(x0, y0 + 1.5 * unit); // P1
		initVertices[5] = new Point(x0 - unit, y0 + 1.5 * unit); // P2
		initVertices[6] = new Point(x0 - unit, y0 + unit); // P3
		initVertices[7] = new Point(x0 - 0.5 * unit, y0 + unit); // P4
		initVertices[8] = new Point(x0 - 0.5 * unit, y0 - unit); // P5
		initVertices[9] = new Point(x0 - unit, y0 - unit); // P6
		initVertices[10] = new Point(x0 - unit, y0 - 1.5 * unit); // P7
		initVertices[11] = new Point(x0, y0 - 1.5 * unit); // P8
	}
	
	/**
	 * This method creates object of this class with given initial position and velocity
	 * and adds it to a scene, where it will be drawn.
	 * @param owner tank that fired this projectile.
	 */
	public static void fireRocket(Tank owner) {
		double cannonAngle = toRadians(owner.getCannonAngle()), v0 = owner.getProjectileVelocity();
		Point position = new Point(
					    owner.getBaseMeanPoint().getX() + owner.getCannonLength() * cos(cannonAngle),
					    owner.getBaseMeanPoint().getY() + owner.getCannonLength() * sin(cannonAngle)
					  ),
			  velocity = new Point(
						v0 * cos(cannonAngle),
						v0 * sin(cannonAngle)
						);
		owner.getScene().addProjectile(new Rocket(owner, owner.getScene(), position, velocity));
	}

	@Override
	protected void draw(Graphics g) {
		rotate(initVertices, vertices);
		int[] x = new int[vertices.length], y = new int[vertices.length];
		for (int i = 0; i < vertices.length; i++) {
			x[i] = scene.a(vertices[i].getX());
			y[i] = scene.b(vertices[i].getY());
		}
		g.fillPolygon(new int[] {x[0], x[1], x[2]}, new int[] {y[0], y[1], y[2]}, 3);
		g.setColor(Color.GRAY);
		g.fillPolygon(
					 	new int[] {
					 			x[4], x[5], x[6], x[7], x[8], x[9], x[10], x[11]
					 	},
					 	new int[] {
					 			y[4], y[5], y[6], y[7], y[8], y[9], y[10], y[11]
					    },
					 	8
					 );
		if (isInHomingMode()) {
			g.setColor(Color.ORANGE);
			g.fillPolygon(
						  	new int[] {
						  			x[7], x[3], x[9]
						  	},
						  	new int[] {
						  			y[7], y[3], y[9]
						  	},
						  	3
						 );
		}
	}
	
	// Coordinates of this rocket at the moment of detection of enemy tank
	private Point switchingPoint = new Point(initialPosition.getX(), initialPosition.getY());
	private long detectingMoment = timeCreated; // Moment when rocket detects enemy tank
	
	// Returns true if this rocket is in homing mode
	private boolean isInHomingMode() {
		return Point.distance(position, getOwner().getEnemyTank().getCenter()) <= threshold;
	}
	
	@Override
	public Point getCurrentPosition() {
		Point enemyCenter = owner.getEnemyTank().getCenter();
		if (!isInHomingMode())
			ballisticMode();
		else
			homingMode(enemyCenter);
		return position;
	}
	
	// Ballistic mode physics
	private void ballisticMode() {
		super.getCurrentPosition();
	    detectingMoment = System.currentTimeMillis();
	    switchingPoint.setX(position.getX()); switchingPoint.setY(position.getY());
	}
	
	// Homing mode physics
	private void homingMode(Point enemyCenter) {
		long dt = System.currentTimeMillis() - detectingMoment;
		double xt = enemyCenter.getX(), yt = enemyCenter.getY(),
			   xr = switchingPoint.getX(), yr = switchingPoint.getY();
		double vx = alpha * (xt - xr) * Tank.PROJECTILE_MAX_VELOCITY / Point.distance(enemyCenter, switchingPoint),
			   vy = alpha * (yt - yr) * Tank.PROJECTILE_MAX_VELOCITY / Point.distance(enemyCenter, switchingPoint);
		position.setX(switchingPoint.getX() + vx * dt / 1000.0);
		position.setY(switchingPoint.getY() + vy * dt / 1000.0);
	}
	
	@Override
	public Point getCurrentVelocity() {
		Point enemyCenter = owner.getEnemyTank().getCenter();
		if(Point.distance(position, enemyCenter) > threshold) {
			return super.getCurrentVelocity();
		}
		else {
			double xt = enemyCenter.getX(), yt = enemyCenter.getY(),
				   xr = switchingPoint.getX(), yr = switchingPoint.getY();
			double vx = alpha * (xt - xr) * Tank.PROJECTILE_MAX_VELOCITY / Point.distance(enemyCenter, switchingPoint),
				   vy = alpha * (yt - yr) * Tank.PROJECTILE_MAX_VELOCITY / Point.distance(enemyCenter, switchingPoint);
			return new Point(vx, vy);
		}
	}

	@Override
	public byte livesTaken() {
		return 1;
	}

	@Override
	public boolean hitSuccessful(Tank tank) {
		if (tank != owner) {
			return Tank.belongs(vertices[2], tank) || 
				   Tank.belongs(vertices[4], tank) ||
				   Tank.belongs(vertices[11], tank);
		}
		return false;
	}

	@Override
	public String getName() {
		return "Rocket";
	}
}

