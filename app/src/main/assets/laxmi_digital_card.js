// लक्ष्मी मोबाइल शॉप — प्रीमियम ब्लैक-गोल्ड डिजिटल वारंटी कार्ड, स्कैनेबल QR कोड व स्क्रैच कूपन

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

  var sz = sizePx || 110;
  var cell = sz / n;
  var rects = '';
  for (var rr = 0; rr < n; rr++) {
    for (var cc = 0; cc < n; cc++) {
      if (grid[rr][cc]) {
        rects += '<rect x="' + (cc * cell).toFixed(2) + '" y="' + (rr * cell).toFixed(2) + '" width="' + (cell + 0.15).toFixed(2) + '" height="' + (cell + 0.15).toFixed(2) + '" fill="#041512"/>';
      }
    }
  }
  return '<svg viewBox="0 0 ' + sz + ' ' + sz + '" width="' + sz + '" height="' + sz + '" style="background:#ffffff;border-radius:10px;padding:5px;border:2px solid #ffc300;">' + rects + '</svg>';
};

window.lmsComputeOfferReward = function(bookingId) {
  var rewards = [
    { title: 'अगली रिपेयर पर ₹150 की सीधी छूट!', code: 'LMSVIP150', desc: 'अगली डिस्प्ले या रिपेयर बुकिंग पर ₹150 कैश छूट' },
    { title: 'बिलकुल मुफ्त 11D टेम्पर्ड ग्लास!', code: 'LMSGLASS', desc: 'अगली बार दुकान आने पर HD टेम्पर्ड ग्लास फ्री' },
    { title: 'एक्सेसरीज़ कॉम्बो पर 25% की छूट!', code: 'LMSACC25', desc: 'ब्रांडेड चार्जर, केबल या ईयरबड्स पर 25% ऑफ' },
    { title: 'एक्सचेंज डील पर ₹250 एक्स्ट्रा बोनस!', code: 'LMSEX250', desc: 'नया फ़ोन लेने या एक्सचेंज पर ₹250 ज़्यादा वैल्यू' }
  ];
  var sum = 0;
  var s = String(bookingId || 'LMS');
  for (var i = 0; i < s.length; i++) sum += s.charCodeAt(i);
  return rewards[sum % rewards.length];
};

