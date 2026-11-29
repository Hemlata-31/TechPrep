let currentCompany = '';
let questions = [];
let currIdx = 0;
let answers = {}; // idx -> { chosen, isCorrect }

document.addEventListener('DOMContentLoaded', async () => {
    const user = await checkAuth();
    if (user && user.role !== 'STUDENT') {
        window.location.href = '/login.html';
        return;
    }
    await loadCompanies();
});

async function loadCompanies() {
    const grid = document.getElementById('companyGrid');
    try {
        const list = await api.get('/company-prep/companies');
        grid.innerHTML = list.map(c => `
            <div class="company-card">
                <div class="company-stripe" style="background:${c.color};"></div>
                <div>
                    <div class="company-logo-pill" style="background:${c.color};">${escapeHtml(c.name)}</div>
                    <h3 style="margin:0 0 0.4rem;">${escapeHtml(c.subtitle)}</h3>
                    <p style="font-size:0.88rem; color:var(--text-secondary); margin-bottom:1rem;">${escapeHtml(c.pattern)}</p>
                </div>
                <div style="display:flex; justify-content:space-between; align-items:center;">
                    <span style="font-size:0.85rem; font-weight:600; color:var(--text-secondary);">
                        <i class="fas fa-layer-group"></i> ${c.questionCount} Real PYQs
                    </span>
                    <button class="btn btn-small" onclick="startCompanyQuiz('${escapeAttr(c.name)}')">
                        Practice <i class="fas fa-arrow-right"></i>
                    </button>
                </div>
            </div>
        `).join('');
    } catch (err) {
        grid.innerHTML = '<p style="color:#ef4444;">Failed to load companies.</p>';
    }
}

async function startCompanyQuiz(companyName) {
    currentCompany = companyName;
    try {
        questions = await api.get(`/company-prep/${encodeURIComponent(companyName)}`);
        if (!questions || questions.length === 0) {
            alert('No questions available yet for ' + companyName);
            return;
        }
        currIdx = 0;
        answers = {};
        document.getElementById('companyListSection').style.display = 'none';
        document.getElementById('companyQuizSection').style.display = 'block';
        document.getElementById('quizCard').style.display = 'block';
        document.getElementById('quizResultCard').style.display = 'none';
        document.getElementById('backToCompaniesBtn').style.display = 'inline-flex';
        renderQuestion();
    } catch (err) {
        alert('Failed to load questions for ' + companyName);
    }
}

function renderQuestion() {
    const q = questions[currIdx];
    document.getElementById('quizCompanyBadge').textContent = currentCompany;
    document.getElementById('quizSectionBadge').textContent = `${q.section} · ${q.difficulty}`;
    document.getElementById('quizYearBadge').textContent = q.yearTag || 'PYQ';
    document.getElementById('quizProgressText').textContent = `${currIdx + 1} / ${questions.length}`;
    document.getElementById('quizQuestionText').textContent = q.questionText;

    document.getElementById('quizPrevBtn').disabled = currIdx === 0;
    document.getElementById('quizNextBtn').innerHTML = currIdx === questions.length - 1
        ? '<i class="fas fa-flag-checkered"></i> Finish'
        : 'Next <i class="fas fa-chevron-right"></i>';

    const optsEl = document.getElementById('quizOptions');
    const prevAns = answers[currIdx];

    optsEl.innerHTML = [['A', q.optionA], ['B', q.optionB], ['C', q.optionC], ['D', q.optionD]].map(([k, txt]) => {
        let cls = 'option-card';
        if (prevAns) {
            if (k === q.correctAnswer) cls += ' correct';
            else if (k === prevAns.chosen && !prevAns.isCorrect) cls += ' wrong';
        }
        return `
            <div class="${cls}" ${prevAns ? '' : `onclick="chooseOption('${k}')"`}>
                <span class="option-label">${k}</span>
                <span class="option-text">${escapeHtml(txt)}</span>
            </div>
        `;
    }).join('');

    const fb = document.getElementById('quizFeedback');
    if (prevAns) {
        fb.style.display = 'block';
        fb.innerHTML = `
            <div class="feedback-banner ${prevAns.isCorrect ? 'banner-success' : 'banner-error'}">
                <i class="fas ${prevAns.isCorrect ? 'fa-check-circle' : 'fa-times-circle'}"></i>
                <strong>${prevAns.isCorrect ? 'Correct!' : `Incorrect — Correct Answer is Option ${q.correctAnswer}`}</strong>
            </div>
            <div><strong>Explanation:</strong> ${escapeHtml(q.explanation || '')}</div>
        `;
    } else {
        fb.style.display = 'none';
    }
}

function chooseOption(chosen) {
    const q = questions[currIdx];
    const isCorrect = chosen === q.correctAnswer;
    answers[currIdx] = { chosen, isCorrect };
    renderQuestion();
}

function moveQuiz(dir) {
    if (dir === 1 && currIdx >= questions.length - 1) {
        showResults();
        return;
    }
    const next = currIdx + dir;
    if (next >= 0 && next < questions.length) {
        currIdx = next;
        renderQuestion();
    }
}

function showResults() {
    const total = questions.length;
    const correct = Object.values(answers).filter(a => a.isCorrect).length;
    const pct = Math.round((correct / total) * 100);

    document.getElementById('quizCard').style.display = 'none';
    document.getElementById('quizResultCard').style.display = 'block';
    document.getElementById('resultHeading').textContent = `${currentCompany} Practice Complete!`;
    document.getElementById('resultSubtext').textContent = `You scored ${correct} out of ${total} (${pct}% accuracy).`;

    if (pct >= 60 && typeof confetti === 'function') {
        confetti({ particleCount: 80, spread: 65, origin: { y: 0.6 } });
    }
}

function restartCompanyQuiz() {
    startCompanyQuiz(currentCompany);
}

function backToCompanies() {
    document.getElementById('companyQuizSection').style.display = 'none';
    document.getElementById('companyListSection').style.display = 'block';
    document.getElementById('backToCompaniesBtn').style.display = 'none';
}

function escapeHtml(str) {
    return String(str ?? '').replace(/[&<>"']/g, m => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[m]));
}

function escapeAttr(str) {
    return String(str ?? '').replace(/'/g, "\\'");
}

