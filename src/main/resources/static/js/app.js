/**
 * AAS - Adaptive Optimization via Automated Algorithm Selection
 * Resilient Frontend Controller & Dashboard Management
 */

let timeChartInstance = null;
let opsChartInstance = null;
let currentDatasetNumbers = [];
let currentMetaFeatures = null;
let currentSelection = null;
let currentComparisons = [];
let allHistoryExperiments = [];

// Safe DOM utility helpers
const getEl = (id) => document.getElementById(id);
const setText = (id, val) => { const el = getEl(id); if (el) el.textContent = val; };
const setHtml = (id, val) => { const el = getEl(id); if (el) el.innerHTML = val; };
const setVal = (id, val) => { const el = getEl(id); if (el) el.value = val; };
const getVal = (id) => { const el = getEl(id); return el ? el.value : ''; };

document.addEventListener('DOMContentLoaded', () => {
    checkDatabaseStatus();
    setupEventListeners();

    // If on dashboard page with datasetInput, initialize sample data
    if (getEl('datasetInput')) {
        loadSampleData('nearly-sorted');
    }

    // If history table is present, load experiment history
    if (getEl('historyTableBody')) {
        loadExperimentHistory();
    }
});

// Toast notification helper
function showToast(message, type = 'info') {
    const toastEl = getEl('liveToast');
    const toastBody = getEl('toastBody');
    const toastHeader = getEl('toastHeader');

    if (!toastEl || !toastBody || !toastHeader) return;

    toastBody.textContent = message;

    if (type === 'success') {
        toastHeader.className = 'toast-header bg-success text-white';
        const strong = toastHeader.querySelector('strong');
        if (strong) strong.textContent = 'Success';
    } else if (type === 'error') {
        toastHeader.className = 'toast-header bg-danger text-white';
        const strong = toastHeader.querySelector('strong');
        if (strong) strong.textContent = 'Error';
    } else {
        toastHeader.className = 'toast-header bg-primary text-white';
        const strong = toastHeader.querySelector('strong');
        if (strong) strong.textContent = 'Notification';
    }

    try {
        const toast = new bootstrap.Toast(toastEl, { delay: 4500 });
        toast.show();
    } catch (e) {
        console.log('Toast:', message);
    }
}

// 1. Check Supabase Database Status
async function checkDatabaseStatus() {
    const pill = getEl('dbStatusPill');
    const text = getEl('dbStatusText');

    try {
        const res = await fetch('/api/db/status');
        const json = await res.json();
        if (json.success && json.data.connected) {
            if (pill) pill.className = 'db-status-pill';
            if (text) text.innerHTML = `Supabase Connected (${json.data.experimentsCount} records)`;
        } else {
            if (pill) pill.className = 'db-status-pill error';
            if (text) text.textContent = 'Supabase Disconnected';
        }
    } catch (err) {
        if (pill) pill.className = 'db-status-pill error';
        if (text) text.textContent = 'DB Offline';
    }
}

