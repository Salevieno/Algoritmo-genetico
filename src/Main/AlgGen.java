package Main;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.nio.file.Path;
import java.util.Arrays;

import javax.swing.JPanel;
import javax.swing.Timer;
import Graphics.DrawFunctions;

public class AlgGen extends JPanel implements ActionListener
{
	private static final long serialVersionUID = 1L;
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
	private double[] CumAvrfitness = null;
	private double Minfitness, Avrfitness, Maxfitness;
	private int[] bestRoute;
	private boolean showGraphs = AppConfig.showGraphs(), programIsRunning = false;
	private String inputFile = null;
	private double[][] points = new double[0][0];
	DrawFunctions DF;
	
	public AlgGen() 
	{		
		Initialize();
		int updateIntervalMillis = AppConfig.updateIntervalMillis();
		timer = new Timer(updateIntervalMillis, this);
		addKeyListener(new TAdapter());
		setFocusable(true);
	}
	
	public void Initialize()
	{
		populationSize = targetPopulationSize;
		run = 0;
		CumAvrfitness = null;
		Minfitness = 99999;
		Maxfitness = -99999;
		Avrfitness = 0;
		rank = null;
		selectedOnes = null;
		bestRoute = null;
		fitness = new double[0];
		Chromosome = null;
		if (inputFile == null)
		{
			points = new double[0][0];
			return;
		}
		points = Utg.ReadPointsFile(Path.of(inputFile));
		if (points.length < 3)
		{
			throw new IllegalArgumentException("O arquivo precisa conter pelo menos 3 pontos.");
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
		inputFile = selectedPath.toString();
		Initialize();
		firePropertyChange("inputFile", previousInputFile, inputFile);
		repaint();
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
			CumAvrfitness = Utg.AddElem(CumAvrfitness, Avrfitness);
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
		int[][] Chromosomes = null;
		for (int i = 0; i <= populationSize - 1; i += 1)
		{
			int[] NewChromosome = Utg.RandomChromosome(NumGenes, NumGenes - 1);
			Chromosomes = Utg.AddElem(Chromosomes, NewChromosome);
		}
		
		return Chromosomes;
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
		int[] rank = null;
		double[] fit = Arrays.copyOf(fitness, fitness.length);
		Utg.quick_sort(fit, 0, populationSize - 1);
		for (int p = 0; p <= populationSize - 1; p += 1)
		{
			for (int p2 = 0; p2 <= populationSize - 1; p2 += 1)
			{
				if (fitness[p2] == fit[p])
				{
					rank = Utg.AddElem(rank, p2);
					p2 = populationSize - 1;
				}
			}
		}
		return rank;
	}
	
	public int[][] SelectedOnes(int populationSize, double selectionRate, int[] rank, int[][] Chromosomes)
	{
		int[][] Selected = null;
		int numParents = Math.max(1, (int)(selectionRate * populationSize));
		for (int i = 0; i < numParents; i += 1)
		{
			Selected = Utg.AddElem(Selected, Chromosomes[rank[i]]);
		}
		return Selected;
	}
	
	public int[][] NewPop(int populationSize, int[][] parents, double selectionRate, int NumGenes)
	{
		int[][] newPop = null;
		int numParents = Math.min(parents.length, Math.max(1, (int)(selectionRate * populationSize)));
		int retainedParents = Math.min(numParents, populationSize);
		for (int i = 0; i < retainedParents; i += 1)
		{
			newPop = Utg.AddElem(newPop, parents[i]);
		}
		for (int i = retainedParents; i < populationSize; i += 1)
		{
			int parent1 = (int) (Math.random() * parents.length);
			int parent2 = (int) (Math.random() * parents.length);
			int[] NewChromosome = Breed(parents[parent1], parents[parent2], NumGenes);
			NewChromosome = mutation3(NewChromosome, NumGenes);
			newPop = Utg.AddElem(newPop, NewChromosome);
		}
		
		return newPop;
	}
	
	public int[] Breed(int[] parent1, int[] parent2, int NumGenes)
	{
		int[] NewGenes = null;
		for (int g = 0; g <= parent1.length - 1; g += 1)
		{
			int newgene = -1;
			if (Math.random() <= 0.5)
			{
				if (!Utg.ArrayContains(NewGenes, parent2[g]))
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
				if (!Utg.ArrayContains(NewGenes, parent1[g]))
				{
					newgene = parent1[g];
				}
				else
				{
					newgene = parent2[g];
				}
			}
			if (!Utg.ArrayContains(NewGenes, newgene))
			{
				NewGenes = Utg.AddElem(NewGenes, newgene);
			}
			else
			{
				NewGenes = Utg.AddElem(NewGenes, Utg.newRandomGene(NewGenes, NumGenes - 1));
			}
		}
		
		return NewGenes;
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
	
	public void DrawRunResults()
	{
		if (!hasPoints())
		{
			DF.DrawText(new int[] {50, 50},
					"Selecione um arquivo com pelo menos 3 pontos",
					"Left", 0, "Bold", 18, Color.blue);
			return;
		}
		DF.DrawText(new int[] {50, 50}, "Rodada: " + String.valueOf(run), "Left", 0, "Bold", 18, Color.blue);
		DF.DrawBarGraph(new int[] {50, 600}, "Adaptabilidade", new int[] {600, 200}, Color.blue, fitness, Maxfitness);
		DF.PlotPoints(new int[] {50, 350}, "Pontos", new int[] {200, 200}, Color.blue, Color.black, Utg.Transpose(points)[0], Utg.Transpose(points)[1]);
		double[] x = new double[points.length + 1], y = new double[points.length + 1];
		for (int p = 0; p <= points.length - 1; p += 1)
		{
			x[p] = points[bestRoute[p]][0];
			y[p] = points[bestRoute[p]][1];
		}
		x[points.length] = x[0];
		y[points.length] = y[0];
		x = Utg.MapLinear(Utg.MinAbs(x), Utg.MaxAbs(x), 0, 200, x);
		y = Utg.MapLinear(Utg.MinAbs(y), Utg.MaxAbs(y), 0, 200, y);
		
		for (int p = 0; p <= points.length; p += 1)
		{
			x[p] = 50 + x[p];
			y[p] = 350 - y[p];
		}
		if (CumAvrfitness != null && 0 < CumAvrfitness.length)
		{
			DF.DrawDynLineGraph(new int[] {500,  400}, "Adaptabilidade m\u00E9dia", new double[][] {CumAvrfitness}, Maxfitness, new Color[] {Color.blue});
		}
		DF.DrawPolyLine(Utg.doubleArraytointArray(x), Utg.doubleArraytointArray(y), 2, Color.cyan);
		DF.DrawText(new int[] {50, 80}, "Melhor adaptabilidade at\u00E9 o momento: " + String.valueOf(Utg.Round(Minfitness, 2)), "Left", 0, "Bold", 18, Color.blue);
		DF.DrawText(new int[] {50, 100}, "Adaptabilidade m\u00E9dia da popula\u00E7\u00E3o: " + String.valueOf(Utg.Round(Avrfitness, 2)), "Left", 0, "Bold", 18, Color.blue);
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
    		DrawRunResults();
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
