const AUTH = '/typing-girl/api/auth/';
const TOKEN = 'token';
const app = document.querySelector('#app');
let activeToken;

async function request(action, token, body) {
  const headers = {};
  if (token) headers.token = token;
  if (body) headers['Content-Type'] = 'application/json';
  const response = await fetch(AUTH + action, {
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
  if (!response.ok || result.code !== 0) throw new Error(result.msg || '请求失败，请重试');
  return result.data;
}

function showLogin(message = '') {
  app.innerHTML = '<main class="account-panel"><form><h1>Luna &amp; Keys</h1><p>使用玩家账号登录</p><label>用户名<input name="username" autocomplete="username" required maxlength="64"></label><label>密码<input name="password" type="password" autocomplete="current-password" required></label><button type="submit">登录</button><p role="alert"></p></form></main>';
  const form = app.querySelector('form');
  const feedback = form.querySelector('[role=alert]');
  feedback.textContent = message;
  form.onsubmit = async event => {
    event.preventDefault();
    const button = form.querySelector('button');
    button.disabled = true;
    try {
      const player = await request('login', null, { username: form.username.value.trim(), password: form.password.value });
      localStorage.setItem(TOKEN, player.token);
      location.reload();
    } catch (error) {
      feedback.textContent = error.message;
      button.disabled = false;
    }
  };
}

async function start() {
  activeToken = localStorage.getItem(TOKEN);
  if (!activeToken) return showLogin();
  try {
    const player = await request('me', activeToken);
    if (localStorage.getItem(TOKEN) !== activeToken) return location.reload();
    app.dataset.player = player.username;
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
  if (!document.hidden && app.dataset.player) request('me', activeToken).catch(error => {
    document.querySelector('#toast').textContent = error.message;
  });
});
document.addEventListener('click', async event => {
  const button = event.target.closest('[data-logout]');
  if (!button) return;
  button.disabled = true;
  try {
    await request('logout', activeToken, {});
    localStorage.removeItem(TOKEN);
    location.reload();
  } catch (error) {
    button.disabled = false;
    window.alert(error.message);
  }
});
start();
