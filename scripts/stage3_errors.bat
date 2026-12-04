@echo off
chcp 65001 > nul
setlocal
rem Этап 3: ошибки в аргументах интерпретатора, в машинном коде и при выполнении.
cd /d "%~dp0.."
call run.bat help > nul
if errorlevel 1 exit /b 1
set UVM_BUILT=1

call run.bat asm examples\copy_array.json out\copy_array.bin > nul
if errorlevel 1 exit /b 1
call :show "Missing dump path" vm out\copy_array.bin
call :show "Missing address range" vm out\copy_array.bin out\dump.json
call :show "Too many arguments" vm out\copy_array.bin out\dump.json 0-1 2-3
call :show "Dump equals program" vm out\copy_array.bin out\copy_array.bin 0-1
call :show "Invalid range format" vm out\copy_array.bin out\dump.json 10..24
call :show "Start greater than end" vm out\copy_array.bin out\dump.json 24-10
call :show "Range outside memory" vm out\copy_array.bin out\dump.json 0-65536
call :show "Program file not found" vm out\missing.bin out\dump.json 0-1
call :show "Dump path is a directory" vm out\copy_array.bin examples 0-1

call :binary bad_opcode "b4 9c 00 63"
call :show "Unknown opcode: b4 9c 00 63" vm out\bad_opcode.bin out\dump.json 0-1
call :binary truncated "0c f7"
call :show "Truncated command: 0c f7" vm out\truncated.bin out\dump.json 0-1
call :binary unused_bits "b4 9c 80"
call :show "Unused bits are set: b4 9c 80" vm out\unused_bits.bin out\dump.json 0-1

for %%f in (examples\runtime_errors\*.json) do call :runtime %%f
exit /b 0

:binary
(echo %~2)> out\%1.hex
certutil -f -decodehex out\%1.hex out\%1.bin > nul
exit /b 0

:runtime
call run.bat asm %1 out\runtime.bin > nul
call :show "%~1" vm out\runtime.bin out\dump.json 0-1
exit /b 0

:show
echo === %~1 ===
shift
call run.bat %1 %2 %3 %4 %5
echo exit code: %errorlevel%
exit /b 0
