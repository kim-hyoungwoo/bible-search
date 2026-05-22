/* ── 상태 ── */
let currentVerses   = [];
let currentLabel    = '';
let currentVersionLabel = '개역개정4판';
let currentVersion  = 'krv';
let versesPerSlide  = 1;
let showEsv = false;
let showTb  = false;

/* ── 예시 태그 ── */
const EXAMPLES = [
  '에 1:1-10','창 1:1-5','창세기 1:1','시 23:1-6','시편 23편',
  '요 3:16','요한복음 3:16-17','롬 8:28-39','고전 13:1-13',
  '빌 4:4-7','마 5:3-12','마 6:9-13','에스더 4:14',
  '히 11:1','계 21:1-4','사 40:28-31','렘 29:11','잠 3:5-6',
];

function buildTags(container) {
  if (!container) return;
  container.innerHTML = EXAMPLES
    .map(e => `<span class="tag" onclick="setEx('${e}')">${e}</span>`)
    .join('');
}
buildTags(document.getElementById('mobileTags'));
buildTags(document.getElementById('desktopTags'));

/* ── 검색창 이벤트 ── */
const searchInput = document.getElementById('search-input');
searchInput.addEventListener('keydown', e => {
  if (e.key === 'Enter') { e.preventDefault(); searchInput.blur(); doSearch(); }
});

/* ── 검색 (Java API 호출) ── */
async function doSearch() {
  const q = searchInput.value.trim();
  if (!q) return;

  showLoading('📖 ' + q + ' 조회 중...');

  try {
    const res = await fetch(`/api/search?q=${encodeURIComponent(q)}&ver=${currentVersion}`);
    const data = await res.json();

    if (data.error) { showError(data.error); return; }

    currentVerses       = data.verses;
    currentLabel        = data.label;
    currentVersionLabel = data.versionLabel;
    renderResults();
    document.getElementById('pptBtn').disabled = false;
    searchInput.blur();

    // 이 구절에 메모가 있으면 표시
    checkMemoForLabel(data.label);
  } catch (e) {
    showError('서버 연결에 실패했습니다. 서버가 실행 중인지 확인하세요.');
  }
}

/* ── 결과 렌더링 ── */
function buildSlides() {
  const out = [];
  for (let i = 0; i < currentVerses.length; i += versesPerSlide) {
    const vLabel = currentVersion === 'nkv'
      ? '[새번역 ' + currentLabel + ']'
      : '[' + currentLabel + ']';
    out.push({ label: vLabel, verses: currentVerses.slice(i, i + versesPerSlide) });
  }
  return out;
}

function renderResults() {
  const slides = buildSlides();
  let h = '';

  h += '<div class="results-header">';
  h += '<span class="range-label">📖 ' + currentLabel + '</span>';
  h += '<span class="verse-count">' + currentVerses.length + '절</span>';
  h += '</div>';

  h += '<div class="verses-list">';
  for (const v of currentVerses) {
    h += '<div class="verse-row">';
    h += '<span class="verse-num">' + v.verse + '</span>';
    h += '<span class="verse-text">' + escHtml(v.text) + '</span>';
    h += '</div>';
    if (showEsv) {
      h += '<div class="verse-trans">';
      h += '<span class="verse-trans-label esv-label">ESV</span>';
      h += '<span class="verse-trans-text">' + escHtml(v.esv || '(번역 없음)') + '</span>';
      h += '</div>';
    }
    if (showTb) {
      h += '<div class="verse-trans">';
      h += '<span class="verse-trans-label tb-label">MY</span>';
      h += '<span class="verse-trans-text">' + escHtml(v.tb || '(번역 없음)') + '</span>';
      h += '</div>';
    }
  }
  h += '</div>';

  // PPT 미리보기
  h += '<div class="preview-section">';
  h += '<div class="preview-label">PPT 미리보기 · ' + versesPerSlide + '절씩 · ' + slides.length + '슬라이드</div>';
  h += '<div class="slides-scroll">';
  for (const s of slides.slice(0, 10)) {
    h += '<div class="slide-card"><div class="slide-header">' + escHtml(s.label) + '</div>';
    for (let i = 0; i < s.verses.length; i++) {
      const v = s.verses[i];
      if (i > 0) h += '<div class="slide-divider"></div>';
      h += '<div class="slide-vnum">' + v.verse + '</div>';
      h += '<div class="slide-vtext">' + escHtml(v.text) + '</div>';
    }
    h += '</div>';
  }
  if (slides.length > 10) {
    h += '<div style="display:flex;align-items:center;color:var(--muted);font-size:12px;padding:0 8px;white-space:nowrap">+'
      + (slides.length - 10) + '개</div>';
  }
  h += '</div></div>';

  document.getElementById('resultsArea').innerHTML = h;
  document.getElementById('pptBtn').disabled = false;
}

