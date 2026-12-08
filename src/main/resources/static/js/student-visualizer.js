let currentMode = 'binarySearch';
let steps = [];
let stepIdx = 0;
let playTimer = null;

document.addEventListener('DOMContentLoaded', async () => {
    const user = await checkAuth();
    if (user && user.role !== 'STUDENT') {
        window.location.href = '/login.html';
        return;
    }
    initBinarySearch();
});

function selectMode(mode, btn) {
    stopPlay();
    currentMode = mode;
    document.querySelectorAll('.viz-tab').forEach(b => b.classList.remove('active'));
    if (btn) btn.classList.add('active');

    if (mode === 'binarySearch') initBinarySearch();
    else if (mode === 'twoSum') initTwoSum();
    else if (mode === 'kadane') initKadane();
    else if (mode === 'bubbleSort') initBubbleSort();
    else if (mode === 'slidingWindow') initSlidingWindow();
    else if (mode === 'bst') initBstTraversal();
    else if (mode === 'stack') initStack();
    else if (mode === 'train') initTrain();
    else if (mode === 'codeTracer') initCodeTracer();
}

function stopPlay() {
    if (playTimer) {
        clearInterval(playTimer);
        playTimer = null;
    }
}

function togglePlay() {
    if (playTimer) {
        stopPlay();
        updatePlayBtn(false);
        return;
    }
    if (stepIdx >= steps.length - 1) stepIdx = 0;
    updatePlayBtn(true);
    playTimer = setInterval(() => {
        if (stepIdx < steps.length - 1) {
            stepIdx++;
            renderCurrentStep();
        } else {
            stopPlay();
            updatePlayBtn(false);
        }
    }, 950);
}

function stepForward() {
    stopPlay();
    updatePlayBtn(false);
    if (stepIdx < steps.length - 1) {
        stepIdx++;
        renderCurrentStep();
    }
}

function stepBackward() {
    stopPlay();
    updatePlayBtn(false);
    if (stepIdx > 0) {
        stepIdx--;
        renderCurrentStep();
    }
}

function resetSteps() {
    stopPlay();
    updatePlayBtn(false);
    stepIdx = 0;
    renderCurrentStep();
}

function updatePlayBtn(playing) {
    const btn = document.getElementById('playBtn');
    if (btn) {
        btn.innerHTML = playing
            ? '<i class="fas fa-pause"></i> Pause'
            : '<i class="fas fa-play"></i> Play';
    }
}

function dsaPlaybackButtons() {
    return `
        <button class="btn btn-small" id="playBtn" onclick="togglePlay()"><i class="fas fa-play"></i> Play</button>
        <button class="btn btn-outline btn-small" onclick="stepBackward()"><i class="fas fa-step-backward"></i> Prev</button>
        <button class="btn btn-outline btn-small" onclick="stepForward()"><i class="fas fa-step-forward"></i> Step</button>
        <button class="btn btn-outline btn-small" onclick="resetSteps()"><i class="fas fa-undo"></i> Reset</button>
    `;
}

// ─────────────────────────────────────────────
// 1. BINARY SEARCH
// ─────────────────────────────────────────────
function initBinarySearch() {
    document.getElementById('controlsBar').innerHTML = `
        <label style="font-size:0.85rem; font-weight:600;">Sorted Array:
            <input type="text" id="bsArr" value="-1, 0, 3, 5, 9, 12, 18" style="width:200px;">
        </label>
        <label style="font-size:0.85rem; font-weight:600;">Target:
            <input type="number" id="bsTarget" value="9" style="width:80px;">
        </label>
        <button class="btn btn-outline btn-small" onclick="buildBinarySearchSteps()">Apply</button>
        ${dsaPlaybackButtons()}
    `;
    buildBinarySearchSteps();
}

function buildBinarySearchSteps() {
    stopPlay();
    const nums = document.getElementById('bsArr').value.split(',').map(s => parseInt(s.trim(), 10)).filter(n => !isNaN(n)).sort((a, b) => a - b);
    const target = parseInt(document.getElementById('bsTarget').value, 10) || 0;
    steps = [];
    let l = 0, r = nums.length - 1;

    steps.push({ nums, l, r, mid: -1, found: -1, msg: `Start Binary Search for target = ${target}. Search range: [${l} .. ${r}].` });

    while (l <= r) {
        const mid = Math.floor((l + r) / 2);
        if (nums[mid] === target) {
            steps.push({ nums, l, r, mid, found: mid, msg: `mid = ${mid}: nums[${mid}] = ${nums[mid]} == ${target}. Found at index ${mid}!` });
            break;
        } else if (nums[mid] < target) {
            steps.push({ nums, l, r, mid, found: -1, msg: `mid = ${mid}: nums[${mid}] = ${nums[mid]} < ${target}. Discard left half → set L = ${mid + 1}.` });
            l = mid + 1;
        } else {
            steps.push({ nums, l, r, mid, found: -1, msg: `mid = ${mid}: nums[${mid}] = ${nums[mid]} > ${target}. Discard right half → set R = ${mid - 1}.` });
            r = mid - 1;
        }
    }
    if (steps[steps.length - 1].found === -1) {
        steps.push({ nums, l, r, mid: -1, found: -1, msg: `L (${l}) > R (${r}) — Target ${target} is not in the array (returns -1).` });
    }
    stepIdx = 0;
    renderCurrentStep();
}

