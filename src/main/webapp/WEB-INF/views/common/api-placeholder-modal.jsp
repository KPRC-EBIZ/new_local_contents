<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<div id="kprc-api-modal" class="kprc-api-modal" hidden role="dialog" aria-modal="true" aria-labelledby="kprc-api-modal-title">
  <div class="kprc-api-modal-card">
    <h2 id="kprc-api-modal-title">현재 API 연동 전입니다.</h2>
    <button type="button" data-api-close>확인</button>
  </div>
</div>
<style>
  .kprc-api-modal{position:fixed;inset:0;z-index:4000;display:none;align-items:center;justify-content:center;background:rgba(8,18,32,.45);padding:24px}
  .kprc-api-modal.is-open{display:flex}
  .kprc-api-modal-card{width:min(420px,100%);background:#fff;color:#14233a;border-radius:14px;padding:28px 24px 22px;box-shadow:0 18px 50px rgba(8,18,32,.28);text-align:center}
  .kprc-api-modal-card h2{margin:0 0 18px;font-size:20px;font-weight:700;line-height:1.45}
  .kprc-api-modal-card button{min-width:96px;height:42px;border:0;border-radius:8px;background:#0D2546;color:#fff;font:inherit;font-weight:700;cursor:pointer}
</style>
