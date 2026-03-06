package cli;

import exception.InvalidArgumentException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class CliHandler{
    private final String pathPattern;
    private final String format;
    private final String outputFile;
    private final LocalDate from;
    private final LocalDate to;

    public CliHandler(String[] args) throws InvalidArgumentException{
        if(args == null){
            args = new String[0];
        }
        String _path = null;
        String _format = null;
        String _output = null;
        LocalDate _from = null;
        LocalDate _to = null;

        for(int i = 0; i < args.length; i++){
            String a = args[i];
            switch(a){
                case "--path": case "-p":
                    if(i + 1 >= args.length){
                        throw new InvalidArgumentException("--path requires a value");
                    }
                    _path = args[++i];
                    break;
                case "--format": case "-f":
                    if(i + 1 >= args.length){
                        throw new InvalidArgumentException("--format requires a value");
                    }
                    _format = args[++i].toLowerCase();
                    break;
                case "--output": case "-o":
                    if(i + 1 >= args.length){
                        throw new InvalidArgumentException("--output requires a value");
                    }
                    _output = args[++i];
                    break;
                case "--from":
                    if(i + 1 >= args.length){
                        throw new InvalidArgumentException("--from requires a value");
                    }
                    try{
                        _from = LocalDate.parse(args[++i]);
                    }
                    catch(DateTimeParseException ex){
                        throw new InvalidArgumentException("--from has invalid ISO date format");
                    }
                    break;
                case "--to":
                    if(i + 1 >= args.length){
                        throw new InvalidArgumentException("--to requires a value");
                    }
                    try{
                        _to = LocalDate.parse(args[++i]);
                    }
                    catch(DateTimeParseException ex){
                        throw new InvalidArgumentException("--to has invalid ISO date format");
                    }
                    break;
                default:
                    break;
            }
        }
        this.pathPattern = _path;
        this.format = _format;
        this.outputFile = _output;
        this.from = _from;
        this.to = _to;
        validate();
    }

    private void validate() throws InvalidArgumentException{
        if(pathPattern == null || pathPattern.isBlank()){
            throw new InvalidArgumentException("--path is required");
        }
        if(format == null || format.isBlank()){
            throw new InvalidArgumentException("--format is required");
        }
        if(!format.equals("json") && !format.equals("markdown")){
            throw new InvalidArgumentException("Unsupported format: " + format);
        }
        if(outputFile == null || outputFile.isBlank()){
            throw new InvalidArgumentException("--output is required");
        }
        String out = outputFile.toLowerCase();
        if(format.equals("json") && !out.endsWith(".json")){
            throw new InvalidArgumentException("Output extension must be .json for json format");
        }
        if(format.equals("markdown") && !out.endsWith(".md")){
            throw new InvalidArgumentException("Output extension must be .md for markdown format");
        }
        if(from != null && to != null && !from.isBefore(to)){
            throw new InvalidArgumentException("--from must be before --to");
        }
    }
    public String getPathPattern(){
        return pathPattern;
    }
    public String getFormat(){
        return format;
    }
    public String getOutputFile(){
        return outputFile;
    }
    public java.time.LocalDate getFrom(){
        return from;
    }
    public java.time.LocalDate getTo(){
        return to;
    }
    @Override
    public String toString(){
        return "CliHandler{" + "path='" + pathPattern + '\'' + ", format='" + format + '\'' + ", output='" + outputFile + '\'' + ", from=" + from + ", to=" + to + '}';
    }
}
