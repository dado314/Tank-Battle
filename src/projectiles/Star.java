package projectiles;

import static java.lang.Math.*;
import java.awt.Graphics;
import scene.Scene;
import tank.Point;
import tank.Tank;

/**
 * As the name of this class suggests the graphical representation objects of this class is star,
 * four-pointed star (see {@link Star#draw(Graphics)}. Star has two modes of motion: ballistic mode
 * and mode where rotates around the enemy tank if it is close enough (see {@link Star#getCurrentPosition()}).
 * When rotating around enemy tank it shoots three circle-shaped projectiles (each decreases enemy tank lives by 1) before
 * itself hits the enemy tank.
 */

public class Star extends Projectile implements Runnable {
	
	private Thread thread = new Thread(this); // Thread in charge of controlling star motion when rotating around enemy tank. 
	private Point[] initVertices = new Point[8], vertices = new Point[8]; // Initial and current characteristic points.
	private double unit; // Measure unit - used for drawing purposes.
	private double omega = 3 * PI; // Angular velocity of this star around its center.
	private double attractCoeff = 400; // Coefficient that describes how strong enemy tank pulls star when rotates around it.
	private int shotsLeft = 3; // How many projectiles are left for star to create them
	
	// Most important here is initial characteristic points initialization and starting thread that governs star motion
	private Star(Tank tank, Scene scene, Point position, Point velocity) {
		super(tank, scene, position, velocity);
		for(int i = 0; i < vertices.length; vertices[i++] = new Point());
		double x0 = position.getX(), y0 = position.getY();
		unit = tank.getCannonWidth();
		initVertices[0] = new Point(x0, y0 + 2.5 * unit); // P1
		initVertices[1] = new Point(x0 - 0.5 * unit, y0 + 0.5 * unit); // P2
		initVertices[2] = new Point(x0 - 2.5 * unit, y0); // P3
		initVertices[3] = new Point(x0 - 0.5 * unit, y0 - 0.5 * unit); // P4
		initVertices[4] = new Point(x0, y0 - 2.5 * unit); // P5
		initVertices[5] = new Point(x0 + 0.5 * unit, y0 - 0.5 * unit); // P6
		initVertices[6] = new Point(x0 + 2.5 * unit, y0); // P7
		initVertices[7] = new Point(x0 + 0.5 * unit, y0 + 0.5 * unit); // P8
		thread.start();
	}
	
	/**
	 * This method creates object of this class with given initial position and velocity
	 * and adds it to a scene, where it will be drawn.
	 * @param owner tank that fired this projectile
	 */
	public static void fireStar(Tank owner) {
		double cannonAngle = toRadians(owner.getCannonAngle()), v0 = owner.getProjectileVelocity();
		Point position = new Point(
					    owner.getBaseMeanPoint().getX() + owner.getCannonLength() * cos(cannonAngle),
					    owner.getBaseMeanPoint().getY() + owner.getCannonLength() * sin(cannonAngle)
					  ),
			  velocity = new Point(
						v0 * cos(cannonAngle),
						v0 * sin(cannonAngle)
						);
		owner.getScene().addProjectile(new Star(owner, owner.getScene(), position, velocity));
	}
	
	private Point currVelocity = new Point(), prevVelocity; // Current velocity and velocity in previous moment when star rotates around an enemy tank
	private Point switchingPoint; // Coordinates of the point from which star begins to rotate around enemy tank.
	private long noMoreShotsMoment; // Moment when star has no more projectiles to shoot.

	/*
	 * The core of the run() method below is physics of star's motion around enemy tank.
	 * The idea is: when star is close enough to enemy tank, upon star begins to act imaginary force
	 * similar to gravity which forces it to rotate around enemy tank. Also, if the elapsed time where the star fired
	 * last projectile isn't less than 1 second it fires another one; this happens until there is no more projectiles to fire.
	 * So the main task of run() method is solving differential equation of star's motion. Equations of motions can be derived
	 * using concepts of Lagrangian mechanics.
	 */
	@Override
	public void run() {
		long t2 = 5, t1 = 0, fireTime = System.currentTimeMillis(), prevFireTime = fireTime;
		Point enemyCenter = owner.getEnemyTank().getCenter();
		double xt = enemyCenter.getX(), yt = enemyCenter.getY();
		try {
			while(!Thread.interrupted()) {
				synchronized(this) {
					while(!work) wait();
					double dt = (t2 - t1) / 1000.,
						   dist = Point.distance(position, enemyCenter) + 0.1,
						   dist3 = dist * dist * dist,
						   x = position.getX(), y = position.getY();
					
					currVelocity.setX(prevVelocity.getX() - attractCoeff * dt * (x - xt) / dist3);
					currVelocity.setY(prevVelocity.getY() - attractCoeff * dt * (y - yt) / dist3);
					
					position.setX(position.getX() + 0.5 * dt * (prevVelocity.getX() + currVelocity.getX()));
					position.setY(position.getY() + 0.5 * dt * (prevVelocity.getY() + currVelocity.getY()));
					
					prevVelocity.setX(currVelocity.getX());
					prevVelocity.setY(currVelocity.getY());
					
					fireTime = t1 = System.currentTimeMillis();
					if (fireTime - prevFireTime >= 1000) {
						owner.getScene().addProjectile(new StarShot(position));
						shotsLeft--;
						prevFireTime = fireTime;
					}
				}
				Thread.sleep(5);
				t2 = System.currentTimeMillis();
			}
		}
		catch(InterruptedException e) {}
	}
	
