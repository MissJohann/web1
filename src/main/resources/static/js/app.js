// 全局变量
let currentUser = null;
let currentPage = 'item';
let currentItemPage = 1;
let currentUserPage = 1;
const pageSize = 10;

// 页面加载完成后初始化
document.addEventListener('DOMContentLoaded', function() {
    checkSession();
    setupEventListeners();
    loadItemList();
});

// 检查会话状态
function checkSession() {
    fetch('/checkSession', { method: 'POST' })
    .then(response => response.json())
    .then(data => {
        if (data.status === 1) {
            currentUser = data;
            updateUserInfo();
        } else {
            window.location.href = 'login.html';
        }
    })
    .catch(error => {
        console.error('Session check error:', error);
        window.location.href = 'login.html';
    });
}

// 更新用户信息显示
function updateUserInfo() {
    if (currentUser) {
        document.getElementById('userInfo').textContent = 
            `欢迎您，${currentUser.fullName || currentUser.username}`;
        
        // 填充个人中心表单
        document.getElementById('profileUsername').value = currentUser.username;
        document.getElementById('profileFullName').value = currentUser.fullName || '';
        document.getElementById('profileEmail').value = currentUser.email || '';
        document.getElementById('profilePhone').value = currentUser.phone || '';
    }
}

// 设置事件监听器
function setupEventListeners() {
    // 导航菜单点击事件
    document.querySelectorAll('.nav-item').forEach(item => {
        if (item.id !== 'logoutBtn') {
            item.addEventListener('click', function() {
                const page = this.getAttribute('data-page');
                switchPage(page);
            });
        }
    });
    
    // 退出登录
    document.getElementById('logoutBtn').addEventListener('click', logout);
    
    // 个人中心表单提交
    document.getElementById('profileForm').addEventListener('submit', updateProfile);
    
    // 项目表单提交
    document.getElementById('itemForm').addEventListener('submit', saveItem);
    
    // 用户表单提交
    document.getElementById('userForm').addEventListener('submit', saveUser);
    
    // 搜索框回车事件
    document.getElementById('itemSearch').addEventListener('keypress', function(e) {
        if (e.key === 'Enter') searchItems();
    });
    
    document.getElementById('userSearch').addEventListener('keypress', function(e) {
        if (e.key === 'Enter') searchUsers();
    });
}

// 切换页面
function switchPage(page) {
    // 更新导航菜单状态
    document.querySelectorAll('.nav-item').forEach(item => {
        item.classList.remove('active');
    });
    document.querySelector(`[data-page="${page}"]`).classList.add('active');
    
    // 更新页面显示
    document.querySelectorAll('.page').forEach(pageEl => {
        pageEl.classList.remove('active');
    });
    document.getElementById(`${page}-page`).classList.add('active');
    
    currentPage = page;
    
    // 加载对应页面数据
    switch(page) {
        case 'item':
            loadItemList();
            break;
        case 'user':
            loadUserList();
            break;
        case 'profile':
            // 个人中心页面不需要额外加载数据
            break;
    }
}

// 退出登录
function logout() {
    if (confirm('确定要退出登录吗？')) {
        fetch('/logout', { method: 'POST' })
        .then(response => response.json())
        .then(data => {
            if (data.status === 1) {
                window.location.href = 'login.html';
            }
        })
        .catch(error => {
            console.error('Logout error:', error);
            window.location.href = 'login.html';
        });
    }
}

// 加载项目列表
function loadItemList(page = 1, search = '', filters = {}) {
    const formData = new FormData();
    formData.append('page', page);
    formData.append('size', pageSize);
    formData.append('keyword', search);
    
    fetch('/item/getItemList', { 
        method: 'POST',
        body: formData
    })
    .then(response => response.json())
    .then(data => {
        if (data.status === 1) {
            renderItemTable(data.list);
            renderItemPagination(data.total, page);
            currentItemPage = page;
        } else {
            showMessage(data.message || '加载失败', 'error');
        }
    })
    .catch(error => {
        console.error('Load items error:', error);
        showMessage('网络错误', 'error');
    });
}

