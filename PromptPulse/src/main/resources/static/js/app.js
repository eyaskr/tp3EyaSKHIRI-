
const $ = (id) => document.getElementById(id);

let engineers = [];
let selectedEngineerId = null;
let conversationId = `promptpulse-${Date.now()}`;

const number = (n) => Number(n || 0).toLocaleString('fr-FR');

const percent = (n) =>
    `${Number(n || 0).toFixed(1).replace('.', ',')}%`;

function showNotice(message) {
    $('notice').textContent = message;
    $('notice').classList.remove('hidden');
}

function hideNotice() {
    $('notice').classList.add('hidden');
}

async function api(url, options = {}) {
    const response = await fetch(url, options);

    if (!response.ok) {
        throw new Error(`${response.status} ${response.statusText} — ${url}`);
    }

    return response.json();
}

// =========================
// DASHBOARD
// =========================

async function loadDashboard() {
    hideNotice();

    $('engineerRows').innerHTML =
        '<tr><td colspan="5" class="empty">Chargement…</td></tr>';

    try {
        engineers = await api('/api/engineers');

        $('activeCount').textContent =
            number(engineers.filter(e => e.active).length);

        $('engineerCount').textContent =
            `${engineers.length} ingénieur(s)`;

        $('engineerRows').innerHTML = '';

        $('engineerSelect').innerHTML =
            '<option value="">Choisir un ingénieur</option>';

        engineers.forEach(e => {
            const tr = document.createElement('tr');

            tr.innerHTML = `
        <td><b>${escapeHtml(e.fullName)}</b></td>
        <td>${escapeHtml(e.team || '—')}</td>
        <td>${number(e.monthlyTokenLimit)}</td>
        <td>
          <span class="status-pill ${e.active ? '' : 'inactive'}">
            ${e.active ? 'Actif' : 'Inactif'}
          </span>
        </td>
        <td>
          <button class="quota-btn" data-id="${e.id}">
            Voir quota
          </button>
        </td>
      `;

            $('engineerRows').appendChild(tr);

            const option = document.createElement('option');
            option.value = e.id;
            option.textContent = e.fullName;

            $('engineerSelect').appendChild(option);
        });

        $('engineerRows')
            .querySelectorAll('[data-id]')
            .forEach(b => {
                b.addEventListener('click', () => {
                    selectEngineer(b.dataset.id);
                });
            });

        const quotas = await Promise.all(
            engineers.map(e =>
                api(`/api/engineers/${e.id}/quota`).catch(() => null)
            )
        );

        const valid = quotas.filter(Boolean);

        const consumed = valid.reduce(
            (s, q) => s + Number(q.consumedTokens || 0),
            0
        );

        const remaining = valid.reduce(
            (s, q) => s + Number(q.remainingQuota || 0),
            0
        );

        const avg = valid.length
            ? valid.reduce(
            (s, q) => s + Number(q.usagePercentage || 0),
            0
        ) / valid.length
            : 0;

        $('consumedTotal').textContent = number(consumed);
        $('remainingTotal').textContent = number(remaining);
        $('averageUsage').textContent = percent(avg);

        if (
            selectedEngineerId &&
            engineers.some(e => String(e.id) === String(selectedEngineerId))
        ) {
            await selectEngineer(selectedEngineerId, false);
        } else if (engineers.length) {
            await selectEngineer(engineers[0].id, false);
        }

    } catch (err) {
        showNotice(
            `Impossible de charger le dashboard. Vérifiez que PromptPulse tourne sur localhost:8080. ${err.message}`
        );

        $('engineerRows').innerHTML =
            '<tr><td colspan="5" class="empty">API indisponible</td></tr>';
    }
}

// =========================
// DETAILS QUOTA
// =========================

async function selectEngineer(id, changeSelect = true) {
    selectedEngineerId = String(id);

    if (changeSelect) {
        $('engineerSelect').value = id;
    }

    const engineer = engineers.find(
        e => String(e.id) === String(id)
    );

    if (!engineer) return;

    $('quotaContent').innerHTML =
        '<div class="quota-empty">Chargement du quota…</div>';

    try {
        const q = await api(`/api/engineers/${id}/quota`);

        const pct = Math.max(
            0,
            Math.min(100, Number(q.usagePercentage || 0))
        );

        $('quotaContent').innerHTML = `
      <div class="quota-detail">

        <div class="ring" style="--pct:${pct}%">
          <span>
            ${percent(pct)}
            <small>utilisé</small>
          </span>
        </div>

        <div class="quota-lines">

          <div class="quota-line">
            <span>Ingénieur</span>
            <strong>${escapeHtml(engineer.fullName)}</strong>
          </div>

          <div class="quota-line">
            <span>Tokens consommés</span>
            <strong>${number(q.consumedTokens)}</strong>
          </div>

          <div class="quota-line">
            <span>Quota restant</span>
            <strong>${number(q.remainingQuota)}</strong>
          </div>

          <div class="quota-line">
            <span>Quota mensuel</span>
            <strong>${number(engineer.monthlyTokenLimit)}</strong>
          </div>

          <div>
            <span class="quota-status">
              ${escapeHtml(q.status || 'Statut inconnu')}
            </span>
          </div>

        </div>
      </div>
    `;

    } catch (err) {
        $('quotaContent').innerHTML =
            '<div class="quota-empty">Impossible de charger le quota.</div>';
    }
}

