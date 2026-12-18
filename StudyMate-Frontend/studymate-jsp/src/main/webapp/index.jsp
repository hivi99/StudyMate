<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<% String pageTitle="Dashboard"; String active="today"; %>
<%@ include file="/WEB-INF/fragments/head.jspf" %><%@ include file="/WEB-INF/fragments/sidebar.jspf" %>
<section class="welcome-banner">
 <div class="banner-copy"><span class="pill pill-white">YOUR DAILY OVERVIEW</span><h1 id="hello">Welcome back!</h1><p id="goal-line">Small steps today create big results tomorrow.</p>
 <div class="banner-progress"><div class="progress-track"><i id="overall-progress"></i></div><span id="progress-label">0% completed</span></div>
 <a class="btn btn-white" href="plan.jsp">View my study plan <span>→</span></a></div>
 <div class="banner-art"><div class="art-circle"><div class="art-book"><svg class="art-book-icon" aria-hidden="true"><use href="#i-book"/></svg></div></div><div class="floating-note">Keep going!<b>You're doing great.</b></div></div>
</section>
<div class="section-heading"><div><span class="eyebrow">AT A GLANCE</span><h3>Your study activity</h3></div><a class="text-link" href="progress.jsp">View progress →</a></div>
<div class="stats-grid">
 <article class="stat-card"><span class="stat-icon icon-mint"><svg class="ic"><use href="#i-check"/></svg></span><div><strong id="stat-sessions">0</strong><small>Sessions completed</small></div></article>
 <article class="stat-card"><span class="stat-icon icon-peach"><svg class="ic"><use href="#i-flame"/></svg></span><div><strong id="stat-streak">0</strong><small>Day streak</small></div></article>
 <article class="stat-card"><span class="stat-icon icon-lavender"><svg class="ic"><use href="#i-book"/></svg></span><div><strong id="stat-covered">0</strong><small>Topics covered</small></div></article>
 <article class="stat-card"><span class="stat-icon icon-blue"><svg class="ic"><use href="#i-target"/></svg></span><div><strong id="stat-left">0</strong><small>Topics remaining</small></div></article>
</div>
<div class="dashboard-columns">
 <section class="surface-card"><div class="card-heading"><div><span class="eyebrow">FOCUS FOR TODAY</span><h3>Today's tasks</h3></div><span class="count-chip" id="today-count">0 tasks</span></div><div id="today-tasks" class="task-list"></div><div id="today-empty" class="empty-state"><div class="empty-icon"><svg class="ic" aria-hidden="true"><use href="#i-sparkle"/></svg></div><b>Your day is open</b><p>Create a study goal and your tasks will appear here.</p><a class="btn btn-primary" href="plan.jsp">Create a study plan</a></div></section>
 <section class="surface-card"><div class="card-heading"><div><span class="eyebrow">COMING NEXT</span><h3>Upcoming sessions</h3></div><a class="text-link" href="plan.jsp">See plan</a></div><div id="upcoming-tasks" class="task-list"></div><div id="upcoming-empty" class="muted-empty">Your upcoming sessions will show here.</div></section>
</div>
<%@ include file="/WEB-INF/fragments/footer.jspf" %>
