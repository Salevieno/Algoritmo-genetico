package ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Locale;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import graphics.DrawFunctions;
import main.AppConfig;
import main.GeneticAlgorithm;
import main.Utg;

public class CentralPanel extends JPanel implements ActionListener
{
	private static final long serialVersionUID = 1L;
	private static final int MAP_LEFT = 50;
	private static final int MAP_BOTTOM = 350;
	private static final int MAP_WIDTH = 200;
	private static final int MAP_HEIGHT = 200;
	private static final Color DARK_THEME = new Color(10, 10, 20);
	private static final Color LIGHT_THEME = new Color(230, 230, 250);
	private static final Color DARK_THEME_TEXT = new Color(235, 241, 248);
	private static final Color LIGHT_THEME_TEXT = new Color(38, 45, 56);
	private static final Color DARK_MAP_BACKGROUND = new Color(24, 32, 45);
	private final GeneticAlgorithm algorithm;
	private final Timer timer;
	private final boolean showGraphs = AppConfig.showGraphs();
	private boolean darkTheme = true;
	private double pointerX;
	private double pointerY;
	private boolean pointerInsideMap;
	private DrawFunctions drawFunctions;

	public CentralPanel(GeneticAlgorithm algorithm)
	{
		this.algorithm = algorithm;
		setBackground(DARK_THEME);
		timer = new Timer(0, this);
		algorithm.addPropertyChangeListener("running", event ->
		{
			if (algorithm.isRunning())
			{
				timer.start();
			}
			else
			{
				timer.stop();
			}
			repaint();
		});
		algorithm.addPropertyChangeListener("points", event -> repaint());
		addKeyListener(new TAdapter());
		addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseClicked(MouseEvent event)
			{
				if (SwingUtilities.isLeftMouseButton(event) && updateMapCoordinates(event))
				{
					algorithm.addPoint(pointerX, pointerY);
				}
			}

			@Override
			public void mouseExited(MouseEvent event)
			{
				pointerInsideMap = false;
				repaint();
			}
		});
		addMouseMotionListener(new MouseAdapter()
		{
			@Override
			public void mouseMoved(MouseEvent event)
			{
				updateMapCoordinates(event);
			}

			@Override
			public void mouseDragged(MouseEvent event)
			{
				updateMapCoordinates(event);
			}
		});
		setFocusable(true);
	}

	public void switchTheme()
	{
		darkTheme = !darkTheme;
		setBackground(darkTheme ? DARK_THEME : LIGHT_THEME);
		repaint();
	}

	private boolean updateMapCoordinates(MouseEvent event)
	{
		pointerInsideMap = MAP_LEFT <= event.getX() && event.getX() <= MAP_LEFT + MAP_WIDTH
				&& MAP_BOTTOM - MAP_HEIGHT <= event.getY() && event.getY() <= MAP_BOTTOM;
		if (pointerInsideMap)
		{
			pointerX = event.getX() - MAP_LEFT;
			pointerY = MAP_BOTTOM - event.getY();
		}
		repaint();
		return pointerInsideMap;
	}

	private void drawRunResults(Graphics graphics)
	{
		Color textColor = darkTheme ? DARK_THEME_TEXT : LIGHT_THEME_TEXT;
		if (!algorithm.hasPoints())
		{
			drawFunctions.DrawText(new int[] {50, 50},
					"Adicione pelo menos 3 pontos para iniciar a analise",
					"Left", 0, "Bold", 18, textColor);
		}
		else
		{
			drawFunctions.DrawText(new int[] {50, 50}, "Rodada: " + algorithm.getRun(), "Left", 0, "Bold", 18, textColor);
			drawFunctions.DrawBarGraph(new int[] {50, 600}, "Adaptabilidade", new int[] {600, 200},
					textColor, algorithm.getFitness(), algorithm.getMaximumFitness());
			drawFunctions.DrawText(new int[] {50, 80},
					"Melhor adaptabilidade ate o momento: "
							+ Utg.Round(algorithm.getMinimumFitness(), 2),
					"Left", 0, "Bold", 18, textColor);
			drawFunctions.DrawText(new int[] {50, 100},
					"Adaptabilidade media da populacao: "
							+ Utg.Round(algorithm.getAverageFitness(), 2),
					"Left", 0, "Bold", 18, textColor);
		}

		int mapTop = MAP_BOTTOM - MAP_HEIGHT;
		drawFunctions.DrawText(new int[] {MAP_LEFT + MAP_WIDTH / 2, mapTop - 10},
				"Melhor caminho (1 px = 1 m)", "Center", 0, "Bold", 14, textColor);
		drawFunctions.DrawText(new int[] {MAP_LEFT + MAP_WIDTH + 20, mapTop + 20},
				"Clique na area para adicionar pontos", "Left", 0, "Plain", 13, textColor);
		String coordinates = pointerInsideMap
				? String.format(Locale.ROOT, "x: %.2f m, y: %.2f m", pointerX, pointerY)
				: "Coordenadas: mova o cursor sobre a area";
		drawFunctions.DrawText(new int[] {MAP_LEFT + MAP_WIDTH + 20, mapTop + 42},
				coordinates, "Left", 0, "Plain", 13, textColor);
		drawFunctions.DrawRect(new int[] {MAP_LEFT, MAP_BOTTOM}, "BotLeft",
				MAP_WIDTH, MAP_HEIGHT, 1,
				darkTheme ? DARK_MAP_BACKGROUND : Color.white, textColor, true);
		drawFunctions.DrawText(new int[] {MAP_LEFT, MAP_BOTTOM + 20}, "0.00 m",
				"Left", 0, "Plain", 11, textColor);
		drawFunctions.DrawText(new int[] {MAP_LEFT + MAP_WIDTH, MAP_BOTTOM + 20},
				"200.00 m", "Right", 0, "Plain", 11, textColor);

		Graphics2D mapGraphics = (Graphics2D)graphics.create(
				MAP_LEFT, mapTop, MAP_WIDTH + 1, MAP_HEIGHT + 1);
		try
		{
			DrawFunctions mapDraw = new DrawFunctions(mapGraphics);
			int[] bestRoute = algorithm.getBestRoute();
			double[][] points = algorithm.getPoints();
			if (bestRoute != null)
			{
				for (int p = 0; p < bestRoute.length; p += 1)
				{
					double[] from = points[bestRoute[p]];
					double[] to = points[bestRoute[(p + 1) % bestRoute.length]];
					mapDraw.DrawLine(toMapPoint(from), toMapPoint(to), 2, Color.cyan);
				}
			}
			for (double[] point : points)
			{
				mapDraw.DrawPoint(toMapPoint(point), 6, true, textColor, Color.blue);
			}
		}
		finally
		{
			mapGraphics.dispose();
		}

		double[] averageFitness = algorithm.getCumulativeAverageFitness();
		if (averageFitness.length > 0)
		{
			drawFunctions.DrawDynLineGraph(new int[] {500, 400}, "Adaptabilidade m\u00E9dia",
					new double[][] {averageFitness}, algorithm.getMaximumFitness(), new Color[] {textColor});
		}
	}

	private int[] toMapPoint(double[] point)
	{
		return new int[] {(int)Math.round(point[0]), MAP_HEIGHT - (int)Math.round(point[1])};
	}

	@Override
	protected void paintComponent(Graphics graphics)
	{
		super.paintComponent(graphics);
		drawFunctions = new DrawFunctions(graphics);
		if (algorithm.isRunning())
		{
			algorithm.advanceGeneration();
		}
		if (showGraphs)
		{
			drawRunResults(graphics);
		}
		Toolkit.getDefaultToolkit().sync();
		graphics.dispose();
	}

	@Override
	public void actionPerformed(ActionEvent event)
	{
		repaint();
	}

	private final class TAdapter extends KeyAdapter
	{
		@Override
		public void keyPressed(KeyEvent event)
		{
			if (event.getKeyCode() == KeyEvent.VK_PAUSE)
			{
				algorithm.togglePause();
			}
		}
	}
}
