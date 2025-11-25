@echo off
echo Downloading Apache Maven...
if not exist tools mkdir tools
cd tools

echo Downloading Maven 3.9.6...
powershell -Command "Invoke-WebRequest -Uri 'https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip' -OutFile 'apache-maven-3.9.6-bin.zip'"

echo Extracting Maven...
powershell -Command "Expand-Archive -Path 'apache-maven-3.9.6-bin.zip' -DestinationPath ."

echo Cleaning up...
del apache-maven-3.9.6-bin.zip

echo Maven installation completed!
echo.
echo To run tests, use the following command:
echo   tools\apache-maven-3.9.6\bin\mvn test
echo.
echo Or add Maven to your PATH and run:
echo   mvn test

cd ..