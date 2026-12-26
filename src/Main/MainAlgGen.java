package Main;
import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import javax.swing.JPanel;
import javax.swing.JFrame;

public class MainAlgGen extends JFrame
{
	private static final long serialVersionUID = 1L;

	public MainAlgGen() 
    {
        initUI();
    }
    
    private void initUI() 
    {
        int[] windowDimensions = new int[] {AppConfig.windowWidth(), AppConfig.windowHeight()};
        setTitle(AppConfig.windowTitle());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Rectangle screenBounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int width = Math.min(windowDimensions[0], screenBounds.width);
        int height = Math.min(windowDimensions[1], screenBounds.height);
        setSize(width, height);
        setLocation(screenBounds.x + (screenBounds.width - width) / 2,
                screenBounds.y + (screenBounds.height - height) / 2);

        AlgGen algorithm = new AlgGen();
        JPanel content = new JPanel(new BorderLayout());
        content.add(algorithm, BorderLayout.CENTER);
        content.add(new EvolutionConfigPanel(algorithm), BorderLayout.SOUTH);
        setContentPane(content);
    }
    
	public static void main(String[] args) 
	{
		EventQueue.invokeLater(() -> {MainAlgGen ex = new MainAlgGen(); ex.setVisible(true);});
	}

}
