param(
  [Parameter(Mandatory=$true)]
  [Double] $Minute
)

Start-Sleep -Seconds ($Minute*60)
Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing

$notifyIcon =New-Object System.Windows.Forms.NotifyIcon
$notifyIcon.Icon = [System.Drawing.SystemIcons]::Information
$notifyIcon.BalloonTipIcon = [System.Windows.Forms.ToolTipIcon]::Info
$notifyIcon.BalloonTipTitle = "会议提醒"
$notifyIcon.BalloonTipText = "您有一个会议已经开启！"
$notifyIcon.Visible = $true
$notifyIcon.ShowBalloonTip(5000)

Start-Sleep  -Seconds 6
$notifyIcon.Dispose()