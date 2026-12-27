const BUILTIN_CARDS = [
    // Aptitude (14)
    { id: 'apt1', deck: 'Aptitude', tag: 'Percentage', front: 'Percentage Change & Successive % Formula', back: 'Net % = a + b + (ab / 100)\n% Change = ((New - Old) / Old) × 100', example: 'Two 10% increases: 10 + 10 + (100/100) = +21%.' },
    { id: 'apt2', deck: 'Aptitude', tag: 'Profit & Loss', front: 'Profit %, Loss % and Dishonest Dealer Formula', back: 'Profit% = (Profit / CP) × 100\nSP = CP × (100 ± P/L) / 100\nFalse weight gain% = (Error / (True - Error)) × 100', example: 'Using 900g for 1kg: (100/900)×100 = 11.11% gain.' },
    { id: 'apt3', deck: 'Aptitude', tag: 'Time & Work', front: 'Combined Work & Efficiency Ratio', back: 'If A takes x days and B takes y days:\nTogether = (x × y) / (x + y) days\nEfficiency ∝ 1 / Time', example: 'A=10d, B=15d → Together = 150/25 = 6 days.' },
    { id: 'apt4', deck: 'Aptitude', tag: 'Time, Speed & Distance', front: 'Average Speed (Equal Distances) & Unit Conversion', back: 'Avg Speed = 2xy / (x + y)\nkm/h → m/s: multiply by 5/18\nm/s → km/h: multiply by 18/5', example: '72 km/h = 72 × 5/18 = 20 m/s.' },
    { id: 'apt5', deck: 'Aptitude', tag: 'Boats & Streams', front: 'Downstream, Upstream & Still Water Speed', back: 'Downstream (D) = b + s, Upstream (U) = b - s\nBoat speed (b) = (D + U) / 2\nStream speed (s) = (D - U) / 2', example: 'D=14, U=8 → b=11 km/h, s=3 km/h.' },
    { id: 'apt6', deck: 'Aptitude', tag: 'Trains', front: 'Train Crossing Pole vs Platform', back: 'Pole / Man: Time = L_train / Speed\nPlatform / Bridge: Time = (L_train + L_plat) / Speed', example: '200m train + 300m platform at 20 m/s → 500/20 = 25s.' },
    { id: 'apt7', deck: 'Aptitude', tag: 'Interest', front: 'CI vs SI Difference for 2 & 3 Years', back: '2 yrs: CI - SI = P × (R / 100)²\n3 yrs: CI - SI = P × (R/100)² × (3 + R/100)', example: 'P=10000, R=10%, 2 yrs → Diff = 10000 × 0.01 = Rs. 100.' },
    { id: 'apt8', deck: 'Aptitude', tag: 'Mixtures & Alligation', front: 'Alligation Rule & Repeated Replacement', back: 'Ratio = (Dearer - Mean) : (Mean - Cheaper)\nMilk left = Initial × (1 - x/V)^n', example: '50L milk, 5L replaced twice → 50 × (0.9)² = 40.5L.' },
    { id: 'apt9', deck: 'Aptitude', tag: 'P&C', front: 'nPr, nCr & Circular Permutations', back: 'nPr = n! / (n-r)!\nnCr = n! / (r!(n-r)!)\nCircular arrangements of n items = (n - 1)!', example: '6 people around a round table = 5! = 120.' },
    { id: 'apt10', deck: 'Aptitude', tag: 'Probability', front: 'At Least One Event & Bayes Basics', back: 'P(at least one) = 1 - P(none)\nP(A ∪ B) = P(A) + P(B) - P(A ∩ B)', example: 'Two dice sum=7: 6/36 = 1/6.' },
    { id: 'apt11', deck: 'Aptitude', tag: 'Number System', front: 'Sum of First n Naturals, Squares & Cubes', back: 'Σn = n(n+1)/2\nΣn² = n(n+1)(2n+1)/6\nΣn³ = [n(n+1)/2]²', example: 'Sum 1..10 = 10×11/2 = 55.' },
    { id: 'apt12', deck: 'Aptitude', tag: 'HCF & LCM', front: 'HCF-LCM Product & Fraction Rules', back: 'HCF × LCM = a × b\nHCF(a/b, c/d) = HCF(a,c) / LCM(b,d)\nLCM(a/b, c/d) = LCM(a,c) / HCF(b,d)', example: 'HCF=4, LCM=48, a=12 → b = (4×48)/12 = 16.' },
    { id: 'apt13', deck: 'Aptitude', tag: 'Surds & Logs', front: 'Core Logarithm Laws', back: 'log(ab) = log a + log b\nlog(a/b) = log a - log b\nlog(a^k) = k log a · log_a(a) = 1', example: 'log10(2) + log10(5) = log10(10) = 1.' },
    { id: 'apt14', deck: 'Aptitude', tag: 'Mensuration', front: 'Sphere, Cylinder & Cone Volumes', back: 'Cylinder = πr²h\nCone = (1/3)πr²h\nSphere = (4/3)πr³', example: 'Cone with same r, h as cylinder has 1/3 the volume.' },

    // DSA & Algorithms (15)
    { id: 'dsa1', deck: 'DSA', tag: 'Complexity', front: 'Common Sorting Time & Space Complexities', back: 'Merge Sort: O(n log n) always, O(n) space\nQuick Sort: O(n log n) avg, O(n²) worst\nHeap Sort: O(n log n) always, O(1) space', example: 'Use Merge Sort when stability is required.' },
    { id: 'dsa2', deck: 'DSA', tag: 'Array Pattern', front: 'When to use Sliding Window vs Two Pointers?', back: 'Sliding Window: contiguous subarray/substring with expand & shrink.\nTwo Pointers: sorted arrays, pairs, palindrome, or partitioning.', example: 'Longest substring without repeat = Sliding Window; 2Sum sorted = Two Pointers.' },
    { id: 'dsa3', deck: 'DSA', tag: 'Kadane’s Algo', front: 'Maximum Subarray Sum in O(n)', back: 'cur = max(nums[i], cur + nums[i])\nbest = max(best, cur)', example: 'Handles all-negative arrays cleanly by initializing best = nums[0].' },
    { id: 'dsa4', deck: 'DSA', tag: 'Binary Search', front: 'Binary Search Overflow-Safe Mid & Lower Bound', back: 'mid = low + (high - low) / 2\nLower Bound: first index where arr[mid] >= target', example: 'Runs in O(log n) on any monotonic predicate.' },
    { id: 'dsa5', deck: 'DSA', tag: 'Hashing', front: 'Subarray Sum Equals K in O(n)', back: 'Use Prefix Sum + HashMap<sum, count>.\nCheck if (prefixSum - k) exists in map.', example: 'Works even with negative numbers (unlike Sliding Window).' },
    { id: 'dsa6', deck: 'DSA', tag: 'Stack', front: 'Monotonic Stack — Next Greater Element', back: 'Maintain decreasing stack of indices.\nPop smaller elements when a larger arr[i] arrives.', example: 'Each element pushed & popped at most once → O(n).' },
    { id: 'dsa7', deck: 'DSA', tag: 'Linked List', front: 'Floyd’s Cycle Detection (Tortoise & Hare)', back: 'slow += 1, fast += 2.\nIf they meet → cycle exists.\nReset slow to head and move both +1 to find cycle start.', example: 'O(n) time and O(1) extra space.' },
    { id: 'dsa8', deck: 'DSA', tag: 'Trees', front: 'Tree Traversals & BST Inorder Property', back: 'Inorder (L Root R) of a BST is always sorted.\nLevel-order uses a Queue (BFS).', example: 'Validate BST by checking inorder is strictly increasing.' },
    { id: 'dsa9', deck: 'DSA', tag: 'Graphs', front: 'BFS vs DFS — When to pick which?', back: 'BFS (Queue): shortest path in unweighted graphs, level-by-level.\nDFS (Stack/Rec): cycle detection, topological sort, connected components.', example: 'Number of Islands works with either BFS or DFS in O(M×N).' },
    { id: 'dsa10', deck: 'DSA', tag: 'Shortest Path', front: 'Dijkstra vs Bellman-Ford vs Floyd-Warshall', back: 'Dijkstra: O(E log V), non-negative weights.\nBellman-Ford: O(VE), detects negative cycles.\nFloyd-Warshall: O(V³), all-pairs shortest path.', example: 'Never use Dijkstra if negative edges exist!' },
    { id: 'dsa11', deck: 'DSA', tag: 'DP', front: 'Memoization vs Tabulation', back: 'Memoization: Top-down recursion + cache.\nTabulation: Bottom-up iterative DP table (avoids stack overflow).', example: '0/1 Knapsack: dp[i][w] = max(skip, val + dp[i-1][w-wt]).' },
    { id: 'dsa12', deck: 'DSA', tag: 'Trie', front: 'Trie (Prefix Tree) Time Complexity', back: 'Insert / Search / startsWith: O(L) where L = word length.', example: 'Ideal for autocomplete & dictionary prefix queries.' },
    { id: 'dsa13', deck: 'DSA', tag: 'MST & DSU', front: 'Kruskal’s MST & Disjoint Set Union (DSU)', back: 'Sort edges by weight → add edge if find(u) != find(v).\nPath compression + union by rank → O(α(N)) ≈ O(1).', example: 'Total MST edges for V vertices = V - 1.' },
    { id: 'dsa14', deck: 'DSA', tag: 'Bit Manipulation', front: '3 Essential Bitwise Tricks', back: 'x & (x - 1): clears lowest set bit\nx ^ x = 0: finds unique element\nx & 1: checks odd/even', example: 'Power of 2 check: x > 0 && (x & (x - 1)) == 0.' },
    { id: 'dsa15', deck: 'DSA', tag: 'Heap', front: 'Kth Largest Element Pattern', back: 'Maintain a Min-Heap of size k.\nTop of Min-Heap at end = Kth largest in O(n log k).', example: 'Use Max-Heap of size k for Kth smallest.' },

    // Core CS (13)
    { id: 'cs1', deck: 'Core CS', tag: 'OS Deadlock', front: '4 Coffman Conditions for Deadlock', back: '1. Mutual Exclusion\n2. Hold and Wait\n3. No Preemption\n4. Circular Wait', example: 'Banker’s Algorithm avoids deadlocks by checking safe states.' },
    { id: 'cs2', deck: 'Core CS', tag: 'OS Memory', front: 'Paging vs Segmentation & Thrashing', back: 'Paging: fixed-size frames (no external fragmentation).\nSegmentation: logical variable-size units.\nThrashing: excessive paging > CPU work.', example: 'TLB caches virtual-to-physical page translations.' },
    { id: 'cs3', deck: 'Core CS', tag: 'OS Scheduling', front: 'Belady’s Anomaly & CPU Scheduling', back: 'Belady’s Anomaly: more frames → more page faults in FIFO.\nSJF minimizes avg wait time but can starve long jobs.', example: 'LRU and Optimal never suffer from Belady’s anomaly.' },
    { id: 'cs4', deck: 'Core CS', tag: 'DBMS ACID', front: 'ACID Properties of Transactions', back: 'Atomicity (all or nothing)\nConsistency (valid state)\nIsolation (concurrent safety)\nDurability (persists after commit)', example: 'Write-Ahead Logging (WAL) ensures Atomicity & Durability.' },
    { id: 'cs5', deck: 'Core CS', tag: 'DBMS Normal Forms', front: '1NF, 2NF, 3NF and BCNF', back: '1NF: atomic values\n2NF: no partial dependency\n3NF: no transitive dependency\nBCNF: every determinant is a superkey', example: '3NF removes A → B → C transitive chains.' },
    { id: 'cs6', deck: 'Core CS', tag: 'SQL', front: 'SQL Execution Order & WHERE vs HAVING', back: 'FROM → JOIN → WHERE → GROUP BY → HAVING → SELECT → ORDER BY\nWHERE filters rows; HAVING filters groups.', example: 'Use HAVING COUNT(*) > 1 to find duplicate records.' },
    { id: 'cs7', deck: 'Core CS', tag: 'CN OSI', front: '7 Layers of the OSI Model (Bottom to Top)', back: '1. Physical · 2. Data Link · 3. Network · 4. Transport\n5. Session · 6. Presentation · 7. Application', example: 'Switch = Layer 2 (MAC), Router = Layer 3 (IP).' },
    { id: 'cs8', deck: 'Core CS', tag: 'CN TCP/UDP', front: 'TCP 3-Way Handshake & Common Ports', back: 'SYN → SYN-ACK → ACK\nHTTP: 80 · HTTPS: 443 · SSH: 22 · MySQL: 3306', example: 'TCP is reliable; UDP is faster & connectionless (DNS/video).' },
    { id: 'cs9', deck: 'Core CS', tag: 'CN Protocols', front: 'DNS vs ARP vs ICMP', back: 'DNS: Domain name → IP\nARP: IP → MAC address\nICMP: Diagnostics (ping / traceroute)', example: 'Subnet /24 = 255.255.255.0 (254 usable hosts).' },
    { id: 'cs10', deck: 'Core CS', tag: 'OOPs', front: 'Overloading vs Overriding', back: 'Overloading: same name, diff params (Compile-time).\nOverriding: subclass redefines parent method (Runtime).', example: 'Virtual functions in C++ enable runtime dispatch via vtable.' },
    { id: 'cs11', deck: 'Core CS', tag: 'SOLID', front: 'SOLID Design Principles', back: 'S: Single Responsibility\nO: Open/Closed\nL: Liskov Substitution\nI: Interface Segregation\nD: Dependency Inversion', example: 'Spring Boot DI implements Dependency Inversion.' },
    { id: 'cs12', deck: 'Core CS', tag: 'Design Patterns', front: 'Singleton, Factory, Builder & Observer', back: 'Singleton: 1 global instance\nFactory: hides creation logic\nBuilder: step-by-step complex objects\nObserver: 1-to-many event updates', example: 'Lombok @Builder generates the Builder pattern.' },
    { id: 'cs13', deck: 'Core CS', tag: 'Java Core', front: '== vs .equals() and Abstract Class vs Interface', back: '== compares references; .equals() compares content.\nAbstract class can hold state; Interface defines contract.', example: 'Always override hashCode() when overriding equals().' },

    // Reasoning & Verbal (8)
    { id: 'rv1', deck: 'Reasoning & Verbal', tag: 'Clocks', front: 'Angle Between Clock Hands Formula', back: 'θ = |30H - 5.5M| degrees\n(Take 360 - θ if reflex angle is excluded)', example: 'At 3:30 → |90 - 165| = 75°.' },
    { id: 'rv2', deck: 'Reasoning & Verbal', tag: 'Calendar', front: 'Odd Days in Centuries & Leap Year Rule', back: '100 yrs = 5 odd · 200 yrs = 3 · 300 yrs = 1 · 400 yrs = 0\nLeap year: div by 4 (and 400 for century years).', example: '1900 is NOT a leap year; 2000 IS a leap year.' },
    { id: 'rv3', deck: 'Reasoning & Verbal', tag: 'Syllogism', front: 'Either-Or Complementary Pair Conditions', back: '1. Both conclusions individually false\n2. Same subject & predicate\n3. Pair is (Some + No) or (All + Some Not)', example: '"Some A are B" + "No A is B" → Either I or II follows.' },
    { id: 'rv4', deck: 'Reasoning & Verbal', tag: 'Direction', front: 'Right/Left Turn & Pythagoras Shortcut', back: 'Facing North: Right=East, Left=West.\nShortest distance = √(Δx² + Δy²).', example: '3 km East + 4 km North → 5 km from start.' },
    { id: 'rv5', deck: 'Reasoning & Verbal', tag: 'Grammar', front: 'Neither/Nor & Scarcely/Hardly Rules', back: 'Neither of / Each of + plural noun → SINGULAR verb.\nScarcely/Hardly pairs with WHEN (not than).', example: 'Neither of the two boys WAS present.' },
    { id: 'rv6', deck: 'Reasoning & Verbal', tag: 'Voice', front: 'Active to Passive Voice Quick Rule', back: 'Simple Past: was/were + V3\nPresent Cont: is/are + being + V3\nImperative: Let + obj + be + V3', example: '"Open the door" → "Let the door be opened."' },
    { id: 'rv7', deck: 'Reasoning & Verbal', tag: 'Narration', front: 'Direct to Indirect Speech Tense Shift', back: 'Simple Present → Simple Past\nUniversal Truth → stays Simple Present\n"now" → "then", "today" → "that day"', example: '"The Earth revolves..." stays in present tense.' },
    { id: 'rv8', deck: 'Reasoning & Verbal', tag: 'Para Jumbles', front: '4-Step Para Jumble Strategy', back: '1. Find independent opening sentence\n2. Pair Pronoun → Noun links\n3. Spot contrast connectors (However, But)\n4. Match concluding summary', example: 'Full form always precedes its acronym.' },

    // Company Quick-Revision (6)
    { id: 'cmp1', deck: 'Company', tag: 'TCS NQT', front: 'TCS NQT High-Frequency Quant & Coding Focus', back: 'Quant: Percentages, TSD, Pipes, P&C, Number System.\nCoding: Array rotation, subarrays, string parsing, GCD/LCM.', example: 'Watch out for 0-based vs 1-based indexing in TCS inputs.' },
    { id: 'cmp2', deck: 'Company', tag: 'Accenture', front: 'Accenture Pseudocode & Cognitive Round Traps', back: 'Bitwise operators (^, &, <<, >>) in loops.\nStatic/global variable scope & recursion trace.', example: 'Trace loop bounds carefully when i = i * 2 or i >>= 1.' },
    { id: 'cmp3', deck: 'Company', tag: 'Infosys', front: 'Infosys InfyTQ / SP Pseudocode & Puzzle Focus', back: 'Data Sufficiency, Cryptarithmetic, Syllogisms.\nDSA: Greedy, DP, and String manipulation.', example: 'In Data Sufficiency, test if Statement I ALONE works before combining.' },
    { id: 'cmp4', deck: 'Company', tag: 'Wipro', front: 'Wipro NLTH Coding & Verbal Pattern', back: 'Verbal: Error spotting, Prepositions, Para Jumbles.\nCoding: Palindromes, Anagrams, Prime checks, Matrix traversal.', example: 'Always strip/normalize case when checking anagrams or palindromes.' },
    { id: 'cmp5', deck: 'Company', tag: 'Capgemini', front: 'Capgemini Pseudocode & Technical MCQ Focus', back: 'C/Java pointer & array output tracing.\nDBMS Normalization, OS Deadlocks, CN Ports.', example: 'Prefix (++i) vs Postfix (i++) evaluation order is a favorite trap.' },
    { id: 'cmp6', deck: 'Company', tag: 'Interview', front: '3-Step Approach to Explain Any DSA Solution', back: '1. Clarify constraints & edge cases (empty, 1 element, negatives)\n2. State Brute Force complexity first\n3. Optimize using HashMap / Two Pointers / DP / Heap', example: 'Always state Time and Space complexity at the end!' }
];

