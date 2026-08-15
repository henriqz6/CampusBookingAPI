@echo off
set MAVEN_VERSION=3.9.11
set BASE_DIR=%~dp0
set MAVEN_HOME=%BASE_DIR%.mvn\apache-maven-%MAVEN_VERSION%
if not exist "%MAVEN_HOME%\bin\mvn.cmd" (
  powershell -NoProfile -Command "$u='https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MAVEN_VERSION%/apache-maven-%MAVEN_VERSION%-bin.zip'; Invoke-WebRequest $u -OutFile '%BASE_DIR%.mvn\maven.zip'; Expand-Archive '%BASE_DIR%.mvn\maven.zip' '%BASE_DIR%.mvn' -Force; Remove-Item '%BASE_DIR%.mvn\maven.zip'"
)
call "%MAVEN_HOME%\bin\mvn.cmd" %*
