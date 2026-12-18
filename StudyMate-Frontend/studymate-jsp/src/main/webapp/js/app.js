(() => {
 const $=id=>document.getElementById(id);
 const today=()=>new Intl.DateTimeFormat("en-CA",{timeZone:"Asia/Kolkata"}).format(new Date());
 const fmtDate=s=>new Date(s+"T00:00:00").toLocaleDateString(undefined,{day:"numeric",month:"short"});
 const TECH_LOGOS={
  pomodoro:'<svg class="tech-logo" aria-hidden="true"><use href="#t-pomodoro"/></svg>',
  feynman:'<svg class="tech-logo" aria-hidden="true"><use href="#t-feynman"/></svg>',
  active:'<svg class="tech-logo" aria-hidden="true"><use href="#t-active"/></svg>',
  spaced:'<svg class="tech-logo" aria-hidden="true"><use href="#t-spaced"/></svg>',
  cornell:'<svg class="tech-logo" aria-hidden="true"><use href="#t-cornell"/></svg>'
 };

 let techniquesMap={};

 async function loadTechniques(){
  const list=await StudyApi.getTechniques();
  const map={};
  (list||[]).forEach(t=>{
   map[t.code]={
    code:t.code,
    name:t.name,
    description:t.description,
    icon:TECH_LOGOS[t.code]||"",
    steps:(t.steps||[]).map(s=>({
     title:s.title,
     desc:s.description,
     mins:s.minutes,
     notes:s.notesEnabled
    }))
   };
  });
  techniquesMap=map;
  return map;
 }

 function formatApiError(err){
  if(err&&err.fieldErrors){
   const first=Object.values(err.fieldErrors)[0];
   if(first)return first;
  }
  return (err&&err.message)||"Something went wrong. Please try again.";
 }

 function escapeHtml(str){
  return String(str||"").replace(/[&<>"']/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));
 }

 function downloadMarkdown(filename, content){
  const blob=new Blob([content],{type:"text/markdown;charset=utf-8"});
  const url=URL.createObjectURL(blob);
  const a=document.createElement("a");
  a.href=url;a.download=filename;
  document.body.append(a);a.click();a.remove();
  setTimeout(()=>URL.revokeObjectURL(url),1000);
 }

 async function downloadSessionPdf(payload, filename){
  const blob=await StudyApi.exportPdf(payload);
  const url=URL.createObjectURL(blob);
  const a=document.createElement("a");
  a.href=url;a.download=filename;
  document.body.append(a);a.click();a.remove();
  setTimeout(()=>URL.revokeObjectURL(url),1000);
 }

 function buildSessionMarkdown(s){
  const title=s.topic||"Study Notes";
  const techName=s.techniqueName||techniquesMap[s.technique]?.name||s.technique||"";
  let out=`# ${title}\n**Technique:** ${techName}${s.date?" · **Date:** "+s.date:""}\n\n`;
  let meta=null;
  try{meta=s.metadataJson?JSON.parse(s.metadataJson):null;}catch(e){}
  if(s.technique==="cornell" && meta){
   out+=`## Cues & Questions\n${meta.cues||""}\n\n## Main Notes\n${meta.notes||""}\n\n## Summary\n${meta.summary||""}\n`;
   return out;
  }
  if(s.technique==="feynman" && meta){
   if(meta.draft)out+=`## Draft Explanation\n${meta.draft}\n\n`;
   if(Array.isArray(meta.gaps)&&meta.gaps.length)out+=`## Gaps Identified\n${meta.gaps.map(g=>"- ["+(g.resolved?"x":" ")+"] "+g.text).join("\n")}\n\n`;
   if(meta.simplified)out+=`## Simplified Explanation\n${meta.simplified}\n\n`;
   if(meta.analogy)out+=`## Real-World Analogy\n${meta.analogy}\n`;
   return out;
  }
  if(s.technique==="active" && meta && Array.isArray(meta.cards)){
   out+=`## Q&A Cards (${meta.correctCount}/${meta.totalCount} — ${meta.accuracyPercent}%)\n\n`;
   meta.cards.forEach((c,i)=>{out+=`### ${i+1}. ${c.question}\n- **Expected:** ${c.expected}\n- **Your Answer:** ${c.answer||"(blank)"}\n\n`;});
   return out;
  }
  if(s.technique==="pomodoro" && meta && Array.isArray(meta.distractionsLogged)){
   out+=`## Pomodoro Summary\n- Cycles completed: ${meta.completedCycles||0}\n- Focus minutes: ${meta.totalFocusMinutes||s.minutes||0}\n\n`;
   if(meta.distractionsLogged.length)out+=`## Parked Distractions\n${meta.distractionsLogged.map(d=>"- "+d).join("\n")}\n`;
   return out;
  }
  out+=`## Notes\n${s.notes||"(No notes recorded)"}\n`;
  return out;
 }

 function animateValue(el, target, duration=650){
  if(!el)return;
  const end=Number(target)||0;
  if(end===0){el.textContent="0";return;}
  const start=0, startTime=performance.now();
  const tick=now=>{
   const p=Math.min(1,(now-startTime)/duration);
   const ease=1-Math.pow(1-p,3);
   el.textContent=Math.round(start+(end-start)*ease);
   if(p<1)requestAnimationFrame(tick);
  };
  requestAnimationFrame(tick);
 }

 function playChime(){
  try{
   const Ctx=window.AudioContext||window.webkitAudioContext;
   if(!Ctx)return;
   const ctx=new Ctx();
   [523.25,659.25,783.99].forEach((freq,idx)=>{
    const osc=ctx.createOscillator(), gain=ctx.createGain();
    osc.type="sine"; osc.frequency.value=freq;
    const t0=ctx.currentTime+idx*0.14;
    gain.gain.setValueAtTime(0.0001,t0);
    gain.gain.exponentialRampToValueAtTime(0.14,t0+0.03);
    gain.gain.exponentialRampToValueAtTime(0.0001,t0+0.55);
    osc.connect(gain); gain.connect(ctx.destination);
    osc.start(t0); osc.stop(t0+0.6);
   });
  }catch(e){}
 }

 function notifyBrowser(title, body){
  try{
   if("Notification" in window && Notification.permission==="granted"){
    new Notification(title,{body});
   }
  }catch(e){}
 }

 function renderHeader(user){
  const date=$("today-date");if(date)date.textContent=new Date().toLocaleDateString(undefined,{weekday:"short",day:"numeric",month:"short"});
  const name=(user&&user.name)||"Student";
  const email=(user&&user.email)||"Student account";
  ["top-user","side-user"].forEach(id=>{if($(id))$(id).textContent=name;});
  if($("top-avatar"))$("top-avatar").textContent=name.trim().charAt(0).toUpperCase()||"S";
  if($("menu-user"))$("menu-user").textContent=name;
  if($("menu-email"))$("menu-email").textContent=email;
  if($("hello")){const h=new Date().getHours();$("hello").textContent=(h<12?"Good morning":h<18?"Good afternoon":"Good evening")+", "+name.split(" ")[0]+"!";}
 }

 function wireSignOut(){
  document.querySelectorAll(".signout, #menu-signout").forEach(link=>{
   link.addEventListener("click",async e=>{
    e.preventDefault();
    try{await StudyApi.logout();}catch(err){}
    location.href="signin.jsp";
   });
  });
 }

 async function dashboard(){
  const d=await StudyApi.getDashboard();
  const pct=Number(d.percentComplete)||0;
  if($("goal-line"))$("goal-line").textContent=d.goalTitle? d.goalTitle+" · Target "+fmtDate(d.deadline):"Set a goal, follow a plan and make every study session count.";
  if($("overall-progress"))requestAnimationFrame(()=>{$("overall-progress").style.width=pct+"%";});
  if($("progress-label"))$("progress-label").textContent=pct+"% completed";
  [["stat-sessions",d.sessionsCompleted],["stat-streak",d.streak],["stat-covered",d.topicsCovered],["stat-left",d.topicsLeft]].forEach(([id,v])=>{animateValue($(id),v);});
  const due=d.due||[], upcoming=d.upcoming||[];
  if($("today-count"))$("today-count").textContent=due.length+" task"+(due.length===1?"":"s");
  renderTaskList("today-tasks",due,true);
  renderTaskList("upcoming-tasks",upcoming,false);
  if($("today-empty"))$("today-empty").hidden=due.length>0;
  if($("upcoming-empty"))$("upcoming-empty").hidden=upcoming.length>0;
 }

 function renderTaskList(id,list,showStart){
  const el=$(id);if(!el)return;el.innerHTML="";
  list.forEach((t,idx)=>{
   const row=document.createElement("div");row.className="task-row anim-stagger";row.style.animationDelay=(idx*55)+"ms";
   const icon=document.createElement("span");icon.className="task-bullet";icon.innerHTML=TECH_LOGOS[t.technique]||"✦";
   const copy=document.createElement("div");copy.className="task-copy";
   const b=document.createElement("b");
   b.textContent=t.topic+(t.technique==="spaced"?" · Round "+t.reviewRound+" of 4":"");
   const sm=document.createElement("small");sm.textContent=(t.techniqueName||techniquesMap[t.technique]?.name||"Study session")+" · "+(t.date===today()?"Today":fmtDate(t.date));
   copy.append(b,sm);row.append(icon,copy);
   if(showStart){const a=document.createElement("a");a.className="btn btn-primary";a.href="session.jsp?id="+encodeURIComponent(t.id);a.textContent="Start";row.append(a);}
   el.append(row);
  });
 }

 async function onboarding(){
  const form=$("onboarding-form");if(!form)return;
  try{
   const prefs=await StudyApi.getPreferences();
   if(prefs){
    if(prefs.purpose){const r=form.querySelector('input[name="purpose"][value="'+CSS.escape(prefs.purpose)+'"]');if(r)r.checked=true;}
    if(prefs.dailyMinutes){const r=form.querySelector('input[name="dailyMinutes"][value="'+CSS.escape(String(prefs.dailyMinutes))+'"]');if(r)r.checked=true;}
    if(prefs.learningStyle){const r=form.querySelector('input[name="learningStyle"][value="'+CSS.escape(prefs.learningStyle)+'"]');if(r)r.checked=true;}
   }
  }catch(e){}

  let step=0;const steps=[...document.querySelectorAll(".question-step")];
  const show=()=>{steps.forEach((s,i)=>{s.hidden=i!==step;if(i===step){s.classList.remove("anim-step-in");void s.offsetWidth;s.classList.add("anim-step-in");}});$("onboarding-step-label").textContent="Question "+(step+1)+" of 3";$("onboarding-progress").style.width=((step+1)/3*100)+"%";$("previous-step").hidden=step===0;$("next-step").hidden=step===2;$("finish-onboarding").hidden=step!==2;$("onboarding-error").textContent="";};
  $("previous-step").onclick=()=>{step=Math.max(0,step-1);show();};
  $("next-step").onclick=()=>{const chosen=steps[step].querySelector("input:checked");if(!chosen){$("onboarding-error").textContent="Please choose an option to continue.";return;}step++;show();};
  form.onsubmit=async e=>{
   e.preventDefault();
   const fd=new FormData(form);
   if(!fd.get("learningStyle")){$("onboarding-error").textContent="Please select an option.";return;}
   try{
    await StudyApi.savePreferences({
     purpose:fd.get("purpose"),
     dailyMinutes:Number(fd.get("dailyMinutes")),
     learningStyle:fd.get("learningStyle")
    });
    location.href="plan.jsp";
   }catch(err){
    $("onboarding-error").textContent=formatApiError(err);
   }
  };
  show();
 }

 async function planPage(){
  const form=$("plan-form");if(!form)return;
  await loadTechniques();
  const preselectedTech=new URLSearchParams(location.search).get("technique");

  const activeCard=$("active-plan-card");
  if(activeCard && !preselectedTech){
   try{
    const activeGoal=await StudyApi.getActiveGoal();
    if(activeGoal){
     $("active-plan-title").textContent=activeGoal.title;
     $("active-plan-meta").textContent=activeGoal.techniqueName+" · "+activeGoal.dailyMinutes+" min/day · Target "+fmtDate(activeGoal.deadline);
     const topicsBox=$("active-plan-topics");
     topicsBox.innerHTML="";
     (activeGoal.topics||[]).forEach(name=>{
      const chip=document.createElement("span");chip.className="topic-chip";chip.textContent=name;
      topicsBox.append(chip);
     });
     const tasksBox=$("active-plan-tasks");
     tasksBox.innerHTML="";
     (activeGoal.tasks||[]).forEach((t,idx)=>{
      const row=document.createElement("div");row.className="task-row anim-stagger";row.style.animationDelay=(idx*40)+"ms";
      const icon=document.createElement("span");icon.className="task-bullet";icon.innerHTML=t.completed?"✓":(TECH_LOGOS[t.technique]||"✦");
      const copy=document.createElement("div");copy.className="task-copy";
      const b=document.createElement("b");b.textContent=t.topic+(t.technique==="spaced"?" · Round "+t.reviewRound+" of 4":"");
      const sm=document.createElement("small");sm.textContent=t.techniqueName+" · "+(t.date===today()?"Today":fmtDate(t.date))+" · "+t.plannedMinutes+" min";
      copy.append(b,sm);row.append(icon,copy);
      if(t.completed){
       const done=document.createElement("span");done.className="count-chip";done.textContent="Completed";row.append(done);
      }else{
       const a=document.createElement("a");a.className="btn btn-primary";a.href="session.jsp?id="+encodeURIComponent(t.id);a.textContent="Start";row.append(a);
      }
      tasksBox.append(row);
     });
     activeCard.hidden=false;
     form.hidden=true;
     $("show-new-plan-btn").onclick=()=>{form.hidden=false;form.scrollIntoView({behavior:"smooth"});};
    }
   }catch(e){}
  }

  let topicItems=[];
  const list=$("topic-list");
  const paint=()=>{
   list.innerHTML="";
   if(!topicItems.length){list.innerHTML='<span class="muted">No topics added yet.</span>';$("topics-value").value="";return;}
   topicItems.forEach((t,i)=>{
    const chip=document.createElement("span");chip.className="topic-chip anim-pop";chip.textContent=t;
    const x=document.createElement("button");x.type="button";x.textContent="×";x.setAttribute("aria-label","Remove "+t);
    x.onclick=()=>{topicItems.splice(i,1);paint();};
    chip.append(x);list.append(chip);
   });
   $("topics-value").value=topicItems.join("\n");
  };
  const add=()=>{
   const v=$("topic-input").value.trim();
   if(v&&!topicItems.some(t=>t.toLowerCase()===v.toLowerCase()))topicItems.push(v);
   $("topic-input").value="";paint();
  };
  $("add-topic").onclick=add;
  $("topic-input").addEventListener("keydown",e=>{if(e.key==="Enter"){e.preventDefault();add();}});

  try{
   const prefs=await StudyApi.getPreferences();
   if(prefs){
    const minSelect=form.querySelector('select[name="minutes"]');
    if(prefs.dailyMinutes&&minSelect){
     const opt=minSelect.querySelector('option[value="'+prefs.dailyMinutes+'"]');
     if(opt)minSelect.value=String(prefs.dailyMinutes);
    }
    const styleToMaterial={
     "Reading and understanding":"theory",
     "Practice and solving":"problem",
     "Remembering facts":"memory"
    };
    if(prefs.learningStyle&&styleToMaterial[prefs.learningStyle]){
     $("material").value=styleToMaterial[prefs.learningStyle];
    }
   }
  }catch(e){}

  const updateRec=async ()=>{
   const chosen=$("technique").value;
   if(chosen==="auto"){
    try{
     const rec=await StudyApi.getRecommendation($("material").value);
     $("recommendation-text").textContent=rec.name+" — "+rec.reason;
    }catch(err){
     $("recommendation-text").textContent="";
    }
   }else{
    const t=techniquesMap[chosen];
    if(t)$("recommendation-text").textContent=t.name+" — "+t.description;
   }
  };
  $("material").onchange=updateRec;
  $("technique").onchange=updateRec;
  if(preselectedTech && $("technique").querySelector('option[value="'+CSS.escape(preselectedTech)+'"]')){
   $("technique").value=preselectedTech;
   form.hidden=false;
  }
  await updateRec();

  $("deadline").min=today();
  form.onsubmit=async e=>{
   e.preventDefault();
   $("plan-error").textContent="";
   const fd=new FormData(form);
   const goal=String(fd.get("goal")||"").trim();
   const deadline=fd.get("deadline");
   if(!topicItems.length){$("plan-error").textContent="Add at least one topic before generating your plan.";return;}
   if(deadline<today()){$("plan-error").textContent="Choose a future deadline.";return;}
   try{
    await StudyApi.createGoal({
     title:goal,
     deadline,
     dailyMinutes:Number(fd.get("minutes")),
     material:fd.get("material"),
     technique:fd.get("technique"),
     topics:topicItems
    });
    location.href="index.jsp";
   }catch(err){
    $("plan-error").textContent=formatApiError(err);
   }
  };
 }

 // --- SESSION WORKSPACES ---
 const RING_CIRCUMFERENCE=2*Math.PI*96;
 let sessionState=null,timerInterval=null,remaining=0,totalStepSeconds=0,selectedRating=0,selectedEase=null;

 function formatMMSS(sec){
  const s=Math.max(0,Math.floor(sec));
  return String(Math.floor(s/60)).padStart(2,"0")+":"+String(s%60).padStart(2,"0");
 }

 function updateTimerUI(stateLabel, isRunning, isComplete){
  const disp=$("timer-display");
  const ring=$("timer-ring-progress");
  const wrap=$("timer-ring-wrap");
  const status=$("timer-status");
  if(disp)disp.textContent=formatMMSS(remaining);
  if(ring && totalStepSeconds>0){
   const ratio=Math.max(0,Math.min(1,remaining/totalStepSeconds));
   ring.style.strokeDashoffset=String(RING_CIRCUMFERENCE*(1-ratio));
  }
  if(wrap){
   wrap.classList.toggle("is-running",!!isRunning);
   wrap.classList.toggle("is-complete",!!isComplete);
  }
  if(status && stateLabel)status.textContent=stateLabel;
 }

 function stopTimer(){
  if(timerInterval){
   clearInterval(timerInterval);
   timerInterval=null;
  }
 }

 function showSessionError(msg){
  const el=$("session-error");
  if(el)el.textContent=msg||"";
 }

 function startSoftGuideTimer(mins, labelEl){
  stopTimer();
  if(!mins || mins<=0 || !labelEl)return;
  let sec=mins*60;
  labelEl.textContent="Guide timer · "+formatMMSS(sec);
  timerInterval=setInterval(()=>{
   sec--;
   if(sec>=0){
    labelEl.textContent="Guide timer · "+formatMMSS(sec);
   }else{
    labelEl.textContent="Overtime · +"+formatMMSS(-sec)+" (no lock)";
   }
  },1000);
 }

 // 1. POMODORO WORKSPACE
 function initPomodoroWorkspace(task){
  const state={
   focusMins:25,
   shortBreakMins:5,
   longBreakMins:15,
   targetCycles:4,
   currentCycle:1,
   phase:"focus", // "focus" | "short_break" | "long_break"
   completedCycles:0,
   totalFocusMinutes:0,
   distractions:[]
  };
  sessionState.pomo=state;

  $("pomodoro-presets").hidden=false;
  $("pomo-cycle-badge").hidden=false;
  $("timer-panel").hidden=false;
  $("notes-panel").hidden=true;
  $("timer-skip").hidden=false;
  $("step-counter").textContent="Cycle 1 of "+state.targetCycles;
  $("step-progress").style.width="25%";
  $("next-session-step").textContent="Complete Pomodoro Session";

  const ws=$("technique-workspace");
  ws.innerHTML=`
   <div class="ws-card">
    <div class="ws-row" style="justify-content:space-between">
     <div><b>Parked Distractions (<span id="pomo-distraction-count">0</span>)</b><small class="muted" style="display:block">Keep your focus — park stray thoughts to review after your session.</small></div>
     <button type="button" class="btn btn-outline" id="pomo-open-park-btn">+ Park a Distraction</button>
    </div>
    <ul id="pomo-distraction-list" class="ws-checklist"></ul>
   </div>
   <div id="pomo-park-modal" class="pomo-modal-backdrop" hidden>
    <div class="pomo-modal" role="dialog" aria-modal="true" aria-labelledby="pomo-modal-title">
     <h3 id="pomo-modal-title">Park a Distraction</h3>
     <p class="muted small">Type the thought or task pulling your attention away. It will be added to the top of your list for review later.</p>
     <textarea id="pomo-distraction-input" rows="3" placeholder="e.g. Reply to email, check assignment date..."></textarea>
     <div class="pomo-modal-actions">
      <button type="button" class="btn btn-outline" id="pomo-cancel-park">Cancel</button>
      <button type="button" class="btn btn-primary" id="pomo-save-park">Park thought</button>
     </div>
    </div>
   </div>`;

  const renderDistractions=()=>{
   const ul=$("pomo-distraction-list");
   const cnt=$("pomo-distraction-count");
   if(cnt)cnt.textContent=String(state.distractions.length);
   ul.innerHTML="";
   if(!state.distractions.length){
    ul.innerHTML='<li class="muted">No distractions parked yet.</li>';
    return;
   }
   state.distractions.forEach((d,i)=>{
    const li=document.createElement("li");
    li.innerHTML='<span>'+escapeHtml(d)+'</span><button type="button" class="ws-remove" aria-label="Remove">×</button>';
    li.querySelector("button").onclick=()=>{state.distractions.splice(i,1);renderDistractions();};
    ul.append(li);
   });
  };

  const closeModal=()=>{$("pomo-park-modal").hidden=true;};
  const openModal=()=>{
   $("pomo-park-modal").hidden=false;
   const inp=$("pomo-distraction-input");
   inp.value="";
   setTimeout(()=>inp.focus(),20);
  };
  const submitThought=()=>{
   const inp=$("pomo-distraction-input");
   const val=inp.value.trim();
   if(!val){
    inp.placeholder="Please type a thought before parking...";
    inp.focus();
    return;
   }
   state.distractions.unshift(val);
   renderDistractions();
   closeModal();
  };

  $("pomo-open-park-btn").onclick=openModal;
  $("pomo-cancel-park").onclick=closeModal;
  $("pomo-save-park").onclick=submitThought;
  $("pomo-park-modal").onclick=e=>{if(e.target===$("pomo-park-modal"))closeModal();};
  $("pomo-distraction-input").addEventListener("keydown",e=>{if(e.key==="Enter"&&!e.shiftKey){e.preventDefault();submitThought();}if(e.key==="Escape")closeModal();});
  renderDistractions();

  const loadPhase=()=>{
   stopTimer();
   let mins=state.focusMins;
   let phaseLabel="Focus";
   if(state.phase==="short_break"){mins=state.shortBreakMins;phaseLabel="Short Break";}
   else if(state.phase==="long_break"){mins=state.longBreakMins;phaseLabel="Long Break";}

   $("pomo-cycle-badge").textContent="Cycle "+state.currentCycle+" of "+state.targetCycles+" · "+phaseLabel;
   $("step-counter").textContent="Cycle "+state.currentCycle+" of "+state.targetCycles;
   $("step-progress").style.width=Math.min(100,Math.round((state.currentCycle/state.targetCycles)*100))+"%";
   $("step-title").textContent=state.phase==="focus"?"Focus on "+task.topic:(state.phase==="long_break"?"Take a long break":"Take a short break");
   $("step-description").textContent=state.phase==="focus"?"Work without distractions. Park any stray thoughts below.":"Step away, stretch, and review your parked distractions.";
   totalStepSeconds=mins*60;
   remaining=totalStepSeconds;
   $("timer-toggle").textContent=state.phase==="focus"?"Start focus timer":"Start break timer";
   $("timer-hint").textContent=state.phase==="focus"?"Stay present. One cycle at a time.":"Relax and reset before the next cycle.";
   $("timer-sublabel").textContent=mins+" min "+phaseLabel.toLowerCase();
   updateTimerUI("READY",false,false);
  };

  const advancePhase=(wasCompleted)=>{
   stopTimer();
   if(state.phase==="focus"){
    if(wasCompleted){
     state.completedCycles++;
     state.totalFocusMinutes+=state.focusMins;
    }
    if(state.completedCycles>0 && state.completedCycles%4===0){
     state.phase="long_break";
    }else{
     state.phase="short_break";
    }
   }else{
    state.phase="focus";
    if(state.currentCycle<state.targetCycles){
     state.currentCycle++;
    }else{
     state.targetCycles++;
     state.currentCycle++;
    }
   }
   loadPhase();
  };

  document.querySelectorAll(".pomo-preset").forEach(btn=>{
   btn.onclick=()=>{
    document.querySelectorAll(".pomo-preset").forEach(b=>b.classList.remove("active"));
    btn.classList.add("active");
    if(btn.dataset.focus==="custom"){
     $("pomodoro-custom-box").hidden=false;
     return;
    }
    $("pomodoro-custom-box").hidden=true;
    state.focusMins=Number(btn.dataset.focus);
    state.shortBreakMins=Number(btn.dataset.short);
    state.longBreakMins=Number(btn.dataset.long);
    state.phase="focus";
    loadPhase();
   };
  });

  $("pomo-apply-custom").onclick=()=>{
   state.focusMins=Math.max(1,Math.min(120,Number($("pomo-custom-focus").value)||25));
   state.shortBreakMins=Math.max(1,Math.min(45,Number($("pomo-custom-short").value)||5));
   state.longBreakMins=Math.max(5,Math.min(60,Number($("pomo-custom-long").value)||15));
   state.targetCycles=Math.max(1,Math.min(8,Number($("pomo-custom-cycles").value)||4));
   state.currentCycle=1;
   state.phase="focus";
   loadPhase();
  };

  $("timer-toggle").onclick=()=>{
   if("Notification" in window && Notification.permission==="default"){
    Notification.requestPermission().catch(()=>{});
   }
   if(timerInterval){
    stopTimer();
    $("timer-toggle").textContent="Resume timer";
    $("timer-hint").textContent="Timer paused. Resume whenever you are ready.";
    updateTimerUI("PAUSED",false,false);
    return;
   }
   const endTime=Date.now()+remaining*1000;
   $("timer-toggle").textContent="Pause timer";
   $("timer-hint").textContent=state.phase==="focus"?"Focus mode active. Stay present.":"Break mode active. Rest your eyes.";
   updateTimerUI("RUNNING",true,false);

   const tick=()=>{
    remaining=Math.max(0,Math.ceil((endTime-Date.now())/1000));
    if(remaining<=0){
     stopTimer();
     remaining=0;
     updateTimerUI("COMPLETE",false,true);
     playChime();
     notifyBrowser("StudyMate Pomodoro",state.phase==="focus"?"Focus cycle complete! Time for a break.":"Break over! Ready for the next focus cycle.");
     advancePhase(true);
    }else{
     updateTimerUI("RUNNING",true,false);
    }
   };
   tick();
   timerInterval=setInterval(tick,250);
  };

  $("timer-reset").onclick=loadPhase;
  $("timer-skip").onclick=()=>advancePhase(false);
  $("next-session-step").onclick=()=>{
   stopTimer();
   const mins=state.totalFocusMinutes>0?state.totalFocusMinutes:Math.max(1,Math.round((totalStepSeconds-remaining)/60)||state.focusMins);
   sessionState.computedMinutes=mins;
   sessionState.notesPayload=state.distractions.length?"Distractions parked: "+state.distractions.join("; "):"";
   sessionState.metadataPayload=JSON.stringify({
    focusMinutes:state.focusMins,
    shortBreakMinutes:state.shortBreakMins,
    longBreakMinutes:state.longBreakMins,
    completedCycles:state.completedCycles,
    totalFocusMinutes:mins,
    distractionsLogged:state.distractions
   });
   $("rating-summary").innerHTML="Completed cycles: "+state.completedCycles+" · Focus time: "+mins+" min · Distractions parked: "+state.distractions.length+
    (state.distractions.length?'<div class="note-section" style="text-align:left;margin-top:10px"><strong>Parked Distractions to Review</strong>'+state.distractions.map(d=>"• "+escapeHtml(d)).join("\n")+"</div>":"");
   finishSession();
  };

  loadPhase();
 }

 // 2. FEYNMAN 4-STEP WORKSPACE
 function initFeynmanWorkspace(task){
  const state={
   step:0,
   draft:"",
   gaps:[], // {text, resolved}
   simplified:"",
   analogy:""
  };
  sessionState.feynman=state;
  $("timer-panel").hidden=true;
  $("notes-panel").hidden=true;

  const steps=[
   {title:"Step 1 — Pick & Draft Explanation",desc:"Explain this topic as if teaching a 12-year-old. Avoid jargon.",mins:10},
   {title:"Step 2 — Spot the Gaps",desc:"Compare your draft and list specific terms or parts you struggled to explain.",mins:8},
   {title:"Step 3 — Review Source Material",desc:"Check off each gap as you revisit your textbook or notes.",mins:0},
   {title:"Step 4 — Simplify & Analogize",desc:"Write your refined, jargon-free explanation and a real-world analogy.",mins:7}
  ];

  const ws=$("technique-workspace");
  const render=()=>{
   stopTimer();
   const s=steps[state.step];
   $("step-counter").textContent="Step "+(state.step+1)+" of 4";
   $("step-progress").style.width=((state.step+1)/4*100)+"%";
   $("step-title").textContent=s.title;
   $("step-description").textContent=s.desc;
   $("next-session-step").textContent=state.step===3?"Complete session":"Next step";

   const timerHtml=s.mins>0?'<div class="ws-soft-timer" id="feynman-soft-timer">Guide timer · '+s.mins+':00</div>':"";

   if(state.step===0){
    ws.innerHTML=timerHtml+'<div class="ws-card"><label class="field">Your simple explanation (no jargon)<textarea id="feynman-draft" rows="7" placeholder="Explain '+escapeHtml(task.topic)+' in plain, simple language...">'+escapeHtml(state.draft)+'</textarea></label></div>';
    $("feynman-draft").oninput=e=>{state.draft=e.target.value;};
   }else if(state.step===1){
    ws.innerHTML=timerHtml+`
     <div class="ws-split">
      <div class="ws-card"><b>Your Step 1 Draft</b><div class="ws-readonly" style="margin-top:8px">${escapeHtml(state.draft||"(No draft written yet)")}</div></div>
      <div class="ws-card">
       <b>Identified Gaps / Jargon</b>
       <div class="ws-row" style="margin-top:8px">
        <input id="feynman-gap-input" placeholder="e.g. Couldn't explain why X triggers Y" style="flex:1">
        <button type="button" class="btn btn-outline" id="feynman-add-gap">Add gap</button>
       </div>
       <ul id="feynman-gap-list" class="ws-checklist"></ul>
      </div>
     </div>`;
    const paintGaps=()=>{
     const ul=$("feynman-gap-list");ul.innerHTML="";
     state.gaps.forEach((g,i)=>{
      const li=document.createElement("li");
      li.innerHTML='<span>'+escapeHtml(g.text)+'</span><button type="button" class="ws-remove">×</button>';
      li.querySelector("button").onclick=()=>{state.gaps.splice(i,1);paintGaps();};
      ul.append(li);
     });
    };
    $("feynman-add-gap").onclick=()=>{
     const v=$("feynman-gap-input").value.trim();
     if(!v)return;
     state.gaps.push({text:v,resolved:false});
     $("feynman-gap-input").value="";
     paintGaps();
    };
    $("feynman-gap-input").addEventListener("keydown",e=>{if(e.key==="Enter"){e.preventDefault();$("feynman-add-gap").click();}});
    paintGaps();
   }else if(state.step===2){
    ws.innerHTML=`
     <div class="ws-card">
      <b>Source Material Review Checklist</b>
      <p class="muted small">Check off each gap as you re-read your textbook or notes.</p>
      <ul id="feynman-review-list" class="ws-checklist"></ul>
     </div>`;
    const ul=$("feynman-review-list");
    if(!state.gaps.length){
     ul.innerHTML='<li class="muted">No gaps were added in Step 2 — review your notes and continue when ready.</li>';
    }else{
     state.gaps.forEach(g=>{
      const li=document.createElement("li");
      if(g.resolved)li.classList.add("is-done");
      li.innerHTML='<label style="display:flex;align-items:center;gap:8px;cursor:pointer;flex:1"><input type="checkbox" '+(g.resolved?"checked":"")+'><span>'+escapeHtml(g.text)+'</span></label>';
      li.querySelector("input").onchange=e=>{g.resolved=e.target.checked;li.classList.toggle("is-done",g.resolved);};
      ul.append(li);
     });
    }
   }else{
    ws.innerHTML=timerHtml+`
     <div class="ws-card">
      <label class="field">Refined, Jargon-Free Explanation<textarea id="feynman-simplified" rows="6" placeholder="Write your clearest, simplest explanation...">${escapeHtml(state.simplified)}</textarea></label>
      <label class="field" style="margin-top:12px">Real-World Analogy<input id="feynman-analogy" placeholder="e.g. It works like a traffic roundabout..." value="${escapeHtml(state.analogy)}"></label>
     </div>`;
    $("feynman-simplified").oninput=e=>{state.simplified=e.target.value;};
    $("feynman-analogy").oninput=e=>{state.analogy=e.target.value;};
   }

   if(s.mins>0)startSoftGuideTimer(s.mins,$("feynman-soft-timer"));
  };

  $("next-session-step").onclick=()=>{
   showSessionError("");
   if(state.step===0 && !state.draft.trim()){
    showSessionError("Please write your initial explanation before continuing.");
    return;
   }
   if(state.step<3){
    state.step++;
    render();
   }else{
    if(!state.simplified.trim()){
     showSessionError("Please write your simplified explanation before completing the session.");
     return;
    }
    stopTimer();
    sessionState.notesPayload=state.simplified.trim();
    sessionState.metadataPayload=JSON.stringify(state);
    finishSession();
   }
  };
  render();
 }

 // 3. ACTIVE RECALL WORKSPACE
 function initActiveRecallWorkspace(task, previousMetadataJson){
  let prevCards=[];
  try{
   const parsed=previousMetadataJson?JSON.parse(previousMetadataJson):null;
   if(parsed && Array.isArray(parsed.cards)){
    prevCards=parsed.cards.map(c=>({question:c.question,expected:c.expected,answer:"",grade:null}));
   }
  }catch(e){}

  const state={
   step:0, // 0: builder, 1: blind quiz, 2: self-grade
   cards:prevCards.length?prevCards:[{question:"",expected:"",answer:"",grade:null}],
   quizIndices:[],
   quizPos:0,
   revealed:false
  };
  sessionState.active=state;
  $("timer-panel").hidden=true;
  $("notes-panel").hidden=true;

  const steps=[
   {title:"Step 1 — Q&A Card Builder",desc:"Create Question + Expected Answer pairs (3+ recommended).",mins:8},
   {title:"Step 2 — Blind Recall Quiz Mode",desc:"Answer each question from memory before revealing the expected answer.",mins:10},
   {title:"Step 3 — Self-Grading Check",desc:"Compare your answer against the expected answer and grade each card.",mins:7}
  ];

  const ws=$("technique-workspace");
  const render=()=>{
   stopTimer();
   const s=steps[state.step];
   $("step-counter").textContent="Step "+(state.step+1)+" of 3";
   $("step-progress").style.width=((state.step+1)/3*100)+"%";
   $("step-title").textContent=s.title;
   $("step-description").textContent=s.desc;
   $("next-session-step").textContent=state.step===2?"Complete session":"Next step";
   const timerHtml='<div class="ws-soft-timer" id="active-soft-timer">Guide timer · '+s.mins+':00</div>';

   if(state.step===0){
    ws.innerHTML=timerHtml+`
     <div class="ws-card">
      <div class="ws-row" style="justify-content:space-between;margin-bottom:10px">
       <b id="qa-count-label"></b>
       <button type="button" class="btn btn-outline" id="qa-add-btn">+ Add Q&amp;A card</button>
      </div>
      <div id="qa-builder-list"></div>
     </div>`;
    const paintBuilder=()=>{
     const validCount=state.cards.filter(c=>c.question.trim()&&c.expected.trim()).length;
     $("qa-count-label").textContent=validCount+" ready card"+(validCount===1?"":"s")+(validCount<3?" (3+ recommended)":"");
     const box=$("qa-builder-list");box.innerHTML="";
     state.cards.forEach((c,i)=>{
      const div=document.createElement("div");div.className="qa-pair";
      div.innerHTML=`
       <div class="qa-pair-head"><span>Card #${i+1}</span><button type="button" class="ws-remove">×</button></div>
       <input class="qa-q" placeholder="Question" value="${escapeHtml(c.question)}" style="width:100%;margin-bottom:6px;padding:8px;border:1px solid var(--line);border-radius:8px">
       <textarea class="qa-e" rows="2" placeholder="Expected answer" style="width:100%;padding:8px;border:1px solid var(--line);border-radius:8px">${escapeHtml(c.expected)}</textarea>`;
      div.querySelector(".qa-q").oninput=e=>{c.question=e.target.value;};
      div.querySelector(".qa-e").oninput=e=>{c.expected=e.target.value;};
      div.querySelector(".ws-remove").onclick=()=>{if(state.cards.length>1){state.cards.splice(i,1);paintBuilder();}};
      box.append(div);
     });
    };
    $("qa-add-btn").onclick=()=>{state.cards.push({question:"",expected:"",answer:"",grade:null});paintBuilder();};
    paintBuilder();
   }else if(state.step===1){
    const idx=state.quizIndices[state.quizPos];
    const card=state.cards[idx];
    ws.innerHTML=timerHtml+`
     <div class="ws-card">
      <div class="qa-pair-head"><span>Question ${state.quizPos+1} of ${state.quizIndices.length}</span></div>
      <h3 style="margin:6px 0 12px">${escapeHtml(card.question)}</h3>
      <label class="field">Your Answer from Memory<textarea id="blind-answer" rows="4" placeholder="Type what you remember...">${escapeHtml(card.answer)}</textarea></label>
      <div class="ws-row" style="margin-top:10px">
       <button type="button" class="btn btn-outline" id="reveal-answer-btn">${state.revealed?"Expected answer shown":"Reveal Answer"}</button>
       ${state.quizPos<state.quizIndices.length-1?'<button type="button" class="btn btn-primary" id="next-quiz-card">Next Question →</button>':""}
      </div>
      <div id="revealed-box" class="ws-readonly" style="margin-top:12px" ${state.revealed?"":"hidden"}><b>Expected Answer:</b>\n${escapeHtml(card.expected)}</div>
     </div>`;
    $("blind-answer").oninput=e=>{card.answer=e.target.value;};
    $("reveal-answer-btn").onclick=()=>{state.revealed=true;$("revealed-box").hidden=false;};
    if($("next-quiz-card")){
     $("next-quiz-card").onclick=()=>{
      showSessionError("");
      if(!card.answer.trim()){showSessionError("Please type your answer from memory before moving to the next question.");return;}
      state.quizPos++;state.revealed=false;render();
     };
    }
   }else{
    const graded=state.cards.filter(c=>c.question.trim()&&c.expected.trim());
    const gotIt=graded.filter(c=>c.grade==="got_it").length;
    const pct=graded.length?Math.round((gotIt/graded.length)*100):0;
    const hasMissed=graded.some(c=>c.grade==="missed"||c.grade==="partial");

    ws.innerHTML=timerHtml+`
     <div class="accuracy-banner">
      <span id="active-accuracy-text">${gotIt}/${graded.length} recalled — ${pct}%</span>
      <button type="button" class="btn btn-outline" id="retry-missed-btn" ${hasMissed?"":"hidden"}>Retry Missed Questions</button>
     </div>
     <div id="self-grade-list"></div>`;

    const box=$("self-grade-list");
    graded.forEach(c=>{
     const div=document.createElement("div");div.className="qa-pair";
     div.innerHTML=`
      <div class="qa-pair-head"><span>${escapeHtml(c.question)}</span></div>
      <div class="ws-split">
       <div><small class="muted">Your Answer</small><div class="ws-readonly">${escapeHtml(c.answer||"(Blank)")}</div></div>
       <div><small class="muted">Expected Answer</small><div class="ws-readonly">${escapeHtml(c.expected)}</div></div>
      </div>
      <div class="grade-btns">
       <button type="button" class="grade-btn ${c.grade==="got_it"?"selected":""}" data-grade="got_it">Got it</button>
       <button type="button" class="grade-btn ${c.grade==="partial"?"selected":""}" data-grade="partial">Partially</button>
       <button type="button" class="grade-btn ${c.grade==="missed"?"selected":""}" data-grade="missed">Missed it</button>
      </div>`;
     div.querySelectorAll(".grade-btn").forEach(btn=>{
      btn.onclick=()=>{c.grade=btn.dataset.grade;render();};
     });
     box.append(div);
    });

    if($("retry-missed-btn")){
     $("retry-missed-btn").onclick=()=>{
      state.quizIndices=[];
      state.cards.forEach((c,i)=>{if(c.grade==="missed"||c.grade==="partial"){c.answer="";c.grade=null;state.quizIndices.push(i);}});
      state.quizPos=0;state.revealed=false;state.step=1;render();
     };
    }
   }

   startSoftGuideTimer(s.mins,$("active-soft-timer"));
  };

  $("next-session-step").onclick=()=>{
   showSessionError("");
   if(state.step===0){
    const valid=[];
    state.cards.forEach((c,i)=>{if(c.question.trim()&&c.expected.trim())valid.push(i);});
    if(!valid.length){showSessionError("Add at least 1 Question + Expected Answer pair to continue.");return;}
    state.quizIndices=valid;state.quizPos=0;state.revealed=false;state.step=1;render();
   }else if(state.step===1){
    const currentCard=state.cards[state.quizIndices[state.quizPos]];
    if(currentCard && !currentCard.answer.trim()){
     showSessionError("Please type your answer from memory before continuing.");
     return;
    }
    state.step=2;render();
   }else{
    stopTimer();
    const valid=state.cards.filter(c=>c.question.trim()&&c.expected.trim());
    if(valid.some(c=>!c.grade)){
     showSessionError("Please grade every card (Got it, Partially, or Missed it) before completing.");
     return;
    }
    const correct=valid.filter(c=>c.grade==="got_it").length;
    const accuracy=valid.length?Math.round((correct/valid.length)*100):0;
    sessionState.notesPayload="Active recall accuracy: "+correct+"/"+valid.length+" ("+accuracy+"%)";
    sessionState.metadataPayload=JSON.stringify({cards:valid,correctCount:correct,totalCount:valid.length,accuracyPercent:accuracy});
    $("rating-summary").textContent="Accuracy: "+correct+"/"+valid.length+" recalled ("+accuracy+"%)";
    finishSession();
   }
  };
  render();
 }

 // 4. SPACED REPETITION WORKSPACE
 function initSpacedWorkspace(detail){
  const totalRounds=detail.totalRounds||4;
  $("spaced-round-badge").textContent="Round "+detail.reviewRound+" of "+totalRounds+" — Review";
  $("spaced-round-badge").hidden=false;

  const tlBar=$("spaced-timeline-bar");
  const timeline=detail.reviewTimeline||[];
  if(timeline.length){
   tlBar.hidden=false;
   tlBar.innerHTML='<span class="eyebrow" style="display:block;margin-bottom:8px">RETENTION TIMELINE</span><div class="spaced-timeline">'+
    timeline.map((item,idx)=>{
     const cls=item.completed?"is-done":(item.taskId===detail.id?"is-current":"");
     const label="Round "+item.reviewRound+" ("+(item.date===today()?"Today":fmtDate(item.date))+")"+(item.completed?" ✓":"");
     return '<span class="timeline-node '+cls+'">'+label+'</span>'+(idx<timeline.length-1?'<span class="timeline-arrow">→</span>':"");
    }).join("")+'</div>';
  }

  $("timer-panel").hidden=true;
  $("notes-panel").hidden=false;

  const ws=$("technique-workspace");
  let spHtml=`
   <div class="ws-row" style="justify-content:flex-end;margin-bottom:8px">
    <button type="button" class="btn btn-outline" id="spaced-download-btn">Download PDF</button>
   </div>`;
  if(detail.reviewRound>1 && detail.previousNotes){
   spHtml+=`
    <div class="ws-card">
     <div class="ws-row" style="justify-content:space-between">
      <b>Previous Round Notes</b>
      <button type="button" class="btn btn-outline" id="toggle-prev-notes">Try recalling first, then reveal previous notes</button>
     </div>
     <div id="prev-notes-box" class="ws-readonly" style="margin-top:10px" hidden>${escapeHtml(detail.previousNotes)}</div>
    </div>`;
  }
  ws.innerHTML=spHtml;
  $("spaced-download-btn").onclick=async ()=>{
   const txt=$("session-notes")?$("session-notes").value:"";
   const slug=(detail.topic||"spaced").toLowerCase().replace(/[^a-z0-9]+/g,"-");
   await downloadSessionPdf({
    topic:detail.topic,technique:"spaced",techniqueName:"Spaced repetition",date:today(),notes:txt,metadataJson:null
   },`${slug}-round-${detail.reviewRound}.pdf`);
  };
  if($("toggle-prev-notes")){
   $("toggle-prev-notes").onclick=()=>{
    const box=$("prev-notes-box");
    box.hidden=!box.hidden;
    $("toggle-prev-notes").textContent=box.hidden?"Try recalling first, then reveal previous notes":"Hide previous notes";
   };
  }

  // Configure SM-2 Recall Ease selector in rating panel
  $("rating-options").hidden=true;
  $("recall-ease-options").hidden=false;
  $("rating-prompt").textContent="How easily did you recall this topic? (Adjusts your next review date)";
  $("rating-scale-hint").textContent="SM-2 adaptive scheduling";
  $("recall-ease-options").onclick=e=>{
   const b=e.target.closest("button[data-ease]");
   if(!b)return;
   selectedEase=b.dataset.ease;
   selectedRating=Number(b.dataset.rating);
   document.querySelectorAll("#recall-ease-options button").forEach(x=>x.classList.toggle("selected",x===b));
   $("save-rating").disabled=false;
  };
 }

 // 5. CORNELL NOTES 3-PANE WORKSPACE
 function initCornellWorkspace(task){
  const state={cues:"",notes:"",summary:"",folded:false};
  sessionState.cornell=state;
  $("timer-panel").hidden=true;
  $("notes-panel").hidden=true;
  $("step-counter").textContent="3-Pane Cornell Workspace";
  $("step-progress").style.width="100%";
  $("step-title").textContent="Structured Cornell Notes";
  $("step-description").textContent="Capture main notes on the right, cue questions on the left, and a 2–3 sentence summary below.";
  $("next-session-step").textContent="Complete session";

  const ws=$("technique-workspace");
  ws.innerHTML=`
   <div class="cornell-toolbar">
    <button type="button" class="btn btn-outline" id="cornell-fold-btn">Test Myself (Fold the Page)</button>
    <div class="ws-row">
     <button type="button" class="btn btn-outline" id="cornell-copy-md">Copy as Markdown</button>
     <button type="button" class="btn btn-outline" id="cornell-download-md">Download PDF</button>
     <button type="button" class="btn btn-outline" id="cornell-print">Print</button>
    </div>
   </div>
   <div class="cornell-grid">
    <div class="cornell-pane">
     <label for="cornell-cues">Cues &amp; Questions (Step 2)</label>
     <textarea id="cornell-cues" rows="12" placeholder="Keywords, exam questions, main ideas..."></textarea>
    </div>
    <div class="cornell-pane cornell-notes-pane" id="cornell-notes-pane">
     <label for="cornell-notes">Main Notes (Step 1)</label>
     <textarea id="cornell-notes" rows="12" placeholder="Detailed lecture or textbook notes, formulas, examples..."></textarea>
    </div>
   </div>
   <div class="cornell-pane cornell-summary">
    <label for="cornell-summary">Summary (Step 3)</label>
    <textarea id="cornell-summary" rows="3" placeholder="Synthesize the entire topic in 2–3 sentences..."></textarea>
   </div>`;

  $("cornell-cues").oninput=e=>{state.cues=e.target.value;};
  $("cornell-notes").oninput=e=>{state.notes=e.target.value;};
  $("cornell-summary").oninput=e=>{state.summary=e.target.value;};

  $("cornell-fold-btn").onclick=()=>{
   state.folded=!state.folded;
   $("cornell-notes-pane").classList.toggle("is-folded",state.folded);
   $("cornell-fold-btn").textContent=state.folded?"Show Main Notes":"Test Myself (Fold the Page)";
  };

  $("cornell-copy-md").onclick=async ()=>{
   const md=`# ${task.topic} — Cornell Notes\n\n## Cues\n${state.cues}\n\n## Notes\n${state.notes}\n\n## Summary\n${state.summary}\n`;
   try{
    await navigator.clipboard.writeText(md);
    $("cornell-copy-md").textContent="Copied!";
    setTimeout(()=>{$("cornell-copy-md").textContent="Copy as Markdown";},1800);
   }catch(e){alert(md);}
  };

  $("cornell-download-md").onclick=async ()=>{
   const slug=(task.topic||"cornell-notes").toLowerCase().replace(/[^a-z0-9]+/g,"-");
   await downloadSessionPdf({
    topic:task.topic,
    technique:"cornell",
    techniqueName:"Cornell notes",
    date:today(),
    notes:state.summary||state.notes,
    metadataJson:JSON.stringify({cues:state.cues,notes:state.notes,summary:state.summary})
   },`${slug}-cornell.pdf`);
  };

  $("cornell-print").onclick=()=>window.print();

  $("next-session-step").onclick=()=>{
   showSessionError("");
   if(!state.notes.trim()){
    showSessionError("Please write your Main Notes before completing the session.");
    return;
   }
   if(!state.summary.trim()){
    showSessionError("Please write a short Summary before completing the session.");
    return;
   }
   sessionState.notesPayload=state.summary.trim();
   sessionState.metadataPayload=JSON.stringify({cues:state.cues,notes:state.notes,summary:state.summary});
   finishSession();
  };
 }

 async function sessionPage(){
  await loadTechniques();
  const id=new URLSearchParams(location.search).get("id");
  let task=null, tech=null, detail=null;

  if(id){
   try{
    detail=await StudyApi.getTask(id);
    if(detail.completed){
     $("session-topic").textContent=detail.topic;
     $("session-technique").textContent="This study task has already been completed.";
     $("step-title").textContent="Already completed";
     $("step-description").textContent="Return to your dashboard to pick another session.";
     $("timer-panel").hidden=true;
     $("notes-panel").hidden=true;
     $("next-session-step").disabled=true;
     return;
    }
    task={id:detail.id,topic:detail.topic,technique:detail.technique,minutes:detail.plannedMinutes,isQuick:false};
    tech={
     code:detail.technique,
     name:detail.techniqueName,
     icon:TECH_LOGOS[detail.technique]||"",
     steps:(detail.steps||[]).map(s=>({title:s.title,desc:s.description,mins:s.minutes,notes:s.notesEnabled}))
    };
   }catch(err){
    $("session-topic").textContent="Session not found";
    $("session-technique").textContent=err.status===404?"We couldn't find that study task in your account.":formatApiError(err);
    $("step-title").textContent="Task unavailable";
    $("step-description").textContent="Go back to your dashboard and start an active task.";
    $("timer-panel").hidden=true;
    $("notes-panel").hidden=true;
    $("next-session-step").disabled=true;
    return;
   }
  }else{
   task={id:null,topic:"Focused Study Session",technique:"pomodoro",minutes:25,isQuick:true};
   tech=techniquesMap.pomodoro;
  }

  sessionState={task,tech,index:0,computedMinutes:null,notesPayload:null,metadataPayload:null};
  $("session-topic").textContent=task.topic;
  $("session-technique").textContent=sessionState.tech.name+" · A guided session designed to help you focus.";
  $("session-tech-pill").textContent=sessionState.tech.name.toUpperCase();
  $("session-icon").innerHTML=sessionState.tech.icon;

  $("rating-options").onclick=e=>{
   const b=e.target.closest("button[data-rating]");
   if(!b)return;
   selectedRating=Number(b.dataset.rating);
   document.querySelectorAll("#rating-options button").forEach(x=>x.classList.toggle("selected",x===b));
   $("save-rating").disabled=false;
  };

  $("save-rating").onclick=async ()=>{
   const st=sessionState.task;
   const notes=sessionState.notesPayload!==null?sessionState.notesPayload:($("session-notes")?$("session-notes").value:"");
   const minutes=sessionState.computedMinutes||st.minutes||25;
   $("save-rating").disabled=true;
   try{
    if(st.isQuick){
     await StudyApi.createQuickSession({
      topic:st.topic,
      technique:st.technique,
      rating:selectedRating,
      notes,
      minutes,
      metadataJson:sessionState.metadataPayload
     });
    }else{
     await StudyApi.completeTask(st.id,{
      rating:selectedRating,
      notes,
      minutes,
      metadataJson:sessionState.metadataPayload,
      recallEase:selectedEase
     });
    }
    location.href="progress.jsp";
   }catch(err){
    $("save-rating").disabled=false;
    alert(formatApiError(err));
   }
  };

  if(tech.code==="pomodoro"){initPomodoroWorkspace(task);return;}
  if(tech.code==="feynman"){initFeynmanWorkspace(task);return;}
  if(tech.code==="active"){initActiveRecallWorkspace(task,detail&&detail.previousMetadataJson);return;}
  if(tech.code==="cornell"){initCornellWorkspace(task);return;}

  // Spaced Repetition (and fallback)
  if(tech.code==="spaced" && detail){initSpacedWorkspace(detail);}
  renderStep();
  $("next-session-step").onclick=()=>{
   showSessionError("");
   stopTimer();
   if(sessionState.index<sessionState.tech.steps.length-1){
    sessionState.index++;
    renderStep();
   }else{
    const notesVal=($("session-notes")?$("session-notes").value:"").trim();
    if(!$("notes-panel").hidden && !notesVal){
     showSessionError("Please enter your recall/review notes before completing the session.");
     return;
    }
    finishSession();
   }
  };
 }

 function renderStep(){
  const {tech,index}=sessionState,step=tech.steps[index];
  $("step-counter").textContent="Step "+(index+1)+" of "+tech.steps.length;
  $("step-progress").style.width=((index+1)/tech.steps.length*100)+"%";
  $("step-title").textContent=step.title;
  $("step-description").textContent=step.desc;
  $("next-session-step").textContent=index===tech.steps.length-1?"Complete session":"Next step";

  const body=$("session-step-body");
  if(body){
   body.classList.remove("anim-step-in");
   void body.offsetWidth;
   body.classList.add("anim-step-in");
  }

  $("timer-panel").hidden=true;
  $("notes-panel").hidden=!(step.notes!==undefined?Boolean(step.notes):true);
 }

 function finishSession(){
  stopTimer();
  $("session-work").hidden=true;
  $("rating-panel").hidden=false;
  playChime();
 }

 function formatSessionMetaSummary(s){
  if(!s.metadataJson)return "";
  try{
   const m=JSON.parse(s.metadataJson);
   if(s.technique==="pomodoro" && m.completedCycles!==undefined){
    return "Cycles completed: "+m.completedCycles+" · Focus: "+m.totalFocusMinutes+" min"+(m.distractionsLogged?.length?" · Distractions: "+m.distractionsLogged.join(", "):"");
   }
   if(s.technique==="feynman" && (m.simplified||m.analogy)){
    return (m.simplified?"Simplified: "+m.simplified:"")+(m.analogy?"\nAnalogy: "+m.analogy:"");
   }
   if(s.technique==="active" && m.accuracyPercent!==undefined){
    return "Accuracy: "+m.correctCount+"/"+m.totalCount+" ("+m.accuracyPercent+"%)";
   }
   if(s.technique==="cornell" && m.summary){
    return "Summary: "+m.summary;
   }
  }catch(e){}
  return "";
 }

 async function progressPage(){
  await loadTechniques();
  const p=await StudyApi.getProgress();
  [["p-sessions",p.sessionsCompleted],["p-streak",p.streak],["p-topics",p.topicsCovered],["p-minutes",p.minutes]].forEach(([id,v])=>animateValue($(id),v));

  const chart=$("week-chart");
  if(chart){
   chart.innerHTML="";
   const days=p.last7Days||[];
   days.forEach((day,idx)=>{
    const count=Number(day.count)||0;
    const col=document.createElement("div");col.className="day-column";
    const num=document.createElement("b");num.textContent=count||"";
    const bar=document.createElement("div");bar.className="day-bar"+(idx===days.length-1?" today":"");
    const targetHeight=Math.max(6,count*30);
    bar.style.height="6px";
    requestAnimationFrame(()=>{setTimeout(()=>{bar.style.height=targetHeight+"px";},idx*70);});
    const d=new Date(day.date+"T00:00:00");
    const label=document.createElement("small");label.textContent=d.toLocaleDateString(undefined,{weekday:"short"});
    col.append(num,bar,label);chart.append(col);
   });
  }

  const box=$("technique-stats");box.innerHTML="";
  const ratings=p.techniqueRatings||[];
  ratings.forEach(item=>{
   const row=document.createElement("div");row.className="tech-stat anim-stagger";
   const name=document.createElement("span");name.textContent=techniquesMap[item.technique]?.name||item.technique;
   const val=document.createElement("strong");val.textContent=Number(item.average).toFixed(1)+" / 5";
   row.append(name,val);box.append(row);
  });
  $("no-ratings").hidden=ratings.length>0;

  const recent=$("recent-sessions");recent.innerHTML="";
  const recentList=p.recent||[];
  recentList.forEach((s,idx)=>{
   const row=document.createElement("div");row.className="task-row anim-stagger";row.style.animationDelay=(idx*55)+"ms";
   const icon=document.createElement("span");icon.className="task-bullet";icon.textContent="✓";
   const copy=document.createElement("div");copy.className="task-copy";
   const b=document.createElement("b");b.textContent=s.topic;
   const sm=document.createElement("small");sm.textContent=(techniquesMap[s.technique]?.name||s.technique)+" · "+fmtDate(s.date)+(s.minutes?" · "+s.minutes+" min":"");
   copy.append(b,sm);
   const metaText=formatSessionMetaSummary(s);
   if(metaText){
    const det=document.createElement("div");det.className="session-detail-box";det.style.whiteSpace="pre-wrap";det.textContent=metaText;
    copy.append(det);
   }
   const rating=document.createElement("span");rating.className="count-chip";rating.textContent="★ "+s.rating+"/5";
   row.append(icon,copy,rating);recent.append(row);
  });
  $("no-recent").hidden=recentList.length>0;
 }

 async function notesPage(){
  await loadTechniques();
  const sessions=await StudyApi.getSessions();
  const list=$("saved-notes-list"), empty=$("saved-notes-empty");
  const search=$("notes-search"), filter=$("notes-tech-filter");

  const hasNoteContent=s=>Boolean((s.notes&&s.notes.trim())||s.metadataJson);
  const items=(sessions||[]).filter(hasNoteContent);

  const paint=()=>{
   const q=(search.value||"").trim().toLowerCase();
   const tech=filter.value;
   const filtered=items.filter(s=>{
    if(tech!=="all" && s.technique!==tech)return false;
    if(!q)return true;
    return (s.topic||"").toLowerCase().includes(q)
     ||(s.notes||"").toLowerCase().includes(q)
     ||(s.metadataJson||"").toLowerCase().includes(q);
   });

   list.innerHTML="";
   empty.hidden=filtered.length>0;
   filtered.forEach((s,idx)=>{
    const card=document.createElement("article");
    card.className="surface-card note-card anim-stagger";
    card.style.animationDelay=(idx*45)+"ms";

    let meta=null;
    try{meta=s.metadataJson?JSON.parse(s.metadataJson):null;}catch(e){}

    let sectionsHtml="";
    if(s.technique==="cornell" && meta){
     if(meta.cues)sectionsHtml+=`<div class="note-section"><strong>Cues &amp; Questions</strong>${escapeHtml(meta.cues)}</div>`;
     if(meta.notes)sectionsHtml+=`<div class="note-section"><strong>Main Notes</strong>${escapeHtml(meta.notes)}</div>`;
     if(meta.summary)sectionsHtml+=`<div class="note-section"><strong>Summary</strong>${escapeHtml(meta.summary)}</div>`;
    }else if(s.technique==="feynman" && meta){
     if(meta.simplified)sectionsHtml+=`<div class="note-section"><strong>Simplified Explanation</strong>${escapeHtml(meta.simplified)}</div>`;
     if(meta.analogy)sectionsHtml+=`<div class="note-section"><strong>Real-World Analogy</strong>${escapeHtml(meta.analogy)}</div>`;
     if(Array.isArray(meta.gaps)&&meta.gaps.length)sectionsHtml+=`<div class="note-section"><strong>Gaps Reviewed</strong>${escapeHtml(meta.gaps.map(g=>(g.resolved?"✓ ":"• ")+g.text).join("\n"))}</div>`;
    }else if(s.technique==="active" && meta && Array.isArray(meta.cards)){
     sectionsHtml+=`<div class="note-section"><strong>Q&amp;A Cards (${meta.correctCount}/${meta.totalCount} — ${meta.accuracyPercent}%)</strong>${escapeHtml(meta.cards.map((c,i)=>`Q${i+1}: ${c.question}\nA: ${c.expected}`).join("\n\n"))}</div>`;
    }else if(s.technique==="pomodoro" && meta && Array.isArray(meta.distractionsLogged) && meta.distractionsLogged.length){
     sectionsHtml+=`<div class="note-section"><strong>Parked Distractions</strong>${escapeHtml(meta.distractionsLogged.join("\n"))}</div>`;
    }else if(s.notes){
     sectionsHtml+=`<div class="note-section"><strong>Session Notes</strong>${escapeHtml(s.notes)}</div>`;
    }

    const techName=s.techniqueName||techniquesMap[s.technique]?.name||s.technique;
    card.innerHTML=`
     <div class="note-card-head">
      <div>
       <span class="pill">${escapeHtml(techName.toUpperCase())}</span>
       <h3 style="margin:6px 0 2px">${escapeHtml(s.topic)}</h3>
       <small class="muted">${fmtDate(s.date)} · ${s.minutes} min · ★ ${s.rating}/5</small>
      </div>
      <div class="note-card-actions">
       <button type="button" class="btn btn-outline note-copy-btn">Copy</button>
       <button type="button" class="btn btn-primary note-dl-btn">Download PDF</button>
      </div>
     </div>
     ${sectionsHtml}`;

    const md=buildSessionMarkdown(s);
    card.querySelector(".note-copy-btn").onclick=async e=>{
     try{
      await navigator.clipboard.writeText(md);
      e.target.textContent="Copied!";
      setTimeout(()=>{e.target.textContent="Copy";},1600);
     }catch(err){alert(md);}
    };
    card.querySelector(".note-dl-btn").onclick=async ()=>{
     const slug=(s.topic||"notes").toLowerCase().replace(/[^a-z0-9]+/g,"-");
     await downloadSessionPdf({
      topic:s.topic,
      technique:s.technique,
      techniqueName:techName,
      date:s.date,
      notes:s.notes,
      metadataJson:s.metadataJson
     },`${slug}-${s.technique}.pdf`);
    };
    list.append(card);
   });
  };

  search.oninput=paint;
  filter.onchange=paint;
  paint();
 }

 function auth(){
  const f=$("auth-form");if(!f)return;
  const isSignup=document.body.dataset.page==="signup";
  f.onsubmit=async e=>{
   e.preventDefault();
   $("auth-message").textContent="";
   const fd=new FormData(f);
   const email=String(fd.get("email")||"").trim();
   const password=String(fd.get("password")||"");
   if(isSignup && password.length<8){
    $("auth-message").textContent="Password must contain at least 8 characters.";
    return;
   }
   try{
    if(isSignup){
     await StudyApi.signup({name:String(fd.get("name")||"").trim(),email,password});
     location.href="onboarding.jsp";
    }else{
     await StudyApi.login({email,password});
     try{
      const prefs=await StudyApi.getPreferences();
      location.href=(prefs && prefs.purpose)?"index.jsp":"onboarding.jsp";
     }catch(err){
      location.href="index.jsp";
     }
    }
   }catch(err){
    $("auth-message").textContent=formatApiError(err);
   }
  };
 }

 const initApp=async ()=>{
  const page=document.body?.dataset?.page;
  if(page==="signin" || page==="signup"){
   auth();
   return;
  }
  wireSignOut();
  try{
   const user=await StudyApi.me();
   renderHeader(user);
  }catch(e){
   return;
  }
  const route=$("session-work")?"session":page;
  const handler=({today:dashboard,onboarding,plan:planPage,session:sessionPage,progress:progressPage,notes:notesPage}[route]);
  if(handler){
   await handler();
  }
 };

 if(document.readyState==="loading"){
  document.addEventListener("DOMContentLoaded",initApp);
 }else{
  initApp();
 }
})();
