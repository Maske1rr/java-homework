package file;

import exception.FileAccessException;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.FileVisitor;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;

public class FileCollector{
    public static List<Path> collect(String pattern) throws FileAccessException{
        List<Path> out = new ArrayList<>();
        if(pattern == null || pattern.isBlank()){
            return out;
        }
        if(pattern.contains("*") || pattern.contains("?")){
            final Path start = Paths.get(".");
            final String glob = pattern;
            try{
                Files.walkFileTree(start, new FileVisitor<Path>(){
                    public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs){
                        return FileVisitResult.CONTINUE;
                    }
                    public FileVisitResult visitFile(Path file, BasicFileAttributes attrs){
                        if (file.toString().contains(glob.replace("*", ""))){
                            out.add(file);
                        }
                        return FileVisitResult.CONTINUE;
                    }
                    public FileVisitResult visitFileFailed(Path file, IOException exc){
                        return FileVisitResult.CONTINUE;
                    }
                    public FileVisitResult postVisitDirectory(Path dir, IOException exc){
                        return FileVisitResult.CONTINUE;
                    }
                });
            }
            catch (IOException e){
                throw new FileAccessException("Failed to collect files by pattern: " + pattern, e);
            }
        }
        else{
            Path p = Paths.get(pattern);
            if(Files.exists(p)){
                out.add(p);
            }
        }
        return out;
    }
}
