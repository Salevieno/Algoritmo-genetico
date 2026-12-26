package Main;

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
import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import Graphics.DrawFunctions;

public class AlgGen extends JPanel implements ActionListener
{
	private static final long serialVersionUID = 1L;
	private static final int MAP_LEFT = 50;
	private static final int MAP_BOTTOM = 350;
	private static final int MAP_WIDTH = 200;
	private static final int MAP_HEIGHT = 200;
	private Timer timer;		// Main timer of the genetic algorithm
	private int populationSize = AppConfig.populationSize();
	private int targetPopulationSize = populationSize;
	private int run = 0, maxGenerations = AppConfig.maxGenerations();
	private double selectionRate = AppConfig.selectionRate();
	private double mutationChance = AppConfig.mutationChance();
	private int[][] Chromosome;
	private double[] fitness;
	private int[][] selectedOnes;
	private int[] rank;
	private final List<Double> CumAvrfitness = new ArrayList<Double>();
	private double Minfitness, Avrfitness, Maxfitness;
	private int[] bestRoute;
	private boolean showGraphs = AppConfig.showGraphs(), programIsRunning = false;
	private String inputFile = null;
	private double[][] points = new double[0][0];
	private double pointerX, pointerY;
	private boolean pointerInsideMap;
	DrawFunctions DF;
	
