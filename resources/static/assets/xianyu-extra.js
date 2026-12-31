/* 闲鱼助手 X 增强脚本（by zeroxv）：发货记录页内批量工具条 + 鱼小铺批量上下架 + 自动发货搜索筛选 + 发货小尾巴
 * 保留的增强：同步确认状态（买家确认收货才算已确认）/ 一键好评 / 提醒收货 / 发货后自动提醒收货 / 评价卡片自动好评
 * r24 改进：
 *  - 预览(dryRun)改为统计实际可提交数并显示失败原因
 *  - 分页使用后端 hasMore，展示 totalCount，增加搜索框、状态筛选 tab、强制刷新按钮
 *  - 重上架筛选口径与后端一致（默认 -2,-12,-3,-4；另提供仅普通下架 / 仅违规 / 含不可恢复 tab）
 *  - 实际执行走异步任务 + 进度轮询，避免 HTTP 超时
 *  - 支持多账号下拉切换、HTTP 401 登录过期提示、Escape 关弹窗、自定义确认框、窄化 MutationObserver
 */
(function () {
  'use strict';
  if (window.__XY_ENHANCE__) return;
  window.__XY_ENHANCE__ = true;

  var DEFAULT_FEEDBACK = '感谢亲的支持，宝贝已签收，祝使用愉快，欢迎下次光临！';
  var TOKEN_KEY = 'xianyu_auth_token';
  var RELIST_PAGE_SIZE = 20;
  var RELIST_FILTERS = [
    { key: 'relistable', label: '可尝试上架', status: '-2,-12,-3,-4' },
    { key: 'offline', label: '普通下架', status: '-2,-12' },
    { key: 'violation', label: '违规', status: '-3,-4' },
    { key: 'all', label: '全部非在售', status: '-2,-12,-3,-4,-9,-11' }
  ];

  var state = {
    accounts: [],
    accountId: null,
    feedback: '',
    autoRemind: false,
    autoRateOnCard: true,
    delayMinutes: 30,
    settingsLoaded: false,
    busy: false,
    relistItems: [],
    relistSelected: {},
    relistPage: 1,
    relistTotal: 0,
    relistHasMore: false,
    relistTruncated: false,
    relistMode: 'relist',
    relistFilter: '-2,-12,-3,-4',
    relistKeyword: '',
    relistPollTimer: null,
    relistSearchTimer: null
  };

  /* ---------------- 基础工具 ---------------- */

  function token() {
    try { return localStorage.getItem(TOKEN_KEY) || ''; } catch (e) { return ''; }
  }

  function post(path, body) {
    return fetch(path, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', 'Authorization': 'Bearer ' + token() },
      body: JSON.stringify(body || {})
    }).then(function (r) {
      if (r.status === 401) {
        throw new Error('登录已过期，请刷新页面重新登录');
      }
      return r.text().then(function (txt) {
        var data = null;
        try { data = txt ? JSON.parse(txt) : null; } catch (e) { }
        if (!r.ok) {
          throw new Error((data && (data.message || data.msg)) || ('请求失败（HTTP ' + r.status + '）'));
        }
        if (data && data.code === 401) {
          throw new Error(data.msg || '登录已过期，请刷新页面重新登录');
        }
        return data;
      });
    });
  }

  function api(path, body) { return post('/api/order' + path, body); }
  function relistApi(path, body) { return post('/api/relist' + path, body); }

  function toast(msg, isError) {
    var el = document.getElementById('xy-toast');
    if (!el) {
      el = document.createElement('div');
      el.id = 'xy-toast';
      el.style.cssText = 'position:fixed;left:50%;bottom:48px;transform:translateX(-50%);z-index:100001;' +
        'padding:10px 18px;border-radius:12px;font-size:13px;font-weight:500;line-height:1.5;max-width:72vw;' +
        'box-shadow:0 10px 30px rgba(0,0,0,.18);transition:opacity .25s;backdrop-filter:blur(18px);pointer-events:none;';
      document.body.appendChild(el);
    }
    el.style.background = isError ? 'rgba(255,59,48,.94)' : 'rgba(28,28,30,.9)';
    el.style.color = '#fff';
    el.textContent = msg;
    el.style.opacity = '1';
    clearTimeout(el.__timer);
    el.__timer = setTimeout(function () { el.style.opacity = '0'; }, 4500);
  }

  function confirmDialog(title, message, confirmLabel) {
    injectStyle();
    return new Promise(function (resolve) {
      var mask = document.createElement('div');
      mask.className = 'xy-mask';
      mask.style.zIndex = '100000';
      mask.innerHTML = [
        '<div class="xy-modal" role="dialog" aria-label="' + escapeHtml(title) + '" style="width:min(440px,90vw);">',
        '  <div class="xy-modal__head">',
        '    <div class="xy-modal__title">' + escapeHtml(title) + '</div>',
        '    <button class="xy-modal__close" data-cf="0">×</button>',
        '  </div>',
        '  <div class="xy-modal__body" style="padding:18px 20px;font-size:13px;line-height:1.65;color:#1c1c1e;white-space:pre-wrap;">' + escapeHtml(message) + '</div>',
        '  <div class="xy-modal__foot" style="justify-content:flex-end;">',
        '    <button class="btn btn--secondary" data-cf="0">取消</button>',
        '    <button class="btn btn--primary" data-cf="1">' + escapeHtml(confirmLabel || '确认') + '</button>',
        '  </div>',
        '</div>'
      ].join('');
      document.body.appendChild(mask);
      function finish(ok) {
        if (mask.parentNode) mask.parentNode.removeChild(mask);
        resolve(!!ok);
      }
      mask.addEventListener('click', function (e) {
        if (e.target === mask) { finish(false); return; }
        var cf = e.target.getAttribute('data-cf');
        if (cf === '1') finish(true);
        else if (cf === '0') finish(false);
      });
    });
  }

  function ensureAccount() {
    if (state.accountId) return Promise.resolve(state.accountId);
    return post('/api/account/list', {}).then(function (res) {
      var accounts = (res && res.data && res.data.accounts) || [];
      if (!accounts.length) throw new Error('没有可用账号，请先在闲鱼助手 X 里登录账号');
      state.accounts = accounts;
      state.accountId = accounts[0].id;
      renderAccountSelect();
      return state.accountId;
    });
  }

  /* ---------------- 样式 ---------------- */

  function injectStyle() {
    if (document.getElementById('xy-enhance-style')) return;
    var css = document.createElement('style');
    css.id = 'xy-enhance-style';
    css.textContent = [
      '.xy-bar{display:flex;align-items:center;gap:8px;flex-wrap:wrap;',
      'margin-bottom:12px;padding:8px 10px;border-radius:16px;',
      'background:var(--d-surface,rgba(255,255,255,.55));border:1px solid var(--d-border,rgba(255,255,255,.75));',
      'box-shadow:0 6px 20px rgba(0,0,0,.05);backdrop-filter:blur(20px) saturate(1.6);}',
      '.xy-bar__label{font-size:12px;font-weight:600;letter-spacing:.02em;color:var(--d-text-tertiary,rgba(28,28,30,.5));padding-right:2px;}',
      '.xy-bar__sep{width:1px;height:20px;background:rgba(60,60,67,.12);margin:0 2px;}',
      '.xy-bar .btn{height:32px;padding:0 12px;font-size:12.5px;}',
      '.xy-bar .btn[disabled]{opacity:.55;cursor:default;}',
      '.xy-bar__hint{font-size:11.5px;color:var(--d-text-tertiary,rgba(28,28,30,.45));}',
      '.xy-input{height:32px;padding:0 10px;font-size:12.5px;color:var(--d-text-primary,#1c1c1e);',
      'background:rgba(255,255,255,.6);border:1px solid rgba(60,60,67,.18);border-radius:9px;outline:none;',
      'font-family:inherit;transition:border-color .18s;}',
      '.xy-input:focus{border-color:#0a84ff80;}',
      '.xy-input--text{width:220px;}',
      '.xy-input--num{width:64px;text-align:center;}',
      '.xy-select{height:32px;padding:0 8px;font-size:12.5px;border-radius:9px;border:1px solid rgba(60,60,67,.18);background:rgba(255,255,255,.7);color:#1c1c1e;font-family:inherit;}',
      '.xy-switch{display:inline-flex;align-items:center;gap:8px;font-size:12.5px;color:var(--d-text-secondary,rgba(28,28,30,.6));cursor:pointer;user-select:none;}',
      '.xy-switch__track{position:relative;width:38px;height:22px;border-radius:11px;background:rgba(120,120,128,.28);transition:background .2s;}',
      '.xy-switch__track:after{content:"";position:absolute;top:2px;left:2px;width:18px;height:18px;border-radius:50%;',
      'background:#fff;box-shadow:0 1px 3px rgba(0,0,0,.25);transition:transform .2s;}',
      '.xy-switch--on .xy-switch__track{background:#34c759;}',
      '.xy-switch--on .xy-switch__track:after{transform:translateX(16px);}',
      '.xy-mask{position:fixed;inset:0;z-index:99998;background:rgba(0,0,0,.32);display:flex;align-items:center;justify-content:center;backdrop-filter:blur(3px);}',
      '.xy-modal{width:min(880px,93vw);max-height:85vh;display:flex;flex-direction:column;border-radius:20px;overflow:hidden;',
      'background:#fff;box-shadow:0 24px 60px rgba(0,0,0,.28);}',
      '.xy-modal__head{display:flex;align-items:center;justify-content:space-between;gap:10px;padding:14px 20px;',
      'border-bottom:1px solid rgba(60,60,67,.1);}',
      '.xy-modal__title{font-size:15px;font-weight:600;color:#1c1c1e;}',
      '.xy-modal__close{border:0;background:transparent;font-size:20px;line-height:1;color:#8e8e93;cursor:pointer;}',
      '.xy-modal__tools{display:flex;align-items:center;gap:8px;flex-wrap:wrap;padding:10px 20px;border-bottom:1px solid rgba(60,60,67,.07);background:rgba(242,242,247,.55);}',
      '.xy-tab{height:28px;padding:0 11px;border-radius:999px;border:1px solid rgba(60,60,67,.14);background:#fff;color:#3a3a3c;font-size:12px;cursor:pointer;}',
      '.xy-tab--on{background:#0a84ff;border-color:#0a84ff;color:#fff;}',
      '.xy-modal__body{flex:1;overflow:auto;padding:8px 20px;}',
      '.xy-modal__foot{display:flex;align-items:center;gap:10px;flex-wrap:wrap;padding:12px 20px;border-top:1px solid rgba(60,60,67,.1);}',
      '.xy-modal__foot .btn{height:34px;}',
      '.xy-row{display:flex;align-items:center;gap:12px;padding:10px 0;border-bottom:1px solid rgba(60,60,67,.07);}',
      '.xy-row img{width:44px;height:44px;border-radius:8px;object-fit:cover;background:#f2f2f7;flex:0 0 auto;}',
      '.xy-row__main{flex:1;min-width:0;}',
      '.xy-row__title{font-size:13px;color:#1c1c1e;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;}',
      '.xy-row__meta{font-size:11.5px;color:#8e8e93;margin-top:3px;}',
      '.xy-badge{font-size:11px;padding:2px 8px;border-radius:999px;background:rgba(120,120,128,.14);color:#636366;flex:0 0 auto;}',
      '.xy-badge--off{background:rgba(255,149,0,.16);color:#c86a00;}',
      '.xy-badge--warn{background:rgba(255,59,48,.14);color:#c9342b;}',
      '.xy-badge--on{background:rgba(52,199,89,.16);color:#248a3d;}',
      '.xy-empty{padding:36px 0;text-align:center;color:#8e8e93;font-size:13px;}',
      '.xy-result{font-size:12px;color:#636366;}',
      '.xy-progress{font-size:12px;color:#0a84ff;font-weight:500;}',
      '.xy-textarea{width:100%;box-sizing:border-box;padding:8px 10px;font-size:12.5px;line-height:1.6;color:#1c1c1e;',
      'background:rgba(120,120,128,.06);border:1px solid rgba(120,120,128,.2);border-radius:10px;outline:none;resize:vertical;font-family:inherit;}',
      '.xy-textarea:focus{border-color:#0a84ff80;}',
      '.xy-tail-group{border:1px solid rgba(60,60,67,.12);border-radius:12px;padding:10px 12px;margin:10px 0;background:rgba(120,120,128,.04);}',
      '.xy-tail-group__top{display:flex;gap:8px;align-items:center;margin-bottom:8px;}',
      '.xy-tail-label{font-size:12px;font-weight:600;color:#3a3a3c;margin:12px 0 6px;}',
      '.xy-tail-hint{font-size:11.5px;color:#8e8e93;line-height:1.6;margin:0 0 8px;}',
      /* 自动发货商品列表搜索栏 */
      '.xy-ad-search{padding:8px 12px;border-bottom:.5px solid var(--d-border,rgba(255,255,255,.75));flex-shrink:0;}',
      '.xy-ad-search__box{position:relative;display:flex;align-items:center;}',
      '.xy-ad-search__icon{position:absolute;left:9px;width:14px;height:14px;color:var(--d-text-tertiary,rgba(28,28,30,.45));pointer-events:none;}',
      '.xy-ad-search__input{width:100%;box-sizing:border-box;height:32px;padding:0 28px 0 30px;font-size:12.5px;',
      'color:var(--d-text-primary,#1c1c1e);background:rgba(255,255,255,.68);',
      'border:1px solid rgba(60,60,67,.14);border-radius:10px;outline:none;font-family:inherit;',
      'transition:border-color .18s,background .18s,box-shadow .18s;}',
      '.xy-ad-search__input::placeholder{color:var(--d-text-tertiary,rgba(28,28,30,.42));}',
      '.xy-ad-search__input:focus{border-color:rgba(10,132,255,.65);background:rgba(255,255,255,.92);box-shadow:0 0 0 3px rgba(10,132,255,.12);}',
      '.xy-ad-search__clear{position:absolute;right:6px;width:20px;height:20px;border:0;border-radius:50%;',
      'background:rgba(120,120,128,.22);color:#fff;font-size:13px;line-height:1;cursor:pointer;display:none;',
      'align-items:center;justify-content:center;padding:0;}',
      '.xy-ad-search__clear:hover{background:rgba(120,120,128,.38);}',
      '.xy-ad-search__clear--show{display:flex;}',
      '.xy-ad-filters{display:flex;align-items:center;gap:5px;flex-wrap:wrap;margin-top:7px;}',
      '.xy-ad-chip{height:22px;padding:0 8px;border-radius:999px;border:1px solid rgba(60,60,67,.14);',
      'background:rgba(255,255,255,.55);color:#48484a;font-size:11.5px;line-height:20px;cursor:pointer;font-family:inherit;}',
      '.xy-ad-chip:hover{background:rgba(255,255,255,.9);}',
      '.xy-ad-chip--on{background:#0a84ff;border-color:#0a84ff;color:#fff;}',
      /* 自动发货右侧开关区防裁切自适应换行 */
      '.ad .ad__master-toggles{flex-wrap:wrap;gap:10px;}',
      '.ad .ad__master-toggle{min-width:170px;gap:8px;box-sizing:border-box;}',
      '.ad .ad__master-toggle .ad__toggle-label{white-space:nowrap;}',
      '.ad .ad__config-header{flex-wrap:wrap;row-gap:8px;}'
    ].join('');
    document.head.appendChild(css);
  }

  /* ---------------- 批量工具条 ---------------- */

  function buildBar() {
    var bar = document.createElement('div');
    bar.id = 'xy-enhance-bar';
    bar.className = 'xy-bar';

    bar.innerHTML = [
      '<span class="xy-bar__label">批量工具</span>',
      '<select class="xy-select" id="xy-account-select" style="display:none" title="切换账号"></select>',
      '<button class="btn btn--secondary" data-act="sync">同步确认状态</button>',
      '<button class="btn btn--secondary" data-act="rate">一键好评</button>',
      '<button class="btn btn--secondary" data-act="remind">提醒收货</button>',
      '<button class="btn btn--secondary" data-act="relist">批量重新上架</button>',
      '<button class="btn btn--secondary" data-act="downshelf">批量下架</button>',
      '<button class="btn btn--secondary" data-act="tail">发货小尾巴</button>',
      '<span class="xy-bar__sep"></span>',
      '<input class="xy-input xy-input--text" id="xy-feedback" placeholder="好评文案" />',
      '<span class="xy-bar__sep"></span>',
      '<label class="xy-switch" id="xy-remind-switch">',
      '  <span class="xy-switch__track"></span>',
      '  <span>发货后自动提醒收货</span>',
      '</label>',
      '<input class="xy-input xy-input--num" id="xy-remind-delay" type="number" min="0" max="1440" title="发货后延迟多少分钟提醒" />',
      '<span class="xy-bar__hint">分钟后</span>',
      '<span class="xy-bar__sep"></span>',
      '<label class="xy-switch" id="xy-autorate-switch" title="买家确认收货后收到评价提醒卡片时立刻自动好评">',
      '  <span class="xy-switch__track"></span>',
      '  <span>收到评价提醒自动好评</span>',
      '</label>'
    ].join('');

    bar.addEventListener('click', function (e) {
      var btn = e.target.closest('[data-act]');
      if (btn) { run(btn.getAttribute('data-act'), btn); return; }
      var sw = e.target.closest('#xy-remind-switch');
      if (sw) { e.preventDefault(); toggleRemind(sw); return; }
      var sw2 = e.target.closest('#xy-autorate-switch');
      if (sw2) { e.preventDefault(); toggleAutoRate(sw2); }
    });

    var accSel = bar.querySelector('#xy-account-select');
    accSel.addEventListener('change', function () {
      var id = parseInt(accSel.value, 10);
      if (!isNaN(id)) {
        state.accountId = id;
        state.relistSelected = {};
        toast('已切换到账号 #' + id);
      }
    });

    var fb = bar.querySelector('#xy-feedback');
    fb.addEventListener('change', function () {
      state.feedback = fb.value.trim();
      api('/enhanceSettings', { rateFeedback: state.feedback }).catch(function () { });
    });

    var delay = bar.querySelector('#xy-remind-delay');
    delay.addEventListener('change', function () {
      var v = parseInt(delay.value, 10);
      if (isNaN(v) || v < 0) v = 0;
      if (v > 1440) v = 1440;
      state.delayMinutes = v;
      delay.value = v;
      api('/enhanceSettings', { remindDelayMinutes: v, autoRemindReceipt: state.autoRemind }).then(function () {
        toast('已保存：发货后 ' + v + ' 分钟提醒收货');
      }).catch(function () { });
    });

    return bar;
  }

  function renderAccountSelect() {
    var sel = document.getElementById('xy-account-select');
    if (!sel) return;
    if (!state.accounts || state.accounts.length <= 1) {
      sel.style.display = 'none';
      return;
    }
    sel.innerHTML = state.accounts.map(function (a) {
      var label = a.remark || a.nickname || ('账号 ' + a.id);
      return '<option value="' + escapeHtml(a.id) + '"' + (a.id === state.accountId ? ' selected' : '') + '>' + escapeHtml(label) + '</option>';
    }).join('');
    sel.style.display = '';
  }

  function renderState() {
    var sw = document.getElementById('xy-remind-switch');
    if (sw) sw.classList.toggle('xy-switch--on', !!state.autoRemind);
    var sw3 = document.getElementById('xy-autorate-switch');
    if (sw3) sw3.classList.toggle('xy-switch--on', !!state.autoRateOnCard);
    var fb = document.getElementById('xy-feedback');
    if (fb && state.settingsLoaded && !fb.dataset.xyInit) {
      fb.value = state.feedback;
      fb.dataset.xyInit = '1';
    }
    var delay = document.getElementById('xy-remind-delay');
    if (delay && state.settingsLoaded && !delay.dataset.xyInit) {
      delay.value = state.delayMinutes;
      delay.dataset.xyInit = '1';
    }
    renderAccountSelect();
  }

  function primeRateScan(accountId) {
    if (!accountId) return;
    try {
      api('/primeRateScan', { xianyuAccountId: accountId }).catch(function () { });
    } catch (e) { }
  }

  function loadSettings() {
    api('/getEnhanceSettings', {}).then(function (res) {
      var d = (res && res.data) || {};
      state.autoRemind = !!d.autoRemindReceipt;
      state.delayMinutes = typeof d.remindDelayMinutes === 'number' ? d.remindDelayMinutes : 30;
      state.feedback = d.rateFeedback || DEFAULT_FEEDBACK;
      state.autoRateOnCard = d.autoRateOnCard === undefined ? true : !!d.autoRateOnCard;
      state.settingsLoaded = true;
      renderState();
    }).catch(function () { });
  }

  function toggleAutoRate(sw) {
    var next = !state.autoRateOnCard;
    state.autoRateOnCard = next;
    sw.classList.toggle('xy-switch--on', next);
    api('/enhanceSettings', { autoRateOnCard: next }).then(function () {
      toast(next ? '已开启：买家确认收货后收到评价提醒卡片时自动好评' : '已关闭评价提醒自动好评');
    }).catch(function () {
      state.autoRateOnCard = !next;
      sw.classList.toggle('xy-switch--on', !next);
      toast('保存失败，请重试', true);
    });
  }

  function toggleRemind(sw) {
    var next = !state.autoRemind;
    state.autoRemind = next;
    sw.classList.toggle('xy-switch--on', next);
    api('/enhanceSettings', { autoRemindReceipt: next, remindDelayMinutes: state.delayMinutes }).then(function () {
      toast(next ? ('已开启：发货后 ' + state.delayMinutes + ' 分钟自动提醒买家确认收货') : '已关闭自动提醒收货');
    }).catch(function () {
      state.autoRemind = !next;
      sw.classList.toggle('xy-switch--on', state.autoRemind);
      toast('保存失败，请重新登录后再试', true);
    });
  }

  /* ---------------- 动作 ---------------- */

  function run(act, btn) {
    if (act === 'relist') { openRelist('relist'); return; }
    if (act === 'downshelf') { openRelist('downshelf'); return; }
    if (act === 'tail') { openTail(); return; }
    if (state.busy) { toast('上一个操作还在进行中…'); return; }
    state.busy = true;
    var label = btn.textContent;
    btn.disabled = true;
    btn.textContent = '处理中…';
    var done = function () { state.busy = false; btn.disabled = false; btn.textContent = label; };

    ensureAccount().then(function (accountId) {
      if (act === 'sync') return doSync(accountId);
      if (act === 'rate') return doRate(accountId);
      if (act === 'remind') return doRemind(accountId);
    }).then(done).catch(function (e) {
      done();
      toast((e && e.message) ? e.message : '操作失败', true);
    });
  }

  function doSync(accountId) {
    return api('/syncTradeStates', { xianyuAccountId: accountId }).then(function (res) {
      if (!res || res.code !== 200) throw new Error((res && res.message) || '同步失败');
      var d = res.data || {};
      toast('同步完成：拉取 ' + (d.fetched || 0) + ' 单，更新 ' + (d.updated || 0) +
        ' 单，已确认收货 ' + (d.buyerConfirmed || 0) + ' 单，未确认 ' + (d.waitingConfirm || 0) + ' 单');
      setTimeout(function () { location.reload(); }, 1200);
    });
  }

  function ensureRateScan(accountId) {
    return api('/rateScanStatus', { xianyuAccountId: accountId }).then(function (res) {
      var d = (res && res.data) || {};
      if (d.cached) return null;
      if (!d.running) {
        api('/primeRateScan', { xianyuAccountId: accountId }).catch(function () { });
      }
      toast('正在扫描订单，请稍候…');
      return new Promise(function (resolve, reject) {
        var tries = 0;
        var netErrors = 0;
        var iv = setInterval(function () {
          tries += 1;
          api('/rateScanStatus', { xianyuAccountId: accountId }).then(function (r2) {
            netErrors = 0;
            var d2 = (r2 && r2.data) || {};
            if (d2.cached) { clearInterval(iv); resolve(); }
            else if (tries > 45) { clearInterval(iv); reject(new Error('扫描超时，请稍后重试')); }
          }).catch(function (e) {
            netErrors += 1;
            if (netErrors >= 3) { clearInterval(iv); reject(e || new Error('查询扫描状态失败')); }
          });
        }, 1500);
      });
    });
  }

  function doRate(accountId) {
    return ensureRateScan(accountId).then(function () {
      return api('/autoRate', { xianyuAccountId: accountId, maxPages: 20, maxCount: 200, dryRun: true });
    }).then(function (res) {
      if (!res || res.code !== 200) throw new Error((res && res.message) || '预览失败');
      var d = res.data || {};
      var count = d.candidateCount || 0;
      var deep = d.deepChecked || 0;
      var detail = '扫描 ' + (d.scanned || 0) + ' 单，平台待评价 ' + (d.platformPending || 0) + ' 单';
      if (deep) detail += '，兜底复核 ' + deep + ' 单';
      if (d.alreadyRated) detail += '，已评价过 ' + d.alreadyRated + ' 单';
      if (!count) { toast('没有待评价的订单（' + detail + '）'); return; }
      return confirmDialog('一键好评',
        '发现 ' + count + ' 单可评价（' + detail + '）。\n兜底复核的单若平台显示已评价会自动跳过，不会重复评价。确认继续？',
        '开始评价').then(function (ok) {
        if (!ok) { toast('已取消'); return; }
        return api('/autoRate', {
          xianyuAccountId: accountId, maxPages: 20, maxCount: 200, dryRun: false,
          feedback: state.feedback || DEFAULT_FEEDBACK
        }).then(function (r2) {
          if (!r2 || r2.code !== 200) throw new Error((r2 && r2.message) || '评价失败');
          var d2 = r2.data || {};
          toast('已评价 ' + (d2.rated || 0) + ' 单' + (d2.failures && d2.failures.length ? ('，失败 ' + d2.failures.length + ' 单') : '') +
            (d2.alreadyRated ? ('，跳过已评价 ' + d2.alreadyRated + ' 单') : ''));
          api('/primeRateScan', { xianyuAccountId: accountId }).catch(function () { });
        });
      });
    });
  }

  function doRemind(accountId) {
    return api('/remindReceipts', { xianyuAccountId: accountId, maxPages: 3, dryRun: true }).then(function (res) {
      if (!res || res.code !== 200) throw new Error((res && res.message) || '预览失败');
      var count = (res.data && res.data.candidateCount) || 0;
      if (!count) { toast('没有需要提醒收货的订单'); return; }
      return confirmDialog('提醒收货', '有 ' + count + ' 单已发货待确认，确认提醒买家收货？', '发送提醒').then(function (ok) {
        if (!ok) { toast('已取消'); return; }
        return api('/remindReceipts', { xianyuAccountId: accountId, maxPages: 3, dryRun: false }).then(function (r2) {
          if (!r2 || r2.code !== 200) throw new Error((r2 && r2.message) || '提醒失败');
          var d2 = r2.data || {};
          toast('已提醒 ' + (d2.reminded || 0) + ' 单' + (d2.failed ? ('，失败 ' + d2.failed + ' 单（可能今天已提醒过）') : ''));
        });
      });
    });
  }

  /* ---------------- 批量重新上架 / 下架 ---------------- */

  function statusText(status) {
    var s = String(status == null ? '' : status);
    if (s === '0') return '在售';
    if (s === '1') return '已售出';
    if (s === '-2' || s === '-12') return '已下架';
    if (s === '-3' || s === '-4') return '违规';
    if (s === '-1') return '用户删除';
    if (s === '-11') return '未认证';
    if (s === '-9') return '已删除';
    return '状态 ' + s;
  }

  function badgeClass(status) {
    var s = String(status == null ? '' : status);
    if (s === '0') return 'xy-badge xy-badge--on';
    if (s === '-3' || s === '-4' || s === '-9' || s === '-1') return 'xy-badge xy-badge--warn';
    return 'xy-badge xy-badge--off';
  }

  function openRelist(mode) {
    closeRelist();
    var isDown = mode === 'downshelf';
    state.relistMode = isDown ? 'downshelf' : 'relist';
    state.relistFilter = isDown ? '0' : RELIST_FILTERS[0].status;
    state.relistKeyword = '';
    state.relistPage = 1;
    state.relistTotal = 0;
    state.relistHasMore = false;
    state.relistTruncated = false;
    state.relistSelected = {};
    state.relistItems = [];

    var title = isDown ? '批量下架' : '批量重新上架';
    injectStyle();
    var tabsHtml = isDown ? '' : RELIST_FILTERS.map(function (f, i) {
      return '<button class="xy-tab' + (i === 0 ? ' xy-tab--on' : '') + '" data-status="' + f.status + '">' + f.label + '</button>';
    }).join('');

    var mask = document.createElement('div');
    mask.className = 'xy-mask';
    mask.id = 'xy-relist-mask';
    mask.innerHTML = [
      '<div class="xy-modal" role="dialog" aria-label="' + title + '">',
      '  <div class="xy-modal__head">',
      '    <div class="xy-modal__title">' + title + ' <span id="xy-relist-total" style="font-size:12px;font-weight:400;color:#8e8e93;margin-left:6px"></span></div>',
      '    <button class="xy-modal__close" data-close="1">×</button>',
      '  </div>',
      '  <div class="xy-modal__tools">',
      tabsHtml,
      '    <input class="xy-input" id="xy-relist-search" style="flex:1;min-width:160px;height:28px;" placeholder="按标题或商品 ID 搜索…" />',
      '    <button class="btn btn--secondary" id="xy-relist-refresh" style="height:28px;padding:0 10px;font-size:12px;">刷新</button>',
      '  </div>',
      '  <div class="xy-modal__body" id="xy-relist-body"><div class="xy-empty">正在读取商品…</div></div>',
      '  <div class="xy-modal__foot">',
      '    <label class="xy-switch" id="xy-relist-all"><span class="xy-switch__track"></span><span>全选本页</span></label>',
      '    <span class="xy-result" id="xy-relist-count">已选 0 个</span>',
      '    <span class="xy-progress" id="xy-relist-progress"></span>',
      '    <span style="flex:1"></span>',
      '    <button class="btn btn--secondary" id="xy-relist-prev" disabled>上一页</button>',
      '    <span id="xy-relist-page" style="font-size:12px;color:#8e8e93">第 1 页</span>',
      '    <button class="btn btn--secondary" id="xy-relist-next" disabled>下一页</button>',
      '    <button class="btn btn--secondary" id="xy-relist-preview">先预览</button>',
      '    <button class="btn btn--primary" id="xy-relist-run">' + (isDown ? '开始下架' : '开始上架') + '</button>',
      '  </div>',
      '</div>'
    ].join('');
    document.body.appendChild(mask);

    mask.addEventListener('click', function (e) {
      if (e.target === mask || e.target.getAttribute('data-close')) { closeRelist(); return; }
      var tab = e.target.closest('.xy-tab');
      if (tab) {
        var st = tab.getAttribute('data-status');
        if (st && st !== state.relistFilter) {
          state.relistFilter = st;
          mask.querySelectorAll('.xy-tab').forEach(function (t) { t.classList.toggle('xy-tab--on', t === tab); });
          loadRelistCandidates(1, false);
        }
        return;
      }
      var rowBox = e.target.closest('.xy-row');
      if (rowBox && e.target.type !== 'checkbox') {
        var cb = rowBox.querySelector('input[type=checkbox]');
        if (cb) { cb.checked = !cb.checked; setRelistSelection(cb.getAttribute('data-itemid'), cb.checked); }
      }
    });

    mask.querySelector('#xy-relist-search').addEventListener('input', function (e) {
      var val = e.target.value || '';
      clearTimeout(state.relistSearchTimer);
      state.relistSearchTimer = setTimeout(function () {
        state.relistKeyword = val.trim();
        loadRelistCandidates(1, false);
      }, 250);
    });

    mask.querySelector('#xy-relist-refresh').addEventListener('click', function () {
      loadRelistCandidates(1, true);
    });

    mask.querySelector('#xy-relist-all').addEventListener('click', function (e) {
      e.preventDefault();
      var cur = state.relistItems || [];
      if (!cur.length) return;
      var anyUnchecked = false;
      for (var i = 0; i < cur.length; i++) if (!state.relistSelected[cur[i].itemId]) anyUnchecked = true;
      for (var j = 0; j < cur.length; j++) {
        if (anyUnchecked) state.relistSelected[cur[j].itemId] = true;
        else delete state.relistSelected[cur[j].itemId];
      }
      var boxes = mask.querySelectorAll('.xy-row input[type=checkbox]');
      for (var b = 0; b < boxes.length; b++) boxes[b].checked = anyUnchecked;
      syncSelection();
    });
    mask.querySelector('#xy-relist-prev').addEventListener('click', function () {
      if (state.relistPage > 1) loadRelistCandidates(state.relistPage - 1, false);
    });
    mask.querySelector('#xy-relist-next').addEventListener('click', function () {
      if (state.relistHasMore) loadRelistCandidates(state.relistPage + 1, false);
    });
    mask.querySelector('#xy-relist-preview').addEventListener('click', function () { submitRelist(true); });
    mask.querySelector('#xy-relist-run').addEventListener('click', function () { submitRelist(false); });

    loadRelistCandidates(1, false);
  }

  function closeRelist() {
    if (state.relistPollTimer) { clearInterval(state.relistPollTimer); state.relistPollTimer = null; }
    if (state.relistSearchTimer) { clearTimeout(state.relistSearchTimer); state.relistSearchTimer = null; }
    var mask = document.getElementById('xy-relist-mask');
    if (mask && mask.parentNode) mask.parentNode.removeChild(mask);
  }

  function setRelistSelection(id, on) {
    if (on) state.relistSelected[id] = true;
    else delete state.relistSelected[id];
    syncSelection();
  }

  function updateRelistPager() {
    var totalPages = Math.max(1, Math.ceil((state.relistTotal || 0) / RELIST_PAGE_SIZE));
    var pageEl = document.getElementById('xy-relist-page');
    var totalEl = document.getElementById('xy-relist-total');
    var prev = document.getElementById('xy-relist-prev');
    var next = document.getElementById('xy-relist-next');
    if (pageEl) pageEl.textContent = '第 ' + state.relistPage + ' / ' + totalPages + ' 页';
    if (totalEl) totalEl.textContent = '共 ' + (state.relistTotal || 0) + ' 个' + (state.relistTruncated ? '（已达上限，可能未拉全）' : '');
    if (prev) prev.disabled = state.relistPage <= 1;
    if (next) next.disabled = !state.relistHasMore;
  }

  function loadRelistCandidates(page, forceRefresh) {
    var body = document.getElementById('xy-relist-body');
    if (!body) return;
    page = page && page > 0 ? page : 1;
    body.innerHTML = '<div class="xy-empty">正在读取商品…</div>';
    ensureAccount().then(function (accountId) {
      return relistApi('/candidates', {
        xianyuAccountId: accountId,
        pageNumber: page,
        pageSize: RELIST_PAGE_SIZE,
        itemStatus: state.relistFilter,
        keyword: state.relistKeyword || '',
        forceRefresh: !!forceRefresh
      });
    }).then(function (res) {
      if (!res || res.code !== 200) throw new Error((res && res.message) || '读取商品失败');
      var d = res.data || {};
      if (d.success === false) throw new Error(d.message || '读取商品失败');
      state.relistItems = d.items || [];
      state.relistPage = page;
      state.relistTotal = typeof d.totalCount === 'number' ? d.totalCount : state.relistItems.length;
      state.relistHasMore = !!d.hasMore;
      state.relistTruncated = !!d.truncated;
      renderRelistRows(state.relistItems);
    }).catch(function (e) {
      state.relistHasMore = false;
      updateRelistPager();
      body.innerHTML = '<div class="xy-empty">' + escapeHtml((e && e.message) || '读取商品失败') + '</div>';
    });
  }

  function escapeHtml(s) {
    return String(s == null ? '' : s).replace(/[&<>"']/g, function (c) {
      return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c];
    });
  }

  function renderRelistRows(items) {
    var body = document.getElementById('xy-relist-body');
    if (!body) return;
    if (!items.length) {
      var emptyMsg = state.relistKeyword
        ? ('没有匹配「' + state.relistKeyword + '」的商品')
        : (state.relistPage > 1 ? '已经是最后一页了，没有更多商品'
          : (state.relistMode === 'downshelf' ? '当前没有在售的宝贝（批量下架只列出在售商品）' : '当前筛选下没有商品'));
      body.innerHTML = '<div class="xy-empty">' + escapeHtml(emptyMsg) + '</div>';
      updateRelistPager();
      return;
    }
    var isDown = state.relistMode === 'downshelf';
    var html = ['<div class="xy-empty" style="padding:6px 0 10px;text-align:left">本页 ' +
      items.length + ' 个 · 共 ' + state.relistTotal + ' 个，' +
      (isDown ? '勾选要下架的在售宝贝（翻页保留勾选）：' : '勾选要重新上架的宝贝（违规商品平台可能拒绝，翻页保留勾选）：') + '</div>'];
    items.forEach(function (it, idx) {
      var cls = badgeClass(it.itemStatus);
      html.push('<div class="xy-row" data-idx="' + idx + '">' +
        '<input type="checkbox" data-itemid="' + escapeHtml(it.itemId) + '"' + (state.relistSelected[it.itemId] ? ' checked' : '') + ' />' +
        (it.picUrl ? '<img src="' + escapeHtml(it.picUrl) + '" loading="lazy" alt="" />' : '') +
        '<div class="xy-row__main">' +
        '  <div class="xy-row__title">' + escapeHtml(it.title || '(无标题)') + '</div>' +
        '  <div class="xy-row__meta">ID ' + escapeHtml(it.itemId) + (it.price ? (' · ¥' + escapeHtml(it.price)) : '') + (it.groupName ? (' · ' + escapeHtml(it.groupName)) : '') + '</div>' +
        '</div>' +
        '<span class="' + cls + '">' + escapeHtml(it.statusText || statusText(it.itemStatus)) + '</span>' +
        '</div>');
    });
    body.innerHTML = html.join('');
    body.querySelectorAll('input[type=checkbox]').forEach(function (cb) {
      cb.addEventListener('change', function () {
        setRelistSelection(cb.getAttribute('data-itemid'), cb.checked);
      });
    });
    syncSelection();
    updateRelistPager();
  }

  function syncSelection() {
    var count = 0;
    for (var k in state.relistSelected) if (state.relistSelected[k]) count++;
    var el = document.getElementById('xy-relist-count');
    if (el) el.textContent = '已选 ' + count + ' 个';
  }

  function submitRelist(dryRun) {
    var ids = [];
    for (var k in state.relistSelected) if (state.relistSelected[k]) ids.push(k);
    var isDown = state.relistMode === 'downshelf';
    if (!ids.length) { toast(isDown ? '请先勾选要下架的商品' : '请先勾选要上架的商品', true); return; }

    var runBtn = document.getElementById('xy-relist-run');
    var pvBtn = document.getElementById('xy-relist-preview');
    var progEl = document.getElementById('xy-relist-progress');
    if (!runBtn || !pvBtn) return;

    var proceed = dryRun
      ? Promise.resolve(true)
      : confirmDialog(isDown ? '批量下架确认' : '批量重新上架确认',
          (isDown ? ('确认下架选中的 ' + ids.length + ' 个商品？') : ('确认尝试重新上架选中的 ' + ids.length + ' 个商品？')) +
          '\n执行将在后台异步进行并实时显示进度。',
          isDown ? '确认下架' : '确认上架');

    proceed.then(function (yes) {
      if (!yes) return;
      var oldRun = runBtn.textContent, oldPv = pvBtn.textContent;
      function resetBtns() {
        runBtn.disabled = pvBtn.disabled = false;
        runBtn.textContent = oldRun;
        pvBtn.textContent = oldPv;
      }
      runBtn.disabled = pvBtn.disabled = true;
      (dryRun ? pvBtn : runBtn).textContent = '处理中…';

      if (dryRun) {
        ensureAccount().then(function (accountId) {
          return isDown
            ? relistApi('/downshelf', { xianyuAccountId: accountId, itemIds: ids, dryRun: true })
            : relistApi('/batch', { xianyuAccountId: accountId, itemIds: ids, itemStatus: '0', dryRun: true });
        }).then(function (res) {
          resetBtns();
          if (!res || res.code !== 200) throw new Error((res && res.message) || '预览失败');
          var d = res.data || {};
          var results = d.results || [];
          var ok = results.filter(function (r) { return r.success; }).length;
          var fail = results.length - ok;
          var firstFail = results.filter(function (r) { return !r.success; })[0];
          toast('预览：可提交 ' + ok + ' 个，不可提交 ' + fail + ' 个，目标状态 ' + statusText(d.targetStatus) +
            (firstFail ? ('；首个原因：' + (firstFail.message || '未知')) : ''), ok === 0 && fail > 0);
        }).catch(function (e) {
          resetBtns();
          toast((e && e.message) ? e.message : '预览失败', true);
        });
        return;
      }

      ensureAccount().then(function (accountId) {
        return isDown
          ? relistApi('/downshelfAsync', { xianyuAccountId: accountId, itemIds: ids, dryRun: false })
          : relistApi('/batchAsync', { xianyuAccountId: accountId, itemIds: ids, itemStatus: '0', dryRun: false });
      }).then(function (res) {
        if (!res || res.code !== 200 || !res.data || !res.data.taskId) {
          throw new Error((res && res.message) || '启动任务失败');
        }
        var taskId = res.data.taskId;
        if (progEl) progEl.textContent = '进度 0/' + ids.length + '…';
        if (state.relistPollTimer) clearInterval(state.relistPollTimer);
        state.relistPollTimer = setInterval(function () {
          relistApi('/taskStatus', { taskId: taskId }).then(function (stRes) {
            var t = (stRes && stRes.data) || {};
            if (!t.found) {
              clearInterval(state.relistPollTimer); state.relistPollTimer = null;
              resetBtns();
              if (progEl) progEl.textContent = '';
              toast(t.message || '任务状态丢失', true);
              return;
            }
            if (progEl) {
              progEl.textContent = '进度 ' + (t.done || 0) + '/' + (t.total || ids.length) +
                ' · 成功 ' + (t.succeeded || 0) + ' 失败 ' + (t.failed || 0);
            }
            if (t.status === 'done') {
              clearInterval(state.relistPollTimer); state.relistPollTimer = null;
              resetBtns();
              var d = t.summary || {};
              var results = d.results || [];
              var ok = results.filter(function (r) { return r.success; }).length;
              var firstFail = results.filter(function (r) { return !r.success; })[0];
              toast((isDown ? '下架完成：成功 ' : '上架完成：成功 ') + ok + ' 个，失败 ' + (results.length - ok) + ' 个' +
                (firstFail ? ('；首个失败原因：' + (firstFail.message || '未知')) : ''), ok === 0);
              if (ok > 0) {
                results.forEach(function (r) { if (r.success && r.itemId) delete state.relistSelected[r.itemId]; });
                setTimeout(function () { loadRelistCandidates(state.relistPage, true); }, 500);
              }
            } else if (t.status === 'error') {
              clearInterval(state.relistPollTimer); state.relistPollTimer = null;
              resetBtns();
              if (progEl) progEl.textContent = '';
              toast('任务异常：' + (t.message || '未知错误'), true);
            }
          }).catch(function () { });
        }, 1200);
      }).catch(function (e) {
        resetBtns();
        if (progEl) progEl.textContent = '';
        toast((e && e.message) ? e.message : (isDown ? '下架失败' : '上架失败'), true);
      });
    });
  }

  /* ---------------- 发货小尾巴设置 ---------------- */

  function openTail() {
    closeTail();
    injectStyle();
    var mask = document.createElement('div');
    mask.className = 'xy-mask';
    mask.id = 'xy-tail-mask';
    mask.innerHTML = [
      '<div class="xy-modal" role="dialog" aria-label="自动发货小尾巴" style="width:min(720px,92vw);">',
      '  <div class="xy-modal__head">',
      '    <div class="xy-modal__title">自动发货小尾巴</div>',
      '    <button class="xy-modal__close" data-close="1">×</button>',
      '  </div>',
      '  <div class="xy-modal__body" id="xy-tail-body"><div class="xy-empty">正在读取设置…</div></div>',
      '  <div class="xy-modal__foot">',
      '    <span class="xy-tail-hint" style="flex:1;margin:0">发货内容末尾会自动追加小尾巴；分组按商品标题关键词匹配，留空表示该组不追加。</span>',
      '    <button class="btn btn--secondary" id="xy-tail-add">+ 新增分组</button>',
      '    <button class="btn btn--primary" id="xy-tail-save">保存</button>',
      '  </div>',
      '</div>'
    ].join('');
    document.body.appendChild(mask);

    mask.addEventListener('click', function (e) {
      if (e.target === mask || e.target.getAttribute('data-close')) { closeTail(); return; }
      var rm = e.target.closest('[data-rm]');
      if (rm) {
        var box = rm.closest('.xy-tail-group');
        if (box) box.parentNode.removeChild(box);
      }
    });
    mask.querySelector('#xy-tail-add').addEventListener('click', function () { addTailGroup({}); });
    mask.querySelector('#xy-tail-save').addEventListener('click', saveTail);

    post('/api/order/getDeliveryTail', {}).then(function (res) {
      if (!res || res.code !== 200) throw new Error((res && res.message) || '读取失败');
      var d = res.data || {};
      renderTailSettings(d.defaultTail || '', d.groups || []);
    }).catch(function (e) {
      var body = document.getElementById('xy-tail-body');
      if (body) body.innerHTML = '<div class="xy-empty">' + escapeHtml((e && e.message) || '读取失败') + '</div>';
    });
  }

  function closeTail() {
    var mask = document.getElementById('xy-tail-mask');
    if (mask && mask.parentNode) mask.parentNode.removeChild(mask);
  }

  function renderTailSettings(defaultTail, groups) {
    var body = document.getElementById('xy-tail-body');
    if (!body) return;
    body.innerHTML = [
      '<div class="xy-tail-label">默认小尾巴（未命中分组时使用）</div>',
      '<textarea class="xy-textarea" id="xy-tail-default" rows="4" placeholder="留空表示不追加">' + escapeHtml(defaultTail) + '</textarea>',
      '<div class="xy-tail-label">按品类分组（按商品标题关键词匹配，先命中者生效）</div>',
      '<div id="xy-tail-groups"></div>'
    ].join('');
    groups.forEach(function (g) { addTailGroup(g || {}); });
  }

  function addTailGroup(g) {
    var box = document.getElementById('xy-tail-groups');
    if (!box) return;
    var div = document.createElement('div');
    div.className = 'xy-tail-group';
    div.innerHTML = [
      '<div class="xy-tail-group__top">',
      '  <input class="xy-input xy-input--text" data-f="name" placeholder="分组名（如：VR模块）" value="' + escapeHtml(g.name || '') + '" />',
      '  <input class="xy-input" data-f="keywords" style="flex:1" placeholder="标题关键词，用逗号分隔（如：VR,模型,vrchat）" value="' + escapeHtml(g.keywords || '') + '" />',
      '  <button class="btn btn--secondary" data-rm="1">删除</button>',
      '</div>',
      '<textarea class="xy-textarea" data-f="tail" rows="3" placeholder="该品类的尾巴文案（留空 = 该品类不追加尾巴）">' + escapeHtml(g.tail || '') + '</textarea>'
    ].join('');
    box.appendChild(div);
  }

  function saveTail() {
    var def = document.getElementById('xy-tail-default');
    var groups = [];
    var boxes = document.querySelectorAll('#xy-tail-groups .xy-tail-group');
    for (var i = 0; i < boxes.length; i++) {
      var b = boxes[i];
      groups.push({
        name: (b.querySelector('[data-f="name"]') || {}).value || '',
        keywords: (b.querySelector('[data-f="keywords"]') || {}).value || '',
        tail: (b.querySelector('[data-f="tail"]') || {}).value || ''
      });
    }
    post('/api/order/saveDeliveryTail', { defaultTail: def ? def.value : '', groups: groups }).then(function (res) {
      if (!res || res.code !== 200) throw new Error((res && res.message) || '保存失败');
      toast('发货小尾巴已保存');
      closeTail();
    }).catch(function (e) {
      toast((e && e.message) ? e.message : '保存失败', true);
    });
  }

  /* ---------------- 自动发货商品列表搜索栏 ---------------- */

  var adSearchTimer = null;
  var AD_FILTERS = [
    { key: '', label: '全部' },
    { key: 'on', label: '已开' },
    { key: 'off', label: '未开' },
    { key: 'no_confirm', label: '未确认' },
    { key: 'text', label: '文本' },
    { key: 'kami', label: '卡密' }
  ];

  function mountAdSearch() {
    var toolbar = document.querySelector('.ad .ad__goods-toolbar');
    if (!toolbar || !toolbar.parentNode) {
      if (!document.querySelector('.ad')) {
        if (window.__XY_AD_KW__) window.__XY_AD_KW__ = '';
        if (window.__XY_AD_FILTER__) window.__XY_AD_FILTER__ = '';
      }
      return;
    }
    var existing = document.getElementById('xy-ad-search');
    if (existing) {
      if (existing.parentNode === toolbar.parentNode && existing.previousElementSibling === toolbar) return;
      if (existing.parentNode) existing.parentNode.removeChild(existing);
    }
    injectStyle();
    var wrap = document.createElement('div');
    wrap.id = 'xy-ad-search';
    wrap.className = 'xy-ad-search';
    var curFilter = window.__XY_AD_FILTER__ || '';
    var chipsHtml = AD_FILTERS.map(function (f) {
      return '<button type="button" class="xy-ad-chip' + (curFilter === f.key ? ' xy-ad-chip--on' : '') +
        '" data-ad-filter="' + f.key + '">' + f.label + '</button>';
    }).join('');
    wrap.innerHTML = [
      '<div class="xy-ad-search__box">',
      '  <svg class="xy-ad-search__icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">',
      '    <circle cx="11" cy="11" r="7"></circle><line x1="20" y1="20" x2="16.2" y2="16.2"></line>',
      '  </svg>',
      '  <input class="xy-ad-search__input" id="xy-ad-search-input" type="text" autocomplete="off" placeholder="搜索商品标题或 ID…" />',
      '  <button type="button" class="xy-ad-search__clear" id="xy-ad-search-clear" title="清空搜索">×</button>',
      '</div>',
      '<div class="xy-ad-filters" id="xy-ad-filters">' + chipsHtml + '</div>'
    ].join('');

    if (toolbar.nextSibling) toolbar.parentNode.insertBefore(wrap, toolbar.nextSibling);
    else toolbar.parentNode.appendChild(wrap);

    var filtersEl = wrap.querySelector('#xy-ad-filters');
    filtersEl.addEventListener('click', function (e) {
      var chip = e.target.closest('[data-ad-filter]');
      if (!chip) return;
      e.preventDefault();
      e.stopPropagation();
      var next = chip.getAttribute('data-ad-filter') || '';
      if ((window.__XY_AD_FILTER__ || '') === next) return;
      window.__XY_AD_FILTER__ = next;
      filtersEl.querySelectorAll('[data-ad-filter]').forEach(function (el) {
        el.classList.toggle('xy-ad-chip--on', el === chip);
      });
      if (typeof window.__XY_AD_RELOAD__ === 'function') {
        window.__XY_AD_RELOAD__();
      }
    });

    var input = wrap.querySelector('#xy-ad-search-input');
    var clearBtn = wrap.querySelector('#xy-ad-search-clear');
    var saved = window.__XY_AD_KW__ || '';
    if (saved) input.value = saved;

    function syncClear() {
      clearBtn.classList.toggle('xy-ad-search__clear--show', !!input.value);
    }
    syncClear();

    input.addEventListener('input', function () {
      syncClear();
      clearTimeout(adSearchTimer);
      adSearchTimer = setTimeout(function () {
        adSearchTimer = null;
        var kw = input.value.trim();
        window.__XY_AD_KW__ = kw;
        if (typeof window.__XY_AD_RELOAD__ === 'function') {
          window.__XY_AD_RELOAD__();
        }
      }, 200);
    });

    input.addEventListener('keydown', function (e) {
      e.stopPropagation();
      if (e.key === 'Enter') {
        clearTimeout(adSearchTimer);
        adSearchTimer = null;
        window.__XY_AD_KW__ = input.value.trim();
        if (typeof window.__XY_AD_RELOAD__ === 'function') {
          window.__XY_AD_RELOAD__();
        }
      } else if (e.key === 'Escape' && input.value) {
        input.value = '';
        syncClear();
        clearTimeout(adSearchTimer);
        adSearchTimer = null;
        window.__XY_AD_KW__ = '';
        if (typeof window.__XY_AD_RELOAD__ === 'function') {
          window.__XY_AD_RELOAD__();
        }
      }
    });

    clearBtn.addEventListener('click', function (e) {
      e.preventDefault();
      e.stopPropagation();
      input.value = '';
      syncClear();
      clearTimeout(adSearchTimer);
      adSearchTimer = null;
      window.__XY_AD_KW__ = '';
      if (typeof window.__XY_AD_RELOAD__ === 'function') {
        window.__XY_AD_RELOAD__();
      }
      input.focus();
    });
  }

  /* ---------------- 挂载 ---------------- */

  function isOwnOverlayNode(node) {
    if (!node || node.nodeType !== 1) return false;
    var id = node.id || '';
    if (id === 'xy-enhance-bar' || id === 'xy-relist-mask' || id === 'xy-tail-mask' || id === 'xy-toast' || id === 'xy-ad-search') return true;
    return !!(node.closest && node.closest('#xy-enhance-bar,#xy-relist-mask,#xy-tail-mask,#xy-toast,#xy-ad-search'));
  }

  function isOrdersView() {
    return !!document.querySelector('.orders');
  }

  function mount() {
    mountAdSearch();
    var page = document.querySelector('.orders');
    if (!page) return;
    var existing = document.getElementById('xy-enhance-bar');
    if (existing) {
      if (existing.parentNode === page || page.contains(existing)) return;
      existing.parentNode.removeChild(existing);
    }
    var header = page.querySelector('.orders__header');
    if (!header || !header.parentNode) return;
    injectStyle();
    var bar = buildBar();
    if (header.nextSibling) header.parentNode.insertBefore(bar, header.nextSibling);
    else header.parentNode.appendChild(bar);
    renderState();
    ensureAccount().catch(function () { });
  }

  var scheduled = false;
  function schedule() {
    if (scheduled) return;
    scheduled = true;
    setTimeout(function () { scheduled = false; mount(); }, 120);
  }

  function boot() {
    if (!token()) return;
    loadSettings();
    mount();
    ensureAccount().then(function (accountId) {
      if (isOrdersView()) primeRateScan(accountId);
    }).catch(function () { });
    setInterval(function () {
      if (isOrdersView() && state.accountId) primeRateScan(state.accountId);
    }, 300000);
    document.addEventListener('keydown', function (e) {
      if (e.key === 'Escape') {
        if (document.getElementById('xy-relist-mask')) closeRelist();
        else if (document.getElementById('xy-tail-mask')) closeTail();
      }
    });
    var observer = new MutationObserver(function (mutations) {
      for (var i = 0; i < mutations.length; i++) {
        if (!isOwnOverlayNode(mutations[i].target)) {
          schedule();
          return;
        }
      }
    });
    observer.observe(document.body, { childList: true, subtree: true });
  }

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', boot);
  else boot();
})();
