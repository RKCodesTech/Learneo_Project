let learneoUnreadPollTimer = null;

async function loadUnreadCount() {
    const token = localStorage.getItem('token');
    const badge = document.getElementById('notifBadge');
    if (!token || !badge) return;

    try {
        const res = await fetch('/api/notifications/unread-count', {
            headers: { 'Authorization': 'Bearer ' + token }
        });
        if (!res.ok) return;
        const data = await res.json();
        const count = Number(data?.data ?? 0);

        if (count > 0) {
            badge.textContent = count > 99 ? '99+' : String(count);
            badge.style.display = 'block';
        } else {
            badge.textContent = '0';
            badge.style.display = 'none';
        }
    } catch (_) {
        // Ignore transient network errors during badge sync
    }
}

function renderSidebarAndHeader(activePage = '', pageTitle = 'Dashboard') {
    const user = JSON.parse(localStorage.getItem('user') || '{}');
    const userName = user.name || 'User';

    const sidebarHTML = `
        <aside class="sidebar animate-fade">
            <div class="sidebar-logo">Learneo.</div>

            <nav style="flex: 1;">
                <a href="dashboard.html" class="nav-item ${activePage === 'dashboard' ? 'active' : ''}">
                    <svg fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6"></path></svg>
                    Dashboard
                </a>
                <a href="skills.html" class="nav-item ${activePage === 'skills' ? 'active' : ''}">
                    <svg fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253"></path></svg>
                    Skills
                </a>
                <a href="explore.html" class="nav-item ${activePage === 'explore' ? 'active' : ''}">
                    <svg fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 12a9 9 0 01-9 9m9-9a9 9 0 00-9-9m9 9H3m9 9a9 9 0 01-9-9m9 9c1.657 0 3-4.03 3-9s-1.343-9-3-9m0 18c1.657 0-3-4.03-3-9s1.343-9 3-9m-9 9a9 9 0 019-9"></path></svg>
                    Explore
                </a>
                <a href="requests.html" class="nav-item ${activePage === 'requests' ? 'active' : ''}">
                    <svg fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 8l7.89 5.26a2 2 0 002.22 0L21 8M5 19h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z"></path></svg>
                    Requests
                </a>
                <a href="profile.html" class="nav-item ${activePage === 'profile' ? 'active' : ''}">
                    <svg fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"></path></svg>
                    Profile
                </a>
            </nav>

            <div style="margin-top: auto; border-top: 1px solid var(--border-color); padding-top: 20px;">
                <button onclick="logout()" class="nav-item" style="width: 100%; text-align: left; background: none; border: none; cursor: pointer;">
                    <svg fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1"></path></svg>
                    Logout
                </button>
            </div>
        </aside>
    `;

    const headerHTML = `
        <header class="top-header animate-fade">
            <div class="welcome-text">
                <h1>${pageTitle}</h1>
                <p>Welcome back, ${userName}</p>
            </div>
            <div class="header-icons">
                <a href="chat.html" class="icon-btn" title="Messages" style="${activePage === 'chat' ? 'color: var(--color-primary);' : ''}">
                    <svg width="24" height="24" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z"></path></svg>
                </a>

                <div style="position: relative; display: flex; align-items: center;">
                    <a href="notifications.html" class="icon-btn" title="Notifications" style="${activePage === 'notifications' ? 'color: var(--color-primary);' : ''}">
                        <svg width="24" height="24" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9"></path></svg>
                    </a>
                    <span id="notifBadge" style="display:none; position: absolute; top: 0px; right: 0px; background: var(--color-accent); color: #fff; font-size: 0.6rem; font-weight: bold; padding: 2px 5px; border-radius: 10px; pointer-events: none;">0</span>
                </div>

                <button class="icon-btn" onclick="toggleTheme()" title="Toggle Theme">
                    <svg width="24" height="24" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M20.354 15.354A9 9 0 018.646 3.646 9.003 9.003 0 0012 21a9.003 9.003 0 008.354-5.646z"></path></svg>
                </button>

                <a href="profile.html" class="avatar" style="width: 40px; height: 40px; font-size: 1rem;">
                    ${userName.charAt(0).toUpperCase()}
                </a>
            </div>
        </header>
    `;

    const appLayout = document.getElementById('appLayout');
    if (appLayout) {
        appLayout.insertAdjacentHTML('afterbegin', sidebarHTML);
        const mainContent = document.getElementById('mainContent');
        if (mainContent) {
            mainContent.insertAdjacentHTML('afterbegin', headerHTML);
        }
    }

    loadUnreadCount();

    if (learneoUnreadPollTimer) {
        clearInterval(learneoUnreadPollTimer);
    }
    learneoUnreadPollTimer = setInterval(loadUnreadCount, 20000);

    document.addEventListener('visibilitychange', () => {
        if (!document.hidden) {
            loadUnreadCount();
        }
    });
}