// ─────────────────────────────────────────────
// 2. TWO POINTERS (TWO SUM)
// ─────────────────────────────────────────────
function initTwoSum() {
    document.getElementById('controlsBar').innerHTML = `
        <label style="font-size:0.85rem; font-weight:600;">Sorted Array:
            <input type="text" id="tsArr" value="2, 4, 7, 11, 15, 19" style="width:190px;">
        </label>
        <label style="font-size:0.85rem; font-weight:600;">Target:
            <input type="number" id="tsTarget" value="18" style="width:80px;">
        </label>
        <button class="btn btn-outline btn-small" onclick="buildTwoSumSteps()">Apply</button>
        ${dsaPlaybackButtons()}
    `;
    buildTwoSumSteps();
}

function buildTwoSumSteps() {
    stopPlay();
    const nums = document.getElementById('tsArr').value.split(',').map(s => parseInt(s.trim(), 10)).filter(n => !isNaN(n)).sort((a, b) => a - b);
    const target = parseInt(document.getElementById('tsTarget').value, 10) || 0;
    steps = [];
    let l = 0, r = nums.length - 1;

    steps.push({ nums, l, r, foundPair: null, msg: `Place L = 0 (${nums[l]}) and R = ${r} (${nums[r]}). Target = ${target}.` });

    while (l < r) {
        const sum = nums[l] + nums[r];
        if (sum === target) {
            steps.push({ nums, l, r, foundPair: [l, r], msg: `nums[${l}] + nums[${r}] = ${nums[l]} + ${nums[r]} = ${target} == Target! Pair found at [${l}, ${r}].` });
            break;
        } else if (sum < target) {
            steps.push({ nums, l, r, foundPair: null, msg: `Sum = ${nums[l]} + ${nums[r]} = ${sum} < ${target}. Need a larger sum → move L++ to ${l + 1}.` });
            l++;
        } else {
            steps.push({ nums, l, r, foundPair: null, msg: `Sum = ${nums[l]} + ${nums[r]} = ${sum} > ${target}. Need a smaller sum → move R-- to ${r - 1}.` });
            r--;
        }
    }
    if (!steps[steps.length - 1].foundPair) {
        steps.push({ nums, l, r, foundPair: null, msg: `Pointers met without finding target ${target}.` });
    }
    stepIdx = 0;
    renderCurrentStep();
}

// ─────────────────────────────────────────────
// 3. KADANE'S MAX SUBARRAY
// ─────────────────────────────────────────────
function initKadane() {
    document.getElementById('controlsBar').innerHTML = `
        <label style="font-size:0.85rem; font-weight:600;">Array:
            <input type="text" id="kdArr" value="-2, 1, -3, 4, -1, 2, 1, -5, 4" style="width:230px;">
        </label>
        <button class="btn btn-outline btn-small" onclick="buildKadaneSteps()">Apply</button>
        ${dsaPlaybackButtons()}
    `;
    buildKadaneSteps();
}

function buildKadaneSteps() {
    stopPlay();
    const nums = document.getElementById('kdArr').value.split(',').map(s => parseInt(s.trim(), 10)).filter(n => !isNaN(n));
    steps = [];
    if (nums.length === 0) return;

    let currSum = nums[0], maxSum = nums[0], start = 0, bestL = 0, bestR = 0;
    steps.push({ nums, i: 0, start, bestL, bestR, currSum, maxSum, msg: `Initialize currSum = ${currSum}, maxSum = ${maxSum} at index 0.` });

    for (let i = 1; i < nums.length; i++) {
        if (nums[i] > currSum + nums[i]) {
            currSum = nums[i];
            start = i;
        } else {
            currSum += nums[i];
        }
        if (currSum > maxSum) {
            maxSum = currSum;
            bestL = start;
            bestR = i;
        }
        steps.push({
            nums, i, start, bestL, bestR, currSum, maxSum,
            msg: `Index ${i} (${nums[i]}): currSum = ${currSum}, best maxSum = ${maxSum} (subarray [${bestL}..${bestR}]).`
        });
    }
    stepIdx = 0;
    renderCurrentStep();
}

// ─────────────────────────────────────────────
// 4. STACK (VALID PARENTHESES)
// ─────────────────────────────────────────────
function initStack() {
    document.getElementById('controlsBar').innerHTML = `
        <label style="font-size:0.85rem; font-weight:600;">Brackets String:
            <input type="text" id="stInput" value="{[()]}" style="width:160px;">
        </label>
        <button class="btn btn-outline btn-small" onclick="buildStackSteps()">Apply</button>
        ${dsaPlaybackButtons()}
    `;
    buildStackSteps();
}

