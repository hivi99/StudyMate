<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<% String pageTitle="Your progress"; String active="progress"; %>
<%@ include file="/WEB-INF/fragments/head.jspf" %><%@ include file="/WEB-INF/fragments/sidebar.jspf" %>
<div class="page-intro"><span class="eyebrow">CONSISTENCY BUILDS RESULTS</span><h1>Look how far you've come.</h1><p>Every completed session is progress. Keep showing up for your goals.</p></div>
<div class="stats-grid progress-stats">
 <article class="stat-card"><span class="stat-icon icon-mint"><svg class="ic"><use href="#i-check"/></svg></span><div><strong id="p-sessions">0</strong><small>Sessions completed</small></div></article>
 <article class="stat-card"><span class="stat-icon icon-peach"><svg class="ic"><use href="#i-flame"/></svg></span><div><strong id="p-streak">0</strong><small>Current streak</small></div></article>
 <article class="stat-card"><span class="stat-icon icon-lavender"><svg class="ic"><use href="#i-book"/></svg></span><div><strong id="p-topics">0</strong><small>Topics covered</small></div></article>
 <article class="stat-card"><span class="stat-icon icon-blue"><svg class="ic"><use href="#i-clock"/></svg></span><div><strong id="p-minutes">0</strong><small>Focus minutes</small></div></article>
</div>
<div class="dashboard-columns progress-columns"><section class="surface-card"><div class="card-heading"><div><span class="eyebrow">YOUR CONSISTENCY</span><h3>Last 7 days</h3></div></div><div class="week-chart" id="week-chart"></div></section>
<section class="surface-card"><div class="card-heading"><div><span class="eyebrow">TECHNIQUE INSIGHTS</span><h3>Average session rating</h3></div></div><div id="technique-stats" class="technique-stats"></div><p class="muted-empty" id="no-ratings">Complete and rate a session to see your insights.</p></section></div>
<section class="surface-card recent-card"><div class="card-heading"><div><span class="eyebrow">YOUR ACTIVITY</span><h3>Recent sessions</h3></div></div><div id="recent-sessions" class="task-list"></div><p class="muted-empty" id="no-recent">Your completed sessions will appear here.</p></section>
<%@ include file="/WEB-INF/fragments/footer.jspf" %>
