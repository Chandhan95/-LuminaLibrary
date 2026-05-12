const API_URL = '/api';

// Navigation
document.querySelectorAll('.nav-btn').forEach(btn => {
    btn.addEventListener('click', (e) => {
        // Remove active class from all buttons and tabs
        document.querySelectorAll('.nav-btn').forEach(b => b.classList.remove('active'));
        document.querySelectorAll('.tab-pane').forEach(t => t.classList.remove('active'));
        
        // Add active class to clicked button and corresponding tab
        const target = e.currentTarget;
        target.classList.add('active');
        const tabId = target.getAttribute('data-tab');
        document.getElementById(tabId).classList.add('active');
        
        // Change title
        document.querySelector('.topbar h1').innerText = target.innerText.trim();

        // Load data based on tab
        if(tabId === 'dashboard') loadDashboard();
        if(tabId === 'books') loadBooks();
        if(tabId === 'members') loadMembers();
    });
});

// Modals
function showModal(modalId) {
    document.getElementById(modalId).classList.add('show');
}

function closeModal(modalId) {
    document.getElementById(modalId).classList.remove('show');
    document.getElementById(modalId).querySelector('form')?.reset();
}

// Toast
function showToast(message, isError = false) {
    const toast = document.getElementById('toast');
    toast.innerText = message;
    toast.style.borderLeft = `4px solid ${isError ? 'var(--danger)' : 'var(--success)'}`;
    toast.classList.add('show');
    setTimeout(() => {
        toast.classList.remove('show');
    }, 3000);
}

// API Calls
async function fetchAPI(endpoint, options = {}) {
    try {
        const response = await fetch(`${API_URL}${endpoint}`, {
            headers: { 'Content-Type': 'application/json' },
            ...options
        });
        
        if (!response.ok) {
            const error = await response.json().catch(() => ({}));
            throw new Error(error.error || 'Something went wrong');
        }
        
        return response.status !== 204 ? await response.json() : null;
    } catch (error) {
        showToast(error.message, true);
        throw error;
    }
}

// Loaders
async function loadDashboard() {
    try {
        const booksResponse = await fetch(`${API_URL}/books`);
        const membersResponse = await fetch(`${API_URL}/members`);
        
        if(booksResponse.ok) {
            const books = await booksResponse.json();
            document.getElementById('total-books-count').innerText = books.length || 0;
        }
        
        if(membersResponse.ok) {
            const members = await membersResponse.json();
            document.getElementById('total-members-count').innerText = members.length || 0;
        }
    } catch (error) {}
}

async function loadBooks() {
    try {
        const books = await fetchAPI('/books');
        const tbody = document.getElementById('books-table-body');
        tbody.innerHTML = books.map(book => `
            <tr>
                <td>#${book.bookId}</td>
                <td>${book.title}</td>
                <td>${book.author}</td>
                <td><span class="status-badge ${book.availability ? 'status-available' : 'status-issued'}">
                    ${book.availability ? 'Available' : 'Issued'}
                </span></td>
            </tr>
        `).join('');
    } catch (error) {}
}

async function loadMembers() {
    try {
        const response = await fetch(`${API_URL}/members`);
        if(response.ok) {
            const members = await response.json();
            const tbody = document.getElementById('members-table-body');
            tbody.innerHTML = members.map(member => `
                <tr>
                    <td>#${member.memberId}</td>
                    <td>${member.name}</td>
                    <td>${member.email}</td>
                </tr>
            `).join('');
        }
    } catch (error) {}
}

async function searchMemberBooks() {
    const memberId = document.getElementById('search-member-id').value;
    if (!memberId) return showToast('Please enter a Member ID', true);
    
    try {
        const issues = await fetchAPI(`/members/${memberId}/books`);
        const tbody = document.getElementById('issues-table-body');
        tbody.innerHTML = issues.map(issue => `
            <tr>
                <td>#${issue.issueId}</td>
                <td>${issue.book.title} (ID: ${issue.book.bookId})</td>
                <td>${issue.issueDate}</td>
                <td>${issue.returnDate || '<span class="status-badge status-issued">Active</span>'}</td>
            </tr>
        `).join('');
    } catch (error) {}
}

// Form Submit Handlers
document.getElementById('addBookForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const title = document.getElementById('bookTitle').value;
    const author = document.getElementById('bookAuthor').value;
    
    try {
        await fetchAPI('/books', {
            method: 'POST',
            body: JSON.stringify({ title, author })
        });
        showToast('Book added successfully!');
        closeModal('addBookModal');
        loadBooks();
        loadDashboard();
    } catch (error) {}
});

document.getElementById('addMemberForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const name = document.getElementById('memberName').value;
    const email = document.getElementById('memberEmail').value;
    
    try {
        await fetchAPI('/members', {
            method: 'POST',
            body: JSON.stringify({ name, email })
        });
        showToast('Member registered successfully!');
        closeModal('addMemberModal');
        loadMembers();
        loadDashboard();
    } catch (error) {}
});

document.getElementById('issueBookForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const bookId = parseInt(document.getElementById('issueBookId').value);
    const memberId = parseInt(document.getElementById('issueMemberId').value);
    
    try {
        await fetchAPI('/issues/issue', {
            method: 'POST',
            body: JSON.stringify({ bookId, memberId })
        });
        showToast('Book issued successfully!');
        closeModal('issueBookModal');
        loadBooks();
    } catch (error) {}
});

document.getElementById('returnBookForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const issueId = document.getElementById('returnIssueId').value;
    
    try {
        await fetchAPI(`/issues/return/${issueId}`, { method: 'PUT' });
        showToast('Book returned successfully!');
        closeModal('returnBookModal');
        loadBooks();
        if(document.getElementById('search-member-id').value) searchMemberBooks();
    } catch (error) {}
});

// Initial load
loadDashboard();