function buildStackSteps() {
    stopPlay();
    const s = document.getElementById('stInput').value.trim();
    const match = { ')': '(', ']': '[', '}': '{' };
    const stack = [];
    steps = [];
    let valid = true;

    steps.push({ s, idx: -1, stack: [...stack], status: 'info', msg: `Scan "${s}" from left to right with an empty stack.` });

    for (let i = 0; i < s.length; i++) {
        const ch = s[i];
        if ('([{'.includes(ch)) {
            stack.push(ch);
            steps.push({ s, idx: i, stack: [...stack], status: 'push', msg: `Index ${i}: '${ch}' is an opening bracket → PUSH '${ch}' onto stack.` });
        } else {
            const top = stack[stack.length - 1];
            if (stack.length > 0 && top === match[ch]) {
                stack.pop();
                steps.push({ s, idx: i, stack: [...stack], status: 'pop', msg: `Index ${i}: '${ch}' matches top '${top}' → POP '${top}' from stack.` });
            } else {
                valid = false;
                steps.push({ s, idx: i, stack: [...stack], status: 'err', msg: `Index ${i}: '${ch}' does NOT match top '${top || 'empty'}' → Invalid Parentheses!` });
                break;
            }
        }
    }
    if (valid) {
        const ok = stack.length === 0;
        steps.push({
            s, idx: s.length, stack: [...stack], status: ok ? 'ok' : 'err',
            msg: ok ? 'End of string and stack is empty → Valid Parentheses (true)!' : 'End of string, but stack still has unclosed brackets → Invalid (false)!'
        });
    }
    stepIdx = 0;
    renderCurrentStep();
}

// ─────────────────────────────────────────────
// 5. TRAIN & PLATFORM (APTITUDE SIMULATOR)
// ─────────────────────────────────────────────
function initTrain() {
    document.getElementById('controlsBar').innerHTML = `
        <label style="font-size:0.85rem; font-weight:600;">Train (m):
            <input type="number" id="trLen" value="150" min="50" max="400" style="width:80px;">
        </label>
        <label style="font-size:0.85rem; font-weight:600;">Platform (m):
            <input type="number" id="plLen" value="250" min="50" max="500" style="width:80px;">
        </label>
        <label style="font-size:0.85rem; font-weight:600;">Speed (km/h):
            <input type="number" id="trSpeed" value="72" min="10" max="200" style="width:80px;">
        </label>
        <button class="btn btn-small" onclick="runTrainSim()"><i class="fas fa-play"></i> Run Simulation</button>
    `;
    renderTrainStatic();
}

function renderTrainStatic() {
    const L1 = parseFloat(document.getElementById('trLen').value) || 150;
    const L2 = parseFloat(document.getElementById('plLen').value) || 250;
    const kmh = parseFloat(document.getElementById('trSpeed').value) || 72;
    const ms = (kmh * 5) / 18;
    const time = (L1 + L2) / ms;

    document.getElementById('stageBox').innerHTML = `
        <div class="track-wrap">
            <div class="platform-box" id="platBox" style="left:240px; width:220px;">Platform (${L2}m)</div>
            <div class="train-box" id="trainBox" style="left:20px; width:130px;">Train (${L1}m)</div>
        </div>
        <div style="display:flex; gap:1.5rem; flex-wrap:wrap; font-size:0.9rem;">
            <span><strong>Total Distance:</strong> ${L1} + ${L2} = <b>${L1 + L2} m</b></span>
            <span><strong>Speed:</strong> ${kmh} × 5/18 = <b>${ms.toFixed(2)} m/s</b></span>
            <span><strong>Crossing Time:</strong> <b>${time.toFixed(2)} sec</b></span>
        </div>
    `;
    document.getElementById('narrationBox').innerHTML =
        `To completely cross the platform, the front of the train enters at the left edge and the <strong>tail</strong> must clear the right edge — traveling <strong>L1 + L2 = ${L1 + L2} m</strong>.`;
}

function runTrainSim() {
    stopPlay();
    renderTrainStatic();
    const train = document.getElementById('trainBox');
    let pos = 20;
    const targetPos = 470;
    playTimer = setInterval(() => {
        pos += 8;
        if (train) train.style.left = pos + 'px';
        if (pos >= targetPos) {
            stopPlay();
        }
    }, 35);
}

