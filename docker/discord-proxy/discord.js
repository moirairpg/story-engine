const KEYCLOAK = 'http://keycloak:8080';

async function user(r) {
    const id = r.uri.slice('/users/'.length);
    const botToken = (r.headersIn.Authorization || '').replace(/^Bot /, '');

    const login = await ngx.fetch(`${KEYCLOAK}/realms/moirai/protocol/openid-connect/token`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: 'grant_type=client_credentials&client_id=moirai-user-lookup&client_secret='
            + encodeURIComponent(botToken)
    });

    if (!login.ok) {
        r.return(login.status);
        return;
    }

    const token = (await login.json()).access_token;
    const reply = await ngx.fetch(`${KEYCLOAK}/admin/realms/moirai/users/${encodeURIComponent(id)}`, {
        headers: { Authorization: `Bearer ${token}` }
    });

    if (!reply.ok) {
        r.return(reply.status);
        return;
    }

    const found = await reply.json();

    r.headersOut['Content-Type'] = 'application/json';
    r.return(200, JSON.stringify({ id: found.id, username: found.username, email: found.email }));
}

export default { user };
