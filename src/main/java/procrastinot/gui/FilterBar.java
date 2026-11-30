package procrastinot.gui;

import java.awt.FlowLayout;
import java.util.Arrays;
import javax.swing.JPanel;
import procrastinot.logic.SortOption;

/**
 * The row above the table: a sort control with the three options and a "Due this week" switch.
 * It only stores the choice in the presenter and tells the window to reload. The sorting and the
 * filtering are done by PlannerService.
 */
public class FilterBar extends JPanel {
    private final DropdownField<SortOption> sortBox =
            new DropdownField<>(PlannerPresenter::sortLabel, null);
    private final ToggleSwitch weekSwitch = new ToggleSwitch("Due this week");

    public FilterBar(PlannerPresenter presenter, Runnable onChange) {
        super(new FlowLayout(FlowLayout.LEFT, 16, 0));
        setOpaque(false);
        sortBox.setItems(Arrays.asList(SortOption.values()));
        sortBox.setPrefix("Sort by");
        sortBox.setSelectedItem(presenter.getSortOption());
        weekSwitch.setSelected(presenter.isDueThisWeekOnly());
        weekSwitch.setToolTip("Show only work due in the next 7 days, plus anything overdue");

        sortBox.addActionListener(e -> {
            presenter.setSortOption(sortBox.getSelectedItem());
            onChange.run();
        });
        weekSwitch.addActionListener(e -> {
            presenter.setDueThisWeekOnly(weekSwitch.isSelected());
            onChange.run();
        });
        add(sortBox);
        add(weekSwitch);
    }
}
