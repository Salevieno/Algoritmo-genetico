package Main;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeListener;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.JOptionPane;

public final class EvolutionConfigPanel extends JPanel
{
	private static final long serialVersionUID = 1L;
	private static final Color BACKGROUND = new Color(24, 32, 45);
	private static final Color FOREGROUND = new Color(235, 241, 248);
	private static final Color MUTED = new Color(155, 170, 188);
	private static final Color ACCENT = new Color(65, 190, 170);

	private final AlgGen algorithm;
	private final JSlider populationSlider;
	private final JSlider generationsSlider;
	private final JSlider selectionSlider;
	private final JSlider mutationSlider;
	private final JLabel populationValue = new JLabel();
	private final JLabel generationsValue = new JLabel();
	private final JLabel selectionValue = new JLabel();
	private final JLabel mutationValue = new JLabel();
	private final JButton runButton = new JButton("Iniciar");
	private final JButton restartButton = new JButton("Reiniciar");
	private final JLabel inputFileLabel = new JLabel();

	public EvolutionConfigPanel(AlgGen algorithm)
	{
		this.algorithm = algorithm;
		setLayout(new BorderLayout(0, 8));
		setBackground(BACKGROUND);
		setPreferredSize(new Dimension(0, 210));
		setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(55, 70, 88)),
				BorderFactory.createEmptyBorder(10, 18, 12, 18)));

		JPanel header = new JPanel(new BorderLayout());
		header.setOpaque(false);
		JLabel heading = new JLabel("CONFIGURA\u00C7\u00D5ES DA EVOLU\u00C7\u00C3O");
		heading.setForeground(FOREGROUND);
		heading.setFont(heading.getFont().deriveFont(Font.BOLD, 12f));
		header.add(heading, BorderLayout.WEST);
		JLabel hint = new JLabel("As altera\u00E7\u00F5es valem a partir da pr\u00F3xima gera\u00E7\u00E3o");
		hint.setForeground(MUTED);
		hint.setFont(hint.getFont().deriveFont(Font.PLAIN, 11f));
		header.add(hint, BorderLayout.EAST);
		add(header, BorderLayout.NORTH);

		int initialPopulation = algorithm.getTargetPopulationSize();
		int initialGenerations = AppConfig.maxGenerations();
		populationSlider = createSlider(Math.min(20, initialPopulation),
				Math.max(1000, initialPopulation), initialPopulation);
		generationsSlider = createSlider(Math.min(100, initialGenerations),
				Math.max(10000, initialGenerations), initialGenerations);
		selectionSlider = createSlider(1, 1000, (int)Math.round(AppConfig.selectionRate() * 1000));
		mutationSlider = createSlider(0, 1000, (int)Math.round(AppConfig.mutationChance() * 1000));

		JPanel controls = new JPanel(new GridLayout(2, 2, 18, 4));
		controls.setOpaque(false);
		controls.add(createControl("Tamanho da popula\u00E7\u00E3o", populationSlider, populationValue));
		controls.add(createControl("Limite de gera\u00E7\u00F5es", generationsSlider, generationsValue));
		controls.add(createControl("Taxa de sele\u00E7\u00E3o", selectionSlider, selectionValue));
		controls.add(createControl("Chance de muta\u00E7\u00E3o", mutationSlider, mutationValue));
		add(controls, BorderLayout.CENTER);

		JPanel actions = new JPanel(new GridLayout(2, 1, 0, 6));
		actions.setOpaque(false);
		JPanel fileActions = new JPanel(new BorderLayout(10, 0));
		fileActions.setOpaque(false);
		inputFileLabel.setForeground(MUTED);
		inputFileLabel.setFont(inputFileLabel.getFont().deriveFont(Font.PLAIN, 11f));
		updateInputFileLabel();
		JButton selectFileButton = new JButton("Selecionar arquivo");
		styleButton(selectFileButton, true);
		selectFileButton.addActionListener(event ->
		{
			JFileChooser chooser = new JFileChooser();
			chooser.setDialogTitle("Selecionar arquivo de pontos");
			chooser.setFileFilter(new FileNameExtensionFilter(
					"Arquivos de pontos (*.txt, *.csv)", "txt", "csv"));
			String inputFile = algorithm.getInputFile();
			if (inputFile != null)
			{
				java.nio.file.Path currentDirectory =
						java.nio.file.Path.of(inputFile).toAbsolutePath().normalize().getParent();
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
							"Arquivo de pontos invalido",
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
						"Selecione um arquivo com pelo menos 3 pontos antes de iniciar.",
						"A analise nao pode iniciar",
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
						"Selecione um arquivo com pelo menos 3 pontos antes de reiniciar.",
						"A analise nao pode reiniciar",
						JOptionPane.WARNING_MESSAGE);
			}
			updateActionButtons();
		});
		JButton exitButton = new JButton("Encerrar");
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
		updateValueLabels();
		updateActionButtons();
	}

	private void updateActionButtons()
	{
		runButton.setText(algorithm.isRunning() ? "Pausar" : "Iniciar");
		runButton.setEnabled(algorithm.hasPoints() || algorithm.isRunning());
		restartButton.setEnabled(algorithm.hasPoints());
	}

	private void updateInputFileLabel()
	{
		String inputFile = algorithm.getInputFile();
		inputFileLabel.setText(inputFile == null
				? "Nenhum arquivo selecionado"
				: "Arquivo: " + java.nio.file.Path.of(inputFile).getFileName());
	}

	private void styleButton(JButton button, boolean primary)
	{
		button.setFont(button.getFont().deriveFont(Font.BOLD, 12f));
		button.setForeground(primary ? new Color(245, 250, 252) : FOREGROUND);
		button.setBackground(primary ? ACCENT : new Color(48, 61, 78));
		button.setMargin(new Insets(8, 14, 8, 14));
		button.setFocusPainted(false);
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
		titleLabel.setForeground(MUTED);
		titleLabel.setFont(titleLabel.getFont().deriveFont(Font.PLAIN, 12f));
		valueLabel.setForeground(FOREGROUND);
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
		populationValue.setText(populationSlider.getValue() + " indiv\u00EDduos");
		generationsValue.setText(Integer.toString(generationsSlider.getValue()));
		selectionValue.setText(String.format("%.1f%%", selectionSlider.getValue() / 10.0));
		mutationValue.setText(String.format("%.1f%%", mutationSlider.getValue() / 10.0));
	}

	private void applyConfiguration()
	{
		algorithm.updateConfiguration(populationSlider.getValue(), generationsSlider.getValue(),
				selectionSlider.getValue() / 1000.0, mutationSlider.getValue() / 1000.0);
	}
}
