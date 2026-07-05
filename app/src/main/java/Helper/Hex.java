package Helper;

public class Hex {
    private static final String[] hexArray = {
        "0", "1", "2", "3", "4", "5", "6", "7",
        "8", "9", "A", "B", "C", "D", "E", "F"
    };

    /**
     * 将 0-255 的整数值转换为两位大写十六进制字符串
     */
    public static String ByteToHex(int value) {
        if (value < 0) {
            value += 256;
        }
        return hexArray[value / 16] + hexArray[value % 16];
    }
}
