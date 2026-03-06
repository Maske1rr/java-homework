package exception;

public class LogAnalyzerException extends Exception{
    public LogAnalyzerException(String msg){
        super(msg);
    }
    public LogAnalyzerException(String msg, Throwable t){
        super(msg, t);
    }
}
