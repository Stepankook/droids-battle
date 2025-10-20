package ua.lpnu.droids.util;

public class Ansi {
    public static final String RESET = "\u001B[0m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = " \u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String CYAN = "\u001B[36m";
    public static final String BOLD = "\u001B[1m";

    private Ansi(){}

    public static String bar(int value, int max, int width){
        if(max<=0)return "";
        value = Math.max(0, Math.min(value, max));
        int filled = (int) Math.round((value * 1.0 / max)*width);
        StringBuilder sb = new StringBuilder();
        sb.append(RED);
        for (int i = 0 ; i < width; i++){
            sb.append(i < filled ? '_' : ' ');

        }
        sb.append(RESET);
        return sb.toString();
    }

}
