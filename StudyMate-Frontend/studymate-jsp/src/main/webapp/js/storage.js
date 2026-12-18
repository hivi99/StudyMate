const StudyStore = (() => {
 const KEY="studymate.v1";
 const read=()=>{try{return JSON.parse(localStorage.getItem(KEY))||{};}catch(e){return {};}}
 const write=data=>localStorage.setItem(KEY,JSON.stringify(data));
 const get=()=>read();
 const update=fn=>{const d=read();fn(d);write(d);return d;};
 return {get,update,saveProfile:p=>update(d=>d.profile={...(d.profile||{}),...p}),savePlan:p=>update(d=>d.plan=p),addSession:s=>update(d=>{d.sessions=d.sessions||[];d.sessions.push(s);}),};
})();