	private double range = 0.13 * max(Scene.Xmax - Scene.Xmin, Scene.Ymax - Scene.Ymin); // Range at which star begins to rotate around an enemy tank
	private boolean firstEnteringInRange = true; // Whether or not this star first time entering into range necessary for rotation
	private boolean speedsAdjusted = false; // Whether or not speed component are adjusted
	private double lambda = 0.2, mu = 0.8; // Coefficients for velocity regulation
	private double alpha = 0.4; // Percents of maximum velocity speed when star is moving towards enemy tank
	private boolean work = false; // Start or pause thread that solves equation of motion (run() method)
	private boolean gravityRegime = false; // Which regime is star in, it is "true" if star rotates or moving towards enemy tank
	
	/*
	 * This method is important because here the star's velocity is adjusted in such a way that it can rotate around enemy tank.
	 * It is done by finding radial and tangential components of the velocity first. Second, in order to rotate around enemy tank, its
	 * velocity mustn't have a big radial and small tangential component. These components are adjusted by lambda and mu.
	 */
	private synchronized void velocityAdjustment(Point enemyCenter) {
		double r = Point.distance(position, enemyCenter), V1 = sqrt(attractCoeff / r),
			   xt = enemyCenter.getX(), yt = enemyCenter.getY(), x = position.getX(), y = position.getY(),
			   r0x = (xt - x) / r, r0y = (yt - y) / r, t0x = -r0y, t0y = r0x;
		Point velocity = super.getCurrentVelocity();
		double vx = velocity.getX(), vy = velocity.getY(), vrad = vx * r0x + vy * r0y, vtan = vx * t0x + vy * t0y;
		vrad = lambda * vrad;
		vtan = (1 - mu) * vtan + mu * V1 * signum(vtan);
		prevVelocity = new Point(vrad * r0x + vtan * t0x, vrad * r0y + vtan * t0y);
		speedsAdjusted = true;
		firstEnteringInRange = false;
		work = true;
		gravityRegime = true;
		notify();
	}
	
	// Physics of star's motion when it is traveling towards an enemy tank
	private void moveInStraightLineTo(Point enemyCenter) {
		double dt = System.currentTimeMillis() - noMoreShotsMoment;
		double xt = enemyCenter.getX(), yt = enemyCenter.getY(),
			   xs = switchingPoint.getX(), ys = switchingPoint.getY();
		double vx = alpha * (xt - xs) * Tank.PROJECTILE_MAX_VELOCITY / Point.distance(enemyCenter, switchingPoint),
			   vy = alpha * (yt - ys) * Tank.PROJECTILE_MAX_VELOCITY / Point.distance(enemyCenter, switchingPoint);
		currVelocity.setX(vx);
		currVelocity.setY(vy);
		position.setX(switchingPoint.getX() + vx * dt / 1000.);
		position.setY(switchingPoint.getY() + vy * dt / 1000.);
	}
	
	// This method controls gravity mode (when star rotates + when travels over straight path towards enemy tank)
	private void gravityMode(Point enemyCenter) {
		if (firstEnteringInRange)
			velocityAdjustment(enemyCenter);
		if (shotsLeft == 0 && scene.projectileNumber() == 1) {
			thread.interrupt();
			moveInStraightLineTo(enemyCenter);
		}
	}
	
	@Override
	public synchronized Point getCurrentPosition() {
		Point enemyCenter = owner.getEnemyTank().getCenter();
		if (Point.distance(position, enemyCenter) > range && !speedsAdjusted)
			super.getCurrentPosition();
		else 
			gravityMode(enemyCenter);
		return position;
	}
	
