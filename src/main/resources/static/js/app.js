const API_BASE_URL = "";

const SECTION_ROLES = {
    "public-section": null,
    "auth-section": null,
    "client-section": ["CLIENT"],
    "admin-section": ["ADMIN"],
    "courier-section": ["COURIER"],
    "warehouse-section": ["MANAGER"],
};

function showGlobalAlert(message, type = "info") {
    const alertEl = document.getElementById("global-alert");
    if (!alertEl) return;

    alertEl.className = `alert alert-${type}`;
    alertEl.textContent = message;
    alertEl.classList.remove("d-none");

    setTimeout(() => {
        alertEl.classList.add("d-none");
    }, 5000);
}

function decodeJwtPayload(token) {
    if (!token) return null;
    const parts = token.split(".");
    if (parts.length < 2) return null;
    try {
        const base64 = parts[1].replace(/-/g, "+").replace(/_/g, "/");
        const json = atob(base64);
        return JSON.parse(json);
    } catch {
        return null;
    }
}

function getRolesFromToken() {
    const access = getAccessToken();
    const payload = decodeJwtPayload(access);
    if (!payload) return [];

    if (Array.isArray(payload.roles)) return payload.roles;
    if (Array.isArray(payload.authorities)) return payload.authorities;
    if (payload.role) return [payload.role];

    return [];
}

function hasAccessToSection(sectionId) {
    const required = SECTION_ROLES[sectionId];
    if (!required || required.length === 0) return true;
    const roles = getRolesFromToken();
    return roles.some((r) => required.includes(r));
}

function setTokens(tokenDto) {
    if (!tokenDto) return;
    localStorage.setItem("accessToken", tokenDto.accessToken || "");
    localStorage.setItem("refreshToken", tokenDto.refreshToken || "");
    updateAuthUi();
}

function clearTokens() {
    localStorage.removeItem("accessToken");
    localStorage.removeItem("refreshToken");
    updateAuthUi();
}

function getAccessToken() {
    return localStorage.getItem("accessToken") || "";
}

function getRefreshToken() {
    return localStorage.getItem("refreshToken") || "";
}

function updateAuthUi() {
    const access = getAccessToken();
    const refresh = getRefreshToken();

    const badge = document.getElementById("auth-status-badge");
    const accessPre = document.getElementById("access-token-display");
    const refreshPre = document.getElementById("refresh-token-display");

    if (badge) {
        if (access) {
            badge.textContent = "Authenticated";
            badge.classList.remove("text-muted");
            badge.classList.add("text-light");
        } else {
            badge.textContent = "Not authenticated";
            badge.classList.remove("text-light");
            badge.classList.add("text-muted");
        }
    }

    if (accessPre) {
        accessPre.textContent = access || "Not set";
    }
    if (refreshPre) {
        refreshPre.textContent = refresh || "Not set";
    }

    updateRoleVisibility();
}

async function apiRequest(path, { method = "GET", body = undefined, auth = false } = {}) {
    const headers = {
        "Content-Type": "application/json",
    };

    if (auth) {
        const token = getAccessToken();
        if (!token) {
            throw new Error("You must login first.");
        }
        headers.Authorization = `Bearer ${token}`;
    }

    const response = await fetch(API_BASE_URL + path, {
        method,
        headers,
        body: body !== undefined ? JSON.stringify(body) : undefined,
    });

    const text = await response.text();
    let data;
    if (text) {
        try {
            data = JSON.parse(text);
        } catch {
            data = text;
        }
    }

    if (!response.ok) {
        let message = "";

        if (data) {
            if (typeof data === "string") {
                message = data;
            } else if (data.errorMessage) {
                message = data.errorMessage;
            } else if (data.message) {
                message = data.message;
            } else if (data.error) {
                message = data.error;
            } else if (Array.isArray(data.fieldErrors) && data.fieldErrors.length > 0) {
                message = data.fieldErrors
                    .map((fe) => `${fe.field}: ${fe.message}`)
                    .join(", ");
            } else if (Array.isArray(data.errors)) {
                message = data.errors.join(", ");
            } else if (data.errors && typeof data.errors === "object") {
                message = Object.values(data.errors)
                    .flat()
                    .join(", ");
            } else if (data.errorCode && !Number.isNaN(Number(data.errorCode))) {
                message = `Xatolik kodi: ${data.errorCode}`;
            }
        }

        if (!message) {
            if (response.status === 404) {
                message =
                    "Bunday id li foydalanuvchi bazada mavjud emas yoki ro'yhatdan o'tmagan.";
            } else if (response.status === 400) {
                message = "So'rov noto'g'ri yuborildi. Ma'lumotlarni tekshiring.";
            } else if (response.status === 401) {
                message = "Avtorizatsiya qilinmagan. Iltimos, qayta tizimga kiring.";
            } else if (response.status === 403) {
                message = "Sizda bu amal uchun ruxsat yo'q.";
            } else if (response.status >= 500) {
                message = "Serverda kutilmagan xatolik yuz berdi. Keyinroq urinib ko'ring.";
            } else {
                message = `Xatolik: ${response.status} ${response.statusText || ""}`.trim();
            }
        }

        throw new Error(message);
    }

    return data;
}

