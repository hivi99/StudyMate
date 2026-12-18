<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<% String pageTitle="My study plan"; String active="plan"; %>
<%@ include file="/WEB-INF/fragments/head.jspf" %><%@ include file="/WEB-INF/fragments/sidebar.jspf" %>
<div class="page-intro"><span class="eyebrow">PLAN WITH PURPOSE</span><h1>Your study plan</h1><p>Review your active target and scheduled sessions, or create a new plan.</p></div>

<section class="surface-card form-card" id="active-plan-card" hidden>
 <div class="card-heading">
  <div><span class="eyebrow">ACTIVE TARGET</span><h2 id="active-plan-title">Study goal</h2><p class="muted" id="active-plan-meta"></p></div>
  <button type="button" class="btn btn-outline" id="show-new-plan-btn">+ New study plan</button>
 </div>
 <div id="active-plan-topics" class="topic-chips" style="margin:14px 0 18px"></div>
 <div id="active-plan-tasks" class="task-list"></div>
</section>

<form class="surface-card form-card" id="plan-form">
 <div class="form-section-title"><span class="step-dot">1</span><div><h3>Your goal</h3><p>What do you want to achieve?</p></div></div>
 <div class="field-grid"><label class="field">Study goal<input name="goal" required placeholder="e.g. Prepare for Data Structures exam"></label><label class="field">Target date<input name="deadline" type="date" required id="deadline"></label></div>
 <div class="form-section-title"><span class="step-dot">2</span><div><h3>Your topics</h3><p>Add each chapter or topic you want to study.</p></div></div>
 <div class="topic-entry"><input id="topic-input" placeholder="Type a topic and press Add"><button class="btn btn-outline" type="button" id="add-topic">+ Add topic</button></div><div id="topic-list" class="topic-chips"><span class="muted">No topics added yet.</span></div><input type="hidden" name="topics" id="topics-value">
 <div class="form-section-title"><span class="step-dot">3</span><div><h3>Choose your routine</h3><p>Set a daily time target and learning style.</p></div></div>
 <div class="field-grid"><label class="field">Daily study time<select name="minutes"><option value="30">30 minutes</option><option value="60" selected>1 hour</option><option value="90">1 hour 30 minutes</option><option value="120">2 hours</option></select></label><label class="field">Material type<select name="material" id="material"><option value="theory">Theory / concepts</option><option value="problem">Problem solving</option><option value="memory">Memorisation</option><option value="mixed">Mixed subjects</option></select></label></div>
 <div class="recommend-box"><div class="recommend-symbol"><svg class="ic" aria-hidden="true"><use href="#i-sparkle"/></svg></div><div><b>StudyMate recommendation</b><p id="recommendation-text">Feynman technique is a good starting point for understanding concepts.</p></div></div>
 <label class="field">Study technique<select name="technique" id="technique"><option value="auto">Recommend the best technique</option><option value="pomodoro">Pomodoro</option><option value="feynman">Feynman technique</option><option value="active">Active recall</option><option value="spaced">Spaced repetition</option><option value="cornell">Cornell notes</option></select></label>
 <p class="form-error" id="plan-error" role="status"></p><button class="btn btn-primary" type="submit">Generate my study plan <svg class="ic button-icon" aria-hidden="true"><use href="#i-arrow-right"/></svg></button>
</form>
<%@ include file="/WEB-INF/fragments/footer.jspf" %>
