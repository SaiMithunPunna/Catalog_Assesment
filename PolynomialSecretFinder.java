// import org.json.JSONObject;
// import org.json.JSONTokener;

// import java.io.FileReader;
// import java.util.*;

// public class PolynomialSecretFinder {

//     public static void main(String[] args) throws Exception {
//         JSONObject json = new JSONObject(new JSONTokener(new FileReader("input.json")));

//         JSONObject keys = json.getJSONObject("keys");
//         int n = keys.getInt("n");
//         int k = keys.getInt("k");

//         List<Integer> xList = new ArrayList<>();
//         List<Long> yList = new ArrayList<>();

//         for (String key : json.keySet()) {
//             if (key.equals("keys")) continue;
//             int x = Integer.parseInt(key);
//             JSONObject obj = json.getJSONObject(key);
//             int base = Integer.parseInt(obj.getString("base"));
//             String value = obj.getString("value");

//             long y = Long.parseLong(value, base);
//             xList.add(x);
//             yList.add(y);
//         }

//         int[] xPoints = new int[k];
//         long[] yPoints = new long[k];

//         for (int i = 0; i < k; i++) {
//             xPoints[i] = xList.get(i);
//             yPoints[i] = yList.get(i);
//         }

//         long secretC = lagrangeInterpolation(xPoints, yPoints, 0);
//         System.out.println("Secret C (constant term): " + secretC);
//     }

//     private static long lagrangeInterpolation(int[] x, long[] y, int xVal) {
//         double result = 0.0;
//         int k = x.length;

//         for (int i = 0; i < k; i++) {
//             double term = y[i];
//             for (int j = 0; j < k; j++) {
//                 if (i != j) {
//                     term *= (double)(xVal - x[j]) / (x[i] - x[j]);
//                 }
//             }
//             result += term;
//         }
//         return Math.round(result);
//     }
// }










import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.FileReader;
import java.math.BigInteger;
import java.util.*;

public class PolynomialSecretFinder {

    public static void main(String[] args) throws Exception {
        // Load JSON
        JSONObject json = new JSONObject(new JSONTokener(new FileReader("input2.json")));
        JSONObject keys = json.getJSONObject("keys");
        int k = keys.getInt("k");

        // Decode (x, y) pairs
        List<BigInteger> xList = new ArrayList<>();
        List<BigInteger> yList = new ArrayList<>();

        for (String key : json.keySet()) {
            if (key.equals("keys")) continue;
            BigInteger x = new BigInteger(key);
            JSONObject obj = json.getJSONObject(key);
            int base = Integer.parseInt(obj.getString("base"));
            String value = obj.getString("value");

            BigInteger y = new BigInteger(value, base);
            xList.add(x);
            yList.add(y);
        }

        // Take first k points
        BigInteger[] x = new BigInteger[k];
        BigInteger[] y = new BigInteger[k];
        for (int i = 0; i < k; i++) {
            x[i] = xList.get(i);
            y[i] = yList.get(i);
        }

        // Perform exact Lagrange Interpolation at x = 0
        BigInteger secretC = lagrangeAtZero(x, y);
        System.out.println("Secret C (constant term): " + secretC.toString());

        
    }

    // Lagrange interpolation to evaluate P(0) exactly using rational arithmetic
    private static BigInteger lagrangeAtZero(BigInteger[] x, BigInteger[] y) {
        BigInteger numeratorSum = BigInteger.ZERO;
        BigInteger denominatorProduct = BigInteger.ONE;

        int k = x.length;

        for (int i = 0; i < k; i++) {
            BigInteger numerator = y[i];
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (i != j) {
                    numerator = numerator.multiply(x[j].negate()); // (0 - xj)
                    denominator = denominator.multiply(x[i].subtract(x[j]));
                }
            }

            // Lagrange term: y_i * Π(0 - x_j)/(x_i - x_j)
            BigInteger termNumerator = numerator;
            BigInteger termDenominator = denominator;

            // Bring to common denominator
            BigInteger multiplier = denominatorProduct.divide(gcd(denominatorProduct, termDenominator));
            numeratorSum = numeratorSum.multiply(termDenominator.divide(gcd(termDenominator, denominatorProduct)))
                    .add(termNumerator.multiply(multiplier));
            denominatorProduct = denominatorProduct.multiply(termDenominator.divide(gcd(denominatorProduct, termDenominator)));
        }

        return numeratorSum.divide(denominatorProduct); // result is an integer
    }

    private static BigInteger gcd(BigInteger a, BigInteger b) {
        return a.gcd(b);
    }
}
