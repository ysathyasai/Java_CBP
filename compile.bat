@echo off
setlocal EnableExtensions DisableDelayedExpansion
set "result=1"
pushd "%~dp0"
if errorlevel 1 goto cwd_failed

echo ==================================================
echo Compiling YieldGrid Java Project...
echo ==================================================

set "build_id=%RANDOM%-%RANDOM%"
set "staging=bin.stage.%build_id%"
set "backup=bin.previous.%build_id%"
mkdir "%staging%" || goto staging_failed

javac --release 17 -encoding UTF-8 -cp "%staging%" -d "%staging%" src\yieldgrid\model\*.java src\yieldgrid\interfaces\*.java src\yieldgrid\exception\*.java src\yieldgrid\database\*.java src\yieldgrid\dao\*.java src\yieldgrid\service\*.java src\yieldgrid\util\*.java src\yieldgrid\ui\*.java src\yieldgrid\main\*.java src\yieldgrid\test\*.java
set "result=%errorlevel%"
if not "%result%"=="0" goto compile_failed

set "result=1"
if not exist "bin\" goto publish
ren "bin" "%backup%"
if errorlevel 1 goto replace_failed

:publish
ren "%staging%" "bin"
if errorlevel 1 goto restore
if exist "%backup%\" rd /s /q "%backup%"
echo [SUCCESS] Compilation completed successfully into bin/.
set "result=0"
goto finish

:restore
if not exist "%backup%\" goto replace_failed
ren "%backup%" "bin"
if errorlevel 1 echo [ERROR] Previous build is still available in "%backup%".
goto replace_failed

:replace_failed
echo [ERROR] Could not publish the new build.
rd /s /q "%staging%"
goto finish

:compile_failed
echo [ERROR] Compilation failed. The existing bin directory was not changed.
rd /s /q "%staging%"
goto finish

:staging_failed
echo [ERROR] Could not create a staging directory. The existing bin directory was not changed.
goto finish

:cwd_failed
echo [ERROR] Could not enter the script directory.
goto done

:finish
popd
:done
if /i not "%~1"=="--no-pause" pause
endlocal & exit /b %result%
