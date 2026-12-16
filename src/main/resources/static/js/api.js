const API_BASE_URL = 'http://localhost:8080';

async function apiFetch(endpoint, method = 'GET', body = null) {
    const token = localStorage.getItem('token');
    
    const headers = { 'Content-Type': 'application/json' };
    if (token) headers['Authorization'] = `Bearer ${token}`;

    const config = { method, headers };
    if (body) config.body = JSON.stringify(body);

    try {
        const response = await fetch(`${API_BASE_URL}${endpoint}`, config);
        
        if (response.status === 401) {
            localStorage.removeItem('token');
            localStorage.removeItem('user');
            window.location.href = 'login.html';
            return;
        }

        const data = await response.json();
        if (!response.ok) throw new Error(data.message || 'Something went wrong');
        return data;
    } catch (error) {
        throw error;
    }
}

function showAlert(containerId, message, type = 'danger') {
    const container = document.getElementById(containerId);
    if (!container) return;
    
    // Using design system colors
    const bg = type === 'danger' ? 'var(--color-danger)' : 'var(--color-success)';
    const text = '#ffffff';
    
    container.innerHTML = `
        <div style="padding: 12px; border-radius: 6px; margin-bottom: 20px; 
                    color: ${text}; background-color: ${bg}; font-size: 0.9rem;">
            ${message}
        </div>
    `;
}

function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    window.location.href = 'index.html';
}
function showToast(message, type = 'success') {
    let container = document.getElementById('learneoToastContainer');
    if (!container) {
        container = document.createElement('div');
        container.id = 'learneoToastContainer';
        container.style.cssText = `
            position: fixed; top: 20px; right: 20px; z-index: 9999;
            display: flex; flex-direction: column; gap: 10px; max-width: 360px;
        `;
        document.body.appendChild(container);
    }

    const toast = document.createElement('div');
    const bg = type === 'danger' ? 'var(--color-danger, #dc2626)' : 'var(--color-sage, #4f772d)';
    toast.style.cssText = `
        background: ${bg}; color: #fff; padding: 12px 16px; border-radius: 8px;
        box-shadow: 0 8px 24px rgba(0,0,0,0.35); font-size: 0.9rem;
    `;
    toast.textContent = message;
    container.appendChild(toast);

    setTimeout(() => {
        toast.remove();
    }, 3200);
}

function showConfirmModal(message, confirmText = 'Confirm') {
    return new Promise((resolve) => {
        const existing = document.getElementById('learneoConfirmBackdrop');
        if (existing) existing.remove();

        const backdrop = document.createElement('div');
        backdrop.id = 'learneoConfirmBackdrop';
        backdrop.style.cssText = `
            position: fixed; inset: 0; background: rgba(0, 0, 0, 0.65);
            display: flex; align-items: center; justify-content: center;
            z-index: 9998; padding: 16px;
        `;

        backdrop.innerHTML = `
            <div style="
                width: 100%; max-width: 400px;
                background: var(--bg-card, #18181b);
                border: 1px solid var(--border-color, #2e2e36);
                border-radius: 12px; padding: 20px; color: inherit;
            ">
                <h3 style="margin: 0 0 8px 0; font-size: 1.05rem;">Confirm Action</h3>
                <p style="margin: 0 0 18px 0; color: var(--text-secondary, #a1a1aa); font-size: 0.92rem;">${message}</p>
                <div style="display: flex; justify-content: flex-end; gap: 10px;">
                    <button type="button" id="learneoCancelBtn" class="btn btn-outline" style="padding: 6px 14px;">Cancel</button>
                    <button type="button" id="learneoOkBtn" class="btn btn-primary" style="padding: 6px 14px;">${confirmText}</button>
                </div>
            </div>
        `;

        document.body.appendChild(backdrop);

        const cleanup = (result) => {
            backdrop.remove();
            resolve(result);
        };

        backdrop.querySelector('#learneoCancelBtn').addEventListener('click', () => cleanup(false));
        backdrop.querySelector('#learneoOkBtn').addEventListener('click', () => cleanup(true));
        backdrop.addEventListener('click', (e) => {
            if (e.target === backdrop) cleanup(false);
        });
    });
}