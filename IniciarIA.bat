@echo off
cd /d "%~dp0"
title Lunae · IA Clasificador de Intenciones
color 0F
cls

echo.
echo  ╔══════════════════════════════════════════════════════╗
echo  ║          Lunae · Clasificador de Intenciones         ║
echo  ║          UTP · Algoritmos y Estructuras de Datos     ║
echo  ╚══════════════════════════════════════════════════════╝
echo.
echo  Elige como quieres usar la IA:
echo.
echo    [1]  Ventana grafica  (interfaz con barra de busqueda)
echo    [2]  Consola          (modo texto en esta ventana)
echo    [3]  Salir
echo.
set /p opcion="  Tu eleccion (1, 2 o 3): "

if "%opcion%"=="1" goto VENTANA
if "%opcion%"=="2" goto CONSOLA
if "%opcion%"=="3" goto FIN

echo  Opcion no valida. Volviendo a empezar...
timeout /t 2 >nul
call "%~f0"
goto FIN

:VENTANA
cls
echo.
echo  Abriendo interfaz grafica...
echo.
java -jar transformer-ds.jar ventana --modelo resultados\modelo.tds
goto FIN

:CONSOLA
cls
echo.
java -jar transformer-ds.jar consola --ds alumno
pause
goto FIN

:FIN
exit
