package calculator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PercentileCalculator{
    public static double percentileInt(List<Integer> values, double p) {
        if(values == null || values.isEmpty()){
            return Double.NaN;
        }
        List<Integer> copy = new ArrayList<>(values);
        Collections.sort(copy);
        double pos = (p / 100.0) * (copy.size() - 1);
        int idx = (int) Math.floor(pos);
        if(idx >= copy.size() - 1){
            return copy.get(copy.size() - 1);
        }
        double lower = copy.get(idx);
        double upper = copy.get(idx + 1);
        double result = lower + (pos - idx) * (upper - lower);
        return result;
    }
}
