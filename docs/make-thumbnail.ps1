# Membuat thumbnail showcase SIRELA 1200 x 630 tanpa dependensi eksternal.
# Jalankan dari akar proyek:
#   powershell -ExecutionPolicy Bypass -File docs/make-thumbnail.ps1

Add-Type -AssemblyName System.Drawing

$Width = 1200
$Height = 630
$Output = Join-Path $PSScriptRoot 'thumbnail-sirela.png'

$bmp = New-Object System.Drawing.Bitmap($Width, $Height)
$g = [System.Drawing.Graphics]::FromImage($bmp)
$g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
$g.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::AntiAliasGridFit
$g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic

function New-RoundedPath([float]$x, [float]$y, [float]$w, [float]$h, [float]$r) {
    $path = New-Object System.Drawing.Drawing2D.GraphicsPath
    $d = $r * 2
    $path.AddArc($x, $y, $d, $d, 180, 90)
    $path.AddArc($x + $w - $d, $y, $d, $d, 270, 90)
    $path.AddArc($x + $w - $d, $y + $h - $d, $d, $d, 0, 90)
    $path.AddArc($x, $y + $h - $d, $d, $d, 90, 90)
    $path.CloseFigure()
    return $path
}

# Latar gradien hijau gelap.
$bgRect = New-Object System.Drawing.Rectangle(0, 0, $Width, $Height)
$bgBrush = New-Object System.Drawing.Drawing2D.LinearGradientBrush(
    $bgRect,
    [System.Drawing.Color]::FromArgb(255, 6, 32, 24),
    [System.Drawing.Color]::FromArgb(255, 12, 74, 52),
    35.0)
$g.FillRectangle($bgBrush, $bgRect)

# Garis lapangan halus.
$linePen = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(35, 255, 255, 255), 2)
$g.DrawEllipse($linePen, 830, -190, 560, 560)
$g.DrawEllipse($linePen, 700, 300, 700, 700)
$g.DrawLine($linePen, 0, 500, 1200, 500)

# Panel kiri.
$accentBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(255, 52, 211, 153))
$g.FillRectangle($accentBrush, 72, 150, 8, 210)

$fontTitle = New-Object System.Drawing.Font('Segoe UI', 78, [System.Drawing.FontStyle]::Bold)
$fontSubtitle = New-Object System.Drawing.Font('Segoe UI', 24, [System.Drawing.FontStyle]::Regular)
$fontTag = New-Object System.Drawing.Font('Segoe UI', 16, [System.Drawing.FontStyle]::Bold)
$fontSmall = New-Object System.Drawing.Font('Segoe UI', 15, [System.Drawing.FontStyle]::Regular)

$white = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::White)
$muted = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(255, 190, 220, 208))
$darkText = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(255, 20, 45, 36))

$g.DrawString('SIRELA', $fontTitle, $white, 100, 128)
$g.DrawString('Sistem Informasi Reservasi', $fontSubtitle, $muted, 104, 250)
$g.DrawString('Lapangan Futsal', $fontSubtitle, $muted, 104, 288)

# Chip teknologi.
$chipY = 372
$chips = @('Java 17', 'Swing', 'MySQL', '40 Tests')
$x = 104
foreach ($chip in $chips) {
    $size = $g.MeasureString($chip, $fontTag)
    $w = $size.Width + 34
    $path = New-RoundedPath $x $chipY $w 42 21
    $chipBg = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(45, 255, 255, 255))
    $g.FillPath($chipBg, $path)
    $chipPen = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(90, 110, 231, 183), 1)
    $g.DrawPath($chipPen, $path)
    $g.DrawString($chip, $fontTag, $white, ($x + 17), ($chipY + 9))
    $x += $w + 12
}

$g.DrawString('Admin reservasi, cek bentrok, dan ekspor CSV', $fontSmall, $muted, 104, 462)

# Mockup dashboard di kanan.
$cardX = 620
$cardY = 118
$cardW = 520
$cardH = 400
$shadowPath = New-RoundedPath ($cardX + 10) ($cardY + 14) $cardW $cardH 24
$shadowBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(80, 0, 0, 0))
$g.FillPath($shadowBrush, $shadowPath)

$cardPath = New-RoundedPath $cardX $cardY $cardW $cardH 24
$cardBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(255, 248, 252, 250))
$g.FillPath($cardBrush, $cardPath)

# Header dashboard.
$headerPath = New-RoundedPath $cardX $cardY $cardW 72 24
$headerBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(255, 16, 94, 66))
$g.FillPath($headerBrush, $headerPath)
$g.FillRectangle($headerBrush, $cardX, ($cardY + 48), $cardW, 24)

$fontCardTitle = New-Object System.Drawing.Font('Segoe UI', 20, [System.Drawing.FontStyle]::Bold)
$fontCardSmall = New-Object System.Drawing.Font('Segoe UI', 13, [System.Drawing.FontStyle]::Regular)
$fontCardRow = New-Object System.Drawing.Font('Segoe UI', 12, [System.Drawing.FontStyle]::Regular)
$g.DrawString('Jadwal Harian', $fontCardTitle, $white, ($cardX + 24), ($cardY + 20))

# Kolom tabel.
$colX = @(($cardX + 24), ($cardX + 118), ($cardX + 238), ($cardX + 360))
$headers = @('Jam', 'Lapangan', 'Pelanggan', 'Status')
for ($i = 0; $i -lt $headers.Count; $i++) {
    $g.DrawString($headers[$i], $fontCardSmall, $darkText, $colX[$i], ($cardY + 92))
}
$dividerPen = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(40, 20, 45, 36), 1)
$g.DrawLine($dividerPen, ($cardX + 24), ($cardY + 116), ($cardX + $cardW - 24), ($cardY + 116))

$rows = @(
    @('08:00-10:00', 'Lapangan A', 'Dewi Lestari', 'Dikonfirmasi'),
    @('08:00-10:00', 'Lapangan B', 'Perawatan', 'Blokir'),
    @('10:00-12:00', 'Lapangan B', 'Rizky Pratama', 'Menunggu'),
    @('13:00-15:00', 'Lapangan C', 'Budi Santoso', 'Dikonfirmasi'),
    @('16:00-18:00', 'Lapangan A', 'Sari Dewi', 'Menunggu')
)
$rowY = $cardY + 132
foreach ($row in $rows) {
    $g.FillRectangle((New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(255, 255, 255, 255))), ($cardX + 14), ($rowY - 6), ($cardW - 28), 48)
    for ($c = 0; $c -lt 4; $c++) {
        $text = $row[$c]
        $brush = $darkText
        if ($c -eq 3) {
            if ($text -eq 'Dikonfirmasi') { $brush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(255, 4, 120, 87)) }
            elseif ($text -eq 'Menunggu') { $brush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(255, 180, 83, 9)) }
            else { $brush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(255, 180, 35, 24)) }
        }
        $g.DrawString($text, $fontCardRow, $brush, $colX[$c], $rowY)
    }
    $g.DrawLine($dividerPen, ($cardX + 24), ($rowY + 42), ($cardX + $cardW - 24), ($rowY + 42))
    $rowY += 52
}

# Footer kecil.
$fontFooter = New-Object System.Drawing.Font('Segoe UI', 14, [System.Drawing.FontStyle]::Regular)
$g.DrawString('github.com/katapirmaniniaja/SIMANTAP', $fontFooter, $muted, 100, 552)

# Simpan.
$bmp.Save($Output, [System.Drawing.Imaging.ImageFormat]::Png)
$g.Dispose()
$bmp.Dispose()

Write-Output "Thumbnail dibuat: $Output"
