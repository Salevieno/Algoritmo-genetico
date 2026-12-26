package ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;

public class HeaderPanel extends JPanel
{
	private static final long serialVersionUID = 1L;
	
	private static final String ASSETS_PATH = ".\\assets\\";
	private static final ImageIcon IMG_SWITCH_THEME = new ImageIcon(ASSETS_PATH + "switchTheme.png");	
	private static final Dimension BTN_STD_SIZE = new Dimension(40, 40) ;
	private static final Color BTN_STD_COLOR = new Color(255, 255, 255) ;
	private static final Color DARK_THEME = new Color(50, 50, 80) ;
	private static final Color LIGHT_THEME = new Color(180, 220, 250) ;
	private static Color bgColor = DARK_THEME ;
	
	public HeaderPanel(Dimension size)
	{
        this.setBackground(bgColor);
        this.setPreferredSize(size);
        this.setLayout(new FlowLayout(FlowLayout.CENTER));
        
        JButton btnSwitchTheme = createBtn(IMG_SWITCH_THEME, BTN_STD_SIZE);

        btnSwitchTheme.addActionListener(new ActionListener()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				MainFrame.getInstance().switchTheme();
			}
		});
		
        this.add(btnSwitchTheme);
	}

	public static JButton createBtn(ImageIcon icon, Dimension size)
	{
		JButton button = new JButton();
		if (icon != null)
		{
			button.setIcon(icon);
			button.setContentAreaFilled(false);
		}
		button.setVerticalAlignment(0);
		button.setHorizontalAlignment(0);
		button.setPreferredSize(size);
		button.setBackground(BTN_STD_COLOR);
		button.setFocusPainted(false);
		button.setBorderPainted(false);
		button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		return button;
	}

	public void switchTheme()
	{
		bgColor = bgColor == DARK_THEME ? LIGHT_THEME : DARK_THEME ;
		this.setBackground(bgColor);
	}
}