const MASTERED_KEY = 'techprep_flip_mastered_v1';
const CUSTOM_KEY = 'techprep_flip_custom_v1';

let activeDeck = 'ALL';
let filteredCards = [];
let currentIndex = 0;

function getMasteredSet() {
    try { return new Set(JSON.parse(localStorage.getItem(MASTERED_KEY) || '[]')); }
    catch { return new Set(); }
}

function saveMasteredSet(set) {
    localStorage.setItem(MASTERED_KEY, JSON.stringify([...set]));
}

function getCustomCards() {
    try { return JSON.parse(localStorage.getItem(CUSTOM_KEY) || '[]'); }
    catch { return []; }
}

function getAllCards() {
    return [...BUILTIN_CARDS, ...getCustomCards()];
}

function applyFilters(keepPosition = false) {
    const query = (document.getElementById('fcSearch').value || '').trim().toLowerCase();
    const unmasteredOnly = document.getElementById('unmasteredOnly').checked;
    const mastered = getMasteredSet();
    const all = getAllCards();

    filteredCards = all.filter(c => {
        if (activeDeck !== 'ALL' && c.deck !== activeDeck) return false;
        if (unmasteredOnly && mastered.has(c.id)) return false;
        if (query) {
            const hay = `${c.tag} ${c.front} ${c.back} ${c.example || ''}`.toLowerCase();
            if (!hay.includes(query)) return false;
        }
        return true;
    });

    if (!keepPosition || currentIndex >= filteredCards.length) {
        currentIndex = 0;
    }
    updateMasteryBar();
    renderCard();
}

