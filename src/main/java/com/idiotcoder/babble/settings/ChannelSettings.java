package com.idiotcoder.babble.settings;

import java.awt.Color;

public class ChannelSettings {
    private boolean enabled = true;
    private int colorRGB = Color.ORANGE.getRGB();

    public ChannelSettings() {}

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getColorRGB() {
        return colorRGB;
    }

    public void setColorRGB(int colorRGB) {
        this.colorRGB = colorRGB;
    }

    public Color getColor() {
        return new Color(colorRGB);
    }

    public void setColor(Color color) {
        this.colorRGB = color.getRGB();
    }
}
