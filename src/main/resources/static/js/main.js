"use strict";

// Access token lives only in this JavaScript variable.
// It is never written to localStorage, sessionStorage or a cookie.
let accessToken = null;
let currentUser = null;
let refreshInProgress = null;

const LOGIN_PATTERN = /^[A-Za-z]{3,50}$/;

const $ = (id) => document.getElementById(id);

function cookieValue(name) {
    const prefix = `${encodeURIComponent(name)}=`;

    return document.cookie
        .split(";")
        .map(value => value.trim())
        .find(value => value.startsWith(prefix))
        ?.slice(prefix.length) || null;
}

async function ensureCsrfToken() {
    if (!cookieValue("XSRF-TOKEN")) {
        await fetch("/api/auth/csrf", {
            credentials: "include"
        });
    }
}

function messageFrom(body, fallback) {
    if (!body) {
        return fallback;
    }

    if (typeof body === "string") {
        return body;
    }

    return body.message || fallback;
}

async function readResponse(response) {
    const text = await response.text();

    if (!text) {
        return null;
    }

    try {
        return JSON.parse(text);
    } catch {
        return text;
    }
}

function showMessage(id, text, type = "error") {
    const box = $(id);

    box.textContent = text;
    box.className = `message ${type}`;
}

function clearMessage(id) {
    const box = $(id);

    box.textContent = "";
    box.className = "message";
}

function clearAllMessages() {
    document.querySelectorAll(".message").forEach(element => {
        element.textContent = "";
        element.className = "message";
    });
}

function validateLogin(login) {
    return LOGIN_PATTERN.test(login)
        ? null
        : "Логин должен содержать от 3 до 50 латинских букв";
}

function validatePassword(password) {
    if (password.length < 8 || password.length > 72) {
        return "Пароль должен содержать от 8 до 72 символов";
    }

    if (/\s/.test(password)) {
        return "Пароль не должен содержать пробелы";
    }

    if (!/[A-Z]/.test(password)) {
        return "Пароль должен содержать заглавную букву";
    }

    if (!/[0-9]/.test(password)) {
        return "Пароль должен содержать цифру";
    }

    return null;
}

async function refreshAccessToken() {
    if (refreshInProgress) {
        return refreshInProgress;
    }

    refreshInProgress = (async () => {
        await ensureCsrfToken();

        const response = await fetch("/api/auth/refresh", {
            method: "POST",
            credentials: "include",
            headers: {
                "X-XSRF-TOKEN": decodeURIComponent(
                    cookieValue("XSRF-TOKEN") || ""
                )
            }
        });

        const body = await readResponse(response);

        if (!response.ok || !body?.accessToken) {
            throw new Error(messageFrom(body, "Сессия истекла. Войдите снова"));
        }

        accessToken = body.accessToken;

        return accessToken;
    })();

    try {
        return await refreshInProgress;
    } finally {
        refreshInProgress = null;
    }
}

async function apiFetch(url, options = {}, retry = true) {
    const headers = new Headers(options.headers || {});

    if (options.body && !headers.has("Content-Type")) {
        headers.set("Content-Type", "application/json");
    }

    if (accessToken) {
        headers.set("Authorization", `Bearer ${accessToken}`);
    }

    const method = (options.method || "GET").toUpperCase();

    if (!["GET", "HEAD", "OPTIONS"].includes(method)) {
        await ensureCsrfToken();

        headers.set(
            "X-XSRF-TOKEN",
            decodeURIComponent(cookieValue("XSRF-TOKEN") || "")
        );
    }

    const response = await fetch(url, {
        ...options,
        headers,
        credentials: "include"
    });

    if (response.status === 401 && retry && url !== "/api/auth/refresh") {
        try {
            await refreshAccessToken();

            return apiFetch(url, options, false);
        } catch {
            await endSession(false);

            throw new Error("Сессия истекла. Войдите снова");
        }
    }

    return response;
}

function setView(viewId) {
    document.querySelectorAll(".view").forEach(view => {
        view.classList.toggle("active", view.id === viewId);
    });

    document.querySelectorAll(".nav-btn").forEach(button => {
        button.classList.remove("active");
    });

    const navByView = {
        loginView: "navLogin",
        registerView: "navRegister",
        profileView: "navProfile",
        adminView: "navAdmin"
    };

    if (navByView[viewId]) {
        $(navByView[viewId]).classList.add("active");
    }

    clearAllMessages();
}

function setAuthenticatedUi(user) {
    currentUser = user;

    $("navLogin").classList.add("hidden");
    $("navRegister").classList.add("hidden");
    $("navProfile").classList.remove("hidden");
    $("navLogout").classList.remove("hidden");

    $("navAdmin").classList.toggle(
        "hidden",
        user.role !== "ADMIN"
    );
}

