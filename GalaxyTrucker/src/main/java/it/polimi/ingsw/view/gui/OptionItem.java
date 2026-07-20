package it.polimi.ingsw.view.gui;

public class OptionItem {
    private final String label;
    private final int value;

    /**
     * Constructs a new `OptionItem` with the specified label and value.
     *
     * @param label label that will be displayed to the user.
     * @param value value associated with this option, used internally for logic.
     */
    public OptionItem(String label, int value) {
        this.label = label;
        this.value = value;
    }

    public String getLabel() {
        return label;
    }

    public int getValue() {
        return value;
    }

    @Override
    public String toString() {
        return label;
    }
}
