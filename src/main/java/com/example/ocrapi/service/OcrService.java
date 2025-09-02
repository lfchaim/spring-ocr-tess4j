package com.example.ocrapi.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class OcrService {

    private static final Set<String> SUPPORTED_IMAGE_TYPES = Set.of(
        "image/png", "image/jpeg", "image/jpg", "image/gif", "image/bmp", "image/tiff", "application/pdf"
    );

    public String extractText(MultipartFile file, String lang) throws IOException, TesseractException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Arquivo de imagem é obrigatório.");
        }
        if (!SUPPORTED_IMAGE_TYPES.contains(file.getContentType())) {
            // Aceitamos qualquer extensão; validação leve apenas informa tipos comuns
            // continue mesmo assim para permitir imagens com mime desconhecido
        }

        // Salva o upload em arquivo temporário (requerido pelo tess4j para PDF/TIFF também)
        Path tmp = Files.createTempFile("ocr_upload_", "_" + file.getOriginalFilename());
        Files.write(tmp, file.getBytes());

        try {
            Tesseract tesseract = new Tesseract();
            // Use TESSDATA_PREFIX se estiver definido (Docker) ou confie no padrão do SO
            String tessdata = System.getenv("TESSDATA_PREFIX");
            if (tessdata != null && !tessdata.isBlank()) {
                tesseract.setDatapath(tessdata);
            }
            tesseract.setLanguage(lang == null || lang.isBlank() ? "eng" : lang);
            // Habilita reconhecimento de dígitos e letras; ajuste conforme caso
            tesseract.setTessVariable("user_defined_dpi", "300");
            tesseract.setTessVariable("preserve_interword_spaces", "1");

            String result = tesseract.doOCR(new File(tmp.toString()));
            return result;
        } finally {
            try { Files.deleteIfExists(tmp); } catch (Exception ignored) {}
        }
    }
}
