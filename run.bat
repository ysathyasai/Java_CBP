@echo off
setlocal EnableExtensions DisableDelayedExpansion
set "result=1"
pushd "%~dp0"
if errorlevel 1 goto cwd_failed

echo ==================================================
echo Launching YieldGrid GUI Application...
echo ==================================================

if not exist "bin\yieldgrid\main\Main.class" goto no_classes
set "driver=lib\mysql-connector-j-9.2.0.jar"
if not exist "%driver%" goto no_driver
"%SystemRoot%\System32\where.exe" java >nul 2>&1
if errorlevel 1 goto no_java

call java -cp "bin;%driver%" yieldgrid.main.Main
set "result=%errorlevel%"
if not "%result%"=="0" echo [ERROR] YieldGrid exited with code %result%.
goto finish

:no_classes
echo [ERROR] YieldGrid has not been compiled. Run compile.bat first.
goto finish

:no_driver
echo [ERROR] Missing Connector/J: "%driver%". Restore the driver before launching.
goto finish

:no_java
echo [ERROR] Java was not found on PATH. Install JDK 17 or later and try again.
goto finish

:cwd_failed
echo [ERROR] Could not enter the script directory.
goto done

:finish
popd
:done
if "%result%"=="0" goto return
if /i not "%~1"=="--no-pause" pause
:return
endlocal & exit /b %result%