// ─────────────────────────────────────────────
// SHARED STEP RENDERER
// ─────────────────────────────────────────────
function renderCurrentStep() {
    const s = steps[stepIdx];
    if (!s) return;
    const stage = document.getElementById('stageBox');
    document.getElementById('narrationBox').innerHTML =
        `<strong>Step ${stepIdx + 1}/${steps.length}:</strong> ${s.msg}`;

    if (currentMode === 'binarySearch') {
        stage.innerHTML = `<div class="array-row">` + s.nums.map((v, i) => {
            let cls = 'arr-cell';
            let ptrs = [];
            if (i < s.l || i > s.r) cls += ' dim';
            if (i === s.found) cls += ' found';
            else if (i === s.mid) cls += ' active-mid';
            if (i === s.l) ptrs.push('L');
            if (i === s.mid) ptrs.push('M');
            if (i === s.r) ptrs.push('R');
            return `<div class="cell-wrap">
                <span class="ptr-tag">${ptrs.join(',')}</span>
                <div class="${cls}">${v}</div>
                <span class="idx-tag">${i}</span>
            </div>`;
        }).join('') + `</div>`;
    } else if (currentMode === 'twoSum') {
        stage.innerHTML = `<div class="array-row">` + s.nums.map((v, i) => {
            let cls = 'arr-cell';
            let ptrs = [];
            if (s.foundPair && (i === s.foundPair[0] || i === s.foundPair[1])) cls += ' found';
            else if (i === s.l) cls += ' active-left';
            else if (i === s.r) cls += ' active-right';
            if (i === s.l) ptrs.push('L');
            if (i === s.r) ptrs.push('R');
            return `<div class="cell-wrap">
                <span class="ptr-tag">${ptrs.join(',')}</span>
                <div class="${cls}">${v}</div>
                <span class="idx-tag">${i}</span>
            </div>`;
        }).join('') + `</div>`;
    } else if (currentMode === 'kadane') {
        stage.innerHTML = `
            <div style="display:flex; gap:1.5rem; font-weight:700;">
                <span>currSum = <span style="color:#3b82f6;">${s.currSum}</span></span>
                <span>maxSum = <span style="color:#10b981;">${s.maxSum}</span></span>
            </div>
            <div class="array-row">` + s.nums.map((v, idx) => {
            let cls = 'arr-cell';
            if (idx === s.i) cls += ' active-mid';
            else if (idx >= s.bestL && idx <= s.bestR) cls += ' best';
            return `<div class="cell-wrap">
                <span class="ptr-tag">${idx === s.i ? 'i' : ''}</span>
                <div class="${cls}">${v}</div>
                <span class="idx-tag">${idx}</span>
            </div>`;
        }).join('') + `</div>`;
    } else if (currentMode === 'stack') {
        const chars = s.s.split('').map((c, idx) => {
            let cls = 'arr-cell';
            if (idx === s.idx) cls += s.status === 'err' ? ' active-right' : ' active-mid';
            else if (idx < s.idx) cls += ' dim';
            return `<div class="cell-wrap"><div class="${cls}" style="min-width:42px; height:42px;">${c}</div></div>`;
        }).join('');
        const stackHtml = s.stack.map(ch => `<div class="stack-item">${ch}</div>`).join('');
        stage.innerHTML = `
            <div class="stack-layout">
                <div>
                    <div style="font-size:0.8rem; color:var(--text-secondary); margin-bottom:8px; text-align:center;">Input String</div>
                    <div class="array-row">${chars}</div>
                </div>
                <div>
                    <div style="font-size:0.8rem; color:var(--text-secondary); margin-bottom:8px; text-align:center;">Stack (LIFO)</div>
                    <div class="stack-bucket">${stackHtml}</div>
                </div>
            </div>`;
    } else if (currentMode === 'bubbleSort') {
        const maxVal = Math.max(...s.nums.map(Math.abs), 1);
        stage.innerHTML = `<div class="array-row" style="align-items:flex-end; min-height:170px;">` + s.nums.map((v, i) => {
            const h = Math.max(38, Math.round((Math.abs(v) / maxVal) * 140));
            let cls = 'arr-cell';
            if (i >= s.sortedFrom) cls += ' found';
            else if (s.comparing && (i === s.comparing[0] || i === s.comparing[1])) cls += s.swapped ? ' active-right' : ' active-mid';
            return `<div class="cell-wrap">
                <div class="${cls}" style="height:${h}px;">${v}</div>
                <span class="idx-tag">${i}</span>
            </div>`;
        }).join('') + `</div>`;
    } else if (currentMode === 'slidingWindow') {
        stage.innerHTML = `
            <div style="display:flex; gap:1.5rem; font-weight:700;">
                <span>windowSum = <span style="color:#3b82f6;">${s.winSum}</span></span>
                <span>maxSum = <span style="color:#10b981;">${s.maxSum}</span></span>
            </div>
            <div class="array-row">` + s.nums.map((v, i) => {
            let cls = 'arr-cell';
            if (i >= s.l && i <= s.r) cls += ' active-mid';
            else if (i >= s.bestL && i <= s.bestR) cls += ' best';
            return `<div class="cell-wrap">
                <span class="ptr-tag">${i === s.l ? 'L' : (i === s.r ? 'R' : '')}</span>
                <div class="${cls}">${v}</div>
                <span class="idx-tag">${i}</span>
            </div>`;
        }).join('') + `</div>`;
    } else if (currentMode === 'bst') {
        const nodes = [
            { val: 15, x: 240, y: 30, lx: 140, ly: 95, rx: 340, ry: 95 },
            { val: 8,  x: 140, y: 95, lx: 85,  ly: 165, rx: 195, ry: 165 },
            { val: 25, x: 340, y: 95, lx: 285, ly: 165, rx: 395, ry: 165 },
            { val: 4,  x: 85,  y: 165 },
            { val: 12, x: 195, y: 165 },
            { val: 20, x: 285, y: 165 },
            { val: 30, x: 395, y: 165 }
        ];
        const edgesSvg = nodes.filter(n => n.lx).map(n => `
            <line x1="${n.x}" y1="${n.y}" x2="${n.lx}" y2="${n.ly}" stroke="var(--border)" stroke-width="2.5"/>
            <line x1="${n.x}" y1="${n.y}" x2="${n.rx}" y2="${n.ry}" stroke="var(--border)" stroke-width="2.5"/>
        `).join('');
        const nodesSvg = nodes.map(n => {
            const isCurr = n.val === s.curr;
            const isVisited = s.visited.includes(n.val);
            const fill = isCurr ? '#f59e0b' : (isVisited ? '#10b981' : 'var(--bg-card)');
            const txtColor = (isCurr || isVisited) ? '#ffffff' : 'var(--text-primary)';
            return `
                <circle cx="${n.x}" cy="${n.y}" r="22" fill="${fill}" stroke="var(--primary)" stroke-width="2.5"/>
                <text x="${n.x}" y="${n.y + 5}" text-anchor="middle" font-weight="700" font-size="14" fill="${txtColor}">${n.val}</text>
            `;
        }).join('');
        stage.innerHTML = `
            <svg width="480" height="205" viewBox="0 0 480 205" style="max-width:100%;">
                ${edgesSvg}${nodesSvg}
            </svg>
            <div style="font-size:0.92rem; font-weight:700;">
                Output: <span style="color:var(--primary);">[${s.visited.join(', ')}]</span>
            </div>
        `;
    } else if (currentMode === 'codeTracer') {
        renderTracerStep(s);
    }
}

