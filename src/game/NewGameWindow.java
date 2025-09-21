package game;

import java.awt.*;
import java.awt.event.*;

/**
 * This class extends {@link Dialog} class. This window opens up when one of the players have won,
 * or there is a game draw. It contains "New game?" prompt with two buttons below with names: "New game" and 
 * "Quit game". Clicking on "New game" will start new game, while clicking on "Quit Game" will cause game to finish.
 */

public class NewGameWindow extends Dialog {
	
	private short startGame; // Flag indicating user choice: 1 = new game, -1 = quit, 0 = undecided
	private DisplayPrompt display = new DisplayPrompt(); // Canvas for displaying "New Game?" prompt
	
	// Inner class to display centered "New Game?" text on the dialog
	private class DisplayPrompt extends Canvas {
		
		@Override
		public void paint(Graphics g) {
			g.setColor(Color.BLACK);
			drawCenteredString(g, "New Game?", this);
		}
		
		// Helper to draw text centered both horizontally and vertically within the component
		private void drawCenteredString(Graphics g, String text, Component comp) {
			g.setFont(new Font("Dialog", Font.BOLD | Font.ITALIC, 30));
		    FontMetrics fm = g.getFontMetrics();
		    int textWidth = fm.stringWidth(text);
		    int textHeight = fm.getAscent(); // ascent is the part above baseline

		    int x = (comp.getWidth() - textWidth) / 2;
		    int y = (comp.getHeight() - fm.getHeight()) / 2 + textHeight;

		    g.drawString(text, x, y);
		}
	}
	
	// Filling window with components (DisplayPrompt, "New Game" and "Quit game" buttons)
	private Panel pan() {
		Button button1 = new Button("New game"), button2 = new Button("Quit game");
		Panel pan = new Panel(); pan.add(button1); pan.add(button2);
		button1.addActionListener(ae -> {
			// New game
		    synchronized(NewGameWindow.this) {
		        ((Game)getOwner()).stopGame(false); // Not an external quit: we want main to start a new game
		        startGame = 1;
		        NewGameWindow.this.notify();
		    }
		});

		button2.addActionListener(ae -> {
			// Quit game
		    synchronized(NewGameWindow.this) {
		        ((Game)getOwner()).stopGame(true); // User requested to quit game
		        startGame = -1;
		        NewGameWindow.this.notify();
		    }
		});
		return pan;
	}
	
	/**
	 * @return 1 - for new game, -1 - for quitting game, 0 - undecided.
	 */
	public short getStartGame() {
		return startGame;
	}
	
	/**
	 * @param owner main game window.
	 * @param title title of this window.
	 * @param modal if "true" then the user cannot do anything else with owner window until it closes up this window.
	 */
	public NewGameWindow(Frame owner, String title, boolean modal) {
		super(owner, title, modal);
		setLocationRelativeTo(getOwner());
		setSize(300, 300);
		add(pan(), "South");
		add(display);
		addWindowListener(new WindowAdapter() {
		    @Override
		    public void windowClosing(WindowEvent we) {
		        ((Game)getOwner()).stopGame(true);
		        synchronized(NewGameWindow.this) {
		            startGame = -1;
		            NewGameWindow.this.notify();
		        }
		    }
		});
		setVisible(true);
	}
}

