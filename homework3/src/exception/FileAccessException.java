package exception;

public class FileAccessException extends LogAnalyzerException{
    public FileAccessException(String msg){
        super(msg);
    }
    public FileAccessException(String msg, Throwable t){
        super(msg, t);
    }
}