// ─────────────────────────────────────────────
// BUBBLE SORT, SLIDING WINDOW & BST TRAVERSAL
// ─────────────────────────────────────────────
function initBubbleSort() {
    document.getElementById('controlsBar').innerHTML = `
        <label style="font-size:0.85rem; font-weight:600;">Array:
            <input type="text" id="bsortArr" value="5, 1, 4, 2, 8, 3" style="width:200px;">
        </label>
        <button class="btn btn-outline btn-small" onclick="buildBubbleSortSteps()">Apply</button>
        ${dsaPlaybackButtons()}
    `;
    buildBubbleSortSteps();
}

function buildBubbleSortSteps() {
    stopPlay();
    const nums = document.getElementById('bsortArr').value.split(',').map(s => parseInt(s.trim(), 10)).filter(n => !isNaN(n));
    steps = [];
    const arr = [...nums];
    const n = arr.length;
    steps.push({ nums: [...arr], comparing: null, swapped: false, sortedFrom: n, msg: `Start Bubble Sort on [${arr.join(', ')}].` });
    for (let i = 0; i < n - 1; i++) {
        for (let j = 0; j < n - i - 1; j++) {
            const willSwap = arr[j] > arr[j + 1];
            steps.push({
                nums: [...arr], comparing: [j, j + 1], swapped: willSwap, sortedFrom: n - i,
                msg: `Compare arr[${j}] (${arr[j]}) and arr[${j + 1}] (${arr[j + 1]}): ${willSwap ? `${arr[j]} > ${arr[j + 1]} → Swap!` : 'Already in order.'}`
            });
            if (willSwap) {
                [arr[j], arr[j + 1]] = [arr[j + 1], arr[j]];
            }
        }
    }
    steps.push({ nums: [...arr], comparing: null, swapped: false, sortedFrom: 0, msg: `Bubble Sort complete! Sorted array: [${arr.join(', ')}].` });
    stepIdx = 0;
    renderCurrentStep();
}

function initSlidingWindow() {
    document.getElementById('controlsBar').innerHTML = `
        <label style="font-size:0.85rem; font-weight:600;">Array:
            <input type="text" id="swArr" value="2, 1, 5, 1, 3, 2" style="width:190px;">
        </label>
        <label style="font-size:0.85rem; font-weight:600;">Window k:
            <input type="number" id="swK" value="3" min="1" max="10" style="width:70px;">
        </label>
        <button class="btn btn-outline btn-small" onclick="buildSlidingWindowSteps()">Apply</button>
        ${dsaPlaybackButtons()}
    `;
    buildSlidingWindowSteps();
}

function buildSlidingWindowSteps() {
    stopPlay();
    const nums = document.getElementById('swArr').value.split(',').map(s => parseInt(s.trim(), 10)).filter(n => !isNaN(n));
    const k = Math.max(1, Math.min(nums.length, parseInt(document.getElementById('swK').value, 10) || 3));
    steps = [];
    if (nums.length === 0) return;

    let winSum = 0;
    for (let i = 0; i < k; i++) winSum += nums[i];
    let maxSum = winSum, bestL = 0, bestR = k - 1;

    steps.push({ nums, l: 0, r: k - 1, winSum, maxSum, bestL, bestR, msg: `Initial window [0..${k - 1}]: sum = ${winSum}.` });
    for (let r = k; r < nums.length; r++) {
        const l = r - k + 1;
        winSum += nums[r] - nums[r - k];
        if (winSum > maxSum) {
            maxSum = winSum;
            bestL = l;
            bestR = r;
        }
        steps.push({
            nums, l, r, winSum, maxSum, bestL, bestR,
            msg: `Slide window to [${l}..${r}]: +${nums[r]} -${nums[r - k]} → winSum = ${winSum}, maxSum = ${maxSum}.`
        });
    }
    stepIdx = 0;
    renderCurrentStep();
}

function initBstTraversal() {
    document.getElementById('controlsBar').innerHTML = `
        <label style="font-size:0.85rem; font-weight:600;">Order:
            <select id="bstOrder" onchange="buildBstSteps()" style="padding:0.45rem 0.7rem; border-radius:7px; border:1px solid var(--border); background:var(--input-bg); color:var(--text-primary);">
                <option value="INORDER">Inorder (Left → Root → Right)</option>
                <option value="PREORDER">Preorder (Root → Left → Right)</option>
                <option value="POSTORDER">Postorder (Left → Right → Root)</option>
            </select>
        </label>
        ${dsaPlaybackButtons()}
    `;
    buildBstSteps();
}