// =========================
// SECURITE HTML
// =========================

function escapeHtml(value) {
    return String(value ?? '').replace(/[&<>"']/g, c => ({
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#39;'
    }[c]));
}

// =========================
// CHAT
// =========================

function addMessage(text, role) {
    const row = document.createElement('div');
    row.className = `message ${role}`;

    const avatar = document.createElement('div');
    avatar.className = 'message-avatar';
    avatar.textContent = role === 'user' ? 'AP' : '✦';

    const bubble = document.createElement('div');
    bubble.className = 'bubble';
    bubble.textContent = text;

    row.append(avatar, bubble);

    $('messages').appendChild(row);
    $('messages').scrollTop = $('messages').scrollHeight;

    return bubble;
}

// =========================
// CHATBOT AVEC STREAMING SSE
// =========================

async function askAI(question) {
    if (!question.trim()) return;

    addMessage(question, 'user');

    // Créer la bulle avant de recevoir la réponse
    const bubble = addMessage('', 'assistant');

    $('chatStatus').textContent = 'L’assistant écrit en direct…';
    $('sendBtn').disabled = true;

    try {
        const params = new URLSearchParams({
            question: question,
            conversationId: conversationId
        });

        // Appel de l'endpoint streaming
        const response = await fetch(
            `/api/ai/stream?${params.toString()}`
        );

        if (!response.ok) {
            throw new Error(
                `${response.status} ${response.statusText}`
            );
        }

        if (!response.body) {
            throw new Error('Le flux de réponse est indisponible.');
        }

        const reader = response.body.getReader();
        const decoder = new TextDecoder();

        const contentType =
            response.headers.get('content-type') || '';

        const isSSE = contentType.includes('text/event-stream');

        let buffer = '';

        function displayText(text) {
            if (!text || text === '[DONE]') return;

            bubble.textContent += text;

            $('messages').scrollTop =
                $('messages').scrollHeight;
        }

        function processSSELine(line) {
            if (line.startsWith('data:')) {
                const data = line.substring(5).trimStart();

                if (data === '[DONE]') return;

                displayText(data);
            }
        }

        while (true) {
            const { value, done } = await reader.read();

            if (done) break;

            const chunk = decoder.decode(value, {
                stream: true
            });

            if (!isSSE) {
                // Flux texte classique
                displayText(chunk);
                continue;
            }

            // Flux SSE : les données peuvent arriver
            // coupées au milieu d'une ligne
            buffer += chunk;

            const lines = buffer.split('\n');

            buffer = lines.pop() || '';

            for (const line of lines) {
                processSSELine(line);
            }
        }

        // Traiter le dernier morceau éventuellement incomplet
        buffer += decoder.decode();

        if (buffer.trim()) {
            processSSELine(buffer);
        }

        if (!bubble.textContent.trim()) {
            bubble.textContent =
                'La réponse du serveur est vide.';
        }

        $('chatStatus').textContent =
            'Réponse reçue · Conversation mémorisée';

    } catch (err) {
        bubble.textContent =
            `Erreur de connexion à l’assistant : ${err.message}`;

        $('chatStatus').textContent = 'Erreur API IA';

    } finally {
        $('sendBtn').disabled = false;
        $('questionInput').focus();
    }
}

// =========================
// EVENEMENTS CHAT
// =========================

$('chatForm').addEventListener('submit', e => {
    e.preventDefault();

    const q = $('questionInput').value.trim();

    $('questionInput').value = '';

    askAI(q);
});

$('questionInput').addEventListener('keydown', e => {
    if (e.key === 'Enter' && !e.shiftKey) {
        e.preventDefault();
        $('chatForm').requestSubmit();
    }
});

// Boutons de suggestion
document.querySelectorAll('.suggestion').forEach(b => {
    b.addEventListener('click', () => {
        askAI(b.dataset.question);
    });
});

// =========================
// EVENEMENTS DASHBOARD
// =========================

$('engineerSelect').addEventListener('change', e => {
    if (e.target.value) {
        selectEngineer(e.target.value);
    }
});

$('refreshBtn').addEventListener('click', loadDashboard);

// =========================
// INITIALISATION
// =========================

loadDashboard();
