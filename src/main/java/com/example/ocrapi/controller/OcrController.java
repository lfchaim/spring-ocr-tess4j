package com.example.ocrapi.controller;

import com.example.ocrapi.service.OcrService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/ocr")
@RequiredArgsConstructor
public class OcrController {

    private final OcrService ocrService;

    /**
     * Endpoint: POST /ocr
     * Form-data: file=<imagem> ; lang=[eng|por|...]
     * Retorna JSON com o texto extraído.
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> ocr(@RequestParam("file") MultipartFile file,
                                                   @RequestParam(value = "lang", required = false, defaultValue = "eng") String lang) throws Exception {
        String text = ocrService.extractText(file, lang);
        Map<String, Object> body = new HashMap<>();
        body.put("language", lang);
        body.put("filename", file.getOriginalFilename());
        body.put("size", file.getSize());
        body.put("text", text);
        return ResponseEntity.ok(body);
    }
}
