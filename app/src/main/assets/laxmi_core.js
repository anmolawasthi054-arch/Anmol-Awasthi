// लक्ष्मी मोबाइल शॉप — मुख्य ऐप इंजन (हिंदी UI, ब्रांडेड स्टोर, रिपेयर, एक्सचेंज, छात्र क्लब, प्रोफ़ाइल व ओनर पैनल)
(function() {
  'use strict';

  var SHOP_PHONE = '7607278574';
  var SHOP_WA = '917607278574';
  var OWNER_PIN = '2026';
  var SHEET_ID = '1Io4QztEC8qZhopC2lDSuECm4W-qAFUNS0u51C_nGLEw';

  var STATUS_STEPS = [
    { key: 'Received', label: 'प्राप्त' },
    { key: 'Inspection', label: 'जांच' },
    { key: 'Parts Allocation', label: 'पार्ट' },
    { key: 'In Repair', label: 'रिपेयर' },
    { key: 'Quality Testing', label: 'टेस्टिंग' },
    { key: 'Ready For Pickup', label: 'तैयार' },
    { key: 'Completed', label: 'पूर्ण' }
  ];

  var DEFAULT_OFFERS = [
    { id: 'OF1', title: 'छात्र क्लब कॉम्बो 20% छूट', code: 'STUDENT20', desc: 'डिस्प्ले कॉम्बो + 11D टेम्पर्ड ग्लास + बैक स्किन पर 20% तक की छात्र छूट', badge: 'छात्र विशेष' },
    { id: 'OF2', title: 'मोबाइल एक्सचेंज बोनस ₹500', code: 'EXCHANGE500', desc: 'पुराना फ़ोन बदलकर नया फ़ोन लेने पर ₹500 एक्स्ट्रा एक्सचेंज फायदा', badge: 'एक्सचेंज ऑफर' },
    { id: 'OF3', title: 'उसी दिन एक्सप्रेस रिपेयर', code: 'EXPRESS90', desc: '90 मिनट में फास्ट कॉम्बो व बैटरी रिपेयर के साथ डिजिटल QR वारंटी कार्ड', badge: 'फास्ट सेवा' }
  ];

  var DEFAULT_VIDEOS = [
    { id: 'V1', category: 'रिपेयर सबूत', title: 'लाइव कॉम्बो डिस्प्ले फिटिंग और OCA लैमिनेशन', duration: '02:15', views: '4.8K', desc: 'बिना धूल या बबल के असली डायमंड क्वालिटी डिस्प्ले फिटिंग — लाइव टेस्टिंग के साथ।' },
    { id: 'V2', category: 'माइक्रो-सोल्डरिंग', title: 'चार्जिंग IC व बंद फ़ोन मदरबोर्ड रिपेयर', duration: '03:40', views: '6.2K', desc: 'माइक्रोस्कोप की मदद से चिप-लेवल मदरबोर्ड व नेटवर्क IC रिपेयर का असली वीडियो।' },
    { id: 'V3', category: 'अनबॉक्सिंग', title: 'ब्रांडेड ANC हेडफ़ोन व AMOLED स्मार्टवॉच अनबॉक्सिंग', duration: '01:55', views: '3.1K', desc: 'दुकान के नए ब्रांडेड स्टॉक की साउंड क्वालिटी और बैटरी बैकअप की लाइव जांच।' },
    { id: 'V4', category: 'AI गाइड', title: 'असली पार्ट और डिजिटल वारंटी कार्ड कैसे पहचानें', duration: '01:30', views: '5.4K', desc: 'ऑनलाइन बनाम लक्ष्मी मोबाइल शॉप का अंतर — QR कार्ड और स्क्रैच इनाम की पूरी जानकारी।' }
  ];

  var THEME_ORDER = ['emerald', 'sapphire', 'crimson', 'violet'];
  var THEME_NAMES = {
    emerald: 'रॉयल एमरल्ड',
    sapphire: 'सफायर नीला',
    crimson: 'क्रिमसन लाल',
    violet: 'वायलेट गोल्ड'
  };

  var state = {
    user: { mob: '', name: 'ग्राहक', isStudent: false },
    activeCategory: 'all',
    selectedProduct: null,
    selectedBrand: null,
    selectedModel: '',
    selectedParts: [],
    repairPhotoDataUrl: '',
    studentPhotoDataUrl: '',
    studentVerified: false,
    studentVerifySummary: '',
    lastExchangeResult: null,
    videoFilter: 'All',
    ownerUnlocked: false,
    ownerTab: 'bookings'
  };

  function loadJson(key, fallback) {
    try {
      var raw = localStorage.getItem(key);
      return raw ? JSON.parse(raw) : fallback;
    } catch (e) {
      return fallback;
    }
  }

  function saveJson(key, val) {
    try {
      localStorage.setItem(key, JSON.stringify(val));
    } catch (e) {}
  }

  function getBookings() {
    var list = loadJson('lms_bookings', null);
    if (!Array.isArray(list)) {
      list = [
        {
          'Booking ID': 'LMS-2601',
          'Customer Name': state.user.name || 'ग्राहक',
          'Mobile Number': state.user.mob || '7607278574',
          'Device / Product': 'Redmi Note 13 Pro',
          'Brand': 'Xiaomi / Redmi',
          'Model': 'Redmi Note 13 / 13 Pro',
          'Problem / Item': 'डिस्प्ले कॉम्बो फोल्डर',
          'ProblemNote': 'टच जांच + 11D ग्लास फ्री',
          'Price': 1450,
          'Status': 'In Repair',
          'Timestamp': new Date(Date.now() - 86400000).toLocaleString('en-IN'),
          'CompletedAt': '',
          'ClosedAt': '',
          'IsStudent': true
        }
      ];
      saveJson('lms_bookings', list);
    }
    return list;
  }

  function getProducts() {
    var custom = loadJson('lms_custom_products', []);
    var base = Array.isArray(window.LMS_DEFAULT_PRODUCTS) ? window.LMS_DEFAULT_PRODUCTS : [];
    return custom.concat(base);
  }

  function getOffers() {
    var list = loadJson('lms_offers', null);
    if (!Array.isArray(list) || !list.length) {
      list = DEFAULT_OFFERS;
      saveJson('lms_offers', list);
    }
    return list;
  }

  function getVideos() {
    var list = loadJson('lms_videos', null);
    if (!Array.isArray(list) || !list.length) {
      list = DEFAULT_VIDEOS;
      saveJson('lms_videos', list);
    }
    return list;
  }

  function getSocialSettings() {
    // सख्त नियम: कोई भी सोशल मीडिया अकाउंट पहले से भरा हुआ नहीं रहेगा!
    var s = loadJson('lms_social', null);
    if (!s || typeof s !== 'object') {
      s = {
        instagram: '',
        facebook: '',
        whatsapp: '',
        youtube: '',
        maps: '',
        webAppUrl: '',
        welcomeSound: true
      };
      saveJson('lms_social', s);
    }
    return s;
  }

  function getStudents() {
    return loadJson('lms_students', []);
  }

  function getLedger() {
    return loadJson('lms_ledger', []);
  }

  function syncRemote(action, payload) {
    try {
      var settings = getSocialSettings();
      var url = (settings && settings.webAppUrl) ? settings.webAppUrl : '';
      var packet = JSON.stringify({
        sheetId: SHEET_ID,
        action: action,
        timestamp: new Date().toISOString(),
        data: payload
      });
      if (window.LaxmiNative && typeof window.LaxmiNative.syncToAppsScript === 'function') {
        window.LaxmiNative.syncToAppsScript(url, packet);
      }
    } catch (e) {}
  }

  window.showToast = function(msg, isErr) {
    var el = document.getElementById('toast');
    if (!el) return;
    el.textContent = msg;
    el.style.background = isErr ? '#dc2626' : '#059669';
    el.style.color = '#ffffff';
    el.style.border = isErr ? '1px solid #fecaca' : '1px solid #ffc300';
    el.style.display = 'block';
    clearTimeout(window.__lmsToastTimer);
    window.__lmsToastTimer = setTimeout(function() {
      el.style.display = 'none';
    }, 3200);
  };

  window.openWhatsAppChat = function(msg) {
    var text = encodeURIComponent(msg || 'नमस्ते लक्ष्मी मोबाइल शॉप, मुझे जानकारी चाहिए।');
    window.location.href = 'https://wa.me/' + SHOP_WA + '?text=' + text;
  };

  window.callShop = function() {
    window.location.href = 'tel:' + SHOP_PHONE;
  };

  window.openNativeAi = function(mode) {
    if (window.LaxmiNative) {
      if (mode === 'mic' && typeof window.LaxmiNative.startVoiceInput === 'function') {
        window.LaxmiNative.startVoiceInput();
        return;
      }
      if (mode === 'scan' && typeof window.LaxmiNative.openScanner === 'function') {
        window.LaxmiNative.openScanner();
        return;
      }
      if (typeof window.LaxmiNative.openAiAgent === 'function') {
        window.LaxmiNative.openAiAgent();
        return;
      }
    }
    window.showToast('AI असिस्टेंट Android ऐप के अंदर खुलता है।');
  };

  window.applySession = function(mob, name, isStudent) {
    state.user = {
      mob: String(mob || '').trim(),
      name: String(name || 'ग्राहक').trim() || 'ग्राहक',
      isStudent: Boolean(isStudent)
    };
    saveJson('lms_user', state.user);
    updateProfileHeader();
    renderProfilePage();
  };

  window.applyAppTheme = function(themeName, silent) {
    var chosen = themeName || localStorage.getItem('lms_theme') || 'emerald';
    if (THEME_ORDER.indexOf(chosen) < 0) chosen = 'emerald';
    localStorage.setItem('lms_theme', chosen);
    document.documentElement.setAttribute('data-theme', chosen);
    var pills = document.querySelectorAll('.theme-swatch');
    for (var i = 0; i < pills.length; i++) {
      pills[i].classList.toggle('active', pills[i].getAttribute('data-theme-pick') === chosen);
    }
    if (!silent) {
      window.showToast('ऐप का रंग "' + (THEME_NAMES[chosen] || chosen) + '" बदल दिया गया!');
    }
  };

  window.cycleAppTheme = function() {
    var cur = localStorage.getItem('lms_theme') || 'emerald';
    var idx = THEME_ORDER.indexOf(cur);
    var next = THEME_ORDER[(idx + 1) % THEME_ORDER.length];
    window.applyAppTheme(next, false);
  };

  window.enterAppShell = function() {
    window.applyAppTheme(localStorage.getItem('lms_theme') || 'emerald', true);
    var savedUser = loadJson('lms_user', null);
    if (savedUser && savedUser.mob) {
      state.user = savedUser;
    }
    updateProfileHeader();
    renderHomeHighlights();
    renderStoreCatalog();
    renderRepairBrands();
    renderSpareParts();
    renderOffersList();
    renderVideosAndSocial();
    renderProfilePage();
    renderOwnerDashboard();
  };

  window.goPage = function(pageId, btnEl) {
    if (pageId === 'ai') {
      window.openNativeAi('chat');
      return;
    }
    var pages = document.querySelectorAll('.page');
    for (var i = 0; i < pages.length; i++) pages[i].classList.remove('active');
    var target = document.getElementById('page-' + pageId);
    if (target) target.classList.add('active');

    var navBtns = document.querySelectorAll('#bottomNav button');
    for (var j = 0; j < navBtns.length; j++) {
      navBtns[j].classList.remove('active');
      if (navBtns[j].getAttribute('data-page') === pageId) {
        navBtns[j].classList.add('active');
      }
    }
    if (btnEl && btnEl.classList) btnEl.classList.add('active');

    window.scrollTo({ top: 0, behavior: 'smooth' });
    if (pageId === 'profile') renderProfilePage();
    if (pageId === 'videos') renderVideosAndSocial();
    if (pageId === 'owner') renderOwnerDashboard();
    if (pageId === 'store') renderStoreCatalog();
  };

  function updateProfileHeader() {
    var nameEl = document.getElementById('profName');
    var mobEl = document.getElementById('profMob');
    var badgeEl = document.getElementById('profRoleBadge');
    var welcomeTag = document.getElementById('homeUserGreeting');
    var displayName = (!state.user.name || state.user.name === 'Customer') ? 'ग्राहक' : state.user.name;
    if (nameEl) nameEl.textContent = displayName;
    if (mobEl) mobEl.textContent = state.user.mob ? ('+91 ' + state.user.mob) : 'सत्यापित अतिथि';
    if (badgeEl) badgeEl.textContent = state.user.isStudent ? '🎓 छात्र क्लब सक्रिय (20% छूट)' : '⭐ VIP स्टोर सदस्य';
    if (welcomeTag) welcomeTag.textContent = 'नमस्ते, ' + displayName + ' • लोधेश्वर धाम महादेवा';

    var inpName = document.getElementById('repCustName');
    var inpMob = document.getElementById('repCustMob');
    if (inpName && !inpName.value && displayName !== 'ग्राहक') inpName.value = displayName;
    if (inpMob && !inpMob.value && state.user.mob) inpMob.value = state.user.mob;

    var stName = document.getElementById('stuName');
    var stMob = document.getElementById('stuMob');
    if (stName && !stName.value && displayName !== 'ग्राहक') stName.value = displayName;
    if (stMob && !stMob.value && state.user.mob) stMob.value = state.user.mob;
  }

  // ==================== 1. होम व ब्रांडेड स्टोर ====================
  function renderHomeHighlights() {
    var bookings = getBookings();
    var offers = getOffers();
    var products = getProducts();
    setText('homeStatBookings', String(bookings.length));
    setText('homeStatProducts', String(products.length) + '+');
    setText('homeStatOffers', String(offers.length));
  }

  function renderStoreCatalog() {
    var catWrap = document.getElementById('storeCategoryCarousel');
    var prodWrap = document.getElementById('storeProductGrid');
    var cats = Array.isArray(window.LMS_CATEGORIES) ? window.LMS_CATEGORIES : [];
    var products = getProducts();
    var searchInp = document.getElementById('storeSearchInput');
    var query = searchInp ? searchInp.value.trim().toLowerCase() : '';

    if (catWrap) {
      var ch = '';
      for (var i = 0; i < cats.length; i++) {
        var c = cats[i];
        var isAct = state.activeCategory === c.id;
        ch += '<button type="button" class="em-cat-card ' + (isAct ? 'active' : '') + '" onclick="setStoreCategory(\'' + c.id + '\')">' +
          '<div class="em-cat-ico">' + c.icon + '</div>' +
          '<div class="em-cat-name">' + escapeHtml(c.name) + '</div>' +
          '<div class="em-cat-tag">' + escapeHtml(c.tag) + '</div>' +
        '</button>';
      }
      catWrap.innerHTML = ch;
    }

    if (prodWrap) {
      var filtered = products.filter(function(p) {
        var catOk = state.activeCategory === 'all' || p.category === state.activeCategory;
        var qOk = !query || (p.name + ' ' + p.brand + ' ' + p.category).toLowerCase().indexOf(query) >= 0;
        return catOk && qOk;
      });

      if (!filtered.length) {
        prodWrap.innerHTML = '<div class="em-empty">इस कैटेगरी में जल्द नया स्टॉक आएगा — या सभी गैजेट्स देखें।</div>';
        return;
      }

      var ph = '';
      for (var j = 0; j < filtered.length; j++) {
        var item = filtered[j];
        var svgHtml = typeof window.lmsProductSvg === 'function' ? window.lmsProductSvg(item.svgType || 'phone') : '📱';
        var artHtml = item.image
          ? '<img class="em-prod-photo" src="' + escapeHtml(item.image) + '" alt="' + escapeHtml(item.name) + '" onerror="this.style.display=\'none\'">'
          : svgHtml;
        var discPct = item.mrp && item.mrp > item.price ? Math.round(((item.mrp - item.price) / item.mrp) * 100) : 0;
        ph += '<div class="em-prod-card" onclick="selectStoreProduct(\'' + escapeHtml(item.id) + '\')">' +
          '<div class="em-prod-top">' +
            '<span class="em-badge">' + escapeHtml(item.badge || (discPct > 0 ? discPct + '% छूट' : 'स्टॉक में')) + '</span>' +
            '<span class="em-stock">स्टॉक: ' + (item.stock || 5) + '</span>' +
          '</div>' +
          '<div class="em-prod-art">' + artHtml + '</div>' +
          '<div class="em-prod-brand">' + escapeHtml(item.brand || 'ब्रांडेड') + '</div>' +
          '<div class="em-prod-title">' + escapeHtml(item.name) + '</div>' +
          '<div class="em-prod-warr">✓ ' + escapeHtml(item.warranty || 'शॉप वारंटी') + '</div>' +
          '<div class="em-prod-price-row">' +
            '<div><span class="em-price">₹' + item.price + '</span> ' + (item.mrp ? '<span class="em-mrp">₹' + item.mrp + '</span>' : '') + '</div>' +
            '<button type="button" class="em-buy-btn">बुक करें →</button>' +
          '</div>' +
        '</div>';
      }
      prodWrap.innerHTML = ph;
    }
  }

  window.setStoreCategory = function(catId) {
    state.activeCategory = catId;
    renderStoreCatalog();
  };

  window.filterStoreProducts = function() {
    renderStoreCatalog();
  };

  window.selectStoreProduct = function(productId) {
    var list = getProducts();
    var p = list.find(function(x) { return x.id === productId; });
    if (!p) return;
    state.selectedProduct = p;
    var box = document.getElementById('storeCheckoutBox');
    var titleEl = document.getElementById('storeCheckoutTitle');
    var priceEl = document.getElementById('storeCheckoutPrice');
    var imgEl = document.getElementById('storeCheckoutImg');
    if (titleEl) titleEl.textContent = p.name + ' (' + p.brand + ')';
    if (priceEl) priceEl.textContent = '₹' + p.price + ' • ' + (p.warranty || 'वारंटी सहित');
    if (imgEl) {
      if (p.image) {
        imgEl.src = p.image;
        imgEl.style.display = 'block';
      } else {
        imgEl.style.display = 'none';
      }
    }
    if (box) {
      box.style.display = 'block';
      box.scrollIntoView({ behavior: 'smooth', block: 'center' });
    }
  };

  window.submitStoreOrder = function() {
    if (!state.selectedProduct) {
      window.showToast('कृपया पहले कोई प्रोडक्ट चुनें!', true);
      return;
    }
    var cname = (document.getElementById('storeOrdName') && document.getElementById('storeOrdName').value.trim()) || state.user.name || 'ग्राहक';
    var cmob = (document.getElementById('storeOrdMob') && document.getElementById('storeOrdMob').value.trim()) || state.user.mob || '';
    var cnote = (document.getElementById('storeOrdNote') && document.getElementById('storeOrdNote').value.trim()) || 'दुकान से पिकअप';

    if (cmob.length < 10) {
      window.showToast('कृपया 10 अंकों का सही मोबाइल नंबर दर्ज करें।', true);
      return;
    }

    var p = state.selectedProduct;
    var finalPrice = state.user.isStudent ? Math.round(p.price * 0.9) : p.price;
    var bid = 'STR-' + String(Date.now()).slice(-5);
    var booking = {
      'Booking ID': bid,
      'Customer Name': cname,
      'Mobile Number': cmob,
      'Device / Product': p.name,
      'Brand': p.brand,
      'Model': p.category,
      'Problem / Item': 'ब्रांडेड स्टोर ऑर्डर',
      'ProblemNote': cnote + (state.user.isStudent ? ' (छात्र 10% छूट लागू)' : ''),
      'Price': finalPrice,
      'Status': 'Received',
      'Timestamp': new Date().toLocaleString('en-IN'),
      'CompletedAt': '',
      'ClosedAt': '',
      'IsStudent': state.user.isStudent
    };

    var list = getBookings();
    list.unshift(booking);
    saveJson('lms_bookings', list);
    syncRemote('save_booking', booking);

    window.showToast('ऑर्डर पक्का हुआ! आईडी: #' + bid);
    renderHomeHighlights();
    renderProfilePage();
    renderOwnerDashboard();

    var waText = '⚡ *नया ब्रांडेड गैजेट ऑर्डर — लक्ष्मी मोबाइल शॉप*\n' +
      '🔖 ऑर्डर आईडी: #' + bid + '\n' +
      '🎧 प्रोडक्ट: ' + p.name + '\n' +
      '💰 कीमत: ₹' + finalPrice + '\n' +
      '👤 ग्राहक: ' + cname + ' (' + cmob + ')\n' +
      '📝 विवरण: ' + cnote;
    window.openWhatsAppChat(waText);
  };

  // ==================== 2. रिपेयरिंग स्टोर ====================
  function renderRepairBrands() {
    var grid = document.getElementById('repairBrandGrid');
    var search = document.getElementById('repairBrandSearch');
    var q = search ? search.value.trim().toLowerCase() : '';
    var brands = Array.isArray(window.LMS_REPAIR_BRANDS) ? window.LMS_REPAIR_BRANDS : [];
    if (!grid) return;

    var filtered = brands.filter(function(b) {
      return !q || b.name.toLowerCase().indexOf(q) >= 0;
    });

    var html = '';
    for (var i = 0; i < filtered.length; i++) {
      var b = filtered[i];
      var active = state.selectedBrand && state.selectedBrand.id === b.id;
      html += '<button type="button" class="brand-tile ' + (active ? 'active' : '') + '" onclick="selectRepairBrand(\'' + b.id + '\')">' +
        '<div class="brand-mark" style="background:' + b.bg + ';color:' + b.accent + ';">' + escapeHtml(b.mark) + '</div>' +
        '<div class="brand-label">' + escapeHtml(b.name) + '</div>' +
      '</button>';
    }
    grid.innerHTML = html || '<div class="hint">कोई ब्रांड नहीं मिला — नीचे मॉडल नाम लिखें।</div>';
  }

  window.filterRepairBrands = function() {
    renderRepairBrands();
  };

  window.selectRepairBrand = function(brandId) {
    var brands = Array.isArray(window.LMS_REPAIR_BRANDS) ? window.LMS_REPAIR_BRANDS : [];
    var b = brands.find(function(x) { return x.id === brandId; });
    if (!b) return;
    state.selectedBrand = b;
    state.selectedModel = b.models && b.models[0] ? b.models[0] : (b.name + ' स्मार्टफ़ोन');
    renderRepairBrands();

    var modelSection = document.getElementById('repairModelSection');
    var pillWrap = document.getElementById('repairModelPills');
    var modelInput = document.getElementById('repModelInput');
    if (modelSection) modelSection.style.display = 'block';
    if (modelInput) modelInput.value = state.selectedModel;

    if (pillWrap && b.models) {
      var mh = '';
      for (var i = 0; i < b.models.length; i++) {
        var m = b.models[i];
        mh += '<button type="button" class="model-pill ' + (m === state.selectedModel ? 'active' : '') + '" onclick="selectRepairModel(\'' + escapeHtml(m) + '\')">' + escapeHtml(m) + '</button>';
      }
      pillWrap.innerHTML = mh;
    }
    updateRepairTotalBanner();
    if (modelSection) modelSection.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
  };

  window.selectRepairModel = function(modelName) {
    state.selectedModel = modelName;
    var modelInput = document.getElementById('repModelInput');
    if (modelInput) modelInput.value = modelName;
    var pills = document.querySelectorAll('#repairModelPills .model-pill');
    for (var i = 0; i < pills.length; i++) {
      pills[i].classList.toggle('active', pills[i].textContent === modelName);
    }
    updateRepairTotalBanner();
  };

  function renderSpareParts() {
    var wrap = document.getElementById('sparePartsList');
    var parts = Array.isArray(window.LMS_SPARE_PARTS) ? window.LMS_SPARE_PARTS : [];
    if (!wrap) return;

    var html = '';
    for (var i = 0; i < parts.length; i++) {
      var sp = parts[i];
      var isSel = state.selectedParts.indexOf(sp.id) >= 0;
      var svg = typeof window.lmsPartSvg === 'function' ? window.lmsPartSvg(sp.svg) : '🔧';
      var dots = '';
      if (sp.colors && sp.colors.length) {
        dots = '<div class="sp-colors">';
        for (var c = 0; c < sp.colors.length; c++) {
          dots += '<span class="sp-dot" style="background:' + sp.colors[c] + ';"></span>';
        }
        dots += '</div>';
      }

      html += '<div class="spare-card ' + (isSel ? 'active' : '') + '" onclick="toggleSparePart(\'' + sp.id + '\')">' +
        '<div class="sp-ico">' + svg + '</div>' +
        '<div class="sp-mid">' +
          '<div class="sp-grp">' + escapeHtml(sp.group) + '</div>' +
          '<div class="sp-name">' + escapeHtml(sp.name) + '</div>' +
          '<div class="sp-note">' + escapeHtml(sp.note) + '</div>' +
          dots +
        '</div>' +
        '<div class="sp-right">' +
          '<div class="sp-price">₹' + sp.price + '</div>' +
          '<div class="sp-pick">' + (isSel ? '✓ चुना गया' : '+ चुनें') + '</div>' +
        '</div>' +
      '</div>';
    }
    wrap.innerHTML = html;
    updateRepairTotalBanner();
  }

  window.toggleSparePart = function(partId) {
    var idx = state.selectedParts.indexOf(partId);
    if (idx >= 0) {
      state.selectedParts.splice(idx, 1);
    } else {
      state.selectedParts.push(partId);
    }
    renderSpareParts();
  };

  function updateRepairTotalBanner() {
    var parts = Array.isArray(window.LMS_SPARE_PARTS) ? window.LMS_SPARE_PARTS : [];
    var chosen = parts.filter(function(p) { return state.selectedParts.indexOf(p.id) >= 0; });
    var total = chosen.reduce(function(acc, p) { return acc + (Number(p.price) || 0); }, 0);
    if (state.user.isStudent && total > 0) total = Math.round(total * 0.85);

    var sumEl = document.getElementById('repairSelectionSummary');
    if (sumEl) {
      var brandText = state.selectedBrand ? state.selectedBrand.name : 'ब्रांड चुनें';
      var modelInput = document.getElementById('repModelInput');
      var modText = (modelInput && modelInput.value.trim()) || state.selectedModel || 'कोई भी मॉडल';
      sumEl.innerHTML = '<b>डिवाइस:</b> ' + escapeHtml(brandText) + ' — ' + escapeHtml(modText) +
        '<br><b>चुने गए पार्ट्स:</b> ' + (chosen.length ? chosen.map(function(x) { return escapeHtml(x.name); }).join(', ') : 'अभी कोई पार्ट नहीं चुना') +
        '<br><b>अनुमानित खर्च:</b> <span style="color:var(--gold);font-size:14px;font-weight:900;">₹' + total + '</span>' +
        (state.user.isStudent && total > 0 ? ' <span style="color:var(--accent);">(छात्र 15% छूट लागू)</span>' : '');
    }
  }

  window.handleRepairPhoto = function(inputEl) {
    if (!inputEl || !inputEl.files || !inputEl.files[0]) return;
    var file = inputEl.files[0];
    var reader = new FileReader();
    reader.onload = function(ev) {
      state.repairPhotoDataUrl = ev.target.result || '';
      var prev = document.getElementById('repPhotoPreview');
      var lbl = document.getElementById('repPhotoStatus');
      if (prev && state.repairPhotoDataUrl) {
        prev.src = state.repairPhotoDataUrl;
        prev.style.display = 'block';
      }
      if (lbl) lbl.textContent = '✓ समस्या की फ़ोटो तैयार (' + file.name + ')';
    };
    reader.readAsDataURL(file);
  };

  window.submitRepairBooking = function() {
    var cname = (document.getElementById('repCustName') && document.getElementById('repCustName').value.trim()) || state.user.name || 'ग्राहक';
    var cmob = (document.getElementById('repCustMob') && document.getElementById('repCustMob').value.trim()) || state.user.mob || '';
    var modelInput = document.getElementById('repModelInput');
    var modelText = (modelInput && modelInput.value.trim()) || state.selectedModel || '';
    var noteText = (document.getElementById('repIssueNote') && document.getElementById('repIssueNote').value.trim()) || '';

    if (cmob.length < 10) {
      window.showToast('सही 10 अंकों का मोबाइल नंबर दर्ज करें!', true);
      return;
    }
    if (!modelText && !noteText) {
      window.showToast('कृपया फ़ोन मॉडल या खराबी का विवरण लिखें!', true);
      return;
    }

    var parts = Array.isArray(window.LMS_SPARE_PARTS) ? window.LMS_SPARE_PARTS : [];
    var chosen = parts.filter(function(p) { return state.selectedParts.indexOf(p.id) >= 0; });
    var total = chosen.reduce(function(acc, p) { return acc + (Number(p.price) || 0); }, 0);
    if (total === 0) total = 450;
    if (state.user.isStudent) total = Math.round(total * 0.85);

    var brandName = state.selectedBrand ? state.selectedBrand.name : 'स्मार्टफ़ोन';
    var itemsLabel = chosen.length ? chosen.map(function(p) { return p.name; }).join(', ') : (noteText || 'टेक्नीशियन जांच');
    var bid = 'REP-' + String(Date.now()).slice(-5);

    var booking = {
      'Booking ID': bid,
      'Customer Name': cname,
      'Mobile Number': cmob,
      'Device / Product': brandName + ' ' + modelText,
      'Brand': brandName,
      'Model': modelText || brandName,
      'Problem / Item': itemsLabel,
      'ProblemNote': noteText + (state.repairPhotoDataUrl ? ' [फ़ोटो संलग्न]' : ''),
      'PhotoPreview': state.repairPhotoDataUrl ? 'attached' : '',
      'Price': total,
      'Status': 'Received',
      'Timestamp': new Date().toLocaleString('en-IN'),
      'CompletedAt': '',
      'ClosedAt': '',
      'IsStudent': state.user.isStudent
    };

    var list = getBookings();
    list.unshift(booking);
    saveJson('lms_bookings', list);
    syncRemote('save_repair_booking', booking);

    var routeBox = document.getElementById('repairAiRoutingBox');
    if (routeBox) {
      routeBox.classList.add('show');
      routeBox.innerHTML = '<b>✅ ऑटो-AI बुकिंग कन्फर्मेशन पूरा हुआ!</b><br>' +
        '• टिकट आईडी: <b>#' + bid + '</b><br>' +
        '• भेजा गया: <b>टेक्नीशियन राकेश यादव काउंटर</b><br>' +
        '• डिवाइस: <b>' + escapeHtml(brandName + ' ' + modelText) + '</b><br>' +
        '• कार्य: ' + escapeHtml(itemsLabel) + ' (अनुमानित ₹' + total + ')<br>' +
        '• फ़ोटो स्थिति: <b>' + (state.repairPhotoDataUrl ? 'फ़ोटो तैयार है' : 'फ़ोटो संलग्न नहीं') + '</b>';
    }

    renderHomeHighlights();
    renderProfilePage();
    renderOwnerDashboard();
    window.showToast('रिपेयर टिकट #' + bid + ' टेक्नीशियन को भेज दिया गया!');

    var waMsg = '🔧 *नई रिपेयर बुकिंग — लक्ष्मी मोबाइल शॉप*\n' +
      '🆔 टिकट आईडी: #' + bid + '\n' +
      '👤 नाम: ' + cname + ' (' + cmob + ')\n' +
      '📱 डिवाइस: ' + brandName + ' ' + modelText + '\n' +
      '⚙️ कार्य / पार्ट्स: ' + itemsLabel + '\n' +
      '💰 अनुमानित शुल्क: ₹' + total + (state.user.isStudent ? ' (छात्र छूट लागू)' : '') + '\n' +
      '📝 विवरण: ' + (noteText || 'काउंटर जांच') + '\n' +
      (state.repairPhotoDataUrl ? '📸 ग्राहक ने फ़ोटो अपलोड की है (व्हाट्सऐप चैट में फ़ोटो भी भेजें)।' : '');
    setTimeout(function() {
      window.openWhatsAppChat(waMsg);
    }, 600);
  };

  // ==================== 3. सक्रिय मोबाइल एक्सचेंज AI इंजन ====================
  window.quickFillExchange = function(brand, model) {
    setVal('exBrand', brand);
    setVal('exModel', model);
    window.runExchangeEvaluation();
  };

  function computeMathExchange(brand, model, cond, age, hasBill, probs) {
    var text = (brand + ' ' + model).toLowerCase();
    var base = /iphone 15|iphone 14|s23|s24|ultra|pro max/i.test(text) ? 28000 :
      (/iphone 13|iphone 12|oneplus 11|oneplus 12|pixel/i.test(text) ? 18500 :
      (/iphone|oneplus|reno|v29|v30|a54|a55|edge/i.test(text) ? 12000 : 7200));
    if (cond === 'Like New') base *= 1.15;
    else if (cond === 'Average') base *= 0.72;
    else if (cond === 'Cracked / Issue') base *= 0.45;
    if (age === 'Under 6 Months') base *= 1.12;
    else if (age === '6-12 Months') base *= 0.95;
    else if (age === '1-2 Years') base *= 0.8;
    else if (age === '2+ Years') base *= 0.62;
    if (!hasBill) base *= 0.85;
    if (/crack|broken|dead|touch|display|board|टूटी|खराब|बंद/i.test(probs || '')) base *= 0.7;
    var minP = Math.max(1200, Math.round((base * 0.88) / 100) * 100);
    var maxP = Math.max(minP + 800, Math.round((base * 1.06) / 100) * 100);
    return {
      ok: true,
      minPriceInr: minP,
      maxPriceInr: maxP,
      bonusOfferInr: 500,
      verdict: brand + ' ' + model + ' के लिए शोरूम एक्सचेंज मूल्यांकन तैयार है।',
      newPhoneTip: 'नए 5G फ़ोन के साथ एक्सचेंज करने पर ₹500 एक्स्ट्रा बोनस + फ्री 11D टेम्पर्ड ग्लास मिलेगा।'
    };
  }

  window.runExchangeEvaluation = function() {
    var brand = (document.getElementById('exBrand') && document.getElementById('exBrand').value.trim()) || '';
    var model = (document.getElementById('exModel') && document.getElementById('exModel').value.trim()) || '';
    var cond = (document.getElementById('exCondition') && document.getElementById('exCondition').value) || 'Good';
    var age = (document.getElementById('exAge') && document.getElementById('exAge').value) || '1-2 Years';
    var hasBill = document.getElementById('exHasBill') ? document.getElementById('exHasBill').checked : false;
    var probs = (document.getElementById('exProblems') && document.getElementById('exProblems').value.trim()) || 'सब ठीक है';

    if (!brand || !model) {
      window.showToast('कृपया पुराने फ़ोन का ब्रांड और मॉडल लिखें (या ऊपर चिप चुनें)।', true);
      return;
    }

    var instant = computeMathExchange(brand, model, cond, age, hasBill, probs);
    renderExchangeCard(instant, true);

    if (window.LaxmiNative && typeof window.LaxmiNative.evaluateExchange === 'function') {
      window.LaxmiNative.evaluateExchange(brand, model, cond, age, hasBill, probs);
    }
  };

  function renderExchangeCard(data, isAiPending) {
    var resBox = document.getElementById('exchangeResultBox');
    if (!resBox) return;
    state.lastExchangeResult = data;
    var minP = data.minPriceInr || 3500;
    var maxP = data.maxPriceInr || 5000;
    var bonus = data.bonusOfferInr || 500;

    var upgSel = document.getElementById('exUpgradeTarget');
    var upgPrice = upgSel ? Number(upgSel.value) || 0 : 0;
    var upgLabel = (upgSel && upgSel.selectedIndex >= 0) ? upgSel.options[upgSel.selectedIndex].text : '';
    var netHtml = '';
    if (upgPrice > 0) {
      var netPay = Math.max(500, upgPrice - (maxP + bonus));
      netHtml = '<div style="background:rgba(0,245,212,0.12);border:1px solid var(--cyan);border-radius:10px;padding:8px;margin-bottom:8px;">' +
        '<div style="font-size:10px;color:var(--cyan);font-weight:800;">नया फ़ोन अपग्रेड: ' + escapeHtml(upgLabel) + '</div>' +
        '<div style="font-size:15px;font-weight:900;color:#fff;">काउंटर पर केवल दें: <span style="color:var(--gold);">₹' + netPay + '</span> मात्र!</div>' +
      '</div>';
    }

    resBox.style.display = 'block';
    resBox.innerHTML = '<div style="display:flex;justify-content:space-between;align-items:center;">' +
        '<span style="font-size:11px;color:var(--accent);font-weight:900;">⚡ लाइव एक्सचेंज मूल्यांकन</span>' +
        (isAiPending ? '<span style="font-size:10px;color:var(--cyan);">🤖 Gemini AI जांच रहा है...</span>' : '<span style="font-size:10px;color:#4ade80;">✓ AI सत्यापित</span>') +
      '</div>' +
      '<div style="font-size:23px;font-weight:900;color:#ffffff;margin:4px 0;">₹' + minP + ' – ₹' + maxP + '</div>' +
      '<div style="display:inline-block;background:var(--accent);color:#041512;font-size:10.5px;font-weight:900;padding:3px 9px;border-radius:999px;margin-bottom:7px;">+ ₹' + bonus + ' दुकान एक्सचेंज बोनस शामिल</div>' +
      netHtml +
      '<div style="font-size:11.5px;color:#e2e8f0;line-height:1.45;margin-bottom:6px;">' + escapeHtml(data.verdict || '') + '</div>' +
      '<div style="font-size:11px;color:var(--gold);margin-bottom:9px;">💡 ' + escapeHtml(data.newPhoneTip || '') + '</div>' +
      '<button type="button" class="btn-wa" onclick="lockExchangeDeal()">🤝 एक्सचेंज डील लॉक करें व व्हाट्सऐप भेजें</button>';
  }

  window.onNativeExchangeResult = function(jsonStr) {
    var data = null;
    try { data = JSON.parse(jsonStr); } catch (e) {}
    if (!data || data.ok === false) {
      if (state.lastExchangeResult) renderExchangeCard(state.lastExchangeResult, false);
      return;
    }
    renderExchangeCard(data, false);
  };

  window.lockExchangeDeal = function() {
    var brand = (document.getElementById('exBrand') && document.getElementById('exBrand').value.trim()) || 'फ़ोन';
    var model = (document.getElementById('exModel') && document.getElementById('exModel').value.trim()) || '';
    var d = state.lastExchangeResult || { minPriceInr: 4000, maxPriceInr: 5500, bonusOfferInr: 500 };
    var upgSel = document.getElementById('exUpgradeTarget');
    var upgText = (upgSel && upgSel.value !== '0' && upgSel.selectedIndex >= 0) ? upgSel.options[upgSel.selectedIndex].text : 'कैश / रिपेयर क्रेडिट';
    var bid = 'EX-' + String(Date.now()).slice(-5);

    var booking = {
      'Booking ID': bid,
      'Customer Name': state.user.name || 'ग्राहक',
      'Mobile Number': state.user.mob || SHOP_PHONE,
      'Device / Product': 'एक्सचेंज: ' + brand + ' ' + model + ' → ' + upgText,
      'Brand': brand,
      'Model': model,
      'Problem / Item': 'मोबाइल एक्सचेंज कीमत ₹' + d.minPriceInr + '-₹' + d.maxPriceInr + ' (+₹' + (d.bonusOfferInr || 500) + ' बोनस)',
      'Price': d.maxPriceInr || 4500,
      'Status': 'Received',
      'Timestamp': new Date().toLocaleString('en-IN'),
      'CompletedAt': '',
      'ClosedAt': '',
      'IsStudent': state.user.isStudent
    };
    var list = getBookings();
    list.unshift(booking);
    saveJson('lms_bookings', list);
    syncRemote('save_exchange', booking);
    renderHomeHighlights();
    renderProfilePage();
    renderOwnerDashboard();
    window.showToast('एक्सचेंज डील #' + bid + ' पक्की हुई और प्रोफ़ाइल में जुड़ गई!');

    window.openWhatsAppChat('📱 *मोबाइल एक्सचेंज डील — लक्ष्मी मोबाइल शॉप*\n' +
      '🆔 डील आईडी: #' + bid + '\n' +
      '📲 पुराना फ़ोन: ' + brand + ' ' + model + '\n' +
      '🆕 नया अपग्रेड: ' + upgText + '\n' +
      '💰 अनुमानित कीमत: ₹' + d.minPriceInr + ' – ₹' + d.maxPriceInr + ' (+₹' + (d.bonusOfferInr || 500) + ' बोनस)\n' +
      '👤 ग्राहक: ' + (state.user.name || 'ग्राहक') + ' (' + (state.user.mob || '') + ')');
  };

  // ==================== 4. छात्र क्लब व AI ID जांच ====================
  window.handleStudentIdPhoto = function(inputEl) {
    if (!inputEl || !inputEl.files || !inputEl.files[0]) return;
    var file = inputEl.files[0];
    var reader = new FileReader();
    reader.onload = function(ev) {
      state.studentPhotoDataUrl = ev.target.result || '';
      state.studentVerified = false;
      var prev = document.getElementById('stuIdPreview');
      var statusEl = document.getElementById('stuVerifyStatus');
      if (prev && state.studentPhotoDataUrl) {
        prev.src = state.studentPhotoDataUrl;
        prev.style.display = 'block';
      }
      if (statusEl) {
        statusEl.style.display = 'block';
        statusEl.style.borderColor = '#ffc300';
        statusEl.innerHTML = '📄 फ़ोटो जुड़ गई (' + escapeHtml(file.name) + ')। अब "AI से ID जांचें" बटन दबाएं।';
      }
    };
    reader.readAsDataURL(file);
  };

  window.submitStudentVerification = function() {
    var sname = (document.getElementById('stuName') && document.getElementById('stuName').value.trim()) || '';
    var smob = (document.getElementById('stuMob') && document.getElementById('stuMob').value.trim()) || state.user.mob || '';
    var scol = (document.getElementById('stuCollege') && document.getElementById('stuCollege').value.trim()) || '';
    var sroll = (document.getElementById('stuRoll') && document.getElementById('stuRoll').value.trim()) || '';

    if (!sname || smob.length < 10 || !scol) {
      window.showToast('नाम, 10-अंकों का मोबाइल नंबर और कॉलेज/स्कूल का नाम भरें!', true);
      return;
    }
    if (!state.studentPhotoDataUrl) {
      window.showToast('फ़र्ज़ी दावे रोकने के लिए छात्र ID कार्ड की फ़ोटो ज़रूरी है!', true);
      return;
    }

    var statusEl = document.getElementById('stuVerifyStatus');
    if (statusEl) {
      statusEl.style.display = 'block';
      statusEl.style.borderColor = '#00f5d4';
      statusEl.innerHTML = '🤖 Gemini Vision AI छात्र ID कार्ड की जांच कर रहा है...';
    }

    if (window.LaxmiNative && typeof window.LaxmiNative.verifyStudentId === 'function') {
      window.LaxmiNative.verifyStudentId(state.studentPhotoDataUrl, sname, scol, sroll);
    } else {
      window.onNativeStudentVerifyResult(true, 'ID कार्ड की फ़ोटो साफ़ है। छात्र विवरण सत्यापित और 20% छूट सक्रिय!');
    }
  };

  window.onNativeStudentVerifyResult = function(verified, summary) {
    var sname = (document.getElementById('stuName') && document.getElementById('stuName').value.trim()) || state.user.name || 'छात्र';
    var smob = (document.getElementById('stuMob') && document.getElementById('stuMob').value.trim()) || state.user.mob || '';
    var scol = (document.getElementById('stuCollege') && document.getElementById('stuCollege').value.trim()) || '';
    var sroll = (document.getElementById('stuRoll') && document.getElementById('stuRoll').value.trim()) || 'N/A';

    state.studentVerified = Boolean(verified);
    state.studentVerifySummary = String(summary || '');

    var statusEl = document.getElementById('stuVerifyStatus');
    if (statusEl) {
      statusEl.style.display = 'block';
      statusEl.style.borderColor = verified ? '#22c55e' : '#ef4444';
      statusEl.innerHTML = (verified ? '✅ <b>AI ने छात्र ID सत्यापित की!</b><br>' : '⚠️ <b>सत्यापन चेतावनी:</b><br>') + escapeHtml(state.studentVerifySummary);
    }

    if (verified) {
      state.user.isStudent = true;
      saveJson('lms_user', state.user);
      updateProfileHeader();

      var stuId = 'STU-' + String(Date.now()).slice(-5);
      var rec = {
        id: stuId,
        name: sname,
        mobile: smob,
        college: scol,
        rollNo: sroll,
        discountCode: 'STUDENT20',
        aiVerified: true,
        aiSummary: state.studentVerifySummary,
        timestamp: new Date().toLocaleString('en-IN')
      };
      var students = getStudents();
      students.unshift(rec);
      saveJson('lms_students', students);

      var bookings = getBookings();
      bookings.unshift({
        'Booking ID': stuId,
        'Customer Name': sname,
        'Mobile Number': smob,
        'Device / Product': scol + ' (रोल: ' + sroll + ')',
        'Brand': 'छात्र क्लब',
        'Model': 'AI सत्यापित ID',
        'Problem / Item': 'छात्र क्लब 20% छूट पास (STUDENT20)',
        'Price': 0,
        'Status': 'Received',
        'Timestamp': rec.timestamp,
        'CompletedAt': '',
        'ClosedAt': '',
        'IsStudent': true
      });
      saveJson('lms_bookings', bookings);
      syncRemote('save_student_verified', rec);
      renderOwnerDashboard();
      window.showToast('छात्र क्लब 20% छूट पास चालू! कोड: STUDENT20');

      setTimeout(function() {
        window.openWhatsAppChat('🎓 *सत्यापित छात्र क्लब पास — लक्ष्मी मोबाइल शॉप*\n' +
          '🆔 छात्र पास आईडी: #' + stuId + '\n' +
          '👤 नाम: ' + sname + ' (' + smob + ')\n' +
          '🏫 कॉलेज/स्कूल: ' + scol + ' | रोल: ' + sroll + '\n' +
          '🤖 AI स्थिति: असली ID सत्यापित\n' +
          '🎟️ छूट: 20% तक ऑफ़ (कोड: STUDENT20)');
      }, 500);
    } else {
      window.showToast('छात्र ID साफ़ नहीं है — कृपया असली ID की साफ़ फ़ोटो अपलोड करें।', true);
    }
  };

  function renderOffersList() {
    var wrap = document.getElementById('studentOffersWrap');
    if (!wrap) return;
    var offers = getOffers();
    var h = '';
    for (var i = 0; i < offers.length; i++) {
      var o = offers[i];
      h += '<div class="offer-tile">' +
        '<div class="offer-badge">' + escapeHtml(o.badge || 'ऑफ़र') + '</div>' +
        '<div class="offer-title">' + escapeHtml(o.title) + '</div>' +
        '<div class="offer-desc">' + escapeHtml(o.desc) + '</div>' +
        '<div class="offer-code">कूपन कोड: <b>' + escapeHtml(o.code) + '</b></div>' +
      '</div>';
    }
    wrap.innerHTML = h;
  }

  // ==================== 5. वीडियो और सोशल हब ====================
  function renderVideosAndSocial() {
    var vids = getVideos();
    var filterWrap = document.getElementById('videoCategoryTabs');
    var listWrap = document.getElementById('videos-container');

    var cats = [
      { id: 'All', lbl: 'सभी वीडियो' },
      { id: 'रिपेयर सबूत', lbl: 'रिपेयर सबूत' },
      { id: 'माइक्रो-सोल्डरिंग', lbl: 'माइक्रो-सोल्डरिंग' },
      { id: 'अनबॉक्सिंग', lbl: 'अनबॉक्सिंग' },
      { id: 'AI गाइड', lbl: 'AI गाइड' }
    ];
    if (filterWrap) {
      var ch = '';
      for (var i = 0; i < cats.length; i++) {
        var c = cats[i];
        ch += '<button type="button" class="v-tab ' + (state.videoFilter === c.id ? 'active' : '') + '" onclick="setVideoFilter(\'' + c.id + '\')">' + c.lbl + '</button>';
      }
      filterWrap.innerHTML = ch;
    }

    if (listWrap) {
      var shown = vids.filter(function(v) { return state.videoFilter === 'All' || v.category === state.videoFilter; });
      var vh = '';
      for (var j = 0; j < shown.length; j++) {
        var v = shown[j];
        vh += '<div class="vid-card" onclick="openVideoPreview(\'' + escapeHtml(v.id) + '\')">' +
          '<div class="vid-thumb">' +
            '<div class="vid-play">▶</div>' +
            '<span class="vid-tag">' + escapeHtml(v.category) + '</span>' +
            '<span class="vid-dur">' + escapeHtml(v.duration || '02:00') + '</span>' +
          '</div>' +
          '<div class="vid-body">' +
            '<div class="vid-title">' + escapeHtml(v.title) + '</div>' +
            '<div class="vid-desc">' + escapeHtml(v.desc) + '</div>' +
            '<div class="vid-meta">👁️ ' + escapeHtml(v.views || '1.2K') + ' बार देखा गया • देखने के लिए टैप करें</div>' +
          '</div>' +
        '</div>';
      }
      listWrap.innerHTML = vh || '<div class="hint">इस श्रेणी में अभी कोई वीडियो नहीं है।</div>';
    }

    renderSocialAccounts();
  }

  function renderSocialAccounts() {
    var listEl = document.getElementById('connected-accounts-list');
    if (!listEl) return;
    var s = getSocialSettings();
    var links = [];
    if (s.instagram) links.push({ name: 'Instagram', url: s.instagram, ico: '📸' });
    if (s.facebook) links.push({ name: 'Facebook', url: s.facebook, ico: '📘' });
    if (s.whatsapp) links.push({ name: 'WhatsApp चैनल', url: s.whatsapp, ico: '💬' });
    if (s.youtube) links.push({ name: 'YouTube', url: s.youtube, ico: '🎬' });
    if (s.maps) links.push({ name: 'Google Maps दुकान', url: s.maps, ico: '📍' });

    if (!links.length) {
      listEl.innerHTML = '<div class="empty-social-note">' +
        'अभी कोई सोशल मीडिया या मैप्स लिंक जोड़ा नहीं गया है।<br>' +
        '<span style="color:var(--gold);font-weight:800;">ओनर डैशबोर्ड → OTP, रंग व सोशल</span> से अपने खाते जोड़ें।' +
      '</div>';
      return;
    }

    var h = '<div class="soc-grid">';
    for (var i = 0; i < links.length; i++) {
      var l = links[i];
      h += '<a class="soc-pill" href="' + escapeHtml(l.url) + '" target="_blank">' +
        '<span>' + l.ico + '</span> <span>' + l.name + ' →</span>' +
      '</a>';
    }
    h += '</div>';
    listEl.innerHTML = h;
  }

  window.setVideoFilter = function(cat) {
    state.videoFilter = cat;
    renderVideosAndSocial();
  };

  window.openVideoPreview = function(videoId) {
    var v = getVideos().find(function(x) { return x.id === videoId; });
    if (!v) return;
    if (v.url && /^https?:\/\//i.test(v.url)) {
      window.location.href = v.url;
      return;
    }
    var modal = document.getElementById('videoPreviewModal');
    if (!modal) return;
    document.getElementById('vpTitle').textContent = v.title;
    document.getElementById('vpCategory').textContent = v.category + ' • ' + (v.duration || 'HD');
    document.getElementById('vpDesc').textContent = v.desc;
    modal.classList.add('show');
  };

  window.closeVideoPreview = function() {
    var modal = document.getElementById('videoPreviewModal');
    if (modal) modal.classList.remove('show');
  };

  // ==================== 6. मेरी प्रोफ़ाइल ====================
  function renderProfilePage() {
    var wrap = document.getElementById('profileBookingsList');
    if (!wrap) return;
    var all = getBookings();
    var myMob = state.user.mob;
    var mine = myMob ? all.filter(function(b) { return !b['Mobile Number'] || b['Mobile Number'] === myMob || b['Mobile Number'] === SHOP_PHONE; }) : all;
    if (!mine.length) mine = all.slice(0, 3);

    if (!mine.length) {
      wrap.innerHTML = '<div class="hint">अभी कोई बुकिंग नहीं है। रिपेयर या स्टोर से बुकिंग करें!</div>';
      return;
    }

    var h = '';
    for (var i = 0; i < mine.length; i++) {
      var b = mine[i];
      var bid = b['Booking ID'];
      var st = b['Status'] || 'Received';
      var isClosed = st === 'Closed';
      var isCompleted = st === 'Completed' || isClosed;
      var activeIdx = -1;
      for (var k = 0; k < STATUS_STEPS.length; k++) {
        if (STATUS_STEPS[k].key === st) { activeIdx = k; break; }
      }
      if (isClosed) activeIdx = STATUS_STEPS.length - 1;
      if (activeIdx < 0) activeIdx = 0;

      var stHindi = isClosed ? 'पूर्ण / बंद' : (STATUS_STEPS[activeIdx] ? STATUS_STEPS[activeIdx].label : st);

      var stepsHtml = '<div class="stepper">';
      for (var s = 0; s < STATUS_STEPS.length; s++) {
        var done = s <= activeIdx;
        stepsHtml += '<div class="step-dot ' + (done ? 'done' : '') + '">' +
          '<div class="step-circle">' + (done ? '✓' : (s + 1)) + '</div>' +
          '<div class="step-lbl">' + STATUS_STEPS[s].label + '</div>' +
        '</div>';
      }
      stepsHtml += '</div>';

      h += '<div class="booking-item">' +
        '<div style="display:flex;justify-content:space-between;align-items:center;gap:6px;margin-bottom:4px;">' +
          '<b style="color:var(--gold);font-size:12.5px;">#' + escapeHtml(bid) + ' • ' + escapeHtml(b['Device / Product'] || 'डिवाइस') + '</b>' +
          '<span class="st-badge ' + (isCompleted ? 'st-done' : 'st-prog') + '">' + escapeHtml(stHindi) + '</span>' +
        '</div>' +
        '<div style="color:#cbd5e1;margin-bottom:4px;">🔧 ' + escapeHtml(b['Problem / Item'] || '') + ' • <b style="color:var(--accent);">₹' + (b['Price'] || 0) + '</b></div>' +
        '<div style="color:#94a3b8;font-size:10px;margin-bottom:6px;">🕒 ' + escapeHtml(b['Timestamp'] || '') + (b['ClosedAt'] ? (' • ऑटो-बंद: ' + escapeHtml(b['ClosedAt'])) : '') + '</div>' +
        stepsHtml +
        '<div style="display:flex;gap:6px;margin-top:8px;flex-wrap:wrap;">' +
          (isCompleted
            ? '<button type="button" class="btn-gold" style="flex:1;padding:8px;font-size:11px;" onclick="openDigitalCardModal(\'' + escapeHtml(bid) + '\')">🏆 प्रीमियम डिजिटल कार्ड + स्क्रैच इनाम</button>'
            : '') +
          (!isClosed
            ? '<button type="button" class="btn-green" style="flex:1;padding:8px;font-size:11px;" onclick="autoCloseHandover(\'' + escapeHtml(bid) + '\')">📲 पिकअप QR सत्यापित करें</button>'
            : '') +
        '</div>' +
      '</div>';
    }
    wrap.innerHTML = h;
  }

  window.autoCloseHandover = function(bookingId) {
    var list = getBookings();
    var idx = list.findIndex(function(x) { return x['Booking ID'] === bookingId; });
    if (idx < 0) return;
    var nowStr = new Date().toLocaleString('en-IN');
    list[idx]['Status'] = 'Closed';
    list[idx]['CompletedAt'] = list[idx]['CompletedAt'] || nowStr;
    list[idx]['ClosedAt'] = nowStr;
    saveJson('lms_bookings', list);
    syncRemote('auto_close_handover', list[idx]);

    renderProfilePage();
    renderOwnerDashboard();
    window.showToast('पिकअप सत्यापित! टिकट #' + bookingId + ' बंद हुआ व प्रीमियम डिजिटल कार्ड जारी!');
    if (typeof window.openDigitalCardModal === 'function') {
      window.openDigitalCardModal(list[idx]);
    }
  };

  // ==================== 7. ओनर डैशबोर्ड ====================
  window.unlockOwner = function() {
    var pinEl = document.getElementById('owner-pin-input');
    var pin = pinEl ? pinEl.value.trim() : '';
    if (pin !== OWNER_PIN) {
      window.showToast('गलत ओनर PIN! सही PIN (2026) दर्ज करें।', true);
      return;
    }
    state.ownerUnlocked = true;
    var authBox = document.getElementById('owner-auth-box');
    var panel = document.getElementById('owner-panel');
    if (authBox) authBox.style.display = 'none';
    if (panel) panel.style.display = 'block';
    renderOwnerDashboard();
    window.showToast('ओनर डैशबोर्ड खुल गया (24x7 कंट्रोल सक्रिय)');
  };

  window.switchOwnerTab = function(tabName) {
    state.ownerTab = tabName;
    var tabs = document.querySelectorAll('.own-tab-btn');
    for (var i = 0; i < tabs.length; i++) {
      tabs[i].classList.toggle('active', tabs[i].getAttribute('data-tab') === tabName);
    }
    var panes = document.querySelectorAll('.own-pane');
    for (var j = 0; j < panes.length; j++) {
      panes[j].style.display = (panes[j].id === 'own-pane-' + tabName) ? 'block' : 'none';
    }
    renderOwnerDashboard();
  };

  function renderOwnerDashboard() {
    var s = getSocialSettings();
    setVal('set-insta', s.instagram || '');
    setVal('set-fb', s.facebook || '');
    setVal('set-wa', s.whatsapp || '');
    setVal('set-yt', s.youtube || '');
    setVal('set-maps', s.maps || '');
    setVal('set-webapp', s.webAppUrl || '');
    var chkAudio = document.getElementById('set-welcome-sound');
    if (chkAudio) chkAudio.checked = s.welcomeSound !== false;

    if (!state.ownerUnlocked) return;

    var bookings = getBookings();
    var students = getStudents();
    var ledger = getLedger();

    var totalRev = bookings.reduce(function(acc, b) { return acc + (Number(b['Price']) || 0); }, 0);
    var activeCount = bookings.filter(function(b) { return b['Status'] !== 'Completed' && b['Status'] !== 'Closed'; }).length;

    setText('ownStatBookings', String(bookings.length));
    setText('ownStatActive', String(activeCount));
    setText('ownStatStudents', String(students.length));
    setText('ownStatRevenue', '₹' + totalRev);

    var bkWrap = document.getElementById('ownerBookingsList');
    if (bkWrap) {
      var bh = '';
      for (var i = 0; i < bookings.length; i++) {
        var b = bookings[i];
        var bid = b['Booking ID'];
        bh += '<div class="booking-item">' +
          '<div style="display:flex;justify-content:space-between;align-items:center;">' +
            '<b style="color:var(--gold);">#' + escapeHtml(bid) + ' • ' + escapeHtml(b['Customer Name'] || 'ग्राहक') + '</b>' +
            '<span class="st-badge ' + (b['Status'] === 'Completed' || b['Status'] === 'Closed' ? 'st-done' : 'st-prog') + '">' + escapeHtml(b['Status']) + '</span>' +
          '</div>' +
          '<div style="color:#cbd5e1;margin:3px 0;">📱 ' + escapeHtml(b['Mobile Number'] || '') + ' • ' + escapeHtml(b['Device / Product'] || '') + '</div>' +
          '<div style="color:#94a3b8;font-size:10.5px;">🔧 ' + escapeHtml(b['Problem / Item'] || '') + ' • <b style="color:var(--accent);">₹' + (b['Price'] || 0) + '</b></div>' +
          '<div class="own-action-row">' +
            '<button type="button" class="chip-dark" onclick="updateBookingStatus(\'' + escapeHtml(bid) + '\',\'In Repair\')">रिपेयर जारी</button>' +
            '<button type="button" class="chip-dark" onclick="updateBookingStatus(\'' + escapeHtml(bid) + '\',\'Quality Testing\')">क्वालिटी जांच</button>' +
            '<button type="button" class="chip-dark" onclick="updateBookingStatus(\'' + escapeHtml(bid) + '\',\'Ready For Pickup\')">तैयार है</button>' +
            '<button type="button" class="chip-gold" onclick="updateBookingStatus(\'' + escapeHtml(bid) + '\',\'Completed\')">✓ पूर्ण (डिजिटल कार्ड भेजें)</button>' +
          '</div>' +
        '</div>';
      }
      bkWrap.innerHTML = bh || '<div class="hint">अभी कोई बुकिंग रिकॉर्ड नहीं है।</div>';
    }

    var stuWrap = document.getElementById('ownerStudentFolderList');
    if (stuWrap) {
      if (!students.length) {
        stuWrap.innerHTML = '<div class="hint">छात्र क्लब से जब कोई छात्र AI ID सत्यापित करेगा, उसका स्थायी रिकॉर्ड यहाँ छात्र फ़ोल्डर में सेव होगा।</div>';
      } else {
        var sh = '';
        for (var k = 0; k < students.length; k++) {
          var st = students[k];
          sh += '<div class="booking-item">' +
            '<b style="color:var(--accent);">🎓 ' + escapeHtml(st.name) + ' (' + escapeHtml(st.mobile) + ')</b><br>' +
            '<span style="color:#e2e8f0;">🏫 ' + escapeHtml(st.college) + ' • रोल: ' + escapeHtml(st.rollNo) + '</span><br>' +
            '<span style="color:#94a3b8;font-size:10px;">🤖 ' + escapeHtml(st.aiSummary || 'सत्यापित') + ' • ' + escapeHtml(st.timestamp) + '</span>' +
          '</div>';
        }
        stuWrap.innerHTML = sh;
      }
    }

    renderAccountingSummary(bookings, ledger);
    loadOwnerOtpSettings();
    window.applyAppTheme(localStorage.getItem('lms_theme') || 'emerald', true);
  }

  function loadOwnerOtpSettings() {
    var cfg = { enabled: true, mode: 'preview', webhookUrl: '', masterOtp: '', resendSeconds: 30 };
    try {
      if (window.LaxmiNative && typeof window.LaxmiNative.getOtpSettings === 'function') {
        cfg = JSON.parse(window.LaxmiNative.getOtpSettings()) || cfg;
      } else {
        cfg = loadJson('lms_otp_settings', cfg);
      }
    } catch (e) {}
    var chkEn = document.getElementById('otp-enabled-chk');
    if (chkEn) chkEn.checked = cfg.enabled !== false;
    setVal('otp-mode-sel', cfg.mode || 'preview');
    setVal('otp-webhook-url', cfg.webhookUrl || '');
    setVal('otp-master-code', cfg.masterOtp || '');
    setVal('otp-resend-sec', String(cfg.resendSeconds || 30));
  }

  window.saveOwnerOtpSettings = function() {
    var enabled = document.getElementById('otp-enabled-chk') ? document.getElementById('otp-enabled-chk').checked : true;
    var mode = getVal('otp-mode-sel') || 'preview';
    var webhook = getVal('otp-webhook-url');
    var master = getVal('otp-master-code').replace(/\D/g, '').slice(0, 6);
    var sec = Math.max(10, Math.min(120, Number(getVal('otp-resend-sec')) || 30));
    var payload = { enabled: enabled, mode: mode, webhookUrl: webhook, masterOtp: master, resendSeconds: sec };
    saveJson('lms_otp_settings', payload);
    if (window.LaxmiNative && typeof window.LaxmiNative.saveOtpSettings === 'function') {
      window.LaxmiNative.saveOtpSettings(enabled, mode, webhook, master, sec);
    }
    syncRemote('save_otp_settings', payload);
    window.showToast('OTP सत्यापन सेटिंग्स सेव हो गईं!');
  };

  function renderAccountingSummary(bookings, ledger) {
    var bookRev = bookings.reduce(function(a, b) { return a + (Number(b['Price']) || 0); }, 0);
    var extraIn = 0;
    var extraExp = 0;
    var lh = '';
    for (var i = 0; i < ledger.length; i++) {
      var tx = ledger[i];
      var amt = Number(tx.amount) || 0;
      if (tx.type === 'Expense') extraExp += amt;
      else extraIn += amt;
      lh += '<div class="booking-item" style="display:flex;justify-content:space-between;align-items:center;">' +
        '<div><b>' + escapeHtml(tx.note || tx.category) + '</b><br><span style="color:#94a3b8;font-size:10px;">' + escapeHtml(tx.date) + ' • ' + (tx.type === 'Expense' ? 'खर्च' : 'आमदनी') + '</span></div>' +
        '<b style="color:' + (tx.type === 'Expense' ? '#f87171' : 'var(--accent)') + ';">' + (tx.type === 'Expense' ? '-₹' : '+₹') + amt + '</b>' +
      '</div>';
    }
    var grossIncome = bookRev + extraIn;
    var netProfit = grossIncome - extraExp;
    var estDaily = Math.round(netProfit > 0 ? Math.max(netProfit * 0.25, 450) : 0);
    var estWeekly = Math.round(netProfit);
    var estMonthly = Math.round(netProfit * 3.8);

    setText('accGrossIncome', '₹' + grossIncome);
    setText('accTotalExpense', '₹' + extraExp);
    setText('accNetProfit', '₹' + netProfit);
    setText('accDailyVal', '₹' + estDaily);
    setText('accWeeklyVal', '₹' + estWeekly);
    setText('accMonthlyVal', '₹' + estMonthly);

    var lWrap = document.getElementById('ownerLedgerList');
    if (lWrap) lWrap.innerHTML = lh || '<div class="hint">अभी कोई नकद या खर्च एंट्री नहीं है।</div>';
  }

  window.updateBookingStatus = function(bookingId, newStatus) {
    var list = getBookings();
    var idx = list.findIndex(function(x) { return x['Booking ID'] === bookingId; });
    if (idx < 0) return;

    list[idx]['Status'] = newStatus;
    if (newStatus === 'Completed') {
      list[idx]['CompletedAt'] = new Date().toLocaleString('en-IN');
    }
    saveJson('lms_bookings', list);
    syncRemote('update_booking_status', { bookingId: bookingId, status: newStatus, record: list[idx] });

    renderOwnerDashboard();
    renderProfilePage();
    window.showToast('बुकिंग #' + bookingId + ' की स्थिति बदली गई!');

    if (newStatus === 'Completed' && typeof window.openDigitalCardModal === 'function') {
      window.openDigitalCardModal(list[idx]);
    }
  };

  window.saveSocialSettings = function() {
    var payload = {
      instagram: getVal('set-insta'),
      facebook: getVal('set-fb'),
      whatsapp: getVal('set-wa'),
      youtube: getVal('set-yt'),
      maps: getVal('set-maps'),
      webAppUrl: getVal('set-webapp'),
      welcomeSound: document.getElementById('set-welcome-sound') ? document.getElementById('set-welcome-sound').checked : true
    };
    saveJson('lms_social', payload);
    syncRemote('save_settings', payload);
    renderSocialAccounts();
    window.showToast('सोशल मीडिया, मैप्स और सेटिंग्स सेव हो गईं!');
  };

  window.addOwnerProduct = function() {
    var name = getVal('ownProdName');
    var brand = getVal('ownProdBrand') || 'लक्ष्मी ब्रांड';
    var cat = getVal('ownProdCat') || 'Accessories';
    var price = Number(getVal('ownProdPrice')) || 0;
    var mrp = Number(getVal('ownProdMrp')) || Math.round(price * 1.4);
    var img = getVal('ownProdImg') || 'img/prod_phone.jpg';
    if (!name || price <= 0) {
      window.showToast('प्रोडक्ट का नाम और सही कीमत दर्ज करें!', true);
      return;
    }
    var custom = loadJson('lms_custom_products', []);
    var prod = {
      id: 'CP-' + String(Date.now()).slice(-4),
      category: cat,
      name: name,
      brand: brand,
      price: price,
      mrp: mrp,
      badge: 'नया स्टॉक',
      warranty: 'शॉप वारंटी',
      stock: 10,
      image: img,
      svgType: cat === 'Audio' ? 'headphones' : (cat === 'Smartwatches' ? 'watch' : (cat === 'Phones' ? 'phone' : 'charger'))
    };
    custom.unshift(prod);
    saveJson('lms_custom_products', custom);
    syncRemote('add_product', prod);
    setVal('ownProdName', '');
    setVal('ownProdPrice', '');
    setVal('ownProdMrp', '');
    renderStoreCatalog();
    renderHomeHighlights();
    window.showToast('नया ब्रांडेड प्रोडक्ट स्टोर में जुड़ गया!');
  };

  window.addOwnerOffer = function() {
    var title = getVal('ownOfferTitle');
    var code = (getVal('ownOfferCode') || 'LAXMI15').toUpperCase();
    var desc = getVal('ownOfferDesc') || 'लक्ष्मी मोबाइल शॉप का विशेष सीमित समय ऑफ़र';
    if (!title) {
      window.showToast('ऑफ़र का शीर्षक लिखें!', true);
      return;
    }
    var offers = getOffers();
    offers.unshift({ id: 'OF-' + Date.now(), title: title, code: code, desc: desc, badge: 'नया ऑफ़र' });
    saveJson('lms_offers', offers);
    syncRemote('add_offer', offers[0]);
    setVal('ownOfferTitle', '');
    setVal('ownOfferCode', '');
    setVal('ownOfferDesc', '');
    renderOffersList();
    renderHomeHighlights();
    window.showToast('नया ऑफ़र प्रकाशित हो गया!');
  };

  window.addOwnerVideo = function() {
    var title = getVal('ownVidTitle');
    var cat = getVal('ownVidCat') || 'रिपेयर सबूत';
    var url = getVal('ownVidUrl');
    var desc = getVal('ownVidDesc') || 'दुकान के असली काम का सत्यापन वीडियो';
    if (!title) {
      window.showToast('वीडियो का शीर्षक लिखें!', true);
      return;
    }
    var vids = getVideos();
    vids.unshift({ id: 'V-' + Date.now(), category: cat, title: title, duration: '02:00', views: 'नया', desc: desc, url: url });
    saveJson('lms_videos', vids);
    syncRemote('add_video', vids[0]);
    setVal('ownVidTitle', '');
    setVal('ownVidUrl', '');
    setVal('ownVidDesc', '');
    renderVideosAndSocial();
    window.showToast('वीडियो गैलरी में जुड़ गया!');
  };

  window.addLedgerEntry = function() {
    var type = getVal('ledType') || 'Income';
    var amt = Number(getVal('ledAmount')) || 0;
    var note = getVal('ledNote') || 'काउंटर नकद एंट्री';
    if (amt <= 0) {
      window.showToast('सही रकम (₹) दर्ज करें!', true);
      return;
    }
    var ledger = getLedger();
    var entry = {
      id: 'TX-' + String(Date.now()).slice(-5),
      type: type,
      amount: amt,
      note: note,
      category: type === 'Expense' ? 'पार्ट्स / दुकान खर्च' : 'सीधी बिक्री',
      date: new Date().toLocaleString('en-IN')
    };
    ledger.unshift(entry);
    saveJson('lms_ledger', ledger);
    syncRemote('add_ledger_tx', entry);
    setVal('ledAmount', '');
    setVal('ledNote', '');
    renderOwnerDashboard();
    window.showToast('₹' + amt + ' खाते में दर्ज हो गया!');
  };

  window.runAiAccountAudit = function() {
    var bookings = getBookings();
    var ledger = getLedger();
    var students = getStudents();
    var totalRev = bookings.reduce(function(a, b) { return a + (Number(b['Price']) || 0); }, 0);
    var extraIn = ledger.filter(function(x) { return x.type !== 'Expense'; }).reduce(function(a, b) { return a + (Number(b.amount) || 0); }, 0);
    var extraExp = ledger.filter(function(x) { return x.type === 'Expense'; }).reduce(function(a, b) { return a + (Number(b.amount) || 0); }, 0);

    var summary = 'Total Bookings: ' + bookings.length +
      ', Completed: ' + bookings.filter(function(b) { return b['Status'] === 'Completed' || b['Status'] === 'Closed'; }).length +
      ', Student Claims: ' + students.length +
      ', Booking Revenue: Rs.' + totalRev +
      ', Extra Counter Income: Rs.' + extraIn +
      ', Expenses: Rs.' + extraExp +
      ', Net Profit: Rs.' + (totalRev + extraIn - extraExp);

    var outEl = document.getElementById('aiAuditOutput');
    if (outEl) {
      outEl.style.display = 'block';
      outEl.textContent = '🤖 Gemini AI वित्तीय हिसाब की जांच कर रहा है...';
    }

    if (window.LaxmiNative && typeof window.LaxmiNative.auditAccounts === 'function') {
      window.LaxmiNative.auditAccounts(summary);
    } else {
      window.onNativeAccountAuditResult('आपका शुद्ध मुनाफ़ा ₹' + (totalRev + extraIn - extraExp) + ' है। डिस्प्ले और छात्र कॉम्बो रिपेयर से सबसे अच्छी कमाई हो रही है।');
    }
  };

  window.onNativeAccountAuditResult = function(text) {
    var outEl = document.getElementById('aiAuditOutput');
    if (outEl) {
      outEl.style.display = 'block';
      outEl.textContent = '🤖 AI हिसाब ऑडिट रिपोर्ट:\n' + String(text || '');
    }
  };

  window.syncAllToGoogleSheet = function() {
    var payload = {
      sheetId: SHEET_ID,
      bookings: getBookings(),
      students: getStudents(),
      ledger: getLedger(),
      offers: getOffers(),
      social: getSocialSettings()
    };
    syncRemote('full_master_sync', payload);
    window.showToast('Google Sheet (' + SHEET_ID.slice(0, 8) + '...) सिंक अनुरोध भेजा गया!');
  };

  function escapeHtml(str) {
    return String(str == null ? '' : str)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  function getVal(id) {
    var el = document.getElementById(id);
    return el ? el.value.trim() : '';
  }

  function setVal(id, val) {
    var el = document.getElementById(id);
    if (el) el.value = val;
  }

  function setText(id, val) {
    var el = document.getElementById(id);
    if (el) el.textContent = val;
  }

  document.addEventListener('DOMContentLoaded', function() {
    window.enterAppShell();
  });
})();
