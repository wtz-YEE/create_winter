@echo off
setlocal EnableExtensions
chcp 65001 >nul
title Create: Winter - %CW_TASK%
cd /d "%~dp0.."

if not defined CW_TASK (
    echo [ERROR] CW_TASK is not set.
    exit /b 1
)

if not exist "gradlew.bat" (
    echo [ERROR] gradlew.bat not found in %CD%.
    exit /b 1
)

set "OLD_JAVA_HOME=%JAVA_HOME%"
set "JAVA_HOME="
call :test_jdk "%OLD_JAVA_HOME%"
if defined JAVA_HOME goto java_ok
call :test_jdk "D:\WTZ\android\jdk17"
if defined JAVA_HOME goto java_ok
for /d %%d in (
    "%ProgramFiles%\Java\jdk-17*"
    "%ProgramFiles%\Eclipse Adoptium\jdk-17*"
    "%ProgramFiles%\Microsoft\jdk-17*"
    "%ProgramFiles%\Zulu\zulu-17*"
    "%ProgramFiles%\BellSoft\LibericaJDK-17*"
    "%ProgramFiles%\Amazon Corretto\jdk17*"
) do (
    if not defined JAVA_HOME call :test_jdk "%%~d"
)
if defined JAVA_HOME goto java_ok

echo [ERROR] Java 17 was not found.
echo Set JAVA_HOME to a JDK 17 installation and run this script again.
if not defined CW_NO_PAUSE pause
exit /b 1

:java_ok
set "PATH=%JAVA_HOME%\bin;%PATH%"
set "GRADLE_OPTS=-Dfile.encoding=UTF-8 %GRADLE_OPTS%"
echo Java: %JAVA_HOME%
echo Task: %CW_TASK%
if not "%~1"=="" echo Args: %*
echo.

call gradlew.bat "%CW_TASK%" --console=plain %*
set "CODE=%ERRORLEVEL%"
echo.

if "%CODE%"=="0" (
    if /i "%CW_TASK%"=="build" (
        echo Build succeeded. Jars in build\libs:
        for %%f in ("build\libs\*.jar") do echo   %%~nxf
        echo.
    ) else (
        echo Done.
        echo.
    )
) else (
    echo [ERROR] Gradle failed with exit code %CODE%.
    echo Check the output above, or pass --stacktrace / --info for details.
    if /i "%CW_TASK%"=="runClient" echo Client logs: run\logs\latest.log
    if /i "%CW_TASK%"=="runData" echo Data output: src\generated\resources
    echo.
)

if not defined CW_NO_PAUSE pause
exit /b %CODE%

:test_jdk
set "JDK=%~1"
if "%JDK%"=="" exit /b 1
if not exist "%JDK%\bin\java.exe" exit /b 1
set "JVER_FILE=%TEMP%\create_winter_java_ver.txt"
"%JDK%\bin\java.exe" -version > "%JVER_FILE%" 2>&1
set "JVER="
for /f "tokens=3" %%v in ('findstr /i "version" "%JVER_FILE%"') do set "JVER=%%~v"
del "%JVER_FILE%" >nul 2>nul
if not defined JVER exit /b 1
if not "%JVER:~0,3%"=="17." exit /b 1
set "JAVA_HOME=%JDK%"
exit /b 0