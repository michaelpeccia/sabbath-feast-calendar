// Sabbath & Feast Days Calendar, version 0.15
// Home screen: Sabbath countdown and next appointed time. Feasts tab: the year's dates.
// The weekly Sabbath runs from sunset Friday to sunset Saturday by default; settings.dayStart
// can make days run sunrise to sunrise, or sunrise to sunset (daylight only).

(function () {
  const STORE_KEY = "sfc-location";
  const $ = (id) => document.getElementById(id);

  // ---- saved location (wrapped in try/catch so private mode never breaks the app)
  function loadLocation() {
    try {
      const raw = localStorage.getItem(STORE_KEY);
      return raw ? JSON.parse(raw) : null;
    } catch (e) { return null; }
  }
  function saveLocation(loc) {
    try { localStorage.setItem(STORE_KEY, JSON.stringify(loc)); } catch (e) { /* ignore */ }
  }

  // DEMO_LOCATION is set only by the shareable preview page; the real app starts with no location.
  let loc = loadLocation() || window.DEMO_LOCATION || null;

  // ---- find the current or next Sabbath (follows the chosen calendar)
  function findSabbath(now) {
    return Feasts.findSabbath(now, loc, settings);
  }

  // ---- formatting
  function pad(n) { return String(n).padStart(2, "0"); }

  function formatCountdown(ms) {
    const total = Math.max(0, Math.floor(ms / 1000));
    const d = Math.floor(total / 86400);
    const h = Math.floor((total % 86400) / 3600);
    const m = Math.floor((total % 3600) / 60);
    const s = total % 60;
    const clock = pad(h) + ":" + pad(m) + ":" + pad(s);
    return d > 0 ? d + "d " + clock : clock;
  }

  function formatWhen(date) {
    return date.toLocaleString(undefined, {
      weekday: "long", month: "short", day: "numeric",
      hour: "numeric", minute: "2-digit"
    });
  }

  // ---- render every second
  function tick() {
    if (!loc) return;
    const now = new Date();
    const sab = findSabbath(now);
    const card = $("countdown-card");

    if (!sab) {
      $("cd-label").textContent = "Sabbath times";
      $("cd-timer").textContent = "--:--:--";
      $("cd-when").textContent = "The sun does not rise or set at this location this week.";
      return;
    }

    const inSabbath = now >= sab.start;
    card.classList.toggle("in-sabbath", inSabbath);
    $("cd-label").textContent = inSabbath ? "Shabbat Shalom! Sabbath ends in" : "Sabbath begins in";
    $("cd-timer").textContent = formatCountdown((inSabbath ? sab.end : sab.start) - now);
    $("cd-when").textContent = "at " + (inSabbath ? W().end : W().start) + " " + formatWhen(inSabbath ? sab.end : sab.start);

    $("week-card").hidden = false;
    $("t-start").textContent = formatWhen(sab.start);
    $("t-end").textContent = formatWhen(sab.end);
  }

  function showLocation() {
    $("loc-status").textContent = loc
      ? "Using " + loc.lat.toFixed(4) + ", " + loc.lon.toFixed(4) + (loc.source ? " (" + loc.source + ")" : "")
      : "No location set.";
  }

  function setLocation(lat, lon, source) {
    loc = { lat, lon, source };
    saveLocation(loc);
    showLocation();
    tick();
    // Location changes refresh the feast dates too.
    viewYear = null;
    refreshAll();
  }

  // ---- buttons
  $("btn-gps").addEventListener("click", () => {
    if (!navigator.geolocation) {
      $("loc-status").textContent = "This browser can't read your location. Enter it by hand.";
      return;
    }
    $("loc-status").textContent = "Finding your location...";
    navigator.geolocation.getCurrentPosition(
      (pos) => setLocation(pos.coords.latitude, pos.coords.longitude, "GPS"),
      () => { $("loc-status").textContent = "Couldn't get your location. Enter it by hand."; },
      { enableHighAccuracy: false, timeout: 15000 }
    );
  });

  $("btn-save").addEventListener("click", () => {
    const lat = parseFloat($("in-lat").value);
    const lon = parseFloat($("in-lon").value);
    if (isNaN(lat) || isNaN(lon) || Math.abs(lat) > 90 || Math.abs(lon) > 180) {
      $("loc-status").textContent = "Check the numbers. West longitudes are negative.";
      return;
    }
    setLocation(lat, lon, "entered");
  });

  // ---- calendar settings
  const SETTINGS_KEY = "sfc-settings";
  let settings = { method: "sighted", sight: "jerusalem", yearStart: "equinox", sightings: {}, aviv: {}, fatherName: "YHWH", sonName: "Yahshua", palette: "midnight", widgetTheme: "match" };
  try {
    const raw = localStorage.getItem(SETTINGS_KEY);
    if (raw) settings = Object.assign(settings, JSON.parse(raw));
  } catch (e) { /* ignore */ }
  function saveSettings() {
    try { localStorage.setItem(SETTINGS_KEY, JSON.stringify(settings)); } catch (e) { /* ignore */ }
  }


  // ---- appearance: app colors
  const PALETTES = [
    { id: "midnight", name: "Midnight", bg: "#120f2b", accent: "#e3c27a" },
    { id: "parchment", name: "Parchment", bg: "#f5efe2", accent: "#8a5d0b" },
    { id: "royal", name: "Royal Blue", bg: "#0a1830", accent: "#ecc76b" },
    { id: "olive", name: "Olive & Gold", bg: "#15180e", accent: "#dcb75c" },
    { id: "black", name: "Black & Gold", bg: "#000000", accent: "#e2ba52" }
  ];

  function applyPalette() {
    const id = settings.palette || "midnight";
    if (id === "midnight") delete document.documentElement.dataset.palette;
    else document.documentElement.dataset.palette = id;
    const pal = PALETTES.find((x) => x.id === id) || PALETTES[0];
    const meta = document.querySelector('meta[name="theme-color"]');
    if (meta) meta.setAttribute("content", pal.bg);
  }

  function renderSwatches() {
    $("swatches").innerHTML = PALETTES.map((pal) =>
      '<button type="button" class="swatch" data-palette="' + pal.id + '" aria-pressed="' + (pal.id === (settings.palette || "midnight")) + '">' +
      '<span class="swatch-dot" style="background:linear-gradient(135deg,' + pal.bg + ' 50%,' + pal.accent + ' 50%)"></span>' +
      pal.name + "</button>"
    ).join("");
  }

  $("swatches").addEventListener("click", (e) => {
    const b = e.target.closest("button[data-palette]");
    if (!b) return;
    settings.palette = b.dataset.palette;
    saveSettings(); applyPalette(); renderSwatches();
    if (window.Reminders) Reminders.refresh(); // the widget may follow the app colors
  });
  $("sel-widget-theme").addEventListener("change", (e) => {
    settings.widgetTheme = e.target.value;
    saveSettings();
    if (window.Reminders) Reminders.refresh();
  });

  // The widget look screen is part of the Android app; it stays hidden in a browser.
  const widgetBridge = window.Capacitor && Capacitor.isNativePlatform && Capacitor.isNativePlatform() &&
    Capacitor.Plugins && Capacitor.Plugins.WidgetBridge;
  if (widgetBridge && widgetBridge.customize) {
    $("btn-widget-look").hidden = $("widget-look-note").hidden = false;
    $("btn-widget-look").addEventListener("click", () => { Promise.resolve(widgetBridge.customize()).catch(() => {}); });
  }

  applyPalette();
  renderSwatches();
  $("sel-widget-theme").value = settings.widgetTheme || "match";

  // "sunset" or "sunrise" for the start and end of a day, from the day-start setting.
  function W() { return Feasts.edgeWords(settings); }
  function cap1(w) { return w.charAt(0).toUpperCase() + w.slice(1); }

  function shortDay(date) {
    return date.toLocaleString(undefined, { weekday: "short", month: "short", day: "numeric" });
  }
  function shortTime(date) {
    return date.toLocaleString(undefined, { hour: "numeric", minute: "2-digit" });
  }
  function spanText(f) {
    return cap1(W().start) + " " + shortDay(new Date(f.start)) + " to " + W().end + " " + shortDay(new Date(f.end));
  }
  function expectedTag(isExpected) {
    return isExpected ? '<span class="tag">expected</span>' : "";
  }

  // Swap in the user's chosen names (the World English Bible uses "Yahweh").
  function withNames(text) {
    const father = settings.fatherName || "YHWH";
    if (father === "LORD") {
      // Traditional style: "the LORD", capitalized at the start of a sentence.
      text = text
        .replace(/(^|[.!?]\s+|[“‘"]\s*)Yahweh/g, "$1The LORD")
        .replace(/Yahweh/g, "the LORD");
    }
    return text.replace(/Yahweh/g, father)
               .replace(/\{Son\}/g, settings.sonName || "Yahshua");
  }

  // ---- home: next appointed time
  function renderNextFeast() {
    if (!loc) return;
    const now = new Date();
    const f = Feasts.nextFeast(now, loc, settings);
    const box = $("next-feast");
    if (!f) { box.innerHTML = '<p class="muted">No feast dates found.</p>'; return; }

    let line;
    if (f.start <= now) {
      line = "Happening now. Ends at " + W().end + " " + shortDay(f.end) + ", " + shortTime(f.end);
    } else {
      const days = Math.ceil((f.start - now) / 86400000);
      line = "Begins at " + W().start + " " + shortDay(f.start) + ", " + shortTime(f.start) +
             " (" + (days === 1 ? "1 day" : days + " days") + ")";
    }
    box.dataset.page = f.key;
    box.innerHTML =
      '<p class="big-name">' + f.name + expectedTag(f.expected) + "</p>" +
      '<p class="when">' + line + "</p>" +
      '<p class="daylabel muted">' + f.dayLabel + " &middot; " + f.ref + "</p>" +
      '<p class="more">Tap to read what Scripture says</p>';
  }

  // ---- home: new moon watch (sighted moon only)
  function renderWatch() {
    const card = $("watch-card");
    if (!loc) { card.hidden = true; return; }
    const due = Feasts.sightingDue(new Date(), loc, settings);
    if (!due) { card.hidden = true; return; }
    card.hidden = false;
    const from = settings.sight === "local" ? "from your location" : "from Jerusalem";
    $("watch-text").textContent = due.when === "tonight"
      ? "The crescent for month " + due.n + " is expected " + from + " at sunset tonight. Was it seen?"
      : "The crescent for month " + due.n + " was expected " + from + " at sunset last night. Was it seen?";
    $("watch-seen").dataset.key = due.key;
    $("watch-not").dataset.key = due.key;
  }

  // ---- sighting and aviv changes
  function changeSighting(key, action) {
    settings.sightings = settings.sightings || {};
    const cur = settings.sightings[key] || { shift: 0, confirmed: false };
    if (action === "seen") cur.confirmed = true;
    if (action === "later") { cur.shift = Math.min(2, (cur.shift || 0) + 1); cur.confirmed = false; }
    if (action === "earlier") { cur.shift = Math.max(-1, (cur.shift || 0) - 1); cur.confirmed = true; }
    if (action === "reset") { delete settings.sightings[key]; }
    else settings.sightings[key] = cur;
    saveSettings();
    refreshAll();
  }

  function changeAviv(gYear, action) {
    settings.aviv = settings.aviv || {};
    if (action === "reset") delete settings.aviv[gYear];
    else settings.aviv[gYear] = action; // "confirmed" or "next"
    saveSettings();
    refreshAll();
  }

  // ---- feasts tab
  let viewYear = null;

  function renderFeastList() {
    if (!loc) {
      $("feast-list").innerHTML = '<p class="muted center">Set your location on the Home tab first.</p>';
      $("aviv-card").hidden = true;
      return;
    }
    const now = new Date();
    if (viewYear === null) {
      // Open on the year that holds the next appointed time.
      const next = Feasts.nextFeast(now, loc, settings);
      viewYear = next ? next.gYear : now.getFullYear();
    }
    const yr = Feasts.buildYear(viewYear, loc, settings);
    if (!yr) { $("feast-list").innerHTML = '<p class="muted center">No dates for this year.</p>'; return; }

    $("yr-title").textContent = "Appointed times " + viewYear + " to " + (viewYear + 1);
    let note = "";
    if (yr.expected) note = "Dates marked expected are calculated. Confirm them below as reports come in.";
    if (yr.family === "solar") {
      note = "Year begins at " + W().start + " " + shortDay(W().start === "sunset" ? new Date(yr.yearStartDate.getTime() - 86400000) : yr.yearStartDate) + ". 364 days, months of 30, 30 and 31 days.";
      if (yr.extraDays === 7) note += " A leap week comes after this year.";
      else if (yr.extraDays > 0) note += " " + yr.extraDays + " day" + (yr.extraDays > 1 ? "s" : "") + " outside the count come after this year.";
      if (yr.customStart === "estimated") note += " Day 1 for this year is estimated 364 days from your " + yr.estimatedFrom + " date. Set this year's Day 1 in the calendar settings above.";
      if (yr.customStart === "none") note = "Enter your Day 1 date in the calendar settings above. Until then this uses the first Wednesday on or after the equinox. " + note;
    }
    if (yr.equinoxDate) note += (note ? " " : "") + "Spring equinox used: " +
      (yr.equinoxEqual ? "equal day and night, " : "astronomical, ") + shortDay(yr.equinoxDate) + ".";
    if (yr.family === "rabbinic") note = "The calculated Hebrew calendar. Firstfruits uses the rabbinic count (16 Nisan).";
    $("yr-note").textContent = note;

    // Aviv card
    const av = $("aviv-card");
    av.hidden = !yr.avivMode;
    if (yr.avivMode) {
      const m1 = yr.months[0];
      let status;
      if (yr.avivState === "confirmed") status = "Aviv confirmed. Month 1 begins at " + W().start + " " + shortDay(m1.start) + ".";
      else if (yr.avivState === "next") status = "Not aviv, so month 1 moved a month later. It begins at " + W().start + " " + shortDay(m1.start) + ".";
      else status = "Month 1 is expected to begin at " + W().start + " " + shortDay(m1.start) + ". Confirm once the barley reports are in.";
      $("aviv-status").textContent = status;
      $("aviv-buttons").innerHTML = yr.avivState
        ? '<button type="button" class="pill" data-aviv="reset">Undo</button>'
        : '<button type="button" class="pill" data-aviv="confirmed">Aviv confirmed</button>' +
          '<button type="button" class="pill" data-aviv="next">Not aviv: a month later</button>';
    }

    $("feast-list").innerHTML = yr.feasts.map((f) => {
      const cls = f.end <= now ? "past" : (f.start <= now ? "now" : "");
      return '<section class="card feast ' + cls + '" data-page="' + f.key + '">' +
        '<div class="feast-head"><h3>' + f.name + expectedTag(f.expected) + "</h3>" +
        '<span class="ref">' + f.ref + "</span></div>" +
        '<p class="span">' + spanText(f) + "</p>" +
        '<p class="daylabel">' + f.dayLabel + "</p>" +
        '<p class="more">Read the Scripture</p></section>';
    }).join("");

    // Months, with sighting buttons for the sighted moon
    const sighted = yr.sightable === true;
    $("months-hint").hidden = !sighted;
    $("month-list").innerHTML = yr.months.map((m) => {
      let note = "";
      if (m.shift) note += " (moved " + (m.shift > 0 ? "+" : "") + m.shift + " day" + (Math.abs(m.shift) > 1 ? "s" : "") + ")";
      const buttons = !sighted ? "" :
        '<div class="pills">' +
          (m.confirmed ? "" : '<button type="button" class="pill" data-key="' + m.key + '" data-act="seen">Seen</button>') +
          '<button type="button" class="pill" data-key="' + m.key + '" data-act="later">Not seen: +1 day</button>' +
          '<button type="button" class="pill" data-key="' + m.key + '" data-act="earlier">Seen a day earlier</button>' +
          ((m.shift || m.confirmed) ? '<button type="button" class="pill" data-key="' + m.key + '" data-act="reset">Reset</button>' : "") +
        "</div>";
      return "<li><span>Month " + m.n + (m.label ? " (" + m.label + ")" : "") + ": begins at " + W().start + " " + shortDay(m.start) + note + "</span>" +
        (sighted ? (m.confirmed ? ' <span class="tag ok">sighted</span>' : expectedTag(true)) : "") +
        buttons + "</li>";
    }).join("");
  }

  function refreshAll() {
    renderFeastList();
    renderNextFeast();
    renderWatch();
    updateSabbathButton();
    if (window.Reminders) Reminders.refresh();
  }

  const METHOD_NOTES = {
    sighted: "Months begin with the first visible crescent. Weekly Sabbath on the seventh day (Saturday).",
    conjunction: "Months begin after the astronomical new moon. Weekly Sabbath on Saturday.",
    full: "Months begin after the full moon. Weekly Sabbath on Saturday.",
    lunar: "Months begin with the new moon. The weekly Sabbath falls on days 8, 15, 22 and 29 of each month, so it moves through the week.",
    enoch: "364-day year from 1 Enoch 72 to 82, four seasons of 91 days. Choose how the year starts, or enter your own Day 1.",
    qumran: "The 364-day priestly calendar of the Dead Sea Scrolls. The year starts on a Wednesday, the fourth day, when the lights were made.",
    zadok: "The Qumran calendar kept on a 6-year priestly cycle, with a leap week at the start of each cycle (most recently March 19, 2025).",
    rabbinic: "The fixed Hebrew calendar used by most Jewish congregations, matching published Jewish calendars."
  };

  function syncSettingsUI() {
    const m = settings.method || "sighted";
    const isMoon = ["sighted", "conjunction", "full", "lunar"].indexOf(m) >= 0;
    const lunarStart = settings.lunarStart || "sighted";
    $("sel-method").value = m;
    $("method-note").textContent = METHOD_NOTES[m] || "";
    $("sel-sight").value = settings.sight;
    $("sel-equinox").value = settings.equinoxBy || "astro";
    $("equinox-wrap").hidden = m === "rabbinic" || m === "zadok" || (m === "enoch" && settings.enochStart === "wedBeforeEqual");
    $("sel-yearstart").value = settings.yearStart || "equinox";
    $("sel-lunarstart").value = lunarStart;
    $("sel-enochstart").value = settings.enochStart || "wed";
    $("sel-qumranstart").value = settings.qumranStart || "wedBefore";
    $("sight-wrap").hidden = !(m === "sighted" || (m === "lunar" && lunarStart === "sighted"));
    $("yearstart-wrap").hidden = !isMoon;
    $("lunarstart-wrap").hidden = m !== "lunar";
    $("enochstart-wrap").hidden = m !== "enoch";
    $("enochday1-wrap").hidden = !(m === "enoch" && settings.enochStart === "custom");
    renderEnochDays();
    $("qumranstart-wrap").hidden = m !== "qumran";
    $("sel-daystart").value = settings.dayStart || "sunset";
    $("sel-father").value = settings.fatherName || "YHWH";
    $("sel-son").value = settings.sonName || "Yahshua";
  }

  $("sel-method").addEventListener("change", (e) => {
    settings.method = e.target.value;
    saveSettings(); syncSettingsUI(); viewYear = null; refreshAll(); tick();
  });
  $("sel-equinox").addEventListener("change", (e) => {
    settings.equinoxBy = e.target.value;
    saveSettings(); viewYear = null; refreshAll(); tick();
  });
  $("sel-daystart").addEventListener("change", (e) => {
    settings.dayStart = e.target.value;
    saveSettings(); refreshAll(); tick();
  });
  $("sel-sight").addEventListener("change", (e) => {
    settings.sight = e.target.value;
    saveSettings(); viewYear = null; refreshAll();
  });
  $("sel-yearstart").addEventListener("change", (e) => {
    settings.yearStart = e.target.value;
    saveSettings(); viewYear = null; refreshAll();
  });
  // ---- Enoch: the user's own Day 1 for each year
  function renderEnochDays() {
    const map = settings.enochDay1 || {};
    const years = Object.keys(map).sort();
    $("enochday1-list").innerHTML = years.map((y) => {
      const p = map[y].split("-");
      const d = new Date(+p[0], +p[1] - 1, +p[2]);
      return "<li>" + y + ": Day 1 is " + d.toLocaleDateString(undefined, { weekday: "long", month: "long", day: "numeric", year: "numeric" }) +
        ' <button type="button" class="pill" data-day1="' + y + '">Remove</button></li>';
    }).join("") || '<li class="muted">No Day 1 saved yet.</li>';
  }
  $("btn-enochday1").addEventListener("click", () => {
    const v = $("in-enochday1").value; // yyyy-mm-dd
    if (!/^\d{4}-\d{2}-\d{2}$/.test(v)) return;
    const month = +v.slice(5, 7);
    if (month < 2 || month > 5) { $("enochday1-msg").textContent = "Day 1 should fall between February and May, near the spring equinox."; return; }
    $("enochday1-msg").textContent = "";
    settings.enochDay1 = settings.enochDay1 || {};
    settings.enochDay1[v.slice(0, 4)] = v;
    $("in-enochday1").value = "";
    saveSettings(); syncSettingsUI(); viewYear = null; refreshAll(); tick();
  });
  $("enochday1-list").addEventListener("click", (e) => {
    const y = e.target.dataset && e.target.dataset.day1;
    if (!y || !settings.enochDay1) return;
    delete settings.enochDay1[y];
    saveSettings(); syncSettingsUI(); viewYear = null; refreshAll(); tick();
  });

  [["sel-lunarstart", "lunarStart"], ["sel-enochstart", "enochStart"], ["sel-qumranstart", "qumranStart"]].forEach(([id, key]) => {
    $(id).addEventListener("change", (e) => {
      settings[key] = e.target.value;
      saveSettings(); syncSettingsUI(); viewYear = null; refreshAll(); tick();
    });
  });
  $("yr-prev").addEventListener("click", () => { if (viewYear !== null) { viewYear--; renderFeastList(); } });
  $("yr-next").addEventListener("click", () => { if (viewYear !== null) { viewYear++; renderFeastList(); } });

  // Buttons inside lists (added after the page loads)
  $("month-list").addEventListener("click", (e) => {
    const b = e.target.closest("button[data-act]");
    if (b) changeSighting(b.dataset.key, b.dataset.act);
  });
  $("aviv-buttons").addEventListener("click", (e) => {
    const b = e.target.closest("button[data-aviv]");
    if (b && viewYear !== null) changeAviv(viewYear, b.dataset.aviv);
  });
  $("watch-seen").addEventListener("click", (e) => changeSighting(e.target.dataset.key, "seen"));
  $("watch-not").addEventListener("click", (e) => changeSighting(e.target.dataset.key, "later"));


  // ---- feast and Sabbath pages
  let currentView = "home";
  let returnView = "home";

  function showView(name) {
    document.querySelectorAll(".view").forEach((v) => { v.hidden = v.id !== "view-" + name; });
    document.querySelectorAll(".tab").forEach((b) => b.classList.toggle("active", b.dataset.view === name));
    if (name !== "page") currentView = name;
    window.scrollTo(0, 0);
  }

  function openPage(key) {
    const c = window.CONTENT && window.CONTENT[key];
    if (!c) return;
    returnView = currentView;
    $("page-title").textContent = c.name;

    // This year's dates for the feast, when we have a location
    let dates = "";
    const now = new Date();
    let gy = now.getFullYear();
    if (key === "sabbath") {
      dates = "Every seventh day, from " + W().start + " to " + W().end + ".";
    } else if (loc) {
      gy = viewYear !== null ? viewYear : (Feasts.nextFeast(now, loc, settings) || { gYear: gy }).gYear;
      const yr = Feasts.buildYear(gy, loc, settings);
      const f = yr && yr.feasts.find((x) => x.key === key);
      if (f) dates = spanText(f) + (f.expected ? " (expected)" : "") + " · " + f.dayLabel;
    }
    $("page-dates").textContent = dates;

    pageKey = key;
    pageOcc = key === "sabbath" ? sabbathOcc() : "y" + gy;
    renderChecklist();

    $("page-instructs").innerHTML = c.instructs.map((i) =>
      "<li>" + withNames(i.text) + '<span class="ref">' + i.ref + "</span></li>"
    ).join("");

    $("page-passages").innerHTML = c.passages.map((p) =>
      '<section class="card passage"><h3>' + p.ref + "</h3><p>" +
      p.verses.map((v) => "<sup>" + v.v + "</sup>" + withNames(v.t)).join(" ") +
      "</p></section>"
    ).join("");

    showView("page");
  }

  // ---- prep checklists
  let pageKey = null;
  let pageOcc = null;

  // This week's Sabbath, so the Sabbath list starts fresh each week.
  function sabbathOcc() {
    const sab = loc ? findSabbath(new Date()) : null;
    const d = sab ? sab.start : new Date();
    return "w" + d.getFullYear() + "-" + (d.getMonth() + 1) + "-" + d.getDate();
  }

  function escapeHtml(t) {
    return t.replace(/[&<>"]/g, (ch) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;" }[ch]));
  }

  function renderChecklist() {
    const card = $("check-card");
    if (!pageKey || !Checklists.has(pageKey)) { card.hidden = true; return; }
    card.hidden = false;
    const items = Checklists.get(pageKey, pageOcc);
    const doneCount = items.filter((i) => i.done).length;
    $("check-note").textContent = (pageKey === "sabbath" ? "For this week's Sabbath. " : "For this year. ") +
      doneCount + " of " + items.length + " done.";
    $("check-list").innerHTML = items.map((i) =>
      '<li class="' + (i.done ? "done" : "") + '">' +
      '<label><input type="checkbox" data-check="' + i.id + '"' + (i.done ? " checked" : "") + ">" +
      "<span>" + escapeHtml(withNames(i.text)) + "</span></label>" +
      '<button type="button" class="x" data-remove="' + i.id + '" aria-label="Remove">&times;</button></li>'
    ).join("");
  }

  function updateSabbathButton() {
    const items = Checklists.get("sabbath", sabbathOcc());
    const done = items.filter((i) => i.done).length;
    $("sabbath-btn").textContent = "Sabbath prep (" + done + " of " + items.length + ") and Scripture";
  }

  $("check-list").addEventListener("change", (e) => {
    const box = e.target.closest("input[data-check]");
    if (!box) return;
    Checklists.toggle(pageKey, pageOcc, box.dataset.check);
    renderChecklist(); updateSabbathButton();
  });
  $("check-list").addEventListener("click", (e) => {
    const b = e.target.closest("button[data-remove]");
    if (!b) return;
    Checklists.remove(pageKey, b.dataset.remove);
    renderChecklist(); updateSabbathButton();
  });
  function addItem() {
    Checklists.add(pageKey, $("check-input").value);
    $("check-input").value = "";
    renderChecklist(); updateSabbathButton();
  }
  $("check-add").addEventListener("click", addItem);
  $("check-input").addEventListener("keydown", (e) => { if (e.key === "Enter") addItem(); });
  // Two-tap reset (pop-up confirms are not shown everywhere).
  let resetArmed = null;
  $("check-reset").addEventListener("click", () => {
    const btn = $("check-reset");
    if (!resetArmed) {
      btn.textContent = "Tap again to put back the starter list (your own items will be removed)";
      resetArmed = setTimeout(() => { resetArmed = null; btn.textContent = "Reset to the starter list"; }, 4000);
      return;
    }
    clearTimeout(resetArmed); resetArmed = null;
    btn.textContent = "Reset to the starter list";
    Checklists.reset(pageKey);
    renderChecklist(); updateSabbathButton();
  });

  document.addEventListener("click", (e) => {
    if (e.target.closest("button[data-act], button[data-aviv], #check-card")) return;
    const el = e.target.closest("[data-page]");
    if (el && el.dataset.page) openPage(el.dataset.page);
  });
  $("page-back").addEventListener("click", () => {
    showView(returnView);
    if (returnView === "feasts") renderFeastList();
  });

  // ---- names
  $("sel-father").addEventListener("change", (e) => { settings.fatherName = e.target.value; saveSettings(); });
  $("sel-son").addEventListener("change", (e) => { settings.sonName = e.target.value; saveSettings(); });

  // ---- tabs
  document.querySelectorAll(".tab").forEach((btn) => {
    btn.addEventListener("click", () => {
      showView(btn.dataset.view);
      if (btn.dataset.view === "feasts") renderFeastList();
    });
  });

  syncSettingsUI();
  // Free trial first, so reminders know whether the app is locked.
  if (window.Trial) Trial.init({ onChange: () => { if (window.Reminders) Reminders.refresh(); } });
  if (window.Reminders) {
    Reminders.init({ getLoc: () => loc, getSettings: () => settings, saveSettings });
    // Coming back to the app refreshes reminders and the widget.
    document.addEventListener("visibilitychange", () => { if (!document.hidden) Reminders.refresh(); });
  }
  showLocation();
  tick();
  renderNextFeast();
  renderWatch();
  updateSabbathButton();
  setInterval(tick, 1000);
  setInterval(() => { renderNextFeast(); renderWatch(); updateSabbathButton(); }, 60000);
})();
