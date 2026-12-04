@echo off
chcp 65001 > nul
setlocal
rem Этап 5: поэлементное побитовое «не» над вектором длины 6, результат — новый вектор.
cd /d "%~dp0.."
call run.bat help > nul
if errorlevel 1 exit /b 1
set UVM_BUILT=1

call :task not_vector examples\not_vector.json 100-111
call :task small examples\vectors\small.json 0-11
call :task bits examples\vectors\bits.json 1000-1015
call :task high examples\vectors\high.json 32762-32773
exit /b 0

:task
echo === %2, addresses %3 ===
call run.bat asm %2 out\%1.bin
if errorlevel 1 exit /b 1
call run.bat vm out\%1.bin out\%1_dump.json %3
if errorlevel 1 exit /b 1
type out\%1_dump.json
exit /b 0
