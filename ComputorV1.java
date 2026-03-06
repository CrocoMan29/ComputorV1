import java.util.*;
import java.util.regex.*;

public class ComputorV1 {

    public static void main(String[] args) {
        String input = "";
        if (args.length > 0) {
            input = args[0];
        } else {
            Scanner sc = new Scanner(System.in);
            if (sc.hasNextLine()) input = sc.nextLine();
            sc.close();
        }

        if (input.isEmpty()) return;

        try {
            solvePolynomial(input);
        } catch (Exception e) {
            System.err.println("Error: Invalid equation format.");
        }
    }

    private static void solvePolynomial(String input) {
        String[] sides = input.split("=");
        if (sides.length != 2) throw new IllegalArgumentException();

        Map<Integer, Double> left = parseTerms(sides[0]);
        Map<Integer, Double> right = parseTerms(sides[1]);

        Map<Integer, Double> reduced = new TreeMap<>();
        Set<Integer> degrees = new HashSet<>(left.keySet());
        degrees.addAll(right.keySet());

        for (int d : degrees) {
            double coeff = left.getOrDefault(d, 0.0) - right.getOrDefault(d, 0.0);
            reduced.put(d, coeff);
        }

        printReducedForm(reduced);

        int maxDegree = 0;
        for (Map.Entry<Integer, Double> e : reduced.entrySet()) {
            if (Math.abs(e.getValue()) > 1e-9) maxDegree = Math.max(maxDegree, e.getKey());
        }
        System.out.println("Polynomial degree: " + maxDegree);

        if (maxDegree > 2) {
            System.out.println("The polynomial degree is strictly greater than 2, I can't solve.");
        } else if (maxDegree == 2) {
            solveQuadratic(reduced.getOrDefault(2, 0.0), reduced.getOrDefault(1, 0.0), reduced.getOrDefault(0, 0.0));
        } else if (maxDegree == 1) {
            System.out.println("The solution is:\n" + toFraction(-reduced.getOrDefault(0, 0.0) / reduced.get(1)));
        } else {
            if (Math.abs(reduced.getOrDefault(0, 0.0)) < 1e-9) System.out.println("Each real number is a solution.");
            else System.out.println("No solution.");
        }
    }

    private static Map<Integer, Double> parseTerms(String side) {
        Map<Integer, Double> map = new HashMap<>();
        Pattern p = Pattern.compile("([+-]?\\s*\\d+\\.?\\d*)\\s*\\*\\s*X\\^(\\d+)");
        Matcher m = p.matcher(side);
        while (m.find()) {
            double coeff = Double.parseDouble(m.group(1).replaceAll("\\s+", ""));
            int exp = Integer.parseInt(m.group(2));
            map.put(exp, map.getOrDefault(exp, 0.0) + coeff);
        }
        return map;
    }

    private static void printReducedForm(Map<Integer, Double> reduced) {
        StringBuilder sb = new StringBuilder("Reduced form: ");
        boolean first = true;
        for (Map.Entry<Integer, Double> entry : reduced.entrySet()) {
            double val = entry.getValue();
            if (val == 0 && entry.getKey() != 0) continue;
            if (!first && val >= 0) sb.append("+ ");
            else if (val < 0) { sb.append("- "); val = Math.abs(val); }
            sb.append(val % 1 == 0 ? (long)val : val).append(" * X^").append(entry.getKey()).append(" ");
            first = false;
        }
        sb.append("= 0");
        System.out.println(sb.toString());
    }

    private static long gcd(long a, long b) {
        return b == 0 ? a : gcd(b, a % b);
    }

    private static String toFraction(double value) {
        if (Math.abs(value) < 1e-9) return "0";
        if (value % 1 == 0) return String.valueOf((long) value);
        
        long precision = 1000000;
        long num = Math.round(value * precision);
        long den = precision;
        long common = gcd(Math.abs(num), den);
        
        num /= common;
        den /= common;
        
        return (den == 1) ? String.valueOf(num) : num + "/" + den;
    }

    private static void solveQuadratic(double a, double b, double c) {
        double delta = (b * b) - (4 * a * c);
        if (delta > 0) {
            System.out.println("Discriminant is strictly positive, the two solutions are:");
            System.out.println(toFraction((-b + Math.sqrt(delta)) / (2 * a)));
            System.out.println(toFraction((-b - Math.sqrt(delta)) / (2 * a)));
        } else if (delta == 0) {
            System.out.println("The solution is:\n" + toFraction(-b / (2 * a)));
        } else {
            System.out.println("Discriminant is strictly negative, the two complex solutions are:");
            String real = toFraction(-b / (2 * a));
            
            // For complex part: sqrt(|delta|) / 2a
            double imagVal = Math.sqrt(-delta) / (2 * a);
            long precision = 1000000;
            long num = Math.round(imagVal * precision);
            long den = precision;
            long common = gcd(Math.abs(num), den);
            
            String imagStr = (num / common) + "i/" + (den / common);
            System.out.println(real + " + " + imagStr);
            System.out.println(real + " - " + imagStr);
        }
    }
}