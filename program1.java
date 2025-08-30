import java.math.BigInteger;
import java.util.*;

public class program1 {

    public static void main(String[] args) {
        String jsonInput = "";
        try {
            java.nio.file.Path path = java.nio.file.Paths.get("input.json");
            jsonInput = java.nio.file.Files.readString(path);
        } catch (Exception e) {
            System.err.println("Error reading input.json: " + e.getMessage());
            return;
        }

        org.json.JSONObject obj = new org.json.JSONObject(jsonInput);
        org.json.JSONObject keys = obj.getJSONObject("keys");
        int n = keys.getInt("n");
        int k = keys.getInt("k");

        List<BigInteger> roots = new ArrayList<>();
        Map<Integer, BigInteger> rootMap = new HashMap<>();
        int idx = 1;
        for (String key : obj.keySet()) {
            if (key.equals("keys"))
                continue;
            org.json.JSONObject rootObj = obj.getJSONObject(key);
            int base = Integer.parseInt(rootObj.getString("base"));
            String value = rootObj.getString("value");
            BigInteger root = new BigInteger(value, base);
            roots.add(root);
            rootMap.put(idx, root);
            idx++;
        }

        int wrongIndex = -1;
        List<BigInteger> goodRoots = null;
        BigInteger[] coeffs = null;
        for (int i = 0; i < roots.size(); i++) {
            List<BigInteger> candidate = new ArrayList<>(roots);
            candidate.remove(i);
            if (candidate.size() == k) {
                coeffs = computePolynomial(candidate);
                if (coeffs != null) {
                    wrongIndex = i + 1;
                    goodRoots = candidate;
                    break;
                }
            }
        }
        if (wrongIndex != -1 && coeffs != null) {
            printPolynomial(coeffs);
        } else {
            if (roots.size() >= k) {
                List<BigInteger> firstKRoots = roots.subList(0, k);
                BigInteger[] coeffs2 = computePolynomial(firstKRoots);
                if (coeffs2 != null) {
                    printPolynomial(coeffs2);
                }
            }
        }
    }

    private static void printPolynomial(BigInteger[] coeffs) {
        int degree = coeffs.length - 1;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < coeffs.length; i++) {
            BigInteger c = coeffs[i];
            int pow = degree - i;
            if (c.equals(BigInteger.ZERO))
                continue;
            if (sb.length() > 0 && c.compareTo(BigInteger.ZERO) > 0)
                sb.append(" + ");
            if (c.compareTo(BigInteger.ZERO) < 0)
                sb.append(" - ");
            if (c.abs().equals(BigInteger.ONE) && pow != 0) {
                // Only show sign for 1/-1 if not constant term
                if (pow == 0)
                    sb.append(c.abs());
            } else {
                sb.append(c.abs());
            }
            if (pow > 0) {
                sb.append("x");
                if (pow > 1)
                    sb.append("^" + pow);
            }
        }
        System.out.println(sb.toString());
    }

    // Function to compute polynomial coefficients from roots
    private static BigInteger[] computePolynomial(List<BigInteger> roots) {
        int k = roots.size();
        BigInteger[] coeff = new BigInteger[k + 1];
        Arrays.fill(coeff, BigInteger.ZERO);
        coeff[0] = BigInteger.ONE;

        try {
            for (BigInteger r : roots) {
                BigInteger[] newCoeff = new BigInteger[coeff.length];
                Arrays.fill(newCoeff, BigInteger.ZERO);
                for (int j = 0; j < coeff.length - 1; j++) {
                    // newCoeff[j] = coeff[j] * (-r) + coeff[j+1]
                    newCoeff[j] = newCoeff[j].add(coeff[j]);
                    newCoeff[j + 1] = newCoeff[j + 1].add(coeff[j].negate().multiply(r));
                }
                coeff = newCoeff;
            }
        } catch (Exception e) {
            return null;
        }
        return coeff;
    }
}
