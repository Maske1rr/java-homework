package model;

import java.time.LocalDate;
import java.util.*;

public class Statistics{
    private int totalRequests = 0;
    private long sumBytes = 0;
    private int maxBytes = 0;
    private final List<Integer> allBytes = new ArrayList<>();
    private final Map<Integer, Integer> statusCounts = new HashMap<>();
    private final Map<String, Integer> resourceCounts = new HashMap<>();
    private final Map<LocalDate, Integer> requestsByDate = new HashMap<>();

    public synchronized void add(int bytes, int status, String resource, LocalDate date){
        totalRequests++;
        sumBytes += bytes;
        allBytes.add(bytes);
        if(bytes > maxBytes){
            maxBytes = bytes;
        }
        statusCounts.put(status, statusCounts.getOrDefault(status, 0) + 1);
        resourceCounts.put(resource, resourceCounts.getOrDefault(resource, 0) + 1);
        requestsByDate.put(date, requestsByDate.getOrDefault(date, 0) + 1);
    }
    public int getTotalRequests(){
        return totalRequests;
    }
    public double getAverageBytes(){
        if (totalRequests == 0){
            return 0.0;
        }
        double avg = (sumBytes / (double) totalRequests);
        double rounded = Math.round(avg * 100.0) / 100.0;
        return rounded;
    }
    public int getMaxBytes(){
        return maxBytes;
    }
    public List<Integer> getAllBytes(){
        return Collections.unmodifiableList(allBytes);
    }
    public Map<Integer, Integer> getStatusCounts(){
        return Collections.unmodifiableMap(statusCounts);
    }
    public List<Map.Entry<String, Integer>> getTopResources(int n){
        List<Map.Entry<String, Integer>> list = new ArrayList<>(resourceCounts.entrySet());
        list.sort(new java.util.Comparator<Map.Entry<String, Integer>>(){
            @Override
            public int compare(Map.Entry<String, Integer> a, Map.Entry<String, Integer> b){
                return b.getValue().compareTo(a.getValue());
            }
        });
        int end = Math.min(n, list.size());
        List<Map.Entry<String, Integer>> sub = list.subList(0, end);
        return sub;
    }
    public Map<LocalDate,Integer> getRequestsByDate(){
        return Collections.unmodifiableMap(requestsByDate);
    }
}
