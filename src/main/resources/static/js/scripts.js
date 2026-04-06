// =========================
// GLOBAL FUNCTIONS
// =========================
document.addEventListener("DOMContentLoaded", function () {

    // ========= DARK MODE =========
    const darkToggle = document.getElementById("darkModeToggle");
    const body = document.body;

    function setDarkMode(isDark) {
        body.classList.toggle("dark-mode", isDark);
        localStorage.setItem("darkMode", isDark ? "true" : "false");
        if (darkToggle) darkToggle.textContent = isDark ? "☀ Light Mode" : "🌙 Dark Mode";
    }

    const savedMode = localStorage.getItem("darkMode") === "true";
    setDarkMode(savedMode);

    if (darkToggle) {
        darkToggle.addEventListener("click", function () {
            setDarkMode(!body.classList.contains("dark-mode"));
        });
    }

    // ========= NAVBAR ANIMATION =========
    const animatedTextEl = document.getElementById("animated-text");
    const navbarText = "Change Management System";

    if (animatedTextEl) {
        animatedTextEl.innerHTML = "";
        navbarText.split("").forEach((char, index) => {
            const span = document.createElement("span");
            if (char === " ") span.innerHTML = "&nbsp;";
            else {
                span.textContent = char;
                span.style.opacity = 0;
                span.style.display = "inline-block";
                span.style.transform = "translateY(15px)";
                span.style.transition = "all 0.25s ease";
                setTimeout(() => {
                    span.style.opacity = 1;
                    span.style.transform = "translateY(0)";
                }, index * 40);
            }
            animatedTextEl.appendChild(span);
        });
    }

    // ========= SIMPLE TABLE FILTERS =========
    const searchInput = document.getElementById("searchInput");
    const statusFilter = document.getElementById("statusFilter");
    const roleFilter = document.getElementById("roleFilter");
    const rows = document.querySelectorAll("tbody tr");

    function filterTable() {
        const s = searchInput?.value.toLowerCase() || "";
        const st = statusFilter?.value.toLowerCase() || "";
        const r = roleFilter?.value.toLowerCase() || "";

        rows.forEach(row => {
            if (!row.querySelector('td')) return;
            const text = row.innerText.toLowerCase();
            row.style.display = text.includes(s) &&
                                (!st || text.includes(st)) &&
                                (!r || text.includes(r)) ? "" : "none";
        });
    }

    searchInput?.addEventListener("input", filterTable);
    statusFilter?.addEventListener("change", filterTable);
    roleFilter?.addEventListener("change", filterTable);

    // ========= PASSWORD STRENGTH METER =========
    const passwordInput = document.getElementById("password");
    const strengthBar = document.getElementById("strengthBar");
    const strengthText = document.getElementById("strengthText");

    if (passwordInput && strengthBar && strengthText) {
        passwordInput.addEventListener("input", function () {
            const val = passwordInput.value;
            let strength = 0;

            if (val.length >= 8) strength++;
            if (/[A-Z]/.test(val)) strength++;
            if (/[a-z]/.test(val)) strength++;
            if (/\d/.test(val)) strength++;
            if (/[^A-Za-z0-9]/.test(val)) strength++;

            const percent = (strength / 5) * 100;
            strengthBar.style.width = percent + "%";

            if (percent < 40) {
                strengthBar.className = "progress-bar bg-danger";
                strengthText.innerText = "Weak password";
            } else if (percent < 80) {
                strengthBar.className = "progress-bar bg-warning";
                strengthText.innerText = "Medium password";
            } else {
                strengthBar.className = "progress-bar bg-success";
                strengthText.innerText = "Strong password";
            }
        });
    }

    // ========= PASSWORD TOGGLE (LOGIN) =========
    const togglePassword = document.getElementById('togglePassword');
    const loginPasswordInput = document.getElementById('password');
    if (togglePassword && loginPasswordInput) {
        togglePassword.addEventListener('click', () => {
            const type = loginPasswordInput.type === 'password' ? 'text' : 'password';
            loginPasswordInput.type = type;
            togglePassword.textContent = type === 'password' ? '👁️' : '🙈';
        });
    }

    // ========= AUTO-FOCUS LOGIN EMAIL =========
    const emailInput = document.getElementById('username');
    if (emailInput) {
        if (!emailInput.value) emailInput.focus();
        else loginPasswordInput?.focus();
    }

    // ========= ALERT FADE OUT =========
    function fadeAlert(id) {
        const el = document.getElementById(id);
        if (!el) return;
        setTimeout(() => {
            el.classList.add("fade-out");
            setTimeout(() => el.remove(), 500);
        }, 3000);
    }
    fadeAlert("successAlert");
    fadeAlert("errorAlert");

});