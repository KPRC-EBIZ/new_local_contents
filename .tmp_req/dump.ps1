$ErrorActionPreference = 'Stop'
function DumpFn($path, $start, $out, $len) {
  $html = [IO.File]::ReadAllText($path)
  $i = $html.IndexOf($start)
  $s = $html.Substring($i, $len)
  $s = $s -replace ';', ";`n" -replace '\{', "{`n"
  [IO.File]::WriteAllText($out, $s, [Text.UTF8Encoding]::new($false))
}
$root = "c:\Users\강동현\Desktop\강동현\01_웹·서비스 운영\01_요청·개발·개선\Local Contents\261211로컬컨텐츠"
$proj = "c:\Users\강동현\Desktop\workspace\new_local_contents\src\main\resources\branch"
$base = "c:\Users\강동현\Desktop\workspace\new_local_contents\.tmp_req"
DumpFn "$root\광주전라\261209광주 수정.html" 'function bidRow(x,past)' "$base\gj-orig.js" 2200
DumpFn "$proj\orig-gwangju.html" 'function bidRow(x,past)' "$base\gj-proj.js" 2200
DumpFn "$root\대구경북\261209대구 수정.html" "const body=document.getElementById('bid-rows')" "$base\dg-orig.js" 2800
DumpFn "$proj\orig-daegu.html" "const body=document.getElementById('bid-rows')" "$base\dg-proj.js" 2800
DumpFn "$proj\orig-busan.html" 'window.setBusanBids=function' "$base\bs-set.js" 1600
