@echo off
setlocal
set "CW_TASK=runClient"
call "%~dp0tools\gradle_launch.bat" %*
exit /b %ERRORLEVEL%