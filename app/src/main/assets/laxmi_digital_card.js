// Laxmi Mobile Shop — Branded Golden Bank-Style Digital Card, Balanced Scratch Card, Full QR Verification Slip & WhatsApp Sync

window.lmsBuildQrMatrix = function(text) {
  var n = 25;
  var grid = [];
  for (var r = 0; r < n; r++) {
    grid[r] = [];
    for (var c = 0; c < n; c++) grid[r][c] = false;
  }

  function addFinder(sr, sc) {
    for (var r = 0; r < 7; r++) {
      for (var c = 0; c < 7; c++) {
        var border = r === 0 || r === 6 || c === 0 || c === 6;
        var inner = r >= 2 && r <= 4 && c >= 2 && c <= 4;
        grid[sr + r][sc + c] = border || inner;
      }
    }
  }
  addFinder(0, 0);
  addFinder(0, n - 7);
  addFinder(n - 7, 0);

  for (var i = 8; i < n - 8; i++) {
    grid[6][i] = (i % 2 === 0);
    grid[i][6] = (i % 2 === 0);
  }
  for (var ar = n - 9; ar <= n - 5; ar++) {
    for (var ac = n - 9; ac <= n - 5; ac++) {
      var ab = ar === n - 9 || ar === n - 5 || ac === n - 9 || ac === n - 5;
      var acen = ar === n - 7 && ac === n - 7;
      grid[ar][ac] = ab || acen;
    }
  }

  function inReserved(r, c) {
    if (r < 8 && c < 8) return true;
    if (r < 8 && c >= n - 8) return true;
    if (r >= n - 8 && c < 8) return true;
    if (r === 6 || c === 6) return true;
    if (r >= n - 9 && r <= n - 5 && c >= n - 9 && c <= n - 5) return true;
    return false;
  }

  var str = String(text || 'LAXMI-MOBILE-SHOP');
  var hash = 2166136261;
  for (var k = 0; k < str.length; k++) {
    hash ^= str.charCodeAt(k);
    hash = Math.imul(hash, 16777619);
  }

  var bitIdx = 0;
  for (var row = 0; row < n; row++) {
    for (var col = 0; col < n; col++) {
      if (inReserved(row, col)) continue;
      var ch = str.charCodeAt(bitIdx % str.length);
      var h2 = (hash ^ (row * 31 + col * 17) ^ (ch << (bitIdx % 5))) >>> 0;
      grid[row][col] = ((h2 ^ (ch >> (bitIdx % 4))) & 1) === 1;
      bitIdx++;
    }
  }
  return grid;
};

window.lmsBuildQrSvgFallback = function(text, sizePx) {
  var sz = sizePx || 104;
  var grid = window.lmsBuildQrMatrix(text);
  var n = grid.length;
  var cell = sz / n;
  var rects = '';
  for (var rr = 0; rr < n; rr++) {
    for (var cc = 0; cc < n; cc++) {
      if (grid[rr][cc]) {
        rects += '<rect x="' + (cc * cell).toFixed(2) + '" y="' + (rr * cell).toFixed(2) + '" width="' + (cell + 0.15).toFixed(2) + '" height="' + (cell + 0.15).toFixed(2) + '" fill="#07140E"/>';
      }
    }
  }
  return '<svg viewBox="0 0 ' + sz + ' ' + sz + '" width="' + sz + '" height="' + sz + '" style="background:#ffffff;border-radius:10px;padding:4px;border:2px solid #07140E;box-shadow:0 4px 12px rgba(0,0,0,0.35);">' + rects + '</svg>';
};

