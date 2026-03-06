package file;

import exception.FileAccessException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class OutputFileHandler{
    public static void ensureWritable(String outPath, String format) throws FileAccessException{
        if(outPath == null || outPath.isBlank()){
            throw new FileAccessException("output path is required");
        }
        Path p = Paths.get(outPath);
        String lc = outPath.toLowerCase();
        if(format.equals("json") && !lc.endsWith(".json")){
            throw new FileAccessException("output must end with .json");
        }
        if (format.equals("markdown") && !lc.endsWith(".md")){
            throw new FileAccessException("output must end with .md");
        }
        if (Files.exists(p)){
            throw new FileAccessException("output file already exists: " + outPath);
        }
        Path parent = p.getParent();
        if(parent != null){
            if(!Files.exists(parent)){
                try{
                    Files.createDirectories(parent);
                }
                catch(IOException e){
                    throw new FileAccessException("cannot create output directory: " + parent, e);
                }
            }
            if(!Files.isWritable(parent)){
                throw new FileAccessException("cannot write to directory: " + parent);
            }
        }
    }
    public static void writeOutput(String outPath, String content) throws FileAccessException {
        try{
            Files.writeString(Paths.get(outPath), content);
        }
        catch(IOException e){
            throw new FileAccessException("failed to write output: " + outPath, e);
        }
    }
}
