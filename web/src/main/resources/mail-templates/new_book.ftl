<div style="font:16px Arial,sans-serif;color:#153b38;background:#f5f4ea;padding:22px;border:1px solid #cedbd6;border-radius:12px;max-width:510px">
  <img src="https://raw.githubusercontent.com/VladPiatachenko/MPF_Labs/lab7-freemaker/web/src/main/resources/static/img/logo.png" alt="BookApp" width="64">
  <h2 style="margin:10px 0;color:#096457">Нова книга в каталозі</h2>
  <p style="font:bold 24px Georgia;margin:8px 0">${title}</p>
  <p>${author} · ${year}</p>
  <#if year?number lt 2000><p style="color:#945813"><b>Раритетне видання!</b></p></#if>
  <p style="border-top:1px solid #cbd4cd;padding-top:12px;font-size:13px">Додано ${added} · Книгозбірня © ${added?substring(0,4)}</p>
</div>
