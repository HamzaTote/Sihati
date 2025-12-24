# Use Debian-based image for glibc compatibility with JavaCV native libraries
FROM eclipse-temurin:21-jre-jammy

# Install Tesseract OCR and OpenCV dependencies
RUN apt-get update && apt-get install -y --no-install-recommends \
    tesseract-ocr \
    tesseract-ocr-eng \
    libopencv-core4.5d \
    libopencv-imgproc4.5d \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Add non-root user for security
RUN groupadd -r appgroup && useradd -r -g appgroup appuser

# Copy JAR file
COPY target/*.jar app.jar

# Set ownership and switch to non-root user
RUN chown appuser:appgroup app.jar
USER appuser

# JVM optimization flags for containers
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:+UseG1GC"

EXPOSE 8084

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
