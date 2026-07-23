# Create out directory if it doesn't exist
if (!(Test-Path -Path "out")) {
    New-Item -ItemType Directory -Path "out"
}

# Find all Java files
$javaFiles = Get-ChildItem -Path "src" -Filter "*.java" -Recurse | ForEach-Object { $_.FullName }

if ($javaFiles.Count -eq 0) {
    Write-Host "No Java files found to compile."
    exit 1
}

Write-Host "Compiling $($javaFiles.Count) Java files..."

# Run javac with JavaFX module path and mysql connector jar in classpath
javac --module-path "lib/javafx-sdk-26.0.1/lib" --add-modules javafx.controls,javafx.fxml -d out -cp "lib/mysql-connector-j-9.1.0.jar;src" $javaFiles

if ($LASTEXITCODE -eq 0) {
    Write-Host "Compilation successful!"
    
    # Copy resources to out directory
    if (Test-Path -Path "src/resources") {
        Write-Host "Copying resources to build output..."
        
        # Ensure out/resources directory exists
        if (!(Test-Path -Path "out/resources")) {
            New-Item -ItemType Directory -Path "out/resources" -Force
        }
        
        # Copy resource contents recursively
        Copy-Item -Path "src/resources\*" -Destination "out/resources" -Recurse -Force
        Write-Host "Resources copied successfully."
    }
} else {
    Write-Host "Compilation failed with exit code $LASTEXITCODE"
}
