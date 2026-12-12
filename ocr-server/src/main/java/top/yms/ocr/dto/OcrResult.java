package top.yms.ocr.dto;

import java.io.Serializable;
import java.util.List;

/**
 * OCR 识别响应数据
 */
public class OcrResult implements Serializable {

    /** 全部文本，按行以 \n 拼接 */
    private String text;

    /** 逐行识别结果 */
    private List<OcrLine> lines;

    /** 耗时（毫秒） */
    private long elapsedMs;

    public OcrResult() {
    }

    public OcrResult(String text, List<OcrLine> lines, long elapsedMs) {
        this.text = text;
        this.lines = lines;
        this.elapsedMs = elapsedMs;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public List<OcrLine> getLines() {
        return lines;
    }

    public void setLines(List<OcrLine> lines) {
        this.lines = lines;
    }

    public long getElapsedMs() {
        return elapsedMs;
    }

    public void setElapsedMs(long elapsedMs) {
        this.elapsedMs = elapsedMs;
    }
}
