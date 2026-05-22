<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<meta name="theme-color" content="#08080f">
<title>성경 검색 PPT</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css?v=5">
</head>
<body>

<header>
  <span class="logo">✝ 성경 검색 PPT</span>
  <div class="header-right">
    <button class="icon-btn" id="exBtn" onclick="togglePanel('ex')" title="예시">💡</button>
    <button class="icon-btn" onclick="togglePanel('memo')" title="메모">📝</button>
    <button class="icon-btn settings-btn" onclick="togglePanel('settings')" title="설정">⚙️</button>
  </div>
</header>

<div class="search-bar">
  <div class="search-wrap">
    <span class="search-icon">🔍</span>
    <input type="text" id="search-input"
      placeholder="에 1:1-10, 창 1:1, 시 23:1-6, 롬 8:28..."
      autocomplete="off" autocorrect="off" autocapitalize="off" spellcheck="false"
      inputmode="search" enterkeyhint="search"
      aria-label="성경 구절 검색"/>
  </div>
  <div class="ver-toggle">
    <button class="ver-btn active" id="verBtnkrv" onclick="setVersion('krv',this)">개역</button>
    <button class="ver-btn" id="verBtnnkv" onclick="setVersion('nkv',this)">새번역</button>
  </div>
  <button class="search-btn" onclick="doSearch()">검색</button>
</div>

<div class="desktop-layout">

  <!-- Desktop 사이드바 -->
  <aside class="desktop" id="desktopSidebar">
    <div>
      <div class="section-label">번역본</div>
      <div class="version-grid">
        <button class="version-btn active" data-version="krv" onclick="setVersion('krv',this)">
          <span class="vdot"></span>개역개정 4판
        </button>
        <button class="version-btn" data-version="nkv" onclick="setVersion('nkv',this)">
          <span class="vdot"></span>새번역성경
        </button>
      </div>
    </div>
    <div>
      <div class="section-label">번역 표시</div>
      <div class="version-grid" style="margin-bottom:0">
        <button class="version-btn" id="sideEsv" onclick="toggleTrans('esv')">
          <span class="vdot" id="dotEsv"></span>ESV (영문)
        </button>
        <button class="version-btn" id="sideTb" onclick="toggleTrans('tb')">
          <span class="vdot" id="dotTb"></span>MY (인도네시아어)
        </button>
      </div>
    </div>
    <div>
      <div class="section-label">검색 예시</div>
      <div class="tag-wrap" id="desktopTags"></div>
    </div>
  </aside>

  <!-- 결과 영역 -->
  <div id="main-scroll">
    <div id="resultsArea">
      <div class="status-box">
        <div class="status-icon">📖</div>
        <div class="status-title">성경 구절 검색</div>
        <div class="status-sub">검색창에 구절을 입력하거나<br>💡 버튼으로 예시를 눌러보세요<br>
          <span style="font-size:11px;color:#555">개역개정4판 · 새번역성경</span></div>
      </div>
    </div>
  </div>
</div>

<!-- 하단 바 -->
<div class="bottom-bar">
  <div class="mode-btns">
    <button class="mode-btn active" id="opt1" onclick="setVerseMode(1)">1절</button>
    <button class="mode-btn" id="opt2" onclick="setVerseMode(2)">2절</button>
  </div>
  <button class="ppt-btn" id="pptBtn" onclick="generatePPT()" disabled>
    ⬇ PPT 다운로드
  </button>
  <div class="trans-btns">
    <button class="mode-btn" id="barEsv" onclick="toggleTrans('esv')" title="ESV 영문">
      <span class="vdot" id="barDotEsv"></span>ESV
    </button>
    <button class="mode-btn" id="barTb" onclick="toggleTrans('tb')" title="MY 인도네시아어">
      <span class="vdot" id="barDotTb"></span>MY
    </button>
  </div>
  <button class="mode-btn" id="txt-export-btn" onclick="openTxtModal()"
          title="텍스트 내보내기" style="width:46px;font-size:19px;flex-shrink:0;">📋</button>
