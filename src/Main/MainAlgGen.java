package Main;
import java.awt.EventQueue;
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
        setSize(windowDimensions[0], windowDimensions[1]);
        setLocationRelativeTo(null);    
        add(new AlgGen());
    }
    
	public static void main(String[] args) 
	{
		EventQueue.invokeLater(() -> {MainAlgGen ex = new MainAlgGen(); ex.setVisible(true);});
	}

}
