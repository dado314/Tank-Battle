package scene;

import tank.Point;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;

/**
 * This class has graphical representation given by {@link Deltoid#draw()}. This class is used by {@link Scene} object
 * for the purpose of indicating of how many lives each tank has on the scene.
 */
class Deltoid {
	
	private Scene scene;
	private Point center;
	private double diag1, diag2;
	private Color color;
	
	/**
	 * @param scene scene where this {@link Deltoid} should be drawn
	 * @param center center point of this {@link Deltoid} 
	 * @param diag1 length of the diagonal that is lined up with y-axis of world coordinate of this {@link Deltoid}
	 * @param diag2 length of the diagonal that is lined up with x-axis of world coordinate of this {@link Deltoid}
	 * @param color color of this {@link Deltoid}
	 */
	public Deltoid(Scene scene, Point center, double diag1, double diag2, Color color) {
		this.scene = scene; this.center = center; this.diag1 = diag1; this.diag2 = diag2; this.color = color;
	}
	
	/**
	 * This method draws this {@link Deltoid} object on {@link Scene} object given at the initialization.
	 */
	public void draw() {
		Graphics g = scene.getBuffGraphics();
		g.setColor(color);
		Point A = new Point(center.getX(), center.getY() - diag1 / 2),
			  B = new Point(center.getX() + diag2 / 2, center.getY()),
			  C = new Point(center.getX(), center.getY() + diag1 / 2),
			  D = new Point(center.getX() - diag2 / 2, center.getY());
		int[] x = {scene.a(A.getX()), scene.a(B.getX()), scene.a(C.getX()), scene.a(D.getX())},
			  y = {scene.b(A.getY()), scene.b(B.getY()), scene.b(C.getY()), scene.b(D.getY())};
		g.fillPolygon(x, y, 4);
		Graphics2D g2d = (Graphics2D) scene.getBuffGraphics();
		Polygon polygon = new Polygon();
		polygon.addPoint(scene.a(A.getX()),scene.b(A.getY()));
		polygon.addPoint(scene.a(B.getX()),scene.b(B.getY()));
		polygon.addPoint(scene.a(C.getX()),scene.b(C.getY()));
		polygon.addPoint(scene.a(D.getX()),scene.b(D.getY()));
		g2d.setColor(Color.BLACK);
		g2d.drawPolygon(polygon);
	}
}
