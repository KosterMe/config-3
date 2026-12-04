@echo off
chcp 65001 > nul
setlocal
rem Этап 2: машинный код программы с тестами из спецификации УВМ.
cd /d "%~dp0.."
call run.bat help > nul
if errorlevel 1 exit /b 1
set UVM_BUILT=1

echo === examples\spec_test.json ===
type examples\spec_test.json
echo --- uvm asm --test ---
call run.bat asm examples\spec_test.json out\spec_test.bin --test
echo exit code: %errorlevel%

echo --- out\spec_test.bin ---
certutil -f -encodehex out\spec_test.bin out\spec_test.hex 4 > nul
type out\spec_test.hex
echo specification: b4 9c 00 0c f7 01 00 00 f9 ac 01 00 00 f0 03
