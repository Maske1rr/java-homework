package cli;

public enum ExitCode{
    SUCCESS(0), ERROR(1), INVALID_ARGUMENT(2);
    private final int code;
    ExitCode(int c){
        this.code = c;
    }
    public int code(){
        return code;
    }
}