function switchSection(targetId) {
    if (!hasAccessToSection(targetId)) {
        const required = SECTION_ROLES[targetId];
        const rolesText = required ? required.join(", ") : "";
        showGlobalAlert(`Bu bo'lim faqat ${rolesText} roli uchun ruxsat etilgan.`, "danger");
        return;
    }

    document.querySelectorAll(".app-section").forEach((s) => {
        if (s.id === targetId) {
            s.classList.remove("d-none");
        } else {
            s.classList.add("d-none");
        }
    });

    document.querySelectorAll(".navbar-nav .nav-link").forEach((link) => {
        if (link.dataset.section === targetId) {
            link.classList.add("active");
        } else {
            link.classList.remove("active");
        }
    });
}

function updateRoleVisibility() {
    document.querySelectorAll(".navbar-nav .nav-link").forEach((link) => {
        const section = link.dataset.section;
        const li = link.closest("li");

        if (!section || !SECTION_ROLES[section]) {
            if (li) li.style.display = "";
            link.classList.remove("disabled", "text-muted");
            return;
        }

        if (hasAccessToSection(section)) {
            if (li) li.style.display = "";
            link.classList.remove("disabled", "text-muted");
        } else {
            if (li) li.style.display = "none";
        }
    });

    const currentVisible = Array.from(document.querySelectorAll(".app-section")).find(
        (s) => !s.classList.contains("d-none")
    );
    if (currentVisible && !hasAccessToSection(currentVisible.id)) {
        switchSection("public-section");
    }
}

function renderTrackingResult(data) {
    const emptyEl = document.getElementById("tracking-result-empty");
    const resultEl = document.getElementById("tracking-result");
    const numberEl = document.getElementById("track-number-value");
    const statusEl = document.getElementById("track-status-value");
    const locationEl = document.getElementById("track-location-value");
    const historyUl = document.getElementById("track-history-list");

    if (!data) {
        if (emptyEl) emptyEl.classList.remove("d-none");
        if (resultEl) resultEl.classList.add("d-none");
        return;
    }

    if (emptyEl) emptyEl.classList.add("d-none");
    if (resultEl) resultEl.classList.remove("d-none");

    if (numberEl) numberEl.textContent = data.trackingNumber || "";
    if (statusEl) statusEl.textContent = data.status || "";
    if (locationEl) locationEl.textContent = data.currentLocation || "";

    if (historyUl) {
        historyUl.innerHTML = "";
        const histories = data.histories || [];
        if (histories.length === 0) {
            const li = document.createElement("li");
            li.textContent = "No history yet.";
            historyUl.appendChild(li);
        } else {
            histories
                .slice()
                .sort((a, b) => new Date(a.createdAt) - new Date(b.createdAt))
                .forEach((h) => {
                    const li = document.createElement("li");
                    li.className = "timeline-item";

                    const badge = document.createElement("div");
                    badge.className = "timeline-badge";

                    const content = document.createElement("div");
                    content.className = "timeline-content";

                    const title = document.createElement("div");
                    title.innerHTML = `<span class="badge bg-secondary badge-status">${h.status}</span>`;

                    const desc = document.createElement("div");
                    desc.textContent = h.description || "";

                    const meta = document.createElement("small");
                    const dateStr = h.createdAt ? new Date(h.createdAt).toLocaleString() : "";
                    meta.className = "text-muted";
                    meta.textContent = `${dateStr} • ${h.location || ""}`;

                    content.appendChild(title);
                    content.appendChild(desc);
                    content.appendChild(meta);

                    li.appendChild(badge);
                    li.appendChild(content);

                    historyUl.appendChild(li);
                });
        }
    }
}

