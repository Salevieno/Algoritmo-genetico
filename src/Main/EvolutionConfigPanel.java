package Main;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeListener;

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

	public EvolutionConfigPanel(AlgGen algorithm)
	{
		this.algorithm = algorithm;
		setLayout(new BorderLayout(0, 8));
		setBackground(BACKGROUND);
		setPreferredSize(new Dimension(0, 160));
		setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(55, 70, 88)),
				BorderFactory.createEmptyBorder(10, 18, 12, 18)));

		JPanel header = new JPanel(new BorderLayout());
		header.setOpaque(false);
		JLabel heading = new JLabel("CONFIGURAÇÕES DA EVOLUÇÃO");
		heading.setForeground(FOREGROUND);
		heading.setFont(heading.getFont().deriveFont(Font.BOLD, 12f));
		header.add(heading, BorderLayout.WEST);
		JLabel hint = new JLabel("As alterações valem a partir da próxima geração");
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
		controls.add(createControl("Tamanho da população", populationSlider, populationValue));
		controls.add(createControl("Limite de gerações", generationsSlider, generationsValue));
		controls.add(createControl("Taxa de seleção", selectionSlider, selectionValue));
		controls.add(createControl("Chance de mutação", mutationSlider, mutationValue));
		add(controls, BorderLayout.CENTER);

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
		populationValue.setText(populationSlider.getValue() + " indivíduos");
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