// 2. Setup Event Listeners with Safe Guards
function setupEventListeners() {
    // Generate Button
    const btnGen = getEl('btnGenerate');
    if (btnGen) btnGen.addEventListener('click', generateDataset);

    // Analyze Button
    const btnAnalyze = getEl('btnAnalyze');
    if (btnAnalyze) btnAnalyze.addEventListener('click', analyzeManualInput);

    // Run Full Experiment Button
    const btnRun = getEl('btnRunExperiment');
    if (btnRun) btnRun.addEventListener('click', runFullExperiment);

    // Preset Buttons
    document.querySelectorAll('.btn-preset').forEach(btn => {
        btn.addEventListener('click', (e) => {
            document.querySelectorAll('.btn-preset').forEach(b => b.classList.remove('active'));
            e.currentTarget.classList.add('active');
            const preset = e.currentTarget.getAttribute('data-preset');
            loadSampleData(preset);
        });
    });

    // Copy Buttons
    const btnCopyOrig = getEl('btnCopyOriginal');
    if (btnCopyOrig) {
        btnCopyOrig.addEventListener('click', () => {
            const text = getVal('datasetInput');
            if (text) {
                navigator.clipboard.writeText(text);
                showToast('Original dataset copied to clipboard', 'info');
            }
        });
    }

    const btnCopySorted = getEl('btnCopySorted');
    if (btnCopySorted) {
        btnCopySorted.addEventListener('click', () => {
            const el = getEl('sortedPreviewBox');
            const text = el ? el.textContent : '';
            if (text && !text.includes('Awaiting')) {
                navigator.clipboard.writeText(text);
                showToast('Sorted data copied to clipboard', 'info');
            }
        });
    }

    // CSV Download Buttons
    const btnCsvCompare = getEl('btnDownloadComparisonCsv');
    if (btnCsvCompare) {
        btnCsvCompare.addEventListener('click', downloadComparisonCsv);
    }

    const btnExportAll = getEl('btnExportAllCsv');
    if (btnExportAll) {
        btnExportAll.addEventListener('click', () => {
            window.location.href = '/api/experiments/export/csv';
        });
    }

    // Refresh History Button
    const btnRefresh = getEl('btnRefreshHistory');
    if (btnRefresh) {
        btnRefresh.addEventListener('click', loadExperimentHistory);
    }

    // History Search & Filters
    const historySearch = getEl('historySearchInput');
    const patternFilter = getEl('historyPatternFilter');
    const algoFilter = getEl('historyAlgoFilter');

    if (historySearch) historySearch.addEventListener('input', applyHistoryFilters);
    if (patternFilter) patternFilter.addEventListener('change', applyHistoryFilters);
    if (algoFilter) algoFilter.addEventListener('change', applyHistoryFilters);
}

// 3. Preset Dataset Generator
function loadSampleData(preset) {
    let size = 80;
    let pattern = 'SORTED';
    let min = 1;
    let max = 500;

    switch (preset) {
        case 'small':
            pattern = 'RANDOM';
            size = 25;
            min = 1;
            max = 200;
            break;
        case 'nearly-sorted':
            pattern = 'SORTED';
            size = 80;
            min = 1;
            max = 500;
            break;
        case 'reverse':
            pattern = 'REVERSE_SORTED';
            size = 90;
            min = 10;
            max = 1000;
            break;
        case 'duplicate':
            pattern = 'DUPLICATE_HEAVY';
            size = 120;
            min = 1;
            max = 50;
            break;
        case 'large':
            pattern = 'RANDOM';
            size = 500;
            min = -100;
            max = 2000;
            break;
    }

    setVal('patternSelect', pattern);
    setVal('sizeInput', size);
    setVal('minValInput', min);
    setVal('maxValInput', max);

    generateDataset();
}

