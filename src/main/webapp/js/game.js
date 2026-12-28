const $ = id => document.getElementById(id);
let s = {stage: 0}, shown = '', shownScene = '', shownLoop = -1, picks = [], muted = false, audio, busy = false;

// Preload scene imagery for instant, flicker-free transitions and lamp toggling
['assets/death.jpg', 'assets/bedroom-off.jpg', 'assets/bedroom-on.jpg', 'assets/hallway.jpg'].forEach(src => {
  const img = new Image();
  img.src = src;
});

function beep(f) {
  if (muted) return;
  audio = audio || new AudioContext();
  const o = audio.createOscillator(), g = audio.createGain();
  o.frequency.value = f; g.gain.value = .05;
  o.connect(g).connect(audio.destination); o.start(); o.stop(audio.currentTime + .12);
}

async function call(action, value) {
  if (busy) return;
  busy = true;
  try {
    const options = action ? {method: 'POST', body: new URLSearchParams({action, value})} : {};
    const next = await (await fetch('game', options)).json();
    if (next.loop > s.loop) { beep(90); $('stage').className = 'flash'; setTimeout(() => $('stage').className = '', 800); }
    else if (action) beep(next.clues && next.clues.length > (s.clues || []).length ? 880 : 330);
    s = next; draw();
    const urgent = [1,3,4].includes(s.stage) && s.left <= 10;
    document.body.classList.toggle('urgent', urgent);
    if (urgent && !action) { beep(600); setTimeout(() => beep(600), 500); }
  } catch (e) { $('msg').textContent = 'Cannot reach the server. Check Tomcat.'; }
  busy = false;
}

// Percentage coordinates mapped to the 1344x756 (16:9) generated scenes
const BEDROOM_SPOTS = [
  {id: 'door',   l: 6.0,  t: 5.0,  w: 12.0, h: 86.0, label: 'Door'},
  {id: 'window', l: 29.8, t: 15.5, w: 15.5, h: 45.0, label: 'Window'},
  {id: 'shelf',  l: 51.0, t: 31.0, w: 18.5, h: 14.0, label: 'Shelf'},
  {id: 'pillow', l: 71.5, t: 53.0, w: 14.5, h: 12.0, label: 'Pillow'},
  {id: 'lamp',   l: 86.5, t: 30.0, w: 11.0, h: 60.5, label: 'Lamp'},
  {id: 'bin',    l: 23.8, t: 65.0, w: 6.7,  h: 14.0, label: 'Waste bin'},
  {id: 'mud',    l: 33.8, t: 83.8, w: 11.7, h: 13.8, label: 'Muddy footprint'}
];

const HALLWAY_SPOTS = [
  {id: 'Mira',   l: 4.8,  t: 22.5, w: 14.8, h: 60.5, label: 'Mira door', door: 'Mira'},
  {id: 'Victor', l: 30.0, t: 22.5, w: 14.8, h: 60.5, label: 'Victor door', door: 'Victor'},
  {id: 'Nina',   l: 55.2, t: 22.5, w: 14.8, h: 60.5, label: 'Nina door', door: 'Nina'},
  {id: 'latch',  l: 75.5, t: 18.0, w: 14.5, h: 42.0, label: 'Window latch'},
  {id: 'phone',  l: 90.2, t: 57.0, w: 8.8,  h: 9.5,  label: 'Old telephone'}
];

const hot = spot =>
  `<button type="button" class="hotspot" data-id="${spot.id}" aria-label="${spot.label}" ` +
  `style="left:${spot.l}%;top:${spot.t}%;width:${spot.w}%;height:${spot.h}%">` +
  (spot.door ? `<span class="door-label">${spot.door}</span>` : '') +
  `</button>`;

function sceneHtml(kind) {
  if (kind === 'bedroom') {
    return `<div class="scene${s.lamp ? ' lamp-on' : ''}">` +
      `<img class="scene-img scene-img-off" src="assets/bedroom-off.jpg" alt="Dark moonlit bedroom" draggable="false">` +
      `<img class="scene-img scene-img-on" src="assets/bedroom-on.jpg" alt="Bedroom illuminated by warm lamplight" draggable="false">` +
      `<div class="scratches" aria-hidden="true"></div>` +
      BEDROOM_SPOTS.map(hot).join('') +
      `</div>`;
  }
  if (kind === 'hallway') {
    return `<div class="scene">` +
      `<img class="scene-img" src="assets/hallway.jpg" alt="Vintage hallway with three doors, a window latch and an old telephone" draggable="false">` +
      `<div class="scratches" aria-hidden="true"></div>` +
      HALLWAY_SPOTS.map(hot).join('') +
      `</div>`;
  }
  if (kind === 'death') {
    return `<div class="scene">` +
      `<img class="scene-img" src="assets/death.jpg" alt="Dark bedroom with a gloved hand beside a clock showing 11:59" draggable="false">` +
      `<div class="scratches" aria-hidden="true"></div>` +
      `</div>`;
  }
  return '';
}

