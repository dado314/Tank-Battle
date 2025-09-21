package tank;

import scene.Scene;
import java.awt.*;
import java.awt.geom.*;

/**
 * This class is used by {@link Tank} class, and the main purpose is for 
 * the graphical representation given by {@link Turret#draw(double, double)} method.
*/

class Turret {
	
	private Scene scene;      // Reference to the game scene for drawing and coordinate conversion
	double radius;            // Radius of the turret arc
	Point origin;             // Origin point (center) of the turret
	private Color color;      // Color used to draw the turret
	
	/**
	 * @param scene tells which {@link Scene} object should turret be drawn on.
	 * @param color color of this {@link Turret} object. 
	 * @param origin center of circle which turret's arc belongs to.
	 * @param r radius of circle which turret's arc belongs to.
	 */
	public Turret(Scene scene, Color color, Point origin, double r) {
		this.scene = scene;
		this.color = color;
		this.origin = origin;
		this.radius = r;
	}
	
	/**
	 * @param origin update turret origin
	 */
	public void setOrigin(Point origin) {
		this.origin = origin;
	}
	
	/**
	 * @return current origin of turret
	 */
	public Point getOrigin() {
		return origin;          
	}
	
	/**
	 * This method draws turret on a {@link Scene} object that is used during initialization.
	 * @param angle has to be an angle of inclination in degrees of the {@link Tank} object which this {@link Turret} object belongs to.
	 * @param drawAngle angle from which ending points of this turret's arc are seen from origin.
	 */
	public void draw(double angle, double drawAngle) {
	   // Prepare graphics context for drawing
	   Graphics2D g2d = (Graphics2D)scene.getBuffGraphics();
	   
	   // Convert angles from degrees to radians for calculations
	   angle = Math.toRadians(angle);
	   drawAngle = Math.toRadians(drawAngle);
	   
	   double xc = origin.getX(), yc = origin.getY();
	   
	   // Calculate starting point (xs, ys) of the turret arc based on radius and angles
	   double xs = xc + radius * Math.cos(drawAngle + angle);
	   double ys = yc + radius * Math.sin(drawAngle + angle);
	   
	   Path2D.Double path = new Path2D.Double();
	   path.moveTo(scene.a(xs), scene.b(ys));  // Move to the arc start point (converted coordinates)
	   
	   // Convert angles back to degrees for Arc2D constructor
	   drawAngle = Math.toDegrees(drawAngle);
	   angle = Math.toDegrees(angle);
	   
	   // Create an arc shape representing the turret's visible part
	   var arc = new Arc2D.Double(
			   scene.a(xc - radius), scene.b(yc + radius),
			   (int)(2 * radius * ((scene.q() < 1 ? scene.q() : 1) * scene.getWidth() - 1) / (Scene.Xmax - Scene.Xmin)),
			   (int)(2 * radius * ((scene.q() > 1 ? 1 / scene.q() : 1) * scene.getHeight() - 1) / (Scene.Ymax - Scene.Ymin)),
			   drawAngle + angle, 180 - 2 * drawAngle,
			   Arc2D.OPEN
			   );
		
		path.append(arc, true);            // Append the arc to the path
		path.lineTo(scene.a(xs), scene.b(ys));  // Close path by connecting to start point
		
		g2d.setColor(color);    // Set drawing color
		g2d.fill(path);// Fill the turret shape
		g2d.setColor(Color.BLACK);
		g2d.draw(path);
	 }
}
