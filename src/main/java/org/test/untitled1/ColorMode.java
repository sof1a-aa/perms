package org.test.untitled1;

public enum ColorMode {
    Default,
    Plain,
    Gradient;


    @Override
    public String toString() {
        return switch (this) {
            case Plain -> "PLAIN";
            case Gradient -> "GRADIENT";
            default -> "DEFAULT";
        };
    }

    public static ColorMode fromString(String mode) {
        return switch (mode.toLowerCase()) {
            case "plain" -> Plain;
            case "gradient" -> Gradient;
            default -> Default;
        };
    }
}