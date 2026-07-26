package com.valka.nakama.community.util;

import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.stream.Stream;

public final class ImageUtil {
    public static Path getCommunityImageDirectory(Path uploadDir, UUID guildId) {
        Path communityDir = uploadDir.resolve(guildId.toString());

        if(!Files.isDirectory(communityDir)){
            try{
                Files.createDirectory(communityDir);
            }catch (IOException e){
                throw new RuntimeException("Couldn't made directory");
            }
        }

        return communityDir;
    }

    public static Path getUploadRootDirectory() {
        Path uploadDir = Paths.get("uploads");

        if(!Files.isDirectory(uploadDir)){
            try{
                Files.createDirectory(uploadDir);
            }catch (IOException e){
                throw new RuntimeException("Problem with creating upload folder");
            }
        }

        return uploadDir;
    }

    public static void deleteExistingImages(Path guildDir) {
        try(Stream<Path> stream = Files.list(guildDir)){
            stream.forEach(p ->{
                try{
                    Files.deleteIfExists(p);
                }catch (IOException e){
                    throw new RuntimeException("Problem with the files: " + p.toAbsolutePath());
                }
            });
        }catch (IOException e){
            throw new RuntimeException("Problem with the files");
        }
    }

    public static void saveProfilePicture(MultipartFile multipartFile, Path guildPfpPath) {
        try(
                InputStream in = multipartFile.getInputStream();
                BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream(guildPfpPath.toFile()))
        ){
            byte[] buffer = new byte[4096];
            int bytesRead;

            while((bytesRead = in.read(buffer)) != -1){
                out.write(buffer, 0, bytesRead);
            }

            out.flush();
        }catch (IOException e){
            throw new RuntimeException("Problem with saving the image: " + e.getMessage());
        }
    }

    public static Path resolveProfilePicturePath(MultipartFile multipartFile, Path guildDir, UUID guildId) {
        String fileName = multipartFile.getOriginalFilename();
        String contentType = multipartFile.getContentType();

        if (contentType == null) {
            throw new IllegalArgumentException("Unknown file type");
        }

        String extension = switch (multipartFile.getContentType()) {
            case "image/jpeg" -> ".jpg";
            case "image/jpg" -> ".jpg";
            case "image/gif" -> ".gif";
            case "image/webp" -> ".webp";
            case "image/bmp" -> ".bmp";
            case "image/tiff" -> ".tiff";
            case "image/svg+xml" -> ".svg";
            case "image/x-icon" -> ".ico";
            case "image/avif" -> ".avif";
            default -> ".png";
        };

        if (fileName == null || fileName.isBlank()) {
            return guildDir.resolve(guildId + extension);
        }

        int index = fileName.lastIndexOf(".");
        if(index != -1){
            if(index < fileName.length() - 1){
                return guildDir.resolve(fileName);
            }else{
                return guildDir.resolve(
                        fileName.substring(0, fileName.length() - 1) + extension
                );
            }
        }else {
            return guildDir.resolve(fileName + extension);
        }
    }
}
