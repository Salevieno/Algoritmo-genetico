package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;

import javax.swing.JFrame;

import main.AppConfig;
import main.GeneticAlgorithm;

public class MainFrame extends JFrame
{
	private static final long serialVersionUID = 1L ;

	private static final Dimension WINDOW_SIZE = new Dimension(AppConfig.windowWidth(), AppConfig.windowHeight()) ;

	private static MainFrame mainFrame ;
	private static final GeneticAlgorithm ALGORITHM = new GeneticAlgorithm();
	private static final CentralPanel CENTRAL_PANEL = new CentralPanel(ALGORITHM);
	private static final FooterPanel FOOTER_PANEL = new FooterPanel(ALGORITHM);
	private static final HeaderPanel HEADER_PANEL = new HeaderPanel(new Dimension(WINDOW_SIZE.width, 50)) ;

    private MainFrame()
    {
		this.setTitle(AppConfig.windowTitle());
		this.setSize(WINDOW_SIZE);
		this.setLayout(new BorderLayout());
		this.setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Rectangle bounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        // setLocation(bounds.x + (bounds.width - WINDOW_SIZE.width) / 2, bounds.y + (bounds.height - WINDOW_SIZE.height) / 2);

		this.setVisible(true);
    }

	public static void create()
	{
		if (mainFrame != null) { return ;}

		mainFrame = new MainFrame() ;
		mainFrame.add(HEADER_PANEL, BorderLayout.NORTH);
		mainFrame.add(CENTRAL_PANEL, BorderLayout.CENTER) ;
		mainFrame.add(FOOTER_PANEL, BorderLayout.SOUTH);
	}

	public static MainFrame getInstance() { return mainFrame ;}

	public void switchTheme()
	{
		HEADER_PANEL.switchTheme() ;
		CENTRAL_PANEL.switchTheme() ;
		FOOTER_PANEL.switchTheme() ;
	}

}
