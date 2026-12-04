@echo off
chcp 65001 > nul
setlocal
rem Этап 3: программа копирования массива с адресов 10..14 на адреса 20..24.
cd /d "%~dp0.."
call run.bat help > nul
if errorlevel 1 exit /b 1
set UVM_BUILT=1

echo === examples\copy_array.json ===
type examples\copy_array.json
echo --- uvm asm ---
call run.bat asm examples\copy_array.json out\copy_array.bin
if errorlevel 1 exit /b 1
echo --- uvm vm, addresses 10-24 ---
call run.bat vm out\copy_array.bin out\copy_array_dump.json 10-24
if errorlevel 1 exit /b 1
echo --- out\copy_array_dump.json ---
type out\copy_array_dump.json
