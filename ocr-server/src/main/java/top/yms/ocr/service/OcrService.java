package top.yms.ocr.service;

import net.dreamlu.mica.ai.ppocr.autoconfigure.PPOcrTemplate;
import net.dreamlu.mica.ai.ppocr.engine.PPOcrV6Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import top.yms.ocr.dto.OcrLine;
import top.yms.ocr.dto.OcrResult;

import java.util.ArrayList;
import java.util.List;

/**
 * OCR 识别服务，封装 mica-ppocr 的 PPOcrTemplate
 */
@Service
public class OcrService {

    private static final Logger log = LoggerFactory.getLogger(OcrService.class);

    private final PPOcrTemplate ppOcrTemplate;

    public OcrService(PPOcrTemplate ppOcrTemplate) {
        this.ppOcrTemplate = ppOcrTemplate;
    }

    /**
     * 识别图片中的文字
     *
     * @param imageBytes 图片字节（png/jpg 等）
     * @return 识别结果
     */
    public OcrResult recognize(byte[] imageBytes) {
        long start = System.currentTimeMillis();
        List<PPOcrV6Result> raw = ppOcrTemplate.run(imageBytes);

        List<OcrLine> lines = new ArrayList<>();
        StringBuilder fullText = new StringBuilder();
        for (PPOcrV6Result r : raw) {
            lines.add(new OcrLine(r.text(), r.score(), r.boxAsNestedList()));
            if (fullText.length() > 0) {
                fullText.append('\n');
            }
            fullText.append(r.text());
        }
        long elapsed = System.currentTimeMillis() - start;
        log.info("OCR 识别完成，行数={}，耗时={}ms", lines.size(), elapsed);
        return new OcrResult(fullText.toString(), lines, elapsed);
    }
}
