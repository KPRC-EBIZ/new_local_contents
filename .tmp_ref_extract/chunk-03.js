/* 2026-11-16 수정: 전월 대비 화살표 옆에 상승세·하락세·보합세 표시 */
(function(){
  const arrowOnly=mainSpark;
  mainSpark=function(v,c){const d=v.at(-1)-v.at(-2);const t=d>0?'상승세':d<0?'하락세':'보합세';const cls=d>0?'t-up':d<0?'t-down':'t-flat';return `<span class="trendcell ${cls}">${arrowOnly(v,c)}<em>${t}</em></span>`};
  const st=document.createElement('style');st.textContent=`.material-visual .regionline{grid-template-columns:1fr 1.2fr 78px}.trendcell{display:flex;flex-direction:column;align-items:center;gap:1px;line-height:1.2}.trendcell svg{height:30px}.trendcell em{font-style:normal;font-size:13px;font-weight:700;white-space:nowrap}.trendcell.t-up em{color:#d83e48}.trendcell.t-down em{color:#2468c5}.trendcell.t-flat em{color:#6b7689}`;document.head.appendChild(st);
  if(typeof route==='function')route();
})();