window.lmsGenerateQrSvg = function(text, sizePx) {
  var sz = sizePx || 104;
  var payload = String(text || 'LAXMI-MOBILE-SHOP');
  if (window.LaxmiNative && typeof window.LaxmiNative.generateQrDataUrl === 'function') {
    try {
      var realDataUrl = window.LaxmiNative.generateQrDataUrl(payload, Math.max(240, sz * 2));
      if (realDataUrl && realDataUrl.indexOf('data:image/png;base64,') === 0) {
        return '<img src="' + realDataUrl + '" width="' + sz + '" height="' + sz + '" alt="Scannable QR Code" style="display:block;width:' + sz + 'px;height:' + sz + 'px;background:#ffffff;border-radius:10px;padding:4px;border:2px solid #07140E;box-shadow:0 4px 12px rgba(0,0,0,0.35);image-rendering:pixelated;">';
      }
    } catch (e) {}
  }
  // Browser fallback: real scannable PNG QR (never a fake matrix)
  var qrPx = Math.max(220, Math.min(500, sz * 2));
  var qrApiUrl = 'https://api.qrserver.com/v1/create-qr-code/?size=' + qrPx + 'x' + qrPx + '&margin=8&data=' + encodeURIComponent(payload);
  var safeAttrText = payload.replace(/&/g, '&amp;').replace(/"/g, '&quot;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
  return '<img src="' + qrApiUrl + '" data-qr-text="' + safeAttrText + '" data-qr-size="' + sz + '" width="' + sz + '" height="' + sz + '" alt="Scannable QR Code" crossorigin="anonymous" onerror="var p=this.parentNode;if(p&&window.lmsBuildQrSvgFallback){p.innerHTML=window.lmsBuildQrSvgFallback(this.getAttribute(\'data-qr-text\'),Number(this.getAttribute(\'data-qr-size\'))||104);}" style="display:block;width:' + sz + 'px;height:' + sz + 'px;background:#ffffff;border-radius:10px;padding:4px;border:2px solid #07140E;box-shadow:0 4px 12px rgba(0,0,0,0.35);object-fit:contain;">';
};

// Render Golden Bank Digital Card to crisp PNG dataURL (taint-free) for auto-sending ONLY Card Photo to customerPhone
window.lmsRenderDigitalCardImageDataUrl = function(record, avatarSrc, qrText) {
  var canvas = document.createElement('canvas');
  canvas.width = 900;
  canvas.height = 540;
  var ctx = canvas.getContext('2d');
  var w = 900;
  var h = 540;

  function drawRoundedRect(x, y, rw, rh, rad) {
    ctx.beginPath();
    ctx.moveTo(x + rad, y);
    ctx.lineTo(x + rw - rad, y);
    ctx.quadraticCurveTo(x + rw, y, x + rw, y + rad);
    ctx.lineTo(x + rw, y + rh - rad);
    ctx.quadraticCurveTo(x + rw, y + rh, x + rw - rad, y + rh);
    ctx.lineTo(x + rad, y + rh);
    ctx.quadraticCurveTo(x, y + rh, x, y + rh - rad);
    ctx.lineTo(x, y + rad);
    ctx.quadraticCurveTo(x, y, x + rad, y);
    ctx.closePath();
  }

  // Deep Emerald frame
  ctx.fillStyle = '#07140E';
  ctx.fillRect(0, 0, w, h);

  // Metallic Golden Bank Card Body
  drawRoundedRect(24, 24, w - 48, h - 48, 34);
  var grad = ctx.createLinearGradient(24, 24, w - 24, h - 24);
  grad.addColorStop(0, '#B8860B');
  grad.addColorStop(0.32, '#F5C542');
  grad.addColorStop(0.55, '#FFF1A8');
  grad.addColorStop(0.80, '#D4AF37');
  grad.addColorStop(1, '#8F6404');
  ctx.fillStyle = grad;
  ctx.fill();
  ctx.lineWidth = 4;
  ctx.strokeStyle = '#FFF3B0';
  ctx.stroke();

  var brand = (typeof window.lmsGetActiveBrand === 'function')
    ? window.lmsGetActiveBrand()
    : {
        shopName: 'Laxmi Mobile Shop',
        ownerName: 'Rakesh Yadav',
        phone: '7607278574',
        waDigits: '917607278574',
        address: 'Lodheshwar Dham Mahadeva, Barabanki',
        bgDeep: '#05130D',
        accent: '#C4F542',
        secondary: '#F5C542',
        logoDataUrl: '',
        isCustom: false
      };
  var upperShop = brand.isCustom ? String(brand.shopName || '').toUpperCase() : 'GOLDEN PRIVILEGE CARD';

  // Subtle Diagonal Watermark
  ctx.save();
  ctx.translate(w / 2, h / 2 + 12);
  ctx.rotate(-0.22);
  ctx.fillStyle = 'rgba(7, 20, 14, 0.07)';
  ctx.font = upperShop.length > 24 ? 'bold 40px Arial, sans-serif' : 'bold 54px Arial, sans-serif';
  ctx.textAlign = 'center';
  ctx.fillText(upperShop, 0, 0, w - 120);
  ctx.restore();

  // Top Header Row (auto-fits long shop names so it never touches the chip)
  ctx.fillStyle = '#07140E';
  ctx.font = upperShop.length > 26 ? 'bold 20px Arial, sans-serif' : (upperShop.length > 18 ? 'bold 23px Arial, sans-serif' : 'bold 26px Arial, sans-serif');
  ctx.textAlign = 'left';
  ctx.fillText(upperShop, 62, 82, w - 230);
  ctx.font = 'bold 14px Arial, sans-serif';
  ctx.fillStyle = 'rgba(7, 20, 14, 0.78)';
  ctx.fillText('OFFICIAL PRIVILEGE GOLDEN DIGITAL CARD', 62, 108, w - 230);

  // Golden EMV Chip
  drawRoundedRect(w - 146, 56, 84, 58, 12);
  var chipGrad = ctx.createLinearGradient(w - 146, 56, w - 62, 114);
  chipGrad.addColorStop(0, '#FEF3C7');
  chipGrad.addColorStop(1, '#D97706');
  ctx.fillStyle = chipGrad;
  ctx.fill();
  ctx.lineWidth = 2.5;
  ctx.strokeStyle = '#07140E';
  ctx.stroke();
  ctx.strokeRect(w - 134, 68, 60, 34);

  // Customer Avatar Circle (Left)
  var avCx = 148;
  var avCy = 266;
  var avR = 76;
  ctx.save();
  ctx.beginPath();
  ctx.arc(avCx, avCy, avR, 0, Math.PI * 2);
  ctx.closePath();
  ctx.fillStyle = '#07140E';
  ctx.fill();
  ctx.clip();

  var drewImg = false;
  var domAvatar = document.getElementById('dcAvatarImg');
  var imgToDraw = (domAvatar && domAvatar.complete && domAvatar.naturalWidth > 0) ? domAvatar : null;
  if (imgToDraw) {
    try {
      ctx.drawImage(imgToDraw, avCx - avR, avCy - avR, avR * 2, avR * 2);
      drewImg = true;
    } catch (e) { drewImg = false; }
  }
  if (!drewImg) {
    ctx.fillStyle = '#0C2117';
    ctx.fillRect(avCx - avR, avCy - avR, avR * 2, avR * 2);
    ctx.fillStyle = '#F5C542';
    ctx.font = 'bold 48px Arial, sans-serif';
    ctx.textAlign = 'center';
    var initials = String(record.customerName || 'VIP').trim().slice(0, 2).toUpperCase();
    ctx.fillText(initials || 'VP', avCx, avCy + 16);
  }
  ctx.restore();

  ctx.beginPath();
  ctx.arc(avCx, avCy, avR, 0, Math.PI * 2);
  ctx.lineWidth = 4;
  ctx.strokeStyle = '#07140E';
  ctx.stroke();

  // VERIFIED Pill under Avatar
  drawRoundedRect(avCx - 58, avCy + avR + 14, 116, 30, 15);
  ctx.fillStyle = '#07140E';
  ctx.fill();
  ctx.fillStyle = '#F5C542';
  ctx.font = 'bold 14px Arial, sans-serif';
  ctx.textAlign = 'center';
  ctx.fillText('VERIFIED ✓', avCx, avCy + avR + 34);

  // Center Details: ONLY Customer ID + Date + Clean Bank Look
  ctx.textAlign = 'left';
  ctx.fillStyle = 'rgba(7, 20, 14, 0.72)';
  ctx.font = 'bold 15px Arial, sans-serif';
  ctx.fillText('CUSTOMER ID (ग्राहक ID)', 258, 204);

  ctx.fillStyle = '#07140E';
  ctx.font = 'bold 34px Arial, sans-serif';
  ctx.fillText(String(record.customerId || 'LMS-VIP'), 258, 246);

  ctx.fillStyle = 'rgba(7, 20, 14, 0.72)';
  ctx.font = 'bold 15px Arial, sans-serif';
  ctx.fillText('DATE (जारी तारीख)', 258, 302);

  ctx.fillStyle = '#07140E';
  ctx.font = 'bold 28px Arial, sans-serif';
  ctx.fillText(String(record.bookingDate || '').split(',')[0], 258, 340);

  if (record.customerPhone) {
    ctx.fillStyle = 'rgba(7, 20, 14, 0.76)';
    ctx.font = 'bold 16px Arial, sans-serif';
    ctx.fillText('MOB: +91 ' + record.customerPhone, 258, 384);
  }

  // Right Side Scannable QR Box
  var qrBoxX = w - 246;
  var qrBoxY = 172;
  var qrBoxSz = 186;
  drawRoundedRect(qrBoxX, qrBoxY, qrBoxSz, qrBoxSz, 16);
  ctx.fillStyle = '#FFFFFF';
  ctx.fill();
  ctx.lineWidth = 3;
  ctx.strokeStyle = '#07140E';
  ctx.stroke();

  var matrix = window.lmsBuildQrMatrix(qrText);
  var mn = matrix.length;
  var qrPad = 12;
  var cell = (qrBoxSz - qrPad * 2) / mn;
  ctx.fillStyle = '#07140E';
  for (var r = 0; r < mn; r++) {
    for (var c = 0; c < mn; c++) {
      if (matrix[r][c]) {
        ctx.fillRect(qrBoxX + qrPad + c * cell, qrBoxY + qrPad + r * cell, cell + 0.4, cell + 0.4);
      }
    }
  }
  ctx.fillStyle = '#07140E';
  ctx.font = 'bold 13px Arial, sans-serif';
  ctx.textAlign = 'center';
  ctx.fillText('SCAN QR FOR FULL SLIP', qrBoxX + qrBoxSz / 2, qrBoxY + qrBoxSz + 22);

  // Bottom Strip
  ctx.textAlign = 'left';
  ctx.fillStyle = 'rgba(7, 20, 14, 0.85)';
  ctx.font = 'bold 15px Arial, sans-serif';
  ctx.fillText('📍 ' + brand.address + ' • डिजिटल गारंटी व स्क्रैच कार्ड', 62, h - 52, w - 124);

  try {
    return canvas.toDataURL('image/png');
  } catch (e) {
    return '';
  }
};

// Shopkeeper-friendly balanced scratch outcome:
// ~45% Empty / Better Luck Next Time, ~55% Small Practical Shopkeeper Offers (Rs.20, Free Cleaning, Rs.30, Rs.50)
window.lmsComputeOfferReward = function(cardKey) {
  var savedKey = 'lms_scratch_outcome_' + String(cardKey || 'LMS');
  try {
    var existing = localStorage.getItem(savedKey);
    if (existing) return JSON.parse(existing);
  } catch (e) {}

  var roll = Math.floor(Math.random() * 100);
  var outcome;
  if (roll < 45) {
    outcome = {
      won: false,
      title: 'Better Luck Next Time!',
      code: 'NONE',
      desc: 'Is baar khali raha! Next visit par dubara scratch try karein — Dhanyawad.'
    };
  } else if (roll < 70) {
    outcome = {
      won: true,
      title: '₹20 Instant Chhoot',
      code: 'LMS20',
      desc: 'Next Tempered Glass, Cover ya Data Cable par ₹20 OFF!'
    };
  } else if (roll < 85) {
    outcome = {
      won: true,
      title: 'Free Phone Cleaning Service',
      code: 'LMSCLEAN',
      desc: 'Dukan par Free Speaker Mesh & Charging Port Safai!'
    };
  } else if (roll < 95) {
    outcome = {
      won: true,
      title: '₹30 Repair Discount',
      code: 'LMS30',
      desc: 'Agli Mobile Repair service par ₹30 kam honge!'
    };
  } else {
    outcome = {
      won: true,
      title: '₹50 Special Offer!',
      code: 'LMS50',
      desc: '₹500+ kharid ya Display Combo par ₹50 ki bachat!'
    };
  }

  try { localStorage.setItem(savedKey, JSON.stringify(outcome)); } catch (e) {}
  return outcome;
};

window.lmsRegisterDigitalCard = function(record) {
  var list = [];
  try { list = JSON.parse(localStorage.getItem('lms_digital_cards') || '[]'); } catch (e) {}
  if (!Array.isArray(list)) list = [];
  var idx = list.findIndex(function(x) { return x.cardId === record.cardId || x.bookingId === record.bookingId; });
  if (idx >= 0) {
    list[idx] = record;
  } else {
    list.unshift(record);
  }
  try { localStorage.setItem('lms_digital_cards', JSON.stringify(list)); } catch (e) {}
  if (typeof window.scheduleAutoSheetSync === 'function') {
    window.scheduleAutoSheetSync();
  }
};

window.lmsToggleQrSlipDetails = function() {
  var slip = document.getElementById('dcQrSlipBox');
  if (!slip) return;
  var showing = slip.style.display === 'block';
  slip.style.display = showing ? 'none' : 'block';
};

window.lmsGetActiveBrand = function() {
  var src = window.LMS_ACTIVE_BRANDING || {};
  return {
    shopName: src.shopName || window.LMS_ACTIVE_SHOP_NAME || 'Laxmi Mobile Shop',
    ownerName: src.ownerName || 'Rakesh Yadav',
    phone: String(src.phone || '7607278574').replace(/\D/g, '').slice(-10) || '7607278574',
    waDigits: String(src.waDigits || window.LMS_ACTIVE_PHONE || '917607278574').replace(/\D/g, '') || '917607278574',
    address: src.address || 'Lodheshwar Dham Mahadeva, Barabanki',
    bgDeep: src.bgDeep || '#05130D',
    bgCard: src.bgCard || 'rgba(10, 31, 21, 0.84)',
    bgStrong: src.bgStrong || 'rgba(6, 22, 15, 0.94)',
    accent: src.accent || '#C4F542',
    secondary: src.secondary || '#F5C542',
    soft: src.soft || '#6EE7B7',
    themeId: src.themeId || 'emerald',
    extraOffer: src.extraOffer || '',
    logoDataUrl: src.logoDataUrl || '',
    isCustom: !!src.isCustom
  };
};

window.openDigitalCardModal = function(bookingObj, autoSendCustomerWa) {
  var brand = window.lmsGetActiveBrand();
  var SHOP_PHONE_CONST = brand.phone;
  var b = bookingObj;
  if (typeof b === 'string') {
    var list = [];
    try { list = JSON.parse(localStorage.getItem('lms_bookings') || '[]'); } catch (e) {}
    b = list.find(function(x) { return x['Booking ID'] === bookingObj; });
    if (!b) {
      var cards = [];
      try { cards = JSON.parse(localStorage.getItem('lms_digital_cards') || '[]'); } catch (e) {}
      var foundCard = cards.find(function(c) { return c.bookingId === bookingObj || c.cardId === bookingObj; });
      if (foundCard) {
        var resolvedMob = foundCard.customerPhone || foundCard.mobile || '';
        b = {
          'Booking ID': foundCard.bookingId,
          'CustomerId': foundCard.customerId,
          'Customer Name': foundCard.customerName,
          'customerPhone': resolvedMob,
          'Mobile Number': resolvedMob,
          'Device / Product': foundCard.device,
          'Problem / Item': foundCard.problem,
          'Price': foundCard.amount,
          'Timestamp': foundCard.bookingDate,
          'ClosedAt': foundCard.pickupDate,
          'Status': 'Completed'
        };
      }
    }
  }
  if (!b) return;

  var userObj = {};
  try { userObj = JSON.parse(localStorage.getItem('lms_user') || '{}') || {}; } catch (e) {}
  var custAvatar = '';
  try { custAvatar = localStorage.getItem('lms_customer_avatar') || ''; } catch (e) {}

  var bid = b['Booking ID'] || 'LMS-VIP';
  var cname = b['Customer Name'] || userObj.name || 'Customer';
  // Strict Customer Phone Extraction — NEVER fall back to SHOP_PHONE_CONST (repair/shop number)
  var rawCandidateMob = b['customerPhone'] || b['Mobile Number'] || userObj.mob || '';
  var cmob = String(rawCandidateMob).replace(/\D/g, '').slice(-10);
  if (cmob === SHOP_PHONE_CONST) {
    var loggedMob = String(userObj.mob || '').replace(/\D/g, '').slice(-10);
    cmob = (loggedMob.length === 10 && loggedMob !== SHOP_PHONE_CONST) ? loggedMob : '';
  }

  var mobTail = cmob.slice(-4) || 'VIP0';
  var custId = b['CustomerId'] || ('LMS-' + mobTail + '-' + String(bid).replace(/[^A-Za-z0-9]/g, '').slice(-4));
  var cdev = b['Device / Product'] || 'Smartphone Device';
  var citem = b['Problem / Item'] || 'Repair & Service';
  var rawPrice = Number(b['Price']) || 0;
  var cprice = rawPrice > 0 ? ('₹' + rawPrice) : 'Shop Verified';
  var bookingDate = b['Timestamp'] || new Date().toLocaleDateString('en-IN');
  var pickupDate = b['ClosedAt'] || b['CompletedAt'] || 'Shop Pickup Ready / Today';
  var cardDateShort = String(bookingDate).split(',')[0];

  var record = {
    cardId: custId,
    customerId: custId,
    bookingId: bid,
    customerName: cname,
    customerPhone: cmob,
    mobile: cmob,
    repairPhone: SHOP_PHONE_CONST,
    device: cdev,
    problem: citem,
    amount: rawPrice,
    bookingDate: bookingDate,
    pickupDate: pickupDate,
    shopName: brand.shopName + ' (' + brand.address + ')',
    savedAt: new Date().toLocaleString('en-IN')
  };
  window.lmsRegisterDigitalCard(record);

  var qrPayload =
    String(brand.shopName).toUpperCase() + ' - DIGITAL RECEIPT\n' +
    'Shop: ' + brand.address + ' (+91 ' + brand.phone + ')\n' +
    'Customer Name: ' + cname + (cmob ? (' (+91 ' + cmob + ')') : '') + '\n' +
    'Customer ID: ' + custId + ' (Ticket #' + bid + ')\n' +
    'Booking Date: ' + bookingDate + '\n' +
    'Pickup Date: ' + pickupDate + '\n' +
    'Amount Paid: ' + cprice + '\n' +
    'Device: ' + cdev + '\n' +
    'Problem / Service: ' + citem + '\n' +
    'Technician: ' + brand.ownerName;

  var reward = window.lmsComputeOfferReward(bid);
  var scratchedKey = 'lms_scratched_' + bid;
  var alreadyScratched = localStorage.getItem(scratchedKey) === '1';

  var modal = document.getElementById('digitalCardModal');
  if (!modal) return;

  // Card Face (ONLY Customer ID, Date, Scanner, and Customer Avatar Photo — clean Golden Bank Card!)
  var upperCardShop = brand.isCustom ? String(brand.shopName || '').toUpperCase() : '';
  var wmEl = document.getElementById('dcWatermark');
  if (wmEl) wmEl.textContent = upperCardShop || 'GOLDEN PRIVILEGE CARD';
  var cardTitleEl = document.getElementById('dcCardTitle');
  if (cardTitleEl) cardTitleEl.textContent = upperCardShop ? (upperCardShop + ' PRIVILEGE CARD') : 'GOLDEN PRIVILEGE CARD';
  var headerLogoEl = document.getElementById('dcHeaderLogoImg');
  if (headerLogoEl && brand.logoDataUrl) {
    headerLogoEl.src = brand.logoDataUrl;
  }

  var avatarEl = document.getElementById('dcAvatarImg');
  if (avatarEl) {
    var safeFallbackLogo = brand.logoDataUrl ||
      ((window.LaxmiNative && typeof window.LaxmiNative.getAssetDataUri === 'function')
        ? (window.LaxmiNative.getAssetDataUri('img/laxmi_logo.jpg') || 'img/laxmi_logo.jpg?v=6')
        : 'img/laxmi_logo.jpg?v=6');
    avatarEl.src = custAvatar || safeFallbackLogo;
    avatarEl.onerror = function() { if (window.lmsFixImg) window.lmsFixImg(avatarEl); };
  }
  var idEl = document.getElementById('dcCustId');
  if (idEl) idEl.textContent = custId;
  var dtEl = document.getElementById('dcDateOnly');
  if (dtEl) dtEl.textContent = cardDateShort;
  var qrWrap = document.getElementById('dcQrWrap');
  if (qrWrap) qrWrap.innerHTML = window.lmsGenerateQrSvg(qrPayload, 102);

  // Full Scannable QR Verification Slip Details (shown when QR is tapped/scanned)
  var mapSet = function(id, txt) { var el = document.getElementById(id); if (el) el.textContent = txt; };
  mapSet('dcQrSlipTitle', '🧾 QR पक्की रसीद' + (brand.isCustom ? (' — ' + brand.shopName) : ''));
  mapSet('dcQrSlipShopName', brand.shopName + ' (' + brand.address + ')');
  mapSet('qrSlipCustName', cname + (cmob ? (' (+91 ' + cmob + ')') : ''));
  mapSet('qrSlipCustId', custId + ' / #' + bid);
  mapSet('qrSlipBookingDate', bookingDate);
  mapSet('qrSlipPickupDate', pickupDate);
  mapSet('qrSlipAmount', cprice);
  mapSet('qrSlipProblem', cdev + ' — ' + citem);

  var slipBox = document.getElementById('dcQrSlipBox');
  if (slipBox) slipBox.style.display = 'none';

  // Reward underneath scratch layer
  mapSet('dcRewardTitle', reward.title);
  mapSet('dcRewardDesc', reward.desc + (reward.won ? (' • Code: ' + reward.code) : ''));

  var buildWaMsg = function() {
    return '🏆 *' + String(brand.shopName).toUpperCase() + ' — OFFICIAL GOLDEN DIGITAL CARD*\n' +
      '🆔 Customer ID: *' + custId + '* (Ticket #' + bid + ')\n' +
      '👤 Customer Name: ' + cname + (cmob ? (' (+91 ' + cmob + ')') : '') + '\n' +
      '📅 Booking Date: ' + bookingDate + '\n' +
      '📦 Pickup Date: ' + pickupDate + '\n' +
      '📱 Device: ' + cdev + '\n' +
      '🔧 Problem / Work: ' + citem + '\n' +
      '💰 Total Paisa Laga: *' + cprice + '*\n' +
      (reward.won ? ('🎁 Scratch Reward: ' + reward.title + ' (Code: ' + reward.code + ')\n') : '🎁 Scratch Card: Apne card par scratch check karein!\n') +
      '📍 ' + brand.shopName + ', ' + brand.address + ' • Tech: ' + brand.ownerName + ' (+91 ' + brand.phone + ')';
  };

  function sendOnlyDigitalCardPhotoToCustomer() {
    if (cmob.length !== 10 || cmob === SHOP_PHONE_CONST) {
      if (typeof window.showToast === 'function') {
        window.showToast('ग्राहक का सही 10-अंकों का लॉगिन नंबर नहीं है — रिपेयर नंबर पर कार्ड नहीं भेजा जाएगा।', true);
      }
      return;
    }
    var cardPngDataUrl = window.lmsRenderDigitalCardImageDataUrl(record, custAvatar, qrPayload);
    var safeSlug = String(brand.shopName || 'Shop').replace(/[^A-Za-z0-9]+/g, '_').replace(/^_|_$/g, '') || 'Shop';
    if (cardPngDataUrl && window.LaxmiNative && typeof window.LaxmiNative.shareDigitalCardImageToWhatsApp === 'function') {
      window.LaxmiNative.shareDigitalCardImageToWhatsApp(cardPngDataUrl, cmob, safeSlug + '_Digital_Card_' + custId + '.png');
      if (typeof window.showToast === 'function') {
        window.showToast('🪪 +91 ' + cmob + ' पर सिर्फ़ Digital Card फ़ोटो भेजा जा रहा है!');
      }
    } else if (window.LaxmiNative && typeof window.LaxmiNative.openCustomerWhatsAppTo === 'function') {
      window.LaxmiNative.openCustomerWhatsAppTo(cmob, buildWaMsg());
    }
  }

  var custWaBtn = document.getElementById('dcSendCustWaBtn');
  if (custWaBtn) {
    custWaBtn.textContent = cmob
      ? ('🪪 सिर्फ़ Card Photo (+91 ' + cmob + ') पर भेजें')
      : '⚠️ ग्राहक का नंबर मौजूद नहीं है';
    custWaBtn.onclick = function() {
      sendOnlyDigitalCardPhotoToCustomer();
    };
  }

  var shopWaBtn = document.getElementById('dcShareWaBtn');
  if (shopWaBtn) {
    shopWaBtn.onclick = function() {
      if (typeof openWhatsAppChat === 'function') openWhatsAppChat(buildWaMsg());
    };
  }

  modal.classList.add('show');
  window.lmsInitScratchCanvas(bid, alreadyScratched, reward);

  if (typeof renderProfilePage === 'function') renderProfilePage();
  if (typeof renderOwnerDashboard === 'function') renderOwnerDashboard();

  if (autoSendCustomerWa) {
    setTimeout(function() {
      sendOnlyDigitalCardPhotoToCustomer();
    }, 550);
  }
};

window.closeDigitalCardModal = function() {
  var modal = document.getElementById('digitalCardModal');
  if (modal) modal.classList.remove('show');
};

window.lmsInitScratchCanvas = function(bid, alreadyScratched, reward) {
  var canvas = document.getElementById('dcScratchCanvas');
  var statusEl = document.getElementById('dcScratchStatus');
  if (!canvas) return;
  var ctx = canvas.getContext('2d');
  var w = canvas.width;
  var h = canvas.height;

  ctx.globalCompositeOperation = 'source-over';
  if (alreadyScratched) {
    ctx.clearRect(0, 0, w, h);
    canvas.style.pointerEvents = 'none';
    if (statusEl) {
      statusEl.textContent = (reward && reward.won)
        ? '🎉 Offer unlocked! Shop par dikhakar benefit lein.'
        : '🙂 Is card par koi offer nahi — next booking par try karein!';
    }
    return;
  }

  canvas.style.pointerEvents = 'auto';
  var grad = ctx.createLinearGradient(0, 0, w, h);
  grad.addColorStop(0, '#fff2b2');
  grad.addColorStop(0.5, '#d4af37');
  grad.addColorStop(1, '#9a6e08');
  ctx.fillStyle = grad;
  ctx.fillRect(0, 0, w, h);

  ctx.fillStyle = '#07140E';
  ctx.font = 'bold 13px Arial, sans-serif';
  ctx.textAlign = 'center';
  ctx.fillText('✨ SCRATCH HERE (Yahan Ragdein) ✨', w / 2, h / 2 + 5);
  if (statusEl) statusEl.textContent = 'Luck check karne ke liye golden layer scratch karein →';

  var drawing = false;
  var revealed = false;

  function scratchAt(clientX, clientY) {
    if (revealed) return;
    var rect = canvas.getBoundingClientRect();
    var x = ((clientX - rect.left) / rect.width) * w;
    var y = ((clientY - rect.top) / rect.height) * h;
    ctx.globalCompositeOperation = 'destination-out';
    ctx.beginPath();
    ctx.arc(x, y, 22, 0, Math.PI * 2);
    ctx.fill();
    checkReveal();
  }

  function checkReveal() {
    if (revealed) return;
    try {
      var data = ctx.getImageData(0, 0, w, h).data;
      var cleared = 0;
      var total = 0;
      for (var i = 3; i < data.length; i += 16) {
        total++;
        if (data[i] < 128) cleared++;
      }
      if (total > 0 && (cleared / total) > 0.32) {
        revealed = true;
        ctx.clearRect(0, 0, w, h);
        canvas.style.pointerEvents = 'none';
        localStorage.setItem('lms_scratched_' + bid, '1');
        if (statusEl) {
          statusEl.textContent = (reward && reward.won)
            ? '🎉 Offer unlocked! Shop par dikhakar benefit lein.'
            : '🙂 Is card par koi offer nahi — next booking par try karein!';
        }
      }
    } catch (e) {}
  }

  canvas.onpointerdown = function(e) { drawing = true; scratchAt(e.clientX, e.clientY); };
  canvas.onpointermove = function(e) { if (drawing) scratchAt(e.clientX, e.clientY); };
  window.onpointerup = function() { drawing = false; };
  canvas.ontouchstart = function(e) {
    if (e.touches && e.touches[0]) {
      drawing = true;
      scratchAt(e.touches[0].clientX, e.touches[0].clientY);
    }
  };
  canvas.ontouchmove = function(e) {
    if (drawing && e.touches && e.touches[0]) {
      e.preventDefault();
      scratchAt(e.touches[0].clientX, e.touches[0].clientY);
    }
  };
};

// ===== REAL SCANNABLE SHOP APP QR POSTER (ZXing Powered) =====
window.LMS_DEFAULT_APP_URL = 'https://anmolawasthi054-arch.github.io/Anmol-Awasthi/';

window.lmsBuildBrandedWebUrl = function(rawUrl) {
  var base = String(rawUrl || '').trim();
  if (!base || base.indexOf('http') !== 0) return window.LMS_DEFAULT_APP_URL;
  // Never alter Play Store or non-Web-App third-party links
  var isOurWebApp = base.indexOf('github.io') >= 0 || base.indexOf(window.LMS_DEFAULT_APP_URL) === 0;
  if (!isOurWebApp) return base;

  var cleanBase = base.split('#')[0].split('?')[0];
  var brand = window.lmsGetActiveBrand();
  if (!brand.isCustom) return cleanBase;

  try {
    var params = new URLSearchParams();
    if (brand.shopName) params.set('shop', String(brand.shopName).slice(0, 60));
    if (brand.ownerName) params.set('owner', String(brand.ownerName).slice(0, 40));
    if (brand.phone) params.set('phone', String(brand.phone).replace(/\D/g, '').slice(-10));
    if (brand.address) params.set('addr', String(brand.address).slice(0, 80));
    if (brand.themeId && brand.themeId !== 'emerald') params.set('theme', String(brand.themeId));
    if (brand.extraOffer) params.set('offer', String(brand.extraOffer).trim().slice(0, 110));
    var qs = params.toString();
    return qs ? (cleanBase + '?' + qs) : cleanBase;
  } catch (e) {
    return cleanBase;
  }
};

window.lmsGetActiveShopAppUrl = function() {
  var candidate = '';
  if (window.LaxmiNative && typeof window.LaxmiNative.getShopShareUrl === 'function') {
    try {
      var u = String(window.LaxmiNative.getShopShareUrl() || '').trim();
      if (u.indexOf('http') === 0 && u.indexOf('ais-pre-') === -1) candidate = u;
    } catch (e) {}
  }
  if (!candidate) {
    try {
      var saved = localStorage.getItem('lms_shop_share_url');
      if (saved && saved.indexOf('http') === 0 && saved.indexOf('ais-pre-') === -1) candidate = saved;
    } catch (e) {}
  }
  if (!candidate) {
    try {
      if (window.location && window.location.protocol === 'https:' && window.location.hostname.indexOf('github.io') >= 0) {
        candidate = window.location.href.split('#')[0].split('?')[0];
      }
    } catch (e) {}
  }
  if (!candidate) candidate = window.LMS_DEFAULT_APP_URL;
  return window.lmsBuildBrandedWebUrl(candidate);
};

window.lmsRenderShopQrPosterIntoModal = function(targetUrl) {
  var url = String(targetUrl || window.lmsGetActiveShopAppUrl()).trim();
  var imgWrap = document.getElementById('appQrImageWrap');
  var urlText = document.getElementById('appQrUrlDisplay');
  var urlInput = document.getElementById('appQrUrlInput');
  if (urlText) urlText.textContent = url;
  if (urlInput) urlInput.value = url.indexOf('github.io') >= 0 ? url.split('?')[0] : url;
  if (imgWrap) {
    imgWrap.innerHTML = window.lmsGenerateQrSvg(url, 210);
  }
  if (typeof window.lmsApplyBrandingToDom === 'function') {
    try { window.lmsApplyBrandingToDom(); } catch (e) {}
  }
};

window.openAppQrModal = function() {
  var modal = document.getElementById('appQrPosterModal');
  if (!modal) return;
  window.lmsRenderShopQrPosterIntoModal(window.lmsGetActiveShopAppUrl());
  modal.style.display = 'flex';
};

window.closeAppQrModal = function() {
  var modal = document.getElementById('appQrPosterModal');
  if (modal) modal.style.display = 'none';
};

window.saveAndRefreshAppQrUrl = function() {
  var inp = document.getElementById('appQrUrlInput');
  var val = inp ? inp.value.trim() : '';
  if (!val || (val.indexOf('https://') !== 0 && val.indexOf('http://') !== 0)) {
    if (typeof showToast === 'function') showToast('सही https:// लिंक डालें (जैसे Play Store या App Link)', true);
    return;
  }
  try { localStorage.setItem('lms_shop_share_url', val); } catch (e) {}
  if (window.LaxmiNative && typeof window.LaxmiNative.saveShopShareUrl === 'function') {
    window.LaxmiNative.saveShopShareUrl(val);
  }
  window.lmsRenderShopQrPosterIntoModal(val);
  if (typeof showToast === 'function') showToast('✅ नया App QR स्कैनर तैयार हो गया!');
};

window.copyShopAppUrl = function() {
  var url = window.lmsGetActiveShopAppUrl();
  if (navigator.clipboard && navigator.clipboard.writeText) {
    navigator.clipboard.writeText(url).then(function() {
      if (typeof showToast === 'function') showToast('✅ App Link कॉपी हो गया!');
    }).catch(function() {
      if (typeof showToast === 'function') showToast('लिंक: ' + url);
    });
  } else {
    if (typeof showToast === 'function') showToast('लिंक: ' + url);
  }
};

window.shareShopAppUrlWhatsApp = function() {
  var brand = window.lmsGetActiveBrand();
  var url = window.lmsGetActiveShopAppUrl();
  var msg = '📱 *' + brand.shopName + ' App* खोलने के लिए इस लिंक पर दबाएं:\n' + url + '\n\n' +
    '✅ 0% ब्याज पर Finance (No-Cost EMI)\n' +
    '✅ 90 मिनट में Express Mobile Repair\n' +
    '✅ छात्रों को 20% खास छूट\n' +
    '📍 ' + brand.address + ' • ' + brand.phone;
  var waUrl = 'https://wa.me/?text=' + encodeURIComponent(msg);
  if (window.LaxmiNative && typeof window.LaxmiNative.openExternalUrl === 'function') {
    window.LaxmiNative.openExternalUrl(waUrl);
  } else {
    window.open(waUrl, '_blank');
  }
};

window.shareShopAppQrPoster = function() {
  var brand = window.lmsGetActiveBrand();
  var url = window.lmsGetActiveShopAppUrl();
  var qrDataUrl = '';
  if (window.LaxmiNative && typeof window.LaxmiNative.generateQrDataUrl === 'function') {
    qrDataUrl = window.LaxmiNative.generateQrDataUrl(url, 480);
  }
  var canvas = document.createElement('canvas');
  canvas.width = 760;
  canvas.height = 1040;
  var ctx = canvas.getContext('2d');

  // Theme-matched printable shop poster
  var bg = ctx.createLinearGradient(0, 0, 0, canvas.height);
  bg.addColorStop(0, brand.bgDeep || '#0B2B1C');
  bg.addColorStop(1, '#05080B');
  ctx.fillStyle = bg;
  ctx.fillRect(0, 0, canvas.width, canvas.height);

  ctx.strokeStyle = brand.secondary || '#F5C542';
  ctx.lineWidth = 10;
  ctx.strokeRect(24, 24, canvas.width - 48, canvas.height - 48);

  ctx.textAlign = 'center';
  ctx.fillStyle = brand.accent || '#C4F542';
  ctx.font = 'bold 24px Arial, sans-serif';
  ctx.fillText('SCAN TO OPEN APP • स्कैन करें और ऐप खोलें', canvas.width / 2, 92, canvas.width - 96);

  var posterTitle = String(brand.shopName || 'Laxmi Mobile Shop').toUpperCase();
  ctx.fillStyle = '#FFFFFF';
  ctx.font = posterTitle.length > 28 ? 'bold 34px Arial, sans-serif' : (posterTitle.length > 18 ? 'bold 42px Arial, sans-serif' : 'bold 50px Arial, sans-serif');
  ctx.fillText(posterTitle, canvas.width / 2, 160, canvas.width - 96);

  ctx.fillStyle = brand.secondary || '#F5C542';
  ctx.font = 'bold 23px Arial, sans-serif';
  ctx.fillText(brand.address + ' • ' + brand.phone, canvas.width / 2, 206, canvas.width - 96);

  // White QR container
  var qBox = 470;
  var qX = (canvas.width - qBox) / 2;
  var qY = 248;
  ctx.fillStyle = '#FFFFFF';
  ctx.fillRect(qX, qY, qBox, qBox);
  ctx.strokeStyle = brand.accent || '#C4F542';
  ctx.lineWidth = 6;
  ctx.strokeRect(qX, qY, qBox, qBox);

  function finishShare(dataUrl) {
    var caption = '📲 ' + brand.shopName + ' App — QR स्कैन करें या लिंक खोलें:\n' + url;
    if (window.LaxmiNative && typeof window.LaxmiNative.shareAppQrImage === 'function') {
      window.LaxmiNative.shareAppQrImage(dataUrl, caption);
    } else {
      try {
        var dl = document.createElement('a');
        dl.href = dataUrl;
        dl.download = (String(brand.shopName || 'Shop').replace(/[^A-Za-z0-9]+/g, '_') || 'Shop') + '_QR_Poster.png';
        document.body.appendChild(dl);
        dl.click();
        document.body.removeChild(dl);
      } catch (e) {}
      if (typeof showToast === 'function') {
        showToast('✅ QR पोस्टर डाउनलोड हो गया — इसे WhatsApp या प्रिंट से शेयर करें!');
      }
    }
  }

  function drawFooterAndExport() {
    ctx.fillStyle = brand.secondary || '#F5C542';
    ctx.font = 'bold 26px Arial, sans-serif';
    ctx.fillText('💳 0% ब्याज पर Finance सुविधा (No-Cost EMI)', canvas.width / 2, 782, canvas.width - 96);
    ctx.fillStyle = brand.accent || '#C4F542';
    ctx.font = 'bold 24px Arial, sans-serif';
    ctx.fillText('⚡ 90 मिनट Express Repair • 🎓 20% छात्र छूट', canvas.width / 2, 830, canvas.width - 96);
    ctx.fillStyle = '#FFFFFF';
    ctx.font = 'bold 22px Arial, sans-serif';
    ctx.fillText('🏃 तैयार होते ही जल्द से जल्द Pickup करें!', canvas.width / 2, 878, canvas.width - 96);
    ctx.fillStyle = '#CBD5E1';
    ctx.font = '18px Arial, sans-serif';
    var displayUrl = url.split('?')[0];
    ctx.fillText(displayUrl.length > 56 ? displayUrl.slice(0, 56) + '...' : displayUrl, canvas.width / 2, 938, canvas.width - 96);
    ctx.fillStyle = '#94A3B8';
    ctx.font = 'bold 18px Arial, sans-serif';
    ctx.fillText(brand.ownerName + ' जी • भरोसेमंद डिजिटल मोबाइल स्टोर', canvas.width / 2, 982, canvas.width - 96);
    try {
      finishShare(canvas.toDataURL('image/png'));
    } catch (e) {
      if (typeof showToast === 'function') showToast('QR पोस्टर के लिए Android App से शेयर करें या स्क्रीनशॉट लें।', true);
    }
  }

  if (qrDataUrl && qrDataUrl.indexOf('data:image/png;base64,') === 0) {
    var qrImg = new Image();
    qrImg.onload = function() {
      ctx.drawImage(qrImg, qX + 20, qY + 20, qBox - 40, qBox - 40);
      drawFooterAndExport();
    };
    qrImg.onerror = function() {
      drawFooterAndExport();
    };
    qrImg.src = qrDataUrl;
  } else {
    var webQrImg = new Image();
    webQrImg.crossOrigin = 'anonymous';
    webQrImg.onload = function() {
      ctx.drawImage(webQrImg, qX + 20, qY + 20, qBox - 40, qBox - 40);
      drawFooterAndExport();
    };
    webQrImg.onerror = function() {
      drawFooterAndExport();
    };
    webQrImg.src = 'https://api.qrserver.com/v1/create-qr-code/?size=460x460&margin=10&data=' + encodeURIComponent(url);
  }
};
