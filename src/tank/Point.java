package tank;

/**
 * This class implements the behavior of a point in coordinate plane.
 * Depending of context used, it can also represent a vector that starts at coordinate origin,
 * and ends at the coordinates of this point.
*/

public class Point {
	
	private double x = -1, y = -1; // Default values of x and y values
	
	/**
	 * Creating {@link Point} object with given coordinates
	 * @param x x-coordinate
	 * @param y y-coordinate
	 */
	public Point(double x, double y) {
		this.x = x; this.y = y;
	}
	
	/**Creates {@link Point} object with coordinates: x = -1 and y = -1*/
	public Point() {}
	
	/**
	 * @return x-coordinate of this {@link Point}
	 */
	public double getX() {
		return x;
	}
	
	/**
	 * @return y-coordinate of this {@link Point}
	 */
	public double getY() {
		return y;
	}
	
	/**
	 * @param x sets x-coordinate of this {@link Point}
	 */
	public void setX(double x) {
		this.x = x;
	}
	
	/**
	 * @param y sets y-coordinate of this {@link Point}
	 */
	public void setY(double y) {
		this.y = y;
	}
	
	@Override
	public String toString() {
		return "(" + x + "," + y + ")";
	}
	
	/**
	 * @param p1 first point 
	 * @param p2 second point
	 * @return distance between two points p1 and p2 represented by class {@link Point}
	 */
	public static double distance(Point p1, Point p2) {
		return Math.sqrt((p1.x - p2.x) * (p1.x - p2.x) + (p1.y - p2.y) * (p1.y - p2.y));
	}
	
	/**
	 * @param p1 first vector
	 * @param p2 second vector
	 * @return value of a cross product between vectors p1 and p2 described by {@link Point} class
	 */
	public static double crossProduct(Point p1, Point p2) {
		return p1.x * p2.x + p1.y * p2.y;
	}
}
