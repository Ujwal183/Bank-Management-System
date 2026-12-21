package edu.campus.funds.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.Locale;
import java.util.UUID;

@Service
public class ReceiptStorage {
    private final Path root;
    public ReceiptStorage(@Value("${app.receipts.directory}") String directory) {
        this.root=Path.of(directory).toAbsolutePath().normalize();
    }
    public String save(MultipartFile file) {
        if(file==null||file.isEmpty()) return null;
        if(file.getSize()>5*1024*1024) throw new IllegalArgumentException("Receipt must be 5 MB or smaller.");
        String original=file.getOriginalFilename()==null?"":file.getOriginalFilename();
        String ext=original.contains(".")?original.substring(original.lastIndexOf('.')+1).toLowerCase(Locale.ROOT):"";
        if(!java.util.Set.of("pdf","png","jpg","jpeg").contains(ext))
            throw new IllegalArgumentException("Receipt must be a PDF, PNG, or JPG image.");
        try {
            byte[] header=file.getBytes();
            boolean valid=ext.equals("pdf") ? startsWith(header,new byte[]{'%', 'P', 'D', 'F', '-'}) :
                (ext.equals("png") ? startsWith(header,new byte[]{(byte)0x89,'P','N','G',13,10,26,10}) :
                    header.length>=3 && header[0]==(byte)0xff && header[1]==(byte)0xd8 && header[2]==(byte)0xff);
            if(!valid) throw new IllegalArgumentException("The uploaded file does not match its PDF or image extension.");
            Files.createDirectories(root);
            String name=UUID.randomUUID()+"."+ext;
            Files.copy(file.getInputStream(),root.resolve(name),StandardCopyOption.REPLACE_EXISTING);
            return name;
        } catch(IOException e) { throw new IllegalStateException("Could not store the receipt.",e); }
    }
    private static boolean startsWith(byte[] value,byte[] prefix) {
        if(value.length<prefix.length) return false;
        for(int i=0;i<prefix.length;i++) if(value[i]!=prefix[i]) return false;
        return true;
    }
    public Path resolve(String filename) {
        Path candidate=root.resolve(filename).normalize();
        if(!candidate.startsWith(root)) throw new IllegalArgumentException("Invalid receipt path.");
        return candidate;
    }
}