</div>

<!-- 패널 오버레이 -->
<div class="panel-overlay" id="overlay" onclick="closePanel()"></div>

<!-- 예시 패널 -->
<div class="panel" id="panelEx">
  <div class="panel-handle"></div>
  <div class="panel-title">검색 예시 (탭하면 바로 검색)</div>
  <div class="panel-body">
    <div class="tag-wrap" id="mobileTags"></div>
  </div>
</div>

<!-- 설정 패널 -->
<div class="panel" id="panelSettings">
  <div class="panel-handle"></div>
  <div class="panel-title">설정</div>
  <div class="panel-body">
    <div class="section-label">번역본</div>
    <div class="version-grid">
      <button class="version-btn active" data-version="krv" onclick="setVersion('krv',this)">
        <span class="vdot"></span>개역개정 4판
      </button>
      <button class="version-btn" data-version="nkv" onclick="setVersion('nkv',this)">
        <span class="vdot"></span>새번역성경
      </button>
    </div>
    <div class="section-label">번역 표시</div>
    <div class="version-grid" style="margin-bottom:0">
      <button class="version-btn" id="panelEsv" onclick="toggleTrans('esv')">
        <span class="vdot" id="panelDotEsv"></span>ESV (영문)
      </button>
      <button class="version-btn" id="panelTb" onclick="toggleTrans('tb')">
        <span class="vdot" id="panelDotTb"></span>MY (인도네시아어)
      </button>
    </div>
  </div>
</div>

<!-- 메모 패널 -->
<div class="panel" id="panelMemo" style="max-height:85vh">
  <div class="panel-handle"></div>
  <div class="panel-title">메모 관리</div>
  <div class="panel-body" style="display:flex;flex-direction:column;gap:14px">

    <!-- 메모 추가 -->
    <div>
      <div class="section-label">메모 추가</div>
      <div style="font-size:12px;color:var(--muted);margin-bottom:6px" id="memoRefLabel">
        구절을 먼저 검색하세요
      </div>
      <textarea id="memoContent" rows="4"
        placeholder="이 구절에 대한 메모를 입력하세요..."
        style="width:100%;background:var(--bg);border:1.5px solid var(--border);color:var(--text);
               border-radius:10px;padding:10px;font-size:14px;resize:vertical;
               font-family:var(--font);outline:none;box-sizing:border-box"></textarea>
      <button onclick="saveMemo()"
        style="margin-top:8px;width:100%;height:42px;background:var(--accent);color:#fff;
               border:none;border-radius:10px;font-size:14px;font-weight:700;cursor:pointer">
        저장
      </button>
    </div>

    <!-- 저장된 메모 목록 -->
    <div>
      <div class="section-label" style="display:flex;justify-content:space-between">
        <span>저장된 메모</span>
        <button onclick="loadAllMemos()"
          style="background:none;border:none;color:var(--accent2);font-size:12px;cursor:pointer">
          새로고침
        </button>
      </div>
      <div id="memoList" style="display:flex;flex-direction:column;gap:8px"></div>
    </div>
  </div>
</div>

<!-- 텍스트 내보내기 모달 -->
<div id="txt-modal-overlay">
  <div id="txt-modal">
    <div class="txt-modal-title">텍스트 내보내기</div>
    <pre id="txt-preview"></pre>
    <div class="txt-action-btns">
      <button class="txt-copy-btn" id="txt-copy-btn" onclick="copyTxt()">📋 복사</button>
      <button class="txt-dl-btn" onclick="downloadTxt()">⬇ 저장</button>
    </div>
    <button class="txt-close-btn" onclick="closeTxtModal()">닫기</button>
  </div>
</div>

<script src="${pageContext.request.contextPath}/static/js/app.js?v=5"></script>
</body>
</html>
