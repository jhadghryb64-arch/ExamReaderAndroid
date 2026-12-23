function renderSummary(summary) {
  const info = document.getElementById("summaryInfo");
  info.innerHTML =
    "الإصدار (version.lock): <strong>" + (summary.version || "غير متوفر") + "</strong><br>" +
    "عدد التقييمات: <strong>" + (summary.assessmentsCount || 0) + "</strong><br>" +
    "ملفات التعريف: " +
    (summary.hasMetadata ? "✅ assessments.metadata " : "❌ assessments.metadata ") +
    (summary.hasType ? "✅ type.metadata " : "❌ type.metadata ") +
    (summary.hasSecurity ? "✅ security.metadata" : "❌ security.metadata");

  const list = document.getElementById("assessmentList");
  list.innerHTML = "";
  const items = summary.assessments || [];
  if (items.length === 0) {
    list.innerHTML = '<li style="color:#6b7280;font-size:14px;">لا توجد تقييمات محمّلة حالياً. اضغط "فتح حزمة" لاختيار ملف .exmz.</li>';
    return;
  }

  items.forEach(function (item) {
    const li = document.createElement("li");
    li.className = "list-item";
    li.innerHTML =
      '<span style="font-family:monospace;font-size:13px;">' + item.id + '</span>' +
      '<span class="badge">' + item.size + ' بايت</span>';
    li.addEventListener("click", function () {
      const content = JsBridge.getAssessment(item.id);
      document.getElementById("viewerTitle").textContent = "محتوى: " + item.id;
      document.getElementById("viewerBox").textContent = content || "(ملف فارغ أو بيانات ثنائية)";
    });
    list.appendChild(li);
  });
}

function showMeta(fileName) {
  const content = JsBridge.getMetadata(fileName);
  document.getElementById("viewerTitle").textContent = "البيانات الوصفية: " + fileName;
  document.getElementById("viewerBox").textContent = content || "(الملف غير موجود داخل الحزمة)";
}

window.onExmzLoaded = function (jsonString) {
  try {
    const summary = JSON.parse(jsonString);
    renderSummary(summary);
  } catch (e) {
    console.error("Failed to parse summary", e);
  }
};

document.addEventListener("DOMContentLoaded", function () {
  document.getElementById("pickBtn").addEventListener("click", function () {
    JsBridge.pickExmzFile();
  });
  renderSummary(JsBridge.getPackageSummary());
});
