import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.FileReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Main {

    record Point(long x, BigInteger y) {}

    public static void main(String[] args) {

        String jsonFilePath = "testcase2.json";

        System.out.println("Running test case: " + jsonFilePath);

        try {
            Gson gson = new Gson();
            Type type = new TypeToken<Map<String, Object>>(){}.getType();
            Map<String, Object> jsonMap;

            try (Reader reader = new FileReader(jsonFilePath)) {
                jsonMap = gson.fromJson(reader, type);
            }

            List<Point> points = decodePoints(jsonMap);
            BigInteger c = findConstantTerm(points);

            System.out.println("---");
            System.out.println("FINAL RESULT (Constant 'c'): " + c);
            System.out.println("---");

        } catch (Exception e) {
            System.out.println("An error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private static List<Point> decodePoints(Map<String, Object> jsonMap) {
        Map<String, Double> keysMap = (Map<String, Double>) jsonMap.get("keys");
        int k = keysMap.get("k").intValue();
        System.out.println("Found k = " + k + ". Decoding first " + k + " points...");

        List<Point> points = new ArrayList<>();

        for (int i = 1; i <= k; i++) {
            String xKey = String.valueOf(i);
            Map<String, String> rootData = (Map<String, String>) jsonMap.get(xKey);

            long x = Long.parseLong(xKey);
            int base = Integer.parseInt(rootData.get("base"));
            String valueStr = rootData.get("value");

            BigInteger y = new BigInteger(valueStr, base);

            points.add(new Point(x, y));
            System.out.println("  Decoded Point (x=" + x + ", y=" + y.toString().substring(0, Math.min(20, y.toString().length())) + "...)");
        }
        return points;
    }

    private static BigInteger findConstantTerm(List<Point> points) {
        System.out.println("Solving for 'c' using Lagrange Interpolation P(0)...");

        int k = points.size();
        BigDecimal c = BigDecimal.ZERO;
        MathContext mc = new MathContext(100);

        for (int j = 0; j < k; j++) {
            Point p_j = points.get(j);
            BigDecimal y_j = new BigDecimal(p_j.y());
            BigDecimal x_j = BigDecimal.valueOf(p_j.x());

            BigDecimal lagrangeBasis = BigDecimal.ONE;

            for (int i = 0; i < k; i++) {
                if (i == j) {
                    continue;
                }
                Point p_i = points.get(i);
                BigDecimal x_i = BigDecimal.valueOf(p_i.x());

                BigDecimal numerator = x_i.negate();
                BigDecimal denominator = x_j.subtract(x_i);

                lagrangeBasis = lagrangeBasis.multiply(numerator.divide(denominator, mc));
            }

            c = c.add(y_j.multiply(lagrangeBasis));
        }

        return c.setScale(0, BigDecimal.ROUND_HALF_UP).toBigInteger();
    }
}