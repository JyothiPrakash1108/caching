// Usage:
//   MODE=plain node bench.js   -> full response every time
//   MODE=etag  node bench.js   -> sends If-None-Match, expects 304s
// Fixed request count (same for both modes): AMOUNT=50000 node bench.js
// Otherwise the run lasts DURATION seconds.
// Also reports CPU use of the app's Java process (listening on BASE_URL's port)
// and of the whole machine during the run.
const os = require('os');
const { execFileSync } = require('child_process');
const autocannon = require('autocannon');

const BASE = process.env.BASE_URL || 'http://localhost:8080';
const ID = process.env.PRODUCT_ID || '203';
const MODE = process.env.MODE || 'plain';
const AMOUNT = process.env.AMOUNT ? Number(process.env.AMOUNT) : null;
const DURATION = Number(process.env.DURATION || 30);
const CONNECTIONS = Number(process.env.CONNECTIONS || 20);
const url = `${BASE}/api/products/${ID}`;

// Run a PowerShell command and return its trimmed output.
function ps(command) {
  return execFileSync('powershell', ['-NoProfile', '-Command', command], { encoding: 'utf8' }).trim();
}

// PID of the process listening on the app's port.
function serverPid() {
  const port = new URL(BASE).port || '80';
  const out = ps(`(Get-NetTCPConnection -LocalPort ${port} -State Listen | Select-Object -First 1).OwningProcess`);
  return Number(out);
}

// Total CPU seconds the server process has used so far.
function serverCpuSeconds(pid) {
  return Number(ps(`(Get-Process -Id ${pid}).TotalProcessorTime.TotalSeconds`));
}

// Idle and total CPU ticks across all cores (machine-wide).
function machineCpuTicks() {
  let idle = 0;
  let total = 0;
  for (const cpu of os.cpus()) {
    for (const value of Object.values(cpu.times)) total += value;
    idle += cpu.times.idle;
  }
  return { idle, total };
}

async function main() {
  const headers = {};
  if (MODE === 'etag') {
    // Fetch the current ETag once and reuse it for every request.
    const res = await fetch(url);
    headers['If-None-Match'] = res.headers.get('etag');
    console.log(`Using If-None-Match: ${headers['If-None-Match']}`);
  }

  const cores = os.cpus().length;
  let pid = null;
  let serverCpuStart = null;
  try {
    pid = serverPid();
    serverCpuStart = serverCpuSeconds(pid);
  } catch (err) {
    console.warn('Could not read server CPU (is the app running on this port?):', err.message);
  }
  const machineStart = machineCpuTicks();
  const wallStart = Date.now();

  // With AMOUNT set, stop after exactly that many requests; otherwise run for DURATION seconds.
  const options = { url, connections: CONNECTIONS, headers };
  if (AMOUNT) {
    options.amount = AMOUNT;
  } else {
    options.duration = DURATION;
  }
  const result = await autocannon(options);

  const wallSec = (Date.now() - wallStart) / 1000;
  const machineEnd = machineCpuTicks();
  const machineBusyPct =
    (1 - (machineEnd.idle - machineStart.idle) / (machineEnd.total - machineStart.total)) * 100;

  let serverCpuLine = 'Server CPU:         not measured';
  if (pid && serverCpuStart !== null) {
    const serverCpuEnd = serverCpuSeconds(pid);
    const serverPct = ((serverCpuEnd - serverCpuStart) / wallSec / cores) * 100;
    serverCpuLine = `Server CPU (avg):   ${serverPct.toFixed(1)}% of ${cores} cores (pid ${pid})`;
  }

  const mb = (result.throughput.total / 1024 / 1024).toFixed(2);
  console.log('');
  console.log(`Mode:               ${MODE}`);
  console.log(`Total requests:     ${result.requests.total}`);
  console.log(`Requests/sec (avg): ${result.requests.average}`);
  console.log(`Latency avg (ms):   ${result.latency.average}`);
  console.log(`Latency p99 (ms):   ${result.latency.p99}`);
  console.log(`Bytes received:     ${result.throughput.total} (${mb} MB)`);
  console.log(`Errors:             ${result.errors}  Timeouts: ${result.timeouts}`);
  console.log('Status codes:', result.statusCodeStats);
  console.log(serverCpuLine);
  console.log(`Machine CPU (avg):  ${machineBusyPct.toFixed(1)}% busy`);
}

main().catch((err) => {
  console.error('Benchmark failed:', err.message);
  process.exit(1);
});
