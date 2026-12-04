@echo off
rem Build and run the UVM tools. All arguments are passed to them.
rem Demo scripts build once and set UVM_BUILT to skip the build.
setlocal
set "ROOT=%~dp0"
if defined UVM_BUILT goto run
javac -encoding UTF-8 -d "%ROOT%out\classes" -sourcepath "%ROOT%src" "%ROOT%src\uvm\Main.java"
if errorlevel 1 exit /b 1
:run
java -cp "%ROOT%out\classes" uvm.Main %*
