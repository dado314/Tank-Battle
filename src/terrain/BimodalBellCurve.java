package terrain;

/**
 * Bimodal bell curve is comprised of two bell curves (see {@link BellCurve}).
 * This class is used to represent such type of functions.
 */

public class BimodalBellCurve implements Function {
	
	private double H1, m1, s1, H2, m2, s2; // Function parameters
	
	/**
	 * Creating an object of {@link BimodalBellCurve} type with given parameters.
	 */
	public BimodalBellCurve(double H1, double m1, double s1, double H2, double m2, double s2) {
		this.H1 = H1; this.m1 = m1; this.s1 = s1; this.H2 = H2; this.m2 = m2; this.s2 = s2;
	}
	
	@Override
	public double valueAt(double x) {
		return new BellCurve(H1, m1, s1).valueAt(x) + new BellCurve(H2, m2, s2).valueAt(x);
	}

	@Override
	public double derivativeAt(double x) {
		return new BellCurve(H1, m1, s1).derivativeAt(x) + new BellCurve(H2, m2, s2).derivativeAt(x);
	}
}