function setGuestUi() {
    currentUser = null;

    $("navLogin").classList.remove("hidden");
    $("navRegister").classList.remove("hidden");
    $("navProfile").classList.add("hidden");
    $("navAdmin").classList.add("hidden");
    $("navLogout").classList.add("hidden");
}

function escapeHtml(value) {
    const element = document.createElement("span");

    element.textContent = value ?? "";

    return element.innerHTML;
}

async function loadProfile() {
    const response = await apiFetch("/api/users/me");
    const user = await readResponse(response);

    if (!response.ok) {
        throw new Error(messageFrom(user, "Не удалось загрузить профиль"));
    }

    setAuthenticatedUi(user);

    // Здесь намеренно выводятся только ID, логин и роль.
    $("profileInfo").innerHTML = `
        <p><strong>ID:</strong> ${escapeHtml(user.id)}</p>
        <p><strong>Логин:</strong> ${escapeHtml(user.login)}</p>
        <p><strong>Роль:</strong> ${escapeHtml(user.role)}</p>
    `;

    return user;
}

async function login(event) {
    event.preventDefault();

    clearMessage("loginMessage");

    const loginValue = $("loginLogin").value.trim();
    const password = $("loginPassword").value;

    const loginError = validateLogin(loginValue);

    if (loginError) {
        return showMessage("loginMessage", loginError);
    }

    if (!password) {
        return showMessage("loginMessage", "Введите пароль");
    }

    try {
        const response = await apiFetch(
            "/api/auth/login",
            {
                method: "POST",
                body: JSON.stringify({
                    login: loginValue,
                    password
                })
            },
            false
        );

        const body = await readResponse(response);

        if (!response.ok) {
            throw new Error(messageFrom(body, "Не удалось выполнить вход"));
        }

        accessToken = body.accessToken;

        await loadProfile();

        $("loginForm").reset();

        setView("profileView");

        showMessage(
            "passwordMessage",
            "Вход выполнен успешно",
            "success"
        );
    } catch (error) {
        showMessage("loginMessage", error.message);
    }
}

async function register(event) {
    event.preventDefault();

    clearMessage("registerMessage");

    const login = $("registerLogin").value.trim();
    const password = $("registerPassword").value;
    const confirmPassword = $("registerConfirmPassword").value;

    const loginError = validateLogin(login);
    const passwordError = validatePassword(password);

    if (loginError) {
        return showMessage("registerMessage", loginError);
    }

    if (passwordError) {
        return showMessage("registerMessage", passwordError);
    }

    if (password !== confirmPassword) {
        return showMessage("registerMessage", "Пароли не совпадают");
    }

    try {
        const response = await apiFetch(
            "/api/auth/register",
            {
                method: "POST",
                body: JSON.stringify({
                    login,
                    password,
                    confirmPassword
                })
            },
            false
        );

        const body = await readResponse(response);

        if (!response.ok) {
            throw new Error(messageFrom(body, "Не удалось зарегистрироваться"));
        }

        $("registerForm").reset();

        setView("loginView");

        $("loginLogin").value = login;

        showMessage(
            "loginMessage",
            "Регистрация завершена. Теперь войдите в систему.",
            "success"
        );
    } catch (error) {
        showMessage("registerMessage", error.message);
    }
}

async function changePassword(event) {
    event.preventDefault();

    clearMessage("passwordMessage");

    const currentPassword = $("currentPassword").value;
    const newPassword = $("newPassword").value;
    const confirmPassword = $("confirmPassword").value;

    const error = validatePassword(newPassword);

    if (error) {
        return showMessage("passwordMessage", error);
    }

    if (newPassword !== confirmPassword) {
        return showMessage("passwordMessage", "Пароли не совпадают");
    }

    try {
        const response = await apiFetch("/api/users/me/password", {
            method: "PATCH",
            body: JSON.stringify({
                currentPassword,
                newPassword,
                confirmPassword
            })
        });

        const body = await readResponse(response);

        if (!response.ok) {
            throw new Error(messageFrom(body, "Не удалось сменить пароль"));
        }

        $("passwordForm").reset();

        await endSession(true);

        showMessage(
            "loginMessage",
            "Пароль изменён. Войдите с новым паролем.",
            "success"
        );
    } catch (error) {
        showMessage("passwordMessage", error.message);
    }
}

