const API_URL = '/auth';
const LINKS_API = '/api/v1/links';
const baseUrl = window.location.origin;

async function register() {
    const name = document.getElementById('username').value;
    const password = document.getElementById('password').value;

    const response = await fetch(`${API_URL}/register`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name, password })
    });
    const data = await response.json();
    alert(data.error === 'ok' ? "Реєстрація успішна!" : "Помилка: " + data.error);
}

async function login() {
    const name = document.getElementById('username').value;
    const password = document.getElementById('password').value;

    const response = await fetch(`${API_URL}/login`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name, password })
    });
    const data = await response.json();

    if (data.error === 'ok') {
        localStorage.setItem('token', data.authToken);
        localStorage.setItem('username', name);
        showMainSection();
    } else {
        alert("Помилка входу: " + data.error);
    }
}

function showMainSection() {
    document.getElementById('auth-section').classList.add('hidden');
    document.getElementById('main-section').classList.remove('hidden');
    document.getElementById('user-display').innerText = localStorage.getItem('username');
    loadLinks(); // Завантажуємо список при вході
}

function logout() {
    localStorage.clear();
    location.reload();
}

// Отримання списку посилань
async function loadLinks() {
    const token = localStorage.getItem('token');
    const response = await fetch(LINKS_API, {
        headers: { 'Authorization': `Bearer ${token}` }
    });

    if (response.status === 401) return logout();

    const links = await response.json();
    const listBody = document.getElementById('links-list');
    listBody.innerHTML = '';

    links.userLinks.forEach(link => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td><small>${link.original}</small></td>
            <td><a href="/${link.shortened}" target="_blank">${link.shortened}</a></td>
            <td>${new Date(link.createdAt).toLocaleString()}</td>
            <td>${link.usage}</td>
            <td>${new Date(link.expiresAt).toLocaleString()}</td>
            <td>
                <button class="edit" onclick="editLink('${link.id}', '${link.original}')">✎</button>
                <button class="delete" onclick="deleteLink('${link.id}')">🗑</button>
            </td>
        `;
        listBody.appendChild(row);
    });
}

// Створення нового
async function shorten() {
    const url = document.getElementById('longUrl').value;
    const token = localStorage.getItem('token');

    const response = await fetch(LINKS_API, {
        method: 'POST',
        headers: { 
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}` 
        },
        body: JSON.stringify({ original: url })
    });

    if (response.ok) {
        document.getElementById('longUrl').value = '';
        loadLinks(); // Оновлюємо список
    } else {
        alert("Помилка при створенні");
    }
}

// Видалення
async function deleteLink(id) {
    if (!confirm("Ви впевнені?")) return;
    
    const token = localStorage.getItem('token');
    await fetch(`${LINKS_API}?id=${id}`, {
        method: 'DELETE',
        headers: { 'Authorization': `Bearer ${token}` }
    });
    loadLinks();
}

// Редагування
async function editLink(id, oldUrl) {
    const newUrl = prompt("Введіть нове посилання:", oldUrl);
    if (!newUrl || newUrl === oldUrl) return;

    const token = localStorage.getItem('token');
    await fetch(LINKS_API, {
        method: 'PATCH',
        headers: { 
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}` 
        },
        body: JSON.stringify({ original: newUrl, "id": id })
    });
    loadLinks();
}

// Перевірка авторизації при завантаженні сторінки
if (localStorage.getItem('token')) {
    showMainSection();
}
