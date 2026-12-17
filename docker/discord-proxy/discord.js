const KEYCLOAK = 'http://keycloak:8080';
const TOKEN_API = `${KEYCLOAK}/realms/moirai/protocol/openid-connect/token`;
const ADMIN_API = `${KEYCLOAK}/admin/realms/moirai`;
const LOCAL_BOT_TOKEN = 'moirai-user-lookup-local';

function postForm(url, body) {
    return ngx.fetch(url, {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded', Accept: 'application/json' },
        body: body
    });
}

function botLogin(botToken) {
    return postForm(TOKEN_API, 'grant_type=client_credentials&client_id=moirai-user-lookup&client_secret='
        + encodeURIComponent(botToken));
}

async function callAdmin(login, method, path) {
    const token = (await login.json()).access_token;

    return ngx.fetch(ADMIN_API + path, { method: method, headers: { Authorization: `Bearer ${token}` } });
}

// Opens the registration form, unless the browser already has a Keycloak session:
// then the person has an account, and Keycloak would make them register a second one.
async function signUp(r) {
    const authorize = `/realms/moirai/protocol/openid-connect/auth?${r.variables.args}`;
    const session = await ngx.fetch(`${KEYCLOAK}${authorize}&prompt=none`, {
        headers: { Cookie: `KEYCLOAK_IDENTITY=${r.variables.cookie_KEYCLOAK_IDENTITY || ''}` }
    });
    const signedOut = (session.headers.get('Location') || '').includes('error=login_required');

    r.return(302, signedOut ? `${authorize}&prompt=create` : authorize);
}

async function user(r) {
    const id = r.uri.slice('/users/'.length);
    const login = await botLogin((r.headersIn.Authorization || '').replace(/^Bot /, ''));

    if (!login.ok) {
        r.return(login.status);
        return;
    }

    const reply = await callAdmin(login, 'GET', `/users/${encodeURIComponent(id)}`);

    if (!reply.ok) {
        r.return(reply.status);
        return;
    }

    const found = await reply.json();

    r.headersOut['Content-Type'] = 'application/json';
    r.return(200, JSON.stringify({ id: found.id, username: found.username, email: found.email }));
}

// Discord revokes the whole authorization. Keycloak's own revoke keeps the browser's
// session, which would sign the same account in again without asking.
async function revoke(r) {
    const lookup = await postForm(`${TOKEN_API}/introspect`, r.requestText);

    if (!lookup.ok) {
        r.return(lookup.status);
        return;
    }

    const token = await lookup.json();

    if (!token.active) {
        r.return(200);
        return;
    }

    const login = await botLogin(LOCAL_BOT_TOKEN);

    if (!login.ok) {
        r.return(login.status);
        return;
    }

    const reply = await callAdmin(login, 'DELETE', `/sessions/${token.sid}`);

    r.return(reply.ok ? 200 : reply.status);
}

export default { signUp, user, revoke };
