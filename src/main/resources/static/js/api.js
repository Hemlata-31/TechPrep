const BASE_URL = '/api';

const api = {
    async request(endpoint, options = {}) {
        const token = localStorage.getItem('token');
        const headers = {
            'Content-Type': 'application/json',
            ...(token && { 'Authorization': `Bearer ${token}` }),
            ...options.headers
        };

        try {
            const cleanEndpoint = endpoint.startsWith('/api/') ? endpoint.substring(4) : endpoint;
            const response = await fetch(`${BASE_URL}${cleanEndpoint.startsWith('/') ? cleanEndpoint : '/' + cleanEndpoint}`, {
                ...options,
                headers
            });

            if (response.status === 401 || response.status === 403) {
                const isAuthEndpoint = cleanEndpoint.startsWith('/auth/') || cleanEndpoint.startsWith('auth/');
                if (!isAuthEndpoint) {
                    localStorage.removeItem('token');
                    window.location.href = '/login.html';
                    throw new Error('Unauthorized');
                }
            }

            const isJson = response.headers.get('content-type')?.includes('application/json');
            const data = isJson ? await response.json() : await response.text();

            if (!response.ok) {
                const errorMessage = data.message || (typeof data === 'object' ? Object.values(data)[0] : data) || 'An error occurred';
                throw new Error(errorMessage);
            }

            return data;
        } catch (error) {
            console.error('API Error:', error);
            throw error;
        }
    },

    get(endpoint) {
        return this.request(endpoint, { method: 'GET' });
    },
    post(endpoint, body) {
        return this.request(endpoint, { method: 'POST', body: JSON.stringify(body) });
    },
    put(endpoint, body) {
        return this.request(endpoint, { method: 'PUT', body: JSON.stringify(body) });
    },
    delete(endpoint) {
        return this.request(endpoint, { method: 'DELETE' });
    }
};

async function checkAuth() {
    const token = localStorage.getItem('token');
    if (!token) {
        if (!window.location.pathname.endsWith('login.html') && !window.location.pathname.endsWith('register.html') && window.location.pathname !== '/') {
            window.location.href = '/login.html';
        }
        return null;
    }

    try {
        const user = await api.get('/users/me');
        return user;
    } catch (e) {
        return null;
    }
}

function logout() {
    localStorage.removeItem('token');
    window.location.href = '/login.html';
}

function initLogoutBtn() {
    const btn = document.getElementById('logoutBtn');
    if (btn) btn.addEventListener('click', (e) => {
        e.preventDefault();
        logout();
    });
}

// Theme Management (Crisp Light, Midnight Slate, Warm Sand, Ocean Blue)
const APP_THEMES = [
    { id: 'light', label: 'Crisp Light', icon: 'fa-sun', dot: '#14b8a6' },
    { id: 'dark', label: 'Midnight Slate', icon: 'fa-moon', dot: '#2dd4bf' },
    { id: 'sand', label: 'Warm Sand', icon: 'fa-feather-alt', dot: '#d97706' },
    { id: 'ocean', label: 'Ocean Blue', icon: 'fa-water', dot: '#38bdf8' }
];

function applyTheme(themeId) {
    document.body.classList.remove('dark-theme', 'sand-theme', 'ocean-theme');
    if (themeId === 'dark') document.body.classList.add('dark-theme');
    if (themeId === 'sand') document.body.classList.add('sand-theme');
    if (themeId === 'ocean') document.body.classList.add('ocean-theme');
    localStorage.setItem('theme', themeId);

    const active = APP_THEMES.find(t => t.id === themeId) || APP_THEMES[0];

    const triggerLabel = document.getElementById('topThemeLabel');
    const triggerDot = document.getElementById('topThemeDot');
    if (triggerLabel) triggerLabel.textContent = active.label;
    if (triggerDot) triggerDot.style.background = active.dot;

    document.querySelectorAll('.theme-option').forEach(btn => {
        btn.classList.toggle('active', btn.dataset.theme === active.id);
    });

    const sideBtn = document.getElementById('themeToggleBtn');
    if (sideBtn) updateThemeBtn(sideBtn);
}

function injectTopThemeSwitcher() {
    if (document.getElementById('topThemeMenuWrap')) return;
    const main = document.querySelector('.main-content');
    if (!main) return;

    const bar = document.createElement('div');
    bar.className = 'top-theme-bar';
    bar.innerHTML = `
        <div class="theme-menu-wrap" id="topThemeMenuWrap">
            <button type="button" class="theme-trigger-btn" id="topThemeTriggerBtn">
                <span class="theme-dot" id="topThemeDot"></span>
                <span id="topThemeLabel">Crisp Light</span>
                <i class="fas fa-chevron-down" style="font-size:0.72rem; opacity:0.7;"></i>
            </button>
            <div class="theme-dropdown" id="topThemeDropdown">
                ${APP_THEMES.map(t => `
                    <button type="button" class="theme-option" data-theme="${t.id}">
                        <span style="display:flex; align-items:center; gap:8px;">
                            <span class="theme-dot" style="background:${t.dot};"></span>
                            ${t.label}
                        </span>
                        <i class="fas ${t.icon}" style="font-size:0.8rem; opacity:0.75;"></i>
                    </button>
                `).join('')}
            </div>
        </div>
    `;
    main.insertBefore(bar, main.firstChild);

    const trigger = document.getElementById('topThemeTriggerBtn');
    const dropdown = document.getElementById('topThemeDropdown');
    trigger.addEventListener('click', (e) => {
        e.stopPropagation();
        dropdown.classList.toggle('open');
    });
    document.addEventListener('click', () => dropdown.classList.remove('open'));
    dropdown.querySelectorAll('.theme-option').forEach(opt => {
        opt.addEventListener('click', () => {
            applyTheme(opt.dataset.theme);
            dropdown.classList.remove('open');
        });
    });
}

