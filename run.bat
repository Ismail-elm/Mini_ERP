@echo off
setlocal

set H2_JAR=
for %%f in (lib\h2*.jar) do set H2_JAR=%%f

if "%H2_JAR%"=="" (
    echo ERREUR : H2 jar introuvable dans .\lib\
    echo Telechargez-le depuis : https://h2database.com/html/download.html
    pause
    exit /b 1
)

if not exist out mkdir out
if not exist data mkdir data

echo Compilation...
for /r src %%f in (*.java) do echo %%f >> sources.txt
javac -cp "%H2_JAR%" -d out @sources.txt
del sources.txt

echo Lancement...
java -cp "out;%H2_JAR%" erp.cli.Main

endlocal