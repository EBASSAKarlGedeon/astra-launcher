const $=s=>document.querySelector(s), main=$('main'), article=$('article')
const paths={
 wifi:'M2 8Q12 0 22 8M5 12Q12 6 19 12M8 16Q12 12 16 16M12 19h.1',
 gear:'M9 4l1-2h4l1 2 2 1 2-.2 2 3-1 2v4l1 2-2 3-2-.2-2 1-1 2h-4l-1-2-2-1-2 .2-2-3 1-2v-4L3 8l2-3 2 .2Z M16 12a4 4 0 1 1-8 0 4 4 0 1 1 8 0',
 tv:'M2 4h20v14H2zM8 21h8M10 9l4 2-4 2Z',
 hdmi:'M2 7h20v6l-4 4H6l-4-4ZM7 11h10',
 cast:'M2 5h20v14h-7M2 10a9 9 0 0 1 9 9M2 14a5 5 0 0 1 5 5M2 18v1',
 folder:'M2 6V4h8l2 3h10v13H2ZM3 10h18',
 grid:'M3 3h7v7H3ZM14 3h7v7h-7ZM3 14h7v7H3ZM14 14h7v7h-7Z',
 back:'M10 5l-7 7 7 7M3 12h18',
 globe:'M22 12a10 10 0 1 1-20 0 10 10 0 1 1 20 0M2 12h20M12 2q-9 10 0 20 9-10 0-20'
}
const icon=k=>'<svg aria-hidden="true" viewBox="0 0 24 24"><path d="'+paths[k]+'"/></svg>'
const logo=p=>'<svg aria-hidden="true" viewBox="0 0 24 24" style="stroke:none">'+p+'</svg>'
const tiles=[
['YouTube','youtube','<b>▶</b>YouTube'],['Netflix','netflix','<span>NETFLIX</span>'],
['WeTV','wetv',logo('<path fill="#33efa4" d="M2 1L23 12 2 23Z"/><path fill="#ffcf32" d="M4 4L20 12 4 20Z"/><path fill="#fff" d="M7 7L16 12 7 17Z"/>')+'WeTV'],
['Spotify','music',logo('<circle cx="12" cy="12" r="12" fill="#101512"/><path stroke="#1ed760" stroke-width="2" d="M5 8Q12 6 19 9M6 12Q12 10 18 13M7 16Q11 14 16 17"/>')+'Spotify'],
['VLC','vlc',logo('<path fill="white" d="M10 1h4l1 5H9ZM8 9h8l2 5H6ZM5 17h14l3 5H2Z"/>')+'VLC'],
['Play Store','play',logo('<path fill="#35c3ff" d="M2 1L14 12 2 23Z"/><path fill="#36df94" d="M2 1L18 9 13 12Z"/><path fill="#ff525d" d="M2 23L18 15 13 12Z"/><path fill="#ffd348" d="M13 12L17 8.5 23 12 17 15.5Z"/>')+'Play Store']]
let en=false,view=0,previous=0,last=0
const tr=(fr,eng)=>en?eng:fr
function clock(){
 const now=new Date()
 $('time').textContent=now.toTimeString().slice(0,5)
 $('#date').textContent=now.toLocaleDateString(en?'en-GB':'fr-FR',{weekday:'long',day:'numeric',month:'long'})
}
function button(parent,name,html,action,style=''){
 const b=document.createElement('button')
 b.className=style;b.innerHTML=html;b.setAttribute('aria-label',name);b.onclick=action;parent.appendChild(b)
}
function row(){
 const r=document.createElement('div');r.className='row';article.appendChild(r);return r
}
function group(items){
 const r=row()
 items.forEach(([name,k,action])=>button(r,name,icon(k)+name,action||(()=>preview(name)),'quick'))
}
function preview(name){
 last=[...article.querySelectorAll('button')].indexOf(document.activeElement)
 previous=view;render(4,0,name)
}
function render(n,focus=0,title=''){
 view=n;main.className=n?'sub':'';document.documentElement.lang=en?'en':'fr';clock()
 const labels=en?['Home','Apps','Inputs','Settings']:['Accueil','Applications','Sources','Paramètres']
 $('nav').innerHTML='';$('aside').innerHTML=icon('wifi')
 labels.forEach((label,i)=>button($(i===3?'aside':'nav'),label,i===3?icon('gear'):label,()=>render(i),n===i?'active':''))
 const tv=[tr('TV en direct','Live TV'),'tv'], files=[tr('Mes fichiers','My files'),'folder'],cast=['Miracast','cast']
 article.innerHTML='<h2>'+(title||labels[n]||'')+'</h2>'
 if(n<2){
 if(!n)$('h2').textContent=tr('Mes favoris','Favorites')
 const r=row()
 tiles.forEach(([name,k,html])=>button(r,name,html,()=>preview(name),k))
 if(!n)article.insertAdjacentHTML('beforeend','<h2>'+tr('Accès rapide','Quick access')+'</h2>')
 group(n?[files,cast,[tr('Navigateur','Browser'),'globe'],['EShare','cast'],['TV Check','tv']]:[tv,['HDMI 1','hdmi'],['HDMI 2','hdmi'],cast,files])
 }else if(n===2)group([tv,['HDMI 1','hdmi'],['HDMI 2','hdmi'],['AV','tv']])
 else if(n===3)group([[tr('Langue · Français','Language · English'),'globe',()=>{en=!en;render(3)}],[tr('Retour','Back'),'back',()=>render(0)]])
 else{
 article.insertAdjacentHTML('beforeend','<p>'+tr('Aperçu uniquement. La version Android ouvrira cette application ou cette source sur le téléviseur.','Preview only. The Android launcher will open this app or input on the TV.')+'</p>')
 group([[tr('Retour','Back'),'back',back]])
 }
 article.querySelectorAll('button')[Math.max(0,focus)].focus()
}
function back(){view===4?render(previous,last):render(0)}
document.addEventListener('keydown',e=>{
 if(['Escape','Backspace','BrowserBack'].includes(e.key)){e.preventDefault();back();return}
 if(!e.key.startsWith('Arrow'))return
 e.preventDefault()
 const rows=[...document.querySelectorAll('header,.row')].map(r=>[...r.querySelectorAll('button')])
 const i=rows.findIndex(r=>r.includes(document.activeElement))
 if(i<0)return rows[1][0].focus()
 const j=rows[i].indexOf(document.activeElement)
 const r=rows[i+({ArrowUp:-1,ArrowDown:1}[e.key]||0)]
 if(r)r[Math.max(0,Math.min(r.length-1,j+({ArrowLeft:-1,ArrowRight:1}[e.key]||0)))].focus()
})
render(0);setInterval(clock,30000)