// 渲染项目表格
function renderItemTable(items) {
    const tbody = document.getElementById('itemTableBody');
    tbody.innerHTML = '';
    
    if (items.length === 0) {
        tbody.innerHTML = '<tr><td colspan="10" style="text-align: center;">暂无数据</td></tr>';
        return;
    }
    
    items.forEach(item => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${item.id}</td>
            <td>${item.title}</td>
            <td>${item.description || '-'}</td>
            <td>${item.phone || '-'}</td>
            <td>${item.email || '-'}</td>
            <td>${item.category}</td>
            <td>${item.amount}</td>
            <td>${item.location || '-'}</td>
            <td>${formatDate(item.createTime)}</td>
            <td class="action-buttons">
                <button class="btn-sm btn-edit" onclick="editItem(${item.id})">
                    <i class="fas fa-edit"></i> 编辑
                </button>
                <button class="btn-sm btn-delete" onclick="deleteItem(${item.id})">
                    <i class="fas fa-trash"></i> 删除
                </button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

// 渲染项目分页
function renderItemPagination(total, currentPage) {
    const pagination = document.getElementById('itemPagination');
    const totalPages = Math.ceil(total / pageSize);
    
    if (totalPages <= 1) {
        pagination.innerHTML = '';
        return;
    }
    
    let html = '';
    
    // 上一页
    if (currentPage > 1) {
        html += `<button onclick="loadItemList(${currentPage - 1})"><i class="fas fa-chevron-left"></i></button>`;
    }
    
    // 页码
    for (let i = 1; i <= totalPages; i++) {
        if (i === currentPage) {
            html += `<button class="active">${i}</button>`;
        } else if (Math.abs(i - currentPage) <= 2) {
            html += `<button onclick="loadItemList(${i})">${i}</button>`;
        }
    }
    
    // 下一页
    if (currentPage < totalPages) {
        html += `<button onclick="loadItemList(${currentPage + 1})"><i class="fas fa-chevron-right"></i></button>`;
    }
    
    pagination.innerHTML = html;
}

// 搜索项目
function searchItems() {
    const search = document.getElementById('itemSearch').value;
    const filters = getItemFilters();
    loadItemList(1, search, filters);
}

// 获取项目筛选条件
function getItemFilters() {
    return {
        category: document.getElementById('categoryFilter').value,
        type: document.getElementById('typeFilter').value,
        tags: document.getElementById('tagsFilter').value,
        startDate: document.getElementById('startDateFilter').value,
        endDate: document.getElementById('endDateFilter').value
    };
}

// 应用筛选
function applyFilters() {
    searchItems();
}

// 重置筛选
function resetFilters() {
    document.getElementById('categoryFilter').value = '';
    document.getElementById('typeFilter').value = '';
    document.getElementById('tagsFilter').value = '';
    document.getElementById('startDateFilter').value = '';
    document.getElementById('endDateFilter').value = '';
    searchItems();
}

// 切换筛选框显示
function toggleFilter() {
    const content = document.getElementById('filterContent');
    const icon = document.getElementById('filterIcon');
    
    if (content.style.display === 'none') {
        content.style.display = 'block';
        icon.className = 'fas fa-chevron-up';
    } else {
        content.style.display = 'none';
        icon.className = 'fas fa-chevron-down';
    }
}

// 显示添加项目模态框
function showAddItemModal() {
    document.getElementById('itemModalTitle').textContent = '添加项目';
    document.getElementById('itemForm').reset();
    document.getElementById('itemId').value = '';
    document.getElementById('itemModal').style.display = 'block';
}

// 隐藏项目模态框
function hideItemModal() {
    document.getElementById('itemModal').style.display = 'none';
}

// 编辑项目
function editItem(id) {
    fetch(`/item/getItem?id=${id}`)
    .then(response => response.json())
    .then(data => {
        if (data.status === 1) {
            const item = data.data;
            document.getElementById('itemModalTitle').textContent = '编辑项目';
            document.getElementById('itemId').value = item.id;
            document.getElementById('itemTitle').value = item.title;
            document.getElementById('itemDescription').value = item.description || '';
            document.getElementById('itemCategory').value = item.category;
            document.getElementById('itemType').value = item.type;
            document.getElementById('itemTags').value = item.tags || '';
            document.getElementById('itemModal').style.display = 'block';
        } else {
            showMessage(data.message || '加载失败', 'error');
        }
    })
    .catch(error => {
        console.error('Load item error:', error);
        showMessage('网络错误', 'error');
    });
}

// 保存项目
function saveItem(e) {
    e.preventDefault();
    
    const formData = new FormData(document.getElementById('itemForm'));
    const itemData = Object.fromEntries(formData);
    
    // 检查是否有id参数（从表单或隐藏字段获取）
    const hasId = itemData.itemId || itemData.id;
    
    // 重新创建一个干净的formData对象，确保参数名完全匹配后端
    const cleanFormData = new FormData();
    
    // 添加id（如果存在）
    if (hasId) {
        cleanFormData.append('id', itemData.itemId || itemData.id);
    }
    
    // 添加所有必要的参数，确保字段名与后端期望的一致
    cleanFormData.append('title', document.getElementById('itemTitle').value || '');
    cleanFormData.append('description', document.getElementById('itemDescription').value || '');
    cleanFormData.append('category', document.getElementById('itemCategory').value || '');
    cleanFormData.append('publisherName', document.getElementById('publisherName').value || '');
    // 修改为与renderItemTable匹配的字段名
    cleanFormData.append('phone', document.getElementById('publisherPhone').value || '');
    cleanFormData.append('email', document.getElementById('publisherEmail').value || '');
    cleanFormData.append('location', document.getElementById('location').value || '');
    cleanFormData.append('amount', document.getElementById('amount').value || '');
    cleanFormData.append('publishTime', document.getElementById('publishTime').value || '');
    cleanFormData.append('tags', document.getElementById('itemTags').value || '');
    cleanFormData.append('type', document.getElementById('itemType').value || '');
    
    const url = hasId ? '/item/updateItem' : '/item/insertItem';
    const method = 'POST'; // 统一使用POST方法
    
    // 对于编辑项目，使用x-www-form-urlencoded格式
    if (hasId) {
        fetch(url, {
            method: method,
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: new URLSearchParams(cleanFormData).toString()
        })
        .then(response => response.json())
        .then(data => {
            if (data.status === 1) {
                showMessage('保存成功', 'success');
                hideItemModal();
                loadItemList(currentItemPage);
            } else {
                showMessage(data.message || '保存失败', 'error');
            }
        })
        .catch(error => {
            console.error('Save item error:', error);
            showMessage('网络错误', 'error');
        });
    } else {
        // 对于新增项目，直接使用已经创建的cleanFormData对象
        fetch(url, {
            method: method,
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: new URLSearchParams(cleanFormData).toString()
        })
        .then(response => response.json())
        .then(data => {
            if (data.status === 1) {
                showMessage('保存成功', 'success');
                hideItemModal();
                loadItemList(currentItemPage);
            } else {
                showMessage(data.message || '保存失败', 'error');
            }
        })
        .catch(error => {
            console.error('Save item error:', error);
            showMessage('网络错误', 'error');
        });
    }
}

// 删除项目
function deleteItem(id) {
    if (confirm('确定要删除这个项目吗？')) {
        // 改回使用POST方法，因为服务器不支持DELETE
        fetch(`/item/deleteItem`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: `id=${id}`
        })
        .then(response => response.json())
        .then(data => {
            if (data.status === 1) {
                showMessage('删除成功', 'success');
                loadItemList(currentItemPage);
            } else {
                showMessage(data.message || '删除失败', 'error');
            }
        })
        .catch(error => {
            console.error('Delete item error:', error);
            showMessage('网络错误', 'error');
        });
    }
}

// 加载用户列表
function loadUserList(page = 1, search = '') {
    const formData = new FormData();
    formData.append('page', page);
    formData.append('size', pageSize);
    formData.append('keyword', search);
    
    fetch('/user/getUserList', { 
        method: 'POST',
        body: formData
    })
    .then(response => response.json())
    .then(data => {
        if (data.status === 1) {
            renderUserTable(data.list);
            renderUserPagination(data.total, page);
            currentUserPage = page;
        } else {
            showMessage(data.message || '加载失败', 'error');
        }
    })
    .catch(error => {
        console.error('Load users error:', error);
        showMessage('网络错误', 'error');
    });
}

// 渲染用户表格
function renderUserTable(users) {
    const tbody = document.getElementById('userTableBody');
    tbody.innerHTML = '';
    
    if (users.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" style="text-align: center;">暂无数据</td></tr>';
        return;
    }
    
    users.forEach(user => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${user.id}</td>
            <td>${user.username}</td>
            <td>${user.fullName || '-'}</td>
            <td>${user.email || '-'}</td>
            <td>${getRoleBadge(user.role)}</td>
            <td>${formatDate(user.createTime)}</td>
            <td class="action-buttons">
                <button class="btn-sm btn-edit" onclick="editUser(${user.id})">
                    <i class="fas fa-edit"></i> 编辑
                </button>
                <button class="btn-sm btn-delete" onclick="deleteUser(${user.id})">
                    <i class="fas fa-trash"></i> 删除
                </button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

// 渲染用户分页
function renderUserPagination(total, currentPage) {
    const pagination = document.getElementById('userPagination');
    const totalPages = Math.ceil(total / pageSize);
    
    if (totalPages <= 1) {
        pagination.innerHTML = '';
        return;
    }
    
    let html = '';
    
    // 上一页
    if (currentPage > 1) {
        html += `<button onclick="loadUserList(${currentPage - 1})"><i class="fas fa-chevron-left"></i></button>`;
    }
    
    // 页码
    for (let i = 1; i <= totalPages; i++) {
        if (i === currentPage) {
            html += `<button class="active">${i}</button>`;
        } else if (Math.abs(i - currentPage) <= 2) {
            html += `<button onclick="loadUserList(${i})">${i}</button>`;
        }
    }
    
    // 下一页
    if (currentPage < totalPages) {
        html += `<button onclick="loadUserList(${currentPage + 1})"><i class="fas fa-chevron-right"></i></button>`;
    }
    
    pagination.innerHTML = html;
}

// 搜索用户
function searchUsers() {
    const search = document.getElementById('userSearch').value;
    loadUserList(1, search);
}

// 显示添加用户模态框
function showAddUserModal() {
    document.getElementById('userModalTitle').textContent = '添加用户';
    document.getElementById('userForm').reset();
    document.getElementById('userId').value = '';
    document.getElementById('userModal').style.display = 'block';
}

// 隐藏用户模态框
function hideUserModal() {
    document.getElementById('userModal').style.display = 'none';
}

// 编辑用户
function editUser(id) {
    // 使用POST方法调用API
    fetch(`/user/getUser`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
        },
        body: `id=${id}`
    })
    .then(response => response.json())
    .then(data => {
        if (data.status === 1) {
            const user = data.data;
            document.getElementById('userModalTitle').textContent = '编辑用户';
            document.getElementById('userId').value = user.id;
            document.getElementById('userUsername').value = user.username;
            document.getElementById('userPassword').value = '';
            // 兼容后端的nickname字段
            document.getElementById('userFullName').value = user.nickname || user.fullName || '';
            document.getElementById('userEmail').value = user.email || '';
            document.getElementById('userPhone').value = user.phone || '';
            document.getElementById('userRole').value = user.role || 'user';
            document.getElementById('userModal').style.display = 'block';
        } else {
            showMessage(data.message || '加载失败', 'error');
        }
    })
    .catch(error => {
        console.error('Load user error:', error);
        showMessage('网络错误', 'error');
    });
}

// 保存用户
function saveUser(e) {
    e.preventDefault();
    
    const formData = new FormData(document.getElementById('userForm'));
    const userData = Object.fromEntries(formData);
    
    const url = userData.id ? '/user/updateUser' : '/user/insertUser';
    const method = userData.id ? 'PUT' : 'POST';
    
    fetch(url, {
        method: method,
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(userData)
    })
    .then(response => response.json())
    .then(data => {
        if (data.status === 1) {
            showMessage('保存成功', 'success');
            hideUserModal();
            loadUserList(currentUserPage);
        } else {
            showMessage(data.message || '保存失败', 'error');
        }
    })
    .catch(error => {
        console.error('Save user error:', error);
        showMessage('网络错误', 'error');
    });
}

// 删除用户
function deleteUser(id) {
    if (confirm('确定要删除这个用户吗？')) {
        // 使用POST方法而不是DELETE
        fetch(`/user/deleteUser`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            },
            body: `id=${id}`
        })
        .then(response => response.json())
        .then(data => {
            // 判断状态为数字1而不是字符串'success'
            if (data.status === 1) {
                showMessage('删除成功', 'success');
                loadUserList(currentUserPage);
            } else {
                showMessage(data.message || '删除失败', 'error');
            }
        })
        .catch(error => {
            console.error('Delete user error:', error);
            showMessage('网络错误', 'error');
        });
    }
}

