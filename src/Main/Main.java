package main;
import java.awt.EventQueue;

import javax.swing.JFrame;

import ui.MainFrame;

public class Main extends JFrame
{
	public Main() 
    {
		EventQueue.invokeLater(() -> {
            MainFrame.create() ;
			MainFrame mainFrame = MainFrame.getInstance() ;
			mainFrame.setVisible(true) ;
		}) ;
    }
    
	public static void main(String[] args) 
	{
		new Main() ;
	}

}
