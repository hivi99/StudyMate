<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<% String pageTitle="Guided study session"; String active="plan"; %>
<%@ include file="/WEB-INF/fragments/head.jspf" %><%@ include file="/WEB-INF/fragments/sidebar.jspf" %>
<div class="session-layout">
 <div class="page-intro anim-fade-up">
  <span class="eyebrow">YOUR FOCUS TIME</span>
  <h1 id="session-topic">Study session</h1>
  <p id="session-technique" class="muted">Follow each step at your own pace.</p>
  <div id="spaced-round-badge" class="pill" hidden style="margin-top:8px"></div>
 </div>

 <div id="spaced-timeline-bar" class="surface-card spaced-timeline-card" hidden></div>

 <section class="surface-card session-card anim-fade-up" id="session-work">
  <div class="session-topline"><span class="pill" id="session-tech-pill">POMODORO</span><span id="step-counter" class="muted">Step 1 of 2</span></div>
  <div class="session-progress"><div class="progress-track"><i id="step-progress" style="width:0%"></i></div></div>

  <div class="session-center" id="session-step-body">
   <div class="session-icon" id="session-icon"><svg class="tech-logo" aria-hidden="true"><use href="#t-pomodoro"/></svg></div>
   <h2 id="step-title">Focus on this topic</h2>
   <p id="step-description" class="muted">Give this topic your full attention.</p>

   <div id="timer-panel" class="timer-panel" hidden>
    <div id="pomodoro-presets" class="pomo-presets" hidden>
     <button type="button" class="btn btn-outline pomo-preset active" data-focus="25" data-short="5" data-long="15">25 / 5</button>
     <button type="button" class="btn btn-outline pomo-preset" data-focus="50" data-short="10" data-long="20">50 / 10</button>
     <button type="button" class="btn btn-outline pomo-preset" data-focus="custom">Custom</button>
    </div>
    <div id="pomodoro-custom-box" class="pomo-custom" hidden>
     <label>Focus (m)<input type="number" id="pomo-custom-focus" min="1" max="120" value="25"></label>
     <label>Short break<input type="number" id="pomo-custom-short" min="1" max="45" value="5"></label>
     <label>Long break<input type="number" id="pomo-custom-long" min="5" max="60" value="15"></label>
     <label>Cycles<input type="number" id="pomo-custom-cycles" min="1" max="8" value="4"></label>
     <button type="button" class="btn btn-primary" id="pomo-apply-custom">Apply</button>
    </div>
    <div id="pomo-cycle-badge" class="pomo-cycle-badge" hidden>Cycle 1 of 4 · Focus</div>
    <div class="timer-ring-wrap" id="timer-ring-wrap">
     <svg class="timer-ring" viewBox="0 0 220 220" aria-hidden="true">
      <circle class="timer-ring-bg" cx="110" cy="110" r="96"></circle>
      <circle class="timer-ring-progress" id="timer-ring-progress" cx="110" cy="110" r="96" stroke-dasharray="603.19" stroke-dashoffset="0"></circle>
     </svg>
     <div class="timer-ring-inner">
      <span class="timer-status-badge" id="timer-status">READY</span>
      <div class="timer-display" id="timer-display">25:00</div>
      <span class="timer-sublabel" id="timer-sublabel">25 min interval</span>
     </div>
    </div>
    <p class="muted timer-hint" id="timer-hint">Stay present. One step at a time.</p>
    <div class="timer-controls">
     <button type="button" class="btn btn-primary" id="timer-toggle">Start focus timer</button>
     <button type="button" class="btn btn-outline" id="timer-reset" title="Reset timer">Reset</button>
     <button type="button" class="btn btn-outline" id="timer-skip" hidden>Skip phase</button>
    </div>
   </div>

   <div id="notes-panel" hidden>
    <label class="field">Your notes<textarea id="session-notes" rows="5" placeholder="Write what you learned, questions or key points..."></textarea></label>
   </div>

   <div id="technique-workspace" class="technique-workspace"></div>
  </div>

  <p class="form-error" id="session-error" role="status"></p>
  <div class="session-actions"><a href="index.jsp" class="btn btn-outline">Exit session</a><button type="button" class="btn btn-primary" id="next-session-step">Next step</button></div>
 </section>

 <section class="surface-card rating-card anim-pop" id="rating-panel" hidden>
  <div class="success-mark">✓</div>
  <h2>Session complete!</h2>
  <p class="muted" id="rating-prompt">How useful was this study session?</p>
  <div id="rating-summary" class="muted small" style="margin-bottom:10px"></div>
  <div class="rating-options" id="rating-options">
   <button type="button" data-rating="1">1</button>
   <button type="button" data-rating="2">2</button>
   <button type="button" data-rating="3">3</button>
   <button type="button" data-rating="4">4</button>
   <button type="button" data-rating="5">5</button>
  </div>
  <div id="recall-ease-options" class="recall-ease-grid" hidden>
   <button type="button" class="ease-btn ease-hard" data-ease="hard" data-rating="2"><b>Forgot / Hard</b><small>Review again tomorrow (+1 day)</small></button>
   <button type="button" class="ease-btn ease-good" data-ease="good" data-rating="4"><b>Good</b><small>Keep planned schedule</small></button>
   <button type="button" class="ease-btn ease-easy" data-ease="easy" data-rating="5"><b>Easy</b><small>Push next review (+2 days)</small></button>
  </div>
  <p class="muted small" id="rating-scale-hint">1 = Not useful · 5 = Very useful</p>
  <button type="button" class="btn btn-primary" id="save-rating" disabled>Save and view progress</button>
 </section>
</div>
<%@ include file="/WEB-INF/fragments/footer.jspf" %>
