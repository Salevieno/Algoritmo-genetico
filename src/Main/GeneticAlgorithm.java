package main;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class GeneticAlgorithm
{
	private final PropertyChangeSupport propertyChanges = new PropertyChangeSupport(this);
	private int populationSize = AppConfig.populationSize();
	private int targetPopulationSize = populationSize;
	private int run;
	private int maxGenerations = AppConfig.maxGenerations();
	private double selectionRate = AppConfig.selectionRate();
	private double mutationChance = AppConfig.mutationChance();
	private int[][] chromosomes;
	private double[] fitness = new double[0];
	private int[][] selectedOnes;
	private int[] rank;
	private final List<Double> cumulativeAverageFitness = new ArrayList<>();
	private double minimumFitness = 99999;
	private double averageFitness;
	private double maximumFitness = -99999;
	private int[] bestRoute;
	private boolean running;
	private String inputFile;
	private double[][] points = new double[0][0];

	public void initialize()
	{
		populationSize = targetPopulationSize;
		run = 0;
		cumulativeAverageFitness.clear();
		minimumFitness = 99999;
		maximumFitness = -99999;
		averageFitness = 0;
		rank = null;
		selectedOnes = null;
		bestRoute = null;
		fitness = new double[0];
		chromosomes = null;
		if (!hasPoints())
		{
			return;
		}
		chromosomes = populate(populationSize, points.length);
		fitness = new double[populationSize];
		evaluatePopulation();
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
		initialize();
		propertyChanges.firePropertyChange("inputFile", previousInputFile, inputFile);
		propertyChanges.firePropertyChange("points", previousPointCount, points.length);
	}

	public void addPoint(double x, double y)
	{
		pause();
		int previousPointCount = points.length;
		points = Arrays.copyOf(points, previousPointCount + 1);
		points[previousPointCount] = new double[] {x, y};
		initialize();
		propertyChanges.firePropertyChange("points", previousPointCount, points.length);
	}

	public boolean hasPoints()
	{
		return points != null && points.length >= 3;
	}

	public double[][] getPoints()
	{
		return points;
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
		boolean wasRunning = running;
		running = true;
		if (!wasRunning)
		{
			propertyChanges.firePropertyChange("running", false, true);
		}
		return true;
	}

	public void pause()
	{
		boolean wasRunning = running;
		running = false;
		if (wasRunning)
		{
			propertyChanges.firePropertyChange("running", true, false);
		}
	}

	public boolean togglePause()
	{
		if (running)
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
		initialize();
		return start();
	}

	public boolean isRunning()
	{
		return running;
	}

	public void addPropertyChangeListener(String propertyName, PropertyChangeListener listener)
	{
		propertyChanges.addPropertyChangeListener(propertyName, listener);
	}

	public void advanceGeneration()
	{
		if (run <= maxGenerations - 1)
		{
			evaluatePopulation();
			cumulativeAverageFitness.add(averageFitness);
		}
		if (run <= maxGenerations - 1)
		{
			chromosomes = newPopulation(targetPopulationSize, selectedOnes, selectionRate, points.length);
			populationSize = targetPopulationSize;
			run += 1;
		}
	}

	private void evaluatePopulation()
	{
		fitness = new double[populationSize];
		for (int i = 0; i < populationSize; i++)
		{
			fitness[i] = calculateFitness(chromosomes[i], points);
		}
		rank = rank(populationSize, fitness);
		selectedOnes = selectOnes(populationSize, selectionRate, rank, chromosomes);
		bestRoute = Arrays.copyOf(chromosomes[rank[0]], points.length);
		minimumFitness = Math.min(minimumFitness, Utg.MinAbs(fitness));
		averageFitness = Utg.Avr(fitness);
		maximumFitness = Math.max(maximumFitness, Utg.MaxAbs(fitness));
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

	public int getRun()
	{
		return run;
	}

	public double[] getFitness()
	{
		return fitness;
	}

	public double getMinimumFitness()
	{
		return minimumFitness;
	}

	public double getAverageFitness()
	{
		return averageFitness;
	}

	public double getMaximumFitness()
	{
		return maximumFitness;
	}

	public int[] getBestRoute()
	{
		return bestRoute;
	}

	public double[] getCumulativeAverageFitness()
	{
		return cumulativeAverageFitness.stream().mapToDouble(Double::doubleValue).toArray();
	}

	private int[][] populate(int populationSize, int numberOfGenes)
	{
		List<int[]> chromosomes = new ArrayList<>();
		for (int i = 0; i <= populationSize - 1; i += 1)
		{
			chromosomes.add(randomChromosome(numberOfGenes, numberOfGenes - 1));
		}
		return chromosomes.isEmpty() ? null : chromosomes.toArray(int[][]::new);
	}

	private double calculateFitness(int[] chromosome, double[][] points)
	{
		double fitness = Utg.dist(points[chromosome[points.length - 1]], points[chromosome[0]]);
		for (int p = 0; p <= points.length - 2; p += 1)
		{
			fitness += Utg.dist(points[chromosome[p]], points[chromosome[p + 1]]);
		}
		return fitness;
	}

	private int[] rank(int populationSize, double[] fitness)
	{
		List<Integer> rank = new ArrayList<>();
		double[] sortedFitness = Arrays.copyOf(fitness, fitness.length);
		quickSort(sortedFitness, 0, populationSize - 1);
		for (int p = 0; p <= populationSize - 1; p += 1)
		{
			for (int p2 = 0; p2 <= populationSize - 1; p2 += 1)
			{
				if (fitness[p2] == sortedFitness[p])
				{
					rank.add(p2);
					p2 = populationSize - 1;
				}
			}
		}
		return rank.isEmpty() ? null : rank.stream().mapToInt(Integer::intValue).toArray();
	}

	private int[][] selectOnes(int populationSize, double selectionRate, int[] rank, int[][] chromosomes)
	{
		List<int[]> selected = new ArrayList<>();
		int numParents = Math.max(1, (int)(selectionRate * populationSize));
		for (int i = 0; i < numParents; i += 1)
		{
			selected.add(chromosomes[rank[i]]);
		}
		return selected.toArray(int[][]::new);
	}

	private int[][] newPopulation(int populationSize, int[][] parents, double selectionRate, int numberOfGenes)
	{
		List<int[]> newPopulation = new ArrayList<>();
		int numParents = Math.min(parents.length, Math.max(1, (int)(selectionRate * populationSize)));
		int retainedParents = Math.min(numParents, populationSize);
		for (int i = 0; i < retainedParents; i += 1)
		{
			newPopulation.add(parents[i]);
		}
		for (int i = retainedParents; i < populationSize; i += 1)
		{
			int parent1 = (int)(Math.random() * parents.length);
			int parent2 = (int)(Math.random() * parents.length);
			int[] newChromosome = breed(parents[parent1], parents[parent2], numberOfGenes);
			newChromosome = mutate(newChromosome, numberOfGenes);
			newPopulation.add(newChromosome);
		}
		return newPopulation.isEmpty() ? null : newPopulation.toArray(int[][]::new);
	}

	private int[] breed(int[] parent1, int[] parent2, int numberOfGenes)
	{
		List<Integer> newGenes = new ArrayList<>();
		Set<Integer> usedGenes = new HashSet<>();
		for (int g = 0; g <= parent1.length - 1; g += 1)
		{
			int newGene;
			if (Math.random() <= 0.5)
			{
				newGene = usedGenes.contains(parent2[g]) ? parent1[g] : parent2[g];
			}
			else
			{
				newGene = usedGenes.contains(parent1[g]) ? parent2[g] : parent1[g];
			}
			if (!usedGenes.contains(newGene))
			{
				newGenes.add(newGene);
				usedGenes.add(newGene);
			}
			else
			{
				newGene = newRandomGene(usedGenes, numberOfGenes - 1);
				newGenes.add(newGene);
				usedGenes.add(newGene);
			}
		}
		return newGenes.isEmpty() ? null : newGenes.stream().mapToInt(Integer::intValue).toArray();
	}

	private int[] mutate(int[] chromosome, int numberOfGenes)
	{
		int[] mutatedChromosome = Arrays.copyOf(chromosome, chromosome.length);
		if (Math.random() < mutationChance)
		{
			int flippedGene1 = (int)(Math.random() * numberOfGenes);
			int flippedGene2 = (int)(Math.random() * numberOfGenes);
			int originalGene = mutatedChromosome[flippedGene1];
			mutatedChromosome[flippedGene1] = mutatedChromosome[flippedGene2];
			mutatedChromosome[flippedGene2] = originalGene;
		}
		return mutatedChromosome;
	}

	private static int newRandomGene(Set<Integer> usedGenes, int max)
	{
		int newGene;
		do
		{
			newGene = (int)(Math.random() * (max + 1));
		} while (usedGenes.contains(newGene));
		return newGene;
	}

	private static int[] randomChromosome(int numberOfGenes, int max)
	{
		List<Integer> chromosome = new ArrayList<>();
		Set<Integer> usedGenes = new HashSet<>();
		for (int g = 0; g <= numberOfGenes - 1; g += 1)
		{
			int gene = newRandomGene(usedGenes, max);
			chromosome.add(gene);
			usedGenes.add(gene);
		}
		return chromosome.isEmpty() ? null : chromosome.stream().mapToInt(Integer::intValue).toArray();
	}

	private static int partition(double[] array, int low, int high)
	{
		double pivot = array[high];
		int i = low - 1;
		for (int j = low; j < high; j++)
		{
			if (array[j] <= pivot)
			{
				i++;
				double temp = array[i];
				array[i] = array[j];
				array[j] = temp;
			}
		}
		double temp = array[i + 1];
		array[i + 1] = array[high];
		array[high] = temp;
		return i + 1;
	}

	private static void quickSort(double[] array, int low, int high)
	{
		if (low < high)
		{
			int pivot = partition(array, low, high);
			quickSort(array, low, pivot - 1);
			quickSort(array, pivot + 1, high);
		}
	}
}
