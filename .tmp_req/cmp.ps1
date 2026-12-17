$ErrorActionPreference = 'Stop'
function StyleRules($path, $pat) {
  $html = [IO.File]::ReadAllText($path)
  $rules = New-Object System.Collections.Generic.List[string]
  foreach ($sm in [regex]::Matches($html, '(?is)<style[^>]*>(.*?)</style>')) {
    foreach ($m in [regex]::Matches($sm.Groups[1].Value, '[^{}]+\{[^{}]*\}')) {
      $s = ($m.Value -replace '\s+', ' ').Trim()
      if ($s -match $pat) { $rules.Add($s) }
    }
  }
  return $rules
}
function Show-Diff($label, $aPath, $bPath, $pat) {
  $a = StyleRules $aPath $pat
  $b = StyleRules $bPath $pat
  $setA = [System.Collections.Generic.HashSet[string]]::new([string[]]$a)
  $setB = [System.Collections.Generic.HashSet[string]]::new([string[]]$b)
  Write-Output "==== $label ref=$($a.Count) proj=$($b.Count) ===="
  foreach ($x in $a) { if (-not $setB.Contains($x)) { Write-Output ("ORIG " + $x.Substring(0, [Math]::Min(420, $x.Length))); Write-Output '---' } }
  foreach ($x in $b) { if (-not $setA.Contains($x)) { Write-Output ("PROJ " + $x.Substring(0, [Math]::Min(420, $x.Length))); Write-Output '---' } }
}
$root = "c:\Users\강동현\Desktop\강동현\01_웹·서비스 운영\01_요청·개발·개선\Local Contents\261211로컬컨텐츠"
$proj = "c:\Users\강동현\Desktop\workspace\new_local_contents\src\main\resources\branch"
Show-Diff 'busan' "$root\부산경남\261209부산 수정.html" "$proj\orig-busan.html" 'bidnew|bidlist|bidtabs|orgbadge|bstat|bopen|morebtn|bidpanel|bidtop'
Show-Diff 'daegu' "$root\대구경북\261209대구 수정.html" "$proj\orig-daegu.html" 'bid-table|bid-doc|bid-title|bid-src|bid-toolbar|bid-filters'
Show-Diff 'gwangju' "$root\광주전라\261209광주 수정.html" "$proj\orig-gwangju.html" 'gb-row|gb-main|bid-table|gb-link|gb-tag|gb-dates'
Show-Diff 'daejeon' "$root\대전충청\261210대전 수정.html" "$proj\orig-daejeon.html" 'g2-table|g2-row|g2-badge|g2-name|g2-open'