// 更新个人资料
function updateProfile(e) {
    e.preventDefault();
    
    const password = document.getElementById('profilePassword').value;
    const confirmPassword = document.getElementById('profileConfirmPassword').value;
    
    if (password && password !== confirmPassword) {
        showMessage('两次输入的密码不一致', 'error');
        return;
    }
    
    const profileData = {
        fullName: document.getElementById('profileFullName').value,
        email: document.getElementById('profileEmail').value,
        phone: document.getElementById('profilePhone').value,
        password: password || undefined
    };
    
    fetch('/user/updateProfile', {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(profileData)
    })
    .then(response => response.json())
    .then(data => {
        if (data.status === 1) {
            showMessage('个人信息更新成功', 'success');
            currentUser = { ...currentUser, ...profileData };
            updateUserInfo();
            document.getElementById('profilePassword').value = '';
            document.getElementById('profileConfirmPassword').value = '';
        } else {
            showMessage(data.message || '更新失败', 'error');
        }
    })
    .catch(error => {
        console.error('Update profile error:', error);
        showMessage('网络错误', 'error');
    });
}

// 工具函数
function formatDate(dateString) {
    if (!dateString) return '-';
    const date = new Date(dateString);
    return date.toLocaleDateString('zh-CN') + ' ' + date.toLocaleTimeString('zh-CN', { 
        hour: '2-digit', 
        minute: '2-digit' 
    });
}

