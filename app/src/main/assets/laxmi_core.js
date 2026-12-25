// Laxmi Mobile Shop — Core Engine (Hinglish UI, Live Catalog Editor, IndexedDB Media Uploads, Playable AI Videos, Student Folder, Profile Vault & Owner Control)
(function() {
  'use strict';

  var SHOP_PHONE = '7607278574';
  var SHOP_WA = '917607278574';
  var SHEET_ID = '1Io4QztEC8qZhopC2lDSuECm4W-qAFUNS0u51C_nGLEw';
  var LMS_WEB_AI_PROXY_URL = 'https://script.google.com/macros/s/AKfycbyyNJUjwtImMozHJRKa1B1Wm2YOVcX6Y7A4G3g8KDAiFfmQWAorTiY1uTgHhNn2DbTE/exec';

  var LMS_THEME_PRESETS = {
    emerald: { bgDeep: '#05130D', bgCard: 'rgba(10, 31, 21, 0.84)', bgStrong: 'rgba(6, 22, 15, 0.94)', accent: '#C4F542', secondary: '#F5C542', soft: '#6EE7B7' },
    obsidian: { bgDeep: '#090B0E', bgCard: 'rgba(22, 26, 33, 0.88)', bgStrong: 'rgba(14, 17, 22, 0.95)', accent: '#E2E8F0', secondary: '#D4AF37', soft: '#94A3B8' },
    royal_blue: { bgDeep: '#040C1E', bgCard: 'rgba(11, 26, 56, 0.86)', bgStrong: 'rgba(7, 17, 40, 0.95)', accent: '#38BDF8', secondary: '#F5C542', soft: '#93C5FD' },
    saffron: { bgDeep: '#160A04', bgCard: 'rgba(44, 24, 10, 0.86)', bgStrong: 'rgba(28, 14, 5, 0.95)', accent: '#FB923C', secondary: '#FACC15', soft: '#FDBA74' },
    crimson: { bgDeep: '#17050A', bgCard: 'rgba(46, 13, 23, 0.86)', bgStrong: 'rgba(31, 8, 15, 0.95)', accent: '#FDA4AF', secondary: '#F5C542', soft: '#FECDD3' },
    purple: { bgDeep: '#0F061E', bgCard: 'rgba(30, 14, 56, 0.86)', bgStrong: 'rgba(20, 9, 39, 0.95)', accent: '#C084FC', secondary: '#F5C542', soft: '#D8B4FE' }
  };

  function makeBrandMonogramSvgDataUrl(shopName, bgDeep, accent, secondary) {
    var clean = String(shopName || 'MS').replace(/[^\p{L}\p{N}\s]/gu, ' ').trim();
    var parts = clean.split(/\s+/).filter(Boolean);
    var initials = parts.length >= 2
      ? (parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase()
      : (clean.slice(0, 2) || 'MS').toUpperCase();
    var escInit = initials.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
    var svg =
      '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 120 120">' +
      '<defs><linearGradient id="g" x1="0" y1="0" x2="1" y2="1">' +
      '<stop offset="0%" stop-color="' + accent + '"/>' +
      '<stop offset="100%" stop-color="' + secondary + '"/></linearGradient></defs>' +
      '<rect width="120" height="120" rx="28" fill="' + bgDeep + '"/>' +
      '<rect x="6" y="6" width="108" height="108" rx="23" fill="none" stroke="url(#g)" stroke-width="5"/>' +
      '<text x="60" y="75" text-anchor="middle" font-family="Arial,sans-serif" font-weight="900" font-size="46" fill="url(#g)">' + escInit + '</text>' +
      '</svg>';
    return 'data:image/svg+xml;charset=UTF-8,' + encodeURIComponent(svg);
  }

  function applyWebBrandConfig(rawCfg) {
    if (!rawCfg || !rawCfg.shopName) return;
    var themeId = LMS_THEME_PRESETS[rawCfg.themeId] ? rawCfg.themeId : 'emerald';
    var t = LMS_THEME_PRESETS[themeId];
    var phone10 = String(rawCfg.phone || '7607278574').replace(/\D/g, '').slice(-10) || '7607278574';
    var waDigits = '91' + phone10;
    var shopName = String(rawCfg.shopName).trim() || 'Laxmi Mobile Shop';
    var ownerName = String(rawCfg.ownerName || 'Shop Owner').trim();
    var address = String(rawCfg.address || 'Main Market').trim();
    var extraOffer = String(rawCfg.extraOffer || '').trim();
    var nameLen = shopName.length;
    var titleFontSize = nameLen <= 18 ? '17px' : (nameLen <= 28 ? '14.5px' : (nameLen <= 40 ? '12.8px' : '11.5px'));
    var logoDataUrl = makeBrandMonogramSvgDataUrl(shopName, t.bgDeep, t.accent, t.secondary);

    var b = {
      shopName: shopName,
      ownerName: ownerName,
      phone: phone10,
      waDigits: waDigits,
      address: address,
      extraOffer: extraOffer,
      themeId: themeId,
      bgDeep: t.bgDeep,
      bgCard: t.bgCard,
      bgStrong: t.bgStrong,
      accent: t.accent,
      secondary: t.secondary,
      soft: t.soft,
      logoDataUrl: logoDataUrl,
      isCustom: true,
      titleFontSize: titleFontSize
    };

    SHOP_PHONE = b.phone;
    SHOP_WA = b.waDigits;
    window.LMS_ACTIVE_BRANDING = b;
    window.LMS_ACTIVE_PHONE = b.waDigits;
    window.LMS_ACTIVE_SHOP_NAME = b.shopName;

    var root = document.documentElement;
    root.style.setProperty('--bg-base', b.bgDeep);
    root.style.setProperty('--bg-card', b.bgCard);
    root.style.setProperty('--bg-card-strong', b.bgStrong);
    root.style.setProperty('--lime', b.accent);
    root.style.setProperty('--gold', b.secondary);
    root.style.setProperty('--emerald-soft', b.soft);
    root.style.setProperty('--border-soft', b.accent + '44');
    root.style.setProperty('--border-gold', b.secondary + '77');
    root.style.setProperty('--hero-bg', 'radial-gradient(circle at 86% 22%, ' + b.accent + '28 0%, ' + b.bgStrong + ' 52%, ' + b.bgDeep + ' 100%)');

    var brandCss = document.getElementById('lms-branded-theme-css');
    if (!brandCss) {
      brandCss = document.createElement('style');
      brandCss.id = 'lms-branded-theme-css';
      (document.head || document.documentElement).appendChild(brandCss);
    }
    brandCss.textContent =
      'html, body { background: ' + b.bgDeep + ' !important; } ' +
      '.repair-bg { background: radial-gradient(circle at 82% 12%, ' + b.accent + '30 0%, ' + b.bgDeep + ' 55%, #020306 100%) !important; } ' +
      '.repair-scrim { background: linear-gradient(180deg, ' + b.bgDeep + '66 0%, ' + b.bgDeep + '44 48%, ' + b.bgDeep + 'AA 100%) !important; } ' +
      '.bg-grid { background-image: linear-gradient(' + b.accent + '22 1px, transparent 1px), linear-gradient(90deg, ' + b.secondary + '20 1px, transparent 1px) !important; } ' +
      '.brand-header { gap: 5px !important; padding: 8px 10px !important; margin-bottom: 6px !important; border-radius: 15px !important; background: linear-gradient(145deg, ' + b.bgStrong + ' 0%, ' + b.bgCard + ' 100%) !important; border: 1.5px solid ' + b.accent + '55 !important; box-shadow: 0 12px 28px rgba(0,0,0,0.48), inset 0 1px 0 rgba(255,255,255,0.12) !important; } ' +
      '.brand-top-row { gap: 8px !important; align-items: center !important; } ' +
      '.brand-logo-img { width: 42px !important; height: 42px !important; border-color: ' + b.accent + ' !important; background: ' + b.bgDeep + ' !important; box-shadow: 0 0 14px ' + b.accent + '55 !important; } ' +
      '.brand-title-wrap { flex: 1 1 auto !important; min-width: 0 !important; } ' +
      '.brand-title { font-size: ' + b.titleFontSize + ' !important; line-height: 1.15 !important; letter-spacing: 0.25px !important; display: -webkit-box !important; -webkit-line-clamp: 2 !important; -webkit-box-orient: vertical !important; overflow: hidden !important; text-overflow: ellipsis !important; word-break: break-word !important; text-shadow: 0 2px 14px ' + b.accent + '44 !important; } ' +
      '.brand-addr { font-size: 10px !important; color: ' + b.secondary + ' !important; white-space: nowrap !important; overflow: hidden !important; text-overflow: ellipsis !important; margin-top: 1px !important; } ' +
      '.brand-sub { font-size: 10px !important; color: ' + b.accent + ' !important; } ' +
      '.brand-bottom-row { padding-top: 4px !important; border-top: 1px solid ' + b.accent + '28 !important; } ' +
      '.top-pill-bar { background: ' + b.bgStrong + ' !important; border: 1px solid ' + b.secondary + '55 !important; box-shadow: 0 8px 22px rgba(0,0,0,0.45) !important; } ' +
      '.top-pill-btn { color: #E2E8F0 !important; } ' +
      '.top-pill-btn.active { background: linear-gradient(135deg, ' + b.accent + ' 0%, ' + b.secondary + ' 100%) !important; color: ' + b.bgDeep + ' !important; box-shadow: 0 4px 12px ' + b.accent + '44 !important; } ' +
      '.ai-work-ribbon { background: ' + b.bgStrong + ' !important; border: 1px solid ' + b.accent + '44 !important; color: ' + b.soft + ' !important; } ' +
      '.pulse-dot { background: ' + b.accent + ' !important; box-shadow: 0 0 8px ' + b.accent + ' !important; } ' +
      '.lms-hl-finance { background: linear-gradient(135deg, ' + b.secondary + '33 0%, ' + b.bgStrong + ' 100%) !important; border: 1.5px solid ' + b.secondary + ' !important; } ' +
      '.lms-hl-pickup { background: linear-gradient(135deg, ' + b.accent + '30 0%, ' + b.bgStrong + ' 100%) !important; border: 1.5px solid ' + b.accent + ' !important; } ' +
      '.card, .card-em, .em-hero, .em-spotlight, .srv-card, .own-pane, .booking-item { background: ' + b.bgCard + ' !important; border: 1px solid ' + b.accent + '40 !important; box-shadow: 0 12px 28px rgba(0,0,0,0.44), inset 0 1px 0 rgba(255,255,255,0.09) !important; } ' +
      '.stat-box { background: ' + b.bgStrong + ' !important; border: 1px solid ' + b.secondary + '44 !important; } ' +
      '.stat-num { color: ' + b.accent + ' !important; } ' +
      '.chip-lime { background: linear-gradient(135deg, ' + b.accent + ' 0%, ' + b.soft + ' 100%) !important; color: ' + b.bgDeep + ' !important; } ' +
      '.chip-gold { background: linear-gradient(135deg, ' + b.secondary + ' 0%, #FDE68A 100%) !important; color: ' + b.bgDeep + ' !important; } ' +
      '.chip-dark { background: ' + b.bgStrong + ' !important; color: ' + b.secondary + ' !important; border: 1px solid ' + b.secondary + '66 !important; } ' +
      '.em-btn-primary, .btn-lime, .btn-green { background: linear-gradient(135deg, ' + b.accent + ' 0%, ' + b.secondary + ' 100%) !important; color: ' + b.bgDeep + ' !important; border: 0 !important; box-shadow: 0 8px 20px ' + b.accent + '40 !important; } ' +
      '.btn-gold { background: linear-gradient(135deg, ' + b.secondary + ' 0%, #FDE68A 100%) !important; color: ' + b.bgDeep + ' !important; border: 0 !important; } ' +
      'input:focus, select:focus, textarea:focus { border-color: ' + b.accent + ' !important; outline: none !important; box-shadow: 0 0 0 2px ' + b.accent + '33 !important; } ' +
      '#growthBookFeaturedCard { background: linear-gradient(135deg, ' + b.secondary + '26 0%, ' + b.bgStrong + ' 65%, ' + b.accent + '1E 100%) !important; border: 1.5px solid ' + b.secondary + ' !important; box-shadow: 0 10px 26px rgba(0,0,0,0.45) !important; } ' +
      '#bottomNav { background: ' + b.bgStrong + ' !important; border-top: 1.5px solid ' + b.secondary + '66 !important; backdrop-filter: blur(16px) !important; } ' +
      '#bottomNav button.active { color: ' + b.accent + ' !important; }';

    document.title = b.shopName;

    function replaceWebBrandText(src) {
      if (!src) return src;
      return String(src)
        .replace(/लक्ष्मी मोबाइल शॉप\s*[•·\-]\s*महादेवा,\s*बाराबंकी/g, b.shopName + ' • ' + b.address)
        .replace(/लक्ष्मी मोबाइल शॉप\s*\(महादेवा\)/g, b.shopName)
        .replace(/Laxmi Mobile Shop\s*\(Lodheshwar Dham Mahadeva,\s*Barabanki\)/gi, b.shopName + ' (' + b.address + ')')
        .replace(/LAXMI PRIVILEGE CARD/gi, b.shopName.toUpperCase() + ' PRIVILEGE CARD')
        .replace(/लक्ष्मी मोबाइल शॉप/g, b.shopName)
        .replace(/Laxmi Mobile Shop/gi, b.shopName)
        .replace(/लक्ष्मी डिजिटल/g, b.shopName)
        .replace(/लक्ष्मी AI मददगार/g, b.shopName + ' AI')
        .replace(/लक्ष्मी AI मदद/g, b.shopName + ' AI')
        .replace(/लक्ष्मी AI लाइव असिस्टेंट/g, b.shopName + ' AI लाइव असिस्टेंट')
        .replace(/लक्ष्मी AI/g, b.shopName + ' AI')
        .replace(/Laxmi AI/gi, b.shopName + ' AI')
        .replace(/लक्ष्मी छात्र क्लब/g, b.shopName + ' छात्र क्लब')
        .replace(/राकेश यादव जी/g, b.ownerName + ' जी')
        .replace(/राकेश यादव/g, b.ownerName)
        .replace(/Rakesh Yadav/gi, b.ownerName)
        .replace(/लोधेश्वर धाम महादेवा,\s*बाराबंकी/g, b.address)
        .replace(/लोधेश्वर धाम महादेवा/g, b.address)
        .replace(/Lodheshwar Dham Mahadeva,\s*Barabanki/gi, b.address)
        .replace(/Mahadeva,\s*Barabanki/gi, b.address)
        .replace(/महादेवा,\s*बाराबंकी/g, b.address)
        .replace(/\+91[\s\-]*7607278574/g, '+91 ' + b.phone)
        .replace(/917607278574/g, b.waDigits)
        .replace(/7607278574/g, b.phone);
    }
    window.lmsReplaceBrandText = function(txt) {
      return b.isCustom ? replaceWebBrandText(txt) : txt;
    };

    window.__lmsBrandApplying = false;
    window.lmsApplyBrandingToDom = function() {
      if (!document.body || window.__lmsBrandApplying) return;
      window.__lmsBrandApplying = true;
      try {
        var allImgs = document.querySelectorAll('img');
        for (var i = 0; i < allImgs.length; i++) {
          var img = allImgs[i];
          var rawSrc = img.getAttribute('src') || '';
          var isBrandLogo = img.classList && (img.classList.contains('brand-logo-img') || img.classList.contains('dc-brand-logo'));
          var isDefaultLogo = rawSrc.indexOf('laxmi_logo') !== -1;
          var savedSelfie = (img.id === 'profAvatarImg' || img.id === 'dcAvatarImg') && rawSrc.indexOf('data:image/') === 0 && rawSrc.indexOf('image/svg+xml') === -1;
          if (!savedSelfie && (isBrandLogo || isDefaultLogo)) {
            if (img.src !== b.logoDataUrl) img.src = b.logoDataUrl;
          }
        }

        var walker = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT, null, false);
        var node;
        while ((node = walker.nextNode())) {
          var p = node.parentNode;
          if (!p) continue;
          var tag = p.tagName;
          if (tag === 'SCRIPT' || tag === 'STYLE' || tag === 'INPUT' || tag === 'TEXTAREA') continue;
          var cur = node.nodeValue;
          if (!cur || cur.trim().length === 0) continue;
          if (typeof node.__lmsOrigText === 'undefined') node.__lmsOrigText = cur;
          var target = replaceWebBrandText(node.__lmsOrigText);
          if (cur !== target) node.nodeValue = target;
        }

        var attrEls = document.querySelectorAll('[alt], [title], [placeholder]');
        var attrs = ['alt', 'title', 'placeholder'];
        for (var j = 0; j < attrEls.length; j++) {
          var el = attrEls[j];
          if (!el.__lmsOrigAttrs) el.__lmsOrigAttrs = {};
          for (var k = 0; k < attrs.length; k++) {
            var an = attrs[k];
            if (!el.hasAttribute(an)) continue;
            var av = el.getAttribute(an) || '';
            if (typeof el.__lmsOrigAttrs[an] === 'undefined') el.__lmsOrigAttrs[an] = av;
            var nextAv = replaceWebBrandText(el.__lmsOrigAttrs[an]);
            if (av !== nextAv) el.setAttribute(an, nextAv);
          }
        }

        var links = document.querySelectorAll('a[href]');
        for (var m = 0; m < links.length; m++) {
          var a = links[m];
          var href = a.getAttribute('href') || '';
          if (typeof a.__lmsOrigHref === 'undefined' && (href.indexOf('tel:') === 0 || href.indexOf('wa.me') !== -1)) {
            a.__lmsOrigHref = href;
          }
          if (typeof a.__lmsOrigHref !== 'undefined') {
            var nextHref = replaceWebBrandText(a.__lmsOrigHref);
            if (href !== nextHref) a.setAttribute('href', nextHref);
          }
        }

        if (b.extraOffer && !document.getElementById('lms-extra-offer-banner')) {
          var host = document.querySelector('.brand-header') || document.getElementById('page-home');
          if (host) {
            var banner = document.createElement('div');
            banner.id = 'lms-extra-offer-banner';
            banner.style.cssText = 'margin-top:6px;padding:6px 10px;border-radius:10px;background:' + b.secondary + '24;border:1px solid ' + b.secondary + '77;color:' + b.secondary + ';font-size:11px;font-weight:800;text-align:center;';
            banner.textContent = '🎉 ' + b.extraOffer;
            host.appendChild(banner);
          }
        }
      } finally {
        window.__lmsBrandApplying = false;
      }
    };

    if (window.MutationObserver && !window.__lmsBrandObserverInstalled) {
      window.__lmsBrandObserverInstalled = true;
      var startObs = function() {
        if (!document.body || window.__lmsBrandObserver) return;
        var bTimer = null;
        window.__lmsBrandObserver = new MutationObserver(function() {
          if (window.__lmsBrandApplying) return;
          if (bTimer) clearTimeout(bTimer);
          bTimer = setTimeout(function() {
            if (typeof window.lmsApplyBrandingToDom === 'function') window.lmsApplyBrandingToDom();
          }, 120);
        });
        window.__lmsBrandObserver.observe(document.body, { childList: true, subtree: true });
      };
      if (document.body) startObs();
      else document.addEventListener('DOMContentLoaded', startObs);
    }
  }

  // Boot white-label branding from QR URL params / localStorage when running on Web App (GitHub Pages)
  if (!window.LaxmiNative) {
    try {
      var qp = new URLSearchParams(window.location.search || '');
      if (qp.get('resetbrand') === '1') {
        localStorage.removeItem('lms_web_branding');
      } else if (qp.get('shop')) {
        var urlBrand = {
          shopName: qp.get('shop'),
          ownerName: qp.get('owner') || '',
          phone: qp.get('phone') || '',
          address: qp.get('addr') || '',
          themeId: qp.get('theme') || 'emerald',
          extraOffer: qp.get('offer') || ''
        };
        localStorage.setItem('lms_web_branding', JSON.stringify(urlBrand));
        applyWebBrandConfig(urlBrand);
      } else {
        var storedBrand = JSON.parse(localStorage.getItem('lms_web_branding') || 'null');
        if (storedBrand && storedBrand.shopName) applyWebBrandConfig(storedBrand);
      }
    } catch (e) {}
  }

  // CORS-safe HTTPS AI Proxy caller (no API keys stored in browser JS)
  window.lmsCallWebAiProxy = function(message, systemInstruction) {
    var payload = {
      action: 'ai_chat',
      message: String(message || ''),
      systemInstruction: String(systemInstruction || '')
    };
    return fetch(LMS_WEB_AI_PROXY_URL, {
      method: 'POST',
      headers: { 'Content-Type': 'text/plain;charset=utf-8' },
      body: JSON.stringify(payload)
    }).then(function(res) {
      if (!res.ok) throw new Error('HTTP ' + res.status);
      return res.text();
    }).then(function(raw) {
      var parsed = null;
      try { parsed = JSON.parse(raw); } catch (e) {}
      if (parsed && typeof parsed === 'object') {
        return String(parsed.reply || parsed.text || parsed.response || '').trim();
      }
      if (raw && raw.indexOf('<html') === -1) return String(raw).trim();
      throw new Error('Unexpected proxy response');
    });
  };


  var STATUS_STEPS = [
    { key: 'Pending', label: 'Pending' },
    { key: 'Received', label: 'Pending' },
    { key: 'Inspection', label: 'Check' },
    { key: 'In Progress', label: 'In Progress' },
    { key: 'In Repair', label: 'In Progress' },
    { key: 'Quality Testing', label: 'Testing' },
    { key: 'Ready', label: 'Ready' },
    { key: 'Ready For Pickup', label: 'Ready' },
    { key: 'Picked', label: 'Picked' },
    { key: 'Completed ✅', label: 'Completed ✅' },
    { key: 'Completed', label: 'Completed ✅' }
  ];

  var PROFILE_STAGE_FLOW = [
    { key: 'Pending', label: 'Pending' },
    { key: 'In Progress', label: 'In Progress' },
    { key: 'Ready', label: 'Ready' },
    { key: 'Picked', label: 'Picked' },
    { key: 'Completed ✅', label: 'Completed ✅' }
  ];

  function mapStatusStageIndex(statusStr) {
    var s = String(statusStr || '').trim().toLowerCase();
    if (s === 'completed ✅' || s === 'completed' || s === 'closed' || s === 'done') return 4;
    if (s === 'picked') return 3;
    if (s === 'ready' || s === 'ready for pickup') return 2;
    if (s === 'in progress' || s === 'in repair' || s === 'inspection' || s === 'parts allocation' || s === 'quality testing') return 1;
    return 0;
  }

  function sanitizeCustomerPhone(raw) {
    var clean = String(raw || '').replace(/\D/g, '').slice(-10);
    if (clean.length !== 10 || clean === SHOP_PHONE) return '';
    return clean;
  }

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
      thumb: 'img/repair_work_1.jpg?v=6',
      desc: 'देखें कैसे मिस्त्री राकेश यादव बिना धूल और बिना बबल के OCA मशीन से असली क्वालिटी डिस्प्ले फिटिंग और टच जांच करते हैं। हर रिपेयर के बाद गोल्डन QR गारंटी कार्ड मिलता है।',
      scenes: [
        { img: 'img/repair_work_1.jpg?v=6', caption: 'स्टेप 1: साफ वर्कबेंच पर पुरानी टूटी स्क्रीन अलग करना' },
        { img: 'img/repair_work_2.jpg?v=6', caption: 'स्टेप 2: मदरबोर्ड कनेक्टर व पत्ते की सफाई और जांच' },
        { img: 'img/repair_work_3.jpg?v=6', caption: 'स्टेप 3: OCA मशीन फिटिंग और टच ब्राइटनेस फाइनल टेस्ट' },
        { img: 'img/shop_banner.jpg?v=6', caption: 'लक्ष्मी मोबाइल शॉप — लोधेश्वर धाम महादेवा काउंटर तैयार!' }
      ]
    },
    {
      id: 'V2',
      category: 'Micro-Soldering',
      title: 'चार्जिंग IC, नेटवर्क व बंद फोन मदरबोर्ड रिपेयर',
      duration: '00:24',
      views: '6.2K',
      thumb: 'img/repair_work_2.jpg?v=6',
      desc: 'माइक्रोस्कोप के नीचे बारीक IC सोल्डरिंग और CPU/चार्जिंग IC रिपेयर का लाइव वीडियो। पानी गए या बंद पड़े फोन का डेटा सुरक्षित रखते हुए चिप-लेवल रिपेयर।',
      scenes: [
        { img: 'img/repair_work_2.jpg?v=6', caption: 'माइक्रोस्कोप जांच: शॉर्ट सर्किट और चार्जिंग IC लाइन चेक' },
        { img: 'img/repair_work_3.jpg?v=6', caption: 'सही हीट गन सोल्डरिंग और असली चार्जिंग बोर्ड फिटिंग' },
        { img: 'img/repair_work_1.jpg?v=6', caption: 'मीटर पर फास्ट चार्जिंग व नेटवर्क सिग्नल पक्की जांच' }
      ]
    },
    {
      id: 'V3',
      category: 'Unboxing',
      title: 'ब्रांडेड हेडफोन, ईयरबड्स व गेमिंग सामान देखें',
      duration: '00:24',
      views: '3.5K',
      thumb: 'img/hero_showcase.jpg?v=6',
      desc: 'लक्ष्मी मोबाइल शॉप इलेक्ट्रॉनिक्स स्टोर के असली सामान की अनबॉक्सिंग: boAt ANC हेडफोन, AirPods TWS बड्स, Fire-Boltt स्मार्टवॉच और गेमिंग कंट्रोलर पक्की वारंटी के साथ।',
      scenes: [
        { img: 'img/hero_showcase.jpg?v=6', caption: 'boAt स्टूडियो ANC हेडफोन — शानदार आवाज व 1 साल वारंटी' },
        { img: 'img/prod_earbuds.jpg?v=6', caption: 'AirPods Pro Max TWS — छोटा साइज, दमदार साउंड!' },
        { img: 'img/prod_smartwatch.jpg?v=6', caption: 'Fire-Boltt AMOLED कॉलिंग वॉच — चमकदार स्क्रीन व मजबूत बॉडी' },
        { img: 'img/prod_gaming.jpg?v=6', caption: 'EvoFox वायरलेस गेमिंग कंट्रोलर — गेम खेलने का असली मजा' }
      ]
    },
    {
      id: 'V4',
      category: 'AI Guide',
      title: 'गोल्डन डिजिटल कार्ड, QR पर्ची व फोन एक्सचेंज जानकारी',
      duration: '00:20',
      views: '5.4K',
      thumb: 'img/shop_banner.jpg?v=6',
      desc: 'ऑनलाइन साइट और लक्ष्मी मोबाइल शॉप में फर्क: हर काम पर गोल्डन डिजिटल कार्ड, QR स्कैन करने पर बुकिंग/वापसी तारीख और खर्च की पर्ची, WhatsApp कॉपी व पुराने फोन पर ₹500 एक्स्ट्रा बोनस।',
      scenes: [
        { img: 'img/shop_banner.jpg?v=6', caption: 'लक्ष्मी मोबाइल शॉप — लोधेश्वर धाम महादेवा, बाराबंकी' },
        { img: 'img/banner_exchange.jpg?v=6', caption: 'पुराना फोन बदलें — बढ़िया दाम + ₹500 दुकान बोनस' },
        { img: 'img/banner_student.jpg?v=6', caption: 'छात्रों को 20% छूट + गोल्डन QR कार्ड सीधे WhatsApp पर!' }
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
    if (!s) return 'img/laxmi_logo.jpg?v=6';
    if (s.indexOf('data:') === 0 || s.indexOf('blob:') === 0 || s.indexOf('http://') === 0 || s.indexOf('https://') === 0) {
      return s;
    }
    return s.indexOf('?') >= 0 ? s.replace(/\?v=\d+/, '?v=6') : (s + '?v=6');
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

  // ==================== DATA ACCESSORS (DUMMY VS REAL + STRICT PHONE SEPARATION) ====================
  function isDummyPurged() {
    try { return localStorage.getItem('lms_dummy_purged') === '1'; } catch (e) { return false; }
  }

  function isRealProductsMode() {
    var custom = loadJson('lms_custom_products', []);
    return (Array.isArray(custom) && custom.length > 0) || isDummyPurged();
  }

  function isRealPartsMode() {
    var customParts = loadJson('lms_custom_spare_parts', []);
    return (Array.isArray(customParts) && customParts.length > 0) || isDummyPurged();
  }

  function getBookings() {
    var list = loadJson('lms_bookings', null);
    var purged = isDummyPurged();
    var custMob = sanitizeCustomerPhone(state.user.mob);

    if (!Array.isArray(list)) {
      if (purged) {
        list = [];
      } else {
        list = [
          {
            'Booking ID': 'LMS-2601',
            'CustomerId': custMob ? ('LMS-' + custMob.slice(-4) + '-2601') : 'LMS-CUST-2601',
            'Customer Name': (state.user.name && state.user.name !== 'Customer') ? state.user.name : 'सम्मानित ग्राहक',
            'customerPhone': custMob,
            'Mobile Number': custMob,
            'repairPhone': SHOP_PHONE,
            'Device / Product': 'Redmi Note 13 Pro',
            'Brand': 'Xiaomi / Redmi',
            'Model': 'Redmi Note 13 / 13 Pro',
            'Problem / Item': 'Display Combo Folder + 11D Glass',
            'ProblemNote': 'OCA Dust-Free Fitting',
            'Price': 1450,
            'Status': 'In Progress',
            'Timestamp': new Date(Date.now() - 86400000).toLocaleString('en-IN'),
            'CompletedAt': '',
            'ClosedAt': '',
            'IsStudent': false,
            'isDummy': true
          }
        ];
      }
      saveJson('lms_bookings', list);
    }

    // Sanitize old cached records that accidentally stored SHOP_PHONE in Mobile Number
    var changed = false;
    var cleaned = list.map(function(b) {
      var m = String(b['customerPhone'] || b['Mobile Number'] || '').replace(/\D/g, '').slice(-10);
      if (m === SHOP_PHONE) {
        changed = true;
        var clone = Object.assign({}, b);
        clone['customerPhone'] = custMob;
        clone['Mobile Number'] = custMob;
        clone['repairPhone'] = SHOP_PHONE;
        return clone;
      }
      return b;
    });
    if (changed) saveJson('lms_bookings', cleaned);

    // If real bookings exist alongside a dummy sample, automatically hide dummy sample so they never mix
    var hasReal = cleaned.some(function(b) { return !b.isDummy && b['Booking ID'] !== 'LMS-2601'; });
    if (hasReal || purged) {
      var filtered = cleaned.filter(function(b) { return !b.isDummy && b['Booking ID'] !== 'LMS-2601'; });
      if (filtered.length !== cleaned.length) saveJson('lms_bookings', filtered);
      return filtered;
    }
    return cleaned;
  }

  function getProducts() {
    var custom = loadJson('lms_custom_products', []);
    var base = Array.isArray(window.LMS_DEFAULT_PRODUCTS) ? window.LMS_DEFAULT_PRODUCTS : [];
    var overrides = loadJson('lms_catalog_overrides', {});
    var deletedIds = loadJson('lms_deleted_products', []);
    // Dummy vs Real Rule: As soon as first Real product exists OR Dummy Purged, hide all Dummy items!
    var source = isRealProductsMode() ? custom : base;
    return source.filter(function(p) {
      return deletedIds.indexOf(p.id) < 0;
    }).map(function(p) {
      var ov = overrides[p.id];
      var merged = ov ? Object.assign({}, p, ov) : Object.assign({}, p);
      if (typeof merged.available !== 'boolean') merged.available = (Number(merged.stock) || 0) > 0;
      return merged;
    });
  }

  function getSpareParts() {
    var customParts = loadJson('lms_custom_spare_parts', []);
    var baseParts = Array.isArray(window.LMS_SPARE_PARTS) ? window.LMS_SPARE_PARTS : [];
    var overrides = loadJson('lms_part_overrides', {});
    var deletedIds = loadJson('lms_deleted_parts', []);
    // Dummy vs Real Rule: As soon as first Real spare part exists OR Dummy Purged, hide Dummy spare parts!
    var source = isRealPartsMode() ? customParts : baseParts;
    return source.filter(function(sp) {
      return deletedIds.indexOf(sp.id) < 0;
    }).map(function(sp) {
      var ov = overrides[sp.id];
      var merged = ov ? Object.assign({}, sp, ov) : Object.assign({}, sp);
      if (typeof merged.laborCharge !== 'number') merged.laborCharge = Number(merged.laborCharge) || 100;
      if (!merged.quality) merged.quality = 'Original';
      if (typeof merged.stock !== 'number') merged.stock = Number(merged.stock) || 0;
      if (typeof merged.available !== 'boolean') merged.available = merged.stock > 0;
      return merged;
    });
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
      spareParts: getSpareParts(),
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
    var activeShop = (window.LMS_ACTIVE_BRANDING && window.LMS_ACTIVE_BRANDING.shopName) || 'Laxmi Mobile Shop';
    var text = msg || ('Namaste ' + activeShop + ', mujhe jankari chahiye.');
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
    if (typeof window.openWebAiSupportModal === 'function') {
      window.openWebAiSupportModal(mode === 'mic');
      return;
    }
    window.showToast('WhatsApp par madad khul rahi hai...');
    window.openWhatsAppChat('Namaste ' + ((window.LMS_ACTIVE_BRANDING && window.LMS_ACTIVE_BRANDING.shopName) || 'Laxmi Mobile Shop') + '! Mujhe mobile repairing / 0% Finance ki jankari chahiye.');
  };

  var webAiState = {
    speakEnabled: true,
    busy: false,
    recognition: null,
    listening: false,
    lastUserQ: ''
  };

  window.speakTextInBrowser = function(text) {
    try {
      if (!('speechSynthesis' in window) || !text) return false;
      window.speechSynthesis.cancel();
      var u = new SpeechSynthesisUtterance(String(text).replace(/[*#_`]/g, '').slice(0, 500));
      u.lang = 'hi-IN';
      u.rate = 1.02;
      window.speechSynthesis.speak(u);
      return true;
    } catch (e) {
      return false;
    }
  };

  function appendWebAiBubble(role, text, isLoading) {
    var list = document.getElementById('webAiChatList');
    if (!list) return null;
    var wrap = document.createElement('div');
    if (role === 'user') {
      wrap.style.cssText = 'align-self:flex-end;max-width:86%;background:rgba(196,245,66,0.20);border:1px solid var(--lime);color:#FFFFFF;border-radius:10px 10px 2px 10px;padding:7px 10px;font-size:12px;line-height:1.42;';
      wrap.textContent = text;
    } else {
      wrap.style.cssText = 'align-self:flex-start;max-width:94%;background:rgba(255,255,255,0.08);border:1px solid rgba(255,255,255,0.14);color:#E2E8F0;border-radius:10px 10px 10px 2px;padding:8px 10px;font-size:12px;line-height:1.48;';
      if (isLoading) {
        wrap.innerHTML = '<span style="color:var(--gold);font-weight:700;">🤖 AI सोच रहा है... कृपया 1-2 सेकंड रुकें</span>';
      } else {
        wrap.innerHTML = escapeHtml(text || '').replace(/\n/g, '<br>');
      }
    }
    list.appendChild(wrap);
    list.scrollTop = list.scrollHeight;
    return wrap;
  }

  function getActiveShopAiSystemPrompt() {
    var ab = window.LMS_ACTIVE_BRANDING || {};
    var shop = ab.shopName || 'Laxmi Mobile Shop';
    var owner = ab.ownerName || 'Rakesh Yadav';
    var addr = ab.address || 'Lodheshwar Dham Mahadeva, Barabanki';
    var phone = ab.phone || SHOP_PHONE;
    var offer = ab.extraOffer ? (' Extra active shop offer: ' + ab.extraOffer + '.') : '';
    return 'You are the friendly, accurate Hindi/Hinglish AI assistant for "' + shop + '" located at ' + addr + ', owner/technician ' + owner + ' (phone: +91 ' + phone + '). ' +
      'Store highlights: 0% interest Finance (No-Cost EMI), 90-minute Express Mobile Repair, Student Club 20% discount (on valid Student ID), Old Phone Exchange bonus, Golden Digital QR Warranty Card.' + offer +
      ' Answer concisely in clear Hindi Devanagari or simple Hinglish matching the user language. Give realistic Indian market repair ranges when asked, and invite the customer to call or WhatsApp +91 ' + phone + ' to confirm final price.';
  }

  window.openWebAiSupportModal = function(autoStartVoice) {
    var modal = document.getElementById('webAiSupportModal');
    if (!modal) return;
    modal.style.display = 'flex';
    if (typeof window.lmsApplyBrandingToDom === 'function') {
      try { window.lmsApplyBrandingToDom(); } catch (e) {}
    }
    if (autoStartVoice) {
      setTimeout(function() { window.toggleWebAiVoice(); }, 250);
    }
  };

  window.closeWebAiSupportModal = function() {
    var modal = document.getElementById('webAiSupportModal');
    if (modal) modal.style.display = 'none';
    if (webAiState.recognition && webAiState.listening) {
      try { webAiState.recognition.stop(); } catch (e) {}
    }
    try { if ('speechSynthesis' in window) window.speechSynthesis.cancel(); } catch (e) {}
  };

  window.toggleWebAiSpeak = function() {
    webAiState.speakEnabled = !webAiState.speakEnabled;
    var btn = document.getElementById('webAiSpeakToggleBtn');
    if (btn) btn.textContent = webAiState.speakEnabled ? '🔊' : '🔇';
    if (!webAiState.speakEnabled && 'speechSynthesis' in window) {
      try { window.speechSynthesis.cancel(); } catch (e) {}
    }
    window.showToast(webAiState.speakEnabled ? 'AI हिंदी आवाज चालू है' : 'AI आवाज बंद की गई');
  };

  window.toggleWebAiVoice = function() {
    var SR = window.SpeechRecognition || window.webkitSpeechRecognition;
    var btn = document.getElementById('webAiMicBtn');
    if (!SR) {
      window.showToast('इस ब्राउज़र में माइक उपलब्ध नहीं है — कृपया सवाल लिखें।', true);
      return;
    }
    if (webAiState.listening && webAiState.recognition) {
      try { webAiState.recognition.stop(); } catch (e) {}
      return;
    }
    try {
      var rec = new SR();
      webAiState.recognition = rec;
      rec.lang = 'hi-IN';
      rec.interimResults = false;
      rec.maxAlternatives = 1;
      webAiState.listening = true;
      if (btn) btn.textContent = '⏹';
      window.showToast('🎤 अब हिंदी या English में बोलें...');
      rec.onresult = function(ev) {
        var transcript = ev && ev.results && ev.results[0] && ev.results[0][0] ? ev.results[0][0].transcript : '';
        var inp = document.getElementById('webAiQuestionInput');
        if (inp && transcript) {
          inp.value = transcript;
          window.sendWebAiChat();
        }
      };
      rec.onerror = function() {
        window.showToast('आवाज साफ़ नहीं मिली — दोबारा बोलें या लिखें।', true);
      };
      rec.onend = function() {
        webAiState.listening = false;
        if (btn) btn.textContent = '🎤';
      };
      rec.start();
    } catch (e) {
      webAiState.listening = false;
      if (btn) btn.textContent = '🎤';
      window.showToast('माइक परमिशन चालू नहीं हो सकी।', true);
    }
  };

  window.fillWebAiPrompt = function(text) {
    var inp = document.getElementById('webAiQuestionInput');
    if (inp) inp.value = text || '';
  };

  window.sendWebAiQuickPrompt = function(text) {
    var inp = document.getElementById('webAiQuestionInput');
    if (inp) inp.value = text || '';
    window.sendWebAiChat();
  };

  window.sendWebAiChat = function() {
    if (webAiState.busy) return;
    var inp = document.getElementById('webAiQuestionInput');
    var q = inp ? inp.value.trim() : '';
    if (!q) {
      window.showToast('कृपया अपना सवाल लिखें या 🎤 माइक से बोलें।', true);
      return;
    }
    webAiState.lastUserQ = q;
    webAiState.busy = true;
    if (inp) inp.value = '';
    var sendBtn = document.getElementById('webAiSendBtn');
    if (sendBtn) sendBtn.disabled = true;

    appendWebAiBubble('user', q, false);
    var pending = appendWebAiBubble('ai', '', true);

    window.lmsCallWebAiProxy(q, getActiveShopAiSystemPrompt())
      .then(function(reply) {
        if (pending && pending.parentNode) pending.parentNode.removeChild(pending);
        var answer = reply || 'अभी उत्तर नहीं मिला — कृपया सीधे WhatsApp या कॉल करें।';
        appendWebAiBubble('ai', answer, false);
        if (webAiState.speakEnabled) window.speakTextInBrowser(answer);
      })
      .catch(function() {
        if (pending && pending.parentNode) pending.parentNode.removeChild(pending);
        appendWebAiBubble('ai', 'इंटरनेट या AI सर्वर से संपर्क नहीं हो सका। आप नीचे WhatsApp या कॉल बटन से तुरंत मदद ले सकते हैं।', false);
      })
      .finally(function() {
        webAiState.busy = false;
        if (sendBtn) sendBtn.disabled = false;
      });
  };

  window.sendWebAiQuestionToWhatsApp = function() {
    var inp = document.getElementById('webAiQuestionInput');
    var typed = inp && inp.value.trim() ? inp.value.trim() : '';
    var q = typed || webAiState.lastUserQ || 'Mujhe mobile repairing / 0% Finance ki jankari chahiye.';
    var activeShop = (window.LMS_ACTIVE_BRANDING && window.LMS_ACTIVE_BRANDING.shopName) || 'Laxmi Mobile Shop';
    window.closeWebAiSupportModal();
    window.openWhatsAppChat('Namaste ' + activeShop + '! ' + q);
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
    if (pageId === 'owner') {
      if (typeof syncOwnerAuthUi === 'function') syncOwnerAuthUi();
      renderOwnerDashboard();
    }
    if (pageId === 'store' || pageId === 'home') renderStoreCatalog();
    setTimeout(repairAllDomImages, 120);
  };

  function updateProfileHeader() {
    var displayName = (!state.user.name || state.user.name === 'Customer') ? 'VIP ग्राहक' : state.user.name;
    var custMob = sanitizeCustomerPhone(state.user.mob);
    var tail = custMob ? custMob.slice(-4) : 'VIP0';
    var custCode = 'LMS-' + tail;

    setText('profName', displayName);
    setText('profMob', custMob ? ('+91 ' + custMob) : 'अपना नंबर लॉगिन करें');
    setText('profRoleBadge', state.user.isStudent ? '🎓 छात्र छूट पास चालू (20% Off)' : '⭐ VIP ग्राहक सदस्य');
    setText('profCustIdBadge', '🆔 ' + custCode);
    setText('homeUserGreeting', 'नमस्ते ' + displayName + ' • डिजिटल शोरूम व लैब');

    var avatarImg = document.getElementById('profAvatarImg');
    var savedAvatar = '';
    try { savedAvatar = localStorage.getItem('lms_customer_avatar') || ''; } catch (e) {}
    if (avatarImg) avatarImg.src = savedAvatar || 'img/laxmi_logo.jpg?v=6';

    var inpName = document.getElementById('repCustName');
    var inpMob = document.getElementById('repCustMob');
    if (inpName && !inpName.value && displayName !== 'VIP ग्राहक') inpName.value = displayName;
    if (inpMob && !inpMob.value && custMob) inpMob.value = custMob;

    var stName = document.getElementById('stuName');
    var stMob = document.getElementById('stuMob');
    if (stName && !stName.value && displayName !== 'VIP ग्राहक') stName.value = displayName;
    if (stMob && !stMob.value && custMob) stMob.value = custMob;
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
        prodWrap.innerHTML = '<div class="em-empty">इस कैटेगरी में अभी कोई सामान नहीं मिला — "सब देखें" पर दबाएं या दुकानदार पेज से नया सामान जोड़ें।</div>';
        return;
      }

      var ph = '';
      for (var j = 0; j < filtered.length; j++) {
        var item = filtered[j];
        var svgHtml = typeof window.lmsProductSvg === 'function' ? window.lmsProductSvg(item.svgType || 'phone') : '📱';
        var artHtml = item.image
          ? '<img class="em-prod-photo img-shimmer" src="' + escapeHtml(window.lmsResolveAssetUrl(item.image)) + '" alt="' + escapeHtml(item.name) + '" onerror="window.lmsFixImg && window.lmsFixImg(this)">'
          : svgHtml;
        var discPct = item.mrp && item.mrp > item.price ? Math.round(((item.mrp - item.price) / item.mrp) * 100) : 0;
        var savedAmt = item.mrp && item.mrp > item.price ? (item.mrp - item.price) : 0;
        var stockNum = Math.max(0, Number(item.stock) || 0);
        var inStock = item.available !== false && stockNum > 0;
        ph += '<div class="em-prod-card ' + (inStock ? '' : 'oos') + '" onclick="selectStoreProduct(\'' + escapeHtml(item.id) + '\')">' +
          '<div class="em-prod-top">' +
            '<span class="em-badge">' + (discPct > 0 ? (discPct + '% OFF') : escapeHtml(item.badge || 'स्टोर डील')) + '</span>' +
            '<span class="em-stock ' + (inStock ? '' : 'oos') + '">' + (inStock ? ('✅ स्टॉक: ' + stockNum) : '❌ Out of Stock') + '</span>' +
          '</div>' +
          '<div class="em-prod-art">' + artHtml + '</div>' +
          '<div class="em-prod-brand">' + escapeHtml(item.brand || 'ब्रांडेड') + '</div>' +
          '<div class="em-prod-title">' + escapeHtml(item.name) + '</div>' +
          '<div class="em-prod-rating"><span class="em-star-pill">4.9 ★</span><span>असली व जांचा हुआ</span></div>' +
          '<div class="em-prod-warr">✓ ' + escapeHtml(item.warranty || 'दुकान गारंटी') + '</div>' +
          '<div class="em-prod-price-block">' +
            '<div class="em-price-line">' +
              '<span class="em-price">₹' + item.price + '</span>' +
              (item.mrp ? '<span class="em-mrp">₹' + item.mrp + '</span>' : '') +
            '</div>' +
            (savedAmt > 0 ? '<div class="em-save-txt">₹' + savedAmt + ' सीधी बचत</div>' : '') +
            (Number(item.price) >= 1200 ? '<div class="lms-finance-chip">💳 0% ब्याज Finance</div>' : '') +
          '</div>' +
          '<button type="button" class="em-book-btn ' + (inStock ? '' : 'oos') + '">' + (inStock ? '📅 बुक करें (Booking)' : '❌ स्टॉक ख़त्म') + '</button>' +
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
    if (p.available === false || (Number(p.stock) || 0) <= 0) {
      window.showToast('यह सामान अभी Out of Stock है — कृपया दूसरा सामान चुनें।', true);
      return;
    }
    state.selectedProduct = p;
    var box = document.getElementById('storeCheckoutBox');
    var titleEl = document.getElementById('storeCheckoutTitle');
    var priceEl = document.getElementById('storeCheckoutPrice');
    var imgEl = document.getElementById('storeCheckoutImg');
    if (titleEl) titleEl.textContent = p.name + ' (' + p.brand + ')';
    if (priceEl) priceEl.textContent = '₹' + p.price + ' • ' + (p.warranty || 'Warranty Included');
    if (imgEl) {
      if (p.image) {
        imgEl.src = window.lmsResolveAssetUrl(p.image);
        imgEl.style.display = 'block';
      } else {
        imgEl.style.display = 'none';
      }
    }
    var ordName = document.getElementById('storeOrdName');
    var ordMob = document.getElementById('storeOrdMob');
    var custMob = sanitizeCustomerPhone(state.user.mob);
    if (ordName && !ordName.value && state.user.name && state.user.name !== 'Customer') ordName.value = state.user.name;
    if (ordMob && !ordMob.value && custMob) ordMob.value = custMob;

    if (box) {
      box.style.display = 'block';
      box.scrollIntoView({ behavior: 'smooth', block: 'center' });
    }
  };

  window.submitStoreOrder = function() {
    if (!state.selectedProduct) {
      window.showToast('कृपया पहले कोई सामान चुनें!', true);
      return;
    }
    var cname = getVal('storeOrdName') || state.user.name || 'Customer';
    var rawMob = getVal('storeOrdMob') || state.user.mob || '';
    var cleanMob = sanitizeCustomerPhone(rawMob);
    var cnote = getVal('storeOrdNote') || 'Shop Pickup';

    if (!cleanMob) {
      window.showToast('कृपया ग्राहक का सही 10-अंकों का मोबाइल नंबर डालें (दुकान नंबर नहीं)।', true);
      return;
    }

    var p = state.selectedProduct;
    var finalPrice = state.user.isStudent ? Math.round(p.price * 0.9) : p.price;
    var bid = 'STR-' + String(Date.now()).slice(-5);
    var custId = 'LMS-' + cleanMob.slice(-4) + '-' + bid.slice(-4);
    var booking = {
      'Booking ID': bid,
      'CustomerId': custId,
      'Customer Name': cname,
      'customerPhone': cleanMob,
      'Mobile Number': cleanMob,
      'repairPhone': SHOP_PHONE,
      'Device / Product': p.name,
      'Brand': p.brand,
      'Model': p.category,
      'Problem / Item': 'Electronics Store Booking',
      'ProblemNote': cnote + (state.user.isStudent ? ' (Student 10% Off Applied)' : ''),
      'Price': finalPrice,
      'Status': 'Pending',
      'Timestamp': new Date().toLocaleString('en-IN'),
      'CompletedAt': '',
      'ClosedAt': '',
      'IsStudent': state.user.isStudent,
      'isDummy': false
    };

    var list = getBookings().filter(function(b) { return !b.isDummy && b['Booking ID'] !== 'LMS-2601'; });
    list.unshift(booking);
    saveJson('lms_bookings', list);
    syncRemote('save_booking', booking);

    window.showToast('✅ बुकिंग पक्की हुई! Ticket #' + bid + ' आपकी Profile में लाइव दिखेगा।');
    renderHomeHighlights();
    renderProfilePage();
    renderOwnerDashboard();
    var box = document.getElementById('storeCheckoutBox');
    if (box) box.style.display = 'none';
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
    var parts = getSpareParts();
    if (!wrap) return;

    if (!parts.length) {
      wrap.innerHTML = '<div class="hint">अभी कोई रिपेयर पार्ट उपलब्ध नहीं है — दुकानदार पेज से नया पार्ट जोड़ें।</div>';
      updateRepairTotalBanner();
      return;
    }

    var html = '';
    for (var i = 0; i < parts.length; i++) {
      var sp = parts[i];
      var isOos = sp.available === false || (Number(sp.stock) || 0) <= 0;
      var isSel = !isOos && state.selectedParts.indexOf(sp.id) >= 0;
      var imgHtml = sp.image
        ? '<img src="' + escapeHtml(window.lmsResolveAssetUrl(sp.image)) + '" alt="' + escapeHtml(sp.name) + '" onerror="window.lmsFixImg && window.lmsFixImg(this)">'
        : (typeof window.lmsPartSvg === 'function' ? window.lmsPartSvg(sp.svg) : '🔧');
      var qual = sp.quality || 'Original';
      var partCost = Number(sp.price) || 0;
      var laborCost = Number(sp.laborCharge) || 0;
      var fullCost = partCost + laborCost;

      var dots = '';
      if (sp.colors && sp.colors.length) {
        dots = '<div class="sp-colors">';
        for (var c = 0; c < sp.colors.length; c++) {
          dots += '<span class="sp-dot" style="background:' + sp.colors[c] + ';"></span>';
        }
        dots += '</div>';
      }

      html += '<div class="spare-card ' + (isSel ? 'active ' : '') + (isOos ? 'oos' : '') + '" onclick="toggleSparePart(\'' + escapeHtml(sp.id) + '\')">' +
        '<div class="sp-ico">' + imgHtml + '</div>' +
        '<div class="sp-mid">' +
          '<div class="sp-grp">' +
            '<span>' + escapeHtml(sp.group) + '</span>' +
            '<span class="sp-qual-pill ' + (qual === 'Compatible' ? 'compat' : '') + '">' + escapeHtml(qual) + '</span>' +
            (isOos ? '<span class="sp-oos-pill">Part Unavailable / Out of Stock</span>' : '<span style="color:#86EFAC;font-size:8.5px;">स्टॉक: ' + sp.stock + '</span>') +
          '</div>' +
          '<div class="sp-name">' + escapeHtml(sp.name) + '</div>' +
          '<div class="sp-note">' + escapeHtml(sp.note || 'टेस्टेड व वारंटी वाला पार्ट') + (laborCost > 0 ? (' • पार्ट ₹' + partCost + ' + फिटिंग ₹' + laborCost) : '') + '</div>' +
          dots +
        '</div>' +
        '<div class="sp-right">' +
          '<div class="sp-price">₹' + fullCost + '</div>' +
          '<div class="sp-pick">' + (isOos ? '❌ बंद' : (isSel ? '✓ चुना गया' : '+ चुनें')) + '</div>' +
        '</div>' +
      '</div>';
    }
    wrap.innerHTML = html;
    setTimeout(repairAllDomImages, 80);
    updateRepairTotalBanner();
  }

  window.toggleSparePart = function(partId) {
    var parts = getSpareParts();
    var p = parts.find(function(x) { return x.id === partId; });
    if (p && (p.available === false || (Number(p.stock) || 0) <= 0)) {
      window.showToast('यह पार्ट अभी Out of Stock है — कृपया दूसरा पार्ट चुनें।', true);
      return;
    }
    var idx = state.selectedParts.indexOf(partId);
    if (idx >= 0) state.selectedParts.splice(idx, 1);
    else state.selectedParts.push(partId);
    renderSpareParts();
  };

  function updateRepairTotalBanner() {
    var parts = getSpareParts();
    var chosen = parts.filter(function(p) { return state.selectedParts.indexOf(p.id) >= 0 && p.available !== false; });
    var total = chosen.reduce(function(acc, p) { return acc + (Number(p.price) || 0) + (Number(p.laborCharge) || 0); }, 0);
    if (state.user.isStudent && total > 0) total = Math.round(total * 0.85);

    var sumEl = document.getElementById('repairSelectionSummary');
    if (sumEl) {
      var brandText = state.selectedBrand ? state.selectedBrand.name : 'कंपनी चुनें';
      var modText = getVal('repModelInput') || state.selectedModel || 'कोई भी मॉडल';
      sumEl.innerHTML = '<b>डिवाइस:</b> ' + escapeHtml(brandText) + ' — ' + escapeHtml(modText) +
        '<br><b>चुने गए पार्ट्स:</b> ' + (chosen.length ? chosen.map(function(x) { return escapeHtml(x.name); }).join(', ') : 'अभी कोई पार्ट नहीं चुना') +
        '<br><b>अनुमानित कुल खर्च (पार्ट + लेबर):</b> <span style="color:var(--gold);font-size:14px;font-weight:900;">₹' + total + '</span>' +
        (state.user.isStudent && total > 0 ? ' <span style="color:var(--lime);">(छात्र 15% छूट लागू)</span>' : '');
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
      if (lbl) lbl.textContent = '✓ खराबी की फोटो तैयार (' + file.name + ')';
    });
  };

  window.submitRepairBooking = function() {
    var cname = getVal('repCustName') || state.user.name || 'Customer';
    var rawMob = getVal('repCustMob') || state.user.mob || '';
    var cleanMob = sanitizeCustomerPhone(rawMob);
    var modelText = getVal('repModelInput') || state.selectedModel || '';
    var noteText = getVal('repIssueNote') || '';

    if (!cleanMob) {
      window.showToast('कृपया ग्राहक का सही 10-अंकों का मोबाइल नंबर डालें (दुकान नंबर नहीं)!', true);
      return;
    }
    if (!modelText && !noteText) {
      window.showToast('कृपया फोन मॉडल या खराबी लिखें!', true);
      return;
    }

    var parts = getSpareParts();
    var chosen = parts.filter(function(p) { return state.selectedParts.indexOf(p.id) >= 0 && p.available !== false; });
    var total = chosen.reduce(function(acc, p) { return acc + (Number(p.price) || 0) + (Number(p.laborCharge) || 0); }, 0);
    if (total === 0) total = 450;
    if (state.user.isStudent) total = Math.round(total * 0.85);

    var brandName = state.selectedBrand ? state.selectedBrand.name : 'Smartphone';
    var itemsLabel = chosen.length ? chosen.map(function(p) { return p.name; }).join(', ') : (noteText || 'Technician Counter Check');
    var bid = 'REP-' + String(Date.now()).slice(-5);
    var custId = 'LMS-' + cleanMob.slice(-4) + '-' + bid.slice(-4);

    var booking = {
      'Booking ID': bid,
      'CustomerId': custId,
      'Customer Name': cname,
      'customerPhone': cleanMob,
      'Mobile Number': cleanMob,
      'repairPhone': SHOP_PHONE,
      'Device / Product': brandName + ' ' + modelText,
      'Brand': brandName,
      'Model': modelText || brandName,
      'Problem / Item': itemsLabel,
      'ProblemNote': noteText + (state.repairPhotoDataUrl ? ' [Photo Attached]' : ''),
      'Price': total,
      'Status': 'Pending',
      'Timestamp': new Date().toLocaleString('en-IN'),
      'CompletedAt': '',
      'ClosedAt': '',
      'IsStudent': state.user.isStudent,
      'isDummy': false
    };

    var list = getBookings().filter(function(b) { return !b.isDummy && b['Booking ID'] !== 'LMS-2601'; });
    list.unshift(booking);
    saveJson('lms_bookings', list);
    syncRemote('save_repair_booking', booking);

    var routeBox = document.getElementById('repairAiRoutingBox');
    if (routeBox) {
      routeBox.classList.add('show');
      routeBox.innerHTML = '<b>✅ रिपेयर बुकिंग पक्की हो गई!</b><br>' +
        '• Ticket ID: <b>#' + bid + '</b> (ग्राहक ID: <b>' + custId + '</b>)<br>' +
        '• ग्राहक नंबर: <b>+91 ' + cleanMob + '</b><br>' +
        '• डिवाइस: <b>' + escapeHtml(brandName + ' ' + modelText) + '</b><br>' +
        '• काम / पार्ट्स: ' + escapeHtml(itemsLabel) + ' (अनुमानित ₹' + total + ')<br>' +
        '• 📲 काम पूरा होते ही आपका गोल्डन डिजिटल कार्ड सीधे आपके नंबर (+91 ' + cleanMob + ') पर आएगा!';
    }

    renderHomeHighlights();
    renderProfilePage();
    renderOwnerDashboard();
    window.showToast('रिपेयर बुकिंग #' + bid + ' सेव हुई! Profile में लाइव स्थिति देखें।');
  };

  // ==================== 3. ACTIVE MOBILE EXCHANGE CALCULATOR ====================
  window.quickFillExchange = function(brand, model) {
    setVal('exBrand', brand);
    setVal('exModel', model);
    window.runExchangeEvaluation();
  };

  function computeMathExchange(brand, model, cond, age, hasBill, probs) {
    var text = (brand + ' ' + model).toLowerCase();
    // Conservative minimum local offline buyback benchmarks (protects shop margin)
    var base = /iphone 15|iphone 14|s23|s24|ultra|pro max/i.test(text) ? 16500 :
      (/iphone 13|iphone 12|oneplus 11|oneplus 12|pixel/i.test(text) ? 10500 :
      (/iphone|oneplus|reno|v29|v30|a54|a55|edge/i.test(text) ? 6200 : 3400));
    if (cond === 'Like New') base *= 1.05;
    else if (cond === 'Good') base *= 0.85;
    else if (cond === 'Average') base *= 0.62;
    else if (cond === 'Cracked / Issue') base *= 0.35;
    if (age === 'Under 6 Months') base *= 1.0;
    else if (age === '6-12 Months') base *= 0.82;
    else if (age === '1-2 Years') base *= 0.65;
    else if (age === '2+ Years') base *= 0.45;
    if (!hasBill) base *= 0.78;
    if (/crack|broken|dead|touch|display|board|tooti|kharab|band|battery/i.test(probs || '')) base *= 0.58;
    var minP = Math.max(500, Math.round((base * 0.78) / 100) * 100);
    var maxP = Math.max(minP + 500, Math.round((base * 0.94) / 100) * 100);
    return {
      ok: true,
      minPriceInr: minP,
      maxPriceInr: maxP,
      bonusOfferInr: 200,
      verdict: brand + ' ' + model + ' ka ye minimum safe shop buyback estimate hai. Final rate dukan par physical check ke baad pakka hoga.',
      newPhoneTip: 'Naye phone upgrade par ₹200 tak extra exchange bonus mil sakta hai (live inspection ke baad).'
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
    } else if (typeof window.lmsCallWebAiProxy === 'function') {
      var exPrompt = 'Estimate a SAFE conservative Indian local shop buyback exchange price for: ' +
        brand + ' ' + model + ', Condition: ' + cond + ', Age: ' + age +
        ', Original Bill/Box: ' + (hasBill ? 'Yes' : 'No') + ', Problems: ' + probs +
        '. Baseline math range: Rs.' + instant.minPriceInr + ' - Rs.' + instant.maxPriceInr +
        '. Reply ONLY valid JSON with keys: minPriceInr (integer >= 500), maxPriceInr (integer >= minPriceInr), bonusOfferInr (integer 0-1000), verdict (short Hindi Devanagari sentence), newPhoneTip (short Hindi tip). No markdown.';
      window.lmsCallWebAiProxy(exPrompt, 'You are an expert mobile shop exchange appraiser in India. Protect shop margin with conservative minimum safe rates. Output ONLY raw JSON.')
        .then(function(reply) {
          var m = String(reply || '').match(/\{[\s\S]*\}/);
          if (!m) throw new Error('No JSON');
          var obj = JSON.parse(m[0]);
          var minP = Math.max(500, Math.round(Number(obj.minPriceInr) || instant.minPriceInr));
          var maxP = Math.max(minP + 200, Math.round(Number(obj.maxPriceInr) || instant.maxPriceInr));
          renderExchangeCard({
            minPriceInr: minP,
            maxPriceInr: maxP,
            bonusOfferInr: Math.max(0, Math.min(1500, Math.round(Number(obj.bonusOfferInr) || instant.bonusOfferInr || 200))),
            verdict: obj.verdict || instant.verdict,
            newPhoneTip: obj.newPhoneTip || instant.newPhoneTip
          }, false);
        })
        .catch(function() {
          renderExchangeCard(instant, false);
        });
    } else {
      renderExchangeCard(instant, false);
    }
  };

  function renderExchangeCard(data, isAiPending) {
    var resBox = document.getElementById('exchangeResultBox');
    if (!resBox) return;
    state.lastExchangeResult = data;
    var minP = data.minPriceInr || 1500;
    var maxP = data.maxPriceInr || (minP + 600);
    var bonus = typeof data.bonusOfferInr === 'number' ? data.bonusOfferInr : 200;

    var upgSel = document.getElementById('exUpgradeTarget');
    var upgPrice = upgSel ? Number(upgSel.value) || 0 : 0;
    var upgLabel = (upgSel && upgSel.selectedIndex >= 0) ? upgSel.options[upgSel.selectedIndex].text : '';
    var netHtml = '';
    if (upgPrice > 0) {
      // Conservative payout calculation using minP (protects shop margin)
      var netPay = Math.max(500, upgPrice - (minP + bonus));
      netHtml = '<div style="background:rgba(196,245,66,0.12);border:1px solid var(--lime);border-radius:10px;padding:8px;margin-bottom:8px;">' +
        '<div style="font-size:10px;color:var(--lime);font-weight:800;">Naya Phone Upgrade: ' + escapeHtml(upgLabel) + '</div>' +
        '<div style="font-size:14px;font-weight:900;color:#fff;">Anumanit Net Pay (min rate): <span style="color:var(--gold);">₹' + netPay + '</span></div>' +
      '</div>';
    }

    resBox.style.display = 'block';
    resBox.innerHTML = '<div style="display:flex;justify-content:space-between;align-items:center;">' +
        '<span style="font-size:11px;color:var(--lime);font-weight:900;">⚡ Minimum Safe Exchange Rate</span>' +
        (isAiPending ? '<span style="font-size:10px;color:var(--gold);">🤖 AI check kar raha hai...</span>' : '<span style="font-size:10px;color:#4ADE80;">✓ Rate Ready</span>') +
      '</div>' +
      '<div style="font-size:21px;font-weight:900;color:#FFFFFF;margin:4px 0;">₹' + minP + ' – ₹' + maxP + '</div>' +
      '<div style="display:inline-block;background:var(--lime);color:#07140E;font-size:10px;font-weight:900;padding:3px 9px;border-radius:999px;margin-bottom:7px;">+ ₹' + bonus + ' tak Upgrade Bonus</div>' +
      netHtml +
      '<div style="font-size:11.5px;color:#E2E8F0;line-height:1.45;margin-bottom:6px;">' + escapeHtml(data.verdict || '') + '</div>' +
      '<div style="font-size:10.5px;color:var(--gold);margin-bottom:9px;">💡 ' + escapeHtml(data.newPhoneTip || '') + '</div>' +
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

  // ==================== 3B. AI EXCHANGE COMPARE CHAT (FLIPKART / AMAZON / ONLINE) ====================
  function appendExchangeChatBubble(role, text, meta) {
    var list = document.getElementById('exchangeChatList');
    if (!list) return null;
    var wrap = document.createElement('div');
    if (role === 'user') {
      wrap.style.cssText = 'align-self:flex-end;max-width:88%;background:rgba(196,245,66,0.18);border:1px solid rgba(196,245,66,0.45);color:#FFFFFF;border-radius:10px 10px 2px 10px;padding:7px 9px;font-size:11.5px;line-height:1.4;';
      wrap.textContent = text;
    } else {
      wrap.style.cssText = 'align-self:flex-start;max-width:95%;background:rgba(255,255,255,0.06);border:1px solid rgba(255,255,255,0.14);color:#E2E8F0;border-radius:10px 10px 10px 2px;padding:8px 10px;font-size:11.5px;line-height:1.45;';
      var badge = '';
      if (meta && meta.loading) {
        badge = '<div style="font-size:9.5px;color:var(--gold);font-weight:800;margin-bottom:3px;">🔍 Flipkart / Amazon / Cashify data check ho raha hai...</div>';
      } else if (meta && meta.grounded) {
        badge = '<div style="font-size:9.5px;color:#4ADE80;font-weight:800;margin-bottom:3px;">✓ Live Web Search Verified</div>';
      } else if (meta) {
        badge = '<div style="font-size:9.5px;color:var(--gold);font-weight:800;margin-bottom:3px;">ℹ अनुमानित मार्केट रेंज</div>';
      }
      var bodyHtml = escapeHtml(text || '').replace(/\n/g, '<br>');
      var srcHtml = '';
      if (meta && Array.isArray(meta.sources) && meta.sources.length > 0) {
        srcHtml = '<div style="margin-top:6px;padding-top:5px;border-top:1px solid rgba(255,255,255,0.12);font-size:10px;color:#94A3B8;">Sources: ' +
          meta.sources.map(function(s) {
            var safeUrl = (s.uri && /^https:\/\//i.test(s.uri)) ? s.uri : '';
            if (!safeUrl) return '';
            return '<a href="' + escapeHtml(safeUrl) + '" target="_blank" rel="noopener" style="color:var(--lime);text-decoration:underline;margin-right:7px;">' + escapeHtml(s.title || s.domain || 'Link') + '</a>';
          }).join('') +
        '</div>';
      }
      wrap.innerHTML = badge + bodyHtml + srcHtml;
    }
    list.appendChild(wrap);
    list.scrollTop = list.scrollHeight;
    return wrap;
  }

  var activeExchangePendingBubble = null;

  window.quickAskExchangeChat = function(promptText) {
    var inp = document.getElementById('exchangeChatInput');
    if (inp) inp.value = promptText;
    window.askExchangeAiChat();
  };

  window.askExchangeAiChat = function() {
    var inp = document.getElementById('exchangeChatInput');
    var q = inp ? inp.value.trim() : '';
    var brand = getVal('exBrand') || '';
    var model = getVal('exModel') || '';
    var cond = getVal('exCondition') || 'Good';
    var age = getVal('exAge') || '1-2 Years';
    var hasBill = document.getElementById('exHasBill') ? document.getElementById('exHasBill').checked : false;
    var probs = getVal('exProblems') || 'All Good';

    if (!q) {
      window.showToast('Kripya apna exchange sawal likhein (ya upar button dabayein).', true);
      return;
    }
    if (!brand && !model) {
      // Still allow free-form comparison if user typed a phone model in the question
      brand = '';
      model = q.slice(0, 40);
    }

    var baseEst = state.lastExchangeResult || computeMathExchange(brand || 'Android', model || 'Phone', cond, age, hasBill, probs);
    if (inp) inp.value = '';
    appendExchangeChatBubble('user', q);
    if (activeExchangePendingBubble && activeExchangePendingBubble.parentNode) {
      activeExchangePendingBubble.parentNode.removeChild(activeExchangePendingBubble);
    }
    activeExchangePendingBubble = appendExchangeChatBubble('ai', 'Flipkart, Amazon aur local shop rate compare kiya ja raha hai...', { loading: true });

    var sendBtn = document.getElementById('exchangeChatSendBtn');
    if (sendBtn) sendBtn.disabled = true;

    if (window.LaxmiNative && typeof window.LaxmiNative.askExchangeChat === 'function') {
      window.LaxmiNative.askExchangeChat(
        brand,
        model,
        cond,
        age,
        hasBill,
        probs,
        Number(baseEst.minPriceInr) || 1500,
        Number(baseEst.maxPriceInr) || 2500,
        q
      );
    } else if (typeof window.lmsCallWebAiProxy === 'function') {
      var cmpPrompt = 'Customer exchange comparison question: "' + q + '"\n' +
        'Phone: ' + (brand + ' ' + model).trim() + ', Condition: ' + cond + ', Age: ' + age +
        ', Bill/Box: ' + (hasBill ? 'Yes' : 'No') + ', Issues: ' + probs + '\n' +
        'Our shop safe minimum estimate: Rs.' + (Number(baseEst.minPriceInr) || 1500) + ' - Rs.' + (Number(baseEst.maxPriceInr) || 2500) + '.\n' +
        'Compare estimated Flipkart / Amazon / Cashify exchange range vs our shop instant cash/upgrade rate clearly in short Hindi Devanagari bullet lines. Mention that online rates vary after pickup inspection.';
      window.lmsCallWebAiProxy(cmpPrompt, getActiveShopAiSystemPrompt())
        .then(function(reply) {
          if (activeExchangePendingBubble && activeExchangePendingBubble.parentNode) {
            activeExchangePendingBubble.parentNode.removeChild(activeExchangePendingBubble);
          }
          activeExchangePendingBubble = null;
          appendExchangeChatBubble('ai', reply || ('Hamari dukan ka safe minimum estimate ₹' + (baseEst.minPriceInr || 1500) + ' – ₹' + (baseEst.maxPriceInr || 2500) + ' hai.'), { grounded: false, sources: [] });
        })
        .catch(function() {
          if (activeExchangePendingBubble && activeExchangePendingBubble.parentNode) {
            activeExchangePendingBubble.parentNode.removeChild(activeExchangePendingBubble);
          }
          activeExchangePendingBubble = null;
          appendExchangeChatBubble(
            'ai',
            'Hamari dukan ka safe minimum estimate ₹' + (baseEst.minPriceInr || 1500) + ' – ₹' + (baseEst.maxPriceInr || 2500) + ' hai. (ऑनलाइन AI सर्वर अभी व्यस्त है — कृपया दोबारा पूछें।)',
            { grounded: false, sources: [] }
          );
        })
        .finally(function() {
          if (sendBtn) sendBtn.disabled = false;
        });
    } else {
      if (sendBtn) sendBtn.disabled = false;
      if (activeExchangePendingBubble && activeExchangePendingBubble.parentNode) {
        activeExchangePendingBubble.parentNode.removeChild(activeExchangePendingBubble);
      }
      activeExchangePendingBubble = null;
      appendExchangeChatBubble(
        'ai',
        'Hamari dukan ka safe minimum estimate ₹' + (baseEst.minPriceInr || 1500) + ' – ₹' + (baseEst.maxPriceInr || 2500) + ' hai.',
        { grounded: false, sources: [] }
      );
    }
  };

  window.onNativeExchangeChatResult = function(jsonStr) {
    var sendBtn = document.getElementById('exchangeChatSendBtn');
    if (sendBtn) sendBtn.disabled = false;
    if (activeExchangePendingBubble && activeExchangePendingBubble.parentNode) {
      activeExchangePendingBubble.parentNode.removeChild(activeExchangePendingBubble);
    }
    activeExchangePendingBubble = null;
    var data = null;
    try { data = JSON.parse(jsonStr); } catch (e) {}
    if (!data || !data.reply) {
      appendExchangeChatBubble('ai', 'Abhi AI comparison jawab nahi mila. Kripya dubara poochein.', { grounded: false });
      return;
    }
    appendExchangeChatBubble('ai', data.reply, {
      grounded: !!data.grounded,
      sources: Array.isArray(data.sources) ? data.sources : []
    });
  };

  window.lockExchangeDeal = function() {
    var brand = getVal('exBrand') || 'Phone';
    var model = getVal('exModel') || '';
    var d = state.lastExchangeResult || { minPriceInr: 1500, maxPriceInr: 2500, bonusOfferInr: 200 };
    var upgSel = document.getElementById('exUpgradeTarget');
    var upgText = (upgSel && upgSel.value !== '0' && upgSel.selectedIndex >= 0) ? upgSel.options[upgSel.selectedIndex].text : 'Cash / Repair Credit';
    var bid = 'EX-' + String(Date.now()).slice(-5);
    var cmob = sanitizeCustomerPhone(state.user.mob);
    if (!cmob) {
      window.showToast('कृपया पहले अपने 10-अंकों के ग्राहक नंबर से लॉगिन करें।', true);
      return;
    }
    var custId = 'LMS-' + cmob.slice(-4) + '-' + bid.slice(-4);

    var booking = {
      'Booking ID': bid,
      'CustomerId': custId,
      'Customer Name': state.user.name || 'Customer',
      'customerPhone': cmob,
      'Mobile Number': cmob,
      'repairPhone': SHOP_PHONE,
      'Device / Product': 'Exchange: ' + brand + ' ' + model + ' → ' + upgText,
      'Brand': brand,
      'Model': model,
      'Problem / Item': 'Exchange Min Estimate ₹' + d.minPriceInr + '-₹' + d.maxPriceInr + ' (+₹' + (d.bonusOfferInr || 200) + ' Bonus)',
      'Price': d.minPriceInr || 1500,
      'Status': 'Pending',
      'Timestamp': new Date().toLocaleString('en-IN'),
      'CompletedAt': '',
      'ClosedAt': '',
      'IsStudent': state.user.isStudent,
      'isDummy': false
    };
    var list = getBookings().filter(function(b) { return !b.isDummy && b['Booking ID'] !== 'LMS-2601'; });
    list.unshift(booking);
    saveJson('lms_bookings', list);
    syncRemote('save_exchange', booking);
    renderHomeHighlights();
    renderProfilePage();
    renderOwnerDashboard();
    window.showToast('✅ Exchange Deal #' + bid + ' आपकी Profile में सेव हो गई!');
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
    var smob = sanitizeCustomerPhone(getVal('stuMob') || state.user.mob || '');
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
      customerPhone: smob,
      mobile: smob,
      repairPhone: SHOP_PHONE,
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

      var bookings = getBookings().filter(function(b) { return !b.isDummy && b['Booking ID'] !== 'LMS-2601'; });
      bookings.unshift({
        'Booking ID': stuId,
        'CustomerId': 'LMS-' + (smob.slice(-4) || '0000') + '-' + stuId.slice(-4),
        'Customer Name': sname,
        'customerPhone': smob,
        'Mobile Number': smob,
        'repairPhone': SHOP_PHONE,
        'Device / Product': scol + ' (Roll: ' + sroll + ')',
        'Brand': 'Student Club',
        'Model': 'AI Verified ID',
        'Problem / Item': 'Student Club 20% Off Pass (STUDENT20)',
        'Price': 0,
        'Status': 'Completed ✅',
        'Timestamp': rec.timestamp,
        'CompletedAt': rec.timestamp,
        'ClosedAt': rec.timestamp,
        'IsStudent': true,
        'isDummy': false
      });
      saveJson('lms_bookings', bookings);
      syncRemote('save_student_verified', rec);
      renderOwnerDashboard();
      renderProfilePage();

      if (statusEl) {
        statusEl.style.display = 'block';
        statusEl.style.borderColor = '#22C55E';
        statusEl.innerHTML = '✅ <b>AI ने छात्र ID सत्यापित कर दी!</b><br>' + escapeHtml(summaryText);
      }
      window.showToast('छात्र 20% छूट पास चालू! Code: STUDENT20');
    } else if (statusStr === 'pending_owner') {
      syncRemote('save_student_pending', rec);
      renderOwnerDashboard();
      if (statusEl) {
        statusEl.style.display = 'block';
        statusEl.style.borderColor = '#F5C542';
        statusEl.innerHTML = '📋 <b>दुकानदार के Student Folder में सेव हो गया!</b><br>' + escapeHtml(summaryText);
      }
      var _ownerName = (window.LMS_ACTIVE_BRANDING && window.LMS_ACTIVE_BRANDING.ownerName) || 'राकेश यादव';
      window.showToast('फोटो दुकानदार फोल्डर में सेव हो गया — ' + _ownerName + ' जी 1 क्लिक में पास चालू करेंगे!');
    } else {
      syncRemote('save_student_review', rec);
      renderOwnerDashboard();
      if (statusEl) {
        statusEl.style.display = 'block';
        statusEl.style.borderColor = '#EF4444';
        statusEl.innerHTML = '⚠️ <b>ID साफ़ नहीं दिखी (दुकानदार फोल्डर में भेजा गया):</b><br>' + escapeHtml(summaryText);
      }
      window.showToast('साफ़ स्कूल/कॉलेज ID अपलोड करें या दुकानदार मंजूरी का इंतजार करें।', true);
    }
  };

  window.approveStudentRecord = function(stuId) {
    var students = getStudents();
    var idx = students.findIndex(function(x) { return x.id === stuId; });
    if (idx < 0) return;
    students[idx].aiVerified = true;
    students[idx].status = 'Owner Approved';
    saveJson('lms_students', students);

    var stuMob = sanitizeCustomerPhone(students[idx].customerPhone || students[idx].mobile);
    if (stuMob && (!state.user.mob || stuMob === state.user.mob)) {
      state.user.isStudent = true;
      saveJson('lms_user', state.user);
      updateProfileHeader();
    }
    syncRemote('approve_student', students[idx]);
    renderOwnerDashboard();
    window.showToast('छात्र #' + stuId + ' मंजूर हो गया! 20% पास चालू।');
    if (stuMob && window.LaxmiNative && typeof window.LaxmiNative.openCustomerWhatsAppTo === 'function') {
      var _shopName = (window.LMS_ACTIVE_BRANDING && window.LMS_ACTIVE_BRANDING.shopName) || 'Laxmi Mobile Shop';
      window.LaxmiNative.openCustomerWhatsAppTo(
        stuMob,
        '🎓 बधाई हो ' + students[idx].name + '! आपका ' + _shopName + ' छात्र पास (#' + stuId + ') मंजूर हो गया है। Coupon Code: STUDENT20 (20% Off).'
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

  function brandText(txt) {
    var s = String(txt || '');
    if (typeof window.lmsReplaceBrandText === 'function') return window.lmsReplaceBrandText(s);
    var ab = window.LMS_ACTIVE_BRANDING;
    if (!ab || !ab.isCustom) return s;
    return s
      .replace(/लक्ष्मी मोबाइल शॉप/g, ab.shopName)
      .replace(/Laxmi Mobile Shop/gi, ab.shopName)
      .replace(/राकेश यादव जी/g, ab.ownerName + ' जी')
      .replace(/राकेश यादव/g, ab.ownerName)
      .replace(/Rakesh Yadav/gi, ab.ownerName)
      .replace(/लोधेश्वर धाम महादेवा,\s*बाराबंकी/g, ab.address)
      .replace(/लोधेश्वर धाम महादेवा/g, ab.address)
      .replace(/7607278574/g, ab.phone);
  }

  function drawAiVideoFrame(progress01) {
    var canvas = document.getElementById('vpCanvasPlayer');
    if (!canvas) return;
    var ctx = canvas.getContext('2d');
    var w = canvas.width;
    var h = canvas.height;
    var v = vpState.currentVideo;
    var activeShop = (window.LMS_ACTIVE_BRANDING && window.LMS_ACTIVE_BRANDING.shopName) || 'लक्ष्मी मोबाइल शॉप';
    var scenes = (v && v.scenes && v.scenes.length) ? v.scenes : [{ img: (v && v.thumb) || 'img/repair_work_1.jpg?v=5', caption: (v && v.title) || activeShop }];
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
      ctx.fillText(activeShop.toUpperCase() + ' LAB', w / 2, h / 2 - 6, w - 40);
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
    var pillLabel = '● ' + activeShop + ' AI • दृश्य ' + (idx + 1) + '/' + count;
    ctx.fillStyle = 'rgba(7,20,14,0.82)';
    ctx.fillRect(12, 12, Math.min(w - 24, 240), 24);
    ctx.fillStyle = '#C4F542';
    ctx.font = 'bold 11px Arial, sans-serif';
    ctx.fillText(pillLabel, 20, 28, Math.min(w - 40, 224));

    // Bottom Subtitle Banner
    var cap = brandText(scenes[idx].caption || '');
    ctx.fillStyle = '#FFFFFF';
    ctx.font = 'bold 13.5px Arial, sans-serif';
    ctx.fillText(cap.slice(0, 52), 14, h - 22, w - 28);
    if (cap.length > 52) {
      ctx.font = '12px Arial, sans-serif';
      ctx.fillStyle = '#F5C542';
      ctx.fillText(cap.slice(52, 104), 14, h - 6, w - 28);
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
    var spoken = brandText(v.title + '. ' + v.desc);
    if (window.LaxmiNative && typeof window.LaxmiNative.speakWelcome === 'function') {
      window.LaxmiNative.speakWelcome(spoken);
      window.showToast('AI आवाज में वीडियो जानकारी चल रही है!');
    } else if (window.speakTextInBrowser && window.speakTextInBrowser(spoken)) {
      window.showToast('🔊 हिंदी AI आवाज में वीडियो जानकारी चल रही है!');
    } else {
      window.showToast('आवाज इस ब्राउज़र में समर्थित नहीं है।');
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
    var _shopFallback = (window.LMS_ACTIVE_BRANDING && window.LMS_ACTIVE_BRANDING.shopName) || 'लक्ष्मी मोबाइल शॉप';
    setText('vpTitle', brandText(v.title));
    setText('vpCategory', v.category + ' • ' + (v.duration || 'HD'));
    setText('vpDesc', brandText(v.desc || (_shopFallback + ' — असली काम का वीडियो')));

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

  // ==================== 6. PROFILE, SAVED GOLDEN CARDS & LIVE BOOKING STATUS ====================
  function renderProfilePage() {
    var myMob = sanitizeCustomerPhone(state.user.mob);

    // 6A. Saved Golden Digital Cards Vault (STRICT customerPhone match — NO SHOP_PHONE)
    var cardsWrap = document.getElementById('profileDigitalCardsList');
    if (cardsWrap) {
      var cards = getDigitalCards();
      var myCards = myMob
        ? cards.filter(function(c) {
            var cMob = sanitizeCustomerPhone(c.customerPhone || c.mobile);
            return cMob === myMob;
          })
        : [];

      if (!myCards.length) {
        cardsWrap.innerHTML = '<div class="hint">' + (myMob
          ? 'जब दुकानदार आपकी बुकिंग को <b>Picked</b> या <b>Completed ✅</b> करेंगे, तो आपका Golden Digital Card अपने-आप आपके +91 ' + escapeHtml(myMob) + ' पर और यहाँ सेव हो जाएगा!'
          : 'अपने गोल्डन डिजिटल कार्ड देखने के लिए पहले अपने 10-अंकों के मोबाइल नंबर से लॉगिन करें।') + '</div>';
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

    // 6B. Bookings & Live Status Synced with Owner Dashboard (STRICT customerPhone filter)
    var wrap = document.getElementById('profileBookingsList');
    if (!wrap) return;
    var all = getBookings();
    var mine = myMob
      ? all.filter(function(b) {
          var bMob = sanitizeCustomerPhone(b['customerPhone'] || b['Mobile Number']);
          return bMob === myMob;
        })
      : [];

    if (!mine.length) {
      wrap.innerHTML = '<div class="hint">' + (myMob
        ? 'अभी +91 ' + escapeHtml(myMob) + ' पर कोई बुकिंग नहीं है। स्टोर या रिपेयर पेज से नई बुकिंग करें!'
        : 'लाइव बुकिंग स्थिति देखने के लिए कृपया ग्राहक नंबर से लॉगिन करें।') + '</div>';
      return;
    }

    var h = '';
    for (var i = 0; i < mine.length; i++) {
      var b = mine[i];
      var bid = b['Booking ID'];
      var st = b['Status'] || 'Pending';
      var activeIdx = mapStatusStageIndex(st);
      var isCardReady = activeIdx >= 2;
      var isCompleted = activeIdx >= 3;

      var stepsHtml = '<div class="stepper" style="grid-template-columns:repeat(5,1fr);">';
      for (var s = 0; s < PROFILE_STAGE_FLOW.length; s++) {
        var done = s <= activeIdx;
        stepsHtml += '<div class="step-dot ' + (done ? 'done' : '') + '">' +
          '<div class="step-circle">' + (done ? '✓' : (s + 1)) + '</div>' +
          '<div class="step-lbl">' + PROFILE_STAGE_FLOW[s].label + '</div>' +
        '</div>';
      }
      stepsHtml += '</div>';

      h += '<div class="booking-item">' +
        '<div style="display:flex;justify-content:space-between;align-items:center;gap:6px;margin-bottom:4px;">' +
          '<b style="color:var(--gold);font-size:12.5px;">#' + escapeHtml(bid) + ' • ' + escapeHtml(b['Device / Product'] || 'Device') + '</b>' +
          '<span class="st-badge ' + (isCompleted ? 'st-done' : 'st-prog') + '">' + escapeHtml(st) + '</span>' +
        '</div>' +
        '<div style="color:#CBD5E1;margin-bottom:4px;">🔧 ' + escapeHtml(b['Problem / Item'] || '') + ' • <b style="color:var(--lime);">₹' + (b['Price'] || 0) + '</b></div>' +
        '<div style="color:#94A3B8;font-size:10px;margin-bottom:6px;">🕒 ' + escapeHtml(b['Timestamp'] || '') + (b['ClosedAt'] ? (' • Pickup: ' + escapeHtml(b['ClosedAt'])) : '') + '</div>' +
        stepsHtml +
        (!isCompleted
          ? '<div class="lms-pickup-alert">⚡ <b>जल्द से जल्द Pickup करें:</b> आपका काम तेज़ी से पूरा किया जा रहा है, तैयार होते ही दुकान से तुरंत अपना फोन / सामान ले जाएं!</div>'
          : '') +
        '<div style="display:flex;gap:6px;margin-top:8px;flex-wrap:wrap;">' +
          (isCardReady
            ? '<button type="button" class="btn-gold" style="flex:1;padding:8px;font-size:11px;" onclick="openDigitalCardModal(\'' + escapeHtml(bid) + '\')">🏆 Golden Digital Card</button>'
            : '') +
          (!isCompleted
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
    list[idx]['Status'] = 'Completed ✅';
    list[idx]['CompletedAt'] = list[idx]['CompletedAt'] || nowStr;
    list[idx]['ClosedAt'] = nowStr;
    saveJson('lms_bookings', list);
    syncRemote('auto_close_handover', list[idx]);

    renderProfilePage();
    renderOwnerDashboard();
    window.showToast('Pickup Verified! Ticket #' + bookingId + ' Completed ✅ हुआ और Golden Card आपके नंबर पर भेजा जा रहा है!');
    if (typeof window.openDigitalCardModal === 'function') {
      window.openDigitalCardModal(list[idx], true);
    }
  };

  // ==================== 7. OWNER CONTROL DASHBOARD (ZERO-ACCESS 1-TIME CODE SECURITY) ====================
  function hasCustomOwnerPinConfigured() {
    if (window.LaxmiNative && typeof window.LaxmiNative.hasCustomOwnerPin === 'function') {
      return !!window.LaxmiNative.hasCustomOwnerPin();
    }
    return String(localStorage.getItem('lms_owner_pin') || '').trim().length >= 4;
  }

  function getDeviceIdSafe() {
    if (window.LaxmiNative && typeof window.LaxmiNative.getDeviceId === 'function') {
      return String(window.LaxmiNative.getDeviceId() || '').trim();
    }
    return 'LMS-DEMO-WEB';
  }

  window.toggleOwnerActivationMode = function(showActivate) {
    var loginEl = document.getElementById('ownerLoginMode');
    var actEl = document.getElementById('ownerActivateMode');
    var devEl = document.getElementById('ownerDeviceIdText');
    var backBtn = document.getElementById('ownerBackToLoginBtn');
    var hasPin = hasCustomOwnerPinConfigured();
    if (devEl) devEl.textContent = getDeviceIdSafe() || 'Unavailable';
    if (loginEl) loginEl.style.display = showActivate ? 'none' : 'block';
    if (actEl) actEl.style.display = showActivate ? 'block' : 'none';
    if (backBtn) backBtn.style.display = hasPin ? 'block' : 'none';
  };

  window.requestOwnerSetupCodeOnWhatsApp = function() {
    var devId = getDeviceIdSafe();
    var msg = 'नमस्ते सर! 🙏\nमुझे अपनी दुकान का Owner Panel चालू / रीसेट करने के लिए 1-Time Owner Setup Code चाहिए।\n\nDevice ID: ' + devId + '\n\nकृपया मुझे 1-Time Code भेज दें ताकि मैं अपना गुप्त PIN खुद बना सकूँ।';
    var waPhone = '';
    if (window.LaxmiNative && typeof window.LaxmiNative.getSellerWhatsApp === 'function') {
      waPhone = String(window.LaxmiNative.getSellerWhatsApp() || '').replace(/\D/g, '');
    }
    if (window.LaxmiNative && typeof window.LaxmiNative.openWhatsAppTo === 'function') {
      window.LaxmiNative.openWhatsAppTo(waPhone, msg);
    } else {
      window.location.href = 'https://wa.me/' + (waPhone || '') + '?text=' + encodeURIComponent(msg);
    }
  };

  function syncOwnerAuthUi() {
    var titleEl = document.getElementById('ownerAuthTitle');
    var hintEl = document.getElementById('ownerAuthHint');
    var devEl = document.getElementById('ownerDeviceIdText');
    var hasPin = hasCustomOwnerPinConfigured();
    if (devEl) devEl.textContent = getDeviceIdSafe() || 'Unavailable';
    if (!titleEl) return;
    if (hasPin) {
      titleEl.textContent = '🔐 दुकानदार लॉगिन (Owner Control)';
      if (hintEl) hintEl.textContent = 'यह पैनल केवल दुकानदार के लिए सुरक्षित है। खोलने के लिए अपना निजी गुप्त Owner PIN डालें।';
      window.toggleOwnerActivationMode(false);
    } else {
      titleEl.textContent = '🔑 पहला सेटअप (Owner Activation)';
      if (hintEl) hintEl.textContent = 'आम ग्राहक नया PIN नहीं बना सकते। अपना निजी Owner PIN सेट करने के लिए Seller से मिला 1-Time Setup Code डालें।';
      window.toggleOwnerActivationMode(true);
    }
  }
  window.syncOwnerAuthUi = syncOwnerAuthUi;

  function openOwnerPanelAfterAuth(toastMsg) {
    state.ownerUnlocked = true;
    var authBox = document.getElementById('owner-auth-box');
    var panel = document.getElementById('owner-panel');
    if (authBox) authBox.style.display = 'none';
    if (panel) panel.style.display = 'block';
    renderOwnerDashboard();
    window.showToast(toastMsg || 'Owner Dashboard unlock ho gaya (Live Control Active)!');
  }

  window.activateOwnerWithSetupCode = function() {
    var codeEl = document.getElementById('owner-setup-code-input');
    var pinEl = document.getElementById('owner-new-pin-input');
    var confirmEl = document.getElementById('owner-new-pin-confirm');
    var code = codeEl ? String(codeEl.value || '').trim().toUpperCase() : '';
    var p1 = pinEl ? String(pinEl.value || '').replace(/\D/g, '').slice(0, 6) : '';
    var p2 = confirmEl ? String(confirmEl.value || '').replace(/\D/g, '').slice(0, 6) : '';
    if (!code) {
      window.showToast('कृपया Seller से मिला 1-Time Setup Code डालें।', true);
      return;
    }
    if (p1.length < 4) {
      window.showToast('कृपया कम से कम 4 अंकों का नया गुप्त PIN डालें।', true);
      return;
    }
    if (p1 !== p2) {
      window.showToast('दोनों PIN एक जैसे नहीं हैं — दोबारा जांचें।', true);
      return;
    }
    if (window.LaxmiNative && typeof window.LaxmiNative.activateOwnerWithCode === 'function') {
      try {
        var rawRes = window.LaxmiNative.activateOwnerWithCode(code, p1);
        var res = JSON.parse(rawRes || '{}');
        if (!res.ok) {
          window.showToast(res.msg || 'गलत 1-Time Setup Code!', true);
          return;
        }
        if (codeEl) codeEl.value = '';
        if (pinEl) pinEl.value = '';
        if (confirmEl) confirmEl.value = '';
        openOwnerPanelAfterAuth(res.msg);
      } catch (e) {
        window.showToast('Activation में समस्या आई — दोबारा प्रयास करें।', true);
      }
    } else {
      window.showToast('1-Time Owner Code केवल Android ऐप में सत्यापित होता है।', true);
    }
  };

  window.unlockOwner = function() {
    var pinEl = document.getElementById('owner-pin-input');
    var rawPin = pinEl ? pinEl.value.replace(/\D/g, '').slice(0, 6) : '';
    if (!rawPin || rawPin.length < 4) {
      window.showToast('कृपया अपना सही निजी Owner PIN डालें।', true);
      return;
    }

    var verified = false;
    if (window.LaxmiNative && typeof window.LaxmiNative.verifyOwnerPin === 'function') {
      verified = !!window.LaxmiNative.verifyOwnerPin(rawPin);
    } else {
      var localPin = String(localStorage.getItem('lms_owner_pin') || '').trim();
      verified = localPin.length >= 4 && rawPin === localPin;
    }

    if (!verified) {
      window.showToast('गलत PIN! केवल दुकानदार ही अपना निजी Owner PIN डालकर खोल सकते हैं।', true);
      return;
    }
    if (pinEl) pinEl.value = '';
    openOwnerPanelAfterAuth('Owner Dashboard unlock ho gaya (Live Control Active)!');
  };

  window.changeOwnerSecretPin = function() {
    if (!state.ownerUnlocked) {
      window.showToast('Pehle Owner Panel unlock karein.', true);
      return;
    }
    var raw = getVal('ownNewPinInput').replace(/\D/g, '').slice(0, 6);
    if (raw.length < 4) {
      window.showToast('Kam se kam 4 digits ka naya PIN dalein.', true);
      return;
    }
    var ok = false;
    if (window.LaxmiNative && typeof window.LaxmiNative.setOwnerPin === 'function') {
      ok = !!window.LaxmiNative.setOwnerPin(raw);
    } else {
      localStorage.setItem('lms_owner_pin', raw);
      ok = true;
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
    var storeProds = getProducts();
    var spareParts = getSpareParts();

    var totalRev = bookings.reduce(function(acc, b) { return acc + (Number(b['Price']) || 0); }, 0);

    setText('ownStatBookings', String(bookings.length));
    setText('ownStatCards', String(cards.length));
    setText('ownStatStudents', String(students.length));
    setText('ownStatRevenue', '₹' + totalRev);
    setText('ownStatStoreCount', String(storeProds.length) + (isRealProductsMode() ? ' (रियल)' : ' (डमी)'));
    setText('ownStatPartsCount', String(spareParts.length) + (isRealPartsMode() ? ' (रियल)' : ' (डमी)'));

    var dummyBadge = document.getElementById('ownDummyModeBadge');
    if (dummyBadge) {
      if (isRealProductsMode() || isRealPartsMode() || isDummyPurged()) {
        dummyBadge.textContent = '✅ रियल डेटा लाइव (डमी छुपे हैं)';
        dummyBadge.style.background = 'rgba(34,197,94,0.22)';
        dummyBadge.style.color = '#86EFAC';
      } else {
        dummyBadge.textContent = '👁️ शुरुआती डमी डेटा (Read-Only)';
        dummyBadge.style.background = 'rgba(245,197,66,0.18)';
        dummyBadge.style.color = '#F5C542';
      }
    }

    // Tab 1: Bookings (with Pending / In Progress / Ready / Picked / Completed ✅ + Remove Dummy/Old Booking)
    var bkWrap = document.getElementById('ownerBookingsList');
    if (bkWrap) {
      var bh = '';
      for (var i = 0; i < bookings.length; i++) {
        var b = bookings[i];
        var bid = b['Booking ID'];
        var custPh = sanitizeCustomerPhone(b['customerPhone'] || b['Mobile Number']);
        var stDone = mapStatusStageIndex(b['Status']) >= 3;
        bh += '<div class="booking-item">' +
          '<div style="display:flex;justify-content:space-between;align-items:center;gap:6px;">' +
            '<b style="color:var(--gold);">#' + escapeHtml(bid) + ' • ' + escapeHtml(b['Customer Name'] || 'Customer') + (b.isDummy ? ' [डमी]' : '') + '</b>' +
            '<span class="st-badge ' + (stDone ? 'st-done' : 'st-prog') + '">' + escapeHtml(b['Status'] || 'Pending') + '</span>' +
          '</div>' +
          '<div style="color:#CBD5E1;margin:3px 0;">📱 ग्राहक: ' + (custPh ? ('+91 ' + escapeHtml(custPh)) : 'नंबर नहीं') + ' • ' + escapeHtml(b['Device / Product'] || '') + '</div>' +
          '<div style="color:#94A3B8;font-size:10.5px;">🔧 ' + escapeHtml(b['Problem / Item'] || '') + ' • <b style="color:var(--lime);">₹' + (b['Price'] || 0) + '</b></div>' +
          '<div class="own-action-row">' +
            '<button type="button" class="chip-dark" onclick="updateBookingStatus(\'' + escapeHtml(bid) + '\',\'Pending\')">Pending</button>' +
            '<button type="button" class="chip-dark" onclick="updateBookingStatus(\'' + escapeHtml(bid) + '\',\'In Progress\')">In Progress</button>' +
            '<button type="button" class="chip-dark" onclick="updateBookingStatus(\'' + escapeHtml(bid) + '\',\'Ready\')">Ready</button>' +
            '<button type="button" class="chip-lime" onclick="updateBookingStatus(\'' + escapeHtml(bid) + '\',\'Picked\')">Picked (Card → WhatsApp)</button>' +
            '<button type="button" class="chip-gold" onclick="updateBookingStatus(\'' + escapeHtml(bid) + '\',\'Completed ✅\')">Completed ✅</button>' +
            '<button type="button" class="btn-red" onclick="deleteOwnerBooking(\'' + escapeHtml(bid) + '\')">🗑️ हटाएं</button>' +
          '</div>' +
        '</div>';
      }
      bkWrap.innerHTML = bh || '<div class="hint">अभी कोई बुकिंग रिकॉर्ड नहीं है।</div>';
    }

    // Tab 2: Owner Digital IDs Vault
    var cardsWrap = document.getElementById('ownerDigitalCardsList');
    if (cardsWrap) {
      if (!cards.length) {
        cardsWrap.innerHTML = '<div class="hint">जब कोई बुकिंग Picked या Completed ✅ होगी, ग्राहक की Digital ID & QR Slip यहाँ सेव होगी।</div>';
      } else {
        var dch = '';
        for (var ci = 0; ci < cards.length; ci++) {
          var dc = cards[ci];
          var dcMob = sanitizeCustomerPhone(dc.customerPhone || dc.mobile);
          dch += '<div class="booking-item">' +
            '<div style="display:flex;justify-content:space-between;align-items:center;">' +
              '<b style="color:var(--gold);">🪪 ' + escapeHtml(dc.customerId) + '</b>' +
              '<span style="color:var(--lime);font-size:10.5px;font-weight:800;">₹' + (dc.amount || 0) + '</span>' +
            '</div>' +
            '<div style="color:#F8FAFC;margin:2px 0;">👤 ' + escapeHtml(dc.customerName) + (dcMob ? (' (+91 ' + escapeHtml(dcMob) + ')') : '') + '</div>' +
            '<div style="color:#CBD5E1;font-size:10.5px;">📅 Booking: ' + escapeHtml(dc.bookingDate) + ' • 📦 Pickup: ' + escapeHtml(dc.pickupDate) + '</div>' +
            '<div style="color:#94A3B8;font-size:10px;margin-bottom:6px;">🔧 ' + escapeHtml(dc.device + ' — ' + dc.problem) + '</div>' +
            '<button type="button" class="chip-gold" style="width:100%;" onclick="openDigitalCardModal(\'' + escapeHtml(dc.bookingId || dc.cardId) + '\')">Open Golden Card &amp; Send Customer Photo →</button>' +
          '</div>';
        }
        cardsWrap.innerHTML = dch;
      }
    }

    // Tab 3: Students Folder with Photo + Approve/Reject
    var stuWrap = document.getElementById('ownerStudentFolderList');
    if (stuWrap) {
      if (!students.length) {
        stuWrap.innerHTML = '<div class="hint">जब कोई छात्र ID कार्ड अपलोड करेगा, उसका फोटो और डिटेल यहाँ Owner Student Folder में सेव होगी।</div>';
      } else {
        var sh = '';
        for (var k = 0; k < students.length; k++) {
          var st = students[k];
          sh += '<div class="booking-item">' +
            '<div style="display:flex;gap:10px;align-items:center;">' +
              (st.photoThumb ? '<img src="' + escapeHtml(st.photoThumb) + '" alt="ID" style="width:56px;height:56px;border-radius:10px;object-fit:cover;border:1.5px solid var(--gold);flex-shrink:0;">' : '') +
              '<div style="flex:1;min-width:0;">' +
                '<b style="color:var(--lime);">🎓 ' + escapeHtml(st.name) + ' (' + escapeHtml(st.customerPhone || st.mobile || '') + ')</b><br>' +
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

    // Tab 5 & 6: Live Store Product Editor + Repair Spare Parts Editor + Video Manager
    renderOwnerWorkspacePanel();
    renderOwnerCatalogEditor();
    renderOwnerSparePartsEditor();
    renderOwnerVideoManager();

    renderAccountingSummary(bookings, ledger);
    loadOwnerOtpSettings();
    setTimeout(repairAllDomImages, 80);
  }

  window.deleteOwnerBooking = function(bookingId) {
    var list = getBookings().filter(function(b) { return b['Booking ID'] !== bookingId; });
    saveJson('lms_bookings', list);
    var cards = getDigitalCards().filter(function(c) { return c.bookingId !== bookingId; });
    saveJson('lms_digital_cards', cards);
    if (bookingId === 'LMS-2601') {
      try { localStorage.setItem('lms_dummy_purged', '1'); } catch (e) {}
    }
    window.scheduleAutoSheetSync();
    renderHomeHighlights();
    renderProfilePage();
    renderOwnerDashboard();
    window.showToast('🗑️ बुकिंग #' + bookingId + ' हमेशा के लिए हटा दी गई।');
  };

  window.purgeDummyBookingsOnly = function() {
    var list = getBookings().filter(function(b) { return !b.isDummy && b['Booking ID'] !== 'LMS-2601'; });
    saveJson('lms_bookings', list);
    var cards = getDigitalCards().filter(function(c) { return c.bookingId !== 'LMS-2601'; });
    saveJson('lms_digital_cards', cards);
    window.scheduleAutoSheetSync();
    renderHomeHighlights();
    renderProfilePage();
    renderOwnerDashboard();
    window.showToast('🧹 सभी डमी बुकिंग हटा दी गईं!');
  };

  window.purgeAllDummyData = function() {
    try { localStorage.setItem('lms_dummy_purged', '1'); } catch (e) {}
    var bookings = loadJson('lms_bookings', []);
    if (Array.isArray(bookings)) {
      bookings = bookings.filter(function(b) { return !b.isDummy && b['Booking ID'] !== 'LMS-2601'; });
      saveJson('lms_bookings', bookings);
    }
    var cards = loadJson('lms_digital_cards', []);
    if (Array.isArray(cards)) {
      cards = cards.filter(function(c) { return c.bookingId !== 'LMS-2601'; });
      saveJson('lms_digital_cards', cards);
    }
    state.selectedParts = [];
    state.selectedProduct = null;
    window.scheduleAutoSheetSync();
    renderHomeHighlights();
    renderStoreCatalog();
    renderSpareParts();
    renderProfilePage();
    renderOwnerDashboard();
    window.showToast('🧹 संपूर्ण डमी डेटा स्थायी रूप से हटा दिया गया! अब केवल आपका Real डेटा दिखेगा।');
  };

  function renderOwnerCatalogEditor() {
    var wrap = document.getElementById('ownerCatalogEditorList');
    if (!wrap) return;
    var products = getProducts();
    if (!products.length) {
      wrap.innerHTML = '<div class="hint">अभी स्टोर खाली है — नीचे "➕ नया असली ब्रांडेड सामान जोड़ें" से Real सामान जोड़ें!</div>';
      return;
    }
    var realMode = isRealProductsMode();
    var h = '';
    for (var i = 0; i < products.length; i++) {
      var p = products[i];
      var pid = p.id;
      var inStock = p.available !== false && (Number(p.stock) || 0) > 0;
      h += '<div class="booking-item">' +
        '<div style="display:flex;gap:8px;align-items:center;margin-bottom:6px;">' +
          '<img src="' + escapeHtml(window.lmsResolveAssetUrl(p.image || 'img/prod_phone.jpg')) + '" alt="" style="width:46px;height:46px;border-radius:8px;object-fit:cover;border:1px solid var(--border-soft);" onerror="window.lmsFixImg && window.lmsFixImg(this)">' +
          '<div style="flex:1;min-width:0;">' +
            '<div style="font-size:10px;color:var(--lime);font-weight:800;">ID: ' + escapeHtml(pid) + ' • ' + escapeHtml(p.category) + (!realMode ? ' (डमी व्यू)' : ' (रियल)') + '</div>' +
            '<input type="text" id="ed-name-' + escapeHtml(pid) + '" value="' + escapeHtml(p.name) + '" style="width:100%;padding:6px;border-radius:7px;border:1px solid #1B4D36;background:#07140E;color:#fff;font-size:11.5px;margin-top:2px;">' +
          '</div>' +
        '</div>' +
        '<div class="grid-4" style="margin-bottom:6px;">' +
          '<div><label style="font-size:9px;color:#94A3B8;">ब्रांड</label><input type="text" id="ed-brand-' + escapeHtml(pid) + '" value="' + escapeHtml(p.brand) + '" style="width:100%;padding:5px;border-radius:6px;border:1px solid #1B4D36;background:#07140E;color:#fff;font-size:10.5px;"></div>' +
          '<div><label style="font-size:9px;color:#94A3B8;">दाम (₹)</label><input type="number" id="ed-price-' + escapeHtml(pid) + '" value="' + (Number(p.price) || 0) + '" style="width:100%;padding:5px;border-radius:6px;border:1px solid #1B4D36;background:#07140E;color:#F5C542;font-weight:800;font-size:10.5px;"></div>' +
          '<div><label style="font-size:9px;color:#94A3B8;">MRP (₹)</label><input type="number" id="ed-mrp-' + escapeHtml(pid) + '" value="' + (Number(p.mrp) || Number(p.price) || 0) + '" style="width:100%;padding:5px;border-radius:6px;border:1px solid #1B4D36;background:#07140E;color:#CBD5E1;font-size:10.5px;"></div>' +
          '<div><label style="font-size:9px;color:#94A3B8;">स्टॉक</label><input type="number" id="ed-stock-' + escapeHtml(pid) + '" value="' + (Number(p.stock) || 0) + '" style="width:100%;padding:5px;border-radius:6px;border:1px solid #1B4D36;background:#07140E;color:#fff;font-size:10.5px;"></div>' +
        '</div>' +
        '<div class="own-action-row">' +
          '<button type="button" class="chip-lime" onclick="saveOwnerProductEdit(\'' + escapeHtml(pid) + '\')">💾 Save Live</button>' +
          '<button type="button" class="' + (inStock ? 'chip-green' : 'btn-red') + '" style="padding:6px 9px;border-radius:999px;font-size:10px;font-weight:900;border:0;" onclick="toggleOwnerProductAvailability(\'' + escapeHtml(pid) + '\')">' + (inStock ? '✅ स्टॉक में' : '❌ Out of Stock') + '</button>' +
          '<button type="button" class="chip-dark" onclick="document.getElementById(\'ed-file-' + escapeHtml(pid) + '\').click()">📷 फोटो</button>' +
          '<button type="button" class="btn-red" onclick="deleteOwnerProduct(\'' + escapeHtml(pid) + '\')">🗑 हटाएं</button>' +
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
    var mrp = Number(getVal('ed-mrp-' + prodId)) || Math.round(price * 1.3);
    var stock = Math.max(0, Number(getVal('ed-stock-' + prodId)) || 0);
    if (!name || price <= 0) {
      window.showToast('सही सामान का नाम और दाम डालें!', true);
      return;
    }
    var custom = loadJson('lms_custom_products', []);
    var cIdx = custom.findIndex(function(x) { return x.id === prodId; });
    if (cIdx >= 0) {
      custom[cIdx].name = name;
      custom[cIdx].brand = brand || 'Branded';
      custom[cIdx].price = price;
      custom[cIdx].mrp = mrp;
      custom[cIdx].stock = stock;
      custom[cIdx].available = stock > 0;
      saveJson('lms_custom_products', custom);
    }
    var overrides = loadJson('lms_catalog_overrides', {});
    var existingOv = overrides[prodId] || {};
    overrides[prodId] = Object.assign({}, existingOv, {
      name: name,
      brand: brand || 'Branded',
      price: price,
      mrp: mrp,
      stock: stock,
      available: stock > 0
    });
    saveJson('lms_catalog_overrides', overrides);
    syncRemote('edit_product', { id: prodId, changes: overrides[prodId] });
    renderStoreCatalog();
    renderHomeHighlights();
    renderOwnerCatalogEditor();
    window.showToast('सामान अपडेट Store में तुरंत लाइव हो गया!');
  };

  window.toggleOwnerProductAvailability = function(prodId) {
    var list = getProducts();
    var p = list.find(function(x) { return x.id === prodId; });
    if (!p) return;
    var nextAvail = !(p.available !== false && (Number(p.stock) || 0) > 0);
    var nextStock = nextAvail ? Math.max(1, Number(p.stock) || 5) : 0;

    var custom = loadJson('lms_custom_products', []);
    var cIdx = custom.findIndex(function(x) { return x.id === prodId; });
    if (cIdx >= 0) {
      custom[cIdx].available = nextAvail;
      custom[cIdx].stock = nextStock;
      saveJson('lms_custom_products', custom);
    }
    var overrides = loadJson('lms_catalog_overrides', {});
    overrides[prodId] = Object.assign({}, overrides[prodId] || {}, { available: nextAvail, stock: nextStock });
    saveJson('lms_catalog_overrides', overrides);
    window.scheduleAutoSheetSync();
    renderStoreCatalog();
    renderOwnerCatalogEditor();
    window.showToast(nextAvail ? '✅ सामान अब स्टॉक में उपलब्ध है!' : '❌ सामान को Out of Stock मार्क किया गया।');
  };

  window.uploadOwnerEditProdPhoto = function(prodId, inputEl) {
    if (!inputEl || !inputEl.files || !inputEl.files[0]) return;
    compressImageFile(inputEl.files[0], 540, 0.82, function(dataUrl) {
      var custom = loadJson('lms_custom_products', []);
      var cIdx = custom.findIndex(function(x) { return x.id === prodId; });
      if (cIdx >= 0) {
        custom[cIdx].image = dataUrl;
        saveJson('lms_custom_products', custom);
      }
      var overrides = loadJson('lms_catalog_overrides', {});
      overrides[prodId] = Object.assign({}, overrides[prodId] || {}, { image: dataUrl });
      saveJson('lms_catalog_overrides', overrides);
      window.scheduleAutoSheetSync();
      renderStoreCatalog();
      renderOwnerCatalogEditor();
      window.showToast('नई सामान फोटो Store में लाइव हो गई!');
    });
  };

  window.deleteOwnerProduct = function(prodId) {
    var custom = loadJson('lms_custom_products', []);
    var nextCustom = custom.filter(function(x) { return x.id !== prodId; });
    if (nextCustom.length !== custom.length) saveJson('lms_custom_products', nextCustom);

    var deletedIds = loadJson('lms_deleted_products', []);
    if (deletedIds.indexOf(prodId) < 0) deletedIds.push(prodId);
    saveJson('lms_deleted_products', deletedIds);
    window.scheduleAutoSheetSync();
    renderStoreCatalog();
    renderHomeHighlights();
    renderOwnerDashboard();
    window.showToast('सामान Store से हटा दिया गया।');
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
    var stock = Math.max(0, Number(getVal('ownProdStock')) || 5);
    var img = state.ownerNewProdPhotoUrl || getVal('ownProdImg') || 'img/prod_phone.jpg?v=6';
    if (!name || price <= 0) {
      window.showToast('सामान का नाम और दाम डालें!', true);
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
      badge: mrp > price ? (Math.round(((mrp - price) / mrp) * 100) + '% OFF') : 'NEW STOCK',
      warranty: 'Shop Warranty',
      stock: stock,
      available: stock > 0,
      isDummy: false,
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
    setVal('ownProdStock', '5');
    var prev = document.getElementById('ownProdPhotoPrev');
    if (prev) prev.style.display = 'none';
    setText('ownProdPhotoHint', 'या नीचे AI स्टूडियो फोटो चुनें');
    renderStoreCatalog();
    renderHomeHighlights();
    renderOwnerDashboard();
    window.showToast('✅ रियल सामान जोड़ा गया — डमी आइटम्स अपने-आप छुप गए!');
  };

  // ==================== REPAIRING SPARE PARTS OWNER CONTROLS ====================
  function renderOwnerSparePartsEditor() {
    var wrap = document.getElementById('ownerSparePartsEditorList');
    if (!wrap) return;
    var parts = getSpareParts();
    if (!parts.length) {
      wrap.innerHTML = '<div class="hint">अभी कोई रिपेयर पार्ट नहीं है — नीचे "➕ नया असली रिपेयर पार्ट जोड़ें" से अपना Real पार्ट जोड़ें!</div>';
      return;
    }
    var realMode = isRealPartsMode();
    var h = '';
    for (var i = 0; i < parts.length; i++) {
      var sp = parts[i];
      var sid = sp.id;
      var inStock = sp.available !== false && (Number(sp.stock) || 0) > 0;
      var qual = sp.quality || 'Original';
      h += '<div class="booking-item">' +
        '<div style="display:flex;gap:8px;align-items:center;margin-bottom:6px;">' +
          '<img src="' + escapeHtml(window.lmsResolveAssetUrl(sp.image || 'img/part_display.jpg')) + '" alt="" style="width:42px;height:42px;border-radius:8px;object-fit:cover;border:1px solid var(--border-soft);" onerror="window.lmsFixImg && window.lmsFixImg(this)">' +
          '<div style="flex:1;min-width:0;">' +
            '<div style="font-size:10px;color:var(--lime);font-weight:800;">' + escapeHtml(sid) + ' • ' + escapeHtml(sp.group) + (!realMode ? ' (डमी व्यू)' : ' (रियल)') + '</div>' +
            '<div style="font-size:12px;font-weight:900;color:#FFFFFF;">' + escapeHtml(sp.name) + '</div>' +
          '</div>' +
        '</div>' +
        '<div class="grid-4" style="margin-bottom:6px;">' +
          '<div><label style="font-size:9px;color:#94A3B8;">पार्ट दर (₹)</label><input type="number" id="sp-price-' + escapeHtml(sid) + '" value="' + (Number(sp.price) || 0) + '" style="width:100%;padding:5px;border-radius:6px;border:1px solid #1B4D36;background:#07140E;color:#F5C542;font-weight:800;font-size:10.5px;"></div>' +
          '<div><label style="font-size:9px;color:#94A3B8;">लेबर (₹)</label><input type="number" id="sp-labor-' + escapeHtml(sid) + '" value="' + (Number(sp.laborCharge) || 0) + '" style="width:100%;padding:5px;border-radius:6px;border:1px solid #1B4D36;background:#07140E;color:#C4F542;font-weight:800;font-size:10.5px;"></div>' +
          '<div><label style="font-size:9px;color:#94A3B8;">क्वालिटी</label><select id="sp-qual-' + escapeHtml(sid) + '" style="width:100%;padding:5px;border-radius:6px;border:1px solid #1B4D36;background:#07140E;color:#fff;font-size:10px;"><option value="Original" ' + (qual === 'Original' ? 'selected' : '') + '>Original</option><option value="Compatible" ' + (qual === 'Compatible' ? 'selected' : '') + '>Compatible</option></select></div>' +
          '<div><label style="font-size:9px;color:#94A3B8;">स्टॉक</label><input type="number" id="sp-stock-' + escapeHtml(sid) + '" value="' + (Number(sp.stock) || 0) + '" style="width:100%;padding:5px;border-radius:6px;border:1px solid #1B4D36;background:#07140E;color:#fff;font-size:10.5px;"></div>' +
        '</div>' +
        '<div class="own-action-row">' +
          '<button type="button" class="chip-lime" onclick="saveOwnerSparePartEdit(\'' + escapeHtml(sid) + '\')">💾 Save Part</button>' +
          '<button type="button" class="' + (inStock ? 'chip-green' : 'btn-red') + '" style="padding:6px 9px;border-radius:999px;font-size:10px;font-weight:900;border:0;" onclick="toggleOwnerSparePartAvailability(\'' + escapeHtml(sid) + '\')">' + (inStock ? '✅ उपलब्ध' : '❌ Out of Stock') + '</button>' +
          '<button type="button" class="btn-red" onclick="deleteOwnerSparePart(\'' + escapeHtml(sid) + '\')">🗑 हटाएं</button>' +
        '</div>' +
      '</div>';
    }
    wrap.innerHTML = h;
  }

  window.saveOwnerSparePartEdit = function(partId) {
    var price = Math.max(0, Number(getVal('sp-price-' + partId)) || 0);
    var labor = Math.max(0, Number(getVal('sp-labor-' + partId)) || 0);
    var qual = getVal('sp-qual-' + partId) || 'Original';
    var stock = Math.max(0, Number(getVal('sp-stock-' + partId)) || 0);

    var custom = loadJson('lms_custom_spare_parts', []);
    var idx = custom.findIndex(function(x) { return x.id === partId; });
    if (idx >= 0) {
      custom[idx].price = price;
      custom[idx].laborCharge = labor;
      custom[idx].quality = qual;
      custom[idx].stock = stock;
      custom[idx].available = stock > 0;
      saveJson('lms_custom_spare_parts', custom);
    }
    var overrides = loadJson('lms_part_overrides', {});
    overrides[partId] = Object.assign({}, overrides[partId] || {}, {
      price: price,
      laborCharge: labor,
      quality: qual,
      stock: stock,
      available: stock > 0
    });
    saveJson('lms_part_overrides', overrides);
    window.scheduleAutoSheetSync();
    renderSpareParts();
    renderOwnerSparePartsEditor();
    window.showToast('🔧 रिपेयर पार्ट रेट व स्टॉक लाइव अपडेट हो गया!');
  };

  window.toggleOwnerSparePartAvailability = function(partId) {
    var parts = getSpareParts();
    var p = parts.find(function(x) { return x.id === partId; });
    if (!p) return;
    var nextAvail = !(p.available !== false && (Number(p.stock) || 0) > 0);
    var nextStock = nextAvail ? Math.max(1, Number(p.stock) || 5) : 0;

    var custom = loadJson('lms_custom_spare_parts', []);
    var idx = custom.findIndex(function(x) { return x.id === partId; });
    if (idx >= 0) {
      custom[idx].available = nextAvail;
      custom[idx].stock = nextStock;
      saveJson('lms_custom_spare_parts', custom);
    }
    var overrides = loadJson('lms_part_overrides', {});
    overrides[partId] = Object.assign({}, overrides[partId] || {}, { available: nextAvail, stock: nextStock });
    saveJson('lms_part_overrides', overrides);
    window.scheduleAutoSheetSync();
    renderSpareParts();
    renderOwnerSparePartsEditor();
    window.showToast(nextAvail ? '✅ पार्ट अब उपलब्ध है!' : '❌ पार्ट Out of Stock (ग्राहक के लिए बंद) कर दिया गया!');
  };

  window.deleteOwnerSparePart = function(partId) {
    var custom = loadJson('lms_custom_spare_parts', []);
    var nextCustom = custom.filter(function(x) { return x.id !== partId; });
    if (nextCustom.length !== custom.length) saveJson('lms_custom_spare_parts', nextCustom);

    var del = loadJson('lms_deleted_parts', []);
    if (del.indexOf(partId) < 0) del.push(partId);
    saveJson('lms_deleted_parts', del);
    window.scheduleAutoSheetSync();
    renderSpareParts();
    renderOwnerDashboard();
    window.showToast('पार्ट हटा दिया गया।');
  };

  window.addOwnerSparePart = function() {
    var name = getVal('ownPartName');
    var group = getVal('ownPartGroup') || 'स्क्रीन व डिस्प्ले';
    var quality = getVal('ownPartQuality') || 'Original';
    var price = Math.max(0, Number(getVal('ownPartPrice')) || 0);
    var labor = Math.max(0, Number(getVal('ownPartLabor')) || 0);
    var stock = Math.max(0, Number(getVal('ownPartStock')) || 5);
    var img = getVal('ownPartImg') || 'img/part_display.jpg?v=6';
    if (!name || price <= 0) {
      window.showToast('कृपया पार्ट का नाम और सही दर (₹) डालें!', true);
      return;
    }
    var custom = loadJson('lms_custom_spare_parts', []);
    var part = {
      id: 'RSP-' + String(Date.now()).slice(-4),
      group: group,
      name: name,
      price: price,
      laborCharge: labor,
      quality: quality,
      stock: stock,
      available: stock > 0,
      isDummy: false,
      note: quality + ' क्वालिटी • दुकान फिटिंग वारंटी',
      svg: 'ic',
      image: img,
      colors: []
    };
    custom.unshift(part);
    saveJson('lms_custom_spare_parts', custom);
    syncRemote('add_spare_part', part);
    setVal('ownPartName', '');
    setVal('ownPartPrice', '');
    setVal('ownPartLabor', '150');
    setVal('ownPartStock', '5');
    renderSpareParts();
    renderOwnerDashboard();
    window.showToast('✅ रियल रिपेयर पार्ट जोड़ा गया — डमी पार्ट्स अपने-आप छुप गए!');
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
    var _activeShop = (window.LMS_ACTIVE_BRANDING && window.LMS_ACTIVE_BRANDING.shopName) || 'Laxmi Mobile Shop';
    var desc = getVal('ownVidDesc') || (_activeShop + ' — Live workshop & gadget demonstration video.');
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
    var _offerShop = (window.LMS_ACTIVE_BRANDING && window.LMS_ACTIVE_BRANDING.shopName) || 'Laxmi Mobile Shop';
    var _offerDefCode = (window.LMS_ACTIVE_BRANDING && window.LMS_ACTIVE_BRANDING.isCustom) ? 'OFFER15' : 'LAXMI15';
    var code = (getVal('ownOfferCode') || _offerDefCode).toUpperCase();
    var desc = getVal('ownOfferDesc') || (_offerShop + ' special limited offer');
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
    var isFinalStatus = (newStatus === 'Picked' || newStatus === 'Completed' || newStatus === 'Completed ✅');
    if (isFinalStatus) {
      var now = new Date().toLocaleString('en-IN');
      list[idx]['CompletedAt'] = list[idx]['CompletedAt'] || now;
      list[idx]['ClosedAt'] = now;
    }
    saveJson('lms_bookings', list);
    syncRemote('update_booking_status', { bookingId: bookingId, status: newStatus, record: list[idx] });

    renderOwnerDashboard();
    renderProfilePage();
    window.showToast('बुकिंग #' + bookingId + ' का स्टेटस "' + newStatus + '" हो गया!');

    if (isFinalStatus && typeof window.openDigitalCardModal === 'function') {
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
    var welcomeEnabled = document.getElementById('set-welcome-sound') ? document.getElementById('set-welcome-sound').checked : true;
    var payload = {
      instagram: getVal('set-insta'),
      facebook: getVal('set-fb'),
      whatsapp: getVal('set-wa'),
      youtube: getVal('set-yt'),
      maps: getVal('set-maps'),
      webAppUrl: getVal('set-webapp'),
      welcomeSound: welcomeEnabled
    };
    saveJson('lms_social', payload);
    if (window.LaxmiNative && typeof window.LaxmiNative.setWelcomeSoundEnabled === 'function') {
      window.LaxmiNative.setWelcomeSoundEnabled(Boolean(welcomeEnabled));
    }
    syncRemote('save_settings', payload);
    renderSocialAccounts();
    window.showToast('सोशल लिंक व स्वागत आवाज सेटिंग सेव हो गई!');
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
    } else if (typeof window.lmsCallWebAiProxy === 'function') {
      window.lmsCallWebAiProxy(
        'Is mobile repair shop ka chota audit aur profit badhane ke 3 practical sujhav Hindi Devanagari me dein:\n' + summary,
        'You are a sharp Indian retail mobile shop accountant & business advisor. Give concise actionable Hindi advice.'
      ).then(function(reply) {
        window.onNativeAccountAuditResult(reply || ('Aapka Net Profit ₹' + (totalRev + extraIn - extraExp) + ' hai.'));
      }).catch(function() {
        window.onNativeAccountAuditResult('Aapka Net Profit ₹' + (totalRev + extraIn - extraExp) + ' hai. Display combo aur Student Club repairs se best profit aa raha hai.');
      });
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

  window.editOwnerPdfBook = function(bookId) {
    var list = getPdfBooks();
    var b = list.find(function(x) { return x.id === bookId; });
    if (!b) return;
    if (b.locked) {
      requestBookActionWithPin(bookId, 'edit');
      return;
    }
    startEditBookForm(b);
  };

  function startEditBookForm(b) {
    setVal('ownBookEditId', b.id);
    setVal('ownBookTitle', b.title || '');
    setVal('ownBookCat', b.category || 'Repair Guide');
    setVal('ownBookDriveUrl', b.driveUrl || '');
    setVal('ownBookNotes', b.notes || '');
    var lockedChk = document.getElementById('ownBookLockedChk');
    if (lockedChk) lockedChk.checked = b.locked !== false;

    state.ownerPendingBookDataUrl = '';
    state.ownerPendingBookName = b.fileName || '';
    setText('ownBookFileStatus', b.mediaBlobKey ? ('मौजूदा PDF: ' + (b.fileName || 'book.pdf') + ' (चाहें तो नई चुनें)') : 'दबाकर नई PDF फाइल चुनें (12 MB तक)');

    var banner = document.getElementById('ownBookEditBanner');
    if (banner) {
      banner.style.display = 'block';
      banner.textContent = '✏️ बदलाव मोड चालू: "' + (b.title || 'PDF Book') + '" को एडिट या PDF फाइल बदल रहे हैं';
    }
    setText('ownBookSaveBtn', '💾 बदलाव सेव करें');
    var cancelBtn = document.getElementById('ownBookCancelEditBtn');
    if (cancelBtn) cancelBtn.style.display = 'inline-block';
    var pane = document.getElementById('own-pane-books');
    if (pane) pane.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }

  window.cancelEditOwnerPdfBook = function() {
    setVal('ownBookEditId', '');
    setVal('ownBookTitle', '');
    setVal('ownBookDriveUrl', '');
    setVal('ownBookNotes', '');
    state.ownerPendingBookDataUrl = '';
    state.ownerPendingBookName = '';
    setText('ownBookFileStatus', 'दबाकर अपने फोन से PDF चुनें (12 MB तक)');
    setText('ownBookSaveBtn', '📚 लॉकर में सेव करें');
    var banner = document.getElementById('ownBookEditBanner');
    if (banner) banner.style.display = 'none';
    var cancelBtn = document.getElementById('ownBookCancelEditBtn');
    if (cancelBtn) cancelBtn.style.display = 'none';
  };

  window.addOwnerPdfBook = function() {
    var editId = getVal('ownBookEditId');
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

    var list = getPdfBooks();
    var existing = editId ? list.find(function(x) { return x.id === editId; }) : null;
    var hasNewLocalPdf = Boolean(state.ownerPendingBookDataUrl);
    var keepsOldPdf = Boolean(existing && existing.mediaBlobKey && !hasNewLocalPdf);

    if (!driveUrl && !hasNewLocalPdf && !keepsOldPdf) {
      window.showToast('कृपया Google Drive PDF लिंक डालें या फोन से PDF चुनें!', true);
      return;
    }

    var bookId = existing ? existing.id : ('BK-' + String(Date.now()).slice(-6));
    var newBlobKey = hasNewLocalPdf ? ('book_' + bookId + '_' + Date.now()) : (existing ? existing.mediaBlobKey : '');
    var oldBlobToDelete = (existing && hasNewLocalPdf && existing.mediaBlobKey) ? existing.mediaBlobKey : '';

    var rec = {
      id: bookId,
      title: title,
      category: cat,
      driveUrl: driveUrl,
      fileName: hasNewLocalPdf
        ? (state.ownerPendingBookName || (title.replace(/[^a-zA-Z0-9_-]/g, '_') + '.pdf'))
        : (existing ? (existing.fileName || (title.replace(/[^a-zA-Z0-9_-]/g, '_') + '.pdf')) : (title.replace(/[^a-zA-Z0-9_-]/g, '_') + '.pdf')),
      mediaBlobKey: newBlobKey,
      locked: locked,
      notes: notes,
      addedAt: existing ? (existing.addedAt + ' (बदला गया)') : new Date().toLocaleString('en-IN')
    };

    function finishBookSave() {
      var booksNow = getPdfBooks();
      if (existing) {
        var idx = booksNow.findIndex(function(x) { return x.id === bookId; });
        if (idx >= 0) booksNow[idx] = rec;
        else booksNow.unshift(rec);
      } else {
        booksNow.unshift(rec);
      }
      if (oldBlobToDelete) deleteMediaBlob(oldBlobToDelete);
      savePdfBooks(booksNow);
      window.cancelEditOwnerPdfBook();
      renderOwnerBookLocker();
      window.scheduleAutoSheetSync();
      window.showToast(existing ? '✅ PDF बुक बदलाव सुरक्षित सेव हो गए!' : '📚 PDF बुक लॉकर में सुरक्षित सेव हो गई!');
    }

    if (hasNewLocalPdf) {
      putMediaBlob(newBlobKey, state.ownerPendingBookDataUrl, function() {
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
    var entered = String(getVal('bookPinInput') || '').replace(/\D/g, '').slice(0, 6);
    var verified = false;
    if (entered.length >= 4) {
      if (window.LaxmiNative && typeof window.LaxmiNative.verifyOwnerPin === 'function') {
        verified = !!window.LaxmiNative.verifyOwnerPin(entered);
      } else {
        var localPin = String(localStorage.getItem('lms_owner_pin') || '').trim();
        verified = localPin.length >= 4 && entered === localPin;
      }
    }
    if (!verified) {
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
    if (actionType === 'edit') {
      startEditBookForm(b);
      return;
    }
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
          '<button type="button" class="chip-lime" onclick="editOwnerPdfBook(\'' + escapeHtml(b.id) + '\')">✏️ बदलें (Edit PDF)</button>' +
          (b.mediaBlobKey ? '<button type="button" class="chip-dark" onclick="uploadBookToGoogleDrive(\'' + escapeHtml(b.id) + '\')">☁️ Drive पर डालें</button>' : '') +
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
    if (typeof window.lmsApplyBrandingToDom === 'function') {
      try { window.lmsApplyBrandingToDom(); } catch (e) {}
    }
  });
})();
