/** The HTML/CSS/JS of the website, served by WebServer at "/". */
public class WebPage {

    public static final String HTML = """
<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>DNS Lookup Simulator</title>
<style>
:root{
  --bg:#070d18;--bg2:#0d1628;--card:rgba(20,30,50,.88);--panel:#0c1424;
  --line:#23334f;--line2:#31466b;--txt:#eaf1fb;--mut:#8da2c0;
  --acc:#38bdf8;--ok:#22c55e;--warn:#f59e0b;--bad:#ef4444;--purp:#a78bfa;
}
*{box-sizing:border-box}
body{
  margin:0;
  font-family:system-ui,-apple-system,"Segoe UI",Roboto,sans-serif;
  color:var(--txt);
  background:
    radial-gradient(900px 420px at 50% -120px,rgba(56,189,248,.16),transparent 70%),
    radial-gradient(700px 360px at 85% 15%,rgba(167,139,250,.10),transparent 70%),
    linear-gradient(180deg,var(--bg) 0%,var(--bg2) 100%);
  min-height:100vh;
}
header{padding:26px 20px 10px;text-align:center}
.pill-top{
  display:inline-flex;align-items:center;gap:8px;
  padding:5px 12px;border-radius:99px;font-size:12px;font-weight:600;
  background:rgba(56,189,248,.10);border:1px solid rgba(56,189,248,.28);color:var(--acc);
  margin-bottom:10px;
}
.dot-live{width:7px;height:7px;border-radius:50%;background:var(--ok);box-shadow:0 0 8px var(--ok)}
h1{margin:0;font-size:30px;letter-spacing:-.2px;font-weight:800}
h1 span{background:linear-gradient(90deg,#38bdf8,#818cf8);-webkit-background-clip:text;background-clip:text;color:transparent}
.sub{color:var(--mut);margin-top:6px;font-size:14px}
main{max-width:1080px;margin:0 auto;padding:14px 16px 64px}
.card{
  background:var(--card);
  backdrop-filter:blur(10px);
  border:1px solid var(--line);
  border-radius:16px;
  padding:18px;
  margin-top:16px;
  box-shadow:0 12px 32px rgba(0,0,0,.28);
}
.row{display:flex;gap:10px;flex-wrap:wrap;align-items:center}
input{
  flex:1;min-width:180px;padding:12px 15px;border-radius:11px;
  border:1px solid var(--line2);background:var(--panel);color:var(--txt);font-size:15px;
  transition:border-color .2s,box-shadow .2s;
}
input:focus{outline:none;border-color:var(--acc);box-shadow:0 0 0 3px rgba(56,189,248,.18)}
button{
  padding:12px 20px;border:0;border-radius:11px;
  background:linear-gradient(135deg,#38bdf8,#0ea5e9);
  color:#031926;font-weight:700;font-size:14px;cursor:pointer;
  transition:transform .12s,filter .15s,box-shadow .15s;
}
button:hover{filter:brightness(1.08);box-shadow:0 4px 16px rgba(56,189,248,.25)}
button:active{transform:translateY(1px)}
button.ghost{
  background:rgba(15,24,41,.7);color:var(--mut);border:1px solid var(--line2);
  padding:8px 12px;font-size:13px;font-weight:600;border-radius:9px;
}
button.ghost:hover{color:var(--txt);border-color:var(--acc);box-shadow:none}
button.ghost.active{color:var(--acc);border-color:var(--acc);background:rgba(56,189,248,.12)}
.chips{margin-top:12px;display:flex;gap:8px;flex-wrap:wrap;align-items:center;color:var(--mut);font-size:13px}
.chip{
  padding:5px 12px;border-radius:99px;border:1px solid var(--line2);
  background:rgba(12,20,36,.65);cursor:pointer;color:var(--txt);font-size:13px;
  transition:all .15s;
}
.chip:hover{border-color:var(--acc);color:var(--acc);transform:translateY(-1px)}
.path{display:flex;align-items:center;gap:8px;margin-top:16px;flex-wrap:wrap}
.step{
  flex:1;min-width:150px;padding:12px;border-radius:12px;
  border:1px solid var(--line);text-align:center;background:var(--panel);
  transition:border-color .25s,background .25s;
}
.step b{display:block;font-size:14px;margin-bottom:2px}
.step small{color:var(--mut);font-size:12px}
.step.hit{border-color:var(--ok);background:rgba(34,197,94,.12)}
.step.miss{border-color:var(--bad);background:rgba(239,68,68,.10)}
.step.skip{opacity:.42}
.arrow{color:var(--mut);font-size:18px}
.answer{
  margin-top:14px;padding:12px 14px;border-radius:12px;background:var(--panel);
  border:1px solid var(--line);display:flex;align-items:center;gap:10px;flex-wrap:wrap;font-size:18px;
}
.answer code{color:var(--acc);font-size:22px;font-weight:800;font-family:Consolas,monospace}
.badge{display:inline-block;padding:4px 10px;border-radius:99px;font-size:11px;font-weight:800;letter-spacing:.4px}
.CACHE_HIT{background:rgba(34,197,94,.18);color:var(--ok);border:1px solid rgba(34,197,94,.35)}
.TREE_HIT{background:rgba(56,189,248,.18);color:var(--acc);border:1px solid rgba(56,189,248,.35)}
.NOT_FOUND{background:rgba(239,68,68,.18);color:var(--bad);border:1px solid rgba(239,68,68,.35)}
.tabs{display:flex;gap:8px;flex-wrap:wrap;margin-top:20px}
.tab{
  padding:9px 16px;border-radius:11px;border:1px solid var(--line);
  background:rgba(12,20,36,.6);cursor:pointer;color:var(--mut);font-weight:600;font-size:14px;
  transition:all .15s;
}
.tab:hover{color:var(--txt);border-color:var(--line2)}
.tab.on{background:var(--card);color:var(--txt);border-color:var(--acc);box-shadow:0 0 0 1px rgba(56,189,248,.25)}

/* Tree toolbar & canvas */
.tree-head{display:flex;justify-content:space-between;align-items:center;gap:12px;flex-wrap:wrap;margin-bottom:12px}
.tree-controls{display:flex;gap:6px;flex-wrap:wrap;align-items:center}
.legend{display:flex;gap:14px;flex-wrap:wrap;font-size:12px;color:var(--mut);margin-bottom:10px}
.legend span{display:inline-flex;align-items:center;gap:6px}
.lg-dot{width:10px;height:10px;border-radius:50%;display:inline-block}
.tree-stage{
  position:relative;
  background:
    radial-gradient(circle at 1px 1px,rgba(141,162,192,.14) 1px,transparent 0) 0 0/22px 22px,
    var(--panel);
  border:1px solid var(--line);
  border-radius:14px;
  overflow:auto;
  min-height:360px;
  max-height:560px;
}
.tree-stage svg{display:block;margin:0 auto;transition:width .18s ease,height .18s ease}
.tree-edge{fill:none;stroke:#2c3f60;stroke-width:2.2;transition:stroke .25s,stroke-width .25s,opacity .25s}
.tree-edge.lit-cache{stroke:var(--ok);stroke-width:3.2;filter:drop-shadow(0 0 6px rgba(34,197,94,.55))}
.tree-edge.lit-tree{stroke:var(--acc);stroke-width:3.2;filter:drop-shadow(0 0 6px rgba(56,189,248,.55))}
.tree-edge.lit-miss{stroke:var(--bad);stroke-width:3.2;stroke-dasharray:6 4;filter:drop-shadow(0 0 6px rgba(239,68,68,.5))}
.node-g{cursor:pointer}
.node-box{fill:#132038;stroke:#31466b;stroke-width:1.6;transition:all .25s}
.node-g:hover .node-box{stroke:var(--acc);fill:#172845}
.node-box.root-box{fill:#1b2644;stroke:var(--purp);stroke-width:2}
.node-box.has-ip{stroke:#2b6f93}
.node-box.lit-cache{fill:#112e23;stroke:var(--ok);stroke-width:2.4;filter:drop-shadow(0 0 8px rgba(34,197,94,.45))}
.node-box.lit-tree{fill:#0e2a40;stroke:var(--acc);stroke-width:2.4;filter:drop-shadow(0 0 8px rgba(56,189,248,.45))}
.node-box.lit-miss{fill:#33151b;stroke:var(--bad);stroke-width:2.4;filter:drop-shadow(0 0 8px rgba(239,68,68,.45))}
.node-title{fill:#eaf1fb;font-family:Consolas,monospace;font-size:13px;font-weight:700;text-anchor:middle}
.node-ip{fill:#7dd3fc;font-family:Consolas,monospace;font-size:10.5px;text-anchor:middle}
.node-sub{fill:#8da2c0;font-family:system-ui,sans-serif;font-size:10px;text-anchor:middle}
.tree-hint-bar{
  margin-top:10px;padding:9px 12px;border-radius:10px;background:var(--panel);
  border:1px solid var(--line);font-size:12.5px;color:var(--mut);
  display:flex;justify-content:space-between;align-items:center;gap:10px;flex-wrap:wrap;
}
.tree-hint-bar b{color:var(--txt)}

/* Outline fallback view */
ul.tree{list-style:none;margin:0;padding-left:22px;border-left:1px dashed var(--line2)}
ul.tree.root{border:0;padding-left:0}
.node{padding:4px 0;display:flex;align-items:center;gap:8px}
.lbl{
  padding:3px 10px;border-radius:7px;font-family:Consolas,monospace;font-size:13.5px;
  background:var(--panel);border:1px solid var(--line2);cursor:pointer;
}
.lbl:hover{border-color:var(--acc)}
.lbl.on{border-color:var(--ok);color:var(--ok);background:rgba(34,197,94,.12)}
.ipt{color:var(--acc);font-family:Consolas,monospace;font-size:12.5px}

table{width:100%;border-collapse:collapse;font-size:14px}
th,td{text-align:left;padding:10px 8px;border-bottom:1px solid var(--line)}
th{color:var(--mut);font-weight:600;font-size:12px;text-transform:uppercase;letter-spacing:.5px}
.empty{color:var(--mut);padding:14px 0}
.stats{display:grid;grid-template-columns:repeat(auto-fit,minmax(150px,1fr));gap:12px}
.stat{background:var(--panel);border:1px solid var(--line);border-radius:12px;padding:14px;text-align:center}
.stat .n{font-size:30px;font-weight:800}
.stat .t{color:var(--mut);font-size:12px;text-transform:uppercase;letter-spacing:.5px}
.bar{height:14px;border-radius:99px;background:var(--panel);overflow:hidden;display:flex;margin-top:16px;border:1px solid var(--line)}
.bar div{height:100%;transition:width .5s}
.msg{margin-top:10px;font-size:14px}
.err{color:var(--bad)}
.good{color:var(--ok)}
footer{text-align:center;color:var(--mut);font-size:12px;padding:20px}
</style>
</head>
<body>
<header>
  <div class="pill-top"><span class="dot-live"></span> LIVE SERVER &middot; JAVA + JDBC + MYSQL</div>
  <h1>DNS <span>Lookup</span> Simulator</h1>
  <div class="sub">Hierarchical Domain Tree &middot; 60s TTL Cache &middot; Real-Time Query Log</div>
</header>
<main>

  <div class="card">
    <div class="row">
      <input id="dom" placeholder="Enter a domain, e.g. www.google.com" autocomplete="off">
      <button onclick="lookup()">Resolve Domain</button>
    </div>
    <div class="chips">Try:
      <span class="chip" onclick="quick('www.google.com')">www.google.com</span>
      <span class="chip" onclick="quick('mail.google.com')">mail.google.com</span>
      <span class="chip" onclick="quick('github.com')">github.com</span>
      <span class="chip" onclick="quick('en.wikipedia.org')">en.wikipedia.org</span>
      <span class="chip" onclick="quick('www.annauniv.edu')">www.annauniv.edu</span>
      <span class="chip" onclick="quick('abc.xyz')">abc.xyz</span>
    </div>
    <div id="result"></div>
  </div>

  <div class="tabs">
    <div class="tab on" data-t="tree">Domain Tree</div>
    <div class="tab" data-t="cache">Cache</div>
    <div class="tab" data-t="log">Query Log</div>
    <div class="tab" data-t="stats">Statistics</div>
    <div class="tab" data-t="add">Add Record</div>
  </div>

  <div class="card" id="p-tree"></div>
  <div class="card" id="p-cache" style="display:none"></div>
  <div class="card" id="p-log" style="display:none"></div>
  <div class="card" id="p-stats" style="display:none"></div>
  <div class="card" id="p-add" style="display:none">
    <div class="row">
      <input id="ndom" placeholder="Domain, e.g. sabarish.in">
      <input id="nip" placeholder="IP address, e.g. 10.0.0.5">
      <button onclick="addRecord()">Save Record</button>
    </div>
    <div id="addmsg" class="msg"></div>
  </div>
</main>
<footer>Mini project by SABARISH.N &middot; 2117250020359</footer>

<script>
var lastDomain = "";
var lastResult = "";
var lastLogId = null;
var lastLocalLookupAt = 0;
var current = "tree";
var treeMode = "visual";
var zoomLevel = 1;
var cachedTree = null;
var animTimer = null;
var animStep = 999;

function $(id){ return document.getElementById(id); }

function esc(s){
  return String(s).replace(/&/g,"&amp;").replace(/</g,"&lt;").replace(/>/g,"&gt;").replace(/"/g,"&quot;");
}

function api(path, post, body){
  var opt = post ? {method:"POST", headers:{"Content-Type":"application/x-www-form-urlencoded"}, body:body} : {};
  return fetch(path, opt).then(function(r){ return r.json(); });
}

function quick(d){ $("dom").value = d; lookup(); }

function renderResult(domain, result, ip, detail){
  lastDomain = domain;
  lastResult = result;
  var c = "", t = "", cl = "", tl = "", ans = "";
  if(result === "CACHE_HIT"){
    c = "hit"; cl = "Found in cache"; t = "skip"; tl = "Skipped (cached)";
    ans = '<code>' + esc(ip) + '</code>';
  } else if(result === "TREE_HIT"){
    c = "miss"; cl = "Not in cache"; t = "hit"; tl = "Found in tree (cached 60s)";
    ans = '<code>' + esc(ip) + '</code>';
  } else {
    c = "miss"; cl = "Not in cache"; t = "miss"; tl = "Not in tree";
    ans = '<span class="err">Domain not found (NXDOMAIN)</span>';
  }
  $("result").innerHTML =
    '<div class="path">' +
      '<div class="step ' + c + '"><b>1. Cache</b><small>' + cl + '</small></div>' +
      '<div class="arrow">&rarr;</div>' +
      '<div class="step ' + t + '"><b>2. Domain Tree</b><small>' + tl + '</small></div>' +
      '<div class="arrow">&rarr;</div>' +
      '<div class="step ' + (result === "NOT_FOUND" ? "miss" : "hit") + '"><b>3. Result</b><small>' + esc(detail) + '</small></div>' +
    '</div>' +
    '<div class="answer"><span>' + esc(domain) + ' &rarr;</span> ' + ans +
    ' <span class="badge ' + result + '">' + result.replace("_", " ") + '</span></div>';
}

function lookup(){
  var d = $("dom").value.trim();
  if(!d){ return; }
  api("/api/lookup?domain=" + encodeURIComponent(d)).then(function(r){
    if(r.error){ $("result").innerHTML = '<div class="msg err">' + esc(r.error) + '</div>'; return; }
    lastLocalLookupAt = Date.now();
    renderResult(r.domain, r.result, r.ip, r.ms + " ms");
    refresh(true);
  });
}

$("dom").addEventListener("keydown", function(e){ if(e.key === "Enter"){ lookup(); } });

// ---------- tabs ----------
var tabs = document.querySelectorAll(".tab");
for(var i = 0; i < tabs.length; i++){
  tabs[i].addEventListener("click", function(){
    current = this.getAttribute("data-t");
    for(var j = 0; j < tabs.length; j++){
      tabs[j].classList.toggle("on", tabs[j] === this);
      $("p-" + tabs[j].getAttribute("data-t")).style.display = (tabs[j] === this) ? "block" : "none";
    }
    refresh(false);
  });
}

// ---------- visual tree layout & animation ----------
function getMatchedPath(root, domain){
  if(!root || !domain) return [];
  var parts = domain.split(".").reverse();
  var cur = root;
  var path = [cur];
  for(var i = 0; i < parts.length; i++){
    var next = null;
    for(var j = 0; j < cur.children.length; j++){
      if(cur.children[j].name === parts[i]){ next = cur.children[j]; break; }
    }
    if(!next) break;
    path.push(next);
    cur = next;
  }
  return path;
}

function layoutTree(root){
  var nodeW = 128, nodeH = 48, hGap = 22, vGap = 94, marginX = 36, marginY = 30;
  var leafX = marginX;
  var maxDepth = 0;
  var nodes = [];
  var edges = [];

  function place(n, depth, domainParts){
    if(depth > maxDepth) maxDepth = depth;
    var fullDomain = depth === 0 ? "." : [n.name].concat(domainParts).join(".");
    var x;
    if(!n.children || n.children.length === 0){
      x = leafX + nodeW / 2;
      leafX += nodeW + hGap;
    } else {
      var first = 0, last = 0;
      var nextParts = depth === 0 ? [] : [n.name].concat(domainParts);
      for(var i = 0; i < n.children.length; i++){
        var childMeta = place(n.children[i], depth + 1, nextParts);
        if(i === 0) first = childMeta.x;
        last = childMeta.x;
        edges.push({from: n, to: n.children[i]});
      }
      x = (first + last) / 2;
    }
    var meta = {ref: n, name: n.name, ip: n.ip, depth: depth, x: x, y: marginY + depth * vGap, full: fullDomain};
    nodes.push(meta);
    return meta;
  }

  place(root, 0, []);
  var map = new Map();
  for(var i = 0; i < nodes.length; i++) map.set(nodes[i].ref, nodes[i]);
  return {
    nodes: nodes,
    edges: edges,
    map: map,
    nodeW: nodeW,
    nodeH: nodeH,
    width: Math.max(680, leafX + marginX),
    height: marginY * 2 + (maxDepth + 1) * vGap - 22
  };
}

function buildSvgTree(root, shownCount){
  var L = layoutTree(root);
  var path = getMatchedPath(root, lastDomain);
  var pathSet = new Map();
  var lim = Math.min(shownCount, path.length);
  for(var i = 0; i < lim; i++) pathSet.set(path[i], i);

  var cls = lastResult === "CACHE_HIT" ? "lit-cache"
          : lastResult === "TREE_HIT" ? "lit-tree"
          : lastResult === "NOT_FOUND" ? "lit-miss" : "";

  var sw = Math.round(L.width * zoomLevel);
  var sh = Math.round(L.height * zoomLevel);
  var svg = '<svg width="' + sw + '" height="' + sh + '" viewBox="0 0 ' + L.width + ' ' + L.height + '">';

  for(var e = 0; e < L.edges.length; e++){
    var p = L.map.get(L.edges[e].from);
    var c = L.map.get(L.edges[e].to);
    var x1 = p.x, y1 = p.y + L.nodeH;
    var x2 = c.x, y2 = c.y;
    var my = (y1 + y2) / 2;
    var eLit = cls && pathSet.has(p.ref) && pathSet.has(c.ref) ? " " + cls : "";
    svg += '<path class="tree-edge' + eLit + '" d="M ' + x1 + ' ' + y1 + ' C ' + x1 + ' ' + my + ', ' + x2 + ' ' + my + ', ' + x2 + ' ' + y2 + '"/>';
  }

  for(var i = 0; i < L.nodes.length; i++){
    var nd = L.nodes[i];
    var rx = nd.x - L.nodeW / 2;
    var ry = nd.y;
    var isRoot = nd.depth === 0;
    var lit = cls && pathSet.has(nd.ref) ? " " + cls : "";
    var baseCls = isRoot ? "root-box" : (nd.ip ? "has-ip" : "");
    var title = isRoot ? ". (root)" : nd.name;
    var sub = isRoot ? "DNS Root" : (nd.ip ? nd.ip : (nd.depth === 1 ? "TLD" : "subdomain"));
    var subCls = nd.ip ? "node-ip" : "node-sub";
    var clickAttr = nd.ip ? ' onclick="quick(\\'' + esc(nd.full) + '\\')"' : '';
    var tip = isRoot ? "DNS Root" : (nd.full + (nd.ip ? " -> " + nd.ip + " (click to resolve)" : ""));

    svg += '<g class="node-g"' + clickAttr + ' data-tip="' + esc(tip) + '">' +
           '<title>' + esc(tip) + '</title>' +
           '<rect class="node-box ' + baseCls + lit + '" x="' + rx + '" y="' + ry + '" width="' + L.nodeW + '" height="' + L.nodeH + '" rx="12"/>' +
           '<text class="node-title" x="' + nd.x + '" y="' + (ry + 20) + '">' + esc(title) + '</text>' +
           '<text class="' + subCls + '" x="' + nd.x + '" y="' + (ry + 36) + '">' + esc(sub) + '</text>' +
           '</g>';
  }
  svg += '</svg>';
  return svg;
}

function nodeHtml(n, depth, on, path){
  var mine = on && depth > 0 && path[depth - 1] === n.name;
  var html = "";
  if(depth > 0){
    html += '<div class="node"><span class="lbl' + (mine ? " on" : "") + '">' + esc(n.name) + '</span>';
    if(n.ip){ html += '<span class="ipt">' + esc(n.ip) + '</span>'; }
    html += '</div>';
  }
  if(n.children.length){
    html += '<ul class="tree' + (depth === 0 ? " root" : "") + '">';
    for(var i = 0; i < n.children.length; i++){
      html += '<li>' + nodeHtml(n.children[i], depth + 1, depth === 0 ? true : mine, path) + '</li>';
    }
    html += '</ul>';
  }
  return html;
}

function renderTree(animate){
  if(!cachedTree) return;
  if(animTimer){ clearInterval(animTimer); animTimer = null; }

  var path = getMatchedPath(cachedTree, lastDomain);
  animStep = animate && lastDomain ? 1 : path.length;

  var trail = lastDomain
    ? 'Traversal: <b>.</b> &rarr; <b>' + lastDomain.split(".").reverse().map(esc).join("</b> &rarr; <b>") + '</b>'
    : 'Domains are stored right to left: <b>www.google.com</b> = <b>.</b> &rarr; <b>com</b> &rarr; <b>google</b> &rarr; <b>www</b>';

  var head =
    '<div class="tree-head">' +
      '<div>' +
        '<div style="font-weight:700;font-size:15px">DNS Hierarchy Tree</div>' +
        '<div class="sub" style="margin-top:2px;text-align:left">' + trail + '</div>' +
      '</div>' +
      '<div class="tree-controls">' +
        '<button class="ghost' + (treeMode === "visual" ? " active" : "") + '" onclick="setTreeMode(\\'visual\\')">Visual Tree</button>' +
        '<button class="ghost' + (treeMode === "outline" ? " active" : "") + '" onclick="setTreeMode(\\'outline\\')">Outline</button>' +
        (treeMode === "visual" ?
          '<button class="ghost" onclick="zoomTree(-0.15)">-</button>' +
          '<button class="ghost" onclick="zoomTree(0)">100%</button>' +
          '<button class="ghost" onclick="zoomTree(0.15)">+</button>' : '') +
        (lastDomain && treeMode === "visual" ? '<button class="ghost" onclick="renderTree(true)">&#9654; Replay</button>' : '') +
      '</div>' +
    '</div>' +
    '<div class="legend">' +
      '<span><i class="lg-dot" style="background:var(--purp)"></i>Root</span>' +
      '<span><i class="lg-dot" style="background:#2b6f93"></i>Stored Record (click to resolve)</span>' +
      '<span><i class="lg-dot" style="background:var(--ok)"></i>Cache Hit</span>' +
      '<span><i class="lg-dot" style="background:var(--acc)"></i>Tree Hit</span>' +
      '<span><i class="lg-dot" style="background:var(--bad)"></i>Stopped / Miss</span>' +
    '</div>';

  if(treeMode === "outline"){
    var rev = lastDomain ? lastDomain.split(".").reverse() : [];
    $("p-tree").innerHTML = head + '<div style="padding:8px 4px">' + nodeHtml(cachedTree, 0, true, rev) + '</div>';
    return;
  }

  $("p-tree").innerHTML = head +
    '<div class="tree-stage" id="tree-stage">' + buildSvgTree(cachedTree, animStep) + '</div>' +
    '<div class="tree-hint-bar"><span id="tree-tip">Hover a node to inspect &middot; Click any node with an IP address to resolve it.</span><span>Nodes: <b>' + countNodes(cachedTree) + '</b></span></div>';

  var stageEl = $("tree-stage");
  if(stageEl){
    stageEl.onmouseover = function(ev){
      var g = ev.target && ev.target.closest ? ev.target.closest(".node-g") : null;
      if(g && $("tree-tip")) $("tree-tip").textContent = g.getAttribute("data-tip") || "";
    };
    stageEl.onmouseout = function(){
      if($("tree-tip")) $("tree-tip").innerHTML = "Hover a node to inspect &middot; Click any node with an IP address to resolve it.";
    };
  }

  if(animate && lastDomain && animStep < path.length){
    animTimer = setInterval(function(){
      animStep++;
      var stage = $("tree-stage");
      if(stage) stage.innerHTML = buildSvgTree(cachedTree, animStep);
      if(animStep >= path.length){ clearInterval(animTimer); animTimer = null; }
    }, 320);
  }
}

function countNodes(n){
  var c = 1;
  for(var i = 0; i < n.children.length; i++) c += countNodes(n.children[i]);
  return c;
}

function setTreeMode(m){ treeMode = m; renderTree(false); }
function zoomTree(d){
  zoomLevel = d === 0 ? 1 : Math.max(0.6, Math.min(1.6, +(zoomLevel + d).toFixed(2)));
  renderTree(false);
}

function loadTree(animate){
  api("/api/tree").then(function(t){
    cachedTree = t;
    renderTree(animate);
  });
}

// ---------- cache ----------
function loadCache(){
  api("/api/cache").then(function(rows){
    var h = '<div class="row" style="justify-content:space-between;align-items:center"><div class="sub">Entries expire after 60 seconds (TTL)</div><button class="ghost" onclick="clearCache()">Clear cache</button></div>';
    if(!rows.length){ h += '<div class="empty">Cache is empty. Resolve a domain to fill it.</div>'; }
    else {
      h += '<table><tr><th>Domain</th><th>IP address</th><th>Expires in</th></tr>';
      for(var i = 0; i < rows.length; i++){
        h += '<tr><td>' + esc(rows[i].domain) + '</td><td><code>' + esc(rows[i].ip) + '</code></td><td>' + esc(rows[i].ttl) + ' s</td></tr>';
      }
      h += '</table>';
    }
    $("p-cache").innerHTML = h;
  });
}
function clearCache(){ api("/api/clear-cache", true, "").then(function(){ refresh(false); }); }

// ---------- log ----------
function loadLog(){
  api("/api/log").then(function(rows){
    if(!rows.length){ $("p-log").innerHTML = '<div class="empty">No lookups yet.</div>'; return; }
    var h = '<table><tr><th>Time</th><th>Domain</th><th>IP address</th><th>Result</th></tr>';
    for(var i = 0; i < rows.length; i++){
      h += '<tr><td>' + esc(rows[i].time) + '</td><td>' + esc(rows[i].domain) + '</td><td>' + esc(rows[i].ip || "-") +
           '</td><td><span class="badge ' + rows[i].result + '">' + rows[i].result.replace("_", " ") + '</span></td></tr>';
    }
    $("p-log").innerHTML = h + '</table>';
  });
}

// ---------- stats ----------
function loadStats(){
  api("/api/stats").then(function(s){
    var total = s.CACHE_HIT + s.TREE_HIT + s.NOT_FOUND;
    var pct = function(v){ return total ? (v * 100 / total) : 0; };
    var rate = total ? Math.round(pct(s.CACHE_HIT)) : 0;
    $("p-stats").innerHTML =
      '<div class="stats">' +
        '<div class="stat"><div class="n">' + total + '</div><div class="t">Total lookups</div></div>' +
        '<div class="stat"><div class="n good">' + s.CACHE_HIT + '</div><div class="t">Cache hits</div></div>' +
        '<div class="stat"><div class="n" style="color:var(--acc)">' + s.TREE_HIT + '</div><div class="t">Tree hits</div></div>' +
        '<div class="stat"><div class="n err">' + s.NOT_FOUND + '</div><div class="t">Not found</div></div>' +
        '<div class="stat"><div class="n">' + rate + '%</div><div class="t">Cache hit rate</div></div>' +
        '<div class="stat"><div class="n">' + s.records + '</div><div class="t">Domain records</div></div>' +
      '</div>' +
      '<div class="bar">' +
        '<div style="width:' + pct(s.CACHE_HIT) + '%;background:var(--ok)"></div>' +
        '<div style="width:' + pct(s.TREE_HIT) + '%;background:var(--acc)"></div>' +
        '<div style="width:' + pct(s.NOT_FOUND) + '%;background:var(--bad)"></div>' +
      '</div>';
  });
}

// ---------- add record ----------
function addRecord(){
  var d = $("ndom").value.trim(), ip = $("nip").value.trim();
  api("/api/add", true, "domain=" + encodeURIComponent(d) + "&ip=" + encodeURIComponent(ip)).then(function(r){
    if(r.error){ $("addmsg").innerHTML = '<span class="err">' + esc(r.error) + '</span>'; }
    else {
      $("addmsg").innerHTML = '<span class="good">Saved ' + esc(d) + ' &rarr; ' + esc(ip) + '. Now try resolving it!</span>';
      $("ndom").value = ""; $("nip").value = "";
      loadTree(false);
    }
  });
}

function refresh(animate){
  if(current === "tree"){ loadTree(!!animate); }
  else if(current === "cache"){ loadCache(); }
  else if(current === "log"){ loadLog(); }
  else if(current === "stats"){ loadStats(); }
}

function syncLive(){
  api("/api/log?limit=1").then(function(rows){
    if(!rows || !rows.length){ if(lastLogId === null) lastLogId = 0; return; }
    var top = rows[0];
    if(lastLogId === null){ lastLogId = top.id; return; }
    if(top.id !== lastLogId){
      var isLocalEcho = (top.domain === lastDomain && (Date.now() - lastLocalLookupAt) < 4000);
      lastLogId = top.id;
      if(!isLocalEcho){
        renderResult(top.domain, top.result, top.ip, "Live client · " + top.time);
        refresh(true);
      }
    }
  }).catch(function(){});
}

refresh(false);
syncLive();
setInterval(syncLive, 2500);
setInterval(function(){ if(current === "cache" || current === "stats"){ refresh(false); } }, 5000);
</script>
</body>
</html>
""";
}
