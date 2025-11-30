let canvas, ctx;
let currentR = NaN;
let lastHistory = [];

function getSelectedR() {
    console.log("[getSelectedR] R =", currentR);
    return currentR;
}

function showClientError(msg) {
    document.getElementById("clientError").textContent = msg;
}

function clearClientError() {
    document.getElementById("clientError").textContent = "";
}


function validateFormAll() {
    clearClientError();

    updateR();

    const x = document.getElementById("hitForm:xValue").value;

    let yRaw = document.getElementById("hitForm:yInput").value;
    let yParsed = yRaw.replace(",", ".");

    const r = getSelectedR();

    if (!x || x.trim() === "") {
        showClientError("Выберите X");
        return false;
    }

    if (yParsed.trim() === "" || isNaN(Number(yParsed)) || Number(yParsed) < -3 || Number(yParsed) > 5) {
        showClientError("Введите Y от -3 до 5");
        return false;
    }

    if (!Number.isFinite(r)) {
        showClientError("Выберите R");
        return false;
    }

    return true;
}


function validateR() {
    clearClientError();
    const r = getSelectedR();

    if (!Number.isFinite(r)) {
        showClientError("Сначала выберите R");
        return false;
    }
    return true;
}




function updateR() {
    const checked = document.querySelector("#hitForm\\:rSelect input:checked");
        if (!checked) {
            currentR = NaN;
            console.log("[updateRFromRadio] R снят → currentR = NaN");
            return;
        }

        const r = Number(checked.value);
        if (Number.isFinite(r)) {
            currentR = r;
            console.log("[updateRFromRadio] Установлен R =", r);
        }
}

function scale() {
    return 0.40 * Math.min(canvas.width, canvas.height);
}

function toCanvas(x, y) {
    const s = scale();
    const ox = canvas.width / 2;
    const oy = canvas.height / 2;

    return [ox + x * s, oy - y * s];
}

function fromCanvas(px, py) {
    const s = scale();
    const ox = canvas.width / 2;
    const oy = canvas.height / 2;

    const nx = (px - ox) / s;
    const ny = (oy - py) / s;

    return [nx, ny];
}

function drawAxes() {

    const w = canvas.width, h = canvas.height;
    const ox = w / 2, oy = h / 2;

    ctx.strokeStyle = "#000";
    ctx.lineWidth = 1;

    ctx.beginPath();
    ctx.moveTo(0, oy);
    ctx.lineTo(w, oy);
    ctx.moveTo(ox, 0);
    ctx.lineTo(ox, h);
    ctx.stroke();

    drawArrows();
}

function drawArrows() {


    const w = canvas.width, h = canvas.height;
    const ox = w / 2, oy = h / 2;

    ctx.fillStyle = "#000";

    ctx.beginPath();
    ctx.moveTo(w - 10, oy - 5);
    ctx.lineTo(w, oy);
    ctx.lineTo(w - 10, oy + 5);
    ctx.fill();

    ctx.beginPath();
    ctx.moveTo(ox - 5, 10);
    ctx.lineTo(ox, 0);
    ctx.lineTo(ox + 5, 10);
    ctx.fill();
}

function drawTicks() {


    const ox = canvas.width / 2;
    const oy = canvas.height / 2;
    const s = scale();
    const r = getSelectedR();
    const hasR = Number.isFinite(r);

    ctx.font = "12px monospace";
    ctx.fillStyle = "#000";

    const vt = (x, label) => {

        ctx.fillRect(x, oy - 4, 1, 8);
        ctx.fillText(label, x - 10, oy - 10);
    };

    const ht = (y, label) => {

        ctx.fillRect(ox - 4, y, 8, 1);
        ctx.fillText(label, ox + 6, y + 4);
    };

    if (!hasR) {
        vt(ox + s, "R");
        vt(ox + s/2, "R/2");
        vt(ox - s/2, "-R/2");
        vt(ox - s, "-R");

        ht(oy - s, "R");
        ht(oy - s/2, "R/2");
        ht(oy + s/2, "-R/2");
        ht(oy + s, "-R");
        return;
    }

    vt(ox + s, r);
    vt(ox + s/2, r/2);
    vt(ox - s/2, -r/2);
    vt(ox - s, -r);

    ht(oy - s, r);
    ht(oy - s/2, r/2);
    ht(oy + s/2, -r/2);
    ht(oy + s, -r);
}

