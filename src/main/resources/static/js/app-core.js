document.addEventListener('DOMContentLoaded', () => {
    document.documentElement.classList.remove('theme-preload');

    const yearEl = document.getElementById('currentYear');
    if (yearEl) yearEl.textContent = new Date().getFullYear();

    const THEME_KEY = 'NavaTech_dms_theme';
    const htmlEl = document.documentElement;
    const themeBtn = document.getElementById('themeToggleBtn');
    const themeIcon = document.getElementById('themeIcon');

    function syncThemeIcon(theme) {
        if (!themeIcon) return;
        themeIcon.className = theme === 'dark'
            ? 'bi bi-sun-fill fs-6 text-warning'
            : 'bi bi-moon-stars-fill fs-6';
    }
    syncThemeIcon(htmlEl.getAttribute('data-bs-theme') || 'light');

    if (themeBtn) {
        themeBtn.addEventListener('click', () => {
            const current = htmlEl.getAttribute('data-bs-theme');
            const next = current === 'dark' ? 'light' : 'dark';
            localStorage.setItem(THEME_KEY, next);
            htmlEl.setAttribute('data-bs-theme', next);
            syncThemeIcon(next);
            window.dispatchEvent(new CustomEvent('navatech:themeChanged', { detail: { theme: next } }));
        });
    }

    const sidebar = document.getElementById('leftSidebar');
    const backdrop = document.getElementById('sidebarBackdrop');
    const mobileToggle = document.getElementById('mobileSidebarToggle');
    const closeMobileBtn = document.getElementById('closeMobileSidebar');

    if (mobileToggle && sidebar && backdrop) {
        mobileToggle.addEventListener('click', () => {
            sidebar.classList.add('show');
            backdrop.classList.add('show');
        });
        const closeDrawer = () => {
            sidebar.classList.remove('show');
            backdrop.classList.remove('show');
        };
        if (closeMobileBtn) closeMobileBtn.addEventListener('click', closeDrawer);
        backdrop.addEventListener('click', closeDrawer);
    }

    document.querySelectorAll('.sidebar-parent-btn').forEach((btn) => {
        btn.addEventListener('click', () => {
            btn.closest('.sidebar-parent').classList.toggle('expanded');
        });
    });

    document.querySelectorAll('.domain-selector-select').forEach((select) => {
        select.addEventListener('change', (e) => {
            const url = new URL(window.location.href);
            const val = e.target.value;
            if (val) {
                url.searchParams.set('domainId', val);
            } else {
                url.searchParams.delete('domainId');
            }
            url.searchParams.set('page', '0');
            window.location.href = url.toString();
        });
    });

    const radius = 26;
    const circumference = 2 * Math.PI * radius;
    document.querySelectorAll('.circular-progress-wrap').forEach((wrap) => {
        const pct = parseFloat(wrap.getAttribute('data-percent') || '0');
        const circle = wrap.querySelector('.circular-bar');
        if (circle) {
            circle.style.strokeDasharray = `${circumference} ${circumference}`;
            circle.style.strokeDashoffset = circumference - (pct / 100) * circumference;
        }
    });
});

