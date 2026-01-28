## Getting Started

1. Reminder to replace javafx17_folder_path to where you downloaded your javafx17

2. Download Javafx at this link
https://gluonhq.com/products/javafx/

3. Make sure to pick javafx17

Compile the source java
javac -d bin --module-path \<javafx17_folder_path\>\lib --add-modules javafx.controls -sourcepath src src\App.java

Run the compiled jfx
java -cp bin --module-path \<javafx17_folder_path\>\lib --add-modules javafx.controls App

Example path for javafx17_folder_path: "D:\Javafx 17\openjfx-17.0.12_windows-x64_bin-sdk\javafx-sdk-17.0.12\lib" 