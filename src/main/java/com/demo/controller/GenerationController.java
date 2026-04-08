package com.demo.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.demo.service.GhibliArtService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1")
/*
 * @CrossOrigin(origins = { "http://localhost:5173", "http://127.0.0.1:5173" })
 */
public class GenerationController {

    private final GhibliArtService ghibliArtService;
    
    public GenerationController(GhibliArtService ghibliArtService) {
        this.ghibliArtService = ghibliArtService;
    }

    // 🔹 IMAGE → IMAGE
    @PostMapping(
            value = "/generate-from-image",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.IMAGE_PNG_VALUE
    )
    public ResponseEntity<byte[]> generateFromImage(
            @RequestParam("image") MultipartFile image,
            @RequestParam("prompt") String prompt) {

        try {
            byte[] imageBytes =
                    ghibliArtService.createGhibliArt(image, prompt);

            return ResponseEntity
                    .ok()
                    .contentType(MediaType.IMAGE_PNG)
                    .body(imageBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }


    // 🔹 TEXT → IMAGE
    @PostMapping(
            value = "/generate-from-text",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.IMAGE_PNG_VALUE
    )
    public ResponseEntity<byte[]> generateFromText(
            @RequestBody com.demo.dto.TextGenerationRequest request) {

        try {
            byte[] imageBytes =
                    ghibliArtService.createGhibliArtFromText(
                            request.getPrompt(),
                            request.getStyle()
                    );

            return ResponseEntity
                    .ok()
                    .contentType(MediaType.IMAGE_PNG)
                    .body(imageBytes);

        } catch (Exception e) {

            System.out.println("===== ERROR START =====");
            System.out.println(e.getMessage());
            e.printStackTrace();
            System.out.println("===== ERROR END =====");

            return ResponseEntity
                    .status(500)
                    .body(null);
        }
    }
}