package ci553.happyshop.utility;




public final class InputValidator {
    private InputValidator() {
    }

    public static boolean isProductId(String value) {
        return value != null && value.matches("\\d{4}");
    }

    public static boolean isPositiveInteger(String value) {
        if (value == null || !value.matches("\\d+")) {
            return false;
        }
        try {
            return Integer.parseInt(value) > 0;
        } catch (NumberFormatException exception) {
            return false;
        }
    }

    public static boolean isNonNegativeInteger(String value) {
        if (value == null || !value.matches("\\d+")) {
            return false;
        }
        try {
            return Integer.parseInt(value) >= 0;
        } catch (NumberFormatException exception) {
            return false;
        }
    }

    public static boolean isPositivePrice(String value) {
        if (value == null || !value.matches("\\d+(\\.\\d{1,2})?")) {
            return false;
        }
        try {
            return Double.parseDouble(value) > 0;
        } catch (NumberFormatException exception) {
            return false;
        }
    }
}
