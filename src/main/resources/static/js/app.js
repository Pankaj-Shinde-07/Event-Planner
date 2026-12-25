(function () {
    'use strict';

    function initNavbar() {
        var path = window.location.pathname || '/';
        document.querySelectorAll('.main-nav a[data-path], .main-nav a[data-route]').forEach(function (link) {
            var route = link.getAttribute('data-path') || link.getAttribute('data-route');
            if (!route) return;
            var active = route === '/' ? path === '/' : (path === route || path.indexOf(route + '/') === 0);
            if (active) {
                link.classList.add('active', 'is-active');
                link.setAttribute('aria-current', 'page');
            }
        });

        var sidebar = document.getElementById('mainSidebar');
        var sidebarToggle = document.querySelector('[data-sidebar-toggle]');
        var sidebarClosers = document.querySelectorAll('[data-sidebar-close]');
        var sidebarBackdrop = document.querySelector('.sidebar-backdrop');

        function isMobileViewport() {
            return window.innerWidth <= 960;
        }

        function setSidebarOpen(open) {
            if (!sidebar) return;
            sidebar.classList.toggle('is-open', open);
            if (sidebarToggle) sidebarToggle.setAttribute('aria-expanded', String(open));
            if (sidebarBackdrop) sidebarBackdrop.hidden = !open;
        }

        try {
            if (!isMobileViewport() && localStorage.getItem('eventplaner_sidebar') === 'collapsed') {
                document.body.classList.add('sidebar-collapsed');
                if (sidebarToggle) sidebarToggle.setAttribute('aria-expanded', 'false');
            }
        } catch (err) {
            // Ignore storage restrictions
        }

        if (sidebarToggle) {
            sidebarToggle.addEventListener('click', function () {
                if (isMobileViewport()) {
                    setSidebarOpen(!sidebar.classList.contains('is-open'));
                } else {
                    var collapsed = document.body.classList.toggle('sidebar-collapsed');
                    sidebarToggle.setAttribute('aria-expanded', String(!collapsed));
                    try {
                        localStorage.setItem('eventplaner_sidebar', collapsed ? 'collapsed' : 'open');
                    } catch (err) {
                        // Ignore storage restrictions
                    }
                }
            });
        }
        sidebarClosers.forEach(function (el) {
            el.addEventListener('click', function () { setSidebarOpen(false); });
        });
        document.addEventListener('keydown', function (e) {
            if (e.key === 'Escape') setSidebarOpen(false);
        });

        // Navbar global search bar
        var navSearchInput = document.querySelector('.nav-search input');
        if (navSearchInput) {
            var pageSearch = document.querySelector('[data-filter-search], [data-events-search]');
            var params = new URLSearchParams(window.location.search);
            var initialQuery = params.get('q');
            if (initialQuery) {
                navSearchInput.value = initialQuery;
                if (pageSearch) {
                    pageSearch.value = initialQuery;
                    pageSearch.dispatchEvent(new Event('input', { bubbles: true }));
                }
            }

            var searchBtn = document.querySelector('[data-search-submit]');
            function triggerNavSearch() {
                var q = navSearchInput.value.trim();
                if (pageSearch) {
                    pageSearch.value = q;
                    pageSearch.dispatchEvent(new Event('input', { bubbles: true }));
                    pageSearch.scrollIntoView({ behavior: 'smooth', block: 'center' });
                } else if (q) {
                    window.location.href = '/decorations?q=' + encodeURIComponent(q);
                } else {
                    window.location.href = '/decorations';
                }
            }

            navSearchInput.addEventListener('keydown', function (e) {
                if (e.key === 'Enter') {
                    e.preventDefault();
                    triggerNavSearch();
                }
            });
            if (searchBtn) {
                searchBtn.addEventListener('click', triggerNavSearch);
            }

            // Static "Search for:" + smooth typing animation only on the dynamic keyword part
            var searchGhost = document.querySelector('[data-search-ghost]');
            var searchDynamic = document.querySelector('[data-search-dynamic]');
            var terms = [
                'kids birthday',
                'wedding planning',
                'surprise party',
                'naming ceremony',
                'magic show',
                'candlelight cabana'
            ];
            var termIdx = 0;
            var charIdx = terms[0].length;
            var deleting = false;
            var pauseTicks = 16;

            function syncGhostVisibility() {
                if (!searchGhost) return;
                searchGhost.hidden = navSearchInput.value.length > 0;
            }
            navSearchInput.addEventListener('input', syncGhostVisibility);
            syncGhostVisibility();

            if (searchDynamic) {
                searchDynamic.textContent = terms[0];
                setInterval(function () {
                    if (navSearchInput.value.length > 0) {
                        return;
                    }
                    if (pauseTicks > 0) {
                        pauseTicks--;
                        return;
                    }
                    var current = terms[termIdx];
                    if (!deleting) {
                        if (charIdx < current.length) {
                            charIdx++;
                            searchDynamic.textContent = current.slice(0, charIdx);
                        } else {
                            deleting = true;
                            pauseTicks = 18;
                        }
                    } else {
                        if (charIdx > 0) {
                            charIdx--;
                            searchDynamic.textContent = current.slice(0, charIdx);
                        } else {
                            deleting = false;
                            termIdx = (termIdx + 1) % terms.length;
                            pauseTicks = 2;
                        }
                    }
                }, 70);
            }
        }

        // Sticky luxury header elevation on scroll
        var header = document.getElementById('mainHeader');
        if (header) {
            window.addEventListener('scroll', function () {
                header.classList.toggle('is-scrolled', window.scrollY > 12);
            }, { passive: true });
        }

        // Full-page SELECT YOUR CITY modal + sync with landing page quickCity & contact city
        var cityDropdown = document.querySelector('[data-city-dropdown]');
        if (cityDropdown) {
            var cityBtn = cityDropdown.querySelector('.city-picker');
            var cityModal = cityDropdown.querySelector('[data-city-modal]') || document.querySelector('[data-city-modal]');
            if (cityModal && cityModal.parentElement !== document.body) {
                document.body.appendChild(cityModal);
            }
            var cityClose = cityModal ? cityModal.querySelector('[data-city-close]') : null;
            var viewAllBtn = cityModal ? cityModal.querySelector('[data-view-all-cities]') : null;
            var extraGrid = cityModal ? cityModal.querySelector('[data-city-extra]') : null;
            var cityLabel = cityDropdown.querySelector('[data-city-label]');
            var cityOptions = cityModal ? cityModal.querySelectorAll('[data-city-option]') : document.querySelectorAll('[data-city-option]');
            var quickCity = document.getElementById('quickCity');
            var contactCity = document.getElementById('city');

            function setSelectedCity(cityName, syncInputs) {
                if (!cityName) return;
                if (cityLabel) cityLabel.textContent = cityName;
                cityOptions.forEach(function (opt) {
                    var isMatch = opt.getAttribute('data-city-option') === cityName;
                    opt.classList.toggle('is-selected', isMatch);
                });
                try {
                    localStorage.setItem('eventplaner_city', cityName);
                } catch (err) {
                    // Ignore storage restrictions
                }
                if (syncInputs !== false) {
                    [quickCity, contactCity].forEach(function (sel) {
                        if (!sel) return;
                        Array.from(sel.options).forEach(function (opt) {
                            if (opt.value === cityName || (cityName === 'Bangalore' && opt.value === 'Bengaluru')) {
                                sel.value = opt.value;
                            }
                        });
                    });
                }
            }

            function closeModal() {
                if (cityModal) cityModal.hidden = true;
                if (cityBtn) cityBtn.setAttribute('aria-expanded', 'false');
            }

            function openModal() {
                if (cityModal) cityModal.hidden = false;
                if (cityBtn) cityBtn.setAttribute('aria-expanded', 'true');
            }

            try {
                var savedCity = localStorage.getItem('eventplaner_city');
                if (savedCity) {
                    setSelectedCity(savedCity, true);
                }
            } catch (err) {
                // Ignore storage restrictions
            }

            if (cityBtn && cityModal) {
                cityBtn.addEventListener('click', function (e) {
                    e.stopPropagation();
                    openModal();
                });

                if (cityClose) {
                    cityClose.addEventListener('click', closeModal);
                }

                cityModal.addEventListener('click', function (e) {
                    if (e.target === cityModal) {
                        closeModal();
                    }
                });

                cityOptions.forEach(function (opt) {
                    opt.addEventListener('click', function () {
                        var chosen = opt.getAttribute('data-city-option');
                        setSelectedCity(chosen, true);
                        closeModal();
                    });
                });

                if (viewAllBtn && extraGrid) {
                    viewAllBtn.addEventListener('click', function () {
                        var showing = !extraGrid.hidden;
                        extraGrid.hidden = showing;
                        viewAllBtn.textContent = showing ? 'View All Cities ↓' : 'Show Fewer Cities ↑';
                    });
                }

                document.addEventListener('keydown', function (e) {
                    if (e.key === 'Escape') {
                        closeModal();
                    }
                });
            }

            if (quickCity) {
                quickCity.addEventListener('change', function () {
                    setSelectedCity(quickCity.value, false);
                });
            }
        }
    }

    function initAuthControls() {
        document.querySelectorAll('[data-toggle-password]').forEach(function (btn) {
            btn.addEventListener('click', function () {
                var targetId = btn.getAttribute('data-toggle-password');
                var input = document.getElementById(targetId);
                if (!input) return;
                var showing = input.type === 'text';
                input.type = showing ? 'password' : 'text';
                btn.textContent = showing ? 'Show' : 'Hide';
                btn.setAttribute('aria-label', showing ? 'Show password' : 'Hide password');
            });
        });

        document.querySelectorAll('[data-fill-email][data-fill-pass]').forEach(function (btn) {
            btn.addEventListener('click', function () {
                var emailInput = document.getElementById('email');
                var passInput = document.getElementById('password');
                if (emailInput) emailInput.value = btn.getAttribute('data-fill-email') || '';
                if (passInput) passInput.value = btn.getAttribute('data-fill-pass') || '';
                if (emailInput) emailInput.focus();
            });
        });

        var planForm = document.querySelector('[data-payment-plan-form]');
        if (planForm) {
            var cards = planForm.querySelectorAll('[data-plan-card]');
            cards.forEach(function (card) {
                var radio = card.querySelector('input[type="radio"]');
                if (!radio) return;
                radio.addEventListener('change', function () {
                    cards.forEach(function (c) { c.classList.remove('is-selected'); });
                    if (radio.checked) card.classList.add('is-selected');
                });
            });
        }

        // Dynamic live password strength checklist & confirm match
        var pwInput = document.querySelector('[data-password-input]');
        var rulesList = document.querySelector('[data-password-rules]');
        var confirmInput = document.querySelector('[data-confirm-input]');
        var matchHint = document.querySelector('[data-match-hint]');

        if (pwInput && rulesList) {
            var ruleLabels = {
                length: 'At least 8 characters',
                upper: 'One uppercase letter (A–Z)',
                lower: 'One lowercase letter (a–z)',
                number: 'One number (0–9)',
                symbol: 'One special symbol (!@#$%…)'
            };

            function evaluatePassword() {
                var val = pwInput.value || '';
                var checks = {
                    length: val.length >= 8,
                    upper: /[A-Z]/.test(val),
                    lower: /[a-z]/.test(val),
                    number: /\d/.test(val),
                    symbol: /[^A-Za-z0-9]/.test(val)
                };
                Object.keys(checks).forEach(function (key) {
                    var li = rulesList.querySelector('[data-rule="' + key + '"]');
                    if (!li) return;
                    var ok = checks[key];
                    li.classList.toggle('is-valid', ok);
                    li.textContent = (ok ? '✓ ' : '○ ') + ruleLabels[key];
                });
                evaluateMatch();
            }

            function evaluateMatch() {
                if (!confirmInput || !matchHint) return;
                if (!confirmInput.value) {
                    if (!matchHint.textContent) matchHint.style.color = '';
                    return;
                }
                var matches = pwInput.value === confirmInput.value;
                matchHint.style.color = matches ? '#2F6F5E' : '#9F7A38';
                matchHint.textContent = matches ? '✓ Passwords match' : 'Passwords do not match';
            }

            pwInput.addEventListener('input', evaluatePassword);
            if (confirmInput) confirmInput.addEventListener('input', evaluateMatch);
            evaluatePassword();
        }
    }

    function initCountdowns() {
        var badges = document.querySelectorAll('[data-event-date]');
        if (!badges.length) return;
        var now = new Date();
        var today = new Date(now.getFullYear(), now.getMonth(), now.getDate());

        badges.forEach(function (el) {
            var raw = el.getAttribute('data-event-date');
            if (!raw) return;
            var parts = raw.split('-');
            if (parts.length !== 3) return;
            var target = new Date(Number(parts[0]), Number(parts[1]) - 1, Number(parts[2]));
            var diffDays = Math.round((target - today) / (1000 * 60 * 60 * 24));

            el.classList.remove('countdown-soon', 'countdown-today', 'countdown-past');
            if (diffDays === 0) {
                el.textContent = 'Today';
                el.classList.add('countdown-today');
            } else if (diffDays === 1) {
                el.textContent = 'Tomorrow';
                el.classList.add('countdown-soon');
            } else if (diffDays > 1 && diffDays <= 14) {
                el.textContent = 'In ' + diffDays + ' days';
                el.classList.add('countdown-soon');
            } else if (diffDays > 14) {
                el.textContent = 'In ' + diffDays + ' days';
            } else if (diffDays === -1) {
                el.textContent = 'Yesterday';
                el.classList.add('countdown-past');
            } else {
                el.textContent = Math.abs(diffDays) + ' days ago';
                el.classList.add('countdown-past');
            }
        });
    }

    function initThemeSelector() {
        var select = document.getElementById('themeId');
        var cards = document.querySelectorAll('.theme-pick-card[data-theme-id]');
        if (!select || !cards.length) return;

        function syncFromSelect() {
            var val = select.value || '';
            cards.forEach(function (card) {
                var match = card.getAttribute('data-theme-id') === val;
                card.classList.toggle('is-selected', match);
                card.setAttribute('aria-pressed', String(match));
            });
        }

        cards.forEach(function (card) {
            card.addEventListener('click', function () {
                select.value = card.getAttribute('data-theme-id') || '';
                syncFromSelect();
            });
        });

        select.addEventListener('change', syncFromSelect);
        syncFromSelect();
    }

    function initCatalogFilter(containerSelector, itemSelector) {
        var container = document.querySelector(containerSelector);
        if (!container) return;

        var filterBtns = container.querySelectorAll('[data-filter-category]');
        var searchInput = container.querySelector('[data-filter-search]');
        var items = container.querySelectorAll(itemSelector);
        var emptyEl = container.querySelector('[data-filter-empty]');
        var activeCategory = 'ALL';

        function applyFilter() {
            var query = searchInput ? searchInput.value.trim().toLowerCase() : '';
            var visibleCount = 0;

            items.forEach(function (item) {
                var cat = (item.getAttribute('data-category') || '').toLowerCase();
                var name = (item.getAttribute('data-name') || '').toLowerCase();
                var keywords = (item.getAttribute('data-keywords') || '').toLowerCase();
                var haystack = name + ' ' + cat + ' ' + keywords;
                var targetCat = activeCategory.toLowerCase();

                var matchesCat = activeCategory === 'ALL'
                    || cat === targetCat
                    || (targetCat === 'balloon' && cat === 'backdrop');

                var matchesQuery = !query || haystack.indexOf(query) !== -1;
                var show = matchesCat && matchesQuery;
                item.style.display = show ? '' : 'none';
                if (show) visibleCount++;
            });

            if (emptyEl) {
                emptyEl.hidden = visibleCount > 0;
            }
        }

        function selectCategory(catVal) {
            activeCategory = catVal || 'ALL';
            filterBtns.forEach(function (b) {
                var isCurrent = (b.getAttribute('data-filter-category') || '').toLowerCase() === activeCategory.toLowerCase();
                b.classList.toggle('is-active', isCurrent);
                b.classList.toggle('active', isCurrent);
            });
            applyFilter();
        }

        filterBtns.forEach(function (btn) {
            btn.addEventListener('click', function () {
                selectCategory(btn.getAttribute('data-filter-category') || 'ALL');
            });
        });

        var urlCat = new URLSearchParams(window.location.search).get('category');
        if (urlCat) {
            selectCategory(urlCat);
        }

        if (searchInput) {
            searchInput.addEventListener('input', applyFilter);
            if (searchInput.value.trim()) {
                applyFilter();
            }
        }
    }

    function initEventListControls() {
        var wrap = document.querySelector('[data-events-explorer]');
        if (!wrap) return;

        var statusBtns = wrap.querySelectorAll('[data-status-filter]');
        var searchInput = wrap.querySelector('[data-events-search]');
        var cards = wrap.querySelectorAll('[data-event-card]');
        var rows = wrap.querySelectorAll('[data-event-row]');
        var emptyFilter = wrap.querySelector('[data-events-empty]');
        var countLabel = wrap.querySelector('[data-visible-count]');
        var activeStatus = 'ALL';

        function applyEventFilter() {
            var q = searchInput ? searchInput.value.trim().toLowerCase() : '';
            var shown = 0;

            cards.forEach(function (card) {
                var st = card.getAttribute('data-status') || '';
                var text = (card.getAttribute('data-search') || '').toLowerCase();
                var okStatus = activeStatus === 'ALL' || st === activeStatus;
                var okQuery = !q || text.indexOf(q) !== -1;
                var visible = okStatus && okQuery;
                card.style.display = visible ? '' : 'none';
                if (visible) shown++;
            });

            rows.forEach(function (row) {
                var st = row.getAttribute('data-status') || '';
                var text = (row.getAttribute('data-search') || '').toLowerCase();
                var okStatus = activeStatus === 'ALL' || st === activeStatus;
                var okQuery = !q || text.indexOf(q) !== -1;
                row.style.display = (okStatus && okQuery) ? '' : 'none';
            });

            if (emptyFilter) emptyFilter.hidden = shown > 0;
            if (countLabel) countLabel.textContent = shown + (shown === 1 ? ' event' : ' events');
        }

        statusBtns.forEach(function (btn) {
            btn.addEventListener('click', function () {
                activeStatus = btn.getAttribute('data-status-filter') || 'ALL';
                statusBtns.forEach(function (b) {
                    b.classList.toggle('is-active', b === btn);
                });
                applyEventFilter();
            });
        });

        if (searchInput) {
            searchInput.addEventListener('input', applyEventFilter);
        }

        var viewBtns = wrap.querySelectorAll('[data-view-mode]');
        var cardContainer = wrap.querySelector('[data-view-cards]');
        var tableContainer = wrap.querySelector('[data-view-table]');
        viewBtns.forEach(function (btn) {
            btn.addEventListener('click', function () {
                var mode = btn.getAttribute('data-view-mode');
                viewBtns.forEach(function (b) {
                    b.classList.toggle('is-active', b === btn);
                });
                if (cardContainer && tableContainer) {
                    cardContainer.hidden = mode === 'table';
                    tableContainer.hidden = mode !== 'table';
                }
            });
        });
    }

    function initQuantitySteppers() {
        var steppers = document.querySelectorAll('.qty-stepper');
        steppers.forEach(function (stepper) {
            var input = stepper.querySelector('input[type="number"]');
            var dec = stepper.querySelector('[data-qty-dec]');
            var inc = stepper.querySelector('[data-qty-inc]');
            if (!input || !dec || !inc) return;

            var min = Number(input.getAttribute('min') || 1);
            var max = Number(input.getAttribute('max') || 999);

            dec.addEventListener('click', function () {
                var val = Number(input.value || min);
                if (val > min) input.value = val - 1;
            });

            inc.addEventListener('click', function () {
                var val = Number(input.value || min);
                if (val < max) input.value = val + 1;
            });
        });
    }

    function initEventPlanningWorkspace() {
        var budgetBar = document.querySelector('[data-budget-meter]');
        if (budgetBar) {
            var budget = parseFloat(budgetBar.getAttribute('data-budget') || '0');
            var spent = parseFloat(budgetBar.getAttribute('data-spent') || '0');
            var fill = budgetBar.querySelector('.budget-fill');
            var pctLabel = document.querySelector('[data-budget-pct]');
            var remainLabel = document.querySelector('[data-budget-remaining]');

            if (budget > 0) {
                var rawPct = (spent / budget) * 100;
                var clampedPct = Math.min(100, Math.max(0, rawPct));
                if (fill) {
                    fill.style.width = clampedPct.toFixed(1) + '%';
                    if (rawPct > 100) {
                        fill.classList.add('is-over');
                    } else if (rawPct >= 80) {
                        fill.classList.add('is-warn');
                    }
                }
                if (pctLabel) {
                    pctLabel.textContent = Math.round(rawPct) + '% of budget used';
                }
                if (remainLabel) {
                    var diff = budget - spent;
                    remainLabel.textContent = diff >= 0
                        ? '₹ ' + diff.toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) + ' remaining'
                        : '₹ ' + Math.abs(diff).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) + ' over budget';
                    remainLabel.classList.toggle('is-over', diff < 0);
                }
            } else {
                if (pctLabel) pctLabel.textContent = 'No budget cap set';
                if (remainLabel) remainLabel.textContent = 'Set a budget in Edit details';
            }
        }

        // Mark catalog items already in the event plan & illuminate decor stage
        var selectedLines = document.querySelectorAll('[data-selected-item-id]');
        if (selectedLines.length) {
            var qtyById = {};
            var activeZones = {};

            selectedLines.forEach(function (el) {
                var id = el.getAttribute('data-selected-item-id');
                var q = Number(el.getAttribute('data-selected-qty') || 1);
                var cat = (el.getAttribute('data-selected-category') || '').toLowerCase();
                var name = (el.getAttribute('data-selected-name') || '').toLowerCase();
                qtyById[id] = (qtyById[id] || 0) + q;

                if (cat === 'backdrop' || name.indexOf('balloon') !== -1) {
                    activeZones.backdrop = true;
                }
                if (cat === 'lighting' || name.indexOf('light') !== -1) {
                    activeZones.lighting = true;
                }
                if (cat === 'flowers' || name.indexOf('flower') !== -1) {
                    activeZones.flowers = true;
                }
                if (cat === 'signage' || name.indexOf('board') !== -1) {
                    activeZones.signage = true;
                }
            });

            document.querySelectorAll('[data-catalog-item-id]').forEach(function (card) {
                var id = card.getAttribute('data-catalog-item-id');
                if (qtyById[id]) {
                    card.classList.add('is-in-plan');
                    var badge = card.querySelector('[data-in-plan-badge]');
                    if (badge) {
                        badge.hidden = false;
                        badge.textContent = 'In plan ×' + qtyById[id];
                    }
                }
            });

            Object.keys(activeZones).forEach(function (zone) {
                document.querySelectorAll('.stage-zone[data-zone="' + zone + '"]').forEach(function (el) {
                    el.classList.add('is-lit');
                });
                document.querySelectorAll('.coverage-chip[data-coverage-zone="' + zone + '"]').forEach(function (chip) {
                    chip.classList.add('is-covered');
                });
            });
        }
    }

    function initEngagementFeatures() {
        // Wishlist heart toggle persisted in localStorage
        var saved = {};
        try {
            saved = JSON.parse(localStorage.getItem('eventplaner_wishlist') || '{}');
        } catch (err) {
            saved = {};
        }

        document.querySelectorAll('[data-wishlist-key]').forEach(function (btn) {
            var key = btn.getAttribute('data-wishlist-key');
            if (saved[key]) {
                btn.classList.add('is-saved');
                btn.textContent = '♥';
                btn.setAttribute('aria-pressed', 'true');
            }
            btn.addEventListener('click', function (e) {
                e.preventDefault();
                var isSignedIn = Boolean(document.querySelector('.header-user-chip'))
                    || document.body.getAttribute('data-authenticated') === 'true';
                if (!isSignedIn) {
                    if (confirm('Sign in to save your favorite themes and decorations. Go to Log In?')) {
                        window.location.href = '/login';
                    }
                    return;
                }
                var nowSaved = !btn.classList.contains('is-saved');
                btn.classList.toggle('is-saved', nowSaved);
                btn.textContent = nowSaved ? '♥' : '♡';
                btn.setAttribute('aria-pressed', String(nowSaved));
                if (nowSaved) {
                    saved[key] = true;
                } else {
                    delete saved[key];
                }
                try {
                    localStorage.setItem('eventplaner_wishlist', JSON.stringify(saved));
                } catch (err) {
                    // Ignore storage restrictions
                }
            });
        });

        // Expand/collapse listing reviews drawer
        document.querySelectorAll('[data-reviews-toggle]').forEach(function (btn) {
            btn.addEventListener('click', function () {
                var targetId = btn.getAttribute('data-reviews-toggle');
                var panel = document.getElementById(targetId);
                if (!panel) return;
                var isHidden = panel.hidden;
                panel.hidden = !isHidden;
                btn.setAttribute('aria-expanded', String(isHidden));
            });
        });

        // Page-top showcase banner carousel (auto-play + arrows + dots)
        document.querySelectorAll('[data-showcase-carousel]').forEach(function (carousel) {
            var slides = carousel.querySelectorAll('.showcase-slide');
            var dots = carousel.querySelectorAll('[data-showcase-dot]');
            var prev = carousel.querySelector('[data-showcase-prev]');
            var next = carousel.querySelector('[data-showcase-next]');
            if (!slides.length) return;
            var activeIdx = 0;

            function showSlide(idx) {
                activeIdx = (idx + slides.length) % slides.length;
                slides.forEach(function (s, i) { s.classList.toggle('is-active', i === activeIdx); });
                dots.forEach(function (d, i) { d.classList.toggle('is-active', i === activeIdx); });
            }

            if (prev) prev.addEventListener('click', function () { showSlide(activeIdx - 1); });
            if (next) next.addEventListener('click', function () { showSlide(activeIdx + 1); });
            dots.forEach(function (dot) {
                dot.addEventListener('click', function () {
                    showSlide(Number(dot.getAttribute('data-showcase-dot') || 0));
                });
            });

            setInterval(function () {
                showSlide(activeIdx + 1);
            }, 4200);
        });

        // Horizontal catalog carousel controls
        document.querySelectorAll('[data-carousel-wrap]').forEach(function (wrap) {
            var track = wrap.querySelector('[data-carousel-track]');
            var prev = wrap.querySelector('[data-carousel-prev]');
            var next = wrap.querySelector('[data-carousel-next]');
            if (!track) return;
            var step = 320;
            if (prev) {
                prev.addEventListener('click', function () {
                    track.scrollBy({ left: -step, behavior: 'smooth' });
                });
            }
            if (next) {
                next.addEventListener('click', function () {
                    track.scrollBy({ left: step, behavior: 'smooth' });
                });
            }
        });
        // Auth gate modal for unauthenticated booking attempts
        var authGateModal = document.querySelector('[data-auth-gate-modal]');
        if (authGateModal) {
            if (authGateModal.parentElement !== document.body) {
                document.body.appendChild(authGateModal);
            }
            var authGateClose = authGateModal.querySelector('[data-auth-gate-close]');
            var authGateItem = authGateModal.querySelector('[data-auth-gate-item]');
            if (authGateClose) {
                authGateClose.addEventListener('click', function () { authGateModal.hidden = true; });
            }
            authGateModal.addEventListener('click', function (e) {
                if (e.target === authGateModal) authGateModal.hidden = true;
            });
            document.addEventListener('keydown', function (e) {
                if (e.key === 'Escape') authGateModal.hidden = true;
            });
        }

        // Direct exact-package booking modal (no customization needed)
        var qbModal = document.querySelector('[data-quick-book-modal]');
        if (qbModal) {
            if (qbModal.parentElement !== document.body) {
                document.body.appendChild(qbModal);
            }
            var qbClose = qbModal.querySelector('[data-qb-close]');
            var qbType = qbModal.querySelector('[data-qb-type]');
            var qbId = qbModal.querySelector('[data-qb-id]');
            var qbName = qbModal.querySelector('[data-qb-name]');
            var qbEventName = qbModal.querySelector('[data-qb-event-name]');
            var qbBaseLabel = qbModal.querySelector('[data-qb-base-label]');
            var qbBeforePrice = qbModal.querySelector('[data-qb-before-price]');
            var qbPostPrice = qbModal.querySelector('[data-qb-post-price]');
            var qbDate = qbModal.querySelector('[data-qb-date]');
            var qbVenue = qbModal.querySelector('[data-qb-venue]');
            var qbPlanCards = qbModal.querySelectorAll('[data-qb-plan-card]');

            function formatINR(num) {
                return '₹' + Number(num).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
            }

            document.querySelectorAll('[data-quick-book]').forEach(function (btn) {
                btn.addEventListener('click', function (e) {
                    e.preventDefault();
                    var isSignedIn = Boolean(document.querySelector('.header-user-chip'))
                        || document.body.getAttribute('data-authenticated') === 'true';
                    var name = btn.getAttribute('data-qb-name') || 'Celebration Package';
                    if (!isSignedIn) {
                        if (authGateModal) {
                            if (authGateItem) authGateItem.textContent = name;
                            authGateModal.hidden = false;
                        } else {
                            window.location.href = '/login';
                        }
                        return;
                    }
                    var type = btn.getAttribute('data-qb-type') || 'THEME';
                    var id = btn.getAttribute('data-qb-id') || '1';
                    var base = parseFloat(btn.getAttribute('data-qb-price') || '2500');
                    var post = Math.round(base * 1.07 * 100) / 100;

                    if (qbType) qbType.value = type;
                    if (qbId) qbId.value = id;
                    if (qbName) qbName.textContent = name;
                    if (qbEventName) qbEventName.value = name;
                    if (qbBaseLabel) qbBaseLabel.textContent = formatINR(base);
                    if (qbBeforePrice) qbBeforePrice.textContent = formatINR(base);
                    if (qbPostPrice) qbPostPrice.textContent = formatINR(post);

                    if (qbDate && !qbDate.value) {
                        var tomorrow = new Date(Date.now() + 86400000);
                        qbDate.value = tomorrow.toISOString().split('T')[0];
                        qbDate.min = new Date().toISOString().split('T')[0];
                    }
                    if (qbVenue && !qbVenue.value) {
                        var cityLbl = document.querySelector('[data-city-label]');
                        qbVenue.value = cityLbl ? cityLbl.textContent.trim() : 'Pune';
                    }
                    qbModal.hidden = false;
                });
            });

            qbPlanCards.forEach(function (card) {
                var radio = card.querySelector('input[type="radio"]');
                if (!radio) return;
                radio.addEventListener('change', function () {
                    qbPlanCards.forEach(function (c) { c.classList.remove('is-selected'); });
                    if (radio.checked) card.classList.add('is-selected');
                });
            });

            if (qbClose) qbClose.addEventListener('click', function () { qbModal.hidden = true; });
            qbModal.addEventListener('click', function (e) {
                if (e.target === qbModal) qbModal.hidden = true;
            });
            document.addEventListener('keydown', function (e) {
                if (e.key === 'Escape') qbModal.hidden = true;
            });
        }

        // Live polling on /bookings so decorator accept/reject/re-allocation updates in real time
        var liveWrap = document.querySelector('[data-live-bookings="true"]');
        if (liveWrap) {
            setInterval(function () {
                fetch('/bookings/live-status', { headers: { 'Accept': 'application/json' } })
                    .then(function (res) { return res.ok ? res.json() : []; })
                    .then(function (items) {
                        if (!Array.isArray(items)) return;
                        items.forEach(function (item) {
                            var card = liveWrap.querySelector('[data-booking-id="' + item.id + '"]');
                            if (!card) return;
                            var statusEl = card.querySelector('[data-live-display-status]');
                            if (statusEl) statusEl.textContent = item.displayStatus;
                            var payEl = card.querySelector('[data-live-payment-status]');
                            if (payEl) payEl.textContent = 'Payment: ' + item.paymentStatus;
                            var mgrEl = card.querySelector('[data-live-manager]');
                            if (mgrEl) {
                                mgrEl.textContent = item.decoratorResponseStatus === 'UNASSIGNED'
                                    ? 'No Decorator Available'
                                    : item.decoratorName;
                            }
                            var specEl = card.querySelector('[data-live-specialty]');
                            if (specEl && item.decoratorSpecialty) specEl.textContent = item.decoratorSpecialty;
                            var noteEl = card.querySelector('[data-live-note]');
                            if (noteEl && item.statusNote) noteEl.textContent = item.statusNote;

                            card.querySelectorAll('[data-tl-step]').forEach(function (stepEl) {
                                var stepNum = Number(stepEl.getAttribute('data-tl-step'));
                                stepEl.classList.toggle('is-done', item.timelineStep >= stepNum);
                                stepEl.classList.toggle('is-active', item.timelineStep === stepNum - 1);
                            });
                        });
                    })
                    .catch(function () {
                        // Ignore transient polling errors
                    });
            }, 5000);
        }
    }

    function initLuxuryBokehCanvas() {
        var canvases = document.querySelectorAll('[data-bokeh-canvas]');
        if (!canvases.length) return;
        var reducedMotion = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;

        canvases.forEach(function (canvas) {
            var ctx = canvas.getContext('2d');
            if (!ctx) return;
            var host = canvas.parentElement;
            var width = 0;
            var height = 0;
            var orbs = [];
            var orbCount = 20;

            function resize() {
                if (!host) return;
                var rect = host.getBoundingClientRect();
                width = Math.max(300, Math.floor(rect.width));
                height = Math.max(240, Math.floor(rect.height));
                var dpr = Math.min(window.devicePixelRatio || 1, 2);
                canvas.width = width * dpr;
                canvas.height = height * dpr;
                ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
            }

            function seedOrbs() {
                orbs = [];
                for (var i = 0; i < orbCount; i++) {
                    orbs.push({
                        x: Math.random() * width,
                        y: Math.random() * height,
                        r: 10 + Math.random() * 28,
                        vy: 0.14 + Math.random() * 0.24,
                        phase: Math.random() * Math.PI * 2,
                        alpha: 0.12 + Math.random() * 0.24,
                        warm: i % 3 === 0 ? '245, 194, 107' : (i % 2 === 0 ? '197, 160, 89' : '251, 219, 147')
                    });
                }
            }

            function drawFrame(t) {
                ctx.clearRect(0, 0, width, height);
                var isNight = document.body.classList.contains('gala-night');
                var alphaBoost = isNight ? 1.55 : 1.0;

                for (var i = 0; i < orbs.length; i++) {
                    var o = orbs[i];
                    if (!reducedMotion) {
                        o.y -= o.vy;
                        o.x += Math.sin(t * 0.0005 + o.phase) * 0.16;
                        if (o.y < -o.r * 2) {
                            o.y = height + o.r * 2;
                            o.x = Math.random() * width;
                        }
                    }
                    var pulse = 0.85 + 0.15 * Math.sin(t * 0.0011 + o.phase);
                    var a = Math.min(0.45, o.alpha * pulse * alphaBoost);
                    var grad = ctx.createRadialGradient(o.x, o.y, 0, o.x, o.y, o.r);
                    grad.addColorStop(0, 'rgba(' + o.warm + ', ' + a.toFixed(3) + ')');
                    grad.addColorStop(0.55, 'rgba(' + o.warm + ', ' + (a * 0.4).toFixed(3) + ')');
                    grad.addColorStop(1, 'rgba(' + o.warm + ', 0)');
                    ctx.fillStyle = grad;
                    ctx.beginPath();
                    ctx.arc(o.x, o.y, o.r, 0, Math.PI * 2);
                    ctx.fill();
                }

                if (!reducedMotion && !document.hidden) {
                    requestAnimationFrame(drawFrame);
                }
            }

            resize();
            seedOrbs();
            requestAnimationFrame(drawFrame);

            window.addEventListener('resize', function () {
                resize();
                seedOrbs();
            });
        });
    }

    function initLightingToggle() {
        var iconToggles = document.querySelectorAll('[data-theme-toggle]');
        var buttons = document.querySelectorAll('[data-lighting-toggle]');

        function applyMode(mode, persist) {
            var isNight = mode === 'night';
            document.body.classList.toggle('gala-night', isNight);
            iconToggles.forEach(function (btn) {
                btn.classList.toggle('is-night', isNight);
                btn.setAttribute('aria-pressed', String(isNight));
                btn.setAttribute('title', isNight ? 'Switch to Daylight' : 'Switch to Candlelight Gala');
                btn.setAttribute('aria-label', isNight ? 'Switch to light theme' : 'Switch to dark theme');
            });
            buttons.forEach(function (btn) {
                var active = btn.getAttribute('data-lighting-toggle') === mode;
                btn.classList.toggle('is-active', active);
                btn.setAttribute('aria-pressed', String(active));
            });
            if (persist) {
                try {
                    localStorage.setItem('eventplaner_lighting', mode);
                } catch (err) {
                    // Ignore storage restrictions
                }
            }
        }

        var initialMode = document.body.classList.contains('gala-night') ? 'night' : 'day';
        try {
            var savedMode = localStorage.getItem('eventplaner_lighting');
            if (savedMode === 'night' || savedMode === 'day') {
                initialMode = savedMode;
            }
        } catch (err) {
            // Ignore storage restrictions
        }
        applyMode(initialMode, false);

        iconToggles.forEach(function (btn) {
            btn.addEventListener('click', function () {
                var next = document.body.classList.contains('gala-night') ? 'day' : 'night';
                applyMode(next, true);
            });
        });

        buttons.forEach(function (btn) {
            btn.addEventListener('click', function () {
                var mode = btn.getAttribute('data-lighting-toggle') || 'day';
                applyMode(mode, true);
            });
        });
    }

    function initScrollParallax() {
        var imgs = document.querySelectorAll('[data-parallax-img]');
        if (!imgs.length) return;
        if (window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches) return;

        var ticking = false;
        function update() {
            ticking = false;
            var vh = window.innerHeight || 800;
            imgs.forEach(function (img) {
                var box = img.parentElement ? img.parentElement.getBoundingClientRect() : img.getBoundingClientRect();
                if (box.bottom < -60 || box.top > vh + 60) return;
                var speed = parseFloat(img.getAttribute('data-parallax-img') || '0.06');
                var centerOffset = (box.top + box.height * 0.5) - (vh * 0.5);
                var shift = Math.max(-14, Math.min(14, -centerOffset * speed));
                img.style.setProperty('--parallax-y', shift.toFixed(2) + 'px');
            });
        }

        window.addEventListener('scroll', function () {
            if (!ticking) {
                ticking = true;
                requestAnimationFrame(update);
            }
        }, { passive: true });
        update();
    }

    function initScrollReveal() {
        var targets = document.querySelectorAll('.reveal-on-scroll');
        if (!targets.length) return;
        if (!('IntersectionObserver' in window) ||
            (window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches)) {
            targets.forEach(function (el) { el.classList.add('is-visible'); });
            return;
        }
        var observer = new IntersectionObserver(function (entries) {
            entries.forEach(function (entry) {
                if (entry.isIntersecting) {
                    entry.target.classList.add('is-visible');
                    observer.unobserve(entry.target);
                }
            });
        }, { threshold: 0.12 });
        targets.forEach(function (el) { observer.observe(el); });
    }

    document.addEventListener('DOMContentLoaded', function () {
        initNavbar();
        initAuthControls();
        initEngagementFeatures();
        initCountdowns();
        initThemeSelector();
        initCatalogFilter('[data-picker-filter]', '.catalog-item');
        initCatalogFilter('[data-catalogue-filter]', '.catalog-card');
        initCatalogFilter('[data-theme-filter]', '.theme-card');
        initEventListControls();
        initQuantitySteppers();
        initEventPlanningWorkspace();
        initLuxuryBokehCanvas();
        initLightingToggle();
        initScrollParallax();
        initScrollReveal();
    });
})();
