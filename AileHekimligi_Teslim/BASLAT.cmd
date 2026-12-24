@echo off
setlocal
cd /d "%~dp0"
if exist "%JAVA_HOME%\bin\java.exe" (
  "%JAVA_HOME%\bin\java.exe" -jar "AileHekimligi.jar"
) else (
  java -jar "AileHekimligi.jar"
)
if errorlevel 1 (
  echo Java 8 veya daha yeni bir Java surumu ve AileHekimligi.jar gerekiyor.
  pause
)
