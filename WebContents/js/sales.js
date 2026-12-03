/*
  관리자 매출 분석 — 일별 매출 추이 그래프 (admin/sales.jsp)
  #salesTable 의 각 줄(data-date · data-amount · data-orders)을 읽어 #salesChart 에 SVG 꺾은선을 그린다.
  표가 원본이자 대체 보기라서 그래프가 못 그려져도 값은 모두 표에 있다.
  마우스 · ← → 키로 날짜를 고르면 세로선과 말풍선이 그날 값을 보여준다.
*/
(function () {
	"use strict";

	var box = document.getElementById("salesChart");
	var table = document.getElementById("salesTable");
	if (!box || !table) {
		return;
	}
	var SVG = "http://www.w3.org/2000/svg";
	var HEIGHT = 280;
	var PAD = { top: 24, right: 16, bottom: 32, left: 64 };

	/* 표의 줄 → [{ date, amount, orders }] */
	var rows = Array.prototype.map.call(table.querySelectorAll("tbody tr[data-date]"), function (tr) {
		return {
			date: tr.getAttribute("data-date"),
			amount: Number(tr.getAttribute("data-amount")) || 0,
			orders: Number(tr.getAttribute("data-orders")) || 0
		};
	});
	if (rows.length === 0) {
		return;
	}

	var current = -1;   /* 지금 고른 날 (없으면 -1) */
	var geo = null;     /* 마지막으로 그린 좌표계 */

	/* 1,234,000 */
	function won(n) {
		return n.toLocaleString("ko-KR");
	}

	/* 축 눈금 글자 — 1만 이상은 "만" 단위 (0 / 50만 / 100만) */
	function tick(n) {
		return n >= 10000 ? won(n / 10000) + "만" : won(n);
	}

	/* 깔끔한 눈금 간격 — 1 · 1.5 · 2 · 2.5 · 3 · 5 × 10^k 중 눈금 4칸 이하로 최댓값을 덮는 가장 작은 값 */
	function niceStep(max) {
		var raw = max / 4;
		var mag = Math.pow(10, Math.floor(Math.log10(raw)));
		var steps = [1, 1.5, 2, 2.5, 3, 5, 10];
		for (var i = 0; i < steps.length; i++) {
			if (steps[i] * mag >= raw) {
				return steps[i] * mag;
			}
		}
		return 10 * mag;
	}

	/* SVG 요소 하나 만들기 */
	function el(name, attrs, parent) {
		var node = document.createElementNS(SVG, name);
		for (var key in attrs) {
			node.setAttribute(key, attrs[key]);
		}
		if (parent) {
			parent.appendChild(node);
		}
		return node;
	}

	/* 그래프 전체를 지금 폭에 맞춰 다시 그린다 */
	function draw() {
		var width = box.clientWidth;
		var max = Math.max.apply(null, rows.map(function (r) { return r.amount; }));
		var step = max > 0 ? niceStep(max) : 10000;
		var ticks = Math.max(1, Math.ceil(max / step));
		var top = step * ticks;
		var plotW = width - PAD.left - PAD.right;
		var plotH = HEIGHT - PAD.top - PAD.bottom;
		var x = function (i) {
			return PAD.left + (rows.length === 1 ? plotW / 2 : plotW * i / (rows.length - 1));
		};
		var y = function (v) {
			return PAD.top + plotH - plotH * v / top;
		};
		geo = { x: x, y: y, plotH: plotH, width: width };

		box.textContent = "";
		var svg = el("svg", { width: width, height: HEIGHT, viewBox: "0 0 " + width + " " + HEIGHT, "aria-hidden": "true" }, box);

		/* 가로 눈금선 · 금액 축 */
		for (var t = 0; t <= ticks; t++) {
			var gy = y(step * t);
			el("line", { x1: PAD.left, x2: width - PAD.right, y1: gy, y2: gy, "class": "admin_chart_grid" }, svg);
			el("text", { x: PAD.left - 8, y: gy + 4, "text-anchor": "end", "class": "admin_chart_axis" }, svg).textContent = tick(step * t);
		}

		/* 날짜 축 — 겹치지 않게 최대 7개만 */
		var every = Math.max(1, Math.ceil(rows.length / 7));
		rows.forEach(function (r, i) {
			if (i % every === 0 || i === rows.length - 1) {
				if (i !== rows.length - 1 && rows.length - 1 - i < every / 2) {
					return;
				}
				el("text", { x: x(i), y: HEIGHT - 10, "text-anchor": "middle", "class": "admin_chart_axis" }, svg)
					.textContent = r.date.slice(0, 5);
			}
		});

		/* 면(옅은 바탕) + 선 */
		var line = rows.map(function (r, i) { return (i === 0 ? "M" : "L") + x(i) + "," + y(r.amount); }).join(" ");
		var base = y(0);
		el("path", { d: line + " L" + x(rows.length - 1) + "," + base + " L" + x(0) + "," + base + " Z", "class": "admin_chart_area" }, svg);
		el("path", { d: line, "class": "admin_chart_line" }, svg);

		/* 최고 매출일 하나만 값을 바로 적는다 */
		if (max > 0) {
			var peak = rows.findIndex(function (r) { return r.amount === max; });
			el("circle", { cx: x(peak), cy: y(max), r: 4, "class": "admin_chart_dot" }, svg);
			var label = el("text", { x: x(peak), y: y(max) - 10, "class": "admin_chart_peak" }, svg);
			label.textContent = "최고 " + won(max) + "원";
			var anchor = x(peak) < PAD.left + 60 ? "start" : x(peak) > width - PAD.right - 60 ? "end" : "middle";
			label.setAttribute("text-anchor", anchor);
		}

		/* 고른 날 표시 — 세로선 · 점 (처음엔 숨김) */
		geo.cross = el("line", { y1: PAD.top, y2: PAD.top + plotH, "class": "admin_chart_cross", visibility: "hidden" }, svg);
		geo.dot = el("circle", { r: 5, "class": "admin_chart_dot admin_chart_focus", visibility: "hidden" }, svg);
		geo.tip = document.createElement("div");
		geo.tip.className = "admin_chart_tip";
		geo.tip.hidden = true;
		box.appendChild(geo.tip);
		if (current >= 0) {
			show(current);
		}
	}

	/* i 번째 날 값을 세로선 · 점 · 말풍선으로 보여준다 */
	function show(i) {
		current = i;
		var r = rows[i];
		var cx = geo.x(i);
		var cy = geo.y(r.amount);
		geo.cross.setAttribute("x1", cx);
		geo.cross.setAttribute("x2", cx);
		geo.cross.setAttribute("visibility", "visible");
		geo.dot.setAttribute("cx", cx);
		geo.dot.setAttribute("cy", cy);
		geo.dot.setAttribute("visibility", "visible");

		var tip = geo.tip;
		tip.textContent = "";
		var value = document.createElement("strong");
		value.textContent = won(r.amount) + "원";
		var meta = document.createElement("span");
		meta.textContent = r.date + " · 주문 " + r.orders + "건";
		tip.appendChild(value);
		tip.appendChild(meta);
		tip.hidden = false;
		var left = cx + 12;
		if (left + tip.offsetWidth > geo.width) {
			left = cx - 12 - tip.offsetWidth;
		}
		tip.style.left = left + "px";
		tip.style.top = Math.max(0, cy - tip.offsetHeight / 2) + "px";
	}

	/* 고른 날 표시 지우기 */
	function hide() {
		current = -1;
		geo.cross.setAttribute("visibility", "hidden");
		geo.dot.setAttribute("visibility", "hidden");
		geo.tip.hidden = true;
	}

	/* 마우스 x 좌표 → 가장 가까운 날 */
	box.addEventListener("pointermove", function (e) {
		var px = e.clientX - box.getBoundingClientRect().left;
		var best = 0;
		rows.forEach(function (r, i) {
			if (Math.abs(geo.x(i) - px) < Math.abs(geo.x(best) - px)) {
				best = i;
			}
		});
		show(best);
	});
	box.addEventListener("pointerleave", hide);

	/* 키보드 — ← → 로 하루씩, 포커스를 잃으면 숨김 */
	box.addEventListener("keydown", function (e) {
		if (e.key === "ArrowRight" || e.key === "ArrowLeft") {
			e.preventDefault();
			var next = current < 0 ? rows.length - 1 : current + (e.key === "ArrowRight" ? 1 : -1);
			show(Math.min(rows.length - 1, Math.max(0, next)));
		}
	});
	box.addEventListener("blur", hide);

	draw();
	window.addEventListener("resize", draw);
})();
