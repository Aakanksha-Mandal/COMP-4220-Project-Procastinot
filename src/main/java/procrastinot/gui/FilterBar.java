package procrastinot.gui;

import java.awt.Component;
import java.awt.FlowLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import procrastinot.logic.SortOption;

/**
 * The row above the table: a sort control with the three options and a "Due this week" toggle.
 * It only stores the choice in the presenter and tells the window to reload. The sorting and the
 * filtering are done by PlannerService.
 */
public class FilterBar extends JPanel {
    private final JComboBox<SortOption> sortBox = new JComboBox<>(SortOption.values());
    private final JCheckBox weekBox = new JCheckBox("Due this week");

    public FilterBar(PlannerPresenter presenter, Runnable onChange) {
        super(new FlowLayout(FlowLayout.LEFT, 8, 0));
        setOpaque(false);
        sortBox.setRenderer(new SortRenderer());
        sortBox.setSelectedItem(presenter.getSortOption());
        weekBox.setSelected(presenter.isDueThisWeekOnly());
        weekBox.setToolTipText("Show only work due in the next 7 days, plus anything overdue");

        sortBox.addActionListener(e -> {
            presenter.setSortOption((SortOption) sortBox.getSelectedItem());
            onChange.run();
        });
        weekBox.addActionListener(e -> {
            presenter.setDueThisWeekOnly(weekBox.isSelected());
            onChange.run();
        });

        JLabel sortLabel = new JLabel("Sort by");
        sortLabel.setForeground(Theme.TEXT_MUTED);
        weekBox.setOpaque(false);
        add(sortLabel);
        add(sortBox);
        add(weekBox);
    }

    private static class SortRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected,
                                                      boolean focus) {
            Object text = value instanceof SortOption ? PlannerPresenter.sortLabel((SortOption) value) : value;
            return super.getListCellRendererComponent(list, text, index, selected, focus);
        }
    }
}
