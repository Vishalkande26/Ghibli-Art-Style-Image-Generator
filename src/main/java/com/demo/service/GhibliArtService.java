package com.demo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.demo.client.StabilityAIClient;
import com.demo.dto.TextToImageRequest;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

@Service
public class GhibliArtService {

    private final StabilityAIClient stabilityAIClient;
    private final String apiKey;

    public GhibliArtService(
            StabilityAIClient stabilityAIClient,
            @Value("${stability.api.key}") String apiKey) {

        this.stabilityAIClient = stabilityAIClient;
        this.apiKey = apiKey;
    }

    // IMAGE → IMAGE
    public byte[] createGhibliArt(MultipartFile image, String prompt) {

        try {

            String finalPrompt =
                    prompt + ", studio ghibli style, anime, detailed, cinematic";

            String engineId = "stable-diffusion-xl-1024-v1-0";
            String stylePreset = "anime";

            // ✅ Resize image properly
            byte[] resizedBytes = resizeImage(image);

            return stabilityAIClient.generateImageFromImage(
                    "Bearer " + apiKey,
                    engineId,
                    resizedBytes,   // ✅ SEND BYTE ARRAY (NOT MultipartFile)
                    finalPrompt,
                    stylePreset
            );

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // TEXT → IMAGE
    public byte[] createGhibliArtFromText(String prompt, String style) {

        String finalPrompt =
                prompt + ", studio ghibli style, anime, detailed, cinematic";

        String engineId = "stable-diffusion-xl-1024-v1-0";

        String stylePreset =
                (style == null || style.equalsIgnoreCase("general"))
                        ? "anime"
                        : style.replace("_", "-");

        TextToImageRequest requestPayload =
                new TextToImageRequest(finalPrompt, stylePreset);

        return stabilityAIClient.generateImageFromText(
                "Bearer " + apiKey,
                engineId,
                requestPayload
        );
    }

    // ✅ Resize and return byte[]
    private byte[] resizeImage(MultipartFile file) throws Exception {

        BufferedImage originalImage = ImageIO.read(file.getInputStream());

        BufferedImage resizedImage = new BufferedImage(1024, 1024, BufferedImage.TYPE_INT_RGB);

        Graphics2D g = resizedImage.createGraphics();
        g.drawImage(originalImage, 0, 0, 1024, 1024, null);
        g.dispose();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(resizedImage, "png", baos);

        return baos.toByteArray();
    }
}