function buildBstSteps() {
    stopPlay();
    const order = document.getElementById('bstOrder') ? document.getElementById('bstOrder').value : 'INORDER';
    const seqMap = {
        INORDER:   [4, 8, 12, 15, 20, 25, 30],
        PREORDER:  [15, 8, 4, 12, 25, 20, 30],
        POSTORDER: [4, 12, 8, 20, 30, 25, 15]
    };
    const seq = seqMap[order];
    steps = [{ curr: null, visited: [], msg: `Start ${order} traversal on the Binary Search Tree.` }];
    const visited = [];
    for (const val of seq) {
        visited.push(val);
        steps.push({
            curr: val,
            visited: [...visited],
            msg: `Visit node ${val} → Output so far: [${visited.join(', ')}].`
        });
    }
    stepIdx = 0;
    renderCurrentStep();
}

// ─────────────────────────────────────────────
// 6. CODE STEP TRACER (PYTHON, JAVA, C++)
// ─────────────────────────────────────────────
const TRACER_PRESETS = {
    PYTHON: {
        custom: `# Write or paste your Python code here\n`,
        twoSum: `def two_sum(nums, target):\n    seen = {}\n    for i, x in enumerate(nums):\n        need = target - x\n        if need in seen:\n            return [seen[need], i]\n        seen[x] = i\n    return []\n\nans = two_sum([2, 7, 11, 15], 9)\nprint("Result:", ans)`,
        recursion: `def fact(n):\n    if n <= 1:\n        return 1\n    sub = fact(n - 1)\n    return n * sub\n\nres = fact(4)\nprint("4! =", res)`,
        bubbleSort: `arr = [5, 1, 4, 2]\nn = len(arr)\nfor i in range(n):\n    for j in range(0, n - i - 1):\n        if arr[j] > arr[j + 1]:\n            arr[j], arr[j + 1] = arr[j + 1], arr[j]\nprint("Sorted:", arr)`
    },
    JAVA: {
        custom: `public class Main {\n    public static void main(String[] args) {\n        // Write your Java code here\n        int x = 10;\n        System.out.println(x);\n    }\n}`,
        twoSum: `public class Main {\n    public static void main(String[] args) {\n        int[] nums = {2, 7, 11, 15};\n        int target = 9;\n        int ans1 = -1;\n        int ans2 = -1;\n        for (int i = 0; i < nums.length; i++) {\n            for (int j = i + 1; j < nums.length; j++) {\n                if (nums[i] + nums[j] == target) {\n                    ans1 = i;\n                    ans2 = j;\n                }\n            }\n        }\n        System.out.println("Indices: " + ans1 + ", " + ans2);\n    }\n}`,
        recursion: `public class Main {\n    public static void main(String[] args) {\n        int n = 5;\n        int fact = 1;\n        for (int i = 1; i <= n; i++) {\n            fact = fact * i;\n        }\n        System.out.println("5! = " + fact);\n    }\n}`,
        bubbleSort: `public class Main {\n    public static void main(String[] args) {\n        int[] arr = {5, 1, 4, 2};\n        int n = arr.length;\n        for (int i = 0; i < n; i++) {\n            for (int j = 0; j < n - i - 1; j++) {\n                if (arr[j] > arr[j + 1]) {\n                    int tmp = arr[j];\n                    arr[j] = arr[j + 1];\n                    arr[j + 1] = tmp;\n                }\n            }\n        }\n        System.out.println("Done sorting!");\n    }\n}`
    },
    CPP: {
        custom: `using namespace std;\nint main() {\n    // Write your C++ code here\n    int x = 10;\n    cout << x << endl;\n    return 0;\n}`,
        twoSum: `using namespace std;\nint main() {\n    vector<int> nums = {2, 7, 11, 15};\n    int target = 9;\n    int ans1 = -1;\n    int ans2 = -1;\n    for (int i = 0; i < (int)nums.size(); i++) {\n        for (int j = i + 1; j < (int)nums.size(); j++) {\n            if (nums[i] + nums[j] == target) {\n                ans1 = i;\n                ans2 = j;\n            }\n        }\n    }\n    cout << "Indices: " << ans1 << ", " << ans2 << endl;\n    return 0;\n}`,
        recursion: `using namespace std;\nint main() {\n    int n = 5;\n    int fact = 1;\n    for (int i = 1; i <= n; i++) {\n        fact = fact * i;\n    }\n    cout << "5! = " << fact << endl;\n    return 0;\n}`,
        bubbleSort: `using namespace std;\nint main() {\n    vector<int> arr = {5, 1, 4, 2};\n    int n = arr.size();\n    for (int i = 0; i < n; i++) {\n        for (int j = 0; j < n - i - 1; j++) {\n            if (arr[j] > arr[j + 1]) {\n                int tmp = arr[j];\n                arr[j] = arr[j + 1];\n                arr[j + 1] = tmp;\n            }\n        }\n    }\n    cout << "Done sorting!" << endl;\n    return 0;\n}`
    }
};

let tracerSourceLines = [];
let tracerLang = 'PYTHON';
const CUSTOM_PRESETS_KEY = 'techprep_custom_presets_v1';

function getCustomPresets() {
    try {
        return JSON.parse(localStorage.getItem(CUSTOM_PRESETS_KEY) || '{}');
    } catch {
        return {};
    }
}

function getLangCustomPresets(lang) {
    const all = getCustomPresets();
    return all[lang] || {};
}

