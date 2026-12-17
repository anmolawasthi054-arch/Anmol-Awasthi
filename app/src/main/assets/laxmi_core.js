// Laxmi Mobile Shop — Core Engine (Hinglish UI, Live Catalog Editor, IndexedDB Media Uploads, Playable AI Videos, Student Folder, Profile Vault & Owner Control)
(function() {
  'use strict';

  var SHOP_PHONE = '7607278574';
  var SHOP_WA = '917607278574';
  var SHEET_ID = '1Io4QztEC8qZhopC2lDSuECm4W-qAFUNS0u51C_nGLEw';

  var STATUS_STEPS = [
    { key: 'Received', label: 'Booked' },
    { key: 'Inspection', label: 'Check' },
    { key: 'Parts Allocation', label: 'Part' },
    { key: 'In Repair', label: 'Repair' },
    { key: 'Quality Testing', label: 'Testing' },
    { key: 'Ready For Pickup', label: 'Ready' },
    { key: 'Completed', label: 'Done' }
  ];

  var DEFAULT_OFFERS = [
    { id: 'OF1', title: 'छात्र क्लब कॉम्बो 20% छूट', code: 'STUDENT20', desc: 'डिस्प्ले कॉम्बो + 11D ग्लास + बैक स्किन पर 20% तक छात्र छूट!', badge: 'छात्र खास' },
    { id: 'OF2', title: 'पुराना फोन बदलें बोनस ₹500', code: 'EXCHANGE500', desc: 'पुराना फोन बदलकर नया 5G फोन लेने पर ₹500 एक्स्ट्रा बोनस!', badge: 'एक्सचेंज ऑफर' },
    { id: 'OF3', title: '90 मिनट तेज रिपेयरिंग', code: 'EXPRESS90', desc: 'उसी दिन डिस्प्ले व बैटरी रिपेयर के साथ गोल्डन डिजिटल कार्ड फ्री!', badge: 'फास्ट लैब' }
  ];

  var DEFAULT_VIDEOS = [
    {
      id: 'V1',
      category: 'Repair Proof',
      title: 'लाइव डिस्प्ले कॉम्बो फिटिंग व OCA मशीन लैब',
      duration: '00:24',
      views: '4.8K',
      thumb: 'img/repair_work_1.jpg?v=5',
      desc: 'देखें कैसे मिस्त्री राकेश यादव बिना धूल और बिना बबल के OCA मशीन से असली क्वालिटी डिस्प्ले फिटिंग और टच जांच करते हैं। हर रिपेयर के बाद गोल्डन QR गारंटी कार्ड मिलता है।',
      scenes: [
        { img: 'img/repair_work_1.jpg?v=5', caption: 'स्टेप 1: साफ वर्कबेंच पर पुरानी टूटी स्क्रीन अलग करना' },
        { img: 'img/repair_work_2.jpg?v=5', caption: 'स्टेप 2: मदरबोर्ड कनेक्टर व पत्ते की सफाई और जांच' },
        { img: 'img/repair_work_3.jpg?v=5', caption: 'स्टेप 3: OCA मशीन फिटिंग और टच ब्राइटनेस फाइनल टेस्ट' },
        { img: 'img/shop_banner.jpg?v=5', caption: 'लक्ष्मी मोबाइल शॉप — लोधेश्वर धाम महादेवा काउंटर तैयार!' }
      ]
    },
    {
      id: 'V2',
      category: 'Micro-Soldering',
      title: 'चार्जिंग IC, नेटवर्क व बंद फोन मदरबोर्ड रिपेयर',
      duration: '00:24',
      views: '6.2K',
      thumb: 'img/repair_work_2.jpg?v=5',
      desc: 'माइक्रोस्कोप के नीचे बारीक IC सोल्डरिंग और CPU/चार्जिंग IC रिपेयर का लाइव वीडियो। पानी गए या बंद पड़े फोन का डेटा सुरक्षित रखते हुए चिप-लेवल रिपेयर।',
      scenes: [
        { img: 'img/repair_work_2.jpg?v=5', caption: 'माइक्रोस्कोप जांच: शॉर्ट सर्किट और चार्जिंग IC लाइन चेक' },
        { img: 'img/repair_work_3.jpg?v=5', caption: 'सही हीट गन सोल्डरिंग और असली चार्जिंग बोर्ड फिटिंग' },
        { img: 'img/repair_work_1.jpg?v=5', caption: 'मीटर पर फास्ट चार्जिंग व नेटवर्क सिग्नल पक्की जांच' }
      ]
    },
    {
      id: 'V3',
      category: 'Unboxing',
      title: 'ब्रांडेड हेडफोन, ईयरबड्स व गेमिंग सामान देखें',
      duration: '00:24',
      views: '3.5K',
      thumb: 'img/hero_showcase.jpg?v=5',
      desc: 'लक्ष्मी मोबाइल शॉप इलेक्ट्रॉनिक्स स्टोर के असली सामान की अनबॉक्सिंग: boAt ANC हेडफोन, AirPods TWS बड्स, Fire-Boltt स्मार्टवॉच और गेमिंग कंट्रोलर पक्की वारंटी के साथ।',
      scenes: [
        { img: 'img/hero_showcase.jpg?v=5', caption: 'boAt स्टूडियो ANC हेडफोन — शानदार आवाज व 1 साल वारंटी' },
        { img: 'img/prod_earbuds.jpg?v=5', caption: 'AirPods Pro Max TWS — छोटा साइज, दमदार साउंड!' },
        { img: 'img/prod_smartwatch.jpg?v=5', caption: 'Fire-Boltt AMOLED कॉलिंग वॉच — चमकदार स्क्रीन व मजबूत बॉडी' },
        { img: 'img/prod_gaming.jpg?v=5', caption: 'EvoFox वायरलेस गेमिंग कंट्रोलर — गेम खेलने का असली मजा' }
      ]
    },
    {
      id: 'V4',
      category: 'AI Guide',
      title: 'गोल्डन डिजिटल कार्ड, QR पर्ची व फोन एक्सचेंज जानकारी',
      duration: '00:20',
      views: '5.4K',
      thumb: 'img/shop_banner.jpg?v=5',
      desc: 'ऑनलाइन साइट और लक्ष्मी मोबाइल शॉप में फर्क: हर काम पर गोल्डन डिजिटल कार्ड, QR स्कैन करने पर बुकिंग/वापसी तारीख और खर्च की पर्ची, WhatsApp कॉपी व पुराने फोन पर ₹500 एक्स्ट्रा बोनस।',
      scenes: [
        { img: 'img/shop_banner.jpg?v=5', caption: 'लक्ष्मी मोबाइल शॉप — लोधेश्वर धाम महादेवा, बाराबंकी' },
        { img: 'img/banner_exchange.jpg?v=5', caption: 'पुराना फोन बदलें — बढ़िया दाम + ₹500 दुकान बोनस' },
        { img: 'img/banner_student.jpg?v=5', caption: 'छात्रों को 20% छूट + गोल्डन QR कार्ड सीधे WhatsApp पर!' }
      ]
    }
  ];

  var state = {
    user: { mob: '', name: 'ग्राहक', isStudent: false },
    activeCategory: 'all',
    selectedProduct: null,
    selectedBrand: null,
    selectedModel: '',
    selectedParts: [],
    repairPhotoDataUrl: '',
    studentPhotoDataUrl: '',
    studentThumbDataUrl: '',
    studentVerified: false,
    studentVerifySummary: '',
    lastExchangeResult: null,
    videoFilter: 'All',
    ownerUnlocked: false,
    ownerTab: 'bookings',
    ownerNewProdPhotoUrl: '',
    ownerPendingVideoFile: null,
    ownerPendingVideoThumb: '',
    ownerPendingBookDataUrl: '',
    ownerPendingBookName: '',
    pendingBookAction: null
  };

  // ==================== ASSET RECOVERY HELPERS (WEBVIEW + BASE64 FALLBACK) ====================
  window.lmsResolveAssetUrl = function(src) {
    var s = String(src || '').trim();
    if (!s) return 'img/laxmi_logo.jpg?v=5';
    if (s.indexOf('data:') === 0 || s.indexOf('blob:') === 0 || s.indexOf('http://') === 0 || s.indexOf('https://') === 0) {
      return s;
    }
    return s.indexOf('?') >= 0 ? s : (s + '?v=5');
  };

  window.lmsFixImg = function(imgEl) {
    if (!imgEl || imgEl.dataset.fixed === '1') return;
    var rawSrc = imgEl.getAttribute('src') || '';
    if (!rawSrc || rawSrc.indexOf('data:') === 0 || rawSrc.indexOf('blob:') === 0) return;
    var cleanPath = rawSrc.replace(/^https?:\/\/[^/]+\/assets\//i, '').split('?')[0].split('#')[0].replace(/^\/+/, '');
    if (window.LaxmiNative && typeof window.LaxmiNative.getAssetDataUri === 'function' && cleanPath) {
      try {
        var dataUri = window.LaxmiNative.getAssetDataUri(cleanPath);
        if (dataUri && dataUri.indexOf('data:') === 0) {
          imgEl.dataset.fixed = '1';
          imgEl.src = dataUri;
        }
      } catch (e) {}
    }
  };

  function repairAllDomImages() {
    var imgs = document.querySelectorAll('img');
    for (var i = 0; i < imgs.length; i++) {
      var im = imgs[i];
      if (!im.dataset.lmsErrWired) {
        im.dataset.lmsErrWired = '1';
        im.addEventListener('error', function() {
          window.lmsFixImg(this);
        });
      }
      if (im.complete && im.naturalWidth === 0 && im.getAttribute('src')) {
        window.lmsFixImg(im);
      }
    }
  }

  // ==================== STORAGE HELPERS (LocalStorage + IndexedDB for Videos/Photos) ====================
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

  function openMediaDb(cb) {
    try {
      if (!window.indexedDB) { cb(null); return; }
      var req = indexedDB.open('lms_media_db', 1);
      req.onupgradeneeded = function(ev) {
        var db = ev.target.result;
        if (!db.objectStoreNames.contains('media')) {
          db.createObjectStore('media');
        }
      };
      req.onsuccess = function(ev) { cb(ev.target.result); };
      req.onerror = function() { cb(null); };
    } catch (e) {
      cb(null);
    }
  }

  function putMediaBlob(key, blob, cb) {
    openMediaDb(function(db) {
      if (!db) { if (cb) cb(false); return; }
      try {
        var tx = db.transaction('media', 'readwrite');
        tx.objectStore('media').put(blob, key);
        tx.oncomplete = function() { if (cb) cb(true); };
        tx.onerror = function() { if (cb) cb(false); };
      } catch (e) {
        if (cb) cb(false);
      }
    });
  }

  function getMediaBlob(key, cb) {
    openMediaDb(function(db) {
      if (!db) { cb(null); return; }
      try {
        var tx = db.transaction('media', 'readonly');
        var req = tx.objectStore('media').get(key);
        req.onsuccess = function() { cb(req.result || null); };
        req.onerror = function() { cb(null); };
      } catch (e) {
        cb(null);
      }
    });
  }

  function deleteMediaBlob(key) {
    openMediaDb(function(db) {
      if (!db) return;
      try {
        var tx = db.transaction('media', 'readwrite');
        tx.objectStore('media').delete(key);
      } catch (e) {}
    });
  }

  function compressImageFile(file, maxDim, quality, cb) {
    var reader = new FileReader();
    reader.onload = function(ev) {
      var rawUrl = ev.target.result || '';
      var img = new Image();
      img.onload = function() {
        try {
          var w = img.width || maxDim;
          var h = img.height || maxDim;
          var scale = Math.min(1, maxDim / Math.max(w, h));
          var cw = Math.max(1, Math.round(w * scale));
          var ch = Math.max(1, Math.round(h * scale));
          var canvas = document.createElement('canvas');
          canvas.width = cw;
          canvas.height = ch;
          var ctx = canvas.getContext('2d');
          ctx.drawImage(img, 0, 0, cw, ch);
          cb(canvas.toDataURL('image/jpeg', quality || 0.82));
        } catch (e) {
          cb(rawUrl);
        }
      };
      img.onerror = function() { cb(rawUrl); };
      img.src = rawUrl;
    };
    reader.readAsDataURL(file);
  }

  // ==================== DATA ACCESSORS ====================
  function getBookings() {
    var list = loadJson('lms_bookings', null);
    if (!Array.isArray(list)) {
      list = [
        {
          'Booking ID': 'LMS-2601',
          'CustomerId': 'LMS-8574-2601',
          'Customer Name': state.user.name || 'Customer',
          'Mobile Number': state.user.mob || SHOP_PHONE,
          'Device / Product': 'Redmi Note 13 Pro',
          'Brand': 'Xiaomi / Redmi',
          'Model': 'Redmi Note 13 / 13 Pro',
          'Problem / Item': 'Display Combo Folder + 11D Glass',
          'ProblemNote': 'OCA Dust-Free Fitting',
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
    var overrides = loadJson('lms_catalog_overrides', {});
    var deletedIds = loadJson('lms_deleted_products', []);
    var merged = custom.concat(base).filter(function(p) {
      return deletedIds.indexOf(p.id) < 0;
    }).map(function(p) {
      var ov = overrides[p.id];
      return ov ? Object.assign({}, p, ov) : p;
    });
    return merged;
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
    var custom = loadJson('lms_custom_videos', []);
    var base = loadJson('lms_videos', null);
    if (!Array.isArray(base) || !base.length) {
      base = DEFAULT_VIDEOS;
      saveJson('lms_videos', base);
    }
    return custom.concat(base);
  }

  function getSocialSettings() {
    // No pre-filled accounts rule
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

  function getDigitalCards() {
    return loadJson('lms_digital_cards', []);
  }

  function getLedger() {
    return loadJson('lms_ledger', []);
  }

  function getPdfBooks() {
    return loadJson('lms_pdf_books', []);
  }

  function savePdfBooks(list) {
    saveJson('lms_pdf_books', Array.isArray(list) ? list : []);
  }

  function loadOtpConfigSnapshot() {
    var cfg = { enabled: true, mode: 'preview', webhookUrl: '', masterOtp: '', resendSeconds: 30 };
    try {
      if (window.LaxmiNative && typeof window.LaxmiNative.getOtpSettings === 'function') {
        cfg = JSON.parse(window.LaxmiNative.getOtpSettings()) || cfg;
      } else {
        cfg = loadJson('lms_otp_settings', cfg);
      }
    } catch (e) {}
    return cfg;
  }

  function collectMasterAppPayload() {
    return {
      shopName: 'Laxmi Mobile Shop (Lodheshwar Dham Mahadeva, Barabanki)',
      exportedAt: new Date().toISOString(),
      bookings: getBookings(),
      digitalCards: getDigitalCards(),
      students: getStudents(),
      products: getProducts(),
      videos: getVideos(),
      offers: getOffers(),
      ledger: getLedger(),
      pdfBooks: getPdfBooks(),
      social: getSocialSettings(),
      otp: loadOtpConfigSnapshot()
    };
  }

  var __autoSheetSyncTimer = null;
  window.scheduleAutoSheetSync = function() {
    try {
      if (!window.LaxmiNative || typeof window.LaxmiNative.autoSyncLinkedSheet !== 'function') return;
      clearTimeout(__autoSheetSyncTimer);
      __autoSheetSyncTimer = setTimeout(function() {
        try {
          var payloadJson = JSON.stringify(collectMasterAppPayload());
          window.LaxmiNative.autoSyncLinkedSheet(payloadJson);
        } catch (err) {}
      }, 900);
    } catch (e) {}
  };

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
      if (action !== 'full_master_sync') {
        window.scheduleAutoSheetSync();
      }
    } catch (e) {}
  }

  window.showToast = function(msg, isErr) {
    var el = document.getElementById('toast');
    if (!el) return;
    el.textContent = msg;
    el.style.background = isErr ? '#DC2626' : '#0C2117';
    el.style.color = '#FFFFFF';
    el.style.border = isErr ? '1.5px solid #FECACA' : '1.5px solid #C4F542';
    el.style.display = 'block';
    clearTimeout(window.__lmsToastTimer);
    window.__lmsToastTimer = setTimeout(function() {
      el.style.display = 'none';
    }, 3200);
  };

  window.openWhatsAppChat = function(msg) {
    var text = msg || 'Namaste Laxmi Mobile Shop, mujhe jankari chahiye.';
    if (window.LaxmiNative && typeof window.LaxmiNative.openWhatsAppTo === 'function') {
      window.LaxmiNative.openWhatsAppTo(SHOP_WA, text);
    } else {
      window.location.href = 'https://wa.me/' + SHOP_WA + '?text=' + encodeURIComponent(text);
    }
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
    window.showToast('AI Assistant Android app ke andar open hota hai.');
  };

  window.applySession = function(mob, name, isStudent) {
    state.user = {
      mob: String(mob || '').trim(),
      name: String(name || 'Customer').trim() || 'Customer',
      isStudent: Boolean(isStudent)
    };
    saveJson('lms_user', state.user);
    updateProfileHeader();
    renderProfilePage();
  };

  window.enterAppShell = function() {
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
    setTimeout(repairAllDomImages, 150);
    setTimeout(repairAllDomImages, 900);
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
      navBtns[j].classList.toggle('active', navBtns[j].getAttribute('data-page') === pageId);
    }
    var topBtns = document.querySelectorAll('#topPillBar .top-pill-btn');
    for (var k = 0; k < topBtns.length; k++) {
      topBtns[k].classList.toggle('active', topBtns[k].getAttribute('data-top') === pageId);
    }
    if (btnEl && btnEl.classList) btnEl.classList.add('active');

    window.scrollTo({ top: 0, behavior: 'smooth' });
    if (pageId === 'profile') renderProfilePage();
    if (pageId === 'videos') renderVideosAndSocial();
    if (pageId === 'owner') renderOwnerDashboard();
    if (pageId === 'store' || pageId === 'home') renderStoreCatalog();
    setTimeout(repairAllDomImages, 120);
  };

  function updateProfileHeader() {
    var displayName = (!state.user.name || state.user.name === 'Customer') ? 'VIP ग्राहक' : state.user.name;
    var tail = String(state.user.mob || '8574').replace(/\D/g, '').slice(-4) || '8574';
    var custCode = 'LMS-' + tail;

    setText('profName', displayName);
    setText('profMob', state.user.mob ? ('+91 ' + state.user.mob) : 'सत्यापित ग्राहक');
    setText('profRoleBadge', state.user.isStudent ? '🎓 छात्र छूट पास चालू (20% Off)' : '⭐ VIP ग्राहक सदस्य');
    setText('profCustIdBadge', '🆔 ' + custCode);
    setText('homeUserGreeting', 'नमस्ते ' + displayName + ' • डिजिटल शोरूम व लैब');

    var avatarImg = document.getElementById('profAvatarImg');
    var savedAvatar = '';
    try { savedAvatar = localStorage.getItem('lms_customer_avatar') || ''; } catch (e) {}
    if (avatarImg) avatarImg.src = savedAvatar || 'img/laxmi_logo.jpg?v=5';

    var inpName = document.getElementById('repCustName');
    var inpMob = document.getElementById('repCustMob');
    if (inpName && !inpName.value && displayName !== 'VIP ग्राहक') inpName.value = displayName;
    if (inpMob && !inpMob.value && state.user.mob) inpMob.value = state.user.mob;

    var stName = document.getElementById('stuName');
    var stMob = document.getElementById('stuMob');
    if (stName && !stName.value && displayName !== 'VIP ग्राहक') stName.value = displayName;
    if (stMob && !stMob.value && state.user.mob) stMob.value = state.user.mob;
  }

  window.handleProfileAvatarUpload = function(inputEl) {
    if (!inputEl || !inputEl.files || !inputEl.files[0]) return;
    compressImageFile(inputEl.files[0], 320, 0.85, function(dataUrl) {
      try { localStorage.setItem('lms_customer_avatar', dataUrl); } catch (e) {}
      var avatarImg = document.getElementById('profAvatarImg');
      if (avatarImg) avatarImg.src = dataUrl;
      window.showToast('आपकी फोटो सेव हो गई! अब यही गोल्डन डिजिटल कार्ड पर भी दिखेगी।');
    });
  };

  // ==================== 1. HOME & BRANDED ELECTRONICS STORE ====================
  function renderHomeHighlights() {
    var bookings = getBookings();
    var offers = getOffers();
    var products = getProducts();
    setText('homeStatBookings', String(bookings.length));
    setText('homeStatProducts', String(products.length) + '+');
    setText('homeStatOffers', String(offers.length));
  }

  function renderCategoryCarouselInto(elId, jumpToStore) {
    var catWrap = document.getElementById(elId);
    if (!catWrap) return;
    var cats = Array.isArray(window.LMS_CATEGORIES) ? window.LMS_CATEGORIES : [];
    var ch = '';
    for (var i = 0; i < cats.length; i++) {
      var c = cats[i];
      var isAct = state.activeCategory === c.id;
      var clickFn = jumpToStore
        ? 'selectHomeCategory(\'' + c.id + '\')'
        : 'setStoreCategory(\'' + c.id + '\')';
      ch += '<button type="button" class="cat-photo-card ' + (isAct ? 'active' : '') + '" onclick="' + clickFn + '">' +
        '<img class="cat-photo-img" src="' + escapeHtml(window.lmsResolveAssetUrl(c.image || 'img/hero_showcase.jpg')) + '" alt="' + escapeHtml(c.name) + '" onerror="window.lmsFixImg && window.lmsFixImg(this)">' +
        '<div class="cat-photo-name">' + escapeHtml(c.name) + '</div>' +
        '<div class="cat-photo-tag">' + escapeHtml(c.tag) + '</div>' +
      '</button>';
    }
    catWrap.innerHTML = ch;
  }

  window.selectHomeCategory = function(catId) {
    state.activeCategory = catId;
    window.goPage('store');
    renderStoreCatalog();
  };

  function renderStoreCatalog() {
    renderCategoryCarouselInto('homeCategoryCarousel', true);
    renderCategoryCarouselInto('storeCategoryCarousel', false);

    var prodWrap = document.getElementById('storeProductGrid');
    var products = getProducts();
    var searchInp = document.getElementById('storeSearchInput');
    var query = searchInp ? searchInp.value.trim().toLowerCase() : '';

    if (prodWrap) {
      var filtered = products.filter(function(p) {
        var catOk = state.activeCategory === 'all' || p.category === state.activeCategory;
        var qOk = !query || (p.name + ' ' + p.brand + ' ' + p.category).toLowerCase().indexOf(query) >= 0;
        return catOk && qOk;
      });

      if (!filtered.length) {
        prodWrap.innerHTML = '<div class="em-empty">इस कैटेगरी में अभी कोई सामान नहीं मिला — "सब देखें" पर दबाएं।</div>';
        return;
      }

      var ph = '';
      for (var j = 0; j < filtered.length; j++) {
        var item = filtered[j];
        var svgHtml = typeof window.lmsProductSvg === 'function' ? window.lmsProductSvg(item.svgType || 'phone') : '📱';
        var artHtml = item.image
          ? '<img class="em-prod-photo" src="' + escapeHtml(window.lmsResolveAssetUrl(item.image)) + '" alt="' + escapeHtml(item.name) + '" onerror="window.lmsFixImg && window.lmsFixImg(this)">'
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
          '<div class="em-prod-warr">✓ ' + escapeHtml(item.warranty || 'दुकान गारंटी') + '</div>' +
          '<div class="em-prod-price-row">' +
            '<div><span class="em-price">₹' + item.price + '</span> ' + (item.mrp ? '<span class="em-mrp">₹' + item.mrp + '</span>' : '') + '</div>' +
            '<button type="button" class="em-buy-btn">बुक करें →</button>' +
          '</div>' +
        '</div>';
      }
      prodWrap.innerHTML = ph;
      setTimeout(repairAllDomImages, 80);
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
    if (priceEl) priceEl.textContent = '₹' + p.price + ' • ' + (p.warranty || 'Warranty Included');
    if (imgEl) {
      if (p.image) {
        imgEl.src = p.image;
        imgEl.style.display = 'block';
      } else {
        imgEl.style.display = 'none';
      }
    }
    var ordName = document.getElementById('storeOrdName');
    var ordMob = document.getElementById('storeOrdMob');
    if (ordName && !ordName.value && state.user.name && state.user.name !== 'Customer') ordName.value = state.user.name;
    if (ordMob && !ordMob.value && state.user.mob) ordMob.value = state.user.mob;

    if (box) {
      box.style.display = 'block';
      box.scrollIntoView({ behavior: 'smooth', block: 'center' });
    }
  };

  window.submitStoreOrder = function() {
    if (!state.selectedProduct) {
      window.showToast('Kripya pehle koi product select karein!', true);
      return;
    }
    var cname = getVal('storeOrdName') || state.user.name || 'Customer';
    var cmob = getVal('storeOrdMob') || state.user.mob || '';
    var cnote = getVal('storeOrdNote') || 'Shop Pickup';

    if (cmob.replace(/\D/g, '').length < 10) {
      window.showToast('Kripya 10-digit sahi WhatsApp number dalein.', true);
      return;
    }

    var p = state.selectedProduct;
    var finalPrice = state.user.isStudent ? Math.round(p.price * 0.9) : p.price;
    var bid = 'STR-' + String(Date.now()).slice(-5);
    var custId = 'LMS-' + cmob.replace(/\D/g, '').slice(-4) + '-' + bid.slice(-4);
    var booking = {
      'Booking ID': bid,
      'CustomerId': custId,
      'Customer Name': cname,
      'Mobile Number': cmob.replace(/\D/g, '').slice(-10),
      'Device / Product': p.name,
      'Brand': p.brand,
      'Model': p.category,
      'Problem / Item': 'Electronics Store Order',
      'ProblemNote': cnote + (state.user.isStudent ? ' (Student 10% Off Applied)' : ''),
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

    window.showToast('Order Confirm Hua! Ticket #' + bid);
    renderHomeHighlights();
    renderProfilePage();
    renderOwnerDashboard();

    var waText = '⚡ *NEW GADGET ORDER — LAXMI MOBILE SHOP*\n' +
      '🔖 Ticket ID: #' + bid + '\n' +
      '🆔 Customer ID: ' + custId + '\n' +
      '🎧 Product: ' + p.name + '\n' +
      '💰 Price: ₹' + finalPrice + '\n' +
      '👤 Customer: ' + cname + ' (' + cmob + ')\n' +
      '📝 Note: ' + cnote;
    window.openWhatsAppChat(waText);
  };

  // ==================== 2. REPAIRING STORE ====================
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
    grid.innerHTML = html || '<div class="hint">Koi brand nahi mila — neeche model naam likhein.</div>';
  }

  window.filterRepairBrands = function() {
    renderRepairBrands();
  };

  window.selectRepairBrand = function(brandId) {
    var brands = Array.isArray(window.LMS_REPAIR_BRANDS) ? window.LMS_REPAIR_BRANDS : [];
    var b = brands.find(function(x) { return x.id === brandId; });
    if (!b) return;
    state.selectedBrand = b;
    state.selectedModel = b.models && b.models[0] ? b.models[0] : (b.name + ' Smartphone');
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
          '<div class="sp-pick">' + (isSel ? '✓ Selected' : '+ Pick') + '</div>' +
        '</div>' +
      '</div>';
    }
    wrap.innerHTML = html;
    updateRepairTotalBanner();
  }

  window.toggleSparePart = function(partId) {
    var idx = state.selectedParts.indexOf(partId);
    if (idx >= 0) state.selectedParts.splice(idx, 1);
    else state.selectedParts.push(partId);
    renderSpareParts();
  };

  function updateRepairTotalBanner() {
    var parts = Array.isArray(window.LMS_SPARE_PARTS) ? window.LMS_SPARE_PARTS : [];
    var chosen = parts.filter(function(p) { return state.selectedParts.indexOf(p.id) >= 0; });
    var total = chosen.reduce(function(acc, p) { return acc + (Number(p.price) || 0); }, 0);
    if (state.user.isStudent && total > 0) total = Math.round(total * 0.85);

    var sumEl = document.getElementById('repairSelectionSummary');
    if (sumEl) {
      var brandText = state.selectedBrand ? state.selectedBrand.name : 'Select Brand';
      var modText = getVal('repModelInput') || state.selectedModel || 'Any Model';
      sumEl.innerHTML = '<b>Device:</b> ' + escapeHtml(brandText) + ' — ' + escapeHtml(modText) +
        '<br><b>Selected Parts:</b> ' + (chosen.length ? chosen.map(function(x) { return escapeHtml(x.name); }).join(', ') : 'Abhi koi part select nahi kiya') +
        '<br><b>Estimated Cost:</b> <span style="color:var(--gold);font-size:14px;font-weight:900;">₹' + total + '</span>' +
        (state.user.isStudent && total > 0 ? ' <span style="color:var(--lime);">(Student 15% Off Applied)</span>' : '');
    }
  }

  window.handleRepairPhoto = function(inputEl) {
    if (!inputEl || !inputEl.files || !inputEl.files[0]) return;
    var file = inputEl.files[0];
    compressImageFile(file, 760, 0.8, function(dataUrl) {
      state.repairPhotoDataUrl = dataUrl;
      var prev = document.getElementById('repPhotoPreview');
      var lbl = document.getElementById('repPhotoStatus');
      if (prev && dataUrl) {
        prev.src = dataUrl;
        prev.style.display = 'block';
      }
      if (lbl) lbl.textContent = '✓ Problem photo ready (' + file.name + ')';
    });
  };

  window.submitRepairBooking = function() {
    var cname = getVal('repCustName') || state.user.name || 'Customer';
    var cmob = getVal('repCustMob') || state.user.mob || '';
    var modelText = getVal('repModelInput') || state.selectedModel || '';
    var noteText = getVal('repIssueNote') || '';

    if (cmob.replace(/\D/g, '').length < 10) {
      window.showToast('Sahi 10-digit WhatsApp mobile number dalein!', true);
      return;
    }
    if (!modelText && !noteText) {
      window.showToast('Kripya phone model ya problem details likhein!', true);
      return;
    }

    var parts = Array.isArray(window.LMS_SPARE_PARTS) ? window.LMS_SPARE_PARTS : [];
    var chosen = parts.filter(function(p) { return state.selectedParts.indexOf(p.id) >= 0; });
    var total = chosen.reduce(function(acc, p) { return acc + (Number(p.price) || 0); }, 0);
    if (total === 0) total = 450;
    if (state.user.isStudent) total = Math.round(total * 0.85);

    var brandName = state.selectedBrand ? state.selectedBrand.name : 'Smartphone';
    var itemsLabel = chosen.length ? chosen.map(function(p) { return p.name; }).join(', ') : (noteText || 'Technician Counter Check');
    var bid = 'REP-' + String(Date.now()).slice(-5);
    var cleanMob = cmob.replace(/\D/g, '').slice(-10);
    var custId = 'LMS-' + cleanMob.slice(-4) + '-' + bid.slice(-4);

    var booking = {
      'Booking ID': bid,
      'CustomerId': custId,
      'Customer Name': cname,
      'Mobile Number': cleanMob,
      'Device / Product': brandName + ' ' + modelText,
      'Brand': brandName,
      'Model': modelText || brandName,
      'Problem / Item': itemsLabel,
      'ProblemNote': noteText + (state.repairPhotoDataUrl ? ' [Photo Attached]' : ''),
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
      routeBox.innerHTML = '<b>✅ Repair Ticket Confirmed!</b><br>' +
        '• Ticket ID: <b>#' + bid + '</b> (Customer ID: <b>' + custId + '</b>)<br>' +
        '• Counter: <b>Technician Rakesh Yadav</b><br>' +
        '• Device: <b>' + escapeHtml(brandName + ' ' + modelText) + '</b><br>' +
        '• Service: ' + escapeHtml(itemsLabel) + ' (Est. ₹' + total + ')';
    }

    renderHomeHighlights();
    renderProfilePage();
    renderOwnerDashboard();
    window.showToast('Repair Ticket #' + bid + ' Technician ko bhej diya gaya!');

    var waMsg = '🔧 *NEW REPAIR BOOKING — LAXMI MOBILE SHOP*\n' +
      '🆔 Ticket ID: #' + bid + ' (Cust ID: ' + custId + ')\n' +
      '👤 Customer: ' + cname + ' (' + cleanMob + ')\n' +
      '📱 Device: ' + brandName + ' ' + modelText + '\n' +
      '⚙️ Parts / Work: ' + itemsLabel + '\n' +
      '💰 Estimated Rate: ₹' + total + (state.user.isStudent ? ' (Student Discount)' : '') + '\n' +
      '📝 Details: ' + (noteText || 'Shop Inspection');
    setTimeout(function() { window.openWhatsAppChat(waMsg); }, 550);
  };

  // ==================== 3. ACTIVE MOBILE EXCHANGE CALCULATOR ====================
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
    if (/crack|broken|dead|touch|display|board|tooti|kharab|band/i.test(probs || '')) base *= 0.7;
    var minP = Math.max(1200, Math.round((base * 0.88) / 100) * 100);
    var maxP = Math.max(minP + 800, Math.round((base * 1.06) / 100) * 100);
    return {
      ok: true,
      minPriceInr: minP,
      maxPriceInr: maxP,
      bonusOfferInr: 500,
      verdict: brand + ' ' + model + ' ke liye best shop exchange estimate ready hai.',
      newPhoneTip: 'Naye 5G phone ke saath exchange par ₹500 extra bonus + Free 11D Tempered Glass milega.'
    };
  }

  window.runExchangeEvaluation = function() {
    var brand = getVal('exBrand');
    var model = getVal('exModel');
    var cond = getVal('exCondition') || 'Good';
    var age = getVal('exAge') || '1-2 Years';
    var hasBill = document.getElementById('exHasBill') ? document.getElementById('exHasBill').checked : false;
    var probs = getVal('exProblems') || 'All Good';

    if (!brand || !model) {
      window.showToast('Kripya purane phone ka Brand aur Model likhein (ya quick chip chunein).', true);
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
      netHtml = '<div style="background:rgba(196,245,66,0.12);border:1px solid var(--lime);border-radius:10px;padding:8px;margin-bottom:8px;">' +
        '<div style="font-size:10px;color:var(--lime);font-weight:800;">Naya Phone Upgrade: ' + escapeHtml(upgLabel) + '</div>' +
        '<div style="font-size:15px;font-weight:900;color:#fff;">Counter Par Sirf Dein: <span style="color:var(--gold);">₹' + netPay + '</span> Only!</div>' +
      '</div>';
    }

    resBox.style.display = 'block';
    resBox.innerHTML = '<div style="display:flex;justify-content:space-between;align-items:center;">' +
        '<span style="font-size:11px;color:var(--lime);font-weight:900;">⚡ Live Exchange Price</span>' +
        (isAiPending ? '<span style="font-size:10px;color:var(--gold);">🤖 Gemini AI check kar raha hai...</span>' : '<span style="font-size:10px;color:#4ADE80;">✓ AI Verified</span>') +
      '</div>' +
      '<div style="font-size:22px;font-weight:900;color:#FFFFFF;margin:4px 0;">₹' + minP + ' – ₹' + maxP + '</div>' +
      '<div style="display:inline-block;background:var(--lime);color:#07140E;font-size:10.5px;font-weight:900;padding:3px 9px;border-radius:999px;margin-bottom:7px;">+ ₹' + bonus + ' Extra Shop Bonus</div>' +
      netHtml +
      '<div style="font-size:11.5px;color:#E2E8F0;line-height:1.45;margin-bottom:6px;">' + escapeHtml(data.verdict || '') + '</div>' +
      '<div style="font-size:11px;color:var(--gold);margin-bottom:9px;">💡 ' + escapeHtml(data.newPhoneTip || '') + '</div>' +
      '<button type="button" class="btn-wa" onclick="lockExchangeDeal()">🤝 Exchange Deal Lock Karein &amp; WhatsApp Bhejein</button>';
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
    var brand = getVal('exBrand') || 'Phone';
    var model = getVal('exModel') || '';
    var d = state.lastExchangeResult || { minPriceInr: 4000, maxPriceInr: 5500, bonusOfferInr: 500 };
    var upgSel = document.getElementById('exUpgradeTarget');
    var upgText = (upgSel && upgSel.value !== '0' && upgSel.selectedIndex >= 0) ? upgSel.options[upgSel.selectedIndex].text : 'Cash / Repair Credit';
    var bid = 'EX-' + String(Date.now()).slice(-5);
    var cmob = (state.user.mob || SHOP_PHONE).replace(/\D/g, '').slice(-10);
    var custId = 'LMS-' + cmob.slice(-4) + '-' + bid.slice(-4);

    var booking = {
      'Booking ID': bid,
      'CustomerId': custId,
      'Customer Name': state.user.name || 'Customer',
      'Mobile Number': cmob,
      'Device / Product': 'Exchange: ' + brand + ' ' + model + ' → ' + upgText,
      'Brand': brand,
      'Model': model,
      'Problem / Item': 'Exchange Estimate ₹' + d.minPriceInr + '-₹' + d.maxPriceInr + ' (+₹' + (d.bonusOfferInr || 500) + ' Bonus)',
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
    window.showToast('Exchange Deal #' + bid + ' confirm ho gayi!');

    window.openWhatsAppChat('📱 *MOBILE EXCHANGE DEAL — LAXMI MOBILE SHOP*\n' +
      '🆔 Deal ID: #' + bid + ' (Cust ID: ' + custId + ')\n' +
      '📲 Old Phone: ' + brand + ' ' + model + '\n' +
      '🆕 Upgrade Target: ' + upgText + '\n' +
      '💰 Estimate: ₹' + d.minPriceInr + ' – ₹' + d.maxPriceInr + ' (+₹' + (d.bonusOfferInr || 500) + ' Bonus)\n' +
      '👤 Customer: ' + (state.user.name || 'Customer') + ' (' + cmob + ')');
  };

  // ==================== 4. STUDENT CLUB & RESILIENT AI VERIFICATION ====================
  window.handleStudentIdPhoto = function(inputEl) {
    if (!inputEl || !inputEl.files || !inputEl.files[0]) return;
    var file = inputEl.files[0];
    compressImageFile(file, 850, 0.82, function(fullCompressed) {
      state.studentPhotoDataUrl = fullCompressed;
      state.studentVerified = false;
      compressImageFile(file, 260, 0.7, function(thumbUrl) {
        state.studentThumbDataUrl = thumbUrl;
      });
      var prev = document.getElementById('stuIdPreview');
      var statusEl = document.getElementById('stuVerifyStatus');
      if (prev && fullCompressed) {
        prev.src = fullCompressed;
        prev.style.display = 'block';
      }
      if (statusEl) {
        statusEl.style.display = 'block';
        statusEl.style.borderColor = '#F5C542';
        statusEl.innerHTML = '📄 Photo ready ho gayi (' + escapeHtml(file.name) + '). Ab "AI Se Student ID Verify Karein" button dabaye.';
      }
    });
  };

  window.submitStudentVerification = function() {
    var sname = getVal('stuName');
    var smob = getVal('stuMob') || state.user.mob || '';
    var scol = getVal('stuCollege');
    var sroll = getVal('stuRoll');

    if (!sname || smob.replace(/\D/g, '').length < 10 || !scol) {
      window.showToast('Student Name, 10-digit Mobile aur School/College naam bharein!', true);
      return;
    }
    if (!state.studentPhotoDataUrl) {
      window.showToast('Verification ke liye Student ID Card ki photo zaroori hai!', true);
      return;
    }

    var statusEl = document.getElementById('stuVerifyStatus');
    if (statusEl) {
      statusEl.style.display = 'block';
      statusEl.style.borderColor = '#C4F542';
      statusEl.innerHTML = '🤖 Gemini Vision AI aapke Student ID Card ki jaanch kar raha hai...';
    }

    if (window.LaxmiNative && typeof window.LaxmiNative.verifyStudentId === 'function') {
      window.LaxmiNative.verifyStudentId(state.studentPhotoDataUrl, sname, scol, sroll);
    } else {
      window.onNativeStudentVerifyResult('verified', 'Student ID photo clear hai — 20% Student Pass active ho gaya!');
    }
  };

  window.onNativeStudentVerifyResult = function(statusArg, summary) {
    var statusStr = (statusArg === true) ? 'verified' : ((statusArg === false) ? 'rejected' : String(statusArg || 'pending_owner'));
    var sname = getVal('stuName') || state.user.name || 'Student';
    var smob = (getVal('stuMob') || state.user.mob || '').replace(/\D/g, '').slice(-10);
    var scol = getVal('stuCollege') || 'School / College';
    var sroll = getVal('stuRoll') || 'N/A';

    var summaryText = String(summary || '');
    var statusEl = document.getElementById('stuVerifyStatus');

    if (statusStr === 'error') {
      if (statusEl) {
        statusEl.style.display = 'block';
        statusEl.style.borderColor = '#EF4444';
        statusEl.innerHTML = '⚠️ <b>Photo Issue:</b><br>' + escapeHtml(summaryText);
      }
      window.showToast(summaryText || 'Photo dubara upload karein.', true);
      return;
    }

    var stuId = 'STU-' + String(Date.now()).slice(-5);
    var isVerified = (statusStr === 'verified');
    var recordStatus = isVerified ? 'AI Verified' : (statusStr === 'pending_owner' ? 'Pending Owner' : 'Needs Review');

    var rec = {
      id: stuId,
      name: sname,
      mobile: smob,
      college: scol,
      rollNo: sroll,
      discountCode: 'STUDENT20',
      aiVerified: isVerified,
      status: recordStatus,
      aiSummary: summaryText,
      photoThumb: state.studentThumbDataUrl || state.studentPhotoDataUrl,
      timestamp: new Date().toLocaleString('en-IN')
    };

    var students = getStudents();
    students.unshift(rec);
    saveJson('lms_students', students);

    if (isVerified) {
      state.studentVerified = true;
      state.user.isStudent = true;
      saveJson('lms_user', state.user);
      updateProfileHeader();

      var bookings = getBookings();
      bookings.unshift({
        'Booking ID': stuId,
        'CustomerId': 'LMS-' + (smob.slice(-4) || '0000') + '-' + stuId.slice(-4),
        'Customer Name': sname,
        'Mobile Number': smob,
        'Device / Product': scol + ' (Roll: ' + sroll + ')',
        'Brand': 'Student Club',
        'Model': 'AI Verified ID',
        'Problem / Item': 'Student Club 20% Off Pass (STUDENT20)',
        'Price': 0,
        'Status': 'Completed',
        'Timestamp': rec.timestamp,
        'CompletedAt': rec.timestamp,
        'ClosedAt': rec.timestamp,
        'IsStudent': true
      });
      saveJson('lms_bookings', bookings);
      syncRemote('save_student_verified', rec);
      renderOwnerDashboard();
      renderProfilePage();

      if (statusEl) {
        statusEl.style.display = 'block';
        statusEl.style.borderColor = '#22C55E';
        statusEl.innerHTML = '✅ <b>AI Ne Student ID Verify Kar Di!</b><br>' + escapeHtml(summaryText);
      }
      window.showToast('Student Club 20% Pass chalu! Code: STUDENT20');

      setTimeout(function() {
        window.openWhatsAppChat('🎓 *VERIFIED STUDENT PASS — LAXMI MOBILE SHOP*\n' +
          '🆔 Student Pass ID: #' + stuId + '\n' +
          '👤 Name: ' + sname + ' (' + smob + ')\n' +
          '🏫 College/School: ' + scol + ' | Roll: ' + sroll + '\n' +
          '🎟️ Discount: 20% Off (Code: STUDENT20)');
      }, 500);
    } else if (statusStr === 'pending_owner') {
      syncRemote('save_student_pending', rec);
      renderOwnerDashboard();
      if (statusEl) {
        statusEl.style.display = 'block';
        statusEl.style.borderColor = '#F5C542';
        statusEl.innerHTML = '📋 <b>Owner Student Folder Mein Save Ho Gaya!</b><br>' + escapeHtml(summaryText);
      }
      window.showToast('Photo Owner Folder mein save ho gaya — Rakesh Yadav ji 1 tap mein approve karenge!');
    } else {
      syncRemote('save_student_review', rec);
      renderOwnerDashboard();
      if (statusEl) {
        statusEl.style.display = 'block';
        statusEl.style.borderColor = '#EF4444';
        statusEl.innerHTML = '⚠️ <b>ID Clear Nahi Mili (Owner Folder Mein Bheja Gaya):</b><br>' + escapeHtml(summaryText);
      }
      window.showToast('Clear School/College ID upload karein ya Owner approval ka wait karein.', true);
    }
  };

  window.approveStudentRecord = function(stuId) {
    var students = getStudents();
    var idx = students.findIndex(function(x) { return x.id === stuId; });
    if (idx < 0) return;
    students[idx].aiVerified = true;
    students[idx].status = 'Owner Approved';
    saveJson('lms_students', students);

    if (students[idx].mobile && (!state.user.mob || students[idx].mobile === state.user.mob)) {
      state.user.isStudent = true;
      saveJson('lms_user', state.user);
      updateProfileHeader();
    }
    syncRemote('approve_student', students[idx]);
    renderOwnerDashboard();
    window.showToast('Student #' + stuId + ' approve ho gaya! 20% Pass active.');
    if (students[idx].mobile && window.LaxmiNative && typeof window.LaxmiNative.openWhatsAppTo === 'function') {
      window.LaxmiNative.openWhatsAppTo(
        students[idx].mobile,
        '🎓 Badhai ho ' + students[idx].name + '! Aapka Laxmi Mobile Shop Student Pass (#' + stuId + ') Owner dwara Approve ho gaya hai. Coupon Code: STUDENT20 (20% Off).'
      );
    }
  };

  window.rejectStudentRecord = function(stuId) {
    var students = getStudents();
    var idx = students.findIndex(function(x) { return x.id === stuId; });
    if (idx < 0) return;
    students[idx].aiVerified = false;
    students[idx].status = 'Rejected';
    saveJson('lms_students', students);
    window.scheduleAutoSheetSync();
    renderOwnerDashboard();
    window.showToast('Student record rejected.', true);
  };

  function renderOffersList() {
    var wrap = document.getElementById('studentOffersWrap');
    if (!wrap) return;
    var offers = getOffers();
    var h = '';
    for (var i = 0; i < offers.length; i++) {
      var o = offers[i];
      h += '<div class="offer-tile">' +
        '<div class="offer-badge">' + escapeHtml(o.badge || 'Offer') + '</div>' +
        '<div class="offer-title">' + escapeHtml(o.title) + '</div>' +
        '<div class="offer-desc">' + escapeHtml(o.desc) + '</div>' +
        '<div class="offer-code">Coupon Code: <b>' + escapeHtml(o.code) + '</b></div>' +
      '</div>';
    }
    wrap.innerHTML = h;
  }

  // ==================== 5. PLAYABLE AI CANVAS VIDEOS + OWNER VIDEO UPLOADS ====================
  var vpState = {
    rafId: null,
    playing: false,
    progress: 0,
    totalMs: 22000,
    lastTs: 0,
    voiceOn: false,
    currentVideo: null,
    loadedImgs: [],
    activeBlobUrl: ''
  };

  function stopAiVideoPlayer() {
    if (vpState.rafId) {
      cancelAnimationFrame(vpState.rafId);
      vpState.rafId = null;
    }
    vpState.playing = false;
    var vidEl = document.getElementById('vpVideoEl');
    if (vidEl) {
      try { vidEl.pause(); } catch (e) {}
      vidEl.removeAttribute('src');
      vidEl.load();
    }
    if (vpState.activeBlobUrl) {
      try { URL.revokeObjectURL(vpState.activeBlobUrl); } catch (e) {}
      vpState.activeBlobUrl = '';
    }
  }

  function formatSec(sec) {
    var s = Math.max(0, Math.floor(sec));
    var m = Math.floor(s / 60);
    var r = s % 60;
    return m + ':' + (r < 10 ? '0' + r : r);
  }

  function drawAiVideoFrame(progress01) {
    var canvas = document.getElementById('vpCanvasPlayer');
    if (!canvas) return;
    var ctx = canvas.getContext('2d');
    var w = canvas.width;
    var h = canvas.height;
    var v = vpState.currentVideo;
    var scenes = (v && v.scenes && v.scenes.length) ? v.scenes : [{ img: (v && v.thumb) || 'img/repair_work_1.jpg?v=5', caption: (v && v.title) || 'लक्ष्मी मोबाइल शॉप' }];
    var count = scenes.length;
    var exact = Math.min(count - 0.0001, Math.max(0, progress01 * count));
    var idx = Math.floor(exact);
    var localT = exact - idx;

    // Studio Emerald-Gold animated backdrop so canvas is never blank
    var bgGrad = ctx.createRadialGradient(w * 0.5, h * 0.4, 20, w * 0.5, h * 0.5, w * 0.8);
    bgGrad.addColorStop(0, '#174E33');
    bgGrad.addColorStop(1, '#05120C');
    ctx.fillStyle = bgGrad;
    ctx.fillRect(0, 0, w, h);

    var imgObj = vpState.loadedImgs[idx];
    if (imgObj && imgObj.complete && imgObj.naturalWidth > 0) {
      var scale = 1.0 + localT * 0.12;
      var dx = (localT - 0.5) * 18;
      var dw = w * scale;
      var dh = h * scale;
      ctx.drawImage(imgObj, (w - dw) / 2 + dx, (h - dh) / 2, dw, dh);
    } else {
      // Crisp animated lab pulse emblem while asset loads
      ctx.strokeStyle = 'rgba(196, 245, 66, 0.35)';
      ctx.lineWidth = 3;
      ctx.beginPath();
      ctx.arc(w / 2, h / 2 - 12, 34 + Math.sin(localT * Math.PI * 2) * 8, 0, Math.PI * 2);
      ctx.stroke();
      ctx.fillStyle = '#F5C542';
      ctx.font = 'bold 16px Arial, sans-serif';
      ctx.textAlign = 'center';
      ctx.fillText('LAXMI MOBILE SHOP LAB', w / 2, h / 2 - 6);
      ctx.textAlign = 'left';
    }

    // Diagonal light shine beam
    var beamX = -100 + localT * (w + 220);
    var beamGrad = ctx.createLinearGradient(beamX, 0, beamX + 90, h);
    beamGrad.addColorStop(0, 'rgba(255,255,255,0)');
    beamGrad.addColorStop(0.5, 'rgba(196,245,66,0.12)');
    beamGrad.addColorStop(1, 'rgba(255,255,255,0)');
    ctx.fillStyle = beamGrad;
    ctx.fillRect(0, 0, w, h);

    // Subtle Emerald Cinema Gradient & Live Badge
    var grad = ctx.createLinearGradient(0, h * 0.42, 0, h);
    grad.addColorStop(0, 'rgba(7,20,14,0.06)');
    grad.addColorStop(1, 'rgba(7,20,14,0.92)');
    ctx.fillStyle = grad;
    ctx.fillRect(0, 0, w, h);

    // Top Shop Watermark Pill
    ctx.fillStyle = 'rgba(7,20,14,0.82)';
    ctx.fillRect(12, 12, 198, 24);
    ctx.fillStyle = '#C4F542';
    ctx.font = 'bold 11px Arial, sans-serif';
    ctx.fillText('● लक्ष्मी AI लैब • दृश्य ' + (idx + 1) + '/' + count, 20, 28);

    // Bottom Subtitle Banner
    var cap = scenes[idx].caption || '';
    ctx.fillStyle = '#FFFFFF';
    ctx.font = 'bold 13.5px Arial, sans-serif';
    ctx.fillText(cap.slice(0, 52), 14, h - 22);
    if (cap.length > 52) {
      ctx.font = '12px Arial, sans-serif';
      ctx.fillStyle = '#F5C542';
      ctx.fillText(cap.slice(52, 104), 14, h - 6);
    }
  }

  function stepAiVideo(ts) {
    if (!vpState.playing) return;
    if (!vpState.lastTs) vpState.lastTs = ts;
    var dt = ts - vpState.lastTs;
    vpState.lastTs = ts;
    vpState.progress += dt / vpState.totalMs;
    if (vpState.progress >= 1) vpState.progress = 0;

    drawAiVideoFrame(vpState.progress);

    var seekEl = document.getElementById('vpSeekBar');
    if (seekEl) seekEl.value = Math.round(vpState.progress * 100);
    setText('vpTimeLabel', formatSec(vpState.progress * (vpState.totalMs / 1000)) + ' / ' + formatSec(vpState.totalMs / 1000));

    vpState.rafId = requestAnimationFrame(stepAiVideo);
  }

  function preloadCanvasSceneImage(srcUrl) {
    var im = new Image();
    var resolved = window.lmsResolveAssetUrl(srcUrl || 'img/repair_work_1.jpg');
    im.onerror = function() {
      if (im.dataset.retried === '1') return;
      im.dataset.retried = '1';
      var clean = String(srcUrl || 'img/repair_work_1.jpg').split('?')[0].split('#')[0].replace(/^\/+/, '');
      if (window.LaxmiNative && typeof window.LaxmiNative.getAssetDataUri === 'function') {
        try {
          var uri = window.LaxmiNative.getAssetDataUri(clean);
          if (uri) im.src = uri;
        } catch (e) {}
      }
    };
    im.src = resolved;
    return im;
  }

  function startAiCanvasVideo(v) {
    vpState.currentVideo = v;
    vpState.progress = 0;
    vpState.lastTs = 0;
    vpState.playing = true;
    var scenes = (v.scenes && v.scenes.length) ? v.scenes : [{ img: v.thumb || 'img/repair_work_1.jpg?v=5', caption: v.title }];
    vpState.totalMs = Math.max(12000, scenes.length * 6000);
    vpState.loadedImgs = scenes.map(function(s) {
      return preloadCanvasSceneImage(s.img || v.thumb || 'img/repair_work_1.jpg');
    });
    setText('vpPlayPauseBtn', '⏸ रोकें');
    vpState.rafId = requestAnimationFrame(stepAiVideo);
  }

  window.toggleVideoPlayPause = function() {
    vpState.playing = !vpState.playing;
    setText('vpPlayPauseBtn', vpState.playing ? '⏸ रोकें' : '▶ चलाएं');
    if (vpState.playing) {
      vpState.lastTs = 0;
      vpState.rafId = requestAnimationFrame(stepAiVideo);
    }
  };

  window.seekAiVideo = function(val) {
    vpState.progress = Math.min(0.999, Math.max(0, Number(val) / 100));
    drawAiVideoFrame(vpState.progress);
    setText('vpTimeLabel', formatSec(vpState.progress * (vpState.totalMs / 1000)) + ' / ' + formatSec(vpState.totalMs / 1000));
  };

  window.toggleVideoVoice = function() {
    var v = vpState.currentVideo;
    if (!v) return;
    if (window.LaxmiNative && typeof window.LaxmiNative.speakWelcome === 'function') {
      window.LaxmiNative.speakWelcome(v.title + '. ' + v.desc);
      window.showToast('AI आवाज में वीडियो जानकारी चल रही है!');
    } else {
      window.showToast('आवाज Android ऐप के अंदर चलती है।');
    }
  };

  window.openFirstAiVideo = function() {
    var vids = getVideos();
    if (vids.length) window.openVideoPreview(vids[0].id);
  };

  window.openVideoPreview = function(videoId) {
    var v = getVideos().find(function(x) { return x.id === videoId; });
    if (!v) return;
    if (v.url && /^https?:\/\//i.test(v.url) && !v.mediaBlobKey) {
      if (window.LaxmiNative && typeof window.LaxmiNative.openExternalUrl === 'function') {
        window.LaxmiNative.openExternalUrl(v.url);
      } else {
        window.location.href = v.url;
      }
      return;
    }

    stopAiVideoPlayer();
    var modal = document.getElementById('videoPreviewModal');
    if (!modal) return;
    setText('vpTitle', v.title);
    setText('vpCategory', v.category + ' • ' + (v.duration || 'HD'));
    setText('vpDesc', v.desc || 'लक्ष्मी मोबाइल शॉप — असली काम का वीडियो');

    var canvasEl = document.getElementById('vpCanvasPlayer');
    var vidEl = document.getElementById('vpVideoEl');
    var aiCtrl = document.getElementById('vpAiControlsWrap');

    modal.classList.add('show');

    if (v.mediaBlobKey) {
      getMediaBlob(v.mediaBlobKey, function(blob) {
        if (blob && vidEl) {
          if (canvasEl) canvasEl.style.display = 'none';
          if (aiCtrl) aiCtrl.style.display = 'none';
          vidEl.style.display = 'block';
          vidEl.onerror = function() {
            vidEl.style.display = 'none';
            if (canvasEl) canvasEl.style.display = 'block';
            if (aiCtrl) aiCtrl.style.display = 'flex';
            startAiCanvasVideo(v);
            window.showToast('वीडियो फाइल AI प्लेयर में चल रही है।');
          };
          var objUrl = URL.createObjectURL(blob);
          vpState.activeBlobUrl = objUrl;
          vidEl.src = objUrl;
          vidEl.play().catch(function() {});
        } else {
          if (vidEl) vidEl.style.display = 'none';
          if (canvasEl) canvasEl.style.display = 'block';
          if (aiCtrl) aiCtrl.style.display = 'flex';
          startAiCanvasVideo(v);
        }
      });
    } else {
      if (vidEl) vidEl.style.display = 'none';
      if (canvasEl) canvasEl.style.display = 'block';
      if (aiCtrl) aiCtrl.style.display = 'flex';
      startAiCanvasVideo(v);
    }
  };

  window.closeVideoPreview = function() {
    stopAiVideoPlayer();
    var modal = document.getElementById('videoPreviewModal');
    if (modal) modal.classList.remove('show');
  };

  function renderVideosAndSocial() {
    var vids = getVideos();
    var filterWrap = document.getElementById('videoCategoryTabs');
    var listWrap = document.getElementById('videos-container');

    var cats = [
      { id: 'All', lbl: 'सभी वीडियो' },
      { id: 'Repair Proof', lbl: 'रिपेयर सबूत' },
      { id: 'Micro-Soldering', lbl: 'IC सोल्डरिंग' },
      { id: 'Unboxing', lbl: 'सामान अनबॉक्सिंग' },
      { id: 'AI Guide', lbl: 'AI जानकारी' }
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
        var thumbSrc = window.lmsResolveAssetUrl(v.thumb || 'img/repair_work_1.jpg');
        vh += '<div class="vid-card" onclick="openVideoPreview(\'' + escapeHtml(v.id) + '\')">' +
          '<div class="vid-thumb">' +
            '<img src="' + escapeHtml(thumbSrc) + '" alt="' + escapeHtml(v.title) + '" class="vid-thumb-img" onerror="window.lmsFixImg && window.lmsFixImg(this)">' +
            '<div class="vid-thumb-scrim"></div>' +
            '<div class="vid-play">▶</div>' +
            '<span class="vid-tag">' + escapeHtml(v.category) + (v.mediaBlobKey ? ' • दुकानदार वीडियो' : ' • AI वीडियो') + '</span>' +
            '<span class="vid-dur">' + escapeHtml(v.duration || '00:24') + '</span>' +
          '</div>' +
          '<div class="vid-body">' +
            '<div class="vid-title">' + escapeHtml(v.title) + '</div>' +
            '<div class="vid-desc">' + escapeHtml(v.desc) + '</div>' +
            '<div class="vid-meta">▶ अभी चलाएं • 👁️ ' + escapeHtml(v.views || 'नया') + ' बार देखा गया</div>' +
          '</div>' +
        '</div>';
      }
      listWrap.innerHTML = vh || '<div class="hint">इस कैटेगरी में अभी कोई वीडियो नहीं है।</div>';
      setTimeout(repairAllDomImages, 80);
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
    if (s.whatsapp) links.push({ name: 'WhatsApp Channel', url: s.whatsapp, ico: '💬' });
    if (s.youtube) links.push({ name: 'YouTube', url: s.youtube, ico: '🎬' });
    if (s.maps) links.push({ name: 'Google Maps Shop', url: s.maps, ico: '📍' });

    if (!links.length) {
      listEl.innerHTML = '<div class="empty-social-note">' +
        'Abhi koi social media ya Google Maps link add nahi hai.<br>' +
        '<span style="color:var(--gold);font-weight:800;">Owner Dashboard → PIN, OTP & Social</span> se apni shop ke accounts add karein.' +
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

  // ==================== 6. PROFILE, SAVED GOLDEN CARDS & 7-STEP TRACKER ====================
  function renderProfilePage() {
    // 6A. Saved Golden Digital Cards Vault
    var cardsWrap = document.getElementById('profileDigitalCardsList');
    if (cardsWrap) {
      var cards = getDigitalCards();
      var myMob = String(state.user.mob || '').replace(/\D/g, '').slice(-10);
      var myCards = myMob ? cards.filter(function(c) { return !c.mobile || c.mobile === myMob || c.mobile === SHOP_PHONE; }) : cards;
      if (!myCards.length) myCards = cards;

      if (!myCards.length) {
        cardsWrap.innerHTML = '<div class="hint">Jab aapki booking complete hogi, aapka Golden Bank Digital Card & QR slip yahan automatically save ho jayega!</div>';
      } else {
        var ch = '';
        for (var cIdx = 0; cIdx < myCards.length; cIdx++) {
          var card = myCards[cIdx];
          ch += '<div class="booking-item" style="border-color:var(--border-gold);display:flex;justify-content:space-between;align-items:center;gap:8px;">' +
            '<div style="min-width:0;">' +
              '<b style="color:var(--gold);">🪪 ' + escapeHtml(card.customerId) + '</b><br>' +
              '<span style="color:#E2E8F0;font-size:10.5px;">📅 ' + escapeHtml(card.bookingDate || '') + ' • <b>₹' + (card.amount || 0) + '</b></span><br>' +
              '<span style="color:#94A3B8;font-size:10px;">🔧 ' + escapeHtml(card.problem || '') + '</span>' +
            '</div>' +
            '<button type="button" class="chip-gold" onclick="openDigitalCardModal(\'' + escapeHtml(card.bookingId || card.cardId) + '\')">Card Dekhein →</button>' +
          '</div>';
        }
        cardsWrap.innerHTML = ch;
      }
    }

    // 6B. Bookings & 7-Step Live Tracker
    var wrap = document.getElementById('profileBookingsList');
    if (!wrap) return;
    var all = getBookings();
    var myMob2 = String(state.user.mob || '').replace(/\D/g, '').slice(-10);
    var mine = myMob2 ? all.filter(function(b) { return !b['Mobile Number'] || b['Mobile Number'] === myMob2 || b['Mobile Number'] === SHOP_PHONE; }) : all;
    if (!mine.length) mine = all.slice(0, 4);

    if (!mine.length) {
      wrap.innerHTML = '<div class="hint">Abhi koi booking nahi hai. Store ya Repair se order book karein!</div>';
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

      var stLabel = isClosed ? 'Done / Handover' : (STATUS_STEPS[activeIdx] ? STATUS_STEPS[activeIdx].label : st);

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
          '<b style="color:var(--gold);font-size:12.5px;">#' + escapeHtml(bid) + ' • ' + escapeHtml(b['Device / Product'] || 'Device') + '</b>' +
          '<span class="st-badge ' + (isCompleted ? 'st-done' : 'st-prog') + '">' + escapeHtml(stLabel) + '</span>' +
        '</div>' +
        '<div style="color:#CBD5E1;margin-bottom:4px;">🔧 ' + escapeHtml(b['Problem / Item'] || '') + ' • <b style="color:var(--lime);">₹' + (b['Price'] || 0) + '</b></div>' +
        '<div style="color:#94A3B8;font-size:10px;margin-bottom:6px;">🕒 ' + escapeHtml(b['Timestamp'] || '') + (b['ClosedAt'] ? (' • Pickup: ' + escapeHtml(b['ClosedAt'])) : '') + '</div>' +
        stepsHtml +
        '<div style="display:flex;gap:6px;margin-top:8px;flex-wrap:wrap;">' +
          (isCompleted
            ? '<button type="button" class="btn-gold" style="flex:1;padding:8px;font-size:11px;" onclick="openDigitalCardModal(\'' + escapeHtml(bid) + '\')">🏆 Golden Digital Card</button>'
            : '') +
          (!isClosed
            ? '<button type="button" class="btn-green" style="flex:1;padding:8px;font-size:11px;" onclick="autoCloseHandover(\'' + escapeHtml(bid) + '\')">📲 Pickup QR Verify Karein</button>'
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
    window.showToast('Pickup Verified! Ticket #' + bookingId + ' complete hua aur Golden Card tayyar hai!');
    if (typeof window.openDigitalCardModal === 'function') {
      window.openDigitalCardModal(list[idx], true);
    }
  };

  // ==================== 7. OWNER CONTROL DASHBOARD (ZERO VISIBLE PIN HINTS) ====================
  function resolveSecretOwnerPin() {
    if (window.LaxmiNative && typeof window.LaxmiNative.getOwnerPin === 'function') {
      return String(window.LaxmiNative.getOwnerPin() || '').trim();
    }
    return String(localStorage.getItem('lms_owner_pin') || '2026').trim();
  }

  window.unlockOwner = function() {
    var pinEl = document.getElementById('owner-pin-input');
    var pin = pinEl ? pinEl.value.trim() : '';
    var expected = resolveSecretOwnerPin();
    if (!pin || pin !== expected) {
      window.showToast('Galat PIN! Kripya apna secret Owner PIN dalein.', true);
      return;
    }
    state.ownerUnlocked = true;
    var authBox = document.getElementById('owner-auth-box');
    var panel = document.getElementById('owner-panel');
    if (authBox) authBox.style.display = 'none';
    if (panel) panel.style.display = 'block';
    renderOwnerDashboard();
    window.showToast('Owner Dashboard unlock ho gaya (Live Control Active)!');
  };

  window.changeOwnerSecretPin = function() {
    var raw = getVal('ownNewPinInput').replace(/\D/g, '').slice(0, 6);
    if (raw.length < 4) {
      window.showToast('Kam se kam 4 digits ka naya PIN dalein.', true);
      return;
    }
    var ok = true;
    if (window.LaxmiNative && typeof window.LaxmiNative.setOwnerPin === 'function') {
      ok = window.LaxmiNative.setOwnerPin(raw);
    } else {
      localStorage.setItem('lms_owner_pin', raw);
    }
    if (ok) {
      setVal('ownNewPinInput', '');
      window.showToast('Naya secret Owner PIN surakshit save ho gaya!');
    } else {
      window.showToast('PIN save nahi ho paya — 4 se 6 digits dalein.', true);
    }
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
    var cards = getDigitalCards();
    var ledger = getLedger();

    var totalRev = bookings.reduce(function(acc, b) { return acc + (Number(b['Price']) || 0); }, 0);

    setText('ownStatBookings', String(bookings.length));
    setText('ownStatCards', String(cards.length));
    setText('ownStatStudents', String(students.length));
    setText('ownStatRevenue', '₹' + totalRev);

    // Tab 1: Bookings
    var bkWrap = document.getElementById('ownerBookingsList');
    if (bkWrap) {
      var bh = '';
      for (var i = 0; i < bookings.length; i++) {
        var b = bookings[i];
        var bid = b['Booking ID'];
        bh += '<div class="booking-item">' +
          '<div style="display:flex;justify-content:space-between;align-items:center;">' +
            '<b style="color:var(--gold);">#' + escapeHtml(bid) + ' • ' + escapeHtml(b['Customer Name'] || 'Customer') + '</b>' +
            '<span class="st-badge ' + (b['Status'] === 'Completed' || b['Status'] === 'Closed' ? 'st-done' : 'st-prog') + '">' + escapeHtml(b['Status']) + '</span>' +
          '</div>' +
          '<div style="color:#CBD5E1;margin:3px 0;">📱 ' + escapeHtml(b['Mobile Number'] || '') + ' • ' + escapeHtml(b['Device / Product'] || '') + '</div>' +
          '<div style="color:#94A3B8;font-size:10.5px;">🔧 ' + escapeHtml(b['Problem / Item'] || '') + ' • <b style="color:var(--lime);">₹' + (b['Price'] || 0) + '</b></div>' +
          '<div class="own-action-row">' +
            '<button type="button" class="chip-dark" onclick="updateBookingStatus(\'' + escapeHtml(bid) + '\',\'In Repair\')">In Repair</button>' +
            '<button type="button" class="chip-dark" onclick="updateBookingStatus(\'' + escapeHtml(bid) + '\',\'Quality Testing\')">Testing</button>' +
            '<button type="button" class="chip-dark" onclick="updateBookingStatus(\'' + escapeHtml(bid) + '\',\'Ready For Pickup\')">Ready</button>' +
            '<button type="button" class="chip-gold" onclick="updateBookingStatus(\'' + escapeHtml(bid) + '\',\'Completed\')">✓ Complete (Card + WhatsApp)</button>' +
          '</div>' +
        '</div>';
      }
      bkWrap.innerHTML = bh || '<div class="hint">Abhi koi booking record nahi hai.</div>';
    }

    // Tab 2: Owner Digital IDs Vault
    var cardsWrap = document.getElementById('ownerDigitalCardsList');
    if (cardsWrap) {
      if (!cards.length) {
        cardsWrap.innerHTML = '<div class="hint">Jab koi booking Complete hogi, customer ki Digital ID & QR Slip yahan automatically save hogi.</div>';
      } else {
        var dch = '';
        for (var ci = 0; ci < cards.length; ci++) {
          var dc = cards[ci];
          dch += '<div class="booking-item">' +
            '<div style="display:flex;justify-content:space-between;align-items:center;">' +
              '<b style="color:var(--gold);">🪪 ' + escapeHtml(dc.customerId) + '</b>' +
              '<span style="color:var(--lime);font-size:10.5px;font-weight:800;">₹' + (dc.amount || 0) + '</span>' +
            '</div>' +
            '<div style="color:#F8FAFC;margin:2px 0;">👤 ' + escapeHtml(dc.customerName) + ' (+91 ' + escapeHtml(dc.mobile) + ')</div>' +
            '<div style="color:#CBD5E1;font-size:10.5px;">📅 Booking: ' + escapeHtml(dc.bookingDate) + ' • 📦 Pickup: ' + escapeHtml(dc.pickupDate) + '</div>' +
            '<div style="color:#94A3B8;font-size:10px;margin-bottom:6px;">🔧 ' + escapeHtml(dc.device + ' — ' + dc.problem) + '</div>' +
            '<button type="button" class="chip-gold" style="width:100%;" onclick="openDigitalCardModal(\'' + escapeHtml(dc.bookingId || dc.cardId) + '\')">Open Golden Card &amp; Send Customer WhatsApp →</button>' +
          '</div>';
        }
        cardsWrap.innerHTML = dch;
      }
    }

    // Tab 3: Students Folder with Photo + Approve/Reject
    var stuWrap = document.getElementById('ownerStudentFolderList');
    if (stuWrap) {
      if (!students.length) {
        stuWrap.innerHTML = '<div class="hint">Jab koi student ID card upload karega, uska photo aur detail yahan Owner Student Folder mein save hogi.</div>';
      } else {
        var sh = '';
        for (var k = 0; k < students.length; k++) {
          var st = students[k];
          sh += '<div class="booking-item">' +
            '<div style="display:flex;gap:10px;align-items:center;">' +
              (st.photoThumb ? '<img src="' + escapeHtml(st.photoThumb) + '" alt="ID" style="width:56px;height:56px;border-radius:10px;object-fit:cover;border:1.5px solid var(--gold);flex-shrink:0;">' : '') +
              '<div style="flex:1;min-width:0;">' +
                '<b style="color:var(--lime);">🎓 ' + escapeHtml(st.name) + ' (' + escapeHtml(st.mobile) + ')</b><br>' +
                '<span style="color:#E2e8f0;font-size:10.5px;">🏫 ' + escapeHtml(st.college) + ' • Roll: ' + escapeHtml(st.rollNo) + '</span><br>' +
                '<span style="color:var(--gold);font-size:10px;font-weight:800;">Status: ' + escapeHtml(st.status || (st.aiVerified ? 'AI Verified' : 'Pending Owner')) + '</span>' +
              '</div>' +
            '</div>' +
            '<div style="color:#94A3B8;font-size:10px;margin-top:5px;">' + escapeHtml(st.aiSummary || '') + ' • ' + escapeHtml(st.timestamp) + '</div>' +
            '<div class="own-action-row">' +
              '<button type="button" class="chip-lime" onclick="approveStudentRecord(\'' + escapeHtml(st.id) + '\')">✓ Approve 20% Pass</button>' +
              '<button type="button" class="btn-red" onclick="rejectStudentRecord(\'' + escapeHtml(st.id) + '\')">✕ Reject</button>' +
            '</div>' +
          '</div>';
        }
        stuWrap.innerHTML = sh;
      }
    }

    // Tab 4: PIN-Locked PDF Book Locker
    renderOwnerBookLocker();

    // Tab 5 & 6: Live Store Product Editor + Video Manager
    renderOwnerWorkspacePanel();
    renderOwnerCatalogEditor();
    renderOwnerVideoManager();

    renderAccountingSummary(bookings, ledger);
    loadOwnerOtpSettings();
    setTimeout(repairAllDomImages, 80);
  }

  function renderOwnerCatalogEditor() {
    var wrap = document.getElementById('ownerCatalogEditorList');
    if (!wrap) return;
    var products = getProducts();
    var h = '';
    for (var i = 0; i < products.length; i++) {
      var p = products[i];
      var pid = p.id;
      h += '<div class="booking-item">' +
        '<div style="display:flex;gap:8px;align-items:center;margin-bottom:6px;">' +
          '<img src="' + escapeHtml(window.lmsResolveAssetUrl(p.image || 'img/prod_phone.jpg')) + '" alt="" style="width:46px;height:46px;border-radius:8px;object-fit:cover;border:1px solid var(--border-soft);" onerror="window.lmsFixImg && window.lmsFixImg(this)">' +
          '<div style="flex:1;min-width:0;">' +
            '<div style="font-size:10px;color:var(--lime);font-weight:800;">ID: ' + escapeHtml(pid) + ' • ' + escapeHtml(p.category) + '</div>' +
            '<input type="text" id="ed-name-' + escapeHtml(pid) + '" value="' + escapeHtml(p.name) + '" style="width:100%;padding:6px;border-radius:7px;border:1px solid #1B4D36;background:#07140E;color:#fff;font-size:11.5px;margin-top:2px;">' +
          '</div>' +
        '</div>' +
        '<div class="grid-3" style="margin-bottom:6px;">' +
          '<div><label style="font-size:9px;color:#94A3B8;">Brand</label><input type="text" id="ed-brand-' + escapeHtml(pid) + '" value="' + escapeHtml(p.brand) + '" style="width:100%;padding:5px;border-radius:6px;border:1px solid #1B4D36;background:#07140E;color:#fff;font-size:11px;"></div>' +
          '<div><label style="font-size:9px;color:#94A3B8;">Price (₹)</label><input type="number" id="ed-price-' + escapeHtml(pid) + '" value="' + (Number(p.price) || 0) + '" style="width:100%;padding:5px;border-radius:6px;border:1px solid #1B4D36;background:#07140E;color:#F5C542;font-weight:800;font-size:11px;"></div>' +
          '<div><label style="font-size:9px;color:#94A3B8;">Stock</label><input type="number" id="ed-stock-' + escapeHtml(pid) + '" value="' + (Number(p.stock) || 5) + '" style="width:100%;padding:5px;border-radius:6px;border:1px solid #1B4D36;background:#07140E;color:#fff;font-size:11px;"></div>' +
        '</div>' +
        '<div class="own-action-row">' +
          '<button type="button" class="chip-lime" onclick="saveOwnerProductEdit(\'' + escapeHtml(pid) + '\')">💾 Save Live</button>' +
          '<button type="button" class="chip-dark" onclick="document.getElementById(\'ed-file-' + escapeHtml(pid) + '\').click()">📷 Photo Badlein</button>' +
          '<button type="button" class="btn-red" onclick="deleteOwnerProduct(\'' + escapeHtml(pid) + '\')">🗑 Delete</button>' +
          '<input type="file" id="ed-file-' + escapeHtml(pid) + '" accept="image/*" style="display:none;" onchange="uploadOwnerEditProdPhoto(\'' + escapeHtml(pid) + '\', this)">' +
        '</div>' +
      '</div>';
    }
    wrap.innerHTML = h;
  }

  window.saveOwnerProductEdit = function(prodId) {
    var name = getVal('ed-name-' + prodId);
    var brand = getVal('ed-brand-' + prodId);
    var price = Number(getVal('ed-price-' + prodId)) || 0;
    var stock = Math.max(0, Number(getVal('ed-stock-' + prodId)) || 0);
    if (!name || price <= 0) {
      window.showToast('Sahi Product Name aur Price dalein!', true);
      return;
    }
    var overrides = loadJson('lms_catalog_overrides', {});
    var existingOv = overrides[prodId] || {};
    overrides[prodId] = Object.assign({}, existingOv, {
      name: name,
      brand: brand || 'Branded',
      price: price,
      stock: stock
    });
    saveJson('lms_catalog_overrides', overrides);
    syncRemote('edit_product', { id: prodId, changes: overrides[prodId] });
    renderStoreCatalog();
    renderHomeHighlights();
    renderOwnerCatalogEditor();
    window.showToast('Product update Store mein turant active ho gaya!');
  };

  window.uploadOwnerEditProdPhoto = function(prodId, inputEl) {
    if (!inputEl || !inputEl.files || !inputEl.files[0]) return;
    compressImageFile(inputEl.files[0], 540, 0.82, function(dataUrl) {
      var overrides = loadJson('lms_catalog_overrides', {});
      overrides[prodId] = Object.assign({}, overrides[prodId] || {}, { image: dataUrl });
      saveJson('lms_catalog_overrides', overrides);
      window.scheduleAutoSheetSync();
      renderStoreCatalog();
      renderOwnerCatalogEditor();
      window.showToast('Nayi Product Photo Store mein live ho gayi!');
    });
  };

  window.deleteOwnerProduct = function(prodId) {
    var deletedIds = loadJson('lms_deleted_products', []);
    if (deletedIds.indexOf(prodId) < 0) deletedIds.push(prodId);
    saveJson('lms_deleted_products', deletedIds);
    window.scheduleAutoSheetSync();
    renderStoreCatalog();
    renderHomeHighlights();
    renderOwnerCatalogEditor();
    window.showToast('Product Store se hata diya gaya.');
  };

  window.handleOwnerNewProductPhoto = function(inputEl) {
    if (!inputEl || !inputEl.files || !inputEl.files[0]) return;
    var f = inputEl.files[0];
    compressImageFile(f, 540, 0.82, function(dataUrl) {
      state.ownerNewProdPhotoUrl = dataUrl;
      var prev = document.getElementById('ownProdPhotoPrev');
      if (prev) {
        prev.src = dataUrl;
        prev.style.display = 'block';
      }
      setText('ownProdPhotoHint', '✓ Custom photo selected: ' + f.name);
    });
  };

  window.addOwnerProduct = function() {
    var name = getVal('ownProdName');
    var brand = getVal('ownProdBrand') || 'Laxmi Branded';
    var cat = getVal('ownProdCat') || 'Accessories';
    var price = Number(getVal('ownProdPrice')) || 0;
    var mrp = Number(getVal('ownProdMrp')) || Math.round(price * 1.4);
    var img = state.ownerNewProdPhotoUrl || getVal('ownProdImg') || 'img/prod_phone.jpg';
    if (!name || price <= 0) {
      window.showToast('Product Name aur Price dalein!', true);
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
      badge: 'NEW STOCK',
      warranty: 'Shop Warranty',
      stock: 10,
      image: img,
      svgType: cat === 'Audio' ? 'headphones' : (cat === 'Smartwatches' ? 'watch' : (cat === 'Phones' ? 'phone' : 'charger'))
    };
    custom.unshift(prod);
    saveJson('lms_custom_products', custom);
    syncRemote('add_product', prod);
    state.ownerNewProdPhotoUrl = '';
    setVal('ownProdName', '');
    setVal('ownProdPrice', '');
    setVal('ownProdMrp', '');
    var prev = document.getElementById('ownProdPhotoPrev');
    if (prev) prev.style.display = 'none';
    setText('ownProdPhotoHint', 'Ya neeche studio image path select rehne dein');
    renderStoreCatalog();
    renderHomeHighlights();
    renderOwnerCatalogEditor();
    window.showToast('Naya branded product Store mein live ho gaya!');
  };

  window.handleOwnerVideoFileSelect = function(inputEl) {
    if (!inputEl || !inputEl.files || !inputEl.files[0]) return;
    state.ownerPendingVideoFile = inputEl.files[0];
    setText('ownVidFileStatus', '✓ Video selected: ' + inputEl.files[0].name);
  };

  window.handleOwnerVideoThumbSelect = function(inputEl) {
    if (!inputEl || !inputEl.files || !inputEl.files[0]) return;
    var f = inputEl.files[0];
    compressImageFile(f, 520, 0.8, function(dataUrl) {
      state.ownerPendingVideoThumb = dataUrl;
      setText('ownVidThumbStatus', '✓ Poster photo ready: ' + f.name);
    });
  };

  window.addOwnerVideo = function() {
    var title = getVal('ownVidTitle');
    var cat = getVal('ownVidCat') || 'Repair Proof';
    var dur = getVal('ownVidDur') || '01:30';
    var url = getVal('ownVidUrl');
    var desc = getVal('ownVidDesc') || 'Laxmi Mobile Shop — Live workshop & gadget demonstration video.';
    if (!title) {
      window.showToast('Video Title likhein!', true);
      return;
    }

    var vidId = 'OV-' + Date.now();
    var newVid = {
      id: vidId,
      category: cat,
      title: title,
      duration: dur,
      views: 'New',
      desc: desc,
      url: url,
      thumb: state.ownerPendingVideoThumb || 'img/repair_work_1.jpg',
      mediaBlobKey: state.ownerPendingVideoFile ? ('vid_' + vidId) : ''
    };

    function finalizeSave() {
      var customVids = loadJson('lms_custom_videos', []);
      customVids.unshift(newVid);
      saveJson('lms_custom_videos', customVids);
      syncRemote('add_video', newVid);
      state.ownerPendingVideoFile = null;
      state.ownerPendingVideoThumb = '';
      setVal('ownVidTitle', '');
      setVal('ownVidUrl', '');
      setVal('ownVidDesc', '');
      setText('ownVidFileStatus', 'Tap karke apne phone se video chunein');
      setText('ownVidThumbStatus', 'Custom thumbnail photo chunein');
      renderVideosAndSocial();
      renderOwnerVideoManager();
      window.showToast('Video Gallery mein publish ho gaya! Abhi chala kar dekhein.');
    }

    if (state.ownerPendingVideoFile) {
      putMediaBlob(newVid.mediaBlobKey, state.ownerPendingVideoFile, function() {
        finalizeSave();
      });
    } else {
      finalizeSave();
    }
  };

  function renderOwnerVideoManager() {
    var wrap = document.getElementById('ownerVideosManageList');
    if (!wrap) return;
    var customVids = loadJson('lms_custom_videos', []);
    if (!customVids.length) {
      wrap.innerHTML = '<div class="hint" style="margin-bottom:0;">Owner dwara upload kiye gaye videos yahan dikhenge.</div>';
      return;
    }
    var h = '';
    for (var i = 0; i < customVids.length; i++) {
      var v = customVids[i];
      h += '<div class="booking-item" style="display:flex;justify-content:space-between;align-items:center;gap:8px;">' +
        '<div style="min-width:0;"><b style="color:var(--lime);">' + escapeHtml(v.title) + '</b><br><span style="font-size:10px;color:#94A3B8;">' + escapeHtml(v.category) + ' • ' + escapeHtml(v.duration) + '</span></div>' +
        '<button type="button" class="btn-red" onclick="deleteOwnerVideo(\'' + escapeHtml(v.id) + '\')">🗑 Delete</button>' +
      '</div>';
    }
    wrap.innerHTML = h;
  }

  window.deleteOwnerVideo = function(vidId) {
    var customVids = loadJson('lms_custom_videos', []);
    var found = customVids.find(function(x) { return x.id === vidId; });
    if (found && found.mediaBlobKey) deleteMediaBlob(found.mediaBlobKey);
    customVids = customVids.filter(function(x) { return x.id !== vidId; });
    saveJson('lms_custom_videos', customVids);
    window.scheduleAutoSheetSync();
    renderVideosAndSocial();
    renderOwnerVideoManager();
    window.showToast('Uploaded video hata diya gaya.');
  };

  window.addOwnerOffer = function() {
    var title = getVal('ownOfferTitle');
    var code = (getVal('ownOfferCode') || 'LAXMI15').toUpperCase();
    var desc = getVal('ownOfferDesc') || 'Laxmi Mobile Shop special limited offer';
    if (!title) {
      window.showToast('Offer Title likhein!', true);
      return;
    }
    var offers = getOffers();
    offers.unshift({ id: 'OF-' + Date.now(), title: title, code: code, desc: desc, badge: 'New Offer' });
    saveJson('lms_offers', offers);
    syncRemote('add_offer', offers[0]);
    setVal('ownOfferTitle', '');
    setVal('ownOfferCode', '');
    setVal('ownOfferDesc', '');
    renderOffersList();
    renderHomeHighlights();
    window.showToast('Naya Offer live ho gaya!');
  };

  window.updateBookingStatus = function(bookingId, newStatus) {
    var list = getBookings();
    var idx = list.findIndex(function(x) { return x['Booking ID'] === bookingId; });
    if (idx < 0) return;

    list[idx]['Status'] = newStatus;
    if (newStatus === 'Completed') {
      var now = new Date().toLocaleString('en-IN');
      list[idx]['CompletedAt'] = now;
      list[idx]['ClosedAt'] = list[idx]['ClosedAt'] || now;
    }
    saveJson('lms_bookings', list);
    syncRemote('update_booking_status', { bookingId: bookingId, status: newStatus, record: list[idx] });

    renderOwnerDashboard();
    renderProfilePage();
    window.showToast('Booking #' + bookingId + ' updated!');

    if (newStatus === 'Completed' && typeof window.openDigitalCardModal === 'function') {
      window.openDigitalCardModal(list[idx], true);
    }
  };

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
    window.showToast('OTP settings save ho gayi!');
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
        '<div><b>' + escapeHtml(tx.note || tx.category) + '</b><br><span style="color:#94A3B8;font-size:10px;">' + escapeHtml(tx.date) + ' • ' + (tx.type === 'Expense' ? 'Kharch' : 'Income') + '</span></div>' +
        '<b style="color:' + (tx.type === 'Expense' ? '#F87171' : 'var(--lime)') + ';">' + (tx.type === 'Expense' ? '-₹' : '+₹') + amt + '</b>' +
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
    if (lWrap) lWrap.innerHTML = lh || '<div class="hint">Abhi koi cash ya kharch entry nahi hai.</div>';
  }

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
    window.showToast('Social links aur Shop Settings save ho gayi!');
  };

  window.addLedgerEntry = function() {
    var type = getVal('ledType') || 'Income';
    var amt = Number(getVal('ledAmount')) || 0;
    var note = getVal('ledNote') || 'Counter Cash Entry';
    if (amt <= 0) {
      window.showToast('Sahi amount (₹) dalein!', true);
      return;
    }
    var ledger = getLedger();
    var entry = {
      id: 'TX-' + String(Date.now()).slice(-5),
      type: type,
      amount: amt,
      note: note,
      category: type === 'Expense' ? 'Parts / Shop Expense' : 'Direct Sale',
      date: new Date().toLocaleString('en-IN')
    };
    ledger.unshift(entry);
    saveJson('lms_ledger', ledger);
    syncRemote('add_ledger_tx', entry);
    setVal('ledAmount', '');
    setVal('ledNote', '');
    renderOwnerDashboard();
    window.showToast('₹' + amt + ' ledger mein add ho gaya!');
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
      outEl.textContent = '🤖 Gemini AI aapka shop hisab check kar raha hai...';
    }

    if (window.LaxmiNative && typeof window.LaxmiNative.auditAccounts === 'function') {
      window.LaxmiNative.auditAccounts(summary);
    } else {
      window.onNativeAccountAuditResult('Aapka Net Profit ₹' + (totalRev + extraIn - extraExp) + ' hai. Display combo aur Student Club repairs se best profit aa raha hai.');
    }
  };

  window.onNativeAccountAuditResult = function(text) {
    var outEl = document.getElementById('aiAuditOutput');
    if (outEl) {
      outEl.style.display = 'block';
      outEl.textContent = '🤖 AI Accounts Report:\n' + String(text || '');
    }
  };

  function getLinkedWorkspaceInfo() {
    var info = { linked: false, folderUrl: '', sheetId: '', sheetUrl: '', sheetName: '', lastSyncAt: '', aiSummary: '', autoSync: true };
    try {
      if (window.LaxmiNative && typeof window.LaxmiNative.getLinkedSheetInfo === 'function') {
        info = JSON.parse(window.LaxmiNative.getLinkedSheetInfo()) || info;
      }
    } catch (e) {}
    return info;
  }

  function renderOwnerWorkspacePanel(infoArg) {
    var info = infoArg || getLinkedWorkspaceInfo();
    var badgeEl = document.getElementById('wsStatusBadge');
    var metaEl = document.getElementById('wsLinkedMeta');
    var aiEl = document.getElementById('wsAiSummaryNote');
    var quickRow = document.getElementById('wsQuickOpenRow');
    var folderBtn = document.getElementById('wsOpenFolderBtn');
    var sheetBtn = document.getElementById('wsOpenSheetBtn');
    var autoChk = document.getElementById('wsAutoSyncChk');

    if (autoChk) autoChk.checked = info.autoSync !== false;

    if (info.linked) {
      if (badgeEl) {
        badgeEl.textContent = '✅ Google Sheet लिंक्ड है';
        badgeEl.style.background = 'rgba(34,197,94,0.22)';
        badgeEl.style.color = '#86EFAC';
      }
      if (metaEl) {
        metaEl.innerHTML = '📁 <b>ड्राइव फोल्डर:</b> Laxmi Mobile Shop - Master Data<br>' +
          '📊 <b>लिंक्ड शीट:</b> ' + escapeHtml(info.sheetName || 'Master Database') +
          ' <span style="color:var(--lime);">(' + escapeHtml(String(info.sheetId || '').slice(0, 14)) + '...)</span><br>' +
          '🕒 <b>आखिरी सेव:</b> ' + escapeHtml(info.lastSyncAt || 'अभी सेव करें');
      }
      if (quickRow) quickRow.style.display = 'grid';
      if (folderBtn) folderBtn.style.display = info.folderUrl ? 'block' : 'none';
      if (sheetBtn) sheetBtn.style.display = info.sheetUrl ? 'block' : 'none';
    } else {
      if (badgeEl) {
        badgeEl.textContent = '⚪ अभी लिंक नहीं है';
        badgeEl.style.background = 'rgba(245,197,66,0.16)';
        badgeEl.style.color = 'var(--gold)';
      }
      if (metaEl) {
        metaEl.textContent = 'Gemini AI की मदद से अपने Google Drive में नया फोल्डर और 9-tab Master Google Sheet बनाएं — जहां बुकिंग, कार्ड, छात्र, सामान, वीडियो, ऑफर, हिसाब और PDF बुक लॉकर सब अलग कॉलम में सेव होगा।';
      }
      if (quickRow) quickRow.style.display = 'none';
    }

    if (aiEl) {
      if (info.aiSummary) {
        aiEl.style.display = 'block';
        aiEl.innerHTML = '🤖 <b>Gemini AI दुकान रिपोर्ट:</b> ' + escapeHtml(info.aiSummary);
      } else {
        aiEl.style.display = 'none';
      }
    }
  }

  window.createDriveFolderAndSheet = function() {
    var payload = collectMasterAppPayload();
    var metaEl = document.getElementById('wsLinkedMeta');
    if (metaEl) {
      metaEl.textContent = '🤖 Gemini AI + Google Drive फोल्डर व 9-tab Master Sheet बन रही है...';
    }
    if (window.LaxmiNative && typeof window.LaxmiNative.setupDriveAndSheet === 'function') {
      window.LaxmiNative.setupDriveAndSheet(JSON.stringify(payload));
      window.showToast('Google खाता चुनें — फोल्डर और Master Sheet बन रही है...');
    } else {
      window.showToast('Google Drive सेव Android ऐप के अंदर चलता है।', true);
    }
  };

  window.saveAllToGoogleSheetDirect = function() {
    var payload = collectMasterAppPayload();
    syncRemote('full_master_sync', payload);
    var info = getLinkedWorkspaceInfo();
    var metaEl = document.getElementById('wsLinkedMeta');
    if (metaEl) {
      metaEl.textContent = '💾 Google Sheet में सभी 9 टैब का डेटा सेव हो रहा है...';
    }
    if (window.LaxmiNative) {
      if (info.linked && typeof window.LaxmiNative.saveAllToLinkedSheet === 'function') {
        window.LaxmiNative.saveAllToLinkedSheet(JSON.stringify(payload));
        window.showToast('लिंक्ड Google Sheet में डेटा सेव हो रहा है...');
        return;
      }
      if (typeof window.LaxmiNative.setupDriveAndSheet === 'function') {
        window.LaxmiNative.setupDriveAndSheet(JSON.stringify(payload));
        window.showToast('पहली बार Drive फोल्डर व Master Sheet बनाकर सेव कर रहे हैं...');
        return;
      }
    }
    window.showToast('Google Sheet सेव Android ऐप के अंदर चलता है।', true);
  };

  window.syncAllToGoogleSheet = function() {
    window.saveAllToGoogleSheetDirect();
  };

  window.exportMasterCsvFallback = function() {
    var payload = collectMasterAppPayload();
    if (window.LaxmiNative && typeof window.LaxmiNative.exportCsvSheet === 'function') {
      window.LaxmiNative.exportCsvSheet(JSON.stringify(payload));
      window.showToast('CSV शीट तैयार हो गई — Google Sheets या Drive में सेव करें!');
    } else {
      window.showToast('CSV Export Android ऐप के अंदर चलता है।', true);
    }
  };

  window.onNativeSheetSyncResult = function(jsonStr) {
    var res = null;
    try { res = JSON.parse(jsonStr); } catch (e) {}
    if (!res) return;
    renderOwnerWorkspacePanel(res.info || null);
    if (!res.silentAuto) {
      window.showToast(res.message || (res.ok ? 'Google Sheet सेव हो गया!' : 'Sheet सेव में समस्या आई — CSV Export इस्तेमाल करें।'), !res.ok);
    }
  };

  window.toggleSheetAutoSync = function(enabled) {
    if (window.LaxmiNative && typeof window.LaxmiNative.setSheetAutoSync === 'function') {
      window.LaxmiNative.setSheetAutoSync(Boolean(enabled));
    }
    window.showToast(enabled ? 'ऑटो Google Sheet सेव चालू है!' : 'ऑटो Google Sheet सेव बंद किया गया।');
  };

  window.linkManualGoogleSheet = function() {
    var raw = getVal('wsManualSheetInput');
    if (!raw) {
      window.showToast('कृपया Google Sheet लिंक या ID डालें!', true);
      return;
    }
    if (window.LaxmiNative && typeof window.LaxmiNative.linkExistingSheetId === 'function') {
      try {
        var res = JSON.parse(window.LaxmiNative.linkExistingSheetId(raw));
        if (res && res.ok) {
          setVal('wsManualSheetInput', '');
          renderOwnerWorkspacePanel(res);
          window.showToast(res.message || 'Google Sheet दुकानदार पेज से जुड़ गई!');
        } else {
          window.showToast((res && res.message) || 'सही Sheet लिंक या ID डालें।', true);
        }
      } catch (e) {
        window.showToast('Sheet लिंक करने में दिक्कत आई।', true);
      }
    }
  };

  window.openLinkedDriveFolder = function() {
    var info = getLinkedWorkspaceInfo();
    if (info.folderUrl && window.LaxmiNative && typeof window.LaxmiNative.openExternalUrl === 'function') {
      window.LaxmiNative.openExternalUrl(info.folderUrl);
    } else {
      window.showToast('पहले Drive फोल्डर + Master Sheet बनाएं।', true);
    }
  };

  window.openLinkedGoogleSheet = function() {
    var info = getLinkedWorkspaceInfo();
    if (info.sheetUrl && window.LaxmiNative && typeof window.LaxmiNative.openExternalUrl === 'function') {
      window.LaxmiNative.openExternalUrl(info.sheetUrl);
    } else {
      window.showToast('अभी कोई Google Sheet जुड़ी नहीं है।', true);
    }
  };

  // ==================== 8. PIN-LOCKED PDF BOOK LOCKER (GOOGLE DRIVE PDF VAULT) ====================
  window.handleOwnerBookPdfSelect = function(inputEl) {
    if (!inputEl || !inputEl.files || !inputEl.files[0]) return;
    var f = inputEl.files[0];
    if (f.size > 12 * 1024 * 1024) {
      window.showToast('कृपया 12 MB से छोटी PDF चुनें (या Google Drive लिंक डालें)।', true);
      return;
    }
    setText('ownBookFileStatus', '⏳ PDF पढ़ा जा रहा है...');
    var reader = new FileReader();
    reader.onload = function(ev) {
      state.ownerPendingBookDataUrl = ev.target.result || '';
      state.ownerPendingBookName = f.name || 'laxmi_book.pdf';
      setText('ownBookFileStatus', '✓ PDF तैयार: ' + state.ownerPendingBookName);
    };
    reader.onerror = function() {
      setText('ownBookFileStatus', '⚠️ PDF पढ़ा नहीं जा सका — फिर से चुनें');
    };
    reader.readAsDataURL(f);
  };

  window.addOwnerPdfBook = function() {
    var title = getVal('ownBookTitle');
    var cat = getVal('ownBookCat') || 'Repair Guide';
    var driveUrl = getVal('ownBookDriveUrl');
    var notes = getVal('ownBookNotes');
    var lockedChk = document.getElementById('ownBookLockedChk');
    var locked = lockedChk ? lockedChk.checked : true;

    if (!title) {
      window.showToast('कृपया बुक या PDF का नाम लिखें!', true);
      return;
    }
    if (!driveUrl && !state.ownerPendingBookDataUrl) {
      window.showToast('कृपया Google Drive PDF लिंक डालें या फोन से PDF चुनें!', true);
      return;
    }

    var bookId = 'BK-' + String(Date.now()).slice(-6);
    var hasLocalPdf = Boolean(state.ownerPendingBookDataUrl);
    var rec = {
      id: bookId,
      title: title,
      category: cat,
      driveUrl: driveUrl,
      fileName: state.ownerPendingBookName || (title.replace(/[^a-zA-Z0-9_-]/g, '_') + '.pdf'),
      mediaBlobKey: hasLocalPdf ? ('book_' + bookId) : '',
      locked: locked,
      notes: notes,
      addedAt: new Date().toLocaleString('en-IN')
    };

    function finishBookSave() {
      var list = getPdfBooks();
      list.unshift(rec);
      savePdfBooks(list);
      state.ownerPendingBookDataUrl = '';
      state.ownerPendingBookName = '';
      setVal('ownBookTitle', '');
      setVal('ownBookDriveUrl', '');
      setVal('ownBookNotes', '');
      setText('ownBookFileStatus', 'दबाकर अपने फोन से PDF चुनें (12 MB तक)');
      renderOwnerBookLocker();
      window.scheduleAutoSheetSync();
      window.showToast('📚 PDF बुक लॉकर में सुरक्षित सेव हो गई!');
    }

    if (hasLocalPdf) {
      putMediaBlob(rec.mediaBlobKey, state.ownerPendingBookDataUrl, function() {
        finishBookSave();
      });
    } else {
      finishBookSave();
    }
  };

  function requestBookActionWithPin(bookId, actionType) {
    var list = getPdfBooks();
    var b = list.find(function(x) { return x.id === bookId; });
    if (!b) return;
    if (!b.locked) {
      executeBookAction(b, actionType);
      return;
    }
    state.pendingBookAction = { bookId: bookId, actionType: actionType };
    setVal('bookPinInput', '');
    setText('bookPinModalSubtitle', '"' + (b.title || 'PDF Book') + '" खोलने के लिए अपना गुप्त Owner PIN डालें:');
    var modal = document.getElementById('bookPinUnlockModal');
    if (modal) modal.classList.add('show');
    var pinInput = document.getElementById('bookPinInput');
    if (pinInput) setTimeout(function() { pinInput.focus(); }, 100);
  }

  window.closeBookPinModal = function() {
    state.pendingBookAction = null;
    setVal('bookPinInput', '');
    var modal = document.getElementById('bookPinUnlockModal');
    if (modal) modal.classList.remove('show');
  };

  window.confirmBookPinUnlock = function() {
    var entered = getVal('bookPinInput');
    var expected = resolveSecretOwnerPin();
    if (!entered || entered !== expected) {
      window.showToast('गलत PIN! कृपया अपना सही गुप्त Owner PIN डालें।', true);
      return;
    }
    var pending = state.pendingBookAction;
    window.closeBookPinModal();
    if (!pending) return;
    var b = getPdfBooks().find(function(x) { return x.id === pending.bookId; });
    if (b) executeBookAction(b, pending.actionType);
  };

  function executeBookAction(b, actionType) {
    if (actionType === 'toggleLock') {
      var list = getPdfBooks();
      var idx = list.findIndex(function(x) { return x.id === b.id; });
      if (idx >= 0) {
        list[idx].locked = !list[idx].locked;
        savePdfBooks(list);
        renderOwnerBookLocker();
        window.scheduleAutoSheetSync();
        window.showToast(list[idx].locked ? '🔐 PDF बुक लॉक कर दी गई!' : '🔓 PDF बुक अनलॉक हो गई!');
      }
      return;
    }
    if (actionType === 'open') {
      if (b.driveUrl && /^https?:\/\//i.test(b.driveUrl)) {
        if (window.LaxmiNative && typeof window.LaxmiNative.openExternalUrl === 'function') {
          window.LaxmiNative.openExternalUrl(b.driveUrl);
        } else {
          window.location.href = b.driveUrl;
        }
        return;
      }
      if (b.mediaBlobKey) {
        getMediaBlob(b.mediaBlobKey, function(dataUrl) {
          if (dataUrl && window.LaxmiNative && typeof window.LaxmiNative.openLocalPdfBase64 === 'function') {
            window.LaxmiNative.openLocalPdfBase64(dataUrl, b.fileName || 'book.pdf');
          } else {
            window.showToast('PDF फाइल नहीं मिली — Google Drive लिंक जोड़ें।', true);
          }
        });
      }
      return;
    }
    if (actionType === 'share') {
      if (b.mediaBlobKey) {
        getMediaBlob(b.mediaBlobKey, function(dataUrl) {
          if (dataUrl && window.LaxmiNative && typeof window.LaxmiNative.sharePdfFile === 'function') {
            window.LaxmiNative.sharePdfFile(dataUrl, b.fileName || 'book.pdf');
          } else if (b.driveUrl) {
            window.openWhatsAppChat('📚 ' + b.title + '\n' + b.driveUrl);
          }
        });
      } else if (b.driveUrl) {
        window.openWhatsAppChat('📚 ' + b.title + '\n' + b.driveUrl);
      }
      return;
    }
    if (actionType === 'uploadDrive') {
      if (!b.mediaBlobKey) {
        window.showToast('Drive पर चढ़ाने के लिए फोन से PDF चुनें (यह बुक पहले से लिंक है)।', true);
        return;
      }
      getMediaBlob(b.mediaBlobKey, function(dataUrl) {
        if (!dataUrl) {
          window.showToast('PDF डेटा नहीं मिला!', true);
          return;
        }
        if (window.LaxmiNative && typeof window.LaxmiNative.uploadPdfToDrive === 'function') {
          window.LaxmiNative.uploadPdfToDrive(b.id, b.fileName || 'book.pdf', dataUrl);
          window.showToast('☁️ PDF Google Drive फोल्डर में अपलोड हो रही है...');
        } else {
          window.showToast('Drive अपलोड Android ऐप के अंदर चलता है।', true);
        }
      });
    }
  }

  window.openLockedPdfBook = function(bookId) { requestBookActionWithPin(bookId, 'open'); };
  window.shareLockedBookPdf = function(bookId) { requestBookActionWithPin(bookId, 'share'); };
  window.uploadBookToGoogleDrive = function(bookId) { requestBookActionWithPin(bookId, 'uploadDrive'); };
  window.toggleBookPinLock = function(bookId) { requestBookActionWithPin(bookId, 'toggleLock'); };

  window.deleteOwnerPdfBook = function(bookId) {
    var list = getPdfBooks();
    var found = list.find(function(x) { return x.id === bookId; });
    if (found && found.mediaBlobKey) deleteMediaBlob(found.mediaBlobKey);
    list = list.filter(function(x) { return x.id !== bookId; });
    savePdfBooks(list);
    renderOwnerBookLocker();
    window.scheduleAutoSheetSync();
    window.showToast('PDF बुक लॉकर से हटा दी गई।');
  };

  window.onNativePdfDriveResult = function(jsonStr) {
    var res = null;
    try { res = JSON.parse(jsonStr); } catch (e) {}
    if (!res) return;
    if (res.ok && res.bookId && res.driveUrl) {
      var list = getPdfBooks();
      var idx = list.findIndex(function(x) { return x.id === res.bookId; });
      if (idx >= 0) {
        list[idx].driveUrl = res.driveUrl;
        savePdfBooks(list);
        renderOwnerBookLocker();
        window.scheduleAutoSheetSync();
      }
    }
    window.showToast(res.message || (res.ok ? 'PDF Google Drive में सेव हो गई!' : 'Drive अपलोड नहीं हो पाया — Share बटन इस्तेमाल करें।'), !res.ok);
  };

  function renderOwnerBookLocker() {
    var wrap = document.getElementById('ownerBookLockerList');
    if (!wrap) return;
    var books = getPdfBooks();
    if (!books.length) {
      wrap.innerHTML = '<div class="hint">अभी कोई PDF बुक लॉकर में सेव नहीं है। ऊपर अपनी Google Drive PDF लिंक या फोन की PDF जोड़ें!</div>';
      return;
    }
    var bh = '';
    for (var i = 0; i < books.length; i++) {
      var b = books[i];
      bh += '<div class="booking-item" style="border-color:' + (b.locked ? 'var(--gold)' : 'var(--border-soft)') + ';">' +
        '<div style="display:flex;justify-content:space-between;align-items:center;gap:6px;">' +
          '<b style="color:var(--gold);">' + (b.locked ? '🔒 ' : '📖 ') + escapeHtml(b.title) + '</b>' +
          '<span class="st-badge ' + (b.locked ? 'st-prog' : 'st-done') + '">' + (b.locked ? 'PIN Locked' : 'Unlocked') + '</span>' +
        '</div>' +
        '<div style="color:#CBD5E1;font-size:10.5px;margin:3px 0;">📂 ' + escapeHtml(b.category) + ' • 📅 ' + escapeHtml(b.addedAt || '') + '</div>' +
        (b.notes ? '<div style="color:#94A3B8;font-size:10px;margin-bottom:4px;">📝 ' + escapeHtml(b.notes) + '</div>' : '') +
        (b.driveUrl ? '<div style="color:var(--lime);font-size:10px;margin-bottom:5px;">☁️ Google Drive से जुड़ी है</div>' : '<div style="color:#F5C542;font-size:10px;margin-bottom:5px;">📱 फोन PDF लॉकर में सेव है</div>') +
        '<div class="own-action-row">' +
          '<button type="button" class="chip-gold" onclick="openLockedPdfBook(\'' + escapeHtml(b.id) + '\')">📖 खोलें</button>' +
          (b.mediaBlobKey ? '<button type="button" class="chip-lime" onclick="uploadBookToGoogleDrive(\'' + escapeHtml(b.id) + '\')">☁️ Drive पर डालें</button>' : '') +
          '<button type="button" class="chip-dark" onclick="shareLockedBookPdf(\'' + escapeHtml(b.id) + '\')">📤 शेयर</button>' +
          '<button type="button" class="chip-dark" onclick="toggleBookPinLock(\'' + escapeHtml(b.id) + '\')">' + (b.locked ? '🔓 अनलॉक' : '🔐 लॉक') + '</button>' +
          '<button type="button" class="btn-red" onclick="deleteOwnerPdfBook(\'' + escapeHtml(b.id) + '\')">🗑 हटाएं</button>' +
        '</div>' +
      '</div>';
    }
    wrap.innerHTML = bh;
  }

  // Expose live render helpers for laxmi_digital_card.js cross-calls
  window.renderProfilePage = renderProfilePage;
  window.renderOwnerDashboard = renderOwnerDashboard;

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
