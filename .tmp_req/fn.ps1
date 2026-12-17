$ErrorActionPreference = 'Stop'
function Slice($path, $start, $len) {
  $html = [IO.File]::ReadAllText($path)
  $i = $html.IndexOf($start)
  if ($i -lt 0) { return "MISSING $start" }
  return $html.Substring($i, [Math]::Min($len, $html.Length - $i))
}
function Cmp($name, $a, $b, $start, $len) {
  $sa = Slice $a $start $len
  $sb = Slice $b $start $len
  if ($sa -eq $sb) { Write-Output "$name SAME $start"; return }
  $n = [Math]::Min($sa.Length, $sb.Length)
  $pos = 0
  for ($i = 0; $i -lt $n; $i++) { if ($sa[$i] -ne $sb[$i]) { $pos = $i; break } }
  Write-Output "$name DIFF $start at $pos"
  $s = [Math]::Max(0, $pos - 50)
  Write-Output ("ORIG " + (($sa.Substring($s, [Math]::Min(240, $sa.Length-$s))) -replace '\s+',' '))
  Write-Output ("PROJ " + (($sb.Substring($s, [Math]::Min(240, $sb.Length-$s))) -replace '\s+',' '))
}
$root = "c:\Users\강동현\Desktop\강동현\01_웹·서비스 운영\01_요청·개발·개선\Local Contents\261211로컬컨텐츠"
$proj = "c:\Users\강동현\Desktop\workspace\new_local_contents\src\main\resources\branch"
Cmp 'gwangju' "$root\광주전라\261209광주 수정.html" "$proj\orig-gwangju.html" 'function bidRow(x,past)' 1600
Cmp 'daejeon' "$root\대전충청\261210대전 수정.html" "$proj\orig-daejeon.html" "g2-name'><a" 700
Cmp 'daegu' "$root\대구경북\261209대구 수정.html" "$proj\orig-daegu.html" "const body=document.getElementById('bid-rows')" 1800
Cmp 'busan' "$root\부산경남\261209부산 수정.html" "$proj\orig-busan.html" 'class="bname"><a' 180
