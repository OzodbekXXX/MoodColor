Add-Type -AssemblyName System.Drawing

$basePath = "C:\Users\user\Desktop\MoodColor_Android\app\src\main\res"

$sizes = @{
    "mipmap-mdpi" = 48
    "mipmap-hdpi" = 72
    "mipmap-xhdpi" = 96
    "mipmap-xxhdpi" = 144
    "mipmap-xxxhdpi" = 192
}

foreach ($folder in $sizes.Keys) {
    $size = $sizes[$folder]
    $path = Join-Path $basePath "$folder"
    
    $bmp = New-Object System.Drawing.Bitmap($size, $size)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.SmoothingMode = 'HighQuality'
    $g.Clear([System.Drawing.Color]::FromArgb(102, 126, 234))
    
    $fontSize = [int]($size * 0.5)
    $font = New-Object System.Drawing.Font('Arial', $fontSize, [System.Drawing.FontStyle]::Bold)
    $brush = [System.Drawing.Brushes]::White
    
    $sf = New-Object System.Drawing.StringFormat
    $sf.Alignment = 'Center'
    $sf.LineAlignment = 'Center'
    
    $rect = New-Object System.Drawing.RectangleF(0, 0, $size, $size)
    $g.DrawString('M', $font, $brush, $rect, $sf)
    
    $bmp.Save("$path\ic_launcher.png")
    $bmp.Save("$path\ic_launcher_round.png")
    
    $font.Dispose()
    $bmp.Dispose()
    $g.Dispose()
}

Write-Host "Icons created successfully!"
