INSERT INTO techniques (code, name, description, best_for) VALUES
('pomodoro', 'Pomodoro', 'Work in focused intervals with short breaks to maintain concentration.', 'MIXED'),
('feynman', 'Feynman technique', 'Explain a concept in simple language, identify gaps and revisit them.', 'THEORY'),
('active', 'Active recall', 'Retrieve information from memory instead of simply rereading notes.', 'PROBLEM'),
('spaced', 'Spaced repetition', 'Review information at increasing intervals to strengthen retention.', 'MEMORY'),
('cornell', 'Cornell notes', 'Organise notes into cues, detailed notes and a short summary.', 'NOTES');

INSERT INTO technique_steps (technique_id, step_order, title, description, minutes, notes_enabled)
SELECT id, 1, 'Focus on this topic', 'Work on one topic without distractions.', 25, FALSE FROM techniques WHERE code = 'pomodoro'
UNION ALL
SELECT id, 2, 'Take a short break', 'Step away, stretch and reset.', 5, FALSE FROM techniques WHERE code = 'pomodoro'
UNION ALL
SELECT id, 1, 'Explain the concept simply', 'Explain the topic as if teaching it to a beginner.', 10, TRUE FROM techniques WHERE code = 'feynman'
UNION ALL
SELECT id, 2, 'Find the gaps', 'Notice where your explanation becomes unclear. Write down the gaps.', 8, TRUE FROM techniques WHERE code = 'feynman'
UNION ALL
SELECT id, 3, 'Review and simplify', 'Revisit your material and explain the concept again in simple words.', 7, TRUE FROM techniques WHERE code = 'feynman'
UNION ALL
SELECT id, 1, 'Create questions', 'Turn the important ideas in this topic into questions.', 8, TRUE FROM techniques WHERE code = 'active'
UNION ALL
SELECT id, 2, 'Recall from memory', 'Close your notes and answer the questions without looking.', 10, TRUE FROM techniques WHERE code = 'active'
UNION ALL
SELECT id, 3, 'Check your answers', 'Compare your answers with your notes and record what you missed.', 7, TRUE FROM techniques WHERE code = 'active'
UNION ALL
SELECT id, 1, 'Recall what you remember', 'Write down everything you can remember about this topic.', 8, TRUE FROM techniques WHERE code = 'spaced'
UNION ALL
SELECT id, 2, 'Review your material', 'Check your notes and fill the gaps in your memory.', 10, TRUE FROM techniques WHERE code = 'spaced'
UNION ALL
SELECT id, 3, 'Plan your next review', 'Schedule another short review to strengthen long-term memory.', 5, TRUE FROM techniques WHERE code = 'spaced'
UNION ALL
SELECT id, 1, 'Take detailed notes', 'Write the key information in the notes section.', 12, TRUE FROM techniques WHERE code = 'cornell'
UNION ALL
SELECT id, 2, 'Create cue questions', 'Add short questions or keywords that prompt your memory.', 8, TRUE FROM techniques WHERE code = 'cornell'
UNION ALL
SELECT id, 3, 'Write a summary', 'Summarise the main ideas in your own words.', 5, TRUE FROM techniques WHERE code = 'cornell';