/* ── 로딩/에러 ── */
function showLoading(msg) {
  document.getElementById('resultsArea').innerHTML =
    '<div class="status-box">'
    + '<div style="width:32px;height:32px;border:3px solid #252540;border-top-color:#7c6fff;'
    + 'border-radius:50%;animation:spin .8s linear infinite"></div>'
    + '<div class="status-title">' + escHtml(msg) + '</div></div>';
  document.getElementById('pptBtn').disabled = true;
}
function showError(msg) {
  document.getElementById('resultsArea').innerHTML =
    '<div class="error-box">⚠️ ' + msg + '</div>';
  document.getElementById('pptBtn').disabled = true;
}

/* ── 번역 표시 토글 ── */
function toggleTrans(type) {
  if (type === 'esv') showEsv = !showEsv;
  else               showTb  = !showTb;

  syncTransButtons();
  if (currentVerses.length) renderResults();
}

function syncTransButtons() {
  ['sideEsv','panelEsv','barEsv'].forEach(id => {
    const el = document.getElementById(id);
    if (el) el.classList.toggle('active', showEsv);
  });
  ['sideTb','panelTb','barTb'].forEach(id => {
    const el = document.getElementById(id);
    if (el) el.classList.toggle('active', showTb);
  });
  ['dotEsv','panelDotEsv','barDotEsv'].forEach(id => {
    const el = document.getElementById(id);
    if (el) el.style.background = showEsv ? 'var(--gold)' : '';
  });
  ['dotTb','panelDotTb','barDotTb'].forEach(id => {
    const el = document.getElementById(id);
    if (el) el.style.background = showTb ? '#90d090' : '';
  });
}

/* ── 번역본 전환 ── */
function setVersion(ver, btnEl) {
  currentVersion = ver;
  document.querySelectorAll('.version-btn[data-version]').forEach(b =>
    b.classList.toggle('active', b.dataset.version === ver));
  document.querySelectorAll('.ver-btn').forEach(b =>
    b.classList.toggle('active', b.id === 'verBtn' + ver));
  if (currentVerses.length) doSearch();
}

/* ── 슬라이드 절 수 ── */
function setVerseMode(n) {
  versesPerSlide = n;
  document.getElementById('opt1').classList.toggle('active', n === 1);
  document.getElementById('opt2').classList.toggle('active', n === 2);
  if (currentVerses.length) renderResults();
}

/* ── PPT 다운로드 (서버 생성) ── */
async function generatePPT() {
  if (!currentVerses.length) return;
  const btn = document.getElementById('pptBtn');
  btn.disabled = true;
  btn.textContent = '⏳ 생성 중...';

  try {
    const res = await fetch('/api/ppt', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        verses: currentVerses,
        label: currentLabel,
        versionLabel: currentVersionLabel,
        versesPerSlide: versesPerSlide,
        showEsv: showEsv,
        showTb: showTb,
      }),
    });
    if (!res.ok) throw new Error('서버 오류 ' + res.status);

    const blob = await res.blob();
    const url  = URL.createObjectURL(blob);
    const a    = document.createElement('a');
    a.href     = url;
    a.download = currentLabel + '.pptx';
    document.body.appendChild(a);
    a.click();
    setTimeout(() => { document.body.removeChild(a); URL.revokeObjectURL(url); }, 1000);
  } catch (e) {
    alert('PPT 생성 실패: ' + e.message);
  } finally {
    btn.disabled = false;
    btn.innerHTML = '⬇ PPT 다운로드';
  }
}

/* ── 텍스트 내보내기 (클라이언트 빌드) ── */
function buildTxtContent() {
  if (!currentVerses.length) return '';
  const lines = ['[ ' + currentVersionLabel + '  ' + currentLabel + ' ]', ''];
  for (const v of currentVerses) {
    lines.push(String(v.verse).padStart(3) + '  ' + v.text);
  }
  return lines.join('\n').trim();
}

function openTxtModal() {
  if (!currentVerses.length) { alert('먼저 성경 구절을 검색해 주세요.'); return; }
  document.getElementById('txt-preview').textContent = buildTxtContent();
  document.getElementById('txt-modal-overlay').classList.add('open');
}
function closeTxtModal() {
  document.getElementById('txt-modal-overlay').classList.remove('open');
  const btn = document.getElementById('txt-copy-btn');
  if (btn) { btn.textContent = '📋 복사'; btn.style.background = ''; }
}

async function copyTxt() {
  const txt = buildTxtContent();
  const btn = document.getElementById('txt-copy-btn');
  try {
    await navigator.clipboard.writeText(txt);
  } catch {
    const ta = document.createElement('textarea');
    ta.value = txt; ta.style.cssText = 'position:fixed;opacity:0';
    document.body.appendChild(ta); ta.select(); document.execCommand('copy');
    document.body.removeChild(ta);
  }
  btn.textContent = '✅ 복사됨!';
  btn.style.background = 'rgba(47,160,132,.3)';
  setTimeout(() => { btn.textContent = '📋 복사'; btn.style.background = ''; }, 2000);
}

