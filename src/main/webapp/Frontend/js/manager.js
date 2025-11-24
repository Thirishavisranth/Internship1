let hotelMeta = null;
$(document).ready(function () {
	$("#homePageBtn").click(function(){
    window.location.href = "http://localhost:8080/Hotel_Reservation_System/Frontend/html/pages/index.html";
    });
    $("#navbar").show();
    $("#mainContent").addClass("mt-20");

    let currentUser = JSON.parse(sessionStorage.getItem("currentUser")) || null;
    let managerName;

    if (currentUser && currentUser.email) {
        managerName = currentUser.email.split("@")[0]; 
    } else {
        managerName = "Manager";
    }
    if(currentUser && currentUser.role && currentUser.role.toUpperCase() === "MANAGER") {
    $.getJSON(`/Hotel_Reservation_System/api/users/getManagerHotelName?id=${currentUser.id}`, function(res){
        if(res.hotel_name){
            $("#manageRoomHeaderHotelName").text(" | Hotel : " + res.hotel_name);
        }
    });
    
		$.getJSON(`/Hotel_Reservation_System/api/manager/rooms/hotelMeta?manager_id=${currentUser.id}`, function(res) {
			hotelMeta = res;
			$("#mgr_floor_number").attr("min", 1);
			$("#mgr_floor_number").attr("max", res.no_of_floors);

			let types = res.room_types.split(",");
			$("#mgr_room_type_box").empty();

			types.forEach(t => {
				$("#mgr_room_type_box").append(`
                <label class="flex items-center gap-2">
                     <input type="radio" name="mgr_room_type_radio" value="${t.trim()}" required>
                     <span>${t.trim()}</span>
                </label>
                `);
			});

			$("#mgr_capacity").attr("min", res.capacityMin);
			$("#mgr_capacity").attr("max", res.capacityMax);
		});
		
		$("#mgr_room_number").on("input", function() {
			const num = $(this).val();
			const currentUser = JSON.parse(sessionStorage.getItem("currentUser"));

			if (!num) {
				$("#roomNumErr").addClass("hidden").text("");
				return;
			}

			$.get(`/Hotel_Reservation_System/api/manager/rooms/checkRoomNumber?manager_id=${currentUser.id}&room_number=${num}`, function(res) {
				if (res.exists) {
					$("#mgr_room_number").addClass("border-red-500");
					if ($("#add_dup_msg").length == 0) {
						$("#mgr_room_number").after(`<p id="add_dup_msg" class="text-red-600 text-sm mt-1">Room number already exists!</p>`);
					}
					$("#managerRoomForm button[type='submit']").prop("disabled", true);
				} else {
					$("#mgr_room_number").removeClass("border-red-500");
					$("#add_dup_msg").remove();
					$("#managerRoomForm button[type='submit']").prop("disabled", false);
				}
			});
		});
		$("#mgr_edit_room_number").on("input", function() {
			const num = $(this).val();
			if (!num) return;
			const currentUser = JSON.parse(sessionStorage.getItem("currentUser"));
			$.get(`/Hotel_Reservation_System/api/manager/rooms/checkRoomNumber?manager_id=${currentUser.id}&room_number=${num}`, function(res) {			
				let old = Number($("#mgr_edit_room_id").val());
				let isDuplicate = false;
				if (res.exists) {
					let row = table.rows().data().toArray().find(x => x.room_number == num && x.room_id != old);
					if (row) isDuplicate = true;
				}
				if (isDuplicate) {
					$("#mgr_edit_room_number").addClass("border-red-500");
					if ($("#edit_dup_msg").length == 0) {
						$("#mgr_edit_room_number").after(`<p id="edit_dup_msg" class="text-red-600 text-sm mt-1">Room number already exists!</p>`);
					}
					$("#managerEditRoomForm button[type='submit']").prop("disabled", true);
				} else {
					$("#mgr_edit_room_number").removeClass("border-red-500");
					$("#edit_dup_msg").remove();
					$("#managerEditRoomForm button[type='submit']").prop("disabled", false);
				}
			});
		});
	}

    $("#profileDropdown span").text(managerName);
    $("#sidebarToggle").on("click", function () {
        $("#sidebar").toggleClass("-translate-x-56");
        if ($("#sidebar").hasClass("-translate-x-56")) {
            $("#mainContent").removeClass("ml-52").addClass("ml-0");
        } else {
            $("#mainContent").removeClass("ml-0").addClass("ml-52");
        }
    });

    $("#profileDropdown").on("click", function () {
        $("#profileMenu").toggleClass("hidden");
    });

    $(document).on("click", function (e) {
        if (!$(e.target).closest("#profileDropdown").length) {
            $("#profileMenu").addClass("hidden");
        }
    });
    
	$("#logoutBtn").on("click", function() {
		$.ajax({
			url: "http://localhost:8080/Hotel_Reservation_System/LogoutServlet",
			method: "POST",
			xhrFields: { withCredentials: true },
			success: function(res) {
				sessionStorage.removeItem("currentUser");
				localStorage.removeItem("isLoggedIn");
				sessionStorage.clear();
				alert("Logged out Successfully!");
				setTimeout(() => {
					window.location.href = "../../html/pages/login.html";
				}, 800);
			},
			error: function() {
				alert("Logout failed!");
			}
		});
	});

    window.showPage = function (page) {
        $("#roomsPage").hide();
        if (page === "rooms") $("#roomsPage").show();
        $("#bookingsPage").hide();
        if (page === "bookings") $("#bookingsPage").show();
    };
});

