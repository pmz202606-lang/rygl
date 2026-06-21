package com.researchteam.modules.member;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.researchteam.common.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.*;
import java.util.Base64;

@Service
public class AvatarStorageService {
    private final Path directory;
    public AvatarStorageService(@Value("${app.storage.avatar-dir}") String directory){this.directory=Path.of(directory).toAbsolutePath().normalize();}

    public long save(long memberId,MultipartFile file){
        if(file==null||file.isEmpty())throw bad("请选择头像文件");
        if(file.getSize()>2*1024*1024)throw bad("头像文件不能超过 2MB");
        try{
            BufferedImage source=ImageIO.read(file.getInputStream());
            if(source==null)throw bad("仅支持有效的 JPG、PNG 图片");
            int max=400,width=source.getWidth(),height=source.getHeight();double scale=Math.min(1d,(double)max/Math.max(width,height));
            int targetWidth=Math.max(1,(int)(width*scale)),targetHeight=Math.max(1,(int)(height*scale));
            BufferedImage target=new BufferedImage(targetWidth,targetHeight,BufferedImage.TYPE_INT_RGB);Graphics2D graphics=target.createGraphics();
            try{graphics.setColor(Color.WHITE);graphics.fillRect(0,0,targetWidth,targetHeight);graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);graphics.drawImage(source,0,0,targetWidth,targetHeight,null);}finally{graphics.dispose();}
            Files.createDirectories(directory);long fileId=IdWorker.getId();Path output=path(memberId,fileId);ImageIO.write(target,"jpg",output.toFile());return fileId;
        }catch(IOException exception){throw new BusinessException("AVATAR_SAVE_FAILED","头像保存失败",HttpStatus.INTERNAL_SERVER_ERROR);}
    }

    public String dataUrl(long memberId,Long fileId){
        if(fileId==null)return null;Path file=path(memberId,fileId);if(!Files.exists(file))return null;
        try{byte[] bytes=Files.readAllBytes(file);return "data:image/jpeg;base64,"+Base64.getEncoder().encodeToString(bytes);}catch(IOException ignored){return null;}
    }

    public void delete(long memberId,Long fileId){if(fileId!=null)try{Files.deleteIfExists(path(memberId,fileId));}catch(IOException ignored){}}
    private Path path(long memberId,long fileId){Path path=directory.resolve(memberId+"_"+fileId+".jpg").normalize();if(!path.startsWith(directory))throw bad("头像路径非法");return path;}
    private BusinessException bad(String message){return new BusinessException("INVALID_AVATAR",message,HttpStatus.BAD_REQUEST);}
}