function yTop(X) {
    const xn = X / 7;
    return xn >= -0.5 && xn <= 0 ? 6 :
           xn >= 0 && xn <= 1   ? 6 * (1 - xn) :
           0;
}

function yBottom(X) {
    const xn = X / 7;
    return xn >= 0 && xn <= 0.5 ? -6 * Math.sqrt(0.25 - xn*xn) : 0;
}

function drawArea() {
    console.log("[drawArea] Рисуем область");

    ctx.clearRect(0, 0, canvas.width, canvas.height);

    const kx = 1/7, ky = 1/6, step = 0.02;
    ctx.beginPath();
    let started = false;

    for (let X = -7; X <= 7; X += step) {
        const [tx, ty] = toCanvas(kx * X, yTop(X) * ky);
        if (!started) {
            ctx.moveTo(tx, ty);
            started = true;
        } else ctx.lineTo(tx, ty);
    }

    for (let X = 7; X >= -7; X -= step) {
        const [bx, by] = toCanvas(kx * X, yBottom(X) * ky);
        ctx.lineTo(bx, by);
    }

    ctx.closePath();
    ctx.fillStyle = "rgba(0,150,255,0.35)";
    ctx.fill();

    drawAxes();
    drawTicks();
}

function drawPoints(history) {
    console.log("[drawPoints] История:", history);

    const r = getSelectedR();
    if (!Number.isFinite(r)) {
        console.warn("[drawPoints] R не выбран");
        return;
    }

    const filtered = history.filter(p => Number(p.r) === r);
    console.log(`[drawPoints] Фильтрация по R=${r}, точек: ${filtered.length}`);

    filtered.forEach(p => {
        console.log("[drawPoints] Точка:", p);
        const [cx, cy] = toCanvas(p.x / r, p.y / r);

        ctx.beginPath();
        ctx.arc(cx, cy, 3, 0, Math.PI * 2);
        ctx.fillStyle = p.hit ? "green" : "red";
        ctx.fill();
    });
}

function handleCanvasClick(e) {
    updateR();

    console.log("[click] Клик");

    const r = getSelectedR();
    if (!validateR()) return;

    const rect = canvas.getBoundingClientRect();
    const px = (e.clientX - rect.left) * (canvas.width / rect.width);
    const py = (e.clientY - rect.top) * (canvas.height / rect.height);

    console.log(`[click] raw = ${px}, ${py}`);

    const [nx, ny] = fromCanvas(px, py);

    document.getElementById("clickForm:cx").value = (nx * r).toFixed(3);
    document.getElementById("clickForm:cy").value = (ny * r).toFixed(3);
    document.getElementById("clickForm:cr").value = r;

    console.log("[click] submit clickForm");

    document.getElementById("clickForm:clickSubmit").click();
}

function initPlot() {
    console.log("[initPlot] Инициализация");

    canvas = document.getElementById("plot");
    ctx = canvas.getContext("2d");

    canvas.addEventListener("click", handleCanvasClick);
    drawArea();
}


function handleHistory(args) {
    console.log("[history] args =", args);

    let history = [];
    try {
         if (args && args.historyJson) {
             history = JSON.parse(args.historyJson);
         }
    } catch (e) {
        console.warn("[history] Ошибка JSON:", e);
    }

        console.log("[history] Получено:", history);

    lastHistory = history;
    drawArea();
    drawPoints(lastHistory);


}

window.addEventListener("load", () => {
    console.log("[window.load] → initPlot()");
    initPlot();

    setTimeout(() => {
        if (typeof refreshPlot === "function") {
            console.log("[window.load] refreshPlot найден");
            refreshPlot();
        } else {
            console.error("[window.load] refreshPlot НЕ найден!");
        }
    }, 200);
});