function updateMasteryBar() {
    const all = getAllCards();
    const mastered = getMasteredSet();
    const count = all.filter(c => mastered.has(c.id)).length;
    const pct = all.length ? Math.round((count / all.length) * 100) : 0;
    document.getElementById('masteryText').textContent = `${count} / ${all.length} Mastered (${pct}%)`;
    document.getElementById('masteryFill').style.width = `${pct}%`;
}

function renderCard() {
    const cardEl = document.getElementById('fcCard');
    cardEl.classList.remove('flipped');
    const counter = document.getElementById('fcCounter');
    const statusBadge = document.getElementById('cardStatusBadge');

    if (filteredCards.length === 0) {
        document.getElementById('fcCategoryFront').textContent = activeDeck;
        document.getElementById('fcFrontText').textContent = 'No cards match your filter.';
        document.getElementById('fcCategoryBack').textContent = 'Tip';
        document.getElementById('fcBackText').textContent = 'Try clearing the search box or unchecking "Unmastered only".';
        document.getElementById('fcExampleText').style.display = 'none';
        counter.textContent = '0 / 0';
        statusBadge.textContent = '';
        return;
    }

    const card = filteredCards[currentIndex];
    const mastered = getMasteredSet();
    document.getElementById('fcCategoryFront').textContent = `${card.deck} · ${card.tag}`;
    document.getElementById('fcFrontText').textContent = card.front;
    document.getElementById('fcCategoryBack').textContent = card.tag;
    document.getElementById('fcBackText').textContent = card.back;

    const exEl = document.getElementById('fcExampleText');
    if (card.example) {
        exEl.style.display = 'block';
        exEl.textContent = `Example: ${card.example}`;
    } else {
        exEl.style.display = 'none';
    }

    counter.textContent = `${currentIndex + 1} / ${filteredCards.length}`;
    statusBadge.innerHTML = mastered.has(card.id)
        ? '<span style="color:#10b981;"><i class="fas fa-check-circle"></i> Mastered</span>'
        : '<span style="color:#f59e0b;"><i class="fas fa-clock"></i> Reviewing</span>';
}