function showPopup(message, type = "success") {
    const toast = $("#globalToast");
    toast.removeClass().addClass(
        `fixed top-5 right-5 z-[9999] px-5 py-3 rounded-lg text-white text-base transition-all duration-500 ${
            type === "success" ? "bg-green-600" : "bg-red-600"
        }`
    );

    toast.text(message).fadeIn(300);
    setTimeout(() => {
        toast.fadeOut(400);
    }, 3000); 
}

$(function () {
  
  $("#managerAddRoomBtn").on("click", function () {
    $("#managerRoomForm")[0].reset();
    $("#managerAddRoomModal").removeClass("hidden").addClass("flex");
  });
  $("#closeManagerAddRoomModal").on("click", function () {
    $("#managerAddRoomModal").addClass("hidden").removeClass("flex");
  });

  function showPopup(message, bg = "bg-green-600") {
    let $t = $("#toast");
    if ($t.length === 0) {
      $("body").append('<div id="toast" class="hidden fixed top-5 left-1/2 transform -translate-x-1/2 z-[9999] px-5 py-3 rounded-lg shadow-lg text-white text-base"></div>');
      $t = $("#toast");
    }
    $t.removeClass().addClass(`fixed top-5 left-1/2 transform -translate-x-1/2 z-[9999] px-5 py-3 rounded-lg shadow-lg text-white ${bg}`)
      .text(message).fadeIn(250);
    setTimeout(() => $t.fadeOut(400), 3000);
  }

  $("#managerRoomForm").on("submit", function (e) {
    e.preventDefault();
    const currentUser = JSON.parse(sessionStorage.getItem("currentUser") || "null");
    if (!currentUser || (currentUser.role || "").toUpperCase() !== "MANAGER") {
      showPopup("Not authorized (login as manager).", "bg-red-600");
      return;
    }

    const payload = {
      manager_id: Number(currentUser.id),         
      room_number: Number($("#mgr_room_number").val()),
      floor_number: Number($("#mgr_floor_number").val()),
      room_type: $("input[name='mgr_room_type_radio']:checked").val(),
      price_per_day: Number($("#mgr_price_per_day").val()),
      capacity: $("#mgr_capacity").val() ? Number($("#mgr_capacity").val()) : null
    };

    if (!payload.room_number || !payload.floor_number || !payload.room_type || !payload.price_per_day) {
      showPopup("Please fill all required fields.", "bg-red-600");
      return;
    }
	if (hotelMeta) {
		  let floor = Number($("#mgr_floor_number").val());
		  let roomNum = Number($("#mgr_room_number").val());
		  let floorPrefix = String(floor);
		  if (!String(roomNum).startsWith(floorPrefix)) {
			  showPopup(`Room number must start with ${floor}`, "bg-red-600");
			  return;
		  }
	  }

    $.ajax({
      url: "/Hotel_Reservation_System/api/manager/rooms/add",
      method: "POST",
      contentType: "application/json",
      data: JSON.stringify(payload),
      success: function (res) {
        if (res.status === "success") {
          showPopup("Room added successfully!");
          $("#managerAddRoomModal").addClass("hidden").removeClass("flex");
         
          if (window.reloadManagerRooms) window.reloadManagerRooms();
        } else {
          showPopup(res.message || "Save failed", "bg-red-600");
        }
      },
      error: function (xhr) {
        let msg = "Server error";
        try { msg = JSON.parse(xhr.responseText).message || msg; } catch {}
        showPopup(msg, "bg-red-600");
      }
    });
  });
});


