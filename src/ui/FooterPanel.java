package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeListener;
import javax.swing.filechooser.FileNameExtensionFilter;

import main.AppConfig;
import main.GeneticAlgorithm;

public final class FooterPanel extends JPanel
{
	private static final String HEADING = "CONFIGURA\u00C7\u00D5ES DA EVOLU\u00C7\u00C3O";
	private static final String GENERATION_HINT = "As altera\u00E7\u00F5es valem a partir da pr\u00F3xima gera\u00E7\u00E3o";
	private static final String POPULATION_LABEL = "Tamanho da popula\u00E7\u00E3o";
	private static final String GENERATIONS_LABEL = "Limite de gera\u00E7\u00F5es";
	private static final String SELECTION_LABEL = "Taxa de sele\u00E7\u00E3o";
	private static final String MUTATION_LABEL = "Chance de muta\u00E7\u00E3o";
	private static final String START_BUTTON = "Iniciar";
	private static final String PAUSE_BUTTON = "Pausar";
	private static final String RESTART_BUTTON = "Reiniciar";
	private static final String EXIT_BUTTON = "Encerrar";
	private static final String SELECT_FILE_BUTTON = "Selecionar arquivo";
	private static final String FILE_CHOOSER_TITLE = "Selecionar arquivo de pontos";
	private static final String FILE_CHOOSER_FILTER = "Arquivos de pontos (*.txt, *.csv)";
	private static final String NO_FILE_SELECTED = "Nenhum arquivo selecionado";
	private static final String FILE_LABEL_PREFIX = "Arquivo: ";
	private static final String POPULATION_VALUE_SUFFIX = " indiv\u00EDduos";
	private static final String PERCENTAGE_FORMAT = "%.1f%%";
	private static final String INVALID_FILE_TITLE = "Arquivo de pontos invalido";
	private static final String START_WARNING = "Selecione um arquivo com pelo menos 3 pontos antes de iniciar.";
	private static final String START_WARNING_TITLE = "A analise nao pode iniciar";
	private static final String RESTART_WARNING = "Selecione um arquivo com pelo menos 3 pontos antes de reiniciar.";
	private static final String RESTART_WARNING_TITLE = "A analise nao pode reiniciar";

	private static final Color BACKGROUND = new Color(24, 32, 45);
	private static final Color ACCENT = new Color(65, 190, 170);
	private static final Color PRIMARY_BUTTON_TEXT = new Color(245, 250, 252);
	private static final Color DARK_THEME = new Color(10, 10, 20);
	private static final Color LIGHT_THEME = new Color(230, 230, 250);
	private static final Color DARK_THEME_TEXT = new Color(235, 241, 248);
	private static final Color LIGHT_THEME_TEXT = new Color(38, 45, 56);
	private static final Color DARK_THEME_MUTED_TEXT = new Color(155, 170, 188);
	private static final Color LIGHT_THEME_MUTED_TEXT = new Color(92, 103, 119);
	private static final Color SECONDARY_BUTTON_BACKGROUND = new Color(48, 61, 78);

	private final GeneticAlgorithm algorithm;
	private final JSlider populationSlider;
	private final JSlider generationsSlider;
	private final JSlider selectionSlider;
	private final JSlider mutationSlider;
	private final JLabel headingLabel = new JLabel(HEADING);
	private final JLabel hintLabel = new JLabel(GENERATION_HINT);
	private final JLabel populationValue = new JLabel();
	private final JLabel generationsValue = new JLabel();
	private final JLabel selectionValue = new JLabel();
	private final JLabel mutationValue = new JLabel();
	private final List<JLabel> mutedLabels = new ArrayList<>();
	private final JButton runButton = new JButton(START_BUTTON);
	private final JButton restartButton = new JButton(RESTART_BUTTON);
	private final JLabel inputFileLabel = new JLabel();
	private boolean darkTheme = true;

