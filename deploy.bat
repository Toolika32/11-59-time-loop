@echo off
setlocal
cd /d "%~dp0"
if not defined CATALINA_HOME (
  echo Set CATALINA_HOME to your Tomcat folder first.
  exit /b 1
)
if not exist "%CATALINA_HOME%\webapps" (
  echo No webapps folder found in CATALINA_HOME.
  exit /b 1
)
call mvn clean package
if errorlevel 1 exit /b 1
copy /Y "target\time-loop.war" "%CATALINA_HOME%\webapps\"
if errorlevel 1 exit /b 1
echo Copied. Start Tomcat with startup.bat if it is not running.