function renderShipments(pageable) {
    const tbody = document.getElementById("shipments-table-body");
    const info = document.getElementById("shipments-pagination-info");
    if (!tbody || !pageable) return;

    tbody.innerHTML = "";
    const list = pageable.objects || [];
    list.forEach((s) => {
        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td>${s.id ?? ""}</td>
            <td class="small">${s.trackingNumber ?? ""}</td>
            <td><span class="badge bg-secondary badge-status">${s.status ?? ""}</span></td>
            <td>${s.price ?? ""}</td>
            <td>${s.paid ? "Yes" : "No"}</td>
            <td>
                ${
                    s.id
                        ? `<button class="btn btn-outline-success btn-sm" data-pay-id="${s.id}">Pay</button>`
                        : ""
                }
            </td>
        `;
        tbody.appendChild(tr);
    });

    tbody.querySelectorAll("[data-pay-id]").forEach((btn) => {
        btn.addEventListener("click", () => {
            const id = btn.getAttribute("data-pay-id");
            document.getElementById("pay-shipment-id").value = id;
            switchSection("client-section");
        });
    });

    if (info) {
        info.textContent = `Page ${pageable.page + 1} • Size ${pageable.size} • Total ${pageable.totalElements}`;
    }
}

function renderAdminStats(stats) {
    const ul = document.getElementById("admin-stats-list");
    if (!ul) return;
    ul.innerHTML = "";
    if (!stats) {
        ul.innerHTML = "<li class='text-muted'>No data</li>";
        return;
    }
    ul.innerHTML = `
        <li><strong>Total shipments:</strong> ${stats.shipmentsCount ?? 0}</li>
        <li><strong>Total price:</strong> ${stats.price ?? 0}</li>
        <li><strong>Count by status:</strong> ${stats.countByStatus ?? 0}</li>
    `;
}

function renderCourierPerformance(list) {
    const tbody = document.getElementById("courier-performance-body");
    if (!tbody) return;
    tbody.innerHTML = "";
    (list || []).forEach((p) => {
        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td>${p.courier ?? ""}</td>
            <td>${p.deliveredCount ?? 0}</td>
        `;
        tbody.appendChild(tr);
    });
}

