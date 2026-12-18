param(
    [int]$BookId = 1,
    [int]$Requests = 50
)

$Ports = @(8081, 8083, 8084)
$Jobs = @()

for ($i = 0; $i -lt $Requests; $i++) {
    $port = $Ports[$i % $Ports.Length]
    $url = "http://localhost:$port/api/books/$BookId/borrow"
    $Jobs += Start-Job -ScriptBlock {
        param($u)
        try {
            $resp = Invoke-WebRequest -Uri $u -Method Post -UseBasicParsing
            return [int]$resp.StatusCode
        } catch {
            if ($_.Exception.Response) {
                return [int]$_.Exception.Response.StatusCode.value__
            }
            return 0
        }
    } -ArgumentList $url
}

$Results = $Jobs | Wait-Job | Receive-Job
$Jobs | Remove-Job

$Ok = ($Results | Where-Object { $_ -eq 200 }).Count
$Conflict = ($Results | Where-Object { $_ -eq 409 }).Count
$Other = $Requests - $Ok - $Conflict

Write-Host "Total=$Requests | 200=$Ok | 409=$Conflict | Other=$Other"