function populateTracerPresetDropdown(selectedValue = 'twoSum') {
    const preSel = document.getElementById('tracerPreset');
    if (!preSel) return;
    const customMap = getLangCustomPresets(tracerLang);
    const customOptions = Object.keys(customMap).map(name =>
        `<option value="custom::${escapeHtmlViz(name)}">★ ${escapeHtmlViz(name)}</option>`
    ).join('');

    preSel.innerHTML = `
        <option value="twoSum">Two Sum</option>
        <option value="recursion">Factorial / Loop</option>
        <option value="bubbleSort">Bubble Sort</option>
        <option value="custom">Add Code (Custom)</option>
        ${customOptions ? `<optgroup label="My Saved Presets">${customOptions}</optgroup>` : ''}
    `;
    preSel.value = selectedValue;
    const delBtn = document.getElementById('deletePresetBtn');
    if (delBtn) delBtn.style.display = String(selectedValue).startsWith('custom::') ? 'inline-flex' : 'none';
}

function initCodeTracer() {
    document.getElementById('controlsBar').innerHTML = `
        <label style="font-size:0.85rem; font-weight:600;">Language:
            <select id="tracerLangSelect" onchange="onTracerLangChange()" style="padding:0.45rem 0.7rem; border-radius:7px; border:1px solid var(--border); background:var(--input-bg); color:var(--text-primary);">
                <option value="PYTHON">Python 3</option>
                <option value="JAVA">Java</option>
                <option value="CPP">C++</option>
            </select>
        </label>
        <label style="font-size:0.85rem; font-weight:600;">Preset:
            <select id="tracerPreset" onchange="loadTracerPreset()" style="padding:0.45rem 0.7rem; border-radius:7px; border:1px solid var(--border); background:var(--input-bg); color:var(--text-primary);"></select>
        </label>
        <button class="btn btn-outline btn-small" id="deletePresetBtn" style="display:none; color:#ef4444; border-color:#ef4444;" onclick="deleteSelectedPreset()" title="Delete saved preset"><i class="fas fa-trash"></i></button>
        <button class="btn btn-small" id="runTraceBtn" onclick="runCodeTrace()"><i class="fas fa-bolt"></i> Visualize Execution</button>
        <button class="btn btn-outline btn-small" onclick="editTracerCode()"><i class="fas fa-edit"></i> Edit Code</button>
        ${dsaPlaybackButtons()}
    `;
    tracerLang = 'PYTHON';
    populateTracerPresetDropdown('twoSum');
    showTracerEditor(TRACER_PRESETS.PYTHON.twoSum);
}

function onTracerLangChange() {
    const langSel = document.getElementById('tracerLangSelect');
    tracerLang = langSel ? langSel.value : 'PYTHON';
    populateTracerPresetDropdown('twoSum');
    loadTracerPreset();
}

function loadTracerPreset() {
    const preSel = document.getElementById('tracerPreset');
    const key = preSel ? preSel.value : 'twoSum';
    const delBtn = document.getElementById('deletePresetBtn');
    if (delBtn) delBtn.style.display = key.startsWith('custom::') ? 'inline-flex' : 'none';

    if (key.startsWith('custom::')) {
        const name = key.slice('custom::'.length);
        const customMap = getLangCustomPresets(tracerLang);
        showTracerEditor(customMap[name] || '', name);
        return;
    }
    const langMap = TRACER_PRESETS[tracerLang] || TRACER_PRESETS.PYTHON;
    showTracerEditor(langMap[key] || langMap.twoSum);
}

function showTracerEditor(codeText, presetName = '') {
    stopPlay();
    steps = [];
    document.getElementById('stageBox').innerHTML = `
        <div style="width:100%;">
            <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:8px; margin-bottom:8px;">
                <label style="font-size:0.85rem; font-weight:600; color:var(--text-secondary);">Write or paste <strong>${tracerLang}</strong> code below:</label>
                <div style="display:flex; gap:6px; align-items:center;">
                    <input type="text" id="customPresetName" value="${escapeHtmlViz(presetName)}" placeholder="Name this code preset..." style="padding:0.4rem 0.7rem; border-radius:7px; border:1px solid var(--border); background:var(--input-bg); color:var(--text-primary); font-size:0.84rem; width:190px;">
                    <button type="button" class="btn btn-outline btn-small" onclick="saveCustomPreset()"><i class="fas fa-save"></i> Save to Presets</button>
                </div>
            </div>
            <textarea id="tracerCodeInput" rows="12" style="width:100%; padding:0.85rem; border-radius:10px; border:1px solid var(--border); background:var(--input-bg); color:var(--text-primary); font-family:Consolas, monospace; font-size:0.9rem;">${escapeHtmlViz(codeText)}</textarea>
        </div>
    `;
    document.getElementById('narrationBox').innerHTML =
        `Select <strong>Python 3</strong>, <strong>Java</strong>, or <strong>C++</strong>, write your code (or save it as a named preset), and click <strong>Visualize Execution</strong>!`;
}

function saveCustomPreset() {
    const nameInput = document.getElementById('customPresetName');
    const codeInput = document.getElementById('tracerCodeInput');
    const name = nameInput ? nameInput.value.trim() : '';
    const code = codeInput ? codeInput.value : '';
    if (!name) {
        alert('Please enter a name for your code preset.');
        return;
    }
    if (!code.trim()) {
        alert('Code cannot be empty.');
        return;
    }
    const all = getCustomPresets();
    if (!all[tracerLang]) all[tracerLang] = {};
    all[tracerLang][name] = code;
    localStorage.setItem(CUSTOM_PRESETS_KEY, JSON.stringify(all));
    populateTracerPresetDropdown(`custom::${name}`);
    document.getElementById('narrationBox').innerHTML =
        `<strong style="color:#10b981;"><i class="fas fa-check-circle"></i> Saved!</strong> Preset <strong>"${escapeHtmlViz(name)}"</strong> (${tracerLang}) is now stored in your Preset list.`;
}

