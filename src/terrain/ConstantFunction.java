package terrain;

/**
 * Constant function is a function given by f(x) = C, where C is some real constant.
 * Using this class to represent constant function for the game purposes has restriction C >= 0.
 * Derivative of this function with respect to x is zero.
 */

public class ConstantFunction implements Function {
	
	private double height; // This parameter has the same meaning as the constant C from above comments
	
	/*** Creating an object of {@link ConstantFunction} type with the given parameter.*/
	public ConstantFunction(double height) {
		this.height = height;
	}
	
	@Override
	public double valueAt(double x) {
		return height;
	}
	
	@Override
	public double derivativeAt(double x) {
		return 0;
	}
}