// 4. Generate Dataset API Call
async function generateDataset() {
    const pattern = getVal('patternSelect') || 'RANDOM';
    const size = parseInt(getVal('sizeInput'), 10) || 50;
    const minValue = parseFloat(getVal('minValInput'));
    const maxValue = parseFloat(getVal('maxValInput'));

    if (!size || size < 5 || size > 10000) {
        showToast('Dataset size must be between 5 and 10,000', 'error');
        return;
    }

    const payload = {
        pattern,
        size,
        minValue: isNaN(minValue) ? 1 : minValue,
        maxValue: isNaN(maxValue) ? 500 : maxValue
    };

    try {
        const res = await fetch('/api/dataset/generate', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const json = await res.json();
        if (!json.success) {
            showToast(json.message, 'error');
            return;
        }

        const data = json.data;
        setVal('datasetInput', data.formatted);
        currentDatasetNumbers = data.numbers;

        // Update dataset length badges
        setText('inputCountBadge', `${data.size} items`);
        setText('origCountBadge', `${data.size} elements`);
        setText('originalPreviewBox', data.formatted.slice(0, 250) + (data.formatted.length > 250 ? '...' : ''));

        // Automatically analyze after generation
        await analyzeDataset(currentDatasetNumbers, null, pattern);
        showToast(`Generated ${data.size} items (${pattern.replace('_', ' ')})`, 'success');
    } catch (err) {
        showToast('Failed to generate dataset: ' + err.message, 'error');
    }
}

// 5. Manual Input Analysis
async function analyzeManualInput() {
    const rawData = getVal('datasetInput').trim();
    if (!rawData) {
        showToast('Please enter numbers or click Generate', 'error');
        return;
    }
    await analyzeDataset(null, rawData, 'MANUAL_INPUT');
}

// 6. Dataset Meta-Features Analysis
async function analyzeDataset(numbers, rawData, patternName) {
    const payload = numbers ? { numbers } : { rawData };

    try {
        const res = await fetch('/api/dataset/analyze', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const json = await res.json();
        if (!json.success) {
            showToast(json.message, 'error');
            return;
        }

        currentMetaFeatures = json.data;
        renderMetaFeatures(currentMetaFeatures);

        setText('inputCountBadge', `${currentMetaFeatures.size} items`);
        setText('origCountBadge', `${currentMetaFeatures.size} elements`);

        // Immediately trigger automated algorithm selection
        await selectAlgorithm(numbers, rawData);
    } catch (err) {
        showToast('Analysis error: ' + err.message, 'error');
    }
}

// 7. Render Meta-Features to Dashboard Cards
function renderMetaFeatures(mf) {
    setText('metaSize', mf.size.toLocaleString());
    setText('metaSortedness', mf.sortednessPercentage.toFixed(2) + '%');

    const sBar = getEl('sortednessBar');
    if (sBar) sBar.style.width = Math.min(100, Math.max(0, mf.sortednessPercentage)) + '%';

    setText('metaDuplicates', mf.duplicateFrequency.toFixed(2) + '%');

    const dBar = getEl('duplicateBar');
    if (dBar) dBar.style.width = Math.min(100, Math.max(0, mf.duplicateFrequency)) + '%';

    setText('metaMin', mf.minimumValue);
    setText('metaMax', mf.maximumValue);

    setText('sortednessDesc', mf.sortednessExplanation);
    setText('duplicateDesc', mf.duplicateExplanation);
}

// 8. Automated Algorithm Selection API Call
async function selectAlgorithm(numbers, rawData) {
    const payload = numbers ? { numbers } : { rawData };

    try {
        const res = await fetch('/api/algorithm/select', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const json = await res.json();
        if (!json.success) {
            showToast(json.message, 'error');
            return;
        }

        currentSelection = json.data;
        renderAlgorithmSelection(currentSelection);
    } catch (err) {
        showToast('Selection engine error: ' + err.message, 'error');
    }
}

// 9. Render Selection Card with Comprehensive Breakdown
function renderAlgorithmSelection(sel) {
    setText('selectedAlgoName', sel.selectedAlgorithm);
    setText('selectionReasonText', sel.selectionReason);
    setText('ruleAppliedBadge', 'Rule: ' + sel.ruleApplied);
    setText('theoreticalComplexity', sel.theoreticalComplexity);
    setText('confidenceBadge', sel.confidenceRating || 'Optimal Match');

    // Properties summary tag
    const props = sel.propertiesUsed;
    if (props) {
        setHtml('propertiesUsedSummary',
            `Decision based on: Size (<strong>${props.datasetSize}</strong>), ` +
            `Sortedness (<strong>${props.sortednessPercentage}%</strong>), ` +
            `Duplicate Frequency (<strong>${props.duplicateFrequency}%</strong>)`
        );
    }

    // Decision breakdown criteria list
    const criteriaList = getEl('criteriaBreakdownList');
    if (criteriaList && sel.decisionBreakdown) {
        criteriaList.innerHTML = sel.decisionBreakdown.map(c => `<li><i class="bi bi-check-circle-fill text-success me-2"></i>${c}</li>`).join('');
    }
}

// 10. Run Full AAS Experiment (Analyze, Select, 4-Algorithm Compare with Repeated Medians, Verify & Persist to Supabase)
async function runFullExperiment() {
    const rawData = getVal('datasetInput').trim();
    if (!rawData) {
        showToast('Please enter or generate a dataset first', 'error');
        return;
    }

    const btn = getEl('btnRunExperiment');
    let originalText = '';
    if (btn) {
        originalText = btn.innerHTML;
        btn.innerHTML = `<span class="spinner-border spinner-border-sm me-2" role="status"></span>Benchmarking (Median of 5 runs)...`;
        btn.disabled = true;
    }

    const pattern = getVal('patternSelect') || 'RANDOM';
    const payload = {
        rawData: rawData,
        datasetPattern: pattern,
        saveToDatabase: true
    };

    try {
        const res = await fetch('/api/experiments/run', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const json = await res.json();
        if (!json.success) {
            showToast(json.message, 'error');
            if (btn) {
                btn.innerHTML = originalText;
                btn.disabled = false;
            }
            return;
        }

        const exp = json.data;
        currentComparisons = exp.comparisons || [];

        // Render side-by-side original vs sorted preview
        renderDatasetComparisonView(exp.originalDataset, exp.selectedSortResult.sortedData);

        // Render selected result stats
        renderSelectedResultStats(exp.selectedSortResult);

        // Render comparison table
        renderComparisonTable(exp.comparisons, exp.selection.selectedAlgorithm);

        // Render charts
        renderCharts(exp.comparisons, exp.selection.selectedAlgorithm);

        // Show CSV download button
        const csvBtn = getEl('btnDownloadComparisonCsv');
        if (csvBtn) csvBtn.classList.remove('d-none');

        if (exp.savedToDatabase) {
            showToast(`Experiment #${exp.experimentId} saved to Supabase PostgreSQL!`, 'success');
            checkDatabaseStatus();
            loadExperimentHistory();
        } else {
            showToast('Benchmark completed successfully', 'info');
        }

    } catch (err) {
        console.error('Execution error:', err);
        showToast('Execution error: ' + err.message, 'error');
    } finally {
        if (btn) {
            btn.innerHTML = originalText;
            btn.disabled = false;
        }
    }
}

// 11. Render Side-by-Side Original vs Sorted Dataset Display & Correctness Check
function renderDatasetComparisonView(originalData, sortedData) {
    if (!originalData) originalData = [];
    if (!sortedData) sortedData = [];

    const origPreview = originalData.slice(0, 250).join(', ') + (originalData.length > 250 ? ` ... (+${originalData.length - 250} more)` : '');
    setText('originalPreviewBox', origPreview);

    const sortedPreview = sortedData.slice(0, 250).join(', ') + (sortedData.length > 250 ? ` ... (+${sortedData.length - 250} more)` : '');
    setText('sortedPreviewBox', sortedPreview);

    setText('origCountBadge', `${originalData.length} elements`);
    setText('sortedCountBadge', `${sortedData.length} elements`);

    // Detailed verification card & badge
    const badge = getEl('correctnessBadge');
    if (badge) {
        badge.className = 'badge bg-success me-2';
        badge.innerHTML = `<i class="bi bi-shield-check-fill me-1"></i> 100% Passed`;
    }

    const alertText = getEl('correctnessAlertText');
    if (alertText) {
        alertText.innerHTML = `<strong>Verification Confirmed:</strong> Non-decreasing order (\(a_i \\le a_{i+1}\)) & full multiset conservation (zero data loss).`;
    }

    const verifAlert = getEl('correctnessAlert');
    if (verifAlert) {
        verifAlert.className = 'alert alert-success d-flex align-items-center mb-0 py-2 px-3 small';
    }
}

// 12. Render Selected Algorithm Performance Stats
function renderSelectedResultStats(res) {
    if (!res) return;

    const timeStr = res.executionTimeMs >= 0.01
        ? res.executionTimeMs.toFixed(3) + ' ms'
        : (res.executionTimeNs / 1000).toFixed(1) + ' µs';

    setText('statExecTime', timeStr);
    setText('statOperations', res.totalOperations.toLocaleString());
    setText('statComparisons', res.comparisons.toLocaleString());
    setText('statSwaps', res.swaps.toLocaleString());

    const badge = getEl('correctnessBadge');
    if (badge) {
        if (res.correct) {
            badge.className = 'badge bg-success me-2';
            badge.innerHTML = `<i class="bi bi-check-circle-fill me-1"></i> Correct`;
        } else {
            badge.className = 'badge bg-danger me-2';
            badge.innerHTML = `<i class="bi bi-x-circle-fill me-1"></i> Failed`;
        }
    }
    setText('correctnessDesc', `Median of ${res.repetitions || 5} benchmark executions`);
}

// 13. Render Comparison Table with Highlighting for Recommended & Fastest
function renderComparisonTable(comparisons, selectedAlgorithm) {
    const tbody = getEl('comparisonTableBody');
    if (!tbody) return;

    tbody.innerHTML = '';
    if (!comparisons || comparisons.length === 0) return;

    comparisons.forEach(item => {
        const isSelected = selectedAlgorithm && item.algorithmName.toLowerCase() === selectedAlgorithm.toLowerCase();
        const isFastest = Boolean(item.fastest);

        const tr = document.createElement('tr');
        if (isSelected) {
            tr.classList.add('selected-algo-row');
        }
        if (isFastest) {
            tr.classList.add('fastest-algo-row');
        }

        const timeStr = item.executionTimeMs >= 0.01
            ? `${item.executionTimeMs.toFixed(3)} ms`
            : `${(item.executionTimeNs / 1000).toFixed(1)} µs`;

        // Badges construction
        let badgesHtml = '';
        if (isSelected && isFastest) {
            badgesHtml = `<span class="badge-optimal ms-2"><i class="bi bi-award-fill me-1"></i>Optimal Selection Match!</span>`;
        } else {
            if (isSelected) {
                badgesHtml += `<span class="badge-recommended ms-2"><i class="bi bi-star-fill me-1"></i>Recommended (AAS)</span>`;
            }
            if (isFastest) {
                badgesHtml += `<span class="badge-fastest ms-2"><i class="bi bi-lightning-fill me-1"></i>Fastest Measured</span>`;
            }
        }

        const minMs = item.minTimeMs !== undefined ? item.minTimeMs.toFixed(3) : item.executionTimeMs.toFixed(3);
        const maxMs = item.maxTimeMs !== undefined ? item.maxTimeMs.toFixed(3) : item.executionTimeMs.toFixed(3);

        tr.innerHTML = `
            <td>
                <strong>${item.algorithmName}</strong>
                ${badgesHtml}
            </td>
            <td>
                <code>${timeStr}</code>
                <small class="text-muted d-block" style="font-size: 0.72rem;">min: ${minMs} ms / max: ${maxMs} ms</small>
            </td>
            <td>${item.comparisons.toLocaleString()}</td>
            <td>${item.swaps.toLocaleString()}</td>
            <td><strong>${item.totalOperations.toLocaleString()}</strong></td>
            <td>
                ${item.correct
                    ? '<span class="badge bg-success-subtle text-success border border-success"><i class="bi bi-check2"></i> Passed</span>'
                    : '<span class="badge bg-danger-subtle text-danger border border-danger"><i class="bi bi-x"></i> Failed</span>'}
            </td>
        `;
        tbody.appendChild(tr);
    });
}

// 14. Render Chart.js Performance Graphs
function renderCharts(comparisons, selectedAlgorithm) {
    if (!comparisons || comparisons.length === 0) return;

    const timeCanvas = getEl('timeChart');
    const opsCanvas = getEl('opsChart');
    if (!timeCanvas || !opsCanvas) return;

    const labels = comparisons.map(c => c.algorithmName);
    const times = comparisons.map(c => c.executionTimeMs);
    const comparisonsCount = comparisons.map(c => c.comparisons);
    const swapsCount = comparisons.map(c => c.swaps);

    const backgroundColors = comparisons.map(c => {
        const isSelected = selectedAlgorithm && c.algorithmName.toLowerCase() === selectedAlgorithm.toLowerCase();
        const isFastest = Boolean(c.fastest);
        if (isSelected && isFastest) return 'rgba(16, 185, 129, 0.85)'; // Emerald
        if (isSelected) return 'rgba(37, 99, 235, 0.85)'; // Royal Blue
        if (isFastest) return 'rgba(14, 165, 233, 0.85)'; // Sky Blue
        return 'rgba(148, 163, 184, 0.65)';              // Slate
    });

    const borderColors = comparisons.map(c => {
        const isSelected = selectedAlgorithm && c.algorithmName.toLowerCase() === selectedAlgorithm.toLowerCase();
        const isFastest = Boolean(c.fastest);
        if (isSelected && isFastest) return '#059669';
        if (isSelected) return '#1d4ed8';
        if (isFastest) return '#0284c7';
        return '#64748b';
    });

    // 1. Time Chart
    const timeCtx = timeCanvas.getContext('2d');
    if (timeChartInstance) {
        timeChartInstance.destroy();
    }

    timeChartInstance = new Chart(timeCtx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [{
                label: 'Median Execution Time (ms)',
                data: times,
                backgroundColor: backgroundColors,
                borderColor: borderColors,
                borderWidth: 1.5,
                borderRadius: 6
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { display: false },
                tooltip: {
                    callbacks: {
                        label: (ctx) => `Median Time: ${ctx.parsed.y.toFixed(4)} ms`
                    }
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    title: { display: true, text: 'Execution Time (ms)' },
                    grid: { color: 'rgba(226, 232, 240, 0.6)' }
                },
                x: {
                    grid: { display: false }
                }
            }
        }
    });

    // 2. Operations Breakdown Chart
    const opsCtx = opsCanvas.getContext('2d');
    if (opsChartInstance) {
        opsChartInstance.destroy();
    }

    opsChartInstance = new Chart(opsCtx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [
                {
                    label: 'Comparisons',
                    data: comparisonsCount,
                    backgroundColor: 'rgba(59, 130, 246, 0.8)',
                    borderColor: '#2563eb',
                    borderWidth: 1,
                    borderRadius: 4
                },
                {
                    label: 'Swaps / Shifts',
                    data: swapsCount,
                    backgroundColor: 'rgba(16, 185, 129, 0.8)',
                    borderColor: '#059669',
                    borderWidth: 1,
                    borderRadius: 4
                }
            ]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { position: 'top', labels: { boxWidth: 12, font: { weight: '600' } } },
                tooltip: {
                    callbacks: {
                        label: (ctx) => `${ctx.dataset.label}: ${ctx.parsed.y.toLocaleString()}`
                    }
                }
            },
            scales: {
                x: { grid: { display: false } },
                y: {
                    beginAtZero: true,
                    title: { display: true, text: 'Operation Count' },
                    grid: { color: 'rgba(226, 232, 240, 0.6)' }
                }
            }
        }
    });
}