	@Override
	public synchronized Point getCurrentVelocity() {
		Point enemyCenter = owner.getEnemyTank().getCenter();
		if (Point.distance(position, enemyCenter) > range && !speedsAdjusted)
			return super.getCurrentVelocity();
		return currVelocity;
	}
	
	/**
	 * This method stops thread that governs rotation of the star around enemy tank.
	 */
	public void finishMovement() {
		thread.interrupt();
	}

	@Override
	protected void draw(Graphics g) {
		double theta = -directionCoeff() * omega * (System.currentTimeMillis() - timeCreated) / 1000.;
		rotate(initVertices, vertices, theta);
		int[] x = new int[vertices.length], y = new int[vertices.length];
		for (int i = 0; i < vertices.length; i++) {
			x[i] = scene.a(vertices[i].getX());
			y[i] = scene.b(vertices[i].getY());
		}
		g.fillPolygon(x, y, vertices.length);
	}
	
	// Depending on angle of a tank that fired a star, rotation over its center will be clockwise or counterclockwise.
	// This method takes that fact into account.
	private int directionCoeff() {
		int coeff = 1;
		double angle = owner.getCannonAngle();
		if (90 < angle && angle < 180 || -180 < angle && angle < -90 ) coeff = -1;
		if (angle == 90 || angle == -90)
			if (random() < 0.5) coeff = -1;
		return coeff;
	}

	@Override
	public byte livesTaken() {
		return 1;
	}

	@Override
	public boolean hitSuccessful(Tank tank) {
		boolean flag = false;
		for (int i = 0; i < vertices.length; flag |= Tank.belongs(vertices[i++], tank));
		return flag;
	}

	@Override
	public String getName() {
		return "Star";
	}
	
	@Override
	public synchronized boolean canRemove() {
		return position.getX() > Scene.Xmax || position.getX() < Scene.Xmin ||
			   (position.getY() > Scene.Ymax || position.getY() < Scene.Ymin) && gravityRegime ||
			   (scene.getTerrain().valueAt(position.getX()) >= position.getY() && shotsLeft == 3 && !gravityRegime) ||
			   hitSuccessful(owner.getEnemyTank());
	}
	
	/* 
	 * Inner class of a projectile that star can shoot. This projectile moves in straight line that is 
	 * given by its position and enemy tank center.
	 */
	private class StarShot extends SingleShot {
		
		private double alpha = 0.4; // Percentage of maximum projectile velocity that this projectile travels towards the enemy tank.

		protected StarShot(Point position) {
			super(Star.this.owner.getColor(), Star.this.scene, new Point(position.getX(), position.getY()), null);
			radius = Star.this.owner.getCannonWidth();
		}
		
		@Override
		public Point getCurrentPosition() {
			double dt = System.currentTimeMillis() - timeCreated;
			Point enemyCenter = Star.this.owner.getEnemyTank().getCenter();
			double xt = enemyCenter.getX(), yt = enemyCenter.getY(),
				   xinit = initialPosition.getX(), yinit = initialPosition.getY();
			double vx = alpha * (xt - xinit) * Tank.PROJECTILE_MAX_VELOCITY / Point.distance(enemyCenter, initialPosition),
				   vy = alpha * (yt - yinit) * Tank.PROJECTILE_MAX_VELOCITY / Point.distance(enemyCenter, initialPosition);
			position.setX(initialPosition.getX() + vx * dt / 1000.);
			position.setY(initialPosition.getY() + vy * dt / 1000.);
			return position;
		}
		
		@Override
		public Point getCurrentVelocity() {
			Point enemyCenter = Star.this.owner.getEnemyTank().getCenter();
			double xt = enemyCenter.getX(), yt = enemyCenter.getY(),
				   xinit = initialPosition.getX(), yinit = initialPosition.getY();
			double vx = alpha * (xt - xinit) * Tank.PROJECTILE_MAX_VELOCITY / Point.distance(enemyCenter, initialPosition),
				   vy = alpha * (yt - yinit) * Tank.PROJECTILE_MAX_VELOCITY / Point.distance(enemyCenter, initialPosition);
			return new Point(vx, vy);
		}
		
		@Override
		public boolean canRemove() {
			boolean flag = hitSuccessful(Star.this.owner.getEnemyTank());
			if (flag) {
				noMoreShotsMoment = System.currentTimeMillis();
				Point p = Star.this.getCurrentPosition();
				switchingPoint = new Point(p.getX(), p.getY());
			}
			return flag || position.getX() < Scene.Xmin || position.getX() > Scene.Xmax ||
				   position.getY() < Scene.Ymin || position.getY() > Scene.Ymax;
		}
		
		@Override
		public String getName() {
			return "Star Shot";
		}
	}
}