	public FooterPanel(GeneticAlgorithm algorithm)
	{
		this.algorithm = algorithm;
		this.setLayout(new BorderLayout(0, 8));
		this.setBackground(BACKGROUND);
		this.setPreferredSize(new Dimension(0, 210));

		JPanel header = new JPanel(new BorderLayout());
		header.setOpaque(false);
		mutedLabels.add(hintLabel);
		headingLabel.setFont(headingLabel.getFont().deriveFont(Font.BOLD, 12f));
		header.add(headingLabel, BorderLayout.WEST);
		hintLabel.setFont(hintLabel.getFont().deriveFont(Font.PLAIN, 11f));
		header.add(hintLabel, BorderLayout.EAST);
		add(header, BorderLayout.NORTH);

		int initialPop = algorithm.getTargetPopulationSize();
		int initialGen = AppConfig.maxGenerations();
		populationSlider = createSlider(Math.min(20, initialPop), Math.max(1000, initialPop), initialPop);
		generationsSlider = createSlider(Math.min(100, initialGen), Math.max(10000, initialGen), initialGen);
		selectionSlider = createSlider(1, 1000, (int)Math.round(AppConfig.selectionRate() * 1000));
		mutationSlider = createSlider(0, 1000, (int)Math.round(AppConfig.mutationChance() * 1000));

		JPanel controls = new JPanel(new GridLayout(2, 2, 18, 4));
		controls.setOpaque(false);
		controls.add(createControl(POPULATION_LABEL, populationSlider, populationValue));
		controls.add(createControl(GENERATIONS_LABEL, generationsSlider, generationsValue));
		controls.add(createControl(SELECTION_LABEL, selectionSlider, selectionValue));
		controls.add(createControl(MUTATION_LABEL, mutationSlider, mutationValue));
		add(controls, BorderLayout.CENTER);

		JPanel actions = new JPanel(new GridLayout(2, 1, 0, 6));
		actions.setOpaque(false);
		JPanel fileActions = new JPanel(new BorderLayout(10, 0));
		fileActions.setOpaque(false);
		mutedLabels.add(inputFileLabel);
		inputFileLabel.setFont(inputFileLabel.getFont().deriveFont(Font.PLAIN, 11f));
		updateInputFileLabel();
		JButton selectFileButton = new JButton(SELECT_FILE_BUTTON);
		styleButton(selectFileButton, true);
		selectFileButton.addActionListener(event ->
		{
			JFileChooser chooser = new JFileChooser();
			chooser.setDialogTitle(FILE_CHOOSER_TITLE);
			chooser.setFileFilter(new FileNameExtensionFilter(
					FILE_CHOOSER_FILTER, "txt", "csv"));
			String inputFile = algorithm.getInputFile();
			if (inputFile != null)
			{
				Path currentDirectory = Path.of(inputFile).toAbsolutePath().normalize().getParent();
				if (currentDirectory != null)
				{
					chooser.setCurrentDirectory(currentDirectory.toFile());
				}
			}

			if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
			{
				try
				{
					algorithm.loadPointsFile(chooser.getSelectedFile());
					updateInputFileLabel();
				}
				catch (IllegalArgumentException ex)
				{
					JOptionPane.showMessageDialog(this,
							ex.getMessage(),
							INVALID_FILE_TITLE,
							JOptionPane.ERROR_MESSAGE);
				}
			}
		});
		fileActions.add(inputFileLabel, BorderLayout.CENTER);
		fileActions.add(selectFileButton, BorderLayout.EAST);
		actions.add(fileActions);

		JPanel runActions = new JPanel(new GridLayout(1, 3, 12, 0));
		runActions.setOpaque(false);
		styleButton(runButton, true);
		runButton.addActionListener(event ->
		{
			if (!algorithm.togglePause())
			{
				JOptionPane.showMessageDialog(this,
						START_WARNING,
						START_WARNING_TITLE,
						JOptionPane.WARNING_MESSAGE);
			}
			updateActionButtons();
		});
		styleButton(restartButton, false);
		restartButton.addActionListener(event ->
		{
			if (!algorithm.restart())
			{
				JOptionPane.showMessageDialog(this,
						RESTART_WARNING,
						RESTART_WARNING_TITLE,
						JOptionPane.WARNING_MESSAGE);
			}
			updateActionButtons();
		});
		JButton exitButton = new JButton(EXIT_BUTTON);
		styleButton(exitButton, false);
		exitButton.addActionListener(event ->
		{
			java.awt.Window window = SwingUtilities.getWindowAncestor(this);
			if (window != null)
			{
				window.dispose();
			}
			else
			{
				System.exit(0);
			}
		});
		runActions.add(runButton);
		runActions.add(restartButton);
		runActions.add(exitButton);
		actions.add(runActions);
		add(actions, BorderLayout.SOUTH);
		algorithm.addPropertyChangeListener("running", event -> updateActionButtons());
		algorithm.addPropertyChangeListener("inputFile", event ->
		{
			updateInputFileLabel();
			updateActionButtons();
		});
		algorithm.addPropertyChangeListener("points", event -> updateActionButtons());

		ChangeListener listener = event ->
		{
			updateValueLabels();
			if (!populationSlider.getValueIsAdjusting()
					&& !generationsSlider.getValueIsAdjusting()
					&& !selectionSlider.getValueIsAdjusting()
					&& !mutationSlider.getValueIsAdjusting())
			{
				applyConfiguration();
			}
		};
		populationSlider.addChangeListener(listener);
		generationsSlider.addChangeListener(listener);
		selectionSlider.addChangeListener(listener);
		mutationSlider.addChangeListener(listener);
		updateTextColors(DARK_THEME_TEXT, DARK_THEME_MUTED_TEXT);
		updateValueLabels();
		updateActionButtons();
	}

