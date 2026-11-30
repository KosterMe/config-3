@echo off
rem Build and run the UVM tools. All arguments are passed to them.
setlocal
set "ROOT=%~dp0"
javac -encoding UTF-8 -d "%ROOT%out\classes" -sourcepath "%ROOT%src" "%ROOT%src\uvm\Main.java"
if errorlevel 1 exit /b 1
java -cp "%ROOT%out\classes" uvm.Main %*
