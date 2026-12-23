(function (global) {
  const isAndroid = typeof global.AndroidBridge !== "undefined";

  const JsBridge = {
    isNative: isAndroid,

    isActivated: function () {
      if (isAndroid) return global.AndroidBridge.isActivated();
      return localStorage.getItem("mock_activated") === "true";
    },

    activateApp: function (code) {
      if (isAndroid) {
        return JSON.parse(global.AndroidBridge.activateApp(code));
      }
      if ((code || "").trim().length >= 6) {
        localStorage.setItem("mock_activated", "true");
        return { ok: true, message: "تم التفعيل بنجاح (وضع المتصفح)" };
      }
      return { ok: false, message: "رمز التفعيل غير صالح" };
    },

    getDeviceId: function () {
      if (isAndroid) return global.AndroidBridge.getDeviceId();
      return "MOCK-DEVICE-01";
    },

    pickExmzFile: function () {
      if (isAndroid) {
        global.AndroidBridge.pickExmzFile();
      } else {
        alert("في بيئة الأندرويد سيتم فتح منتقي الملفات لاختيار حزمة .exmz");
      }
    },

    getPackageSummary: function () {
      if (isAndroid) return JSON.parse(global.AndroidBridge.getPackageSummary());
      return {
        hasMetadata: true,
        hasSecurity: true,
        hasType: true,
        version: "1.0.0",
        assessmentsCount: 2,
        assessments: [
          { id: "Ea6f24a38b45b835f020190313959e98e", size: 9796 },
          { id: "Ef25d719c166692c023b639be0ac3b4e2", size: 30604 }
        ]
      };
    },

    getMetadata: function (name) {
      if (isAndroid) return global.AndroidBridge.getMetadata(name);
      return JSON.stringify({ info: "نموذج بيانات وصفية لـ " + name }, null, 2);
    },

    getAssessment: function (id) {
      if (isAndroid) return global.AndroidBridge.getAssessment(id);
      return "محتوى تجريبي لملف التقييم: " + id;
    },

    goMain: function () {
      if (isAndroid) global.AndroidBridge.navigateToMain();
      else window.location.href = "main.html";
    },

    goActivation: function () {
      if (isAndroid) global.AndroidBridge.navigateToActivation();
      else window.location.href = "activation.html";
    }
  };

  global.JsBridge = JsBridge;
})(window);
