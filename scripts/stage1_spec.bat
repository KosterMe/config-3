@echo off
chcp 65001 > nul
setlocal
rem Этап 1: программа с тестами из спецификации УВМ и её промежуточное представление.
cd /d "%~dp0.."

echo === examples\spec_test.json ===
type examples\spec_test.json
echo --- uvm asm --test ---
call run.bat asm examples\spec_test.json out\spec_test.bin --test
echo exit code: %errorlevel%
