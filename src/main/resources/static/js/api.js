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