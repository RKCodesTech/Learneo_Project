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

// --- Card Template (With Chat Button) ---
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

    // Action Button (Chat Redirect)
    return `
        <div class="rec-card">
            <div class="rec-avatar">${avatar}</div>
            <div class="rec-info">
                <h3>${name}</h3>
                <p>${details.join(' • ')}</p>
                ${user.description ? `<div class="rec-desc">"${user.description}"</div>` : ''}
            </div>
            <div style="margin-top: 15px;">
                <a href="chat.html?userId=${user.userId}" class="btn btn-outline" style="font-size: 0.85rem; padding: 6px 12px;">Message</a>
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

        // 1. Get skills I want to LEARN (to find Tutors)
        const learnSkills = mySkills.filter(s => s.roleType === 'LEARN');
        // 2. Get skills I want to TEACH (to find Learners)
        const teachSkills = mySkills.filter(s => s.roleType === 'TEACH');

        // Fetch Tutors
        if(learnSkills.length > 0) {
            // Fetch teachers for each skill I want to learn
            const promises = learnSkills.map(s => apiFetch(`/api/skills/${s.skillId}/teachers`));
            const results = await Promise.all(promises);
            const allTeachers = results.flatMap(r => r.data || []);
            
            // Deduplicate by userId, EXCLUDE MYSELF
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
            
            // Deduplicate by userId, EXCLUDE MYSELF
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
    } catch(e) {}
}

// Init
loadRecommendations();
loadActivity();