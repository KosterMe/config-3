@echo off
chcp 65001 > nul
setlocal
rem Этап 4: побитовое «не» с сохранением результатов в память.
cd /d "%~dp0.."
call run.bat help > nul
if errorlevel 1 exit /b 1
set UVM_BUILT=1

echo === examples\not_demo.json ===
type examples\not_demo.json
echo --- uvm asm ---
call run.bat asm examples\not_demo.json out\not_demo.bin
if errorlevel 1 exit /b 1
echo --- uvm vm, addresses 0-9 ---
call run.bat vm out\not_demo.bin out\not_demo_dump.json 0-9
if errorlevel 1 exit /b 1
echo --- out\not_demo_dump.json ---
type out\not_demo_dump.json
