let allGuides = [];
let personalNotesLoaded = false;

document.addEventListener('DOMContentLoaded', async () => {
    const user = await checkAuth();
    if (user && user.role !== 'STUDENT') {
        window.location.href = '/login.html';
        return;
    }

    await loadStudyGuides();

    document.getElementById('guideSearch').addEventListener('input', renderGuides);
    document.getElementById('guideCategoryFilter').addEventListener('change', renderGuides);
});

async function loadStudyGuides() {
    try {
        allGuides = await api.get('/study-notes');
        const sel = document.getElementById('guideCategoryFilter');
        const cats = [...new Set(allGuides.map(g => g.category))].sort();
        cats.forEach(c => {
            const opt = document.createElement('option');
            opt.value = c;
            opt.textContent = c;
            sel.appendChild(opt);
        });
        renderGuides();
    } catch (err) {
        console.error(err);
        document.getElementById('guidesGrid').innerHTML =
            '<p style="color:#ef4444;">Failed to load study notes.</p>';
    }
}

function renderGuides() {
    const q = document.getElementById('guideSearch').value.trim().toLowerCase();
    const cat = document.getElementById('guideCategoryFilter').value;

    const filtered = allGuides.filter(g => {
        const matchQ = !q || g.title.toLowerCase().includes(q)
            || (g.description && g.description.toLowerCase().includes(q))
            || (g.highlights && g.highlights.toLowerCase().includes(q));
        const matchC = !cat || g.category === cat;
        return matchQ && matchC;
    });

    const grid = document.getElementById('guidesGrid');
    if (filtered.length === 0) {
        grid.innerHTML = '<p style="color:var(--text-secondary);">No matching study guides found.</p>';
        return;
    }

    grid.innerHTML = filtered.map(g => `
        <div class="guide-card">
            <div>
                <span class="cat-badge">${escapeHtml(g.category)}</span>
                <h3 style="margin:0 0 0.45rem; font-size:1.08rem;">${escapeHtml(g.title)}</h3>
                <p style="font-size:0.88rem; color:var(--text-secondary);">${escapeHtml(g.description || '')}</p>
                ${g.highlights ? `
                    <div class="formula-strip">
                        <strong style="color:var(--text-primary);"><i class="fas fa-bolt" style="color:#f59e0b;"></i> Key Formulas:</strong><br>
                        ${escapeHtml(g.highlights)}
                    </div>
                ` : ''}
            </div>
            <div class="guide-actions">
                <button class="btn btn-outline btn-small" onclick="openPdf(${g.id}, '${escapeAttr(g.downloadUrl)}', '${escapeAttr(g.fileName || 'study-note.pdf')}', false)">
                    <i class="fas fa-eye"></i> View PDF
                </button>
                <button class="btn btn-small" onclick="openPdf(${g.id}, '${escapeAttr(g.downloadUrl)}', '${escapeAttr(g.fileName || 'study-note.pdf')}', true)">
                    <i class="fas fa-download"></i> Download
                </button>
            </div>
        </div>
    `).join('');
}

async function openPdf(id, url, fileName, download) {
    // Static /notes/*.pdf can be opened directly; uploaded /api/study-notes/{id}/pdf needs Bearer token
    if (url.startsWith('/notes/')) {
        if (download) {
            const a = document.createElement('a');
            a.href = url;
            a.download = fileName;
            document.body.appendChild(a);
            a.click();
            a.remove();
        } else {
            window.open(url, '_blank');
        }
        return;
    }

    try {
        const token = localStorage.getItem('token');
        const resp = await fetch(url, {
            headers: { 'Authorization': `Bearer ${token}` }
        });
        if (!resp.ok) throw new Error('Failed to fetch PDF');
        const blob = await resp.blob();
        const blobUrl = URL.createObjectURL(blob);
        if (download) {
            const a = document.createElement('a');
            a.href = blobUrl;
            a.download = fileName;
            document.body.appendChild(a);
            a.click();
            a.remove();
        } else {
            window.open(blobUrl, '_blank');
        }
    } catch (err) {
        alert('Could not open PDF: ' + err.message);
    }
}

function switchNotesTab(tab) {
    document.getElementById('guidesPane').style.display = tab === 'guides' ? 'block' : 'none';
    document.getElementById('flashcardsPane').style.display = tab === 'flashcards' ? 'block' : 'none';
    document.getElementById('myNotesPane').style.display = tab === 'myNotes' ? 'block' : 'none';

    document.getElementById('tabGuidesBtn').classList.toggle('active', tab === 'guides');
    document.getElementById('tabFlashcardsBtn').classList.toggle('active', tab === 'flashcards');
    document.getElementById('tabMyNotesBtn').classList.toggle('active', tab === 'myNotes');

    if (tab === 'flashcards') filterFlashcards();
    if (tab === 'myNotes' && !personalNotesLoaded) loadPersonalNotes();
}

