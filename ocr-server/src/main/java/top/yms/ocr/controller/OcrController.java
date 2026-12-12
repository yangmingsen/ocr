package top.yms.ocr.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import top.yms.ocr.common.R;
import top.yms.ocr.dto.OcrResult;
import top.yms.ocr.service.OcrService;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * OCR 图文识别 HTTP 接口
 */
@RestController
@RequestMapping("/api/ocr")
public class OcrController {

    private static final Logger log = LoggerFactory.getLogger(OcrController.class);

    private final OcrService ocrService;

    public OcrController(OcrService ocrService) {
        this.ocrService = ocrService;
    }

    /**
     * 识别接口（multipart 文件上传），供 ocr-client-api 调用
     *
     * POST /api/ocr/recognize  参数名: image
     */
    @PostMapping(value = "/recognize", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<OcrResult> recognize(@RequestPart("image") MultipartFile image) {
        if (image == null || image.isEmpty()) {
            return R.fail(400, "图片不能为空");
        }
        try {
            OcrResult result = ocrService.recognize(image.getBytes());
            return R.ok(result);
        } catch (Exception e) {
            log.error("OCR 识别失败", e);
            return R.fail(500, "OCR 识别失败: " + e.getMessage());
        }
    }

    /**
     * 识别接口（base64 文本），便于不想用 multipart 的调用方
     *
     * POST /api/ocr/recognize-base64  JSON: {"image": "base64字符串"}
     */
    @PostMapping(value = "/recognize-base64", consumes = MediaType.APPLICATION_JSON_VALUE)
    public R<OcrResult> recognizeBase64(@RequestBody Map<String, String> body) {
        String base64 = body.get("image");
        if (base64 == null || base64.trim().isEmpty()) {
            return R.fail(400, "image 不能为空");
        }
        try {
            byte[] bytes = java.util.Base64.getDecoder().decode(base64.trim());
            OcrResult result = ocrService.recognize(bytes);
            return R.ok(result);
        } catch (IllegalArgumentException e) {
            return R.fail(400, "image 不是合法的 base64");
        } catch (Exception e) {
            log.error("OCR 识别失败", e);
            return R.fail(500, "OCR 识别失败: " + e.getMessage());
        }
    }

    /** 健康检查 */
    @GetMapping("/health")
    public R<Map<String, Object>> health() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("status", "UP");
        info.put("engine", "mica-ppocr (PP-OCRv6)");
        info.put("java", System.getProperty("java.version"));
        return R.ok(info);
    }
}
