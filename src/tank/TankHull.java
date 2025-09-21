package tank;

import scene.Scene;

import java.awt.*;
import static java.lang.Math.*;

/**
 * This class is used by {@link Tank} object and it represents tank hull
 * (what is left from tank when there is no cannon or turret). This class has its graphical representation
 * given by {@link TankHull#draw()}. Typically, when drawn it has trapezoid shape.
*/

class TankHull {
	
	private Scene scene;                 // Reference to scene for drawing and coordinate mapping
	Point center, initialCenter;         // Current and initial center points of the hull
	private Point[] arrCurr = {new Point(), new Point(), new Point(), new Point()}, arr;  // Current and original vertices
	private Color color; // Color to draw the hull
	private double height; // Distance between hull bases
	
	/**
	 * @param scene tells which {@link Scene} object should hull be drawn on.
	 * @param color color of this {@link TankHull} object. 
	 * @param center center of the hull.
	 * @param base1 length of the upper base.
	 * @param base2 length of the lower base.
	 * @param height distance between upper and lower base.
	 */
	public TankHull(Scene scene, Color color, Point center, double base1, double base2, double height) {
		this.scene = scene;
		this.color = color;
		this.center = center;
		this.height = height;
		initialCenter = new Point(center.getX(), center.getY());  // Save initial center for rotation reference
		
		double xc = center.getX(), yc = center.getY();
		
		// Define the four vertices of the hull polygon (trapezoid shape)
		Point A = new Point(xc - base1 / 2, yc + height / 2),
			  B = new Point(xc + base1 / 2, yc + height / 2),
			  C = new Point(xc + base2 / 2, yc - height / 2),
			  D = new Point(xc - base2 / 2, yc - height / 2);
		
		arr = new Point[4];
	    arr[0] = A; arr[1] = B; arr[2] = C; arr[3] = D; 
	}
	
	/**
	 * This method rotates the hull vertices around the initial center by given angle (degrees)
	 * @param angle angle of rotation
	 */
	public void rotate(double angle) {
		angle = toRadians(angle);
		double cosAngle = cos(angle), sinAngle = sin(angle),
			   x0 = initialCenter.getX(), y0 = initialCenter.getY(),
			   x = center.getX(), y = center.getY();
		
		for (int i = 0; i < arrCurr.length; i++) {
			// Apply 2D rotation formulas to each vertex
			arrCurr[i].setX(x + (arr[i].getX() - x0) * cosAngle - (arr[i].getY() - y0) * sinAngle);
			arrCurr[i].setY(y + (arr[i].getX() - x0) * sinAngle + (arr[i].getY() - y0) * cosAngle);
		}
	}
	
	/**
	 * Moves the hull center based on velocity, angle, and elapsed time dt (in milliseconds)
	 * @param dt elapsed time in milliseconds.
	 * @param velocity velocity that this {@link TankHull} has.
	 * @param angle inclination angle of {@link Tank} object that is the owner of this {@link TankHull}.
	 */
	public void moveCenter(long dt, double velocity, double angle) {
		angle = toRadians(angle);
		double x = (arrCurr[2].getX() + arrCurr[3].getX()) / 2.;
		center.setX(x - height / 2 * sin(angle) + velocity * dt * cos(angle) / 1000.0);
		center.setY(scene.getTerrain().valueAt(x) + height / 2 * cos(angle) + velocity * dt * sin(angle) / 1000.0);
	}
	
	public int numberOfVertices() {
		return arrCurr.length;   // Always 4 here
	}
	
	/**
	 * @param i the i-th vertex that should be returned.
	 * @return {@link Point} object that represents i-th vertex.
	 */
	public Point getVertex(int i) {
		if (i >= 0 && i < arrCurr.length)
			return arrCurr[i];
		return null;
	}
	
	// Convenience methods for vertices by name
	public Point getA() { return arrCurr[0]; }
	public Point getB() { return arrCurr[1]; }
	public Point getC() { return arrCurr[2]; }
	public Point getD() { return arrCurr[3]; }
	
	/**
	 * @param center updates hull center position
	 */
	public void setCenter(Point center) {
		this.center = center;
	}
	
	/**
	 * @return current center position as {@link Point} object
	 */
	public Point getCenter() {
		return center;
	}
	
	/**
	 * This method draws the hull on a {@link Scene} object that has been used during initialization.
	*/
	public void draw() {
		Graphics g = scene.getBuffGraphics();
		int[] x = new int[4], y = new int[4];
		for (int i = 0; i < x.length; i++) {
			x[i] = scene.a(arrCurr[i].getX());  // Convert world to screen X coordinate
			y[i] = scene.b(arrCurr[i].getY());  // Convert world to screen Y coordinate
		}
		g.setColor(color);
		g.fillPolygon(x, y, 4);  // Fill the polygon representing the hull
		Graphics2D g2d = (Graphics2D) g;
		g2d.setColor(Color.BLACK);
		Polygon polygon = new Polygon();
		for(int i = 0; i < arr.length; i++)
			polygon.addPoint(scene.a(arrCurr[i].getX()), scene.b(arrCurr[i].getY()));
		g2d.drawPolygon(polygon);
	}
}
