package dev.wamens.client;

import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;
import java.util.function.Function;

public final class HeliumSliderWidget extends SliderWidget {
    private final String label;
    private final double min;
    private final double max;
    private final Consumer<Double> onChange;
    private final Function<Double, String> formatter;

    public HeliumSliderWidget(int x, int y, int width, String label, double min, double max, double currentValue, Consumer<Double> onChange, Function<Double, String> formatter) {
        super(x, y, width, 20, Text.literal(label), normalize(currentValue, min, max));
        this.label = label;
        this.min = min;
        this.max = max;
        this.onChange = onChange;
        this.formatter = formatter;
        updateMessage();
    }

    @Override
    protected void updateMessage() {
        this.setMessage(Text.literal(this.label + ": " + this.formatter.apply(getActualValue())));
    }

    @Override
    protected void applyValue() {
        this.onChange.accept(getActualValue());
    }

    private double getActualValue() {
        return this.min + (this.max - this.min) * this.value;
    }

    private static double normalize(double currentValue, double min, double max) {
        if (max <= min) {
            return 0.0D;
        }

        return Math.max(0.0D, Math.min(1.0D, (currentValue - min) / (max - min)));
    }
}
