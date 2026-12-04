const C='aegis-v7',F=['./','index.html','privacy.html','manifest.json','icon-192.png','icon-512.png','icon-maskable.png','icon-180.png','icon-144.png','favicon-32.png'];
self.addEventListener('install',e=>{e.waitUntil(caches.open(C).then(c=>c.addAll(F)));self.skipWaiting()});
self.addEventListener('activate',e=>{e.waitUntil(caches.keys().then(k=>Promise.all(k.filter(x=>x!==C).map(x=>caches.delete(x)))).then(()=>self.clients.claim()))});
self.addEventListener('fetch',e=>{const q=e.request;if(q.method!=='GET'||new URL(q.url).origin!==location.origin)return;
if(q.mode==='navigate'){e.respondWith(fetch(q).then(r=>{const k=r.clone();caches.open(C).then(c=>c.put(q,k));return r}).catch(()=>caches.match(q).then(r=>r||caches.match('index.html'))));return}
e.respondWith(caches.match(q).then(r=>r||fetch(q)))});