window.NavaPagedTable = class NavaPagedTable {
    constructor(config) {
        this.endpoint = config.endpoint;
        this.tbody = document.getElementById(config.tbodyId);
        this.paginationUl = document.getElementById(config.paginationId);
        this.summaryEl = document.getElementById(config.summaryId);
        this.renderRow = config.renderRow;
        this.colSpan = config.colSpan || 6;
        this.extraFilters = config.extraFilters || {};

        const params = new URLSearchParams(window.location.search);
        this.state = {
            page: parseInt(params.get('page') || '0', 10),
            size: parseInt(params.get('size') || '10', 10),
            sortBy: params.get('sortBy') || config.defaultSortBy || 'id',
            sortDir: params.get('sortDir') || config.defaultSortDir || 'asc',
            search: params.get('search') || '',
            domainId: params.get('domainId') || (config.initialDomainId || '')
        };

        Object.keys(this.extraFilters).forEach((key) => {
            if (params.has(key)) {
                this.state[key] = params.get(key);
            }
        });

        this.bindControls(config);
        this.load();
    }

    bindControls(config) {
        if (config.searchInputId) {
            const searchEl = document.getElementById(config.searchInputId);
            if (searchEl) {
                searchEl.value = this.state.search;
                let timer = null;
                searchEl.addEventListener('input', (e) => {
                    clearTimeout(timer);
                    timer = setTimeout(() => {
                        this.state.search = e.target.value;
                        this.state.page = 0;
                        this.load();
                    }, 300);
                });
            }
        }

        if (config.sizeSelectId) {
            const sizeEl = document.getElementById(config.sizeSelectId);
            if (sizeEl) {
                sizeEl.value = String(this.state.size);
                sizeEl.addEventListener('change', (e) => {
                    this.state.size = parseInt(e.target.value, 10);
                    this.state.page = 0;
                    this.load();
                });
            }
        }

        Object.entries(this.extraFilters).forEach(([paramKey, elementId]) => {
            const el = document.getElementById(elementId);
            if (el) {
                if (this.state[paramKey]) el.value = this.state[paramKey];
                el.addEventListener('change', (e) => {
                    this.state[paramKey] = e.target.value;
                    this.state.page = 0;
                    this.load();
                });
            }
        });

        document.querySelectorAll(`#${config.tableId} .sortable-th`).forEach((th) => {
            th.addEventListener('click', () => {
                const key = th.getAttribute('data-sort-key');
                if (this.state.sortBy === key) {
                    this.state.sortDir = this.state.sortDir === 'asc' ? 'desc' : 'asc';
                } else {
                    this.state.sortBy = key;
                    this.state.sortDir = 'asc';
                }
                this.state.page = 0;
                this.load();
            });
        });
    }

    syncUrl() {
        const url = new URL(window.location.href);
        Object.entries(this.state).forEach(([k, v]) => {
            if (v !== '' && v !== null && v !== undefined) {
                url.searchParams.set(k, String(v));
            } else {
                url.searchParams.delete(k);
            }
        });
        window.history.replaceState({}, '', url.toString());
    }

    async load() {
        this.syncUrl();
        const query = new URLSearchParams();
        Object.entries(this.state).forEach(([k, v]) => {
            if (v !== '' && v !== null && v !== undefined) {
                query.set(k, String(v));
            }
        });

        try {
            const resp = await fetch(`${this.endpoint}?${query.toString()}`);
            if (!resp.ok) throw new Error('Failed to fetch records');
            const pagedModel = await resp.json();
            const content = pagedModel.content || [];
            const pageMeta = pagedModel.page || { number: 0, size: this.state.size, totalElements: content.length, totalPages: 1 };

            if (content.length === 0) {
                this.tbody.innerHTML = `<tr><td colspan="${this.colSpan}" class="text-center py-4 text-muted">No matching records found.</td></tr>`;
            } else {
                this.tbody.innerHTML = content.map((item) => this.renderRow(item)).join('');
            }

            const total = pageMeta.totalElements || 0;
            const start = total === 0 ? 0 : pageMeta.number * pageMeta.size + 1;
            const end = Math.min((pageMeta.number + 1) * pageMeta.size, total);
            if (this.summaryEl) {
                this.summaryEl.textContent = `Showing ${start} to ${end} of ${total} entries`;
            }

            this.renderPagination(pageMeta.number, Math.max(1, pageMeta.totalPages || 1));
        } catch (err) {
            this.tbody.innerHTML = `<tr><td colspan="${this.colSpan}" class="text-center py-4 text-danger">${err.message}</td></tr>`;
        }
    }

    renderPagination(currentPage, totalPages) {
        if (!this.paginationUl) return;
        const buttons = [];

        const addBtn = (label, targetPage, disabled, active = false) => {
            buttons.push(`
                <li class="page-item ${disabled ? 'disabled' : ''} ${active ? 'active' : ''}">
                    <button type="button" class="page-link" data-page="${targetPage}" ${disabled ? 'disabled' : ''}>${label}</button>
                </li>
            `);
        };

        addBtn('<i class="bi bi-chevron-double-left"></i> First', 0, currentPage === 0);
        addBtn('<i class="bi bi-chevron-left"></i> Prev', currentPage - 1, currentPage === 0);

        addBtn('1', 0, false, currentPage === 0);

        const windowStart = Math.max(1, currentPage - 1);
        const windowEnd = Math.min(totalPages - 2, currentPage + 1);

        if (windowStart > 1) {
            buttons.push('<li class="page-item disabled"><span class="page-link">...</span></li>');
        }

        for (let i = windowStart; i <= windowEnd; i++) {
            addBtn(String(i + 1), i, false, currentPage === i);
        }

        if (windowEnd < totalPages - 2) {
            buttons.push('<li class="page-item disabled"><span class="page-link">...</span></li>');
        }

        if (totalPages > 1) {
            addBtn(String(totalPages), totalPages - 1, false, currentPage === totalPages - 1);
        }

        addBtn('Next <i class="bi bi-chevron-right"></i>', currentPage + 1, currentPage >= totalPages - 1);
        addBtn('Last <i class="bi bi-chevron-double-right"></i>', totalPages - 1, currentPage >= totalPages - 1);

        this.paginationUl.innerHTML = buttons.join('');
        this.paginationUl.querySelectorAll('button.page-link').forEach((btn) => {
            btn.addEventListener('click', () => {
                const target = parseInt(btn.getAttribute('data-page'), 10);
                if (!Number.isNaN(target) && target !== this.state.page) {
                    this.state.page = target;
                    this.load();
                }
            });
        });
    }
};

window.showValidationErrors = function (containerId, errors) {
    const box = document.getElementById(containerId);
    if (!box) return;
    if (!errors || errors.length === 0) {
        box.classList.add('d-none');
        box.innerHTML = '';
        return;
    }
    box.classList.remove('d-none');
    box.innerHTML = `<ul class="mb-0 ps-3">${errors.map((e) => `<li>${e}</li>`).join('')}</ul>`;
};
