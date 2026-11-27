const AUTH = '/typing-girl/api/auth/';
const TOKEN = 'token';
const app = document.querySelector('#app');
let activeToken;

export async function apiRequest(path, token, body) {
  const headers = {};
  if (token) headers.token = token;
  if (body) headers['Content-Type'] = 'application/json';
  const response = await fetch(path, {
    method: body ? 'POST' : 'GET', headers, body: body && JSON.stringify(body), cache: 'no-store',
  });
  const result = await response.json();
  if (response.status === 401 || result.code === 401) {
    if (token && localStorage.getItem(TOKEN) === token) {
      localStorage.removeItem(TOKEN);
      location.reload();
    }
    throw new Error(result.msg || '请重新登录');
  }
  if (!response.ok || result.code !== 0) throw Object.assign(new Error(result.msg || '请求失败，请重试'), { code: result.code });
  return result.data;
}

function showLogin(message = '') {
  app.innerHTML = `
    <main class="account-panel">
      <div class="login-brand"><img src="./public/favicon.svg" alt="">Luna &amp; Keys</div>
      <form class="account-form">
        <h1>欢迎回来</h1>
        <label for="login-name">账号</label>
        <div class="login-field"><img src="./public/icons/user.svg" alt=""><input id="login-name" name="username" placeholder="请输入账号" autocomplete="username" required maxlength="64"></div>
        <label for="login-password">密码</label>
        <div class="login-field"><img src="./public/icons/lock.svg" alt=""><input id="login-password" name="password" placeholder="请输入密码" type="password" autocomplete="current-password" required><button class="login-eye" type="button" aria-label="显示密码" aria-pressed="false"><img src="./public/icons/eye.svg" alt=""></button></div>
        <button type="submit">登录</button>
        <p role="alert"></p>
      </form>
    </main>`;
  const form = app.querySelector('form');
  const feedback = form.querySelector('[role=alert]');
  feedback.textContent = message;
  const visibility = form.querySelector('.login-eye');
  visibility.onclick = () => {
    const show = form.password.type === 'password';
    form.password.type = show ? 'text' : 'password';
    visibility.setAttribute('aria-pressed', String(show));
    visibility.setAttribute('aria-label', show ? '隐藏密码' : '显示密码');
    visibility.firstElementChild.src = './public/icons/' + (show ? 'eye-off.svg' : 'eye.svg');
  };
  form.onsubmit = async event => {
    event.preventDefault();
    const button = form.querySelector('[type=submit]');
    button.disabled = true;
    button.textContent = '登录中…';
    feedback.textContent = '';
    try {
      const player = await apiRequest(AUTH + 'login', null, { username: form.username.value.trim(), password: form.password.value });
      localStorage.setItem(TOKEN, player.token);
      location.reload();
    } catch (error) {
      feedback.textContent = error.message;
      button.disabled = false;
      button.textContent = '登录';
    }
  };
}

async function start() {
  activeToken = localStorage.getItem(TOKEN);
  if (!activeToken) return showLogin();
  try {
    const player = await apiRequest(AUTH + 'me', activeToken);
    if (localStorage.getItem(TOKEN) !== activeToken) return location.reload();
    app.dataset.player = player.username;
    app.dataset.nickname = player.nickname ?? '';
    await import('./app.js');
  } catch (error) {
    showLogin(error.message);
  }
}

window.addEventListener('storage', event => {
  if (event.key === TOKEN || event.key === null) location.reload();
});
window.addEventListener('pageshow', event => {
  if (event.persisted) location.reload();
});
document.addEventListener('visibilitychange', () => {
  if (!document.hidden && app.dataset.player) apiRequest(AUTH + 'me', activeToken).catch(error => {
    document.querySelector('#toast').textContent = error.message;
  });
});
document.addEventListener('click', async event => {
  const button = event.target.closest('[data-logout]');
  if (!button) return;
  button.disabled = true;
  try {
    const { checkpointBeforeLogout } = await import('./app.js');
    await checkpointBeforeLogout();
    await apiRequest(AUTH + 'logout', activeToken, {});
    localStorage.removeItem(TOKEN);
    location.reload();
  } catch (error) {
    button.disabled = false;
    window.alert(error.message);
  }
});
start();
