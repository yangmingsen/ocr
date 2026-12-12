package top.yms.ocr.dto;

import java.io.Serializable;
import java.util.List;

/**
 * 单行识别结果
 */
public class OcrLine implements Serializable {

    /** 该行识别出的文本 */
    private String text;

    /** 置信度 0~1 */
    private float score;

    /** 文本框四个顶点坐标 [[x,y],...]，可能为 null */
    private List<List<Integer>> box;

    public OcrLine() {
    }

    public OcrLine(String text, float score, List<List<Integer>> box) {
        this.text = text;
        this.score = score;
        this.box = box;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public float getScore() {
        return score;
    }

    public void setScore(float score) {
        this.score = score;
    }

    public List<List<Integer>> getBox() {
        return box;
    }

    public void setBox(List<List<Integer>> box) {
        this.box = box;
    }
}
