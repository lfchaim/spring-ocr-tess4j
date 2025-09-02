# Build stage
FROM maven:3.9.8-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -e -B -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -e -B -DskipTests package

# Runtime stage
FROM eclipse-temurin:17-jre
ENV LANG=C.UTF-8
# Instala Tesseract e dados de idiomas (inglês e português)
RUN apt-get update && apt-get install -y --no-install-recommends \        
	tesseract-ocr \        
	tesseract-ocr-eng \        
	tesseract-ocr-por \        
	libtesseract-dev \        
	&& rm -rf /var/lib/apt/lists/*
# Em Debian/Ubuntu modernos a pasta padrão é /usr/share/tesseract-ocr/5/tessdata
ENV TESSDATA_PREFIX=/home/fernando/tessdata
WORKDIR /app
COPY --from=build /app/target/spring-ocr-tess4j-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
