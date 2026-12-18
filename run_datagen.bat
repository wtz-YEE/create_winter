@echo off
setlocal
set "CW_TASK=runData"
call "%~dp0tools\gradle_launch.bat" %*
exit /b %ERRORLEVEL%