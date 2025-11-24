import { formSchema } from "../js/modules/formSchema.js";
function detectCurrentForm() {
  return document.body.dataset.form;
}
function getFormFields(formKey) {
  if (!formKey || !formSchema.forms[formKey]) return [];
  return formSchema.forms[formKey].map(
    (fieldId) => formSchema.commonFields[fieldId]
  );
}
function createField(field) {
  const placeholderText = field.placeholder || `Enter ${field.title}`;
  let input = "";

  switch (field.inputType) {
    case "text":
    case "number":
    case "password":
    case "date":
      input = `<input type="${field.inputType}" id="${field.id}" placeholder="${placeholderText}"
        class="w-full bg-transparent border-2 border-blue-600 rounded-lg p-2 focus:outline-none focus:ring-2 focus:ring-blue-400 hover:bg-blue-50/20 placeholder-black transition-colors" />`;
      break;
    case "textarea":
      input = `<textarea id="${field.id}" placeholder="${placeholderText}"
        class="w-full bg-transparent border-2 border-blue-600 rounded-lg p-2 focus:outline-none focus:ring-2 focus:ring-blue-400 hover:bg-blue-50/20 placeholder-black transition-colors"></textarea>`;
      break;
    case "select":
      input = `<select id="${field.id}"
        class="w-full bg-transparent border-2 border-blue-600 rounded-lg p-2 focus:outline-none focus:ring-2 focus:ring-blue-400 hover:bg-blue-50/20 text-black transition-colors">
        <option value="">Select ${field.title}</option>
        ${field.options
          .map((opt) => `<option value="${opt.value}">${opt.text}</option>`)
          .join("")}
      </select>`;
      break;
    case "multiselect":
      input = `<select id="${field.id}" multiple
        class="w-full bg-transparent border-2 border-blue-600 rounded-lg p-2 focus:outline-none focus:ring-2 focus:ring-blue-400 hover:bg-blue-50/20 text-black transition-colors">
        ${field.options
          .map((opt) => `<option value="${opt.value}">${opt.text}</option>`)
          .join("")}
      </select>`;
      break;
    case "radio":
      input = field.options
        .map(
          (opt) =>
            `<label class="mr-4 cursor-pointer"><input type="radio" name="${field.id}" value="${opt.value}" class="mr-1">${opt.text}</label>`
        )
        .join("");
      break;
    case "checkbox":
      input = `<label><input type="checkbox" id="${field.id}" class="mr-2">${field.title}</label>`;
      break;
    case "file":
      input = `<input type="file" id="${field.id}" accept=".jpg,.jpeg,.png"
        class="w-full border-2 border-blue-600 rounded-lg p-2 bg-transparent focus:outline-none focus:ring-2 focus:ring-blue-400 hover:bg-blue-50/20 transition-colors" />`;
      break;
    default:
      input = `<input type="text" id="${field.id}" placeholder="${placeholderText}"
        class="w-full border-2 border-blue-600 rounded-lg p-2 focus:outline-none" />`;
  }
  return `<div class="mb-3">${input}<p id="${field.id}Error" class="text-red-500 text-sm hidden mt-1"></p></div>`;
}
function buildForm() {
  const form = $("#registrationForm");
  form.empty();
  if (!jsonData || !Array.isArray(jsonData)) return;
  jsonData.forEach((field) => {
    form.append(createField(field));
    if (
      [
        "text",
        "number",
        "password",
        "date",
        "textarea",
        "select",
        "multiselect",
        "file",
      ].includes(field.inputType)
    ) {
      $(`#${field.id}`).on("input change", function () {
        let value =
          field.inputType === "file"
            ? this.files[0]
            : field.inputType === "multiselect"
            ? $(this).val()
            : $(this).val();
        validateField(field, value);
      });
    }
    if (field.inputType === "checkbox") {
      $(`#${field.id}`).on("change", function () {
        validateField(field, $(this).is(":checked"));
      });
    }
    if (field.inputType === "radio") {
      $(`input[name=${field.id}]`).on("change", function () {
        validateField(field, $(`input[name=${field.id}]:checked`).val());
      });
    }
  });
}
function validateField(field, value) {
  let eMsg = "";
  if (field.inputType === "file" && field.mandatory) {
    if (!value) eMsg = `${field.title} is required.`;
    else {
      const file = value;
      const validExt = /\.(jpg|jpeg|png)$/i.test(file.name);
      const validSize = file.size <= 2 * 1024 * 1024;
      if (!validExt) eMsg = "Only JPG, JPEG, PNG files allowed.";
      else if (!validSize) eMsg = "File size must be less than 2MB.";
    }
  } else if (field.id === "date_of_birth" && value) {
    const dob = new Date(value);
    const today = new Date();
    let age = today.getFullYear() - dob.getFullYear();
    const m = today.getMonth() - dob.getMonth();
    if (m < 0 || (m === 0 && today.getDate() < dob.getDate())) age--;
    if (age < 18) eMsg = "You must be at least 18 years old.";
  } else if (
    field.mandatory &&
    (value === "" ||
      value === null ||
      value === undefined ||
      (Array.isArray(value) && value.length === 0))
  ) {
    eMsg = `${field.title} is required.`;
  } else if (field.regex && value && !field.regex.test(value)) {
    eMsg = field.errorMsg || `Invalid ${field.title}.`;
  }
  if (field.id === "confirm_password") {
    const pwd = $("#password").val();
    if (value !== pwd) eMsg = "Passwords do not match.";
  }
  if (eMsg) {
    $(`#${field.id}Error`).text(eMsg).removeClass("hidden");
    return false;
  } else {
    $(`#${field.id}Error`).addClass("hidden").text("");
    return true;
  }
}
function getFormData() {
  const data = {};
  let valid = true;

  jsonData.forEach((field) => {
    let value;
    if (field.inputType === "multiselect") value = $(`#${field.id}`).val();
    else if (field.inputType === "checkbox")
      value = $(`#${field.id}`).is(":checked");
    else if (field.inputType === "radio")
      value = $(`input[name=${field.id}]:checked`).val();
    else if (field.inputType === "file") value = $(`#${field.id}`)[0].files[0];
    else value = $(`#${field.id}`).val();

    if (!validateField(field, value)) valid = false;
    data[field.id] = value;
  });
  if (!valid) throw new Error("Validation failed");
  return data;
}
function showPopup(msg, type = "success") {
  const popup = $(`
    <div class="fixed top-4 left-1/2 transform -translate-x-1/2 z-50 px-6 py-3 rounded shadow-lg text-white text-center font-semibold ${
      type === "success" ? "bg-green-500" : "bg-red-500"
    }">
      ${msg}
    </div>
  `);
  $("body").append(popup);
  setTimeout(() => {
    popup.fadeOut(500, () => popup.remove());
  }, 5000);
}
let currentForm = detectCurrentForm();
let jsonData = getFormFields(currentForm);
$(document).ready(function () {
  let currentRole = "USER";
  if (!jsonData.length) {
    console.error("Form schema not found for this page!");
    return;
  }
  buildForm();
  $("#submitBtn").on("click", function (e) {
    e.preventDefault();
    let data;
    try {
      data = getFormData();
    } catch (err) {
      showPopup("Please correct the errors in the form.", "error");
      return;
    }
    data.role = currentRole;
    console.log("Sending:", data);
    $.ajax({
      url: "http://localhost:8080/Hotel_Reservation_System/RegisterServlet",
      method: "POST",
      data: JSON.stringify(data),
      contentType: "application/json",
      credentials: "include",
      xhrFields: { withCredentials: true }, 
      crossDomain: true,
      success: function (res) {
        if (res.status === "success") {
          showPopup("User registered successfully!");
          $("#registrationForm")[0].reset();
          setTimeout(() => (window.location.href = "login.html"), 2000);
        } else {
          showPopup(res.message, "error");
        }
      },
      error: function () {
        showPopup("Something went wrong. Please try again later.", "error");
      },
    });
  });
  $("#toggleLink").on("click", function () {
    if (currentForm === "userRegistration") {
      currentForm = "managerRegistration";
      currentRole = "MANAGER";
      jsonData = getFormFields(currentForm);
      $("#formHeading").text("Manager Registration");
      $(this).text("Switch to User Registration");
    } else {
      currentForm = "userRegistration";
      currentRole = "USER";
      jsonData = getFormFields(currentForm);
      $("#formHeading").text("User Registration");
      $(this).text("Switch to Manager Registration");
    }
    buildForm();
  });
});
function toggleFilledBackground() {
  $("input, textarea, select").each(function () {
    if ($(this).val() && $(this).val().length > 0) {
      $(this).addClass("bg-white");
      $(this).removeClass("bg-transparent");
    } else {
      $(this).removeClass("bg-white");
      $(this).addClass("bg-transparent");
    }
  });
}
toggleFilledBackground();
export function checkSession() {
  $.ajax({
    url: "http://localhost:8080/Hotel_Reservation_System/CheckSessionServlet",
    method: "GET",
    dataType: "json",
    xhrFields: { withCredentials: true },
    success: function (res) {
      if (res.status === "active") {
        console.log("User is logged in:", res.email, "Role:", res.role);
        showProfileMenu();
      } else {
        console.log("No active session. Redirecting to login...");
        hideProfileMenu();
        window.location.href = "login.html";
      }
    },
    error: function (xhr, status, error) {
      console.log("Session check failed:", status, error);
      hideProfileMenu();
      window.location.href = "login.html";
    },
  });
}
  $("#loginsubmitBtn").on("click", function (e) {
  e.preventDefault();
  let data;

  try {
    data = getFormData(); 
  } catch (err) {
    showPopup("Please fill in all required fields.", "error");
    return;
  }

  $.ajax({
    url: "http://localhost:8080/Hotel_Reservation_System/LoginServlet",
    method: "POST",
    data: JSON.stringify(data),
    contentType: "application/json",
    dataType: "json",
    xhrFields: { withCredentials: true },
    success: function (res) {
      console.log("Login Response:", res);

      if (res.status === "success") {
        const sessionData = {
          id: res.user.id,
          name: res.user.name,
          email: res.user.email,
          role: res.role,
          hotel_id: res.user.hotel_id,
        };
        sessionStorage.setItem("currentUser", JSON.stringify(sessionData));

        console.log("Session storage set:", sessionData);
        showPopup(res.message, "success");
        const base = "http://localhost:8080/Hotel_Reservation_System/Frontend/html";
        setTimeout(() => {
          let redirectURL;
          if (res.role === "ADMIN")
            redirectURL = `${base}/components/admin.html`;
          else if (res.role === "MANAGER")
            redirectURL = `${base}/components/manager.html`;
          else if (res.role === "USER")
            redirectURL = `${base}/pages/index.html`;
          else redirectURL = `${base}/pages/main.html`;

          console.log("Redirecting to:", redirectURL);
          window.location.href = redirectURL;
        }, 800);
      } else {
        console.log("Login failed:", res.message);
        showPopup(res.message, "error");
      }
    },
    error: function (xhr, status, err) {
      console.error("AJAX Error:", err);
      showPopup("Login failed! Please try again.", "error");
    },
  });
});
function startSessionCheck() {
  setInterval(() => {
    $.ajax({
      url: "http://localhost:8080/Hotel_Reservation_System/CheckSessionServlet",
      method: "GET",
      dataType: "json",
      xhrFields: { withCredentials: true },
      success: function (res) {
        if (res.status !== "active") {
          showPopup("Session expired! Redirecting to login.");
          window.location.href = "login.html";
        }
      },
      error: function () {
        window.location.href = "login.html";
      },
    });
  }, 60 * 5000);
}
$(document).ready(function () {
  startSessionCheck();
});
$(document).on("input change", "input, textarea, select", function () {
  toggleFilledBackground();
});
document.addEventListener("DOMContentLoaded", () => {
  const profileBtn = document.getElementById("profileBtn");
  const sidebar = document.getElementById("profileSidebar");
  const overlay = document.getElementById("sidebarOverlay");
  const closeBtn = document.getElementById("closeSidebar");
  if (profileBtn) {
    profileBtn.addEventListener("click", () => {
      sidebar.classList.remove("translate-x-full");
      overlay.classList.remove("hidden");
    });
  }
  if (closeBtn) {
    closeBtn.addEventListener("click", closeSidebar);
  }
  if (overlay) {
    overlay.addEventListener("click", closeSidebar);
  }
  function closeSidebar() {
    sidebar.classList.add("translate-x-full");
    overlay.classList.add("hidden");
  }
});
function updateUserInterface(user) {
  const authSection = document.getElementById("authSection");
  const userSection = document.getElementById("userSection");
  const welcomeUser = document.getElementById("welcomeUser");
  if (!authSection || !userSection || !welcomeUser) return;
  if (user) {
    authSection.classList.add("hidden");
    userSection.classList.remove("hidden");
    welcomeUser.textContent = user.fullname || user.email || "User";
  } else {
    userSection.classList.add("hidden");
    authSection.classList.remove("hidden");
  }
}
function openAccount() {
  closeSidebar();
  showPage("profile");
}
function openBookings() {
  closeSidebar();
  showPage("bookings");
}
document.addEventListener("DOMContentLoaded", () => {
  const today = new Date().toISOString().split("T")[0];
  const checkin = document.getElementById("checkinDate");
  const checkout = document.getElementById("checkoutDate");
  checkin.min = today;
  checkout.min = today;
  checkin.addEventListener("change", () => {
    checkout.min = checkin.value;
    if (checkout.value && checkout.value < checkin.value) {
      checkout.value = checkin.value;
    }
  });
  checkout.addEventListener("change", () => {
    if (checkin.value && checkout.value < checkin.value) {
      showPopup("Check-out date must be the same or after the check-in date.");
      checkout.value = checkin.value;
    }
  });
});
