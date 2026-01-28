$JAVAFX_PATH = "D:\Javafx 17\openjfx-17.0.12_windows-x64_bin-sdk\javafx-sdk-17.0.12\lib"

Write-Host "Compiling..." -ForegroundColor Yellow
javac -d bin --module-path $JAVAFX_PATH --add-modules javafx.controls -sourcepath src src\App.java

if ($LASTEXITCODE -eq 0) {
    Write-Host "Compilation successful! Running..." -ForegroundColor Green
    java -cp bin --module-path $JAVAFX_PATH --add-modules javafx.controls App
} else {
    Write-Host "Compilation failed!" -ForegroundColor Red
}
