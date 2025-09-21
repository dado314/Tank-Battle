package tank;

import scene.Scene;
import java.awt.*;

/**
 * This class is used by {@link Tank} class and represents tank cannon. It has
 * graphical representation given by {@link Cannon#draw(double)}.
*/

class Cannon {
	
	private Scene scene;  // Reference to scene for drawing and coordinate conversion
	double width, length; // Dimensions of the cannon barrel
	Point origin;         // Origin point (base) of the cannon
	
	/**
	 * @param scene tells which {@link Scene} object should cannon be drawn on.
	 * @param origin origin point of this {@link Cannon} object.
	 * @param length length of this {@link Cannon} object.
	 * @param width width of this {@link Cannon} objects.
	 */
	public Cannon(Scene scene, Point origin, double length, double width) {
		this.scene = scene; this.origin = origin; this.length = length; this.width = width;
	}
	
	/**
	 * @param origin update the cannon's origin
	 */
	public void setOrigin(Point origin) {
		this.origin = origin; 
	}
	
	/**
	 * @return current origin of the cannon
	 */
	public Point getOrigin() {
		return origin;
	}
	
	/**
	 * This method draws tank cannon on a {@link Scene} object that has been used during initialization.
	 * @param angle angle of cannon rotation around this cannon's origin
	 * measured in degrees and with respect to x-axis of a given {@link Scene}.
	 */
	public void draw(double angle) {
		angle = Math.toRadians(angle);   // Convert angle to radians for calculations
		
		Graphics g = scene.getBuffGraphics();
		double x0 = origin.getX(), y0 = origin.getY();
		double cosT = Math.cos(angle), sinT = Math.sin(angle);
		
		// Calculate screen coordinates of the four corners of the cannon polygon,
		// accounting for rotation by 'angle' around origin
		int[] x = {
			scene.a(x0 - width / 2 * sinT),
			scene.a(x0 + length * cosT - width / 2 * sinT),
			scene.a(x0 + length * cosT + width / 2 * sinT),
			scene.a(x0 + width / 2 * sinT)
		},
		y = {
			scene.b(y0 + width / 2 * cosT),
			scene.b(y0 + length * sinT + width / 2 * cosT),
			scene.b(y0 + length * sinT - width / 2 * cosT),
			scene.b(y0 - width / 2 * cosT)	
		};
		
		g.setColor(Color.GRAY); // Set color for cannon barrel
		g.fillPolygon(x, y, 4); // Draw filled polygon representing the cannon
		g.setColor(Color.BLACK);
		g.drawPolygon(x, y, 4);
	}
}
