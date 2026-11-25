<#
.SYNOPSIS
    在指定时间弹出 Windows 通知（不依赖任何第三方模块）。

.DESCRIPTION
    必须用 Windows PowerShell 5.1（powershell.exe）运行；
    PowerShell 7（pwsh.exe）加载不了这套 WinRT 类型。

.PARAMETER At
    定时时间。支持 "08:30"（今天这个点，已过则顺延到明天）
    或 "2026-11-26 08:30"（具体日期）。留空表示立即弹出。

.EXAMPLE
    powershell.exe -ExecutionPolicy Bypass -File .\reminder.ps1 -At "08:30" -Message "周会马上开始"

.EXAMPLE
    powershell.exe -ExecutionPolicy Bypass -File .\reminder.ps1      # 立即弹一条，用于测试
#>
param(
    [string]$At = "",
    [string]$Title = "会议提醒",
    [string]$Message = "会议即将开始"
)

function Show-Toast {
    param(
        [string]$Title,
        [string]$Message
    )

    # 加载 WinRT 类型
    [Windows.UI.Notifications.ToastNotificationManager, Windows.UI.Notifications, ContentType = WindowsRuntime] | Out-Null
    [Windows.Data.Xml.Dom.XmlDocument, Windows.Data.Xml.Dom.XmlDocument, ContentType = WindowsRuntime] | Out-Null

    $xmlTitle   = [System.Security.SecurityElement]::Escape($Title)
    $xmlMessage = [System.Security.SecurityElement]::Escape($Message)

    # scenario="reminder" 让通知一直留在屏幕上，直到用户处理
    $xml = @"
<toast scenario="reminder">
  <visual>
    <binding template="ToastGeneric">
      <text>$xmlTitle</text>
      <text>$xmlMessage</text>
    </binding>
  </visual>
  <audio src="ms-winsoundevent:Notification.Reminder" />
</toast>
"@

    $doc = New-Object Windows.Data.Xml.Dom.XmlDocument
    $doc.LoadXml($xml)

    # 借用 Windows PowerShell 的 AppUserModelID，否则通知不会出现在通知中心
    $appId = '{1AC14E77-02E7-4E5D-B744-2EB1AE5198B7}\WindowsPowerShell\v1.0\powershell.exe'
    [Windows.UI.Notifications.ToastNotificationManager]::CreateToastNotifier($appId).Show(
        [Windows.UI.Notifications.ToastNotification]::new($doc)
    )
}

function Get-TargetTime {
    param([string]$Text)

    $now = Get-Date

    if ($Text -match '^\d{1,2}:\d{2}$') {
        # "08:30" —— 取今天这个时间，已过点则顺延到明天
        $target = $now.Date.Add([timespan]::Parse($Text))
        if ($target -le $now) { $target = $target.AddDays(1) }
        return $target
    }

    # 其他写法交给标准日期解析，例如 "2026-11-26 08:30"
    return [datetime]::Parse($Text)
}

if ($At) {
    $target = Get-TargetTime $At

    # 分段睡：电脑休眠/唤醒或手动改时间后，醒来会重新核对真实时间
    while ((Get-Date) -lt $target) {
        $left = [int][math]::Max(1, [math]::Min(30, ($target - (Get-Date)).TotalSeconds))
        Start-Sleep -Seconds $left
    }
}

Show-Toast -Title $Title -Message $Message
