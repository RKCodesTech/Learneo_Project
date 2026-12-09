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

// --- Card Template ---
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

        console.log("1. My Skills Data:", mySkills);

        if(mySkills.length === 0) {
            renderTabContent();
            return;
        }

        // Split skills based on role
        const learnSkills = mySkills.filter(s => s.roleType === 'LEARN');
        const teachSkills = mySkills.filter(s => s.roleType === 'TEACH');

        console.log("2. My LEARN skills:", learnSkills);
        console.log("3. My TEACH skills:", teachSkills);

        // Fetch Tutors (Based on my LEARN skills)
        if(learnSkills.length > 0) {
            const promises = learnSkills.map(s => apiFetch(`/api/skills/${s.skillId}/teachers`));
            const results = await Promise.all(promises);
            const allTeachers = results.flatMap(r => r.data || []);
            
            tutorsData = Array.from(new Map(
                allTeachers
                .filter(u => u.userId !== currentUser.id) 
                .map(u => [u.userId, u])
            ).values());
            
            console.log("4. Found Tutors:", tutorsData);
        }

        // Fetch Learners (Based on my TEACH skills)
        if(teachSkills.length > 0) {
            const promises = teachSkills.map(s => apiFetch(`/api/skills/${s.skillId}/learners`));
            const results = await Promise.all(promises);
            
            console.log("5. Raw API Response for Learners:", results);
            
            const allLearners = results.flatMap(r => r.data || []);
            
            learnersData = Array.from(new Map(
                allLearners
                .filter(u => u.userId !== currentUser.id)
                .map(u => [u.userId, u])
            ).values());
            
            console.log("6. Found Learners (After Filter):", learnersData);
        }

        renderTabContent();
    } catch(e) {
        console.error('Failed to load recommendations', e);
    }
}

// --- Fetch Recent Activity (Right Sidebar) ---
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

// Initialize
loadRecommendations();
loadActivity();