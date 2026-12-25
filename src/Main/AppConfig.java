package Main;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class AppConfig
{
	private static final Properties properties = loadProperties();

	private AppConfig()
	{
	}

	private static Properties loadProperties()
	{
		Properties loaded = new Properties();

		Path externalProperties = Path.of("application.properties");
		if (Files.isRegularFile(externalProperties))
		{
			try (Reader reader = Files.newBufferedReader(externalProperties, StandardCharsets.UTF_8))
			{
				loaded.load(reader);
			}
			catch (IOException e)
					{
				throw new IllegalStateException("Nao foi possivel carregar application.properties.", e);
			}
		}
		return loaded;
	}

	public static int populationSize()
	{
		return getPositiveInt("algorithm.populationSize", "ALG_GEN_POPULATION_SIZE");
	}

	public static int maxGenerations()
	{
		return getPositiveInt("algorithm.maxGenerations", "ALG_GEN_MAX_GENERATIONS");
	}

	public static double selectionRate()
	{
		return getRate("algorithm.selectionRate", "ALG_GEN_SELECTION_RATE", false);
	}

	public static double mutationChance()
	{
		return getRate("algorithm.mutationChance", "ALG_GEN_MUTATION_CHANCE", true);
	}

	public static int updateIntervalMillis()
	{
		return getPositiveInt("algorithm.updateIntervalMillis", "ALG_GEN_UPDATE_INTERVAL_MILLIS");
	}

	public static String inputFile()
	{
		return getRequiredString("input.file", "ALG_GEN_INPUT_FILE");
	}

	public static int windowWidth()
	{
		return getPositiveInt("ui.windowWidth", "ALG_GEN_WINDOW_WIDTH");
	}

	public static int windowHeight()
	{
		return getPositiveInt("ui.windowHeight", "ALG_GEN_WINDOW_HEIGHT");
	}

	public static String windowTitle()
	{
		return getRequiredString("ui.windowTitle", "ALG_GEN_WINDOW_TITLE");
	}

	public static boolean showGraphs()
	{
		return getBoolean("ui.showGraphs", "ALG_GEN_SHOW_GRAPHS");
	}

	private static String getRequiredString(String propertyName, String envName)
	{
		String envValue = System.getenv(envName);
		String value = envValue == null
			? properties.getProperty(propertyName)
			: envValue;

		if (value == null || value.isBlank())
		{
			throw new IllegalArgumentException(envName + " nao pode estar vazio.");
		}
		return value.trim();
	}

	private static int getPositiveInt(String propertyName, String envName)
	{
		String value = getRequiredString(propertyName, envName);
		try
		{
			int parsedValue = Integer.parseInt(value);
			if (0 < parsedValue)
			{
				return parsedValue;
			}
		}
		catch (NumberFormatException e)
		{
			throw new IllegalArgumentException(envName + " deve ser um inteiro. Valor recebido: " + value, e);
		}
		throw new IllegalArgumentException(envName + " deve ser maior que zero.");
	}

	private static double getDouble(String propertyName, String envName)
	{
		String value = getRequiredString(propertyName, envName);
		try
		{
			return Double.parseDouble(value);
		}
		catch (NumberFormatException e)
		{
			throw new IllegalArgumentException(envName + " deve ser um numero decimal. Valor recebido: " + value, e);
		}
	}

	private static double getRate(String propertyName, String envName, boolean allowZero)
	{
		double value = getDouble(propertyName, envName);
		if (0.0 <= value && value <= 1.0 && (allowZero || 0.0 < value))
		{
			return value;
		}
        String msg = envName + (allowZero ? " deve estar entre 0 e 1." : " deve ser maior que 0 e menor ou igual a 1.") ;
		throw new IllegalArgumentException(msg);
	}

	private static boolean getBoolean(String propertyName, String envName)
	{
		String value = getRequiredString(propertyName, envName);
		if ("true".equalsIgnoreCase(value))
		{
			return true;
		}
		if ("false".equalsIgnoreCase(value))
		{
			return false;
		}
		throw new IllegalArgumentException(envName + " deve ser true ou false. Valor recebido: " + value);
	}
}
