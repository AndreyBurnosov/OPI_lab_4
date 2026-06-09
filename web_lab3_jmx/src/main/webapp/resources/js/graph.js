(() => {
  const ids = window.labIds || {};
  const canvas = document.getElementById(ids.canvas || "graphCanvas");
  if (!canvas) {
    return;
  }

  const ctx = canvas.getContext("2d");
  const center = { x: canvas.width / 2, y: canvas.height / 2 };
  const state = {
    r: 1,
    points: [],
  };

  function readPoints() {
    const holder = document.getElementById(ids.points || "points-data");
    if (!holder) {
      return [];
    }
    try {
      return JSON.parse(holder.textContent || "[]");
    } catch (e) {
      return [];
    }
  }

  function readR() {
    const hidden = ids.rHidden ? document.getElementById(ids.rHidden) : null;
    const syncHidden = (val) => {
      if (hidden) {
        hidden.value = val;
      }
      window.labCurrentR = val;
    };

    const selectInput = ids.rSelectInput ? document.getElementById(ids.rSelectInput) : null;
    if (selectInput) {
      const parsed = parseFloat(selectInput.value);
      if (Number.isFinite(parsed) && parsed > 0) {
        syncHidden(parsed);
        return parsed;
      }
    }

    if (window.PF) {
      const widget = PF("rWidget");
      if (widget && widget.input) {
        const widgetVal = parseFloat(widget.input.val());
        if (Number.isFinite(widgetVal) && widgetVal > 0) {
          syncHidden(widgetVal);
          return widgetVal;
        }
      }
    }

    const hiddenVal = hidden ? parseFloat(hidden.value) : NaN;
    if (Number.isFinite(hiddenVal) && hiddenVal > 0) {
      syncHidden(hiddenVal);
      return hiddenVal;
    }

    if (Number.isFinite(window.labCurrentR) && window.labCurrentR > 0) {
      return window.labCurrentR;
    }

    const selectContainer = ids.rSelect ? document.getElementById(ids.rSelect) : null;
    if (selectContainer) {
      const radios = selectContainer.querySelectorAll('input[type="radio"]');
      const selected = Array.from(radios).find((r) => r.checked);
      const parsed = selected ? parseFloat(selected.value) : NaN;
      if (Number.isFinite(parsed) && parsed > 0) {
        syncHidden(parsed);
        return parsed;
      }
      const active = selectContainer.querySelector(".ui-state-active");
      if (active) {
        const parsedActive = parseFloat(active.textContent);
        if (Number.isFinite(parsedActive) && parsedActive > 0) {
          syncHidden(parsedActive);
          return parsedActive;
        }
      }
    }

    syncHidden(1);
    return 1;
  }

  function scale(r) {
    return (canvas.width * 0.42) / r;
  }

  function toCanvas(point, r) {
    const factor = scale(r);
    return {
      x: center.x + point.x * factor,
      y: center.y - point.y * factor,
    };
  }

  function clear() {
    ctx.clearRect(0, 0, canvas.width, canvas.height);
  }

  function drawArea(r) {
    const factor = scale(r);
    ctx.save();
    ctx.fillStyle = "rgba(56, 189, 248, 0.28)";
    ctx.strokeStyle = "rgba(56, 189, 248, 0.9)";
    ctx.lineWidth = 1.5;

    ctx.beginPath();
    ctx.rect(center.x, center.y, r * factor, (r / 2) * factor);
    ctx.fill();
    ctx.stroke();

    ctx.beginPath();
    ctx.moveTo(center.x, center.y);
    ctx.arc(center.x, center.y, r * factor, Math.PI, Math.PI * 1.5, false);
    ctx.closePath();
    ctx.fill();
    ctx.stroke();

    ctx.beginPath();
    ctx.moveTo(center.x, center.y);
    ctx.lineTo(center.x - r * factor, center.y);
    ctx.lineTo(center.x, center.y + (r / 2) * factor);
    ctx.closePath();
    ctx.fill();
    ctx.stroke();

    ctx.restore();
  }

  function drawAxes(r) {
    const factor = scale(r);
    ctx.save();
    ctx.strokeStyle = "rgba(226,232,240,0.9)";
    ctx.lineWidth = 1.2;
    ctx.beginPath();
    ctx.moveTo(0, center.y);
    ctx.lineTo(canvas.width, center.y);
    ctx.moveTo(center.x, 0);
    ctx.lineTo(center.x, canvas.height);
    ctx.stroke();

    const ticks = [-r, -r / 2, r / 2, r];
    ctx.fillStyle = "#e2e8f0";
    ctx.font = "12px monospace";
    ticks.forEach((value) => {
      const px = center.x + value * factor;
      const py = center.y - value * factor;
      ctx.beginPath();
      ctx.moveTo(px, center.y - 4);
      ctx.lineTo(px, center.y + 4);
      ctx.stroke();
      ctx.fillText(value.toString(), px - 12, center.y + 18);

      ctx.beginPath();
      ctx.moveTo(center.x - 4, py);
      ctx.lineTo(center.x + 4, py);
      ctx.stroke();
      if (value !== 0) {
        ctx.fillText(value.toString(), center.x + 8, py + 4);
      }
    });
    ctx.restore();
  }

  function drawPoints(r) {
    ctx.save();
    state.points.forEach((p) => {
      const coords = toCanvas(p, r);
      ctx.beginPath();
      ctx.arc(coords.x, coords.y, 5, 0, Math.PI * 2);
      ctx.fillStyle = p.hit ? "#22c55e" : "#ef4444";
      ctx.fill();
      ctx.lineWidth = 1;
      ctx.strokeStyle = "rgba(15, 23, 42, 0.85)";
      ctx.stroke();
    });
    ctx.restore();
  }

  function draw() {
    state.r = readR();
    state.points = readPoints();
    clear();
    drawArea(state.r);
    drawAxes(state.r);
    drawPoints(state.r);
  }

  function updateInputs(x, y) {
    const xInput = document.getElementById(ids.xInput || "xInput");
    const yInput = document.getElementById(ids.yInput || "yInput");
    const formattedX = x.toFixed(3);
    const formattedY = y.toFixed(3);
    if (xInput) {
      xInput.value = formattedX;
      xInput.dispatchEvent(new Event("input", { bubbles: true }));
    }
    if (yInput) {
      yInput.value = formattedY;
      yInput.dispatchEvent(new Event("input", { bubbles: true }));
    }
  }

  canvas.addEventListener("click", (event) => {
    const rect = canvas.getBoundingClientRect();
    const factor = scale(state.r);
    const x = (event.clientX - rect.left - center.x) / factor;
    const y = (center.y - (event.clientY - rect.top)) / factor;
    updateInputs(x, y);
    if (typeof sendGraphPoint === "function") {
      sendGraphPoint([
        { name: "graphX", value: x.toFixed(3) },
        { name: "graphY", value: y.toFixed(3) },
      ]);
    }
  });

  function bindRadiusWatcher() {
    const container = ids.rSelect ? document.getElementById(ids.rSelect) : null;
    const hidden = ids.rHidden ? document.getElementById(ids.rHidden) : null;
    const selectInput = ids.rSelectInput ? document.getElementById(ids.rSelectInput) : null;
    const widget = (window.PF && PF("rWidget")) || null;
    let prevR = readR();

    const handler = () => {
      state.r = readR();
      if (hidden) {
        hidden.value = state.r;
      }
      draw();
    };

    if (container) {
      container.addEventListener("change", handler);
      container.addEventListener("click", (e) => {
        const target = e.target;
        if (target) {
          const text = target.textContent || "";
          const parsed = parseFloat(text);
          if (Number.isFinite(parsed) && parsed > 0) {
            state.r = parsed;
            if (hidden) {
              hidden.value = parsed;
            }
            window.labCurrentR = parsed;
            prevR = parsed;
            draw();
            return;
          }
        }
        handler();
      });
    }
    if (selectInput) {
      selectInput.addEventListener("change", handler);
      selectInput.addEventListener("input", handler);
    }
    if (widget && widget.input && widget.input[0]) {
      widget.input[0].addEventListener("change", handler);
      widget.input[0].addEventListener("input", handler);
    }

    setInterval(() => {
      const current = readR();
      if (Math.abs(current - prevR) > 1e-9) {
        prevR = current;
        state.r = current;
        if (hidden) {
          hidden.value = current;
        }
        draw();
      }
    }, 250);
  }

  window.refreshGraph = draw;
  bindRadiusWatcher();
  draw();
})();