async function deleteAccount(event) {
    event.preventDefault();

    clearMessage("deleteMessage");

    const currentPassword = $("deleteCurrentPassword").value;

    if (!currentPassword) {
        return showMessage("deleteMessage", "Введите текущий пароль");
    }

    if (!window.confirm("Удалить учётную запись без возможности восстановления?")) {
        return;
    }

    try {
        const response = await apiFetch("/api/users/me", {
            method: "DELETE",
            body: JSON.stringify({
                currentPassword
            })
        });

        const body = await readResponse(response);

        if (!response.ok) {
            throw new Error(
                messageFrom(body, "Не удалось удалить учётную запись")
            );
        }

        $("deleteAccountForm").reset();

        await endSession(true);

        showMessage(
            "loginMessage",
            "Учётная запись удалена.",
            "success"
        );
    } catch (error) {
        showMessage("deleteMessage", error.message);
    }
}

async function loadUsers() {
    clearMessage("adminMessage");

    try {
        const response = await apiFetch("/api/admin/users");
        const users = await readResponse(response);

        if (!response.ok) {
            throw new Error(
                messageFrom(users, "Не удалось загрузить список пользователей")
            );
        }

        const tbody = $("usersTableBody");

        tbody.innerHTML = users.map(user => {
            const actions = user.role === "USER"
                ? `
                    <button class="action-btn promote"
                            data-action="promote"
                            data-id="${user.id}"
                            data-login="${escapeHtml(user.login)}">
                        Повысить
                    </button>

                    <button class="action-btn delete"
                            data-action="delete"
                            data-id="${user.id}"
                            data-login="${escapeHtml(user.login)}">
                        Удалить
                    </button>
                `
                : "—";

            // В таблице намеренно нет столбцов с датами.
            return `
                <tr>
                    <td>${escapeHtml(user.id)}</td>
                    <td>${escapeHtml(user.login)}</td>
                    <td>
                        <span class="role role-${escapeHtml(user.role)}">
                            ${escapeHtml(user.role)}
                        </span>
                    </td>
                    <td class="actions">${actions}</td>
                </tr>
            `;
        }).join("") || `
            <tr>
                <td colspan="4" class="empty">
                    Пользователи отсутствуют
                </td>
            </tr>
        `;
    } catch (error) {
        showMessage("adminMessage", error.message);
    }
}

async function adminAction(event) {
    const button = event.target.closest("button[data-action]");

    if (!button) {
        return;
    }

    const { action, id, login } = button.dataset;

    const text = action === "promote"
        ? `Повысить пользователя ${login} до ADMIN?`
        : `Удалить пользователя ${login}?`;

    if (!window.confirm(text)) {
        return;
    }

    button.disabled = true;

    try {
        const response = await apiFetch(
            action === "promote"
                ? `/api/admin/users/${id}/promote`
                : `/api/admin/users/${id}`,
            {
                method: action === "promote" ? "POST" : "DELETE"
            }
        );

        const body = await readResponse(response);

        if (!response.ok) {
            throw new Error(messageFrom(body, "Операция не выполнена"));
        }

        await loadUsers();

        showMessage(
            "adminMessage",
            action === "promote"
                ? "Роль пользователя повышена до ADMIN"
                : "Пользователь удалён",
            "success"
        );
    } catch (error) {
        showMessage("adminMessage", error.message);
    } finally {
        button.disabled = false;
    }
}

async function endSession(callLogout) {
    try {
        if (callLogout) {
            await apiFetch(
                "/api/auth/logout",
                { method: "POST" },
                false
            );
        }
    } catch {
        // Даже если запрос logout не выполнился,
        // локальный access token всё равно удаляется.
    }

    accessToken = null;

    setGuestUi();
    setView("loginView");
}

async function openProfile() {
    try {
        await loadProfile();
        setView("profileView");
    } catch (error) {
        showMessage("loginMessage", error.message);
    }
}

async function openAdmin() {
    setView("adminView");
    await loadUsers();
}

function bindEvents() {
    $("navLogin").addEventListener("click", () => setView("loginView"));
    $("navRegister").addEventListener("click", () => setView("registerView"));
    $("navProfile").addEventListener("click", openProfile);
    $("navAdmin").addEventListener("click", openAdmin);
    $("navLogout").addEventListener("click", () => endSession(true));

    $("loginForm").addEventListener("submit", login);
    $("registerForm").addEventListener("submit", register);
    $("passwordForm").addEventListener("submit", changePassword);
    $("deleteAccountForm").addEventListener("submit", deleteAccount);

    $("refreshUsersButton").addEventListener("click", loadUsers);
    $("usersTableBody").addEventListener("click", adminAction);
}

window.addEventListener("DOMContentLoaded", async () => {
    bindEvents();
    setGuestUi();

    try {
        await ensureCsrfToken();
        await refreshAccessToken();
        await loadProfile();
        setView("profileView");
    } catch {
        setView("loginView");
    }
});