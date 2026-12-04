(function () {
    'use strict';

    function initNavbar() {
        var path = window.location.pathname || '/';
        var navLinks = document.querySelectorAll('.main-nav a[data-route]');
        navLinks.forEach(function (link) {
            var route = link.getAttribute('data-route');
            var active = false;
            if (route === '/') {
                active = path === '/';
            } else {
                active = path === route || path.indexOf(route + '/') === 0;
            }
            if (active) {
                link.classList.add('is-active');
                link.setAttribute('aria-current', 'page');
            }
        });

        var toggle = document.querySelector('.nav-toggle');
        var nav = document.getElementById('main-nav');
        if (toggle && nav) {
            toggle.addEventListener('click', function () {
                var expanded = toggle.getAttribute('aria-expanded') === 'true';
                toggle.setAttribute('aria-expanded', String(!expanded));
                nav.classList.toggle('is-open', !expanded);
            });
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
                var matchesCat = activeCategory === 'ALL'
                    || cat === activeCategory.toLowerCase()
                    || (activeCategory === 'balloon' && (name.indexOf('balloon') !== -1 || cat === 'backdrop'));
                var matchesQuery = !query || name.indexOf(query) !== -1 || cat.indexOf(query) !== -1;
                var show = matchesCat && matchesQuery;
                item.style.display = show ? '' : 'none';
                if (show) visibleCount++;
            });

            if (emptyEl) {
                emptyEl.hidden = visibleCount > 0;
            }
        }

        filterBtns.forEach(function (btn) {
            btn.addEventListener('click', function () {
                activeCategory = btn.getAttribute('data-filter-category') || 'ALL';
                filterBtns.forEach(function (b) {
                    b.classList.toggle('is-active', b === btn);
                });
                applyFilter();
            });
        });

        if (searchInput) {
            searchInput.addEventListener('input', applyFilter);
        }
    }

    function initEventListControls() {
        var wrap = document.querySelector('[data-events-explorer]');
        if (!wrap) return;

        var statusBtns = wrap.querySelectorAll('[data-status-filter]');
        var searchInput = wrap.querySelector('[data-events-search]');
        var cards = wrap.querySelectorAll('[data-event-card]');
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

    document.addEventListener('DOMContentLoaded', function () {
        initNavbar();
        initCountdowns();
        initThemeSelector();
        initCatalogFilter('[data-picker-filter]', '.catalog-item');
        initCatalogFilter('[data-catalogue-filter]', '.catalog-card');
        initEventListControls();
        initQuantitySteppers();
        initEventPlanningWorkspace();
    });
})();
