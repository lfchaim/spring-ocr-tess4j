# Spring Boot OCR API (Tess4J)

API simples de OCR usando Spring Boot + Tess4J com suporte a Docker e docker-compose.
O endpoint `/ocr` recebe uma imagem (ou PDF/TIFF) via `multipart/form-data` e devolve o texto extraído.

## Requisitos
- Java 17+
- Maven 3.9+
- Docker (opcional) e docker-compose

## Rodando localmente (sem Docker)
```bash
mvn spring-boot:run
```

## Testando
```bash
curl -X POST "http://localhost:8080/ocr" \      -F "file=@/caminho/para/sua/imagem_ou_pdf.png" \      -F "lang=por"
```

**Parâmetros**
- `file` (obrigatório): arquivo de imagem (`png`, `jpg`, `tiff`, `bmp`, `gif`) ou `pdf`
- `lang` (opcional): idioma do OCR (ex.: `eng`, `por`, `eng+por`). Padrão: `eng`.

## Rodando com Docker
```bash
docker build -t spring-ocr-tess4j:latest .
docker run --rm -p 8080:8080 spring-ocr-tess4j:latest
```

## Rodando com docker-compose
```bash
docker compose up --build
```

## Observações
- O Dockerfile instala `tesseract-ocr`, `tesseract-ocr-eng` e `tesseract-ocr-por`. Para outros idiomas, adicione o pacote correspondente.
- A variável `TESSDATA_PREFIX` é setada para o caminho padrão de dados do Tesseract no Debian/Ubuntu.
- Para múltiplos idiomas, use `lang=eng+por` (se os dados estiverem instalados).
- PDFs e TIFFs multipágina são suportados pelo Tess4J/tesseract; resultados podem variar conforme a qualidade do arquivo.
