document.addEventListener('DOMContentLoaded', () => {
    const domainSelect = document.getElementById('navbarDomainSelect');
    const initialDomainId = domainSelect ? domainSelect.value : '';

    const uploadModal = new bootstrap.Modal(document.getElementById('uploadDocumentModal'));
    const editModal = new bootstrap.Modal(document.getElementById('editDocumentModal'));
    const viewPropsModal = new bootstrap.Modal(document.getElementById('viewPropertiesModal'));
    const downloadModal = new bootstrap.Modal(document.getElementById('downloadVersionsModal'));
    const deleteModal = new bootstrap.Modal(document.getElementById('deleteDocumentModal'));

    let pendingDeleteId = null;

    const docTable = new window.NavaPagedTable({
        endpoint: '/api/documents',
        tableId: 'documentsTable',
        tbodyId: 'documentsTbody',
        paginationId: 'documentsPagination',
        summaryId: 'documentsSummary',
        searchInputId: 'docSearchInput',
        sizeSelectId: 'docSizeSelect',
        initialDomainId: initialDomainId,
        defaultSortBy: 'updatedAt',
        defaultSortDir: 'desc',
        colSpan: 7,
        extraFilters: {
            storeId: 'docStoreFilter',
            typeId: 'docTypeFilter'
        },
        renderRow: (doc) => `
            <tr>
                <td class="fw-semibold text-primary">${doc.documentCode}</td>
                <td>
                    <div class="fw-semibold">${doc.title}</div>
                    <small class="text-muted">${doc.description || ''}</small>
                </td>
                <td><span class="badge border text-body">${doc.appDocumentTypeUniquename}</span></td>
                <td><small class="text-muted">${doc.appDocumentStoreUniqueName}</small></td>
                <td><span class="badge bg-primary-subtle text-primary-emphasis rounded-pill">v${doc.currentVersionNumber}</span></td>
                <td><small class="text-muted">${doc.uploadedByEmail}</small></td>
                <td class="text-end text-nowrap">
                    ${doc.canView ? `<button class="btn btn-sm btn-outline-info me-1" onclick="openPropertiesModal(${doc.id})" title="View Properties"><i class="bi bi-card-list"></i></button>` : ''}
                    ${doc.canView ? `<button class="btn btn-sm btn-outline-success me-1" onclick="openDownloadModal(${doc.id})" title="Download Versions"><i class="bi bi-download"></i></button>` : ''}
                    ${doc.canEdit ? `<button class="btn btn-sm btn-outline-primary me-1" onclick="openEditDocModal(${doc.id})" title="Edit (Creates New Version)"><i class="bi bi-pencil-square"></i></button>` : ''}
                    ${doc.canDelete ? `<button class="btn btn-sm btn-outline-danger" onclick="openDeleteDocModal(${doc.id}, '${doc.documentCode}', '${doc.title.replace(/'/g, "\'")}')" title="Delete"><i class="bi bi-trash"></i></button>` : ''}
                </td>
            </tr>
        `
    });

    async function renderDynamicProperties(typeId, containerId, existingValuesMap = {}) {
        const container = document.getElementById(containerId);
        if (!typeId) {
            container.innerHTML = '<div class="text-muted small">Select a Document Type above to populate required metadata properties.</div>';
            return;
        }
        container.innerHTML = '<div class="text-muted small"><span class="spinner-border spinner-border-sm me-1"></span>Loading properties...</div>';
        const resp = await fetch(`/api/properties/by-type/${typeId}`);
        const props = await resp.json();

        if (props.length === 0) {
            container.innerHTML = '<div class="text-muted small">No custom properties configured for this Document Type.</div>';
            return;
        }

        container.innerHTML = props.map((p) => {
            const isReq = p.appDocumentTypePropertyRequired === 'YES';
            const inputType = p.appDocumentTypePropertyType === 'NUMBER' ? 'number' : 'text';
            const val = existingValuesMap[p.id] || '';
            return `
                <div class="mb-3">
                    <label class="form-label small fw-semibold">
                        ${p.appDocumentTypePropertyUniqueName}
                        ${isReq ? '<span class="text-danger">*</span>' : '<span class="text-muted">(Optional)</span>'}
                    </label>
                    <input type="${inputType}" step="any" class="form-control form-control-sm"
                           name="prop_${p.id}" value="${val}" ${isReq ? 'required' : ''}
                           placeholder="${p.appDocumentTypePropertyDescription || 'Enter value'}">
                </div>
            `;
        }).join('');
    }

    const openUploadBtn = document.getElementById('openUploadModalBtn');
    const uploadTypeSelect = document.getElementById('uploadDocumentTypeId');
    if (openUploadBtn) {
        openUploadBtn.addEventListener('click', () => {
            document.getElementById('uploadDocumentForm').reset();
            window.showValidationErrors('uploadErrors', []);
            document.getElementById('uploadDynamicProps').innerHTML =
                '<div class="text-muted small">Select a Document Type above to populate required metadata properties.</div>';
            uploadModal.show();
        });
    }

    if (uploadTypeSelect) {
        uploadTypeSelect.addEventListener('change', (e) => {
            renderDynamicProperties(e.target.value, 'uploadDynamicProps');
        });
    }

    const uploadForm = document.getElementById('uploadDocumentForm');
    if (uploadForm) {
        uploadForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            window.showValidationErrors('uploadErrors', []);
            const formData = new FormData(uploadForm);
            const resp = await fetch('/api/documents', { method: 'POST', body: formData });
            if (resp.ok) {
                uploadModal.hide();
                docTable.load();
            } else {
                const err = await resp.json();
                window.showValidationErrors('uploadErrors', err.errors || ['Upload failed.']);
            }
        });
    }

    window.openEditDocModal = async function (docId) {
        window.showValidationErrors('editErrors', []);
        const resp = await fetch(`/api/documents/${docId}`);
        if (!resp.ok) return;
        const doc = await resp.json();

        document.getElementById('editDocId').value = doc.id;
        document.getElementById('editDocTitle').value = doc.title;
        document.getElementById('editDocDescription').value = doc.description || '';
        document.getElementById('editChangeSummary').value = '';
        const editTypeSel = document.getElementById('editDocumentTypeId');
        editTypeSel.value = doc.appDocumentTypeId;

        const latestValues = {};
        if (doc.versions && doc.versions.length > 0 && doc.versions[0].propertyValues) {
            doc.versions[0].propertyValues.forEach((pv) => {
                latestValues[pv.propertyId] = pv.value;
            });
        }
        await renderDynamicProperties(doc.appDocumentTypeId, 'editDynamicProps', latestValues);
        editModal.show();
    };

    const editTypeSelect = document.getElementById('editDocumentTypeId');
    if (editTypeSelect) {
        editTypeSelect.addEventListener('change', (e) => {
            renderDynamicProperties(e.target.value, 'editDynamicProps');
        });
    }

    const editForm = document.getElementById('editDocumentForm');
    if (editForm) {
        editForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            window.showValidationErrors('editErrors', []);
            const docId = document.getElementById('editDocId').value;
            const formData = new FormData(editForm);
            const resp = await fetch(`/api/documents/${docId}/edit`, { method: 'POST', body: formData });
            if (resp.ok) {
                editModal.hide();
                docTable.load();
            } else {
                const err = await resp.json();
                window.showValidationErrors('editErrors', err.errors || ['Failed to save new version.']);
            }
        });
    }

    window.openPropertiesModal = async function (docId) {
        const resp = await fetch(`/api/documents/${docId}`);
        if (!resp.ok) return;
        const doc = await resp.json();
        const latest = doc.versions && doc.versions.length > 0 ? doc.versions[0] : null;

        let propsHtml = '<p class="text-muted small">No property values recorded.</p>';
        if (latest && latest.propertyValues && latest.propertyValues.length > 0) {
            propsHtml = `
                <table class="table table-sm table-bordered mb-0">
                    <thead><tr><th>Property Name</th><th>Type</th><th>Required</th><th>Value</th></tr></thead>
                    <tbody>
                        ${latest.propertyValues.map((pv) => `
                            <tr>
                                <td class="fw-medium">${pv.propertyUniqueName}</td>
                                <td><span class="badge bg-secondary-subtle text-secondary-emphasis">${pv.propertyType}</span></td>
                                <td>${pv.propertyRequired}</td>
                                <td class="fw-semibold">${pv.value || '-'}</td>
                            </tr>
                        `).join('')}
                    </tbody>
                </table>
            `;
        }

        document.getElementById('viewPropertiesBody').innerHTML = `
            <div class="row g-3 mb-3 small">
                <div class="col-md-6"><strong>Document Code:</strong> ${doc.documentCode}</div>
                <div class="col-md-6"><strong>Current Version:</strong> v${doc.currentVersionNumber}</div>
                <div class="col-md-6"><strong>Domain:</strong> ${doc.appDomainUniqueName}</div>
                <div class="col-md-6"><strong>Document Store:</strong> ${doc.appDocumentStoreUniqueName}</div>
                <div class="col-md-6"><strong>Document Type:</strong> ${doc.appDocumentTypeUniquename}</div>
                <div class="col-md-6"><strong>Uploaded By:</strong> ${doc.uploadedByEmail}</div>
                <div class="col-md-6"><strong>Active File:</strong> ${doc.currentFileName || '-'}</div>
                <div class="col-md-6"><strong>File Size:</strong> ${doc.currentFileSize || 0} bytes</div>
                <div class="col-12"><strong>Description:</strong> ${doc.description || 'N/A'}</div>
            </div>
            <h6 class="fw-bold mb-2">Current Version (v${doc.currentVersionNumber}) Properties</h6>
            ${propsHtml}
        `;
        viewPropsModal.show();
    };

    window.openDownloadModal = async function (docId) {
        const resp = await fetch(`/api/documents/${docId}`);
        if (!resp.ok) return;
        const doc = await resp.json();

        document.getElementById('downloadDocHeader').textContent = `${doc.documentCode} — ${doc.title}`;
        const tbody = document.getElementById('downloadVersionsTbody');
        tbody.innerHTML = (doc.versions || []).map((v) => `
            <tr>
                <td>
                    <span class="badge ${v.versionNumber === doc.currentVersionNumber ? 'bg-success' : 'bg-secondary'}">
                        v${v.versionNumber} ${v.versionNumber === doc.currentVersionNumber ? '(Current)' : ''}
                    </span>
                </td>
                <td class="fw-medium">${v.fileName}</td>
                <td><small>${v.changeSummary || '-'}</small></td>
                <td><small class="text-muted">${v.createdByEmail}</small></td>
                <td><small class="text-muted">${v.createdAt ? v.createdAt.replace('T', ' ').substring(0, 19) : ''}</small></td>
                <td class="text-end">
                    <a href="/api/documents/versions/${v.id}/download" class="btn btn-sm btn-primary">
                        <i class="bi bi-cloud-download me-1"></i>Download
                    </a>
                </td>
            </tr>
        `).join('');
        downloadModal.show();
    };

    window.openDeleteDocModal = function (docId, code, title) {
        pendingDeleteId = docId;
        document.getElementById('deleteDocDetails').innerHTML =
            `Are you sure you want to permanently delete document <strong>${code}</strong> (<em>${title}</em>) and all its version history?`;
        deleteModal.show();
    };

    const confirmDeleteBtn = document.getElementById('confirmDeleteDocBtn');
    if (confirmDeleteBtn) {
        confirmDeleteBtn.addEventListener('click', async () => {
            if (!pendingDeleteId) return;
            const resp = await fetch(`/api/documents/${pendingDeleteId}`, { method: 'DELETE' });
            if (resp.ok) {
                deleteModal.hide();
                docTable.load();
            }
        });
    }
});
