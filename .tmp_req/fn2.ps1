$ErrorActionPreference = 'Stop'
function Grab($path, $start, $end) {
  $html = [IO.File]::ReadAllText($path)
  $i = $html.IndexOf($start)
  if ($i -lt 0) { throw "missing $start" }
  $j = $html.IndexOf($end, $i + $start.Length)
  if ($j -lt 0) { $j = [Math]::Min($html.Length, $i + 2500) }
  $s = $html.Substring($i, $j - $i)
  return ($s -replace '\s+', '')
}
$root = "c:\Users\강동현\Desktop\강동현\01_웹·서비스 운영\01_요청·개발·개선\Local Contents\261211로컬컨텐츠"
$proj = "c:\Users\강동현\Desktop\workspace\new_local_contents\src\main\resources\branch"
$pairs = @(
  @('gwangju-row', "$root\광주전라\261209광주 수정.html", "$proj\orig-gwangju.html", 'function bidRow(x,past){', 'function renderBids'),
  @('daegu-render', "$root\대구경북\261209대구 수정.html", "$proj\orig-daegu.html", "const body=document.getElementById('bid-rows')", 'document.getElementById(''bid-count'')')
)
foreach ($p in $pairs) {
  $a = Grab $p[1] $p[3] $p[4]
  $b = Grab $p[2] $p[3] $p[4]
  if ($a -eq $b) { Write-Output "$($p[0]) SAME len=$($a.Length)"; continue }
  Write-Output "$($p[0]) DIFF orig=$($a.Length) proj=$($b.Length)"
  $n = [Math]::Min($a.Length, $b.Length)
  $pos = 0
  for ($i=0; $i -lt $n; $i++) { if ($a[$i] -ne $b[$i]) { $pos=$i; break } }
  $s = [Math]::Max(0, $pos-40)
  Write-Output ("ORIG " + $a.Substring($s, [Math]::Min(180, $a.Length-$s)))
  Write-Output ("PROJ " + $b.Substring($s, [Math]::Min(180, $b.Length-$s)))
}
# busan setter snippet
$bus = [IO.File]::ReadAllText("$proj\orig-busan.html")
$i = $bus.IndexOf('window.setBusanBids')
Write-Output '--- setBusanBids has small? ---'
Write-Output ($bus.Substring($i, 900) -match '<br/><small>')
$bind = [IO.File]::ReadAllText("c:\Users\강동현\Desktop\workspace\new_local_contents\src\main\resources\static\js\branch-bids-bind.js")
Write-Output ('bind has small ' + ($bind.Contains('<br/><small>')))
