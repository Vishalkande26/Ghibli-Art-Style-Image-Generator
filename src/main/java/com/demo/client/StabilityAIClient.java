package com.demo.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import com.demo.dto.TextToImageRequest;

@FeignClient(
        name = "stabilityAiClient",
        url = "${stability.api.base-url}"
)
public interface StabilityAIClient {

    // TEXT → IMAGE
    @PostMapping(
            value = "/v1/generation/{engine_id}/text-to-image",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            headers = "Accept=image/png"
    )
    byte[] generateImageFromText(

            @RequestHeader("Authorization")
            String authorizationHeader,

            @PathVariable("engine_id")
            String engineId,

            @RequestBody
            TextToImageRequest requestBody
    );

    // IMAGE → IMAGE
    @PostMapping(
            value = "/v1/generation/{engine_id}/image-to-image",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            headers = "Accept=image/png"
    )
    byte[] generateImageFromImage(

            @RequestHeader("Authorization")
            String authorizationHeader,

            @PathVariable("engine_id")
            String engineId,

            // ✅ byte[] instead of MultipartFile
            @RequestPart("init_image")
            byte[] initImage,

            @RequestPart("text_prompts[0][text]")
            String textPrompt,

            @RequestPart("style_preset")
            String stylePreset
    );
}