$(function () {
  const currentUser = JSON.parse(sessionStorage.getItem("currentUser") || "null");
  const managerId = currentUser?.id;

  function showPopup(message, bg = "bg-green-600") {
    let $t = $("#toast");
    if ($t.length === 0) {
      $("body").append('<div id="toast" class="hidden fixed top-5 left-1/2 transform -translate-x-1/2 z-[9999] px-5 py-3 rounded-lg shadow-lg text-white text-base"></div>');
      $t = $("#toast");
    }
    $t.removeClass().addClass(`fixed top-5 left-1/2 transform -translate-x-1/2 z-[9999] px-5 py-3 rounded-lg shadow-lg text-white ${bg}`)
      .text(message).fadeIn(250);
    setTimeout(() => $t.fadeOut(400), 3000);
  }

  if (!managerId) {
    showPopup("Please log in again.", "bg-red-600");
    return;
  }

  let table;
  function initManagerRoomsTable() {
    table = $("#managerRoomsTable").DataTable({
      ajax: {
        url: `/Hotel_Reservation_System/api/manager/rooms/my?manager_id=${managerId}`,
        dataSrc: ""
      },
      columns: [
        { title: "ID", data: "room_id", width: "60px" },
        { title: "Room #", data: "room_number" },
        { title: "Floor", data: "floor_number" },
        { title: "Type", data: "room_type" },
        {
          title: "Price (₹)", data: "price_per_day",
          render: d => d != null ? `₹${parseFloat(d).toFixed(2)}` : "-"
        },
        { title: "Status", data: "availability_status", render: d => d || "AVAILABLE" },
        { title: "Capacity", data: "capacity", render: d => d ?? "-", width: "90px" },
        {
          title: "Actions", data: null, orderable: false, width: "110px",
          render: (row) => `
            <button class="mgr-edit text-green-600 hover:text-green-800" data-id="${row.room_id}">
              <i class="fas fa-edit"></i>
            </button>
            <button class="mgr-del text-red-600 hover:text-red-800 ml-3" data-id="${row.room_id}">
              <i class="fas fa-trash"></i>
            </button>`
        }
      ],
      paging: true,
      searching: true,
      responsive: true,
      destroy: true
    });

    $("#mgrStatusFilter").on("change", function () {
      const val = $(this).val();
      
      table.column(5).search(val ? `^${val}$` : "", true, false).draw();
    });
    bindRowActions();
  }

  function bindRowActions() {
	  $("#managerRoomsTable").on("click", ".mgr-edit", function() {
		  const row = table.row($(this).closest("tr")).data();
		  if (!row) return;

		  $("#mgr_edit_room_id").val(row.room_id);
		  $("#mgr_edit_room_number").val(row.room_number);
		  $("#mgr_edit_floor_number").val(row.floor_number);
		  $("#mgr_edit_price_per_day").val(row.price_per_day);
		  $("#mgr_edit_status").val(row.availability_status || "AVAILABLE");
		  $("#mgr_edit_capacity").val(row.capacity ?? "");

		  if (hotelMeta) {
			  let types = hotelMeta.room_types.split(",");
			  let html = '';
			  types.forEach(t => {
				  html += `
            <label class="flex items-center gap-2">
                <input type="radio" name="mgr_edit_room_type_radio" value="${t.trim()}"> ${t.trim()}
            </label>`;
			  });
			  $("#mgr_edit_room_type_group").html(html);

			  $(`input[name='mgr_edit_room_type_radio'][value='${row.room_type}']`).prop("checked", true);
		  }

		  $("#managerEditRoomModal").removeClass("hidden").addClass("flex");
	  });

	  
    $("#closeManagerEditRoomModal").on("click", function () {
      $("#managerEditRoomModal").addClass("hidden").removeClass("flex");
    });

    $("#managerEditRoomForm").on("submit", function (e) {
      e.preventDefault();
		
		let num = $("#mgr_edit_room_number").val();
		let oldRoomId = Number($("#mgr_edit_room_id").val());
		let duplicate = table.rows().data().toArray().some(r => r.room_number == num && r.room_id != oldRoomId);

		if (duplicate) {
			if ($("#edit_dup_msg").length == 0) {
				$("#mgr_edit_room_number").after(`<p id="edit_dup_msg" class="text-red-600 text-sm mt-1">Room number already exists!</p>`);
			}
			$("#mgr_edit_room_number").addClass("border-red-500");
			return; 
		}

      const payload = {
        manager_id: Number(managerId),
        room_id: Number($("#mgr_edit_room_id").val()),
        room_number: Number($("#mgr_edit_room_number").val()),
        floor_number: Number($("#mgr_edit_floor_number").val()),
        room_type: $("input[name='mgr_edit_room_type_radio']:checked").val(),
        price_per_day: Number($("#mgr_edit_price_per_day").val()),
        availability_status: $("#mgr_edit_status").val(),
        capacity: $("#mgr_edit_capacity").val() ? Number($("#mgr_edit_capacity").val()) : null
      };
      $.ajax({
        url: "/Hotel_Reservation_System/api/manager/rooms/update",
        method: "PUT",
        contentType: "application/json",
        data: JSON.stringify(payload),
        success: function (res) {
          if (res.status === "success") {
            showPopup("Room updated!");
            $("#managerEditRoomModal").addClass("hidden").removeClass("flex");
            table.ajax.reload(null, false);
          } else {
            showPopup(res.message || "Update failed", "bg-red-600");
          }
        },
        error: function () { showPopup("Server error", "bg-red-600"); }
      });
    });

    
    $("#managerRoomsTable").on("click", ".mgr-del", function () {
      const row = table.row($(this).closest("tr")).data();
      if (!row) return;
      if (!confirm("Delete this room?")) return;
      $.ajax({
        url: `/Hotel_Reservation_System/api/manager/rooms/delete?manager_id=${managerId}&room_id=${row.room_id}`,
        method: "DELETE",
        success: function (res) {
          if (res.status === "success") {
            showPopup("Room deleted!");
            table.ajax.reload(null, false);
          } else {
            showPopup(res.message || "Delete failed", "bg-red-600");
          }
        },
        error: function () { showPopup("Server error", "bg-red-600"); }
      });
    });
  }

  window.reloadManagerRooms = function () {
    if (table) table.ajax.reload(null, false);
  };

  initManagerRoomsTable();
});


/********************************************************************/



$(function () {
  const currentUser = JSON.parse(sessionStorage.getItem("currentUser") || "null");
  const managerId = currentUser?.id;

  if (!managerId) {
    showPopup("Please log in again.", "bg-red-600");
    return;
  }

  let table;
  function initManagerBookingsTable() {
    table = $("#managerBookingsTable").DataTable({
      ajax: {
        url: `/Hotel_Reservation_System/api/manager/bookings?manager_id=${managerId}`,
        dataSrc: ""
      },
		columns: [
			{ title: "Booking ID", data: "booking_id" },
			{ title: "Customer Name", data: "customer_name" },
			{ title: "Room Type", data: "room_type" },
			{ title: "Room Number", data: "room_number" },
			{
				title: "Check-in Date",
				data: "check_in_date",
				render: (d) => d || "-"
			},
			{
				title: "Check-out Date",
				data: "check_out_date",
				render: (d) => d || "-"
			},
			{
				title: "Amount (₹)",
				data: "amount",
				render: (d) => d ? `₹${parseFloat(d).toFixed(2)}` : "-"
			},
			{
				title: "Payment Status",
				data: "payment_status",
				render: (d) =>
					d === "SUCCESS"
						? `<span class="text-green-600 font-semibold">${d}</span>`
						: `<span class="text-yellow-600 font-semibold">${d}</span>`
			},
			{
				title: "Booking Status",
				data: "status",
				render: (d) => {
					let color =
						d === "BOOKED"
							? "text-blue-600"
							: d === "PENDING"
								? "text-yellow-600"
								: d === "CHECKED_OUT"
									? "text-green-600"
									: d === "CANCELLED"
										? "text-red-600"
										: "text-gray-600";
					return `<span class="${color} font-semibold">${d}</span>`;
				},
			},
			{
				title: "Actions",
				data: null,
				orderable: false,
				render: (row) => `
          <button class="mgr-del-booking text-red-600 hover:text-red-800 ml-3" 
            data-id="${row.booking_id}">
            <i class="fas fa-trash"></i>
          </button>`
			}
		],
		paging: true,
		pageLength: 5,
		lengthChange: true,
		searching: true,
		info: true,
		responsive: true,
		destroy: true,
		language: {
			emptyTable: "No bookings found.",
			paginate: { previous: "Prev", next: "Next" },
			info: "Showing _START_ to _END_ of _TOTAL_ bookings",
			lengthMenu: "Show _MENU_ bookings per page"
		},
		rowCallback: function (row, data) {
        if (data.is_deleted) {
          $(row).addClass("deleted-highlight");
        }
      },
	});

    /*$("#mgrStatusFilter").on("change", function () {
      const val = $(this).val();
      
      table.column(5).search(val ? `^${val}$` : "", true, false).draw();
    });*/
    bindRActions();
  }

  function bindRActions() {
    $("#managerBookingsTable").on("click", ".mgr-del-booking", function () {
      const row = table.row($(this).closest("tr")).data();
      if (!row) return;
      if (!confirm("Delete this Bookings?")) return;
      $.ajax({
	    url: `/Hotel_Reservation_System/api/manager/bookings/delete?booking_id=${row.booking_id}&manager_id=${managerId}`,
        method: "DELETE",
        success: function (res) {
          if (res.status === "success") {
            showPopup("Bookings deleted!");
            table.ajax.reload(null, false);
          } else {
            showPopup(res.message || "Delete failed", "bg-red-600");
          }
        },
        error: function () { showPopup("Server error", "bg-red-600"); }
      });
    });
  }

  window.reloadManagerBookings = function () {
    if (table) table.ajax.reload(null, false);
  };

  initManagerBookingsTable();
});


