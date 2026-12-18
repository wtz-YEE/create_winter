@echo off
setlocal
set "CW_TASK=build"
call "%~dp0tools\gradle_launch.bat" %*
exit /b %ERRORLEVEL%