function getStatusBadge(status) {
    const statusMap = {
        'active': { text: '活跃', class: 'success' },
        'inactive': { text: '未激活', class: 'warning' },
        'deleted': { text: '已删除', class: 'error' }
    };
    
    const statusInfo = statusMap[status] || { text: status, class: 'info' };
    return `<span class="badge badge-${statusInfo.class}">${statusInfo.text}</span>`;
}

function getRoleBadge(role) {
    const roleMap = {
        'admin': { text: '管理员', class: 'danger' },
        'user': { text: '普通用户', class: 'info' }
    };
    
    const roleInfo = roleMap[role] || { text: role, class: 'secondary' };
    return `<span class="badge badge-${roleInfo.class}">${roleInfo.text}</span>`;
}

function showMessage(message, type) {
    // 创建消息元素
    const messageDiv = document.createElement('div');
    messageDiv.className = `alert alert-${type}`;
    messageDiv.innerHTML = `
        <i class="fas fa-${type === 'success' ? 'check-circle' : 'exclamation-circle'}"></i>
        ${message}
    `;
    
    // 添加到页面顶部
    const content = document.querySelector('.content');
    content.insertBefore(messageDiv, content.firstChild);
    
    // 3秒后自动移除
    setTimeout(() => {
        messageDiv.remove();
    }, 3000);
}

// 模态框样式
const modalStyle = document.createElement('style');
modalStyle.textContent = `
    .modal {
        position: fixed;
        top: 0;
        left: 0;
        width: 100%;
        height: 100%;
        background: rgba(0, 0, 0, 0.5);
        display: flex;
        align-items: center;
        justify-content: center;
        z-index: 1000;
    }
    
    .modal-content {
        background: white;
        border-radius: 10px;
        padding: 30px;
        width: 500px;
        max-width: 90vw;
        max-height: 90vh;
        overflow-y: auto;
    }
    
    .badge {
        padding: 4px 8px;
        border-radius: 4px;
        font-size: 0.8rem;
        font-weight: 500;
    }
    
    .badge-success { background: #d4edda; color: #155724; }
    .badge-warning { background: #fff3cd; color: #856404; }
    .badge-error { background: #f8d7da; color: #721c24; }
    .badge-info { background: #d1ecf1; color: #0c5460; }
    .badge-danger { background: #f8d7da; color: #721c24; }
    .badge-secondary { background: #6c757d; color: white; }
`;

document.head.appendChild(modalStyle);