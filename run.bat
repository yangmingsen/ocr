@echo off
chcp 65001 >nul
REM ============================================================
REM OCR 服务启动脚本（Java 21）
REM 注意：模型路径是相对 jar 运行目录的 ./models，
REM       所以必须先切到 ocr-server 目录再启动。
REM ============================================================
cd /d "%~dp0ocr-server"

set JAVA21=D:\Soft\jdk\jdk-21\bin\java.exe

echo Starting ocr-server with Java 21 ...
"%JAVA21%" -Dfile.encoding=UTF-8 -jar target\ocr-server.jar

pause
