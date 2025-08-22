package com.centreal.bodyswitch.common.service;

import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class ImageOptimizationService {

    private static final int THUMBNAIL_WIDTH = 400;
    private static final int THUMBNAIL_HEIGHT = 250;
    private static final float QUALITY = 0.8f;

    public byte[] createThumbnail(MultipartFile originalFile) throws IOException {
        BufferedImage originalImage = ImageIO.read(originalFile.getInputStream());
        
        if (originalImage == null) {
            throw new IllegalArgumentException("유효하지 않은 이미지 파일입니다.");
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        
        Thumbnails.of(originalImage)
                .size(THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT)
                .outputQuality(QUALITY)
                .outputFormat("jpg")
                .toOutputStream(outputStream);

        return outputStream.toByteArray();
    }

    public byte[] createThumbnailFromBytes(byte[] imageBytes) throws IOException {
        BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(imageBytes));
        
        if (originalImage == null) {
            throw new IllegalArgumentException("유효하지 않은 이미지 데이터입니다.");
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        
        Thumbnails.of(originalImage)
                .size(THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT)
                .outputQuality(QUALITY)
                .outputFormat("jpg")
                .toOutputStream(outputStream);

        return outputStream.toByteArray();
    }

    public String getOptimizedFileName(String originalFileName, boolean isThumbnail) {
        String baseName = originalFileName.substring(0, originalFileName.lastIndexOf('.'));
        String suffix = isThumbnail ? "_thumb" : "_optimized";
        return baseName + suffix + ".webp";
    }
}