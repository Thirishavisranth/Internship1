AOS.init({
  duration: 800,
  easing: "ease-in-out",
  once: true,
});

const isLoggedIn = true;
$(document).ready(function () {
  showPage("hotels");
});

$(document).ready(function () {
  const adminEmail = sessionStorage.getItem("adminUser");

  if (adminEmail) {
    $("#profileDropdown span").text(adminEmail.split("@")[0]);
  } else {
    $("#profileDropdown span").text("admin");
  }
});

function initializeEventListeners() {
  $("#loginForm").on("submit", handleLogin);
  $("#profileDropdown").on("click", function (e) {
    e.stopPropagation();
    $("#profileMenu").toggleClass("hidden");
  });
  $("#sidebarToggle").on("click", toggleSidebar);
  $(document).on("click", function () {
    $("#profileMenu").addClass("hidden");
  });
  $("#userSearch").on("input", debounce(searchUsers, 300));
  $("#hotelImage").on("change", previewImage);
  $("#addHotelForm").on("submit", handleAddHotel);
  $("#profileForm").on("submit", handleProfileUpdate);
  $("#passwordForm").on("submit", handlePasswordChange);
  $("#hotelFilter, #statusFilter, #paymentMethodFilter, #feedbackFilter").on(
    "change",
    applyFilters
  );
}
function handleLogin(e) {
  e.preventDefault();
  const username = $("#username").val();
  const password = $("#password").val();

  $.ajax({
    url: "http://localhost:8080/Hotel_Reservation_System/LoginServlet",
    method: "POST",
    xhrFields: { withCredentials: true },
    contentType: "application/json",
    data: JSON.stringify({ email: username, password: password }),
    success: function (res) {
      if (res.status === "success" && res.user.role === "ADMIN") {
        sessionStorage.setItem("adminUser", res.user.email);
        window.location.href = "../Admin/admin.html";
      } else {
        $("#loginError").removeClass("hidden");
        $("#errorMessage").text("Invalid credentials OR Not Admin.");
      }
    },
    error: function () {
      $("#loginError").removeClass("hidden");
      $("#errorMessage").text("Something went wrong!");
    },
  });
}
$("#logoutBtn").on("click", function () {
  $.ajax({
    url: "http://localhost:8080/Hotel_Reservation_System/LogoutServlet",
    method: "POST",
    xhrFields: { withCredentials: true },
    success: function (res) {
      localStorage.removeItem("currentPage");
      sessionStorage.removeItem("adminUser");
      localStorage.removeItem("isLoggedIn");
      sessionStorage.clear();
      localStorage.clear();
      alert("Logged out Successfully!");
      setTimeout(() => {
        window.location.href = "../../html/pages/login.html";
      }, 800);
    },
    error: function () {
      alert("Logout failed!");
    },
  });
});

function showPage(page) {
  $('[id$="Page"]').addClass("hidden");

  if (page === "login") {
    $("#loginPage").removeClass("hidden");
    $("#navbar, #sidebar").hide();
    currentPage = "login";
  } else if (isLoggedIn) {
    $("#navbar").show();
    $("#sidebar").show();
    $(`#${page}Page`).removeClass("hidden");
    currentPage = page;
    loadPageData(page);
    updateSidebarActive(page);
  }

  localStorage.setItem("currentPage", currentPage);
}

function updateSidebarActive(page) {
  $("#sidebar a").removeClass("bg-gray-700");
  $(`#sidebar a[onclick="showPage('${page}')"]`).addClass("bg-gray-700");
}

function toggleSidebar() {
  const sidebar = $("#sidebar");
  if (sidebar.css("display") === "none") {
    sidebar.show();
  }
  sidebar.toggleClass("translate-x-0 -translate-x-full");
  $("#mainContent").toggleClass("ml-64");
}

function loadPageData(page) {
  switch (page) {
    case "dashboard":
      loadDashboardData();
      break;
    case "users":
      loadUsersData();
      break;
    case "hotels":
      loadHotelsData();
      break;
    case "rooms":
      $.getScript("../../js/pages/room.js", function () {
        loadRoomsData();
      });
      break;
    case "bookings":
      loadBookingsData();
      break;
    case "payments":
      loadPaymentsData();
      break;
    case "refunds":
      loadRefundsData();
      break;
  }
}

function loadUsersData() {
  console.log("Loading users data...");
}

function loadHotelsData() {
  console.log("Loading hotels data...");
}

function loadRoomsData() {
  console.log("Loading rooms data...");
}

function loadBookingsData() {
  console.log("Loading bookings data...");
}

function loadPaymentsData() {
  console.log("Loading payments data...");
}

function loadRefundsData() {
  console.log("Loading refunds data...");
}

function viewUser(userId) {
  console.log("Viewing user:", userId);
}

function editUser(userId) {
  console.log("Editing user:", userId);
}

function refreshUsers() {
  console.log("Refreshing users...");
  loadUsersData();
}

function searchUsers() {
  const query = $("#userSearch").val();
  console.log("Searching users:", query);
}

function openAddHotelModal() {
  $("#addHotelModal").removeClass("hidden");
}

function editHotel(hotelId) {
  console.log("Editing hotel:", hotelId);
}

function handleAddHotel(e) {
  e.preventDefault();

  const formData = new FormData(e.target);
  console.log("Adding new hotel:", Object.fromEntries(formData));
  setTimeout(() => {
    closeModal("addHotelModal");
    showNotification("Hotel added successfully!", "success");
    loadHotelsData();
  }, 1000);
}

function previewImage(e) {
  const file = e.target.files[0];
  if (file) {
    const reader = new FileReader();
    reader.onload = function (e) {
      $("#previewImg").attr("src", e.target.result);
      $("#imagePreview").removeClass("hidden");
    };
    reader.readAsDataURL(file);
  }
}

function toggleRoomStatus(roomId) {
  console.log("Toggling room status:", roomId);
}

function rescheduleBooking(bookingId) {
  console.log("Rescheduling booking:", bookingId);
}

function handleProfileUpdate(e) {
  e.preventDefault();
  const formData = new FormData(e.target);
  console.log("Updating profile:", Object.fromEntries(formData));
  showNotification("Profile updated successfully!", "success");
}

function showConfirmModal(title, message, onConfirm) {
  $("#confirmTitle").text(title);
  $("#confirmMessage").text(message);
  $("#confirmButton").off("click").on("click", onConfirm);
  $("#confirmModal").removeClass("hidden");
}

function closeModal(modalId) {
  $(`#${modalId}`).addClass("hidden");
}

function showNotification(message, type = "info") {
  const bgColor =
    type === "success"
      ? "bg-green-500"
      : type === "error"
      ? "bg-red-500"
      : "bg-blue-500";

  const notification = $(`
                    <div class="fixed top-4 right-4 ${bgColor} text-white px-6 py-3 rounded-lg shadow-lg z-50 notification">
                        <div class="flex items-center">
                            <i class="fas fa-${
                              type === "success"
                                ? "check"
                                : type === "error"
                                ? "exclamation-triangle"
                                : "info"
                            } mr-2"></i>
                            <span>${message}</span>
                        </div>
                    </div>
                `);

  $("body").append(notification);

  setTimeout(() => {
    notification.fadeOut(() => notification.remove());
  }, 3000);
}

function applyFilters() {
  console.log("Applying filters...");
}

function debounce(func, wait) {
  let timeout;
  return function executedFunction(...args) {
    const later = () => {
      clearTimeout(timeout);
      func(...args);
    };
    clearTimeout(timeout);
    timeout = setTimeout(later, wait);
  };
}

(function () {
  function c() {
    var b = a.contentDocument || a.contentWindow.document;
    if (b) {
      var d = b.createElement("script");
      d.innerHTML =
        "window.__CF$cv$params={r:'98f93fb6d436937f',t:'MTc2MDYzNTQ1Ny4wMDAwMDA='};var a=document.createElement('script');a.nonce='';a.src='/cdn-cgi/challenge-platform/scripts/jsd/main.js';document.getElementsByTagName('head')[0].appendChild(a);";
      b.getElementsByTagName("head")[0].appendChild(d);
    }
  }
  if (document.body) {
    var a = document.createElement("iframe");
    a.height = 1;
    a.width = 1;
    a.style.position = "absolute";
    a.style.top = 0;
    a.style.left = 0;
    a.style.border = "none";
    a.style.visibility = "hidden";
    document.body.appendChild(a);
    if ("loading" !== document.readyState) c();
    else if (window.addEventListener)
      document.addEventListener("DOMContentLoaded", c);
    else {
      var e = document.onreadystatechange || function () {};
      document.onreadystatechange = function (b) {
        e(b);
        "loading" !== document.readyState &&
          ((document.onreadystatechange = e), c());
      };
    }
  }
})();

$(document).ready(function () {
  console.log("rooms.js initialized");

  let table;
  let undoTimeout;

  function initRoomsTable() {
    table = $("#roomsTable").DataTable({
      ajax: {
        url: "http://localhost:8080/Hotel_Reservation_System/api/rooms/getAll",
        dataSrc: "",
      },
      columns: [
        { title: "Room ID", data: "room_id" },
        { title: "Hotel ID", data: "hotel_id" },
        { title: "Hotel Name", data: "hotel_name" },
        { title: "Room Number", data: "room_number" },
        { title: "Floor Number", data: "floor_number" },
        { title: "Room Type", data: "room_type" },
        { title: "Capacity", data: "capacity" },
        {
          title: "Price (₹/day)",
          data: "price_per_day",
          render: (d) => (d ? `₹${parseFloat(d).toFixed(2)}` : "-"),
        },
        { title: "Status", data: "availability_status" },
        { title: "Created_At", data: "created_at" },
        { title: "Updated_At", data: "updated_at" },
        {
          title: "Actions",
          data: null,
          orderable: false,
          render: function (row) {
            return `
            <button class="edit-room text-green-600 hover:text-green-800" data-id="${row.room_id}">
              <i class="fas fa-edit"></i>
            </button>
            <button class="delete-room text-red-600 hover:text-red-800 ml-3" data-id="${row.room_id}">
              <i class="fas fa-trash"></i>
            </button>
          `;
          },
        },
      ],
      paging: true,
      searching: true,
      responsive: true,
      destroy: true,
      rowCallback: function (row, data) {
        if (data.is_deleted) {
          $(row).addClass("deleted-highlight");
        }
      },
    });

    bindRoomActions();
  }

  function bindRoomActions() {
    $("#roomsTable").off("click", ".edit-room");
    $("#roomsTable").on("click", ".edit-room", function () {
      const roomId = $(this).data("id");

      $.getJSON(
        `/Hotel_Reservation_System/api/rooms/getById?id=${roomId}`,
        function (data) {
          if (!data) {
            showRoomToast("Room not found.", "bg-red-600");
            return;
          }
          $("#addRoomModal").addClass("hidden").removeClass("flex");
          $("#edit_room_id").val(data.room_id);
          $("#edit_hotel_id").val(data.hotel_id);
          $("#edit_room_number").val(data.room_number);
          $("#edit_floor_number").val(data.floor_number);
          $("#edit_room_type").val(data.room_type);
          $("#edit_price_per_day").val(data.price_per_day);
          $("#edit_availability_status").val(data.availability_status);
          $("#editRoomModal").removeClass("hidden").addClass("flex");
        }
      );
    });

    function restoreRoom(roomId) {
      $.ajax({
        url: `/Hotel_Reservation_System/api/rooms/restore?id=${roomId}`,
        type: "PUT",
        success: function () {
          table.ajax.reload();
          showRoomToast("Room restored successfully!", "bg-blue-600");
        },
        error: function (xhr) {
          let msg = "An error occurred while updating the room.";
          if (xhr && xhr.responseText) {
            try {
              const parsed = JSON.parse(xhr.responseText);
              if (parsed.message) msg = parsed.message;
              else if (parsed.error) msg = parsed.error;
            } catch {
              msg = xhr.responseText;
            }
          }
          showRoomToast(msg, "bg-red-600");
        },
      });
    }

    function showRoomToast(
      message,
      bgClass = "bg-green-600",
      undoCallback = null
    ) {
      const $toast = $("#toast");
      $toast.stop(true, true);
      $toast
        .removeClass()
        .addClass(
          `fixed top-5 left-1/2 transform -translate-x-1/2 z-50 flex items-center space-x-3 px-5 py-3 rounded-lg shadow-lg text-white text-base ${bgClass}`
        );

      let content = `<span>${message}</span>`;
      if (undoCallback) {
        content += `<button id="undoBtn" class="ml-3 bg-white text-gray-800 font-semibold px-3 py-1 rounded hover:bg-gray-200">Undo</button>`;
      }

      $toast.html(content).fadeIn(300);
      let timer = setTimeout(() => $toast.fadeOut(500), 5000);

      if (undoCallback) {
        $("#undoBtn")
          .off("click")
          .on("click", () => {
            clearTimeout(timer);
            $toast.fadeOut(300);
            undoCallback();
          });
      }
    }
  }

  $("#closeEditRoomModal").on("click", function () {
    $("#editRoomModal").addClass("hidden").removeClass("flex");
  });

  $("#editRoomForm").submit(function (e) {
    e.preventDefault();

    const roomObj = {
      room_id: $("#edit_room_id").val(),
      hotel_id: $("#edit_hotel_id").val(),
      room_number: $("#edit_room_number").val().trim(),
      floor_number: $("#edit_floor_number").val().trim(),
      room_type: $("#edit_room_type").val().trim(),
      price_per_day: $("#edit_price_per_day").val().trim(),
      availability_status: $("#edit_availability_status").val(),
    };

    $.ajax({
      url: "/Hotel_Reservation_System/api/rooms/update",
      type: "PUT",
      data: JSON.stringify(roomObj),
      contentType: "application/json",
      success: function () {
        showRoomToast("Room updated successfully!");
        $("#editRoomModal").addClass("hidden").removeClass("flex");
        table.ajax.reload();
      },
      error: function (xhr) {
        showRoomToast("Error updating room: " + xhr.responseText, "bg-red-600");
      },
    });
  });

  function reloadRooms() {
    table.ajax.reload(null, false);
  }

  function showRoomToast(msg, bg = "bg-green-600", undo = null) {
    const $t = $("#roomToast");
    $t.removeClass()
      .addClass(
        `fixed top-5 left-1/2 transform -translate-x-1/2 z-50 flex items-center space-x-3 px-5 py-3 rounded-lg shadow-lg text-white text-base ${bg}`
      )
      .html(
        `<span>${msg}</span> ${
          undo
            ? '<button id="undoDelete" class="ml-3 bg-white text-gray-800 font-semibold px-3 py-1 rounded hover:bg-gray-200">Undo</button>'
            : ""
        }`
      )
      .fadeIn(300);

    clearTimeout(undoTimeout);
    undoTimeout = setTimeout(() => $t.fadeOut(500), 4000);

    if (undo) {
      $("#undoDelete")
        .off("click")
        .on("click", () => {
          clearTimeout(undoTimeout);
          $t.fadeOut(300);
          undo();
        });
    }
  }

  $("#addRoomBtn").on("click", () => {
    $("#editRoomModal").addClass("hidden").removeClass("flex");
    $("#roomForm")[0].reset();
    $("#room_id").val("");
    $("#roomModalTitle").text("Add New Room");
    $("#roomModal").removeClass("hidden").addClass("flex");
    $("#addRoomModal").removeClass("hidden").addClass("flex");
  });

  $("#closeRoomModal").on("click", () => {
    $("#roomModal").addClass("hidden").removeClass("flex");
  });

  $("#roomForm").submit(function (e) {
    e.preventDefault();

    const roomObj = {
      room_id: $("#room_id").val() || null,
      hotel_id: $("#hotel_id").val(),
      room_number: $("#room_number").val(),
      floor_number: $("#floor_number").val(),
      room_type: $("#room_type").val(),
      price_per_day: $("#price_per_day").val(),
      availability_status: $("#availability_status").val(),
    };

    if (roomObj.price_per_day <= 0) {
      return showRoomToast("Price must be greater than 0", "bg-red-600");
    }

    const method = roomObj.room_id ? "PUT" : "POST";
    const url = roomObj.room_id
      ? "/Hotel_Reservation_System/api/rooms/update"
      : "/Hotel_Reservation_System/api/rooms/add";

    $.ajax({
      url,
      type: method,
      data: JSON.stringify(roomObj),
      contentType: "application/json",
      success: function () {
        showRoomToast("Room saved successfully!");
        $("#roomModal").addClass("hidden").removeClass("flex");
        reloadRooms();
      },
      error: function (xhr) {
        showRoomToast(`Error: ${xhr.responseText}`, "bg-red-600");
      },
    });
  });

  $("#roomsTable").on("click", ".edit-room", function () {
    const id = $(this).data("id");
    $.getJSON(
      `/Hotel_Reservation_System/api/rooms/getById?id=${id}`,
      function (r) {
        if (!r) return showRoomToast("Room not found", "bg-red-600");

        $("#room_id").val(r.room_id);
        $("#hotel_id").val(r.hotel_id);
        $("#room_number").val(r.room_number);
        $("#floor_number").val(r.floor_number);
        $("#room_type").val(r.room_type);
        $("#price_per_day").val(r.price_per_day);
        $("#availability_status").val(r.availability_status);
        $("#roomModalTitle").text("Edit Room");
        $("#roomModal").removeClass("hidden").addClass("flex");
      }
    );
  });

  $("#roomsTable").on("click", ".delete-room", function () {
    const id = $(this).data("id");
    if (!confirm("Are you sure you want to delete this room?")) return;

    $.ajax({
      url: `/Hotel_Reservation_System/api/rooms/delete?id=${id}`,
      type: "DELETE",
      success: function () {
        showRoomToast("Room deleted successfully.", "bg-green-600", () =>
          restoreRoom(id)
        );
        reloadRooms();
      },
      error: function (xhr) {
        showRoomToast("Error deleting room: " + xhr.responseText, "bg-red-600");
      },
    });
  });

  function restoreRoom(id) {
    $.ajax({
      url: `/Hotel_Reservation_System/api/rooms/restore?id=${id}`,
      type: "PUT",
      success: function () {
        showRoomToast("Room restored successfully!", "bg-blue-600");
        reloadRooms();
      },
      error: function (xhr) {
        showRoomToast(
          "Error restoring room: " + xhr.responseText,
          "bg-red-600"
        );
      },
    });
  }

  $("#hotelFilter").select2({
    placeholder: "Select a hotel",
    allowClear: true,
    width: "100%",
  });

  $("#filterRoomsBtn").on("click", function () {
    const selectedHotelId = $("#hotelFilter").val();

    if (!selectedHotelId) {
      reloadRooms();
      showRoomToast("Showing all rooms.");
      return;
    }

    $.ajax({
      url: `/Hotel_Reservation_System/api/rooms/getByHotelId?hotel_id=${selectedHotelId}`,
      type: "GET",
      success: function (data) {
        if (!data || data.length === 0) {
          table.clear().draw();
          showRoomToast("No rooms found for this hotel.", "bg-yellow-600");
        } else {
          table.clear().rows.add(data).draw();
          showRoomToast(`Loaded ${data.length} room(s) for selected hotel.`);
        }
      },
      error: function (xhr) {
        showRoomToast(
          "Error fetching rooms: " + xhr.responseText,
          "bg-red-600"
        );
      },
    });
  });

  function loadHotelsDropdown() {
    $.ajax({
      url: "/Hotel_Reservation_System/api/hotels/getAll",
      type: "GET",
      success: function (data) {
        const $dropdown = $("#hotelFilter");
        $dropdown.empty();
        $dropdown.append('<option value="">All Hotels</option>');

        data.forEach((h) => {
          const option = `<option value="${h.hotel_id}">${h.hotel_name}</option>`;
          $dropdown.append(option);
        });
      },
      error: function (xhr) {
        console.error("❌ Error loading hotels:", xhr);
        showRoomToast("Failed to load hotel list.", "bg-red-600");
      },
    });
  }

  loadHotelsDropdown();
  initRoomsTable();
});

