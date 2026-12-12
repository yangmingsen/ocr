# OCR 图文识别项目（Java 21）

独立的 OCR 服务，基于 **mica-ppocr（PP-OCRv6）**，纯 Java / ONNX Runtime 推理，无需 Python / PaddlePaddle。

## 工程结构

```
D:\Project\Java\2026\
├── ocr\                          # 母工程（Java 21，聚合 POM）
│   ├── ocr-server\               # OCR 服务（Spring Boot 3.3.5）
│   │   ├── models\ppocr-v6\      # 模型文件（tiny / small 两套已下载）
│   │   └── target\ocr-server.jar # 可直接 java -jar 运行
│   ├── run.bat                   # 一键启动脚本（已配好 JDK21 路径）
│   └── pom.xml
└── ocr-client-api\               # 独立 Java 8 SDK（零第三方依赖）
    └── target\ocr-client-api-1.0.0.jar
```

### 为什么要拆成两个独立工程？

- `ocr-server`：面向 Java 21 / Spring Boot 3，用最新的语言特性和性能能力。
- `ocr-client-api`：**必须用 Java 8 编译**，因为 taskView 等调用方是 Java 8。Java 8 编译的 jar 在 8/11/17/21 上都能用，反过来则不行。它零第三方依赖（`HttpURLConnection` + 内置极简 JSON 解析），引入后不会和调用方产生依赖冲突。

## 启动服务

双击 `ocr\run.bat`，或手动执行：

```bat
cd /d D:\Project\Java\2026\ocr\ocr-server
D:\Soft\jdk\jdk-21\bin\java.exe -Dfile.encoding=UTF-8 -jar target\ocr-server.jar
```

> 必须在 `ocr-server` 目录下启动，因为模型路径配置的是相对路径 `./models/...`。

服务端口：**8010**，健康检查：`GET http://127.0.0.1:8010/api/ocr/health`

## HTTP 接口

| 接口 | 说明 |
|---|---|
| `POST /api/ocr/recognize` | multipart 上传图片，参数名 `image`，返回全文 + 逐行 + 置信度 + 坐标 |
| `POST /api/ocr/recognize-base64` | JSON `{"image":"base64..."}`，同上 |
| `GET /api/ocr/health` | 健康检查 |

响应示例：
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "text": "你好世界 TaskView OCR 测试\n中文识别 mica-ppocr",
    "lines": [
      {"text": "你好世界 TaskView OCR 测试", "score": 0.94, "box": [[40,45],[717,45],[717,99],[40,99]]}
    ],
    "elapsedMs": 95
  }
}
```

## 模型档次切换

`ocr-server/src/main/resources/application.yml` 中 `mica.ai.ppocr` 下的三个 `*-model-path`：

- **tiny**（默认，约 1.7MB + 4.4MB）：快，约 0.1s/张，适合截图转文字
- **small**（已下载，约 9.5MB + 21MB）：精度更高（"0CR"→"OCR"），但本机单线程约 0.5~5s/张
- medium：未下载，需要时从 https://github.com/lets-mica/mica-ppocr/tree/master/models/ppocr-v6/medium 获取

改完 yml 后重新打包：`mvn clean package -DskipTests`（用 JDK 21）。

## 在 taskView（Java 8）中使用 SDK

1. 安装 SDK：`cd ocr-client-api && mvn clean install`（用 JDK 8）
2. taskView 的 pom 引入：
```xml
<dependency>
    <groupId>top.yms.ocr</groupId>
    <artifactId>ocr-client-api</artifactId>
    <version>1.0.0</version>
</dependency>
```
3. 声明 Bean 并注入：
```java
@Bean
public OcrClient ocrClient() {
    return OcrClientFactory.create("http://127.0.0.1:8010");
}
```
```java
@Resource
private OcrClient ocrClient;

String text = ocrClient.recognizeText(imageBytes);   // 只要文本
OcrResult r = ocrClient.recognize(imageBytes);        // 全文 + 逐行 + 置信度 + 坐标
```

SDK API：`recognize(byte[]/File/InputStream)`、`recognizeText(byte[])`、`isAvailable()`。

## 构建命令备忘

```bat
REM 服务端（JDK 21）
set JAVA_HOME=D:\Soft\jdk\jdk-21
cd /d D:\Project\Java\2026\ocr
mvn clean package -DskipTests

REM 客户端 SDK（JDK 8）
set JAVA_HOME=D:\Soft\jdk\jdk8
cd /d D:\Project\Java\2026\ocr-client-api
mvn clean install
```
