document.addEventListener('DOMContentLoaded', () => {
    const entityType = document.body.getAttribute('data-admin-entity');
    if (!entityType) return;

    const domainSelect = document.getElementById('navbarDomainSelect');
    const initialDomainId = domainSelect ? domainSelect.value : '';

    const formModal = new bootstrap.Modal(document.getElementById('adminEntityModal'));
    const viewModal = new bootstrap.Modal(document.getElementById('adminViewModal'));
    const deleteModal = new bootstrap.Modal(document.getElementById('adminDeleteModal'));

    let editingId = null;
    let deletingId = null;

    const configs = {
        domains: {
            endpoint: '/api/domains',
            colSpan: 6,
            renderRow: (d) => `
                <tr>
                    <td class="fw-semibold text-primary">${d.appDomainUniqueName}</td>
                    <td>${d.appDomainLocation}</td>
                    <td><small class="text-muted">${d.appDomainDescription || '-'}</small></td>
                    <td><span class="badge bg-primary-subtle text-primary-emphasis">${d.storeCount} Stores</span></td>
                    <td><span class="badge bg-info-subtle text-info-emphasis">${d.userCount} Users</span></td>
                    <td class="text-end text-nowrap">
                        <button class="btn btn-sm btn-outline-info me-1" onclick="adminView(${d.id})"><i class="bi bi-eye"></i></button>
                        <button class="btn btn-sm btn-outline-primary me-1" onclick="adminEdit(${d.id})"><i class="bi bi-pencil"></i></button>
                        <button class="btn btn-sm btn-outline-danger" onclick="adminDeletePrompt(${d.id}, '${d.appDomainUniqueName}')"><i class="bi bi-trash"></i></button>
                    </td>
                </tr>`
        },
        stores: {
            endpoint: '/api/stores',
            colSpan: 4,
            renderRow: (s) => `
                <tr>
                    <td class="fw-semibold text-primary">${s.appDocumentStoreUniqueName}</td>
                    <td><span class="badge border text-body">${s.appDomainUniqueName}</span></td>
                    <td><small class="text-muted">${s.appDocumentStoreDescription || '-'}</small></td>
                    <td class="text-end text-nowrap">
                        <button class="btn btn-sm btn-outline-info me-1" onclick="adminView(${s.id})"><i class="bi bi-eye"></i></button>
                        <button class="btn btn-sm btn-outline-primary me-1" onclick="adminEdit(${s.id})"><i class="bi bi-pencil"></i></button>
                        <button class="btn btn-sm btn-outline-danger" onclick="adminDeletePrompt(${s.id}, '${s.appDocumentStoreUniqueName}')"><i class="bi bi-trash"></i></button>
                    </td>
                </tr>`
        },
        types: {
            endpoint: '/api/types',
            colSpan: 5,
            extraFilters: { storeId: 'adminStoreFilter' },
            renderRow: (t) => `
                <tr>
                    <td class="fw-semibold text-primary">${t.appDocumentTypeUniquename}</td>
                    <td><span class="badge border text-body">${t.appDocumentStoreUniqueName}</span></td>
                    <td><small class="text-muted">${t.appDomainUniqueName}</small></td>
                    <td><small class="text-muted">${t.appDocumentTypeDescription || '-'}</small></td>
                    <td class="text-end text-nowrap">
                        <button class="btn btn-sm btn-outline-info me-1" onclick="adminView(${t.id})"><i class="bi bi-eye"></i></button>
                        <button class="btn btn-sm btn-outline-primary me-1" onclick="adminEdit(${t.id})"><i class="bi bi-pencil"></i></button>
                        <button class="btn btn-sm btn-outline-danger" onclick="adminDeletePrompt(${t.id}, '${t.appDocumentTypeUniquename}')"><i class="bi bi-trash"></i></button>
                    </td>
                </tr>`
        },
        properties: {
            endpoint: '/api/properties',
            colSpan: 6,
            extraFilters: { propertyType: 'adminPropTypeFilter', required: 'adminPropReqFilter' },
            renderRow: (p) => `
                <tr>
                    <td class="fw-semibold text-primary">${p.appDocumentTypePropertyUniqueName}</td>
                    <td><small>${p.appDocumentTypeUniquename}</small></td>
                    <td><span class="badge bg-secondary-subtle text-secondary-emphasis">${p.appDocumentTypePropertyType}</span></td>
                    <td><span class="badge ${p.appDocumentTypePropertyRequired === 'YES' ? 'bg-danger-subtle text-danger-emphasis' : 'bg-light text-dark'}">${p.appDocumentTypePropertyRequired}</span></td>
                    <td><small class="text-muted">${p.appDocumentTypePropertyDescription || '-'}</small></td>
                    <td class="text-end text-nowrap">
                        <button class="btn btn-sm btn-outline-info me-1" onclick="adminView(${p.id})"><i class="bi bi-eye"></i></button>
                        <button class="btn btn-sm btn-outline-primary me-1" onclick="adminEdit(${p.id})"><i class="bi bi-pencil"></i></button>
                        <button class="btn btn-sm btn-outline-danger" onclick="adminDeletePrompt(${p.id}, '${p.appDocumentTypePropertyUniqueName}')"><i class="bi bi-trash"></i></button>
                    </td>
                </tr>`
        },
        users: {
            endpoint: '/api/admin/users',
            colSpan: 7,
            extraFilters: { enabled: 'adminUserEnabledFilter' },
            renderRow: (u) => `
                <tr>
                    <td class="fw-semibold text-primary">${u.appUserUniqueEmailId}</td>
                    <td>${u.appUserFirstName} ${u.appUserLastName}</td>
                    <td><span class="badge border text-body">${u.appDomainUniqueName}</span></td>
                    <td>${u.enabled ? '<span class="badge bg-success-subtle text-success-emphasis">Enabled</span>' : '<span class="badge bg-warning-subtle text-warning-emphasis">Pending Activation</span>'}</td>
                    <td>${(u.roles || []).map((r) => `<span class="badge bg-primary-subtle text-primary-emphasis me-1">${r}</span>`).join('')}</td>
                    <td><small class="text-muted">${(u.storeRoleLabels || []).slice(0, 2).join(', ')}${(u.storeRoleLabels || []).length > 2 ? ' +' + (u.storeRoleLabels.length - 2) : ''}</small></td>
                    <td class="text-end text-nowrap">
                        <button class="btn btn-sm btn-outline-info me-1" onclick="adminView(${u.id})"><i class="bi bi-eye"></i></button>
                        <button class="btn btn-sm btn-outline-primary me-1" onclick="adminEdit(${u.id})"><i class="bi bi-pencil"></i></button>
                        <button class="btn btn-sm btn-outline-danger" onclick="adminDeletePrompt(${u.id}, '${u.appUserUniqueEmailId}')"><i class="bi bi-trash"></i></button>
                    </td>
                </tr>`
        }
    };

    const cfg = configs[entityType];
    const table = new window.NavaPagedTable({
        endpoint: cfg.endpoint,
        tableId: 'adminTable',
        tbodyId: 'adminTbody',
        paginationId: 'adminPagination',
        summaryId: 'adminSummary',
        searchInputId: 'adminSearchInput',
        sizeSelectId: 'adminSizeSelect',
        initialDomainId: initialDomainId,
        colSpan: cfg.colSpan,
        extraFilters: cfg.extraFilters || {},
        renderRow: cfg.renderRow
    });

    document.getElementById('openCreateAdminModalBtn').addEventListener('click', () => {
        editingId = null;
        document.getElementById('adminEntityForm').reset();
        window.showValidationErrors('adminModalErrors', []);
        document.getElementById('adminModalTitle').textContent = 'Create Record';
        formModal.show();
    });

    window.adminView = async function (id) {
        const resp = await fetch(`${cfg.endpoint}/${id}`);
        if (!resp.ok) return;
        const data = await resp.json();
        const rows = Object.entries(data)
            .filter(([k]) => k !== 'password')
            .map(([k, v]) => `<tr><th class="w-25 text-muted small">${k}</th><td class="small">${Array.isArray(v) ? v.join(', ') : (v ?? '-')}</td></tr>`)
            .join('');
        document.getElementById('adminViewBody').innerHTML = `<table class="table table-sm table-bordered mb-0">${rows}</table>`;
        viewModal.show();
    };

    window.adminEdit = async function (id) {
        editingId = id;
        window.showValidationErrors('adminModalErrors', []);
        const resp = await fetch(`${cfg.endpoint}/${id}`);
        if (!resp.ok) return;
        const data = await resp.json();
        const form = document.getElementById('adminEntityForm');
        form.reset();

        Object.entries(data).forEach(([k, v]) => {
            const el = form.elements[k];
            if (!el) return;
            if (el.type === 'checkbox') {
                el.checked = Boolean(v);
            } else if (el.multiple && Array.isArray(v)) {
                Array.from(el.options).forEach((opt) => {
                    opt.selected = v.map(String).includes(opt.value);
                });
            } else if (v !== null && v !== undefined) {
                el.value = v;
            }
        });

        if (entityType === 'users') {
            document.querySelectorAll('input[name="roles"]').forEach((cb) => {
                cb.checked = (data.roles || []).includes(cb.value);
            });
        }

        document.getElementById('adminModalTitle').textContent = 'Edit Record #' + id;
        formModal.show();
    };

    document.getElementById('adminEntityForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        window.showValidationErrors('adminModalErrors', []);
        const form = e.target;
        const payload = {};

        new FormData(form).forEach((val, key) => {
            if (key === 'roles') {
                payload.roles = payload.roles || [];
                payload.roles.push(val);
            } else if (key === 'storeRoleIds') {
                payload.storeRoleIds = payload.storeRoleIds || [];
                payload.storeRoleIds.push(Number(val));
            } else {
                payload[key] = val;
            }
        });

        if (entityType === 'users') {
            payload.enabled = Boolean(form.elements['enabled'] && form.elements['enabled'].checked);
        }

        const url = editingId ? `${cfg.endpoint}/${editingId}` : cfg.endpoint;
        const method = editingId ? 'PUT' : 'POST';
        const resp = await fetch(url, {
            method,
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });

        if (resp.ok) {
            formModal.hide();
            table.load();
        } else {
            const err = await resp.json();
            window.showValidationErrors('adminModalErrors', err.errors || ['Validation error occurred.']);
        }
    });

    window.adminDeletePrompt = function (id, label) {
        deletingId = id;
        document.getElementById('adminDeleteBody').innerHTML =
            `Are you sure you want to delete <strong>${label}</strong> (ID: ${id})?`;
        deleteModal.show();
    };

    document.getElementById('confirmAdminDeleteBtn').addEventListener('click', async () => {
        if (!deletingId) return;
        const resp = await fetch(`${cfg.endpoint}/${deletingId}`, { method: 'DELETE' });
        if (resp.ok) {
            deleteModal.hide();
            table.load();
        }
    });
});