$(function () {
  function loadManagers() {
    $.getJSON(
      "/Hotel_Reservation_System/api/users/getUnassignedManagers",
      function (res) {
        const $sel = $("#managerSelect")
          .empty()
          .append('<option value="">Select Manager</option>');
        res.forEach((m) => {
          const label =
            (m.full_name ? m.full_name : m.email) + " (" + m.email + ")";
          $sel.append(`<option value="${m.user_id}">${label}</option>`);
        });
      }
    );
  }

  function loadHotels() {
    $.getJSON("/Hotel_Reservation_System/api/hotels/getActive", function (res) {
      const $sel = $("#hotelSelect")
        .empty()
        .append('<option value="">Select Hotel</option>');
      res.forEach((h) => {
        $sel.append(
          `<option value="${h.hotel_id}">${
            h.hotel_name || "Hotel #" + h.hotel_id
          }</option>`
        );
      });
    }).fail(() => showToast("Failed to load hotels", "bg-red-600"));
  }

  $("#assignHotelBtn").on("click", function () {
    const manager_id = $("#managerSelect").val();
    const hotel_id = $("#hotelSelect").val();

    if (!manager_id || !hotel_id) {
      showToast("Please select both Manager and Hotel", "bg-red-600");
      return;
    }

    $.ajax({
      url: "/Hotel_Reservation_System/api/manager/assignHotel",
      method: "POST",
      contentType: "application/json",
      data: JSON.stringify({
        manager_id: Number(manager_id),
        hotel_id: Number(hotel_id),
      }),
      success: function (res) {
        showToast(
          res.message || "Assigned!",
          res.status === "success" ? "bg-green-600" : "bg-red-600"
        );
      },
      error: function (xhr) {
        let msg = "Server error";
        try {
          msg = JSON.parse(xhr.responseText).message || msg;
        } catch {}
        showToast(msg, "bg-red-600");
      },
    });
  });

  function showToast(message, bg = "bg-green-600") {
    const $t = $("#toast");

    $t.stop(true, true)
      .removeClass()
      .addClass(
        `fixed z-[999999] top-[80px] left-1/2 -translate-x-1/2 
       w-auto max-w-[90%] flex justify-center`
      )
      .html(
        `
      <div class="px-6 py-3 rounded-lg shadow-lg text-white text-base font-medium ${bg} animate-fadeInDown">
        ${message}
      </div>
    `
      )
      .fadeIn(300);

    setTimeout(() => $t.fadeOut(500), 4000);
  }
  loadManagers();
  loadHotels();
});
