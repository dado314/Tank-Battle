package terrain;

/**
 * Package "terrain" as its name suggests contains classes that
 * implement different mathematical functions which are used as a
 * ground which tanks can move over.
 * This interface is interface which classes that are used as a terrain will implement.
 * Function that is used as a terrain needs to have derivative in closed form.
 * This might be changed in next versions of the game.
 * Because the game is 2D, the terrain will be a function with one independent variable.
 */

public interface Function {
	
	/**Value of this function (curve) at the given argument.*/
	double valueAt(double x); 
	
	/**Value of this function (curve) first derivative at the given argument.*/
	double derivativeAt(double x);
}