function renderCourierTasks(tasks) {
    const tbody = document.getElementById("courier-tasks-body");
    if (!tbody) return;
    tbody.innerHTML = "";
    (tasks || []).forEach((t) => {
        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td>${t.id ?? ""}</td>
            <td class="small">${t.trackingNumber ?? ""}</td>
            <td><span class="badge bg-secondary badge-status">${t.status ?? ""}</span></td>
            <td>${t.recipientAddress ?? ""}</td>
            <td>
                ${
                    t.id
                        ? `<button class="btn btn-outline-primary btn-sm" data-update-status-id="${t.id}">Next status</button>`
                        : ""
                }
            </td>
        `;
        tbody.appendChild(tr);
    });

    tbody.querySelectorAll("[data-update-status-id]").forEach((btn) => {
        btn.addEventListener("click", async () => {
            const id = btn.getAttribute("data-update-status-id");
            try {
                await apiRequest(`/api/courier/shipment/${id}/status`, {
                    method: "PUT",
                    auth: true,
                });
                showGlobalAlert("Shipment status updated.", "success");
                loadCourierTasks();
            } catch (e) {
                showGlobalAlert(e.message, "danger");
            }
        });
    });
}

async function loadMyShipments() {
    try {
        const data = await apiRequest("/api/shipments/my?page=0&size=20", { auth: true });
        renderShipments(data);
    } catch (e) {
        showGlobalAlert(e.message, "danger");
    }
}

async function loadAdminStats() {
    try {
        const stats = await apiRequest("/api/admin/stats", { auth: true });
        renderAdminStats(stats);
    } catch (e) {
        showGlobalAlert(e.message, "danger");
    }
}

async function loadCourierPerformance() {
    try {
        const list = await apiRequest("/api/admin/couriers/performance", { auth: true });
        renderCourierPerformance(list);
    } catch (e) {
        showGlobalAlert(e.message, "danger");
    }
}

async function loadCourierTasks() {
    try {
        const tasks = await apiRequest("/api/courier/tasks", { auth: true });
        renderCourierTasks(tasks);
    } catch (e) {
        showGlobalAlert(e.message, "danger");
    }
}

document.addEventListener("DOMContentLoaded", () => {
    updateAuthUi();

    document.querySelectorAll(".navbar-nav .nav-link").forEach((link) => {
        link.addEventListener("click", (e) => {
            e.preventDefault();
            const section = link.dataset.section;
            if (section) {
                switchSection(section);
                if (section === "client-section") {
                    loadMyShipments();
                } else if (section === "admin-section") {
                    loadAdminStats();
                    loadCourierPerformance();
                } else if (section === "courier-section") {
                    loadCourierTasks();
                }
            }
        });
    });

    const trackForm = document.getElementById("track-form");
    if (trackForm) {
        trackForm.addEventListener("submit", async (e) => {
            e.preventDefault();
            const input = document.getElementById("tracking-number");
            const trackingNumber = input.value.trim();
            if (!trackingNumber) return;

            try {
                const data = await apiRequest(
                    `/api/public/track/${encodeURIComponent(trackingNumber)}?trackingNumber=${encodeURIComponent(
                        trackingNumber
                    )}`
                );
                renderTrackingResult(data);
            } catch (err) {
                showGlobalAlert(err.message, "danger");
            }
        });
    }

    const loginForm = document.getElementById("login-form");
    if (loginForm) {
        loginForm.addEventListener("submit", async (e) => {
            e.preventDefault();
            const username = document.getElementById("login-username").value.trim();
            const password = document.getElementById("login-password").value.trim();
            try {
                const dto = await apiRequest("/api/auth/login", {
                    method: "POST",
                    body: { username, password },
                });
                setTokens(dto);
                showGlobalAlert("Logged in successfully.", "success");
            } catch (err) {
                showGlobalAlert(err.message, "danger");
            }
        });
    }

    const registerForm = document.getElementById("register-form");
    if (registerForm) {
        registerForm.addEventListener("submit", async (e) => {
            e.preventDefault();
            const username = document.getElementById("register-username").value.trim();
            const email = document.getElementById("register-email").value.trim();
            const fullName = document.getElementById("register-fullname").value.trim();
            const password = document.getElementById("register-password").value.trim();
            try {
                const dto = await apiRequest("/api/auth/register", {
                    method: "POST",
                    body: { username, password, email, fullName },
                });
                setTokens(dto);
                showGlobalAlert("Registered and logged in.", "success");
            } catch (err) {
                showGlobalAlert(err.message, "danger");
            }
        });
    }

    const verifyBtn = document.getElementById("verify-token-btn");
    if (verifyBtn) {
        verifyBtn.addEventListener("click", async () => {
            const refreshToken = getRefreshToken();
            if (!refreshToken) {
                showGlobalAlert("No refresh token to verify.", "warning");
                return;
            }
            try {
                const dto = await apiRequest(
                    `/api/auth/verify?refreshToken=${encodeURIComponent(refreshToken)}`
                );
                setTokens(dto);
                showGlobalAlert("Refresh token verified. Tokens updated.", "success");
            } catch (e) {
                showGlobalAlert(e.message, "danger");
            }
        });
    }

    const logoutBtn = document.getElementById("logout-btn");
    if (logoutBtn) {
        logoutBtn.addEventListener("click", () => {
            clearTokens();
            showGlobalAlert("Logged out.", "info");
        });
    }

    const createShipmentForm = document.getElementById("create-shipment-form");
    if (createShipmentForm) {
        createShipmentForm.addEventListener("submit", async (e) => {
            e.preventDefault();
            const recipientAddress = document.getElementById("recipient-address").value.trim();
            const recipientPhone = document.getElementById("recipient-phone").value.trim();
            const weight = parseFloat(document.getElementById("shipment-weight").value);
            const tariffId = parseInt(document.getElementById("tariff-id").value, 10);

            try {
                await apiRequest("/api/shipments", {
                    method: "POST",
                    body: { recipientAddress, recipientPhone, weight, tariffId },
                    auth: true,
                });
                showGlobalAlert("Shipment created.", "success");
                loadMyShipments();
                createShipmentForm.reset();
            } catch (err) {
                showGlobalAlert(err.message, "danger");
            }
        });
    }

    const refreshShipmentsBtn = document.getElementById("refresh-shipments-btn");
    if (refreshShipmentsBtn) {
        refreshShipmentsBtn.addEventListener("click", loadMyShipments);
    }

    const payForm = document.getElementById("pay-form");
    if (payForm) {
        payForm.addEventListener("submit", async (e) => {
            e.preventDefault();
            const id = document.getElementById("pay-shipment-id").value;
            const type = document.getElementById("pay-type").value;
            try {
                const resp = await apiRequest(
                    `/api/shipments/${encodeURIComponent(id)}/pay?type=${encodeURIComponent(type)}`,
                    {
                        method: "POST",
                        auth: true,
                    }
                );
                const msg = typeof resp === "string" ? resp : "Payment successful.";
                showGlobalAlert(msg, "success");
                loadMyShipments();
            } catch (err) {
                showGlobalAlert(err.message, "danger");
            }
        });
    }

    const reloadStatsBtn = document.getElementById("reload-stats-btn");
    if (reloadStatsBtn) {
        reloadStatsBtn.addEventListener("click", loadAdminStats);
    }

    const reloadPerfBtn = document.getElementById("reload-performance-btn");
    if (reloadPerfBtn) {
        reloadPerfBtn.addEventListener("click", loadCourierPerformance);
    }

    const reloadTasksBtn = document.getElementById("reload-tasks-btn");
    if (reloadTasksBtn) {
        reloadTasksBtn.addEventListener("click", loadCourierTasks);
    }

    const receiveForm = document.getElementById("warehouse-receive-form");
    if (receiveForm) {
        receiveForm.addEventListener("submit", async (e) => {
            e.preventDefault();
            const trackingNumber = document
                .getElementById("receive-tracking-number")
                .value.trim();
            const warehouseId = parseInt(
                document.getElementById("receive-warehouse-id").value,
                10
            );
            try {
                await apiRequest("/api/warehouse/receive", {
                    method: "POST",
                    body: { trackingNumber, warehouseId },
                    auth: true,
                });
                showGlobalAlert("Shipment received at warehouse.", "success");
                receiveForm.reset();
            } catch (err) {
                showGlobalAlert(err.message, "danger");
            }
        });
    }

    const dispatchForm = document.getElementById("warehouse-dispatch-form");
    if (dispatchForm) {
        dispatchForm.addEventListener("submit", async (e) => {
            e.preventDefault();
            const shipmentId = parseInt(
                document.getElementById("dispatch-shipment-id").value,
                10
            );
            const courierId = parseInt(
                document.getElementById("dispatch-courier-id").value,
                10
            );
            try {
                await apiRequest("/api/warehouse/dispatch", {
                    method: "POST",
                    body: { shipmentId, courierId },
                    auth: true,
                });
                showGlobalAlert("Shipment dispatched to courier.", "success");
                dispatchForm.reset();
            } catch (err) {
                showGlobalAlert(err.message, "danger");
            }
        });
    }

    switchSection("public-section");
});