function initTheme() {
    injectTopThemeSwitcher();
    const savedTheme = localStorage.getItem('theme') || 'light';
    applyTheme(savedTheme);

    const themeBtn = document.getElementById('themeToggleBtn');
    if (themeBtn) {
        themeBtn.addEventListener('click', (e) => {
            e.preventDefault();
            const curr = localStorage.getItem('theme') || 'light';
            const idx = APP_THEMES.findIndex(t => t.id === curr);
            const next = APP_THEMES[(idx + 1) % APP_THEMES.length].id;
            applyTheme(next);
        });
    }
}

function updateThemeBtn(btn) {
    const curr = localStorage.getItem('theme') || 'light';
    const active = APP_THEMES.find(t => t.id === curr) || APP_THEMES[0];
    btn.innerHTML = `<i class="fas ${active.icon}"></i> Theme: ${active.label}`;
}

// Unified Student Sidebar across all /student/ pages
function initStudentSidebar() {
    const path = window.location.pathname;
    if (!path.startsWith('/student/')) return;
    const navList = document.querySelector('.sidebar nav ul');
    if (!navList) return;

    const isCategoriesActive = path.includes('/categories.html') || path.includes('/category.html')
        || path.includes('/subcategory.html') || path.includes('/practice.html') || path.includes('/result.html');
    const isCodingActive = path.includes('/coding.html') || path.includes('/coding-problem.html');
    const isMockActive = path.includes('/mock-tests.html') || path.includes('/test-instructions.html') || path.includes('/test-result.html');

    const items = [
        { href: '/student/dashboard.html', icon: 'fas fa-home', label: 'Dashboard', active: path.includes('/dashboard.html') },
        { href: '/student/categories.html', icon: 'fas fa-th-list', label: 'Categories', active: isCategoriesActive },
        { href: '/student/coding.html', icon: 'fas fa-code', label: 'Coding Arena', active: isCodingActive },
        { href: '/student/visualizer.html', icon: 'fas fa-project-diagram', label: 'Visualizer', active: path.includes('/visualizer.html') },
        { href: '/student/company-prep.html', icon: 'fas fa-building', label: 'Company Prep', active: path.includes('/company-prep.html') },
        { href: '/student/notes.html', icon: 'fas fa-book-open', label: 'Study Notes', active: path.includes('/notes.html') },
        { href: '/student/flip-cards.html', icon: 'fas fa-clone', label: 'Flip Cards', active: path.includes('/flip-cards.html') },
        { href: '/student/mistakes.html', icon: 'fas fa-redo-alt', label: 'Mistake Journal', active: path.includes('/mistakes.html') },
        { href: '/student/progress.html', icon: 'fas fa-chart-line', label: 'Progress', active: path.includes('/progress.html') },
        { href: '/student/leaderboard.html', icon: 'fas fa-trophy', label: 'Leaderboard', active: path.includes('/leaderboard.html') },
        { href: '/student/mock-tests.html', icon: 'fas fa-laptop-code', label: 'Mock Tests', active: isMockActive },
        { href: '/student/history.html', icon: 'fas fa-history', label: 'Practice History', active: path.includes('/history.html') },
        { href: '/student/saved-questions.html', icon: 'fas fa-bookmark', label: 'Saved Questions', active: path.includes('/saved-questions.html') },
        { href: '#', id: 'themeToggleBtn', icon: 'fas fa-moon', label: 'Dark Mode', active: false },
        { href: '#', id: 'logoutBtn', icon: 'fas fa-sign-out-alt', label: 'Logout', active: false }
    ];

    navList.innerHTML = items.map(item => `
        <li><a href="${item.href}"${item.id ? ` id="${item.id}"` : ''}${item.active ? ' class="active"' : ''}><i class="${item.icon}"></i> ${item.label}</a></li>
    `).join('');

    initLogoutBtn();
}

// Unified Admin Sidebar across all /admin/ pages
function initAdminSidebar() {
    const path = window.location.pathname;
    if (!path.startsWith('/admin/')) return;
    const navList = document.querySelector('.sidebar nav ul');
    if (!navList) return;

    const items = [
        { href: '/admin/dashboard.html', icon: 'fas fa-home', label: 'Dashboard', active: path.includes('/dashboard.html') },
        { href: '/admin/categories.html', icon: 'fas fa-th-list', label: 'Categories & Topics', active: path.includes('/categories.html') || path.includes('/questions.html') },
        { href: '/admin/tests.html', icon: 'fas fa-laptop-code', label: 'Manage Mock Tests', active: path.includes('/tests.html') },
        { href: '/admin/content-upload.html', icon: 'fas fa-cloud-upload-alt', label: 'Upload PDFs & DSA', active: path.includes('/content-upload.html') },
        { href: '/admin/ai-generator.html', icon: 'fas fa-robot', label: 'AI Generator', active: path.includes('/ai-generator.html') },
        { href: '#', id: 'themeToggleBtn', icon: 'fas fa-moon', label: 'Dark Mode', active: false },
        { href: '#', id: 'logoutBtn', icon: 'fas fa-sign-out-alt', label: 'Logout', active: false }
    ];

    navList.innerHTML = items.map(item => `
        <li><a href="${item.href}"${item.id ? ` id="${item.id}"` : ''}${item.active ? ' class="active"' : ''}><i class="${item.icon}"></i> ${item.label}</a></li>
    `).join('');

    initLogoutBtn();
}

// Call on load
document.addEventListener('DOMContentLoaded', () => {
    initStudentSidebar();
    initAdminSidebar();
    initTheme();
});