async function loadPersonalNotes() {
    const container = document.getElementById('myNotesContainer');
    try {
        const notes = await api.get('/notes');
        personalNotesLoaded = true;
        if (!notes || notes.length === 0) {
            container.innerHTML = `
                <div class="card" style="text-align:center; padding:2.5rem;">
                    <i class="fas fa-sticky-note" style="font-size:2.2rem; color:var(--text-secondary); margin-bottom:0.75rem;"></i>
                    <h3>No Practice Notes Yet</h3>
                    <p style="color:var(--text-secondary); margin-top:6px;">Open any topic in Categories and use the "My Notes for this Topic" panel while practicing!</p>
                </div>
            `;
            return;
        }
        container.innerHTML = notes.map(n => `
            <div class="personal-note-card">
                <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:0.5rem;">
                    <h3 style="margin:0; font-size:1.05rem;">${escapeHtml(n.topicName)}</h3>
                    <span style="font-size:0.8rem; color:var(--text-secondary);">Updated: ${new Date(n.updatedAt).toLocaleString()}</span>
                </div>
                <textarea id="noteText-${n.topicId}">${escapeHtml(n.content || '')}</textarea>
                <div style="display:flex; justify-content:flex-end; align-items:center; gap:0.75rem; margin-top:0.65rem;">
                    <span id="noteSaved-${n.topicId}" style="color:#10b981; font-size:0.82rem; display:none;"><i class="fas fa-check-circle"></i> Saved</span>
                    <button class="btn btn-small" onclick="saveTopicNote(${n.topicId})"><i class="fas fa-save"></i> Save Changes</button>
                </div>
            </div>
        `).join('');
    } catch (err) {
        container.innerHTML = '<p style="color:#ef4444;">Failed to load personal notes.</p>';
    }
}

async function saveTopicNote(topicId) {
    const content = document.getElementById(`noteText-${topicId}`).value;
    try {
        await api.put(`/notes/${topicId}`, { content });
        const msg = document.getElementById(`noteSaved-${topicId}`);
        msg.style.display = 'inline';
        setTimeout(() => { msg.style.display = 'none'; }, 2500);
    } catch (err) {
        alert('Failed to save note.');
    }
}

