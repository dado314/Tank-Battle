package game;

import java.awt.*;

/**
 * This class extends {@link Button} class. These buttons have small triangle drawn on them.
 * They are indicating in which way a given variable is increased or decreased.
 */

public class TriangleButton extends Button {
	
    private boolean baseOnRight;
    private Color color;
    
    /**
     * @param baseOnRight if it is "true" then the base of the triangle is on the right side of the button.
     * @param color color of the triangle that is drawn on this button.
     */
    public TriangleButton(boolean baseOnRight, Color color) {
        super(""); // no text
        this.baseOnRight = baseOnRight;
        this.color = color;
    }

    @Override
    public void paint(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;
        
        Color col = Color.GRAY;
        
        if (isEnabled()) col = color;

       // Color bg = getBackground();
        g.setColor(Color.GRAY);
        g.fillRect(0, 0, w, h);

        //Draw border
        g.setColor(getForeground());
        g.drawRect(0, 0, w - 1, h - 1);


        int[] xs = new int[3];
        int[] ys = new int[3];

        if (baseOnRight) {
            xs[0] = w - 1; ys[0] = 0;
            xs[1] = w - 1; ys[1] = h - 1;
            xs[2] = 0;     ys[2] = h / 2;
        } else {
            xs[0] = 0; ys[0] = 0;        
            xs[1] = 0; ys[1] = h - 1;      
            xs[2] = w - 1; ys[2] = h / 2;  
        }

        g.setColor(col);
        g.fillPolygon(xs, ys, 3);
    }
}