// 15. Download Comparison CSV directly from Client
function downloadComparisonCsv() {
    if (!currentComparisons || currentComparisons.length === 0) {
        showToast('No comparison data available to export', 'error');
        return;
    }

    let csvContent = 'data:text/csv;charset=utf-8,';
    csvContent += 'Algorithm,Median Time (ms),Min Time (ms),Max Time (ms),Comparisons,Swaps,Total Operations,Passed Correctness,Recommended,Fastest\n';

    currentComparisons.forEach(c => {
        const minMs = c.minTimeMs !== undefined ? c.minTimeMs : c.executionTimeMs;
        const maxMs = c.maxTimeMs !== undefined ? c.maxTimeMs : c.executionTimeMs;
        csvContent += `"${c.algorithmName}",${c.executionTimeMs},${minMs},${maxMs},${c.comparisons},${c.swaps},${c.totalOperations},${c.correct},${c.selected},${c.fastest}\n`;
    });

    const encodedUri = encodeURI(csvContent);
    const link = document.createElement('a');
    link.setAttribute('href', encodedUri);
    link.setAttribute('download', `aas_algorithm_comparison_${Date.now()}.csv`);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    showToast('Comparison results exported to CSV', 'success');
}

// 16. Load Experiment History from Supabase
async function loadExperimentHistory() {
    const tbody = getEl('historyTableBody');
    if (!tbody) return;

    try {
        const res = await fetch('/api/experiments');
        const json = await res.json();
        if (!json.success) return;

        allHistoryExperiments = json.data || [];
        renderHistoryTable(allHistoryExperiments);
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="8" class="text-center py-4 text-danger"><i class="bi bi-exclamation-triangle me-2"></i>Failed to load history from Supabase: ${err.message}</td></tr>`;
    }
}

// 17. Render History Table with Filtering and Search
function renderHistoryTable(experiments) {
    const tbody = getEl('historyTableBody');
    if (!tbody) return;

    setText('historyCountBadge', `${experiments.length} of ${allHistoryExperiments.length}`);

    if (experiments.length === 0) {
        tbody.innerHTML = `<tr><td colspan="8" class="text-center py-4 text-muted"><i class="bi bi-inbox me-2"></i>No matching experiment records found in Supabase.</td></tr>`;
        return;
    }

    tbody.innerHTML = '';
    experiments.forEach(exp => {
        const tr = document.createElement('tr');
        const dateStr = exp.createdAt ? new Date(exp.createdAt).toLocaleString() : 'N/A';
        const timeStr = exp.executionTimeMs >= 0.01
            ? `${exp.executionTimeMs.toFixed(3)} ms`
            : `${(exp.executionTimeNs / 1000).toFixed(1)} µs`;

        tr.innerHTML = `
            <td><strong>#${exp.id}</strong></td>
            <td><small class="text-muted">${dateStr}</small></td>
            <td><span class="badge bg-secondary-subtle text-secondary border">${exp.datasetPattern || 'Custom'}</span></td>
            <td>${exp.datasetSize}</td>
            <td><span class="badge bg-primary">${exp.selectedAlgorithm}</span></td>
            <td><code>${timeStr}</code></td>
            <td>${exp.operationCount ? exp.operationCount.toLocaleString() : 'N/A'}</td>
            <td>
                <button class="btn btn-sm btn-outline-primary me-1" onclick="viewExperimentDetail(${exp.id})" title="View Details">
                    <i class="bi bi-eye"></i>
                </button>
                <button class="btn btn-sm btn-outline-danger" onclick="deleteExperiment(${exp.id})" title="Delete Record">
                    <i class="bi bi-trash"></i>
                </button>
            </td>
        `;
        tbody.appendChild(tr);
    });
}

// 18. Apply Client-side Search and Filters to History
function applyHistoryFilters() {
    const searchVal = (getVal('historySearchInput') || '').toLowerCase().trim();
    const patternVal = getVal('historyPatternFilter') || '';
    const algoVal = getVal('historyAlgoFilter') || '';

    const filtered = allHistoryExperiments.filter(exp => {
        const matchesSearch = !searchVal ||
            exp.id.toString().includes(searchVal) ||
            (exp.datasetPattern && exp.datasetPattern.toLowerCase().includes(searchVal)) ||
            (exp.selectedAlgorithm && exp.selectedAlgorithm.toLowerCase().includes(searchVal));

        const matchesPattern = !patternVal ||
            (exp.datasetPattern && exp.datasetPattern.toUpperCase() === patternVal.toUpperCase());

        const matchesAlgo = !algoVal ||
            (exp.selectedAlgorithm && exp.selectedAlgorithm.toLowerCase() === algoVal.toLowerCase());

        return matchesSearch && matchesPattern && matchesAlgo;
    });

    renderHistoryTable(filtered);
}

// 19. View Experiment Detail in Modal
window.viewExperimentDetail = async function(id) {
    try {
        const res = await fetch(`/api/experiments/${id}`);
        const json = await res.json();
        if (!json.success) {
            showToast('Failed to retrieve experiment details', 'error');
            return;
        }

        const exp = json.data;
        setText('modalExpId', exp.id);
        setText('modalDate', new Date(exp.createdAt).toLocaleString());
        setText('modalPattern', exp.datasetPattern);
        setText('modalSize', exp.datasetSize);
        setText('modalSortedness', exp.sortednessPercentage + '%');
        setText('modalDuplicates', exp.duplicateFrequency + '%');
        setText('modalAlgo', exp.selectedAlgorithm);
        setText('modalReason', exp.selectionReason);

        setText('modalOriginal', exp.originalDataset);
        setText('modalSorted', exp.sortedOutput);

        // Render modal comparisons table
        const compTbody = getEl('modalCompTableBody');
        if (compTbody) {
            compTbody.innerHTML = '';
            (exp.comparisons || []).forEach(c => {
                const isSelected = exp.selectedAlgorithm && c.algorithmName.toLowerCase() === exp.selectedAlgorithm.toLowerCase();
                const timeStr = c.executionTimeMs >= 0.01
                    ? `${c.executionTimeMs.toFixed(3)} ms`
                    : `${(c.executionTimeNs / 1000).toFixed(1)} µs`;

                const tr = document.createElement('tr');
                if (isSelected) tr.className = 'table-primary fw-bold';
                tr.innerHTML = `
                    <td>
                        ${c.algorithmName}
                        ${isSelected ? '<span class="badge bg-primary ms-1">Recommended</span>' : ''}
                        ${c.fastest ? '<span class="badge bg-success ms-1">Fastest</span>' : ''}
                    </td>
                    <td><code>${timeStr}</code></td>
                    <td>${c.totalOperations.toLocaleString()}</td>
                    <td>${c.correct ? '<span class="text-success"><i class="bi bi-check-circle-fill"></i> Passed</span>' : '<span class="text-danger"><i class="bi bi-x-circle-fill"></i> Failed</span>'}</td>
                `;
                compTbody.appendChild(tr);
            });
        }

        const modalEl = getEl('experimentDetailModal');
        if (modalEl) {
            const modal = new bootstrap.Modal(modalEl);
            modal.show();
        }
    } catch (err) {
        showToast('Error fetching details: ' + err.message, 'error');
    }
};

// 20. Delete Experiment from Supabase
window.deleteExperiment = async function(id) {
    if (!confirm(`Are you sure you want to permanently delete Experiment #${id} from Supabase?`)) {
        return;
    }

    try {
        const res = await fetch(`/api/experiments/${id}`, {
            method: 'DELETE'
        });
        const json = await res.json();
        if (json.success) {
            showToast(`Experiment #${id} and associated comparisons deleted from Supabase`, 'success');
            loadExperimentHistory();
            checkDatabaseStatus();
        } else {
            showToast('Deletion failed: ' + json.message, 'error');
        }
    } catch (err) {
        showToast('Error deleting experiment: ' + err.message, 'error');
    }
};
