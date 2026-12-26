package Main;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public abstract class Utg
{
	public static double[][] ReadPointsFile(Path file)
	{
		List<double[]> points = new ArrayList<double[]>();
		try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8))
		{
			String line;
			int lineNumber = 0;
			while ((line = reader.readLine()) != null)
			{
				lineNumber += 1;
				String trimmedLine = line.trim();
				if (trimmedLine.startsWith("_"))
				{
					break;
				}
				if (trimmedLine.isEmpty())
				{
					throw new IllegalArgumentException(
							"linha " + lineNumber + " esta vazia.");
				}

				String[] coordinates = trimmedLine.split(",", -1);
				if (coordinates.length != 2)
				{
					throw new IllegalArgumentException(
							"linha " + lineNumber + " deve conter exatamente duas coordenadas separadas por virgula.");
				}

				try
				{
					double x = Double.parseDouble(coordinates[0].trim());
					double y = Double.parseDouble(coordinates[1].trim());
					if (!Double.isFinite(x) || !Double.isFinite(y))
					{
						throw new NumberFormatException("coordenada nao finita");
					}
					points.add(new double[] {x, y});
				}
				catch (NumberFormatException e)
				{
					throw new IllegalArgumentException(
							"linha " + lineNumber + " contem coordenadas numericas invalidas.", e);
				}
			}
		}
		catch (IOException e)
		{
			throw new IllegalArgumentException(
					"Nao foi possivel ler o arquivo: " + file, e);
		}

		if (points.isEmpty())
		{
			throw new IllegalArgumentException("O arquivo nao contem pontos.");
		}
		return points.toArray(new double[points.size()][]);
	}

	public static String[][] ReadcsvFile(String FileName)
	{
		BufferedReader br = null;
		String line = "";
		String separator = ",";
		String[][] Input = null;
		try
		{
			br = new BufferedReader(new FileReader(FileName));
			line = br.readLine();
			while (line != null & !line.contains("_"))
			{
				Input = AddElem(Input, line.split(separator));
				line = br.readLine();
			}
		}
		catch (FileNotFoundException e)
		{
			e.printStackTrace();
		}
		catch (IOException e)
		{
			e.printStackTrace();
		}
		finally
		{
			if (br != null)
			{
				try
				{
					br.close();
				}
				catch (IOException e)
				{
					e.printStackTrace();
				}
			}
		}
		return Input;
	}

	public static int RandomNewGene(int[] Chromosome, int Max)
	{
		int newgene = -1;
		do
		{
			newgene = (int)(Math.random()*(Max + 1));
		} while (ArrayContains(Chromosome, newgene));

		return newgene;
	}

	public static int[] RandomChromosome(int NumGenes, int Max)
	{
		int[] Chromosome = null;
		for (int g = 0; g <= NumGenes - 1; g += 1)
		{
			Chromosome = AddElem(Chromosome, RandomNewGene(Chromosome, Max));
		}
		return Chromosome;
	}

	public static int newRandomGene(int[] Chromosome, int Max)
	{
		int newgene = -1;
		do
		{
			newgene = (int)(Math.random()*(Max + 1));
		} while (ArrayContains(Chromosome, newgene));
		return newgene;
	}

	public static double[] AddElem(double[] OriginalArray, double NewElem)
	{
		if (OriginalArray == null)
		{
			return new double[] {NewElem};
		}
		else
		{
			double[] NewArray = new double[OriginalArray.length + 1];
			for (int i = 0; i <= OriginalArray.length - 1; i += 1)
			{
				NewArray[i] = OriginalArray[i];
			}
			NewArray[OriginalArray.length] = NewElem;
			return NewArray;
		}
	}

	public static String[][] AddElem(String[][] OriginalArray, String[] NewElem)
	{
		if (OriginalArray == null)
		{
			return new String[][] {NewElem};
		}
		else
		{
			String[][] NewArray = new String[OriginalArray.length + 1][];
			for (int i = 0; i <= OriginalArray.length - 1; i += 1)
			{
				NewArray[i] = OriginalArray[i];
			}
			NewArray[OriginalArray.length] = NewElem;
			return NewArray;
		}
	}

	public static int[][] AddElem(int[][] OriginalArray, int[] NewElem)
	{
		if (OriginalArray == null)
		{
			return new int[][] {NewElem};
		}
		else
		{
			int[][] NewArray = new int[OriginalArray.length + 1][];
			for (int i = 0; i <= OriginalArray.length - 1; i += 1)
			{
				NewArray[i] = OriginalArray[i];
			}
			NewArray[OriginalArray.length] = NewElem;
			return NewArray;
		}
	}

	public static double[][] Transpose(double[][] OriginalArray)
	{
		double[][] NewArray = new double[OriginalArray[0].length][OriginalArray.length];
		for (int i = 0; i <= NewArray.length - 1; i += 1)
		{
			for (int j = 0; j <= NewArray[i].length - 1; j += 1)
			{
				NewArray[i][j] = OriginalArray[j][i];
			}
		}
		return NewArray;
	}

	public static double[] MapLinear(double min, double max, double from, double to, double[] x)
	{
		double[] newpoint = new double[x.length];
		for (int p = 0; p <= x.length - 1; p += 1)
		{
			newpoint[p] = from + to * (x[p] - min) / (max - min);
		}

		return newpoint;
	}

	public static float Round(double num, int decimals)
	{
		return BigDecimal.valueOf(num).setScale(decimals, RoundingMode.HALF_EVEN).floatValue();
	}

	public static int[] OffsetFromPos(String Alignment, int l, int h)
	{
		int[] offset = new int[2];
		if (Alignment.equals("TopLeft"))
		{
			offset[0] = 0;
			offset[1] = 0;
		}
		if (Alignment.equals("BotLeft"))
		{
			offset[0] = 0;
			offset[1] = -h;
		}
		if (Alignment.equals("Center"))
		{
			offset[0] = -l/2;
			offset[1] = -h/2;
		}
		if (Alignment.equals("BotRight"))
		{
			offset[0] = -l;
			offset[1] = -h;
		}
		if (Alignment.equals("TopRight"))
		{
			offset[0] = -l;
			offset[1] = 0;
		}
		return offset;
	}

	public static int TextL(String Text, Font TextFont, int size, Graphics G)
	{
		FontMetrics metrics = G.getFontMetrics(TextFont);
		return (int)(metrics.stringWidth(Text)*0.05*size);
	}

	public static int TextH(int TextSize)
	{
		return (int)(0.8*TextSize);
	}

	public static int partition(double Array[], int low, int high)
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

	public static void quick_sort(double Array[], int low, int high)
	{
		if (low < high)
		{
			int pi = partition(Array, low, high);
			quick_sort(Array, low, pi-1);
			quick_sort(Array, pi+1, high);
		}
	}

	public static int[] doubleArraytointArray(double[] originalarray)
	{
		int[] newarray = new int[originalarray.length];
		for (int i = 0; i <= originalarray.length - 1; i += 1)
		{
			newarray[i] = (int) originalarray[i];
		}

		return newarray;
	}

	public static double MinAbs(double[] vector)
	{
		double min = vector[0];
		for (int i = 0; i <= vector.length - 1; i += 1)
		{
			if (vector[i] < min)
			{
				min = vector[i];
			}
		}

		return min;
	}

	public static double MaxAbs(double[] vector)
	{
		double max = vector[0];
		for (int i = 0; i <= vector.length - 1; i += 1)
		{
			if (max < vector[i])
			{
				max = vector[i];
			}
		}

		return max;
	}

	public static double Avr(double[] vector)
	{
		double sum = vector[0];
		for (int i = 0; i <= vector.length - 1; i += 1)
		{
			sum += vector[i];
		}

		return (double)sum / vector.length;
	}

	public static boolean ArrayContains(int[] Array, int value)
	{
		if (Array != null)
		{
			for (int i = 0; i <= Array.length - 1; i += 1)
			{
				if (Array[i] == value)
				{
					return true;
				}
			}
		}
		return false;
	}

	public static int[] AddElem(int[] OriginalArray, int NewElem)
	{
		if (OriginalArray == null)
		{
			return new int[] {NewElem};
		}
		else
		{
			int[] NewArray = new int[OriginalArray.length + 1];
			for (int i = 0; i <= OriginalArray.length - 1; i += 1)
			{
				NewArray[i] = OriginalArray[i];
			}
			NewArray[OriginalArray.length] = NewElem;
			return NewArray;
		}
	}

	public static double dist(double[] PosA, double[] PosB)
	{
		return (Math.sqrt(Math.pow(PosB[0] - PosA[0], 2) + Math.pow(PosB[1] - PosA[1], 2)));
	}
}