	public void switchTheme()
	{
		darkTheme = !darkTheme;
		setBackground(darkTheme ? DARK_THEME : LIGHT_THEME);
		updateTextColors(
				darkTheme ? DARK_THEME_TEXT : LIGHT_THEME_TEXT,
				darkTheme ? DARK_THEME_MUTED_TEXT : LIGHT_THEME_MUTED_TEXT);
	}

	private void updateActionButtons()
	{
		runButton.setText(algorithm.isRunning() ? PAUSE_BUTTON : START_BUTTON);
		runButton.setEnabled(algorithm.hasPoints() || algorithm.isRunning());
		restartButton.setEnabled(algorithm.hasPoints());
	}

	private void updateInputFileLabel()
	{
		String inputFile = algorithm.getInputFile();
		inputFileLabel.setText(inputFile == null
				? NO_FILE_SELECTED
				: FILE_LABEL_PREFIX + Path.of(inputFile).getFileName());
	}

	private void styleButton(JButton button, boolean primary)
	{
		button.setFont(button.getFont().deriveFont(Font.BOLD, 12f));
		button.setForeground(primary ? PRIMARY_BUTTON_TEXT : DARK_THEME_TEXT);
		button.setBackground(primary ? ACCENT : SECONDARY_BUTTON_BACKGROUND);
		button.setMargin(new Insets(8, 14, 8, 14));
		button.setFocusPainted(false);
	}

	private void updateTextColors(Color textColor, Color mutedTextColor)
	{
		updateLabelColors(this, textColor);
		for (JLabel label : mutedLabels)
		{
			label.setForeground(mutedTextColor);
		}
	}

	private void updateLabelColors(Component component, Color textColor)
	{
		if (component instanceof JLabel label)
		{
			label.setForeground(textColor);
		}
		if (component instanceof Container container)
		{
			for (Component child : container.getComponents())
			{
				updateLabelColors(child, textColor);
			}
		}
	}

	private JSlider createSlider(int minimum, int maximum, int value)
	{
		JSlider slider = new JSlider(SwingConstants.HORIZONTAL, minimum, maximum, value);
		slider.setOpaque(false);
		slider.setForeground(ACCENT);
		slider.setFocusable(false);
		return slider;
	}

	private JPanel createControl(String title, JSlider slider, JLabel valueLabel)
	{
		JPanel control = new JPanel(new BorderLayout(4, 2));
		control.setOpaque(false);
		JLabel titleLabel = new JLabel(title);
		mutedLabels.add(titleLabel);
		titleLabel.setFont(titleLabel.getFont().deriveFont(Font.PLAIN, 12f));
		valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, 12f));
		valueLabel.setHorizontalAlignment(SwingConstants.RIGHT);

		JPanel labels = new JPanel(new BorderLayout());
		labels.setOpaque(false);
		labels.add(titleLabel, BorderLayout.WEST);
		labels.add(valueLabel, BorderLayout.EAST);
		control.add(labels, BorderLayout.NORTH);
		control.add(slider, BorderLayout.CENTER);
		return control;
	}

	private void updateValueLabels()
	{
		populationValue.setText(populationSlider.getValue() + POPULATION_VALUE_SUFFIX);
		generationsValue.setText(Integer.toString(generationsSlider.getValue()));
		selectionValue.setText(String.format(PERCENTAGE_FORMAT, selectionSlider.getValue() / 10.0));
		mutationValue.setText(String.format(PERCENTAGE_FORMAT, mutationSlider.getValue() / 10.0));
	}

	private void applyConfiguration()
	{
		algorithm.updateConfiguration(populationSlider.getValue(), generationsSlider.getValue(),
				selectionSlider.getValue() / 1000.0, mutationSlider.getValue() / 1000.0);
	}
}
