package filter;

import model.LogEntry;
import java.time.LocalDate;

public class DateRangeFilter{
    private final LocalDate from;
    private final LocalDate to;
    public DateRangeFilter(LocalDate from, LocalDate to){
        this.from = from;
        this.to = to;
    }
    public boolean matches(LogEntry e){
        if(e == null || e.getTimestamp() == null){
            return false;
        }
        LocalDate d = e.getTimestamp().toLocalDate();
        if(from != null && d.isBefore(from)){
            return false;
        }
        if(to != null && d.isAfter(to)){
            return false;
        }
        return true;
    }
}
