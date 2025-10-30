@echo off
REM Grocery Inventory Manager - compile and run, keep window open
SETLOCAL
echo Checking for javac...
javac -version >nul 2>&1
IF %ERRORLEVEL% NEQ 0 (
    echo ERROR: javac not found. Install JDK and add to PATH.
    pause
    exit /b 1
)

echo Compiling Java sources...
if not exist out mkdir out
javac -d out src\app\*.java 2>compile_errors.txt
IF %ERRORLEVEL% NEQ 0 (
    echo Compilation failed. See compile_errors.txt below.
    type compile_errors.txt
    pause
    exit /b 1
)
del compile_errors.txt 2>nul

echo Running Grocery Inventory Manager...
cd out
java app.GroceryUI
cd ..
echo Application exited.
pause
ENDLOCAL