function flipCard() {
    if (filteredCards.length === 0) return;
    document.getElementById('fcCard').classList.toggle('flipped');
}

function moveCard(delta) {
    if (filteredCards.length === 0) return;
    currentIndex = (currentIndex + delta + filteredCards.length) % filteredCards.length;
    renderCard();
}

function markCard(status) {
    if (filteredCards.length === 0) return;
    const card = filteredCards[currentIndex];
    const mastered = getMasteredSet();
    if (status === 'gotit') {
        mastered.add(card.id);
    } else {
        mastered.delete(card.id);
    }
    saveMasteredSet(mastered);
    updateMasteryBar();

    if (document.getElementById('unmasteredOnly').checked && status === 'gotit') {
        applyFilters(true);
    } else {
        moveCard(1);
    }
}

function shuffleDeck() {
    for (let i = filteredCards.length - 1; i > 0; i--) {
        const j = Math.floor(Math.random() * (i + 1));
        [filteredCards[i], filteredCards[j]] = [filteredCards[j], filteredCards[i]];
    }
    currentIndex = 0;
    renderCard();
}

function resetMastery() {
    localStorage.removeItem(MASTERED_KEY);
    applyFilters(false);
}

function openCustomModal() {
    document.getElementById('customModal').classList.add('open');
}
function closeCustomModal() {
    document.getElementById('customModal').classList.remove('open');
}
function saveCustomCard() {
    const tag = (document.getElementById('customTag').value || 'My Notes').trim();
    const front = (document.getElementById('customFront').value || '').trim();
    const back = (document.getElementById('customBack').value || '').trim();
    const example = (document.getElementById('customExample').value || '').trim();
    if (!front || !back) {
        alert('Please enter both Front and Back text.');
        return;
    }
    const list = getCustomCards();
    list.unshift({
        id: 'custom_' + Date.now(),
        deck: 'Custom',
        tag,
        front,
        back,
        example
    });
    localStorage.setItem(CUSTOM_KEY, JSON.stringify(list));
    document.getElementById('customFront').value = '';
    document.getElementById('customBack').value = '';
    document.getElementById('customExample').value = '';
    closeCustomModal();
    activeDeck = 'Custom';
    document.querySelectorAll('.deck-pill').forEach(p => p.classList.toggle('active', p.dataset.deck === 'Custom'));
    applyFilters(false);
}

document.addEventListener('DOMContentLoaded', async () => {
    const user = await checkAuth();
    if (!user) return;
    initStudentSidebar();

    document.querySelectorAll('.deck-pill').forEach(pill => {
        pill.addEventListener('click', () => {
            document.querySelectorAll('.deck-pill').forEach(p => p.classList.remove('active'));
            pill.classList.add('active');
            activeDeck = pill.dataset.deck;
            applyFilters(false);
        });
    });

    document.getElementById('fcSearch').addEventListener('input', () => applyFilters(false));
    document.getElementById('unmasteredOnly').addEventListener('change', () => applyFilters(false));

    document.addEventListener('keydown', (e) => {
        if (['INPUT', 'TEXTAREA'].includes(document.activeElement.tagName)) return;
        if (e.code === 'Space') { e.preventDefault(); flipCard(); }
        else if (e.key === 'ArrowRight') moveCard(1);
        else if (e.key === 'ArrowLeft') moveCard(-1);
        else if (e.key.toLowerCase() === 'g') markCard('gotit');
        else if (e.key.toLowerCase() === 'r') markCard('review');
    });

    applyFilters(false);
});

