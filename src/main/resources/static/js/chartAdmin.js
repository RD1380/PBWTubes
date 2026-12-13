const chartSlices = document.getElementById("chart-slices");

const colorPalette = ["#FF1F48", "#E97135","#FFFB2E", "#7FED40", "#4AE352", "#52D8DA", "#50A2DC","#B735F8","#ff5ec9","#b86623",];

function renderPieChart(data) {
  if (!chartSlices) return;
  chartSlices.innerHTML = "";

  if (!Array.isArray(data) || data.length === 0) return;

  // Urutkan dari value terbesar dan batasi maksimal 10 slice
  const chartData = [...data]
    .sort((a, b) => Number(b.value || 0) - Number(a.value || 0))
    .slice(0, 10);

  const radius = 50;
  const strokeWidth = radius * 2;
  const circumference = 2 * Math.PI * radius;
  const totalValue = chartData.reduce((sum, item) => sum + Number(item.value || 0), 0);

  if (totalValue <= 0) return;

  let accumulatedLength = 0;

  chartData.forEach((item, index) => {
    const val = Number(item.value || 0);
    if (val <= 0) return;

    const slice = document.createElementNS("http://www.w3.org/2000/svg", "circle");
    const sliceLength = (val / totalValue) * circumference;
    const sliceColor = item.color || colorPalette[index % colorPalette.length];

    slice.setAttribute("cx", 100);
    slice.setAttribute("cy", 100);
    slice.setAttribute("r", radius);
    slice.setAttribute("fill", "none");
    slice.setAttribute("stroke", sliceColor);
    slice.setAttribute("stroke-width", strokeWidth);
    slice.setAttribute("stroke-dasharray", `${sliceLength} ${circumference}`);
    slice.setAttribute("stroke-dashoffset", -accumulatedLength);
    slice.setAttribute("transform", "rotate(-90 100 100)");

    slice.dataset.nama = item.nama;
    slice.dataset.value = val;

    chartSlices.appendChild(slice);

    const midLength = accumulatedLength + sliceLength / 2;
    const angle = (midLength / circumference) * 2 * Math.PI - Math.PI / 2;
    const textX = 100 + 62 * Math.cos(angle);
    const textY = 100 + 62 * Math.sin(angle);

    const label = document.createElementNS("http://www.w3.org/2000/svg", "text");
    label.setAttribute("x", textX);
    label.setAttribute("y", textY);
    label.setAttribute("text-anchor", "middle");
    label.setAttribute("dominant-baseline", "middle");
    label.setAttribute("font-size", "9");
    label.setAttribute("font-weight", "bold");
    label.setAttribute("fill", "#000000");
    label.textContent = item.nama;

    chartSlices.appendChild(label);

    accumulatedLength += sliceLength;
  });
}

renderPieChart(dummyData);

// data grafik diambil dari server (AdminController /admin/tags/stats)
fetch("/admin/tags/stats").then((res) => res.json()).then((data) => renderPieChart(data)).catch(() => {});