function renderScratches(loopCount) {
  const layer = $('stage').querySelector('.scratches');
  if (!layer) return;
  const count = Math.min(Math.max((loopCount || 1) - 1, 0), 40);
  let html = '';
  for (let i = 0; i < count; i++) {
    const left = 2.5 + i * 1.5 + Math.floor(i / 5) * 1.0;
    html += `<i class="scratch" style="left:${left}%"></i>`;
  }
  layer.innerHTML = html;
}

function draw() {
  $('hud').textContent = s.stage > 0 && s.stage < 5 ? `Loop ${s.loop}  ${s.stage == 2 ? 'Choose' : s.left + 's'}` : '';
  $('msg').textContent = s.message || 'Every 60 seconds the room forgets. You do not.';
  const goals = {
    1: `Goal: find 6 traces of your killer (${(s.clues || []).length}/6). Click things. Light helps.`,
    2: 'Goal: choose the two memories you will use to compare the guests.',
    3: 'Goal: click all three doors, the latch and the phone.',
    4: 'Goal: whose file matches your two memories? Stop them.'};
  $('goal').textContent = goals[s.stage] || '';
  const key = [s.loop, s.stage, s.message === undefined, s.lamp, (s.clues || []).length, picks.join()].join('|');
  if (key === shown) return;   // don't redraw while the player is typing
  shown = key;

  const sceneKind = {0: 'death', 9: 'death', 1: 'bedroom', 3: 'hallway', 4: 'bedroom'}[s.stage] || '';
  if (sceneKind !== shownScene) {
    $('stage').innerHTML = sceneHtml(sceneKind);
    shownScene = sceneKind;
    shownLoop = -1;
  }
  const activeScene = $('stage').querySelector('.scene');
  if (activeScene && sceneKind === 'bedroom') {
    activeScene.classList.toggle('lamp-on', !!s.lamp);
  }
  // one scratch on the wall for every loop already used
  if (s.loop !== shownLoop) {
    renderScratches(s.loop);
    shownLoop = s.loop;
  }

  $('book').innerHTML = (s.clues || []).map(c => `<div class="card ${picks.includes(c.id) ? 'on' : ''}" data-card="${c.id}"><b>${c.title}</b><br>${c.text}</div>`).join('');
  const pick = (id, label, list) => `<select id="${id}"><option value="">${label}</option>${list.map(v => `<option>${v}</option>`).join('')}</select> `;
  $('panel').innerHTML = s.stage == 0 ? '<h1>11:59</h1><input id="value" maxlength="30" placeholder="Your name"><button data-do="start">Begin</button><p><a href="leaderboard">Leaderboard</a></p>'
    : s.stage == 9 ? '<button data-do="wake">Send me back</button>'
    : s.stage == 2 ? `<p>Click two cards (${picks.length}/2)</p><button data-do="keep" ${picks.length == 2 ? '' : 'disabled'}>Carry these two</button>`
    : s.stage == 4 ? pick('w','Hide which weapon?',['opener','scarf','candlestick']) + pick('k','Who is the killer?',['Mira','Victor','Nina']) + pick('p','Wait at the...',['door','window','wardrobe']) + '<button data-do="stop">Face 11:59</button>'
    : s.stage == 5 ? `<h1>Survived in ${s.loop} loops</h1><a href="leaderboard">Leaderboard</a> <button data-do="again">Play again</button>` : '';
}

function use(e) {
  const t = e.target.closest('[data-id],[data-card],[data-do]');
  if (!t) return;
  const d = t.dataset;
  if (d.id) call('touch', d.id);
  else if (d.card && s.stage == 2) {
    const id = Number(d.card);
    picks = picks.includes(id) ? picks.filter(p => p !== id) : [...picks, id].slice(-2);
    draw();
  } else if (d.do === 'keep') call('keep', picks.join());
  else if (d.do === 'again') { s = {stage: 0}; picks = []; draw(); }
  else if (d.do === 'wake') call('wake', 'now');
  else if (d.do === 'stop') { const v = [$('w').value, $('k').value, $('p').value]; if (v.every(Boolean)) call('stop', v.join()); }
  else if (d.do) { if (d.do === 'start') picks = []; call(d.do, $('value').value); }
}

document.addEventListener('click', use);
document.addEventListener('keydown', e => {
  if ((e.key === 'Enter' || e.key === ' ') && e.target.dataset.id && e.target.tagName !== 'BUTTON') {
    e.preventDefault();
    use(e);
  }
});
$('mute').onclick = () => { muted = !muted; $('mute').textContent = muted ? 'Sound off' : 'Sound on'; };
setInterval(() => { if ([1,3,4].includes(s.stage)) call(); }, 1000);
call();
