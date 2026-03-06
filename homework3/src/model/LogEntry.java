package model;

import java.time.ZonedDateTime;

public class LogEntry{
    private final String remoteAddr;
    private final ZonedDateTime timestamp;
    private final String method;
    private final String resource;
    private final int status;
    private final int bytes;

    public LogEntry(String remoteAddr, ZonedDateTime timestamp, String method, String resource, int status, int bytes){
        this.remoteAddr = remoteAddr;
        this.timestamp = timestamp;
        this.method = method;
        this.resource = resource;
        this.status = status;
        this.bytes = bytes;
    }

    public String getRemoteAddr(){
        return remoteAddr;
    }
    public ZonedDateTime getTimestamp(){
        return timestamp;
    }
    public String getMethod(){
        return method;
    }
    public String getResource(){
        return resource;
    }
    public int getStatus(){
        return status;
    }
    public int getBytes(){
        return bytes;
    }
}