	public AlgGen() 
	{		
		Initialize();
		timer = new Timer(0, this);
		addKeyListener(new TAdapter());
		addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseClicked(MouseEvent event)
			{
				if (SwingUtilities.isLeftMouseButton(event) && updateMapCoordinates(event))
				{
					addPoint(pointerX, pointerY);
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
	
	public void Initialize()
	{
		populationSize = targetPopulationSize;
		run = 0;
		CumAvrfitness.clear();
		Minfitness = 99999;
		Maxfitness = -99999;
		Avrfitness = 0;
		rank = null;
		selectedOnes = null;
		bestRoute = null;
		fitness = new double[0];
		Chromosome = null;
		if (!hasPoints())
		{
			return;
		}
		Chromosome = Populate(populationSize, points.length);
		fitness = new double[populationSize];
		EvaluatePopulation();
	}

	public void loadPointsFile(File selectedFile)
	{
		Path selectedPath = selectedFile.toPath().toAbsolutePath().normalize();
		double[][] selectedPoints = Utg.ReadPointsFile(selectedPath);
		if (selectedPoints.length < 3)
		{
			throw new IllegalArgumentException("O arquivo precisa conter pelo menos 3 pontos.");
		}
		pause();
		String previousInputFile = inputFile;
		int previousPointCount = points.length;
		inputFile = selectedPath.toString();
		points = selectedPoints;
		Initialize();
		firePropertyChange("inputFile", previousInputFile, inputFile);
		firePropertyChange("points", previousPointCount, points.length);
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

	private void addPoint(double x, double y)
	{
		pause();
		int previousPointCount = points.length;
		points = Arrays.copyOf(points, previousPointCount + 1);
		points[previousPointCount] = new double[] {x, y};
		Initialize();
		firePropertyChange("points", previousPointCount, points.length);
	}

	public boolean hasPoints()
	{
		return points != null && points.length >= 3;
	}

	public String getInputFile()
	{
		return inputFile;
	}

	public boolean start()
	{
		if (!hasPoints())
		{
			pause();
			return false;
		}
		boolean wasRunning = programIsRunning;
		programIsRunning = true;
		if (!timer.isRunning())
		{
			timer.start();
		}
		if (!wasRunning)
		{
			firePropertyChange("running", false, true);
		}
		repaint();
		return true;
	}

	public void pause()
	{
		boolean wasRunning = programIsRunning;
		programIsRunning = false;
		if (timer.isRunning())
		{
			timer.stop();
		}
		if (wasRunning)
		{
			firePropertyChange("running", true, false);
		}
		repaint();
	}

	public boolean togglePause()
	{
		if (programIsRunning)
		{
			pause();
			return true;
		}
		return start();
	}

	public boolean restart()
	{
		pause();
		if (!hasPoints())
		{
			return false;
		}
		Initialize();
		return start();
	}

	public boolean isRunning()
	{
		return timer.isRunning();
	}
	
	public void RunAlgorithm(double[][] points)
	{
		if (run <= maxGenerations - 1)
        {
			EvaluatePopulation();
			CumAvrfitness.add(Avrfitness);
        }
		if (run <= maxGenerations - 1)
        {
			Chromosome = NewPop(targetPopulationSize, selectedOnes, selectionRate, this.points.length);
			populationSize = targetPopulationSize;
			run += 1;
        }
	}

	private void EvaluatePopulation()
	{
		fitness = new double[populationSize];
		for (int i = 0; i < populationSize; i++)
		{
			fitness[i] = CalcFitness(Chromosome[i], points);
		}
		rank = Rank(populationSize, fitness);
		selectedOnes = SelectedOnes(populationSize, selectionRate, rank, Chromosome);
		bestRoute = Arrays.copyOf(Chromosome[rank[0]], points.length);
		Minfitness = Math.min(Minfitness, Utg.MinAbs(fitness));
		Avrfitness = Utg.Avr(fitness);
		Maxfitness = Math.max(Maxfitness, Utg.MaxAbs(fitness));
	}

	public int getTargetPopulationSize()
	{
		return targetPopulationSize;
	}

	public void updateConfiguration(int targetPopulationSize, int maxGenerations,
			double selectionRate, double mutationChance)
	{
		this.targetPopulationSize = targetPopulationSize;
		this.maxGenerations = maxGenerations;
		this.selectionRate = selectionRate;
		this.mutationChance = mutationChance;
	}
	
	public int[][] Populate(int populationSize, int NumGenes)
	{
		List<int[]> chromosomes = new ArrayList<int[]>();
		for (int i = 0; i <= populationSize - 1; i += 1)
		{
			int[] NewChromosome = randomChromosome(NumGenes, NumGenes - 1);
			chromosomes.add(NewChromosome);
		}

		return chromosomes.isEmpty() ? null : chromosomes.toArray(int[][]::new);
	}
	
	public double CalcFitness(int[] Chromosome, double[][] points)
	{
		double fitness = Utg.dist(points[Chromosome[points.length - 1]], points[Chromosome[0]]);
		for (int p = 0; p <= points.length - 2; p += 1)
		{
			fitness += Utg.dist(points[Chromosome[p]], points[Chromosome[p + 1]]);
		}
		return fitness;
	}
		
	public int[] Rank(int populationSize, double[] fitness)
	{
		List<Integer> rank = new ArrayList<Integer>();
		double[] fit = Arrays.copyOf(fitness, fitness.length);
		quick_sort(fit, 0, populationSize - 1);
		for (int p = 0; p <= populationSize - 1; p += 1)
		{
			for (int p2 = 0; p2 <= populationSize - 1; p2 += 1)
			{
				if (fitness[p2] == fit[p])
				{
					rank.add(p2);
					p2 = populationSize - 1;
				}
			}
		}
		return rank.isEmpty() ? null : rank.stream().mapToInt(Integer::intValue).toArray();
	}
	
	public int[][] SelectedOnes(int populationSize, double selectionRate, int[] rank, int[][] Chromosomes)
	{
		List<int[]> selected = new ArrayList<int[]>();
		int numParents = Math.max(1, (int)(selectionRate * populationSize));
		for (int i = 0; i < numParents; i += 1)
		{
			selected.add(Chromosomes[rank[i]]);
		}
		return selected.toArray(int[][]::new);
	}
	
	public int[][] NewPop(int populationSize, int[][] parents, double selectionRate, int NumGenes)
	{
		List<int[]> newPop = new ArrayList<int[]>();
		int numParents = Math.min(parents.length, Math.max(1, (int)(selectionRate * populationSize)));
		int retainedParents = Math.min(numParents, populationSize);
		for (int i = 0; i < retainedParents; i += 1)
		{
			newPop.add(parents[i]);
		}
		for (int i = retainedParents; i < populationSize; i += 1)
		{
			int parent1 = (int) (Math.random() * parents.length);
			int parent2 = (int) (Math.random() * parents.length);
			int[] NewChromosome = Breed(parents[parent1], parents[parent2], NumGenes);
			NewChromosome = mutation3(NewChromosome, NumGenes);
			newPop.add(NewChromosome);
		}
		
		return newPop.isEmpty() ? null : newPop.toArray(int[][]::new);
	}
	
	public int[] Breed(int[] parent1, int[] parent2, int NumGenes)
	{
		List<Integer> newGenes = new ArrayList<Integer>();
		Set<Integer> usedGenes = new HashSet<Integer>();
		for (int g = 0; g <= parent1.length - 1; g += 1)
		{
			int newgene = -1;
			if (Math.random() <= 0.5)
			{
				if (!usedGenes.contains(parent2[g]))
				{
					newgene = parent2[g];
				}
				else
				{
					newgene = parent1[g];
				}
			}
			else
			{
				if (!usedGenes.contains(parent1[g]))
				{
					newgene = parent1[g];
				}
				else
				{
					newgene = parent2[g];
				}
			}
			if (!usedGenes.contains(newgene))
			{
				newGenes.add(newgene);
				usedGenes.add(newgene);
			}
			else
			{
				newgene = newRandomGene(usedGenes, NumGenes - 1);
				newGenes.add(newgene);
				usedGenes.add(newgene);
			}
		}
		
		return newGenes.isEmpty() ? null : newGenes.stream().mapToInt(Integer::intValue).toArray();
	}
	
	public int[] mutation3(int[] Chromosome, int NumGenes)
	{
		int[] MutatedChromosome = Arrays.copyOf(Chromosome, Chromosome.length);
		if (Math.random() < mutationChance)
		{
			int flippedgene1 = (int)(Math.random()*NumGenes);
			int flippedgene2 = (int)(Math.random()*NumGenes);
			int originalgene = MutatedChromosome[flippedgene1];
			MutatedChromosome[flippedgene1] = MutatedChromosome[flippedgene2];
			MutatedChromosome[flippedgene2] = originalgene;
		}
		return MutatedChromosome;
	}

	private static int newRandomGene(Set<Integer> usedGenes, int Max)
	{
		int newgene = -1;
		do
		{
			newgene = (int)(Math.random()*(Max + 1));
		} while (usedGenes.contains(newgene));
		return newgene;
	}

	private static int[] randomChromosome(int NumGenes, int Max)
	{
		List<Integer> chromosome = new ArrayList<Integer>();
		Set<Integer> usedGenes = new HashSet<Integer>();
		for (int g = 0; g <= NumGenes - 1; g += 1)
		{
			int gene = newRandomGene(usedGenes, Max);
			chromosome.add(gene);
			usedGenes.add(gene);
		}
		return chromosome.isEmpty() ? null : chromosome.stream().mapToInt(Integer::intValue).toArray();
	}

	private static int partition(double Array[], int low, int high)
	{
		double pi = Array[high];
		int i = (low-1);
		for (int j=low; j<high; j++)
		{
			if (Array[j] <= pi)
			{
				i++;
				double temp = Array[i];
				Array[i] = Array[j];
				Array[j] = temp;
			}
		}

		double temp = Array[i+1];
		Array[i+1] = Array[high];
		Array[high] = temp;

		return i+1;
	}

	private static void quick_sort(double Array[], int low, int high)
	{
		if (low < high)
		{
			int pi = partition(Array, low, high);
			quick_sort(Array, low, pi-1);
			quick_sort(Array, pi+1, high);
		}
	}

	public void DrawRunResults(Graphics g)
	{
		if (!hasPoints())
		{
			DF.DrawText(new int[] {50, 50},
					"Adicione pelo menos 3 pontos para iniciar a analise",
					"Left", 0, "Bold", 18, Color.blue);
		}
		else
		{
			DF.DrawText(new int[] {50, 50}, "Rodada: " + String.valueOf(run), "Left", 0, "Bold", 18, Color.blue);
			DF.DrawBarGraph(new int[] {50, 600}, "Adaptabilidade", new int[] {600, 200}, Color.blue, fitness, Maxfitness);
			DF.DrawText(new int[] {50, 80}, "Melhor adaptabilidade ate o momento: " + String.valueOf(Utg.Round(Minfitness, 2)), "Left", 0, "Bold", 18, Color.blue);
			DF.DrawText(new int[] {50, 100}, "Adaptabilidade media da populacao: " + String.valueOf(Utg.Round(Avrfitness, 2)), "Left", 0, "Bold", 18, Color.blue);
		}

		int mapTop = MAP_BOTTOM - MAP_HEIGHT;
		DF.DrawText(new int[] {MAP_LEFT + MAP_WIDTH / 2, mapTop - 10},
				"Melhor caminho (1 px = 1 m)", "Center", 0, "Bold", 14, Color.blue);
		DF.DrawText(new int[] {MAP_LEFT + MAP_WIDTH + 20, mapTop + 20},
				"Clique na area para adicionar pontos", "Left", 0, "Plain", 13, Color.blue);
		String coordinates = pointerInsideMap
				? String.format(Locale.ROOT, "x: %.2f m, y: %.2f m", pointerX, pointerY)
				: "Coordenadas: mova o cursor sobre a area";
		DF.DrawText(new int[] {MAP_LEFT + MAP_WIDTH + 20, mapTop + 42},
				coordinates, "Left", 0, "Plain", 13, Color.blue);
		DF.DrawRect(new int[] {MAP_LEFT, MAP_BOTTOM}, "BotLeft",
				MAP_WIDTH, MAP_HEIGHT, 1, Color.white, Color.black, true);
		DF.DrawText(new int[] {MAP_LEFT, MAP_BOTTOM + 20}, "0.00 m", "Left", 0, "Plain", 11, Color.black);
		DF.DrawText(new int[] {MAP_LEFT + MAP_WIDTH, MAP_BOTTOM + 20},
				"200.00 m", "Right", 0, "Plain", 11, Color.black);

		Graphics2D mapGraphics = (Graphics2D)g.create(
				MAP_LEFT, mapTop, MAP_WIDTH + 1, MAP_HEIGHT + 1);
		try
		{
			DrawFunctions mapDraw = new DrawFunctions(mapGraphics);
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
				mapDraw.DrawPoint(toMapPoint(point), 6, true, Color.black, Color.blue);
			}
		}
		finally
		{
			mapGraphics.dispose();
		}

		if (!CumAvrfitness.isEmpty())
		{
			double[] averageFitness = CumAvrfitness.stream().mapToDouble(Double::doubleValue).toArray();
			DF.DrawDynLineGraph(new int[] {500,  400}, "Adaptabilidade m\u00E9dia", new double[][] {averageFitness}, Maxfitness, new Color[] {Color.blue});
		}
	}

	private int[] toMapPoint(double[] point)
	{
		return new int[] {(int)Math.round(point[0]), MAP_HEIGHT - (int)Math.round(point[1])};
	}
	
	@Override
	public void paintComponent(Graphics g)
	{
        super.paintComponent(g);
        DF = new DrawFunctions(g);
        if (programIsRunning)
        {
            RunAlgorithm(points);
        }
        if (showGraphs)
        {
			DrawRunResults(g);
        }
        Toolkit.getDefaultToolkit().sync();
        g.dispose();  
    }
	
	@Override
	public void actionPerformed(ActionEvent e) 
	{
		repaint();
	}

	class TAdapter extends KeyAdapter 
	{	
	    @Override
	    public void keyPressed(KeyEvent e) 
	    {
	        int key = e.getKeyCode();
            if (key == KeyEvent.VK_PAUSE) 
            {
                togglePause();
            }
	    }
	}
}
