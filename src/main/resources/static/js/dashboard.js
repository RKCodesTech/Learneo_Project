let currentUser = JSON.parse(localStorage.getItem('user') || '{}');
let tutorsData = [];
let learnersData = [];
let currentTab = 'tutors';

// --- Tab Switching ---
function switchTab(tab) {
    currentTab = tab;
    document.getElementById('tabTutors').classList.toggle('active', tab === 'tutors');
    document.getElementById('tabLearners').classList.toggle('active', tab === 'learners');
    renderTabContent();
}

function renderTabContent() {
    const grid = document.getElementById('recGrid');
    const emptyMsg = document.getElementById('emptyMsg');
    const data = currentTab === 'tutors' ? tutorsData : learnersData;
    
    // Empty State Handling
    if(!data || data.length === 0) {
        grid.innerHTML = '';
        emptyMsg.innerHTML = currentTab === 'tutors' 
            ? "We couldn't find any tutors matching your skills yet. Try adding more skills you want to learn." 
            : "We couldn't find any learners matching the skills you teach yet.";
        emptyMsg.style.display = 'block';
        document.getElementById('viewMoreBtn').style.display = 'none';
        return;
    }

    emptyMsg.style.display = 'none';
    grid.innerHTML = data.slice(0, 2).map(u => createRecCard(u, currentTab)).join('');
    
    const btn = document.getElementById('viewMoreBtn');
    if (data.length > 2) {
        btn.style.display = 'inline-block';
        btn.textContent = 'View More';
        btn.dataset.expanded = 'false';
    } else {
        btn.style.display = 'none';
    }
}

// --- View More ---
function viewMore() {
    const grid = document.getElementById('recGrid');
    const btn = document.getElementById('viewMoreBtn');
    const data = currentTab === 'tutors' ? tutorsData : learnersData;
    
    if(btn.dataset.expanded === 'true') {
        grid.innerHTML = data.slice(0, 2).map(u => createRecCard(u, currentTab)).join('');
        btn.textContent = 'View More';
        btn.dataset.expanded = 'false';
    } else {
        grid.innerHTML = data.slice(0, 6).map(u => createRecCard(u, currentTab)).join('');
        btn.textContent = 'Show Less';
        btn.dataset.expanded = 'true';
    }
}

// --- Card Template (FIXED) ---
function createRecCard(user, type) {
    const name = user.userName || 'Learneo User';
    const initial = name.charAt(0).toUpperCase();
    
    const avatar = user.userProfilePhoto 
        ? `<img src="${user.userProfilePhoto}" alt="${name}" style="width: 100%; height: 100%; border-radius: 50%; object-fit: cover;">` 
        : initial;
    
    let details = [];
    if(user.skillName) details.push(user.skillName);
    if(type === 'tutors' && user.hourlyRate) details.push(`₹${user.hourlyRate}/hr`);
    if(user.preferredMode) details.push(user.preferredMode);

    // Using safe single quotes inside the onclick attribute
    return `
        <div class="rec-card" style="cursor: pointer; display: flex; flex-direction: column;" onclick="window.location.href='public-profile.html?id=${user.userId}'">
            <div style="display: flex; align-items: flex-start; gap: 15px; width: 100%;">
                <div class="rec-avatar">${avatar}</div>
                <div class="rec-info" style="flex: 1;">
                    <h3 style="margin-bottom: 5px;">${name}</h3>
                    <p style="margin: 0; color: var(--text-secondary); font-size: 0.9rem;">${details.join(' • ')}</p>
                    ${user.description ? `<div class="rec-desc" style="margin-top: 5px; font-size: 0.85rem; color: var(--text-muted); font-style: italic;">"${user.description}"</div>` : ''}
                </div>
            </div>
            <div style="margin-top: 15px; display: flex; justify-content: space-between; align-items: center; width: 100%; border-top: 1px solid var(--border-color); padding-top: 15px;">
                <span style="font-size: 0.85rem; color: var(--color-primary); font-weight: 600;">View Profile &rarr;</span>
                <a href="chat.html?userId=${user.userId}" class="btn btn-outline" style="font-size: 0.8rem; padding: 6px 12px;" onclick="event.stopPropagation();">Message</a>
            </div>
        </div>
    `;
}

// --- Fetch Real Data ---
async function loadRecommendations() {
    try {
        const mySkillsRes = await apiFetch('/api/skills/me');
        const mySkills = mySkillsRes.data || [];

        if(mySkills.length === 0) {
            renderTabContent();
            return;
        }

        const learnSkills = mySkills.filter(s => s.roleType === 'LEARN');
        const teachSkills = mySkills.filter(s => s.roleType === 'TEACH');

        // Fetch Tutors
        if(learnSkills.length > 0) {
            const promises = learnSkills.map(s => apiFetch(`/api/skills/${s.skillId}/teachers`));
            const results = await Promise.all(promises);
            const allTeachers = results.flatMap(r => r.data || []);
            
            tutorsData = Array.from(new Map(
                allTeachers
                .filter(u => u.userId !== currentUser.id) 
                .map(u => [u.userId, u])
            ).values());
        }

        // Fetch Learners
        if(teachSkills.length > 0) {
            const promises = teachSkills.map(s => apiFetch(`/api/skills/${s.skillId}/learners`));
            const results = await Promise.all(promises);
            const allLearners = results.flatMap(r => r.data || []);
            
            learnersData = Array.from(new Map(
                allLearners
                .filter(u => u.userId !== currentUser.id)
                .map(u => [u.userId, u])
            ).values());
        }

        renderTabContent();
    } catch(e) {
        console.error('Failed to load recommendations', e);
    }
}

// --- Fetch Recent Activity ---
async function loadActivity() {
    try {
        const res = await apiFetch('/api/notifications');
        const notifs = (res.data || []).slice(0, 5); 
        const container = document.getElementById('activityList');
        
        if(notifs.length === 0) {
            container.innerHTML = '<p style="color: var(--text-muted); font-size: 0.9rem;">No recent activity.</p>';
            return;
        }

        container.innerHTML = notifs.map(n => `
            <div class="activity-card">
                <div class="activity-time">${new Date(n.createdAt).toLocaleDateString()}</div>
                <div class="activity-text">${n.message}</div>
            </div>
        `).join('');
    } catch(e) {
        console.error("Failed to load activity", e);
    }
}

// Init
loadRecommendations();
loadActivity();