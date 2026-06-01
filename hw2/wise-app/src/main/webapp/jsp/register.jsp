<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <c:import url="include/head.jsp"/>
    <title>WISE+ — Register</title>
    <link rel="stylesheet" href="<c:url value='/css/auth.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/forms.css'/>">
</head>
<body>

<div class="wise-auth">

    <aside class="wise-auth-show wise-auth-logo-mobile--hidden">
        <header class="wise-auth-show-head">
            <a href="<c:url value='/'/>" class="wise-clean-link">
                <div class="wordmark">
                    <span>WISE</span>
                    <span class="wordmark-plus">+</span>
                </div>
            </a>
        </header>

        <div class="wise-auth-show-body">
            <h1 class="wise-auth-headline">
                A library <em>worth</em> keeping.
            </h1>
        </div>

        <footer class="wise-auth-show-foot">
            <div class="wise-auth-stats">
                <div>
                    <div class="wise-auth-stat-num"><c:out value="${kpi.total_movies}"/></div>
                    <div class="wise-auth-stat-lbl">Titles</div>
                </div>
                <div>
                    <div class="wise-auth-stat-num"><c:out value="${kpi.total_editors}"/></div>
                    <div class="wise-auth-stat-lbl">Editors</div>
                </div>
            </div>
        </footer>
    </aside>

    <div class="wise-auth-form-col">
        <header class="wise-auth-form-head">
            <span>Need help? <a href="mailto:support@wise.com?subject=Contact%20Support">Contact support</a></span>
            <a href="<c:url value='/'/>" class="wise-clean-link">
                <div class="wordmark wise-auth-logo-mobile--visible">
                    <span>WISE</span>
                    <span class="wordmark-plus">+</span>
                </div>
            </a>
        </header>

        <div class="wise-auth-form-wrap">

            <div class="wise-auth-form-eyebrow">
                <span class="wise-mono">WISE+</span>
                <span class="wise-auth-form-eyebrow-rule"></span>
            </div>
            <h2 class="wise-auth-form-title">Register.</h2>
            <p class="wise-auth-form-deck">
                Two thousand titles, hand-curated and waiting for you.
            </p>

            <c:if test="${not empty message}">
                <p class="wise-strength-label wise-auth-error-text" role="alert">
                    <c:out value="${message.message}"/>
                </p>
            </c:if>

            <form class="wise-form" action="<c:url value='/register'/>" method="post"
                  id="register-form">

                <div class="wise-field-row">
                    <div class="wise-field">
                        <label class="wise-field-label" for="firstName">
                            <span>First name</span>
                            <span class="wise-field-optional">Optional</span>
                        </label>
                        <input class="wise-input" type="text" id="firstName" name="firstName"
                               placeholder="Jane" autocomplete="given-name"/>
                    </div>
                    <div class="wise-field">
                        <label class="wise-field-label" for="lastName">
                            <span>Last name</span>
                            <span class="wise-field-optional">Optional</span>
                        </label>
                        <input class="wise-input" type="text" id="lastName" name="lastName"
                               placeholder="Doe" autocomplete="family-name"/>
                    </div>
                </div>

                <div class="wise-field">
                    <label class="wise-field-label" for="email">
                        <span>Email</span>
                    </label>
                    <input class="wise-input" type="email" id="email" name="email"
                           placeholder="me@mail.com"
                           required autocomplete="email"/>
                </div>

                <div class="wise-field">
                    <label class="wise-field-label" for="password">
                        <span>Password</span>
                    </label>
                    <div class="wise-input-wrap">
                        <input class="wise-input wise-input--has-icon"
                               type="password" id="password" name="password"
                               placeholder="••••••••"
                               required autocomplete="new-password"
                               oninput="updateStrength(this.value)"/>
                        <button type="button" class="wise-input-icon"
                                onclick="togglePassword('password', 'pw-icon')"
                                aria-label="Toggle password visibility">
                            <svg id="pw-icon" width="14" height="14" viewBox="0 0 24 24"
                                 fill="none" stroke="currentColor" stroke-width="1.6">
                                <path d="M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12z"/>
                                <circle cx="12" cy="12" r="3"/>
                            </svg>
                        </button>
                    </div>
                    <div class="wise-strength" aria-hidden="true">
                        <div class="wise-strength-bar" id="bar-1"></div>
                        <div class="wise-strength-bar" id="bar-2"></div>
                        <div class="wise-strength-bar" id="bar-3"></div>
                        <div class="wise-strength-bar" id="bar-4"></div>
                    </div>
                </div>

                <%-- Confirm --%>
                <div class="wise-field">
                    <label class="wise-field-label" for="confirmPassword">
                        <span>Confirm password</span>
                    </label>
                    <div class="wise-input-wrap">
                        <input class="wise-input wise-input--has-icon"
                               type="password" id="confirmPassword" name="confirmPassword"
                               placeholder="••••••••"
                               required autocomplete="new-password"
                               oninput="checkMatch()"/>
                        <button type="button" class="wise-input-icon"
                                onclick="togglePassword('confirmPassword', 'pw-icon-2')"
                                aria-label="Toggle password visibility">
                            <svg id="pw-icon-2" width="14" height="14" viewBox="0 0 24 24"
                                 fill="none" stroke="currentColor" stroke-width="1.6">
                                <path d="M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12z"/>
                                <circle cx="12" cy="12" r="3"/>
                            </svg>
                        </button>
                    </div>
                    <span class="wise-strength-label" id="match-label" style="display:none;"></span>
                </div>

                <button type="submit" class="wise-auth-submit" id="submit-btn">
                    <%--                    Todo: Usare button component già stilato altrove--%>
                    Create account
                    <i class="fa-solid fa-arrow-right"></i>
                </button>

            </form>

            <div class="wise-auth-foot-help">
                Already have an account?
                <a href="<c:url value='/login'/>">Sign in instead →</a>
            </div>
        </div>
    </div>
</div>

<c:import url="include/foot.jsp"/>

<script>

    function passwordStrength(p) {
        let score = 0;
        if (p.length >= 8) score++;
        if (/[A-Z]/.test(p) && /[a-z]/.test(p)) score++;
        if (/[0-9]/.test(p)) score++;
        if (/[^A-Za-z0-9]/.test(p)) score++;
        return score;
    }

    function updateStrength(value) {
        const score = value.length ? passwordStrength(value) : 0;

        for (let i = 1; i <= 4; i++) {
            const bar = document.getElementById('bar-' + i);
            bar.className = 'wise-strength-bar' + (score >= i ? ' is-on-' + score : '');
        }

        checkMatch();
    }

    function checkMatch() {
        const pw = document.getElementById('password').value;
        const cpw = document.getElementById('confirmPassword').value;
        const lbl = document.getElementById('match-label');
        const inp = document.getElementById('confirmPassword');
        if (!cpw) {
            lbl.style.display = 'none';
            return;
        }
        const ok = pw === cpw;
        lbl.style.display = 'block';
        lbl.textContent = ok ? 'PASSWORDS MATCH' : 'PASSWORDS DO NOT MATCH';
        lbl.style.color = ok ? 'var(--success)' : 'var(--danger)';
        inp.style.borderColor = ok ? '' : 'var(--danger)';
    }

    const EYE = '<path d="M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12z"/><circle cx="12" cy="12" r="3"/>';
    const EYE_OFF = '<path d="m3 3 18 18M10.6 10.6a2 2 0 0 0 2.8 2.8M9.4 5.1A10 10 0 0 1 22 12a17 17 0 0 1-2.5 3.5M6.6 6.6A17 17 0 0 0 2 12a16 16 0 0 0 14.5 7.4"/>';

    function togglePassword(inputId, iconId) {
        const input = document.getElementById(inputId);
        const icon = document.getElementById(iconId);
        const isText = input.type === 'text';
        input.type = isText ? 'password' : 'text';
        icon.innerHTML = isText ? EYE : EYE_OFF;
    }

    document.getElementById('register-form').addEventListener('submit', function (e) {
        const pw = document.getElementById('password').value;
        const cpw = document.getElementById('confirmPassword').value;
        if (pw !== cpw) {
            e.preventDefault();
            checkMatch();
            document.getElementById('confirmPassword').focus();
        }
    });
</script>
</body>
</html>