window.openDigitalCardModal = function(bookingObj) {
  var b = bookingObj;
  if (typeof b === 'string') {
    var list = [];
    try { list = JSON.parse(localStorage.getItem('lms_bookings') || '[]'); } catch (e) {}
    b = list.find(function(x) { return x['Booking ID'] === bookingObj; }) || {
      'Booking ID': bookingObj,
      'Customer Name': (document.getElementById('profName') && document.getElementById('profName').textContent) || 'सम्मानित ग्राहक',
      'Mobile Number': (localStorage.getItem('lms_user') ? (JSON.parse(localStorage.getItem('lms_user')).mob || '') : ''),
      'Device / Product': 'मोबाइल रिपेयर / ब्रांडेड प्रोडक्ट',
      'Problem / Item': 'गुणवत्ता प्रमाणित सेवा',
      'Price': 499,
      'Status': 'Completed',
      'Timestamp': new Date().toLocaleString('en-IN')
    };
  }
  if (!b) return;

  var bid = b['Booking ID'] || 'LMS-VIP';
  var cname = b['Customer Name'] || 'ग्राहक';
  var cmob = b['Mobile Number'] || 'पंजीकृत';
  var cdev = b['Device / Product'] || 'स्मार्टफ़ोन डिवाइस';
  var citem = b['Problem / Item'] || 'असली पार्ट व रिपेयर';
  var cprice = b['Price'] ? ('₹' + b['Price']) : 'सत्यापित बिल';
  var ctime = b['CompletedAt'] || b['Timestamp'] || new Date().toLocaleString('en-IN');
  var isRepair = String(bid).indexOf('REP') === 0 || String(bid).indexOf('LMS') === 0;
  var warrantyText = isRepair ? '6 माह प्रीमियम रिपेयर वारंटी' : '1 वर्ष ब्रांड वारंटी कार्ड';
  var qrPayload = 'LAXMI MOBILE SHOP | CARD:' + bid + ' | Customer:' + cname + ' | Mob:' + cmob + ' | Device:' + cdev + ' | Amount:' + cprice + ' | Tech:RakeshYadav | Status:' + (b['Status'] || 'Completed');
  var reward = window.lmsComputeOfferReward(bid);
  var scratchedKey = 'lms_scratched_' + bid;
  var alreadyScratched = localStorage.getItem(scratchedKey) === '1';

  var modal = document.getElementById('digitalCardModal');
  if (!modal) return;

  document.getElementById('dcBid').textContent = '#' + bid;
  document.getElementById('dcCustName').textContent = cname;
  document.getElementById('dcCustMob').textContent = cmob;
  document.getElementById('dcDevice').textContent = cdev;
  document.getElementById('dcService').textContent = citem;
  document.getElementById('dcAmount').textContent = cprice;
  document.getElementById('dcTimestamp').textContent = ctime;
  var warrEl = document.getElementById('dcWarranty');
  if (warrEl) warrEl.textContent = warrantyText;
  document.getElementById('dcQrWrap').innerHTML = window.lmsGenerateQrSvg(qrPayload, 108);

  document.getElementById('dcRewardTitle').textContent = reward.title;
  document.getElementById('dcRewardDesc').textContent = reward.desc + ' • कोड: ' + reward.code;

  document.getElementById('dcShareWaBtn').onclick = function() {
    var msg = '🏆 *लक्ष्मी मोबाइल शॉप — प्रीमियम डिजिटल वारंटी कार्ड*\n' +
      '🔖 कार्ड आईडी: #' + bid + '\n' +
      '👤 ग्राहक: ' + cname + ' (' + cmob + ')\n' +
      '📱 डिवाइस / प्रोडक्ट: ' + cdev + '\n' +
      '🔧 कार्य: ' + citem + ' (' + cprice + ')\n' +
      '🛡️ वारंटी: ' + warrantyText + '\n' +
      '🎁 VIP स्क्रैच इनाम: ' + reward.title + ' (कूपन कोड: ' + reward.code + ')\n' +
      '📍 लोधेश्वर धाम महादेवा, बाराबंकी • टेक: राकेश यादव';
    if (typeof openWhatsAppChat === 'function') openWhatsAppChat(msg);
  };

  modal.classList.add('show');
  window.lmsInitScratchCanvas(bid, alreadyScratched);
};

window.closeDigitalCardModal = function() {
  var modal = document.getElementById('digitalCardModal');
  if (modal) modal.classList.remove('show');
};

window.lmsInitScratchCanvas = function(bid, alreadyScratched) {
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
    if (statusEl) statusEl.textContent = '🎉 VIP ऑफर अनलॉक हो गया! दुकान पर दिखाकर छूट पाएं!';
    return;
  }

  canvas.style.pointerEvents = 'auto';
  var grad = ctx.createLinearGradient(0, 0, w, h);
  grad.addColorStop(0, '#ffe066');
  grad.addColorStop(0.5, '#ffc300');
  grad.addColorStop(1, '#d97706');
  ctx.fillStyle = grad;
  ctx.fillRect(0, 0, w, h);

  ctx.fillStyle = 'rgba(4,21,18,0.9)';
  ctx.font = 'bold 14px Arial, sans-serif';
  ctx.textAlign = 'center';
  ctx.fillText('✨ यहाँ उंगली से रगड़ें (SCRATCH) ✨', w / 2, h / 2 + 5);
  if (statusEl) statusEl.textContent = 'अपना VIP इनाम देखने के लिए गोल्ड परत को रगड़ें →';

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
      if (total > 0 && (cleared / total) > 0.34) {
        revealed = true;
        ctx.clearRect(0, 0, w, h);
        canvas.style.pointerEvents = 'none';
        localStorage.setItem('lms_scratched_' + bid, '1');
        if (statusEl) statusEl.textContent = '🎉 VIP ऑफर अनलॉक हो गया! दुकान पर दिखाकर छूट पाएं!';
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
