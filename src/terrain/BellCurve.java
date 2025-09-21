package terrain;

import static java.lang.Math.exp;

/**
 * This class as its name suggests is bell curve that is given by:
 * f(x) = H * exp(-(x - m)^2 / (2 * s^2)). Parameters that can be changed are:
 * H, m and s. By changing them we get different terrain shapes.
 */

public class BellCurve implements Function {
	
	private double H, m, s; // Function parameters
	
	/**
	 * Creating an object of {@link BellCurve} type with given parameters.
	*/
	public BellCurve(double H, double m, double s) {
		this.H = H; this.m = m; this.s = s;
	}
	
	@Override
	public double valueAt(double x) {
		return H * exp(-(x - m) * (x - m) / (2 * s * s));
	}

	@Override
	public double derivativeAt(double x) {
		return - H * (x - m) * exp(-(x - m) * (x - m) / (2 * s * s)) / (s * s);
	}
	
	// Setter method
	public void setParams(double H, double m, double s) {
		this.H = H; this.m = m; this.s = s;
	}
}