function escapeHtml(str) {
    return String(str ?? '').replace(/[&<>"']/g, m => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[m]));
}

function escapeAttr(str) {
    return String(str ?? '').replace(/'/g, "\\'");
}

// ─────────────────────────────────────────────
// QUICK FORMULA FLASHCARDS (FLIP & REVISE)
// ─────────────────────────────────────────────
const FLASHCARDS = [
    { id: 1, cat: 'Aptitude', front: 'Successive % change of a% and b%', back: 'Net % = a + b + (a × b) / 100\nIf +x% and -x%: always a LOSS of (x² / 100)%', ex: 'Ex: +20% then -20% => 20 - 20 - 4 = -4% (4% loss)' },
    { id: 2, cat: 'Aptitude', front: 'Price rises by R% — how much % must consumption drop to keep budget same?', back: 'Reduction % = [R / (100 + R)] × 100', ex: 'Ex: Sugar rises 25% => (25 / 125) × 100 = 20% reduction' },
    { id: 3, cat: 'Aptitude', front: 'Key Fraction-to-Percentage Shortcuts', back: '1/6 = 16.67% | 1/7 = 14.28% | 1/8 = 12.5%\n1/9 = 11.11% | 1/11 = 9.09% | 3/8 = 37.5%', ex: 'Tip: 37.5% of 64 = (3/8) × 64 = 24' },
    { id: 4, cat: 'Aptitude', front: 'How many trailing zeroes are in n! (factorial)?', back: 'Zeroes = floor(n/5) + floor(n/25) + floor(n/125) + ...', ex: 'Ex: 100! => 20 + 4 = 24 trailing zeroes' },
    { id: 5, cat: 'Aptitude', front: 'Divisibility rule for 11', back: '|(Sum of odd-place digits) - (Sum of even-place digits)| must be 0 or divisible by 11.', ex: 'Ex: 1331 => (1+3) - (3+1) = 0 (Divisible by 11)' },
    { id: 6, cat: 'Aptitude', front: 'HCF and LCM relation & Fractions rule', back: 'HCF(a,b) × LCM(a,b) = a × b\nHCF(fractions) = HCF(num) / LCM(den)', ex: 'LCM(fractions) = LCM(num) / HCF(den)' },
    { id: 7, cat: 'Aptitude', front: 'Dishonest Dealer using false weight', back: 'Gain % = ((True Weight - Used Weight) / Used Weight) × 100', ex: 'Ex: Uses 800g for 1kg => (200/800)×100 = 25%' },
    { id: 8, cat: 'Aptitude', front: 'CP to MP ratio with Discount D% and Profit P%', back: 'CP / MP = (100 - D%) / (100 + P%)', ex: 'Saves 2 steps in Marked Price problems!' },
    { id: 9, cat: 'Aptitude', front: 'Average Speed for two equal distances at speeds x and y', back: 'Average Speed = (2 × x × y) / (x + y)\nkm/h → m/s: multiply by 5/18', ex: 'Ex: 40 km/h & 60 km/h => 4800 / 100 = 48 km/h' },
    { id: 10, cat: 'Aptitude', front: 'Boats & Streams Formulas', back: 'Downstream (D) = B + S | Upstream (U) = B - S\nBoat speed B = (D + U)/2 | Stream S = (D - U)/2', ex: 'Ex: Down=15, Up=5 => Stream = (15-5)/2 = 5 km/h' },
    { id: 11, cat: 'Aptitude', front: 'Time & Work: A takes x days, B takes y days. Together?', back: 'Together = (x × y) / (x + y) days\nChain Rule: (M1 × D1 × H1) / W1 = (M2 × D2 × H2) / W2', ex: 'Ex: 10 & 15 days => 150 / 25 = 6 days' },
    { id: 12, cat: 'DBMS & SQL', front: 'ACID Properties in DBMS', back: 'Atomicity (All or nothing) | Consistency (Valid state)\nIsolation (Concurrent txns) | Durability (Persisted after commit)', ex: 'Core SQL interview staple!' },
    { id: 13, cat: 'DBMS & SQL', front: '1NF, 2NF, 3NF, and BCNF in 1 line each', back: '1NF: Atomic values | 2NF: No partial dependency\n3NF: No transitive dependency | BCNF: Every determinant is a Super Key', ex: 'Higher NF reduces redundancy & anomalies.' },
    { id: 14, cat: 'DBMS & SQL', front: 'WHERE vs HAVING in SQL', back: 'WHERE filters individual rows BEFORE GROUP BY.\nHAVING filters aggregated groups AFTER GROUP BY.', ex: 'Ex: SELECT dept, COUNT(*) FROM emp GROUP BY dept HAVING COUNT(*) > 5;' },
    { id: 15, cat: 'DBMS & SQL', front: 'DELETE vs TRUNCATE vs DROP', back: 'DELETE: DML, row-by-row, rollbackable.\nTRUNCATE: DDL, removes all rows fast, keeps schema.\nDROP: DDL, removes table + schema completely.', ex: 'Remember: DROP deletes the whole table!' },
    { id: 16, cat: 'OS & OOPs', front: '4 Coffman Conditions for Deadlock', back: '1. Mutual Exclusion  2. Hold & Wait\n3. No Preemption     4. Circular Wait', ex: 'Breaking any ONE condition prevents deadlock.' },
    { id: 17, cat: 'OS & OOPs', front: 'Process vs Thread', back: 'Process: Independent memory space, heavy context switch.\nThread: Shares heap/code of its process, lightweight.', ex: 'Threads communicate faster via shared memory.' },
    { id: 18, cat: 'OS & OOPs', front: '== vs .equals() in Java', back: '== compares memory references (addresses) for objects.\n.equals() compares actual content/values.', ex: 'new String("a") == new String("a") is false, .equals() is true!' },
    { id: 19, cat: 'DSA', front: 'Must-Know Time Complexities', back: 'HashMap lookup: O(1) avg | Binary Search: O(log n)\nTwo Pointers / Kadane: O(n) | Merge Sort: O(n log n)', ex: 'Nested loops on n=10^5 => O(n²) TLE!' },
    { id: 20, cat: 'DSA', front: 'Which Traversal gives Sorted Output in a BST?', back: 'Inorder Traversal (Left → Root → Right)', ex: 'BFS uses Queue; DFS / Recursion uses Stack.' },
    { id: 21, cat: 'Reasoning', front: 'Shadow Direction Rule (Morning vs Evening)', back: 'Morning (Sun in East) → Shadow falls WEST\nEvening (Sun in West) → Shadow falls EAST', ex: 'If shadow is to your right in morning, you face SOUTH.' },
    { id: 22, cat: 'Reasoning', front: 'Rank in a Row Formula', back: 'Total = Left Rank + Right Rank - 1\nRight Rank = Total - Left Rank + 1', ex: 'Ex: 40 students, 12th from left => 40 - 12 + 1 = 29th from right.' },
    { id: 23, cat: 'Reasoning', front: 'Clock Angle Between Hour & Minute Hand', back: 'Angle = |30H - (11/2)M| degrees', ex: 'Ex: At 3:30 => |90 - 165| = 75°' },
    { id: 24, cat: 'Reasoning', front: 'Syllogism Either-Or Complementary Conditions', back: '1. Both conclusions must be individually false.\n2. Same subject & predicate.\n3. Complementary pair: Some + No OR All + Some Not.', ex: 'Check all 3 before marking Either I or II!' },
    { id: 25, cat: 'Aptitude', front: 'Simple Interest Doubling / N-Times Shortcut', back: 'Time for N times = (N - 1) × (Time to double)', ex: 'Ex: Doubles in 8 yrs => 4 times in (4-1)×8 = 24 years.' },
    { id: 26, cat: 'CN', front: 'TCP vs UDP (Transport Layer)', back: 'TCP: Connection-oriented, 3-way handshake, reliable, ordered.\nUDP: Connectionless, fast, no guarantee (video/DNS).', ex: 'HTTP, HTTPS, FTP use TCP.' },
    { id: 27, cat: 'CN', front: '7 Layers of OSI Model (Bottom to Top)', back: '1. Physical  2. Data Link  3. Network (IP)\n4. Transport (TCP/UDP)  5. Session  6. Presentation  7. Application', ex: 'Mnemonic: Please Do Not Throw Sausage Pizza Away' },
    { id: 28, cat: 'CN', front: 'Common Port Numbers to Remember', back: 'HTTP: 80 | HTTPS: 443 | SSH: 22 | FTP: 21\nDNS: 53 | MySQL: 3306', ex: 'Frequently asked in Accenture, Wipro, and TCS!' },
    { id: 29, cat: 'OS & OOPs', front: 'Virtual Memory & Paging vs Thrashing', back: 'Paging eliminates external fragmentation.\nThrashing occurs when CPU spends more time swapping pages than executing.', ex: 'LRU (Least Recently Used) is a common page replacement policy.' },
    { id: 30, cat: 'DSA', front: 'Prefix Sum + HashMap Pattern', back: 'Store count of seen prefix sums: map[0] = 1.\nSubarrays ending at i with sum k = map[currSum - k].', ex: 'Solves Subarray Sum Equals K in O(n) even with negatives!' }
];

const FC_STATE_KEY = 'techprep_flashcard_state_v1';
let fcFiltered = [...FLASHCARDS];
let fcIndex = 0;

function getFcState() {
    try { return JSON.parse(localStorage.getItem(FC_STATE_KEY) || '{}'); }
    catch { return {}; }
}

function filterFlashcards() {
    const cat = document.getElementById('fcCatFilter').value;
    const reviewOnly = document.getElementById('fcReviewOnly').checked;
    const state = getFcState();

    fcFiltered = FLASHCARDS.filter(c => {
        const matchCat = !cat || c.cat === cat;
        const matchRev = !reviewOnly || state[c.id] !== 'gotit';
        return matchCat && matchRev;
    });
    fcIndex = 0;
    renderFlashcard();
}

function renderFlashcard() {
    const state = getFcState();
    const mastered = FLASHCARDS.filter(c => state[c.id] === 'gotit').length;
    document.getElementById('fcProgressText').textContent = `Mastered: ${mastered} / ${FLASHCARDS.length}`;

    const cardEl = document.getElementById('fcCard');
    cardEl.classList.remove('flipped');

    if (fcFiltered.length === 0) {
        document.getElementById('fcCounter').textContent = '0 / 0';
        document.getElementById('fcCatBadge').textContent = 'Done';
        document.getElementById('fcFrontText').textContent = 'All cards in this filter are mastered!';
        document.getElementById('fcBackText').textContent = 'Uncheck "Review Again Only" or click Reset to revise again.';
        document.getElementById('fcExampleText').textContent = '';
        return;
    }

    const c = fcFiltered[fcIndex];
    document.getElementById('fcCounter').textContent = `${fcIndex + 1} / ${fcFiltered.length}`;
    document.getElementById('fcCatBadge').textContent = c.cat + (state[c.id] === 'gotit' ? ' · ✓ Mastered' : '');
    document.getElementById('fcFrontText').textContent = c.front;
    document.getElementById('fcBackText').textContent = c.back;
    document.getElementById('fcExampleText').textContent = c.ex || '';
}

function flipFlashcard() {
    document.getElementById('fcCard').classList.toggle('flipped');
}

function moveFlashcard(dir) {
    if (fcFiltered.length === 0) return;
    fcIndex = (fcIndex + dir + fcFiltered.length) % fcFiltered.length;
    renderFlashcard();
}

function markFlashcard(status) {
    if (fcFiltered.length === 0) return;
    const c = fcFiltered[fcIndex];
    const state = getFcState();
    state[c.id] = status;
    localStorage.setItem(FC_STATE_KEY, JSON.stringify(state));

    if (document.getElementById('fcReviewOnly').checked && status === 'gotit') {
        filterFlashcards();
    } else {
        moveFlashcard(1);
    }
}

function resetFlashcards() {
    localStorage.removeItem(FC_STATE_KEY);
    filterFlashcards();
}

