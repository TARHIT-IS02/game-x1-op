@echo off
setlocal
set APP_HOME=%~dp0
set WRAPPER_JAR=%APP_HOME%gradle\wrapper\gradle-wrapper.jar
if exist "%WRAPPER_JAR%" (
    java -Xmx64m -Xms64m -Dorg.gradle.appname=gradlew -classpath "%WRAPPER_JAR%" org.gradle.wrapper.GradleWrapperMain %*
) else (
    where gradle >nul 2>nul
    if %errorlevel%==0 (
        gradle -p "%APP_HOME%" %*
    ) else (
        echo ERROR: Neither gradle-wrapper.jar nor system gradle found.
        exit /b 1
    )
)
endlocal