async function downloadTxt() {
  if (!currentVerses.length) return;
  try {
    const res = await fetch('/api/txt', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        verses: currentVerses,
        label: currentLabel,
        versionLabel: currentVersionLabel,
      }),
    });
    const blob = await res.blob();
    const url  = URL.createObjectURL(blob);
    const a    = document.createElement('a');
    a.href = url; a.download = currentLabel + '.txt';
    document.body.appendChild(a); a.click();
    setTimeout(() => { document.body.removeChild(a); URL.revokeObjectURL(url); }, 1000);
  } catch (e) {
    alert('다운로드 실패: ' + e.message);
  }
}

/* ── 패널 ── */
let currentPanel = null;
function togglePanel(name) {
  const idMap = { ex: 'panelEx', settings: 'panelSettings', memo: 'panelMemo' };
  const id = idMap[name];
  if (!id) return;
  if (currentPanel === id) { closePanel(); return; }
  closePanel();
  currentPanel = id;
  document.getElementById('overlay').classList.add('open');
  document.getElementById(id).classList.add('open');
  if (name === 'memo') {
    updateMemoRefLabel();
    loadAllMemos();
  }
}
function closePanel() {
  if (!currentPanel) return;
  document.getElementById('overlay').classList.remove('open');
  document.getElementById(currentPanel).classList.remove('open');
  currentPanel = null;
}
function setEx(text) {
  searchInput.value = text;
  closePanel();
  doSearch();
}

/* ── 메모 ── */
function updateMemoRefLabel() {
  const el = document.getElementById('memoRefLabel');
  if (el) el.textContent = currentLabel ? '구절: ' + currentLabel : '구절을 먼저 검색하세요';
}

async function checkMemoForLabel(label) {
  try {
    const res = await fetch('/api/memo?ref=' + encodeURIComponent(label));
    const data = await res.json();
    if (data.found) {
      const area = document.getElementById('resultsArea');
      const notice = document.createElement('div');
      notice.style.cssText = 'margin:0 16px 8px;padding:10px 14px;background:rgba(124,111,255,.1);' +
        'border:1px solid rgba(124,111,255,.25);border-radius:10px;font-size:13px;color:var(--accent2)';
      notice.innerHTML = '📝 <strong>메모</strong>  ' + escHtml(data.createdAt)
        + '<br><span style="color:var(--text)">' + escHtml(data.content) + '</span>';
      area.insertBefore(notice, area.firstChild);
    }
  } catch { /* 무시 */ }
}

async function saveMemo() {
  if (!currentLabel) { alert('구절을 먼저 검색하세요.'); return; }
  const content = document.getElementById('memoContent').value.trim();
  if (!content) { alert('메모 내용을 입력하세요.'); return; }

  await fetch('/api/memo', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ ref: currentLabel, content }),
  });
  document.getElementById('memoContent').value = '';
  loadAllMemos();
}

async function loadAllMemos() {
  const list = document.getElementById('memoList');
  if (!list) return;
  list.innerHTML = '<div style="color:var(--muted);font-size:12px">로딩 중...</div>';

  try {
    const res  = await fetch('/api/memo/all');
    const data = await res.json();
    const entries = Object.entries(data);

    if (entries.length === 0) {
      list.innerHTML = '<div style="color:var(--muted);font-size:12px">저장된 메모가 없습니다.</div>';
      return;
    }

    list.innerHTML = entries.map(([ref, m]) => `
      <div class="memo-card">
        <div class="memo-card-ref">📖 ${escHtml(ref)}</div>
        <div class="memo-card-content">${escHtml(m.content)}</div>
        <div class="memo-card-footer">
          <span class="memo-card-date">${escHtml(m.createdAt)}</span>
          <button class="memo-del-btn" onclick="deleteMemo('${escAttr(ref)}')">삭제</button>
        </div>
      </div>
    `).join('');
  } catch {
    list.innerHTML = '<div style="color:var(--danger);font-size:12px">불러오기 실패</div>';
  }
}

async function deleteMemo(ref) {
  if (!confirm(ref + ' 메모를 삭제하시겠습니까?')) return;
  await fetch('/api/memo?ref=' + encodeURIComponent(ref), { method: 'DELETE' });
  loadAllMemos();
}

/* ── 유틸 ── */
function escHtml(s) {
  if (!s) return '';
  return String(s)
    .replace(/&/g, '&amp;').replace(/</g, '&lt;')
    .replace(/>/g, '&gt;').replace(/"/g, '&quot;');
}
function escAttr(s) {
  return String(s || '').replace(/'/g, "\\'");
}
