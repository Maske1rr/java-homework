package file;

import exception.FileAccessException;

import java.nio.file.Files;
import java.nio.file.Path;

public class FileValidator{
    public static void validate(Path path) throws FileAccessException{
        if(path == null){
            throw new FileAccessException("path is null");
        }
        if(!Files.exists(path)){
            throw new FileAccessException("file not found: " + path);
        }
        if(!Files.isRegularFile(path)){
            throw new FileAccessException("not a regular file: " + path);
        }
        if (!Files.isReadable(path)){
            throw new FileAccessException("file not readable: " + path);
        }
        String name = path.toString().toLowerCase();
        if (!(name.endsWith(".log") || name.endsWith(".txt"))){
            throw new FileAccessException("unsupported input extension: " + path);
        }
    }
}
