// Önce internetten en yeni sürümü alır; internet yoksa, yavaşsa ya da site hata veriyorsa kayıtlı sürümü açar.
const K='pole-position-v3';
self.addEventListener('install',e=>{self.skipWaiting();e.waitUntil(caches.open(K).then(c=>c.addAll(['./','index.html','manifest.webmanifest','icon-192.png','icon-512.png'])))});
self.addEventListener('activate',e=>e.waitUntil(caches.keys().then(l=>Promise.all(l.filter(k=>k!==K).map(k=>caches.delete(k)))).then(()=>clients.claim())));
self.addEventListener('fetch',e=>{
  const u=new URL(e.request.url);
  // Adresinde ? olan istekler (sürüm kontrolü) kaydedilmez, yoksa her kontrolde yeni bir kopya birikir
  if(e.request.method!=='GET'||u.origin!==location.origin||u.search)return;
  const kayitli=()=>caches.match(e.request).then(r=>r||(e.request.mode==='navigate'?caches.match('index.html'):undefined));
  // Yalnızca sağlam yanıt kaydedilir: hata sayfası kayıtlı sürümün üstüne yazılmaz
  const ag=fetch(e.request,{cache:'no-cache'}).then(async r=>{if(r.ok){const c=await caches.open(K);await c.put(e.request,r.clone())}return r});
  e.waitUntil(ag.catch(()=>{}));
  e.respondWith((async()=>{
    // 3 saniyede sağlam yanıt gelmezse kayıtlı sürüm açılır, indirme arkada sürer
    const r=await Promise.race([ag.catch(()=>null),new Promise(c=>setTimeout(c,3000,null))]);
    if(r?.ok)return r;
    return await kayitli()||ag;
  })());
});
