package parser;

import model.LogEntry;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NginxLogParser{
    private static final Pattern PATTERN = Pattern.compile("^(\\S+) - \\S+ \\[(.*?)\\] \"(.*?)\" (\\d{3}) (\\d+|-).*$");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss Z");

    public LogEntry parse(String line){
        if(line == null){
            return null;
        }
        Matcher m = PATTERN.matcher(line);
        if(!m.matches()){
            return null;
        }
        try{
            String ip = m.group(1);
            String time = m.group(2);
            String request = m.group(3);
            int status = Integer.parseInt(m.group(4));
            String bytesStr = m.group(5);
            int bytes = bytesStr.equals("-") ? 0 : Integer.parseInt(bytesStr);
            ZonedDateTime ts;
            try{
                ts = ZonedDateTime.parse(time.replaceFirst(" ", " "), TIME_FMT);
            }
            catch(DateTimeParseException ex){
                ts = ZonedDateTime.parse(time + " +0000", TIME_FMT);
            }
            String method = null, resource = null;
            if(request != null){
                String[] parts = request.split(" ");
                if(parts.length >= 2){
                    method = parts[0];
                    resource = parts[1];
                }
            }
            return new LogEntry(ip, ts, method, resource, status, bytes);
        }
        catch (Exception e){
            return null;
        }
    }
}
