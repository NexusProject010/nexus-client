const menuButton = document.querySelector('.menu-toggle');
const nav = document.querySelector('.nav');

menuButton?.addEventListener('click', () => {
  const isOpen = nav.classList.toggle('open');
  menuButton.setAttribute('aria-expanded', String(isOpen));
  menuButton.textContent = isOpen ? '✕' : '☰';
});

nav?.querySelectorAll('a').forEach(link => {
  link.addEventListener('click', () => {
    nav.classList.remove('open');
    menuButton?.setAttribute('aria-expanded', 'false');
    if (menuButton) menuButton.textContent = '☰';
  });
});

document.querySelectorAll('.faq-list details').forEach(item => {
  item.addEventListener('toggle', () => {
    const mark = item.querySelector('summary span');
    if (mark) mark.textContent = item.open ? '−' : '＋';
  });
});

const previews = {
  hud: ['Coordinates HUD', 'Player Status HUD', 'Active Effects HUD', 'Compass HUD'],
  visuals: ['Custom Crosshair', 'Hit Marker', 'Target HUD', 'Accent Color Theme'],
  quality: ['Low-End PC Preset', 'HUD Scale', 'Panel Opacity', 'Crosshair Size']
};
const previewContent = document.querySelector('.preview-content');
document.querySelectorAll('.show-tab').forEach(tab => {
  tab.addEventListener('click', () => {
    document.querySelectorAll('.show-tab').forEach(item => {
      item.classList.toggle('active', item === tab);
      item.setAttribute('aria-selected', String(item === tab));
    });
    const items = previews[tab.dataset.preview] || previews.hud;
    previewContent.innerHTML = items.map(label => '<div class="preview-row"><span>' + label + '</span><b class="toggle on"></b></div>').join('');
  });
});
