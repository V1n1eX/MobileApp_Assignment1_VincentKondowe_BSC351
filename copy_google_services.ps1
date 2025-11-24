# Helper: copy google-services.json from Downloads to app/ if found
$downloadPaths = @(
    "$env:USERPROFILE\Downloads",
    "$env:USERPROFILE\My Downloads",
)
$found = $null
foreach ($p in $downloadPaths) {
    $src = Join-Path $p 'google-services.json'
    if (Test-Path $src) { $found = $src; break }
}
if (-not $found) {
    Write-Output "google-services.json not found in Downloads. Please download it from Firebase console and place it in the app/ folder."
    exit 1
}
$dest = Join-Path (Join-Path $PWD 'app') 'google-services.json'
Copy-Item -Path $found -Destination $dest -Force
Write-Output "Copied $found to $dest"
Write-Output "Now run: .\gradlew.bat clean assembleDebug && .\gradlew.bat installDebug"