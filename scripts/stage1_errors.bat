@echo off
chcp 65001 > nul
setlocal
rem Этап 1: ошибки в аргументах ассемблера и в тексте программы.
cd /d "%~dp0.."
call run.bat help > nul
if errorlevel 1 exit /b 1
set UVM_BUILT=1

call :show "No arguments"
call :show "Unknown tool" compile examples\spec_test.json
call :show "Missing output path" asm examples\spec_test.json
call :show "Too many arguments" asm examples\spec_test.json out\a.bin out\b.bin
call :show "Unknown option" asm examples\spec_test.json out\a.bin --verbose
call :show "Output equals source" asm examples\spec_test.json examples\spec_test.json
call :show "Source file not found" asm examples\missing.json out\a.bin
call :show "Source is a directory" asm examples out\a.bin
call :show "Output is a directory" asm examples\spec_test.json examples

for %%f in (examples\errors\*.json) do call :show "%%f" asm %%f out\error.bin --test
exit /b 0

:show
echo === %~1 ===
shift
call run.bat %1 %2 %3 %4 %5
echo exit code: %errorlevel%
exit /b 0
