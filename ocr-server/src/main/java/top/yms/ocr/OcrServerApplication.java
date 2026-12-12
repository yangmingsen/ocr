package top.yms.ocr;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * OCR 图文识别服务启动类（Java 21 + Spring Boot 3）
 */
@SpringBootApplication
public class OcrServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(OcrServerApplication.class, args);
    }
}
