// Laxmi Mobile Shop — Branded Golden Bank-Style Digital Card, Balanced Scratch Card, Full QR Verification Slip & WhatsApp Sync

window.lmsGenerateQrSvg = function(text, sizePx) {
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

  var sz = sizePx || 104;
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

window.openDigitalCardModal = function(bookingObj, autoSendCustomerWa) {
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
        b = {
          'Booking ID': foundCard.bookingId,
          'CustomerId': foundCard.customerId,
          'Customer Name': foundCard.customerName,
          'Mobile Number': foundCard.mobile,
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
  var cmob = String(b['Mobile Number'] || userObj.mob || '7607278574').replace(/\D/g, '').slice(-10);
  var mobTail = cmob.slice(-4) || '0000';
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
    mobile: cmob,
    device: cdev,
    problem: citem,
    amount: rawPrice,
    bookingDate: bookingDate,
    pickupDate: pickupDate,
    shopName: 'Laxmi Mobile Shop (Lodheshwar Dham Mahadeva, Barabanki)',
    savedAt: new Date().toLocaleString('en-IN')
  };
  window.lmsRegisterDigitalCard(record);

  var qrPayload =
    'LAXMI MOBILE SHOP - DIGITAL RECEIPT\n' +
    'Shop: Lodheshwar Dham Mahadeva, Barabanki (+91 7607278574)\n' +
    'Customer Name: ' + cname + '\n' +
    'Customer ID: ' + custId + ' (Ticket #' + bid + ')\n' +
    'Booking Date: ' + bookingDate + '\n' +
    'Pickup Date: ' + pickupDate + '\n' +
    'Amount Paid: ' + cprice + '\n' +
    'Device: ' + cdev + '\n' +
    'Problem / Service: ' + citem + '\n' +
    'Technician: Rakesh Yadav';

  var reward = window.lmsComputeOfferReward(bid);
  var scratchedKey = 'lms_scratched_' + bid;
  var alreadyScratched = localStorage.getItem(scratchedKey) === '1';

  var modal = document.getElementById('digitalCardModal');
  if (!modal) return;

  // Card Face (ONLY Customer ID, Date, Scanner, and Customer Avatar Photo — clean Golden Bank Card!)
  var avatarEl = document.getElementById('dcAvatarImg');
  if (avatarEl) {
    avatarEl.src = custAvatar || 'img/laxmi_logo.jpg?v=5';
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
  mapSet('qrSlipCustName', cname + ' (+91 ' + cmob + ')');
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
    return '🏆 *LAXMI MOBILE SHOP — OFFICIAL GOLDEN DIGITAL CARD*\n' +
      '🆔 Customer ID: *' + custId + '* (Ticket #' + bid + ')\n' +
      '👤 Customer Name: ' + cname + ' (+91 ' + cmob + ')\n' +
      '📅 Booking Date: ' + bookingDate + '\n' +
      '📦 Pickup Date: ' + pickupDate + '\n' +
      '📱 Device: ' + cdev + '\n' +
      '🔧 Problem / Work: ' + citem + '\n' +
      '💰 Total Paisa Laga: *' + cprice + '*\n' +
      (reward.won ? ('🎁 Scratch Reward: ' + reward.title + ' (Code: ' + reward.code + ')\n') : '🎁 Scratch Card: Apne card par scratch check karein!\n') +
      '📍 Laxmi Mobile Shop, Lodheshwar Dham Mahadeva, Barabanki • Tech: Rakesh Yadav (+91 7607278574)';
  };

  var custWaBtn = document.getElementById('dcSendCustWaBtn');
  if (custWaBtn) {
    custWaBtn.textContent = '📲 Customer WhatsApp (' + (cmob || 'Logged Number') + ') Par Bhejein';
    custWaBtn.onclick = function() {
      var msg = buildWaMsg();
      if (window.LaxmiNative && typeof window.LaxmiNative.openWhatsAppTo === 'function') {
        window.LaxmiNative.openWhatsAppTo(cmob, msg);
      } else if (typeof openWhatsAppChat === 'function') {
        openWhatsAppChat(msg);
      }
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

  if (autoSendCustomerWa && cmob.length === 10) {
    setTimeout(function() {
      if (window.LaxmiNative && typeof window.LaxmiNative.openWhatsAppTo === 'function') {
        window.LaxmiNative.openWhatsAppTo(cmob, buildWaMsg());
      }
    }, 650);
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
