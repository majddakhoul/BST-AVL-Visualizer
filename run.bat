@echo off
REM Compiles and launches the BST & AVL Tree Visualizer.
REM Requires a JDK (javac + java) on your PATH -- JDK 8 or newer.
cd /d "%~dp0"
if not exist bin mkdir bin

echo Compiling...
dir /s /b src\*.java > sources.txt
javac -d bin @sources.txt
if errorlevel 1 goto :eof
del sources.txt

echo Launching...
java -cp bin Main
