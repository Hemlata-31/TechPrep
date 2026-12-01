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
    else if (mode === 'stack') initStack();
    else if (mode === 'train') initTrain();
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
    }
}
