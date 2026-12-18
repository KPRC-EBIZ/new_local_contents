/* 모바일 카드뉴스·광고. 좌우로 쓸면 이전·다음으로 넘긴다. */
(function(){let sx=0,sy=0,vp=null;
document.addEventListener('touchstart',e=>{vp=e.target.closest('.viewport');if(!vp)return;sx=e.touches[0].clientX;sy=e.touches[0].clientY;},{passive:true});
document.addEventListener('touchend',e=>{if(!vp)return;const t=e.changedTouches[0],dx=t.clientX-sx,dy=t.clientY-sy;const root=vp.closest('#cardnews,#adsec,.cn');vp=null;
 if(!root||Math.abs(dx)<40||Math.abs(dx)<Math.abs(dy))return;const b=root.querySelector('[data-act="'+(dx<0?'next':'prev')+'"]');if(b){b.click();}},{passive:true});
})();
