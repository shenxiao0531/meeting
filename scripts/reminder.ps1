param(
  [Parameter(Mandatory=$true,position=0)][Double]$Minute,
  [Parameter(Mandatory=$true,position=1)][String]$Account
)

Start-Sleep -Seconds ($Minute*60-3)
Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing

$notifyIcon =New-Object System.Windows.Forms.NotifyIcon
$notifyIcon.Icon = [System.Drawing.SystemIcons]::Information
$notifyIcon.BalloonTipIcon = [System.Windows.Forms.ToolTipIcon]::Info
$notifyIcon.BalloonTipTitle = "会议提醒"
$notifyIcon.BalloonTipText = "您有一个会议已经开启！"
$notifyIcon.Visible = $true
$notifyIcon.ShowBalloonTip(5000)
$mysql="C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
& $mysql -u root -p053107 --default-character-set=utf8mb4 -D MEETING -e "DELETE FROM RESERVE WHERE ACCOUNT='$Account';"
if ($LASTEXITCODE -ne 0) {
  Write-Error "数据库清理失败，exit=$LASTEXITCODE"
}

Start-Sleep  -Seconds 6
$notifyIcon.Dispose()