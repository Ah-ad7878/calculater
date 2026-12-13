package pk.org.cas.calculater;

public class UnitCalculation {

    public double convertArea(String fromUnit, String toUnit, double value) {
        double meters;
        switch (fromUnit) {
            case "Acres(ac)":
                meters = value * 4046.86;
                break;
            case "Square Foot":
                meters = value * 0.092903;
                break;
            case "Square Inch":
                meters = value * 0.00064516;
                break;
            case "Square Meter":
                meters = value;
                break;
            default:
                return 0;
        }

        switch (toUnit) {
            case "Acres(ac)":
                return meters / 4046.86;
            case "Square Foot":
                return meters / 0.092903;
            case "Square Inch":
                return meters / 0.00064516;
            case "Square Meter":
                return meters;
            default:
                return 0;
        }
    }

    public double convertLength(String fromUnit, String toUnit, double value) {
        double meters;
        switch (fromUnit) {
            case "Millimeter":
                meters = value / 1000.0;
                break;
            case "Centimeter":
                meters = value / 100.0;
                break;
            case "Kilometer":
                meters = value * 1000.0;
                break;
            case "Meter":
                meters = value;
                break;
            default:
                return 0;
        }

        switch (toUnit) {
            case "Millimeter":
                return meters * 1000.0;
            case "Centimeter":
                return meters * 100.0;
            case "Kilometer":
                return meters / 1000.0;
            case "Meter":
                return meters;
            default:
                return 0;
        }
    }

    public double convertTemperature(String fromUnit, String toUnit, double value) {
        double celsius;
        switch (fromUnit) {
            case "Fahrenheit":
                celsius = (value - 32) * 5 / 9;
                break;
            case "Kelvin":
                celsius = value - 273.15;
                break;
            case "Celsius":
                celsius = value;
                break;
            default:
                return 0;
        }

        switch (toUnit) {
            case "Fahrenheit":
                return (celsius * 9 / 5) + 32;
            case "Kelvin":
                return celsius + 273.15;
            case "Celsius":
                return celsius;
            default:
                return 0;
        }
    }

    public double convertData(String fromUnit, String toUnit, double value) {
        double bytes;
        switch (fromUnit) {
            case "Byte":
                bytes = value;
                break;
            case "Kilobyte":
                bytes = value * 1024;
                break;
            case "Megabyte":
                bytes = value * 1024 * 1024;
                break;
            case "Gigabyte":
                bytes = value * 1024 * 1024 * 1024;
                break;
            case "Terabyte":
                bytes = value * 1024d * 1024 * 1024 * 1024;
                break;
            default:
                return 0;
        }

        switch (toUnit) {
            case "Byte":
                return bytes;
            case "Kilobyte":
                return bytes / 1024;
            case "Megabyte":
                return bytes / (1024 * 1024);
            case "Gigabyte":
                return bytes / (1024 * 1024 * 1024);
            case "Terabyte":
                return bytes / (1024d * 1024 * 1024 * 1024);
            default:
                return 0;
        }
    }

    public double taxCalculate(String fromUnit, String toUnit, double value) {
        double decimal;
        if (fromUnit.equals("Percentage")) {
            decimal = value / 100.0;
        } else {
            decimal = value;
        }

        if (toUnit.equals("Percentage")) {
            return decimal * 100.0;
        } else {
            return decimal;
        }
    }

    public double massCalculate(String fromUnit, String toUnit, double value) {
        double grams;
        switch (fromUnit) {
            case "Milligram":
                grams = value / 1000.0;
                break;
            case "Gram":
                grams = value;
                break;
            case "Kilogram":
                grams = value * 1000.0;
                break;
            default:
                return 0;
        }

        switch (toUnit) {
            case "Milligram":
                return grams * 1000.0;
            case "Gram":
                return grams;
            case "Kilogram":
                return grams / 1000.0;
            default:
                return 0;
        }
    }

    public double convertSpeed(String fromUnit, String toUnit, double value) {
        double mps;
        switch (fromUnit) {
            case "Meter/second":
                mps = value;
                break;
            case "Kilometer/hour":
                mps = value / 3.6;
                break;
            case "Miles/hour":
                mps = value / 2.23694;
                break;
            case "Knot":
                mps = value / 1.94384;
                break;
            default:
                return 0;
        }

        switch (toUnit) {
            case "Meter/second":
                return mps;
            case "Kilometer/hour":
                return mps * 3.6;
            case "Miles/hour":
                return mps * 2.23694;
            case "Knot":
                return mps * 1.94384;
            default:
                return 0;
        }
    }

    public double convertTime(String fromUnit, String toUnit, double value) {
        double seconds;
        switch (fromUnit) {
            case "Second":
                seconds = value;
                break;
            case "Minute":
                seconds = value * 60.0;
                break;
            case "Hour":
                seconds = value * 3600.0;
                break;
            case "Day":
                seconds = value * 86400.0;
                break;
            case "Week":
                seconds = value * 604800.0;
                break;
            default:
                return 0;
        }

        switch (toUnit) {
            case "Second":
                return seconds;
            case "Minute":
                return seconds / 60.0;
            case "Hour":
                return seconds / 3600.0;
            case "Day":
                return seconds / 86400.0;
            case "Week":
                return seconds / 604800.0;
            default:
                return 0;
        }
    }

    public double convertVolume(String fromUnit, String toUnit, double value) {
        double liters;
        switch (fromUnit) {
            case "Milliliter":
                liters = value / 1000.0;
                break;
            case "Liter":
                liters = value;
                break;
            case "Cubic Meter":
                liters = value * 1000.0;
                break;
            case "Gallon":
                liters = value / 0.264172;
                break;
            default:
                return 0;
        }

        switch (toUnit) {
            case "Milliliter":
                return liters * 1000.0;
            case "Liter":
                return liters;
            case "Cubic Meter":
                return liters / 1000.0;
            case "Gallon":
                return liters * 0.264172;
            default:
                return 0;
        }
    }

    public double convertPressure(String fromUnit, String toUnit, double value) {
        double pascals;
        switch (fromUnit) {
            case "Pascal":
                pascals = value;
                break;
            case "Bar":
                pascals = value * 100000.0;
                break;
            case "PSI":
                pascals = value * 6894.76;
                break;
            case "Atmosphere":
                pascals = value * 101325.0;
                break;
            default:
                return 0;
        }

        switch (toUnit) {
            case "Pascal":
                return pascals;
            case "Bar":
                return pascals / 100000.0;
            case "PSI":
                return pascals / 6894.76;
            case "Atmosphere":
                return pascals / 101325.0;
            default:
                return 0;
        }
    }

    public double convertEnergy(String fromUnit, String toUnit, double value) {
        double joules;
        switch (fromUnit) {
            case "Joule":
                joules = value;
                break;
            case "Kilojoule":
                joules = value * 1000.0;
                break;
            case "Calorie":
                joules = value * 4.184;
                break;
            case "Kilocalorie":
                joules = value * 4184.0;
                break;
            default:
                return 0;
        }

        switch (toUnit) {
            case "Joule":
                return joules;
            case "Kilojoule":
                return joules / 1000.0;
            case "Calorie":
                return joules / 4.184;
            case "Kilocalorie":
                return joules / 4184.0;
            default:
                return 0;
        }
    }
}