function deleteSelectedPreset() {
    const preSel = document.getElementById('tracerPreset');
    if (!preSel || !preSel.value.startsWith('custom::')) return;
    const name = preSel.value.slice('custom::'.length);
    const all = getCustomPresets();
    if (all[tracerLang]) {
        delete all[tracerLang][name];
        localStorage.setItem(CUSTOM_PRESETS_KEY, JSON.stringify(all));
    }
    populateTracerPresetDropdown('twoSum');
    loadTracerPreset();
}

function editTracerCode() {
    const langMap = TRACER_PRESETS[tracerLang] || TRACER_PRESETS.PYTHON;
    const existing = tracerSourceLines.length ? tracerSourceLines.join('\n') : langMap.twoSum;
    showTracerEditor(existing);
}

async function runCodeTrace() {
    const ta = document.getElementById('tracerCodeInput');
    const code = ta ? ta.value : tracerSourceLines.join('\n');
    const langSel = document.getElementById('tracerLangSelect');
    if (langSel) tracerLang = langSel.value;
    if (!code.trim()) return;

    const btn = document.getElementById('runTraceBtn');
    btn.disabled = true;
    btn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Tracing...';

    try {
        const res = await api.post('/visualizer/trace', { language: tracerLang, code, stdin: '' });
        if (res.error) {
            document.getElementById('narrationBox').innerHTML = `<span style="color:#ef4444;"><strong>Error:</strong> ${escapeHtmlViz(res.error)}</span>`;
            return;
        }
        if (!res.steps || res.steps.length === 0) {
            document.getElementById('narrationBox').innerHTML = 'No execution steps recorded.';
            return;
        }
        tracerSourceLines = code.split('\n');
        steps = res.steps.map(st => ({
            ...st,
            msg: `Executing line ${st.line} (${st.event})${res.truncated ? ' [capped at 200 steps]' : ''}`
        }));
        stepIdx = 0;
        renderCurrentStep();
    } catch (err) {
        document.getElementById('narrationBox').innerHTML = `<span style="color:#ef4444;">Failed to trace code: ${escapeHtmlViz(err.message)}</span>`;
    } finally {
        btn.disabled = false;
        btn.innerHTML = '<i class="fas fa-bolt"></i> Visualize Execution';
    }
}

function renderTracerStep(s) {
    const codeHtml = tracerSourceLines.map((line, i) => {
        const ln = i + 1;
        const isActive = ln === s.line;
        return `<div class="code-line ${isActive ? 'active-line' : ''}">
            <span class="line-num">${isActive ? '▶ ' + ln : ln}</span>
            <span>${escapeHtmlViz(line) || ' '}</span>
        </div>`;
    }).join('');

    const framesHtml = (s.frames || []).map(f => {
        const entries = Object.entries(f.locals || {});
        const varsHtml = entries.length === 0
            ? '<span style="font-size:0.8rem; color:var(--text-secondary);">No local variables yet</span>'
            : entries.map(([k, v]) => `<div class="var-row"><span class="var-name">${escapeHtmlViz(k)}</span> = ${formatTraceVal(v)}</div>`).join('');
        return `<div class="frame-card">
            <div style="font-weight:700; font-size:0.85rem; color:var(--text-secondary);">${escapeHtmlViz(f.name)} (line ${f.line})</div>
            ${varsHtml}
        </div>`;
    }).join('');

    document.getElementById('stageBox').innerHTML = `
        <div class="tracer-grid">
            <div class="tracer-pane">
                <div style="font-size:0.8rem; font-weight:700; color:var(--text-secondary); margin-bottom:6px;">Code Execution</div>
                ${codeHtml}
            </div>
            <div class="tracer-pane">
                <div style="font-size:0.8rem; font-weight:700; color:var(--text-secondary); margin-bottom:6px;">Call Stack &amp; Variables</div>
                ${framesHtml}
                <div style="font-size:0.8rem; font-weight:700; color:var(--text-secondary); margin-top:10px;">Console Output</div>
                <div class="console-out">${escapeHtmlViz(s.stdout || '(no output yet)')}</div>
            </div>
        </div>
    `;
}

function formatTraceVal(v) {
    if (Array.isArray(v)) {
        return `<span class="mini-arr">${v.map((item, idx) => `<span class="mini-cell"><small style="opacity:.6;">${idx}:</small> ${escapeHtmlViz(JSON.stringify(item))}</span>`).join('')}</span>`;
    }
    if (v && typeof v === 'object') {
        return `<span class="mini-arr">${Object.entries(v).map(([k, val]) => `<span class="mini-cell">${escapeHtmlViz(k)}: ${escapeHtmlViz(JSON.stringify(val))}</span>`).join('')}</span>`;
    }
    return `<span>${escapeHtmlViz(JSON.stringify(v))}</span>`;
}

function escapeHtmlViz(str) {
    return String(str ?? '').replace(/[&<>"']/g, m => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[m]));
}

