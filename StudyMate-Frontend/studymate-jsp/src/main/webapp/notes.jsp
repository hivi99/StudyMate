<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<% String pageTitle="Saved notes"; String active="notes"; %>
<%@ include file="/WEB-INF/fragments/head.jspf" %><%@ include file="/WEB-INF/fragments/sidebar.jspf" %>
<div class="page-intro anim-fade-up"><span class="eyebrow">YOUR STUDY LIBRARY</span><h1>Saved notes</h1><p>Review, copy, or download the notes you created across Cornell, Spaced Repetition, Feynman, and Active Recall sessions.</p></div>

<section class="surface-card form-card" style="margin-bottom:20px">
 <div class="notes-toolbar">
  <input id="notes-search" placeholder="Search by topic or keyword..." style="flex:1;min-width:200px">
  <select id="notes-tech-filter">
   <option value="all">All techniques</option>
   <option value="cornell">Cornell notes</option>
   <option value="spaced">Spaced repetition</option>
   <option value="feynman">Feynman technique</option>
   <option value="active">Active recall</option>
   <option value="pomodoro">Pomodoro</option>
  </select>
 </div>
</section>

<div id="saved-notes-list" class="notes-grid"></div>
<div id="saved-notes-empty" class="surface-card empty-state" hidden>
 <div class="empty-icon"><svg class="ic" aria-hidden="true"><use href="#i-book"/></svg></div>
 <b>No saved notes yet</b>
 <p>Complete a Cornell, Spaced Repetition, Feynman, or Active Recall session and your notes will appear here.</p>
 <a class="btn btn-primary" href="plan.jsp">Go to my study plan</a>
</div>
<%@ include file="/WEB-INF/fragments/footer.jspf" %>
