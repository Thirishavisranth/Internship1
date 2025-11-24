/*$(document).ready(function () {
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
            rowCallback: function(row, data) {
				if (data.is_deleted) {
					$(row).addClass("deleted-highlight");
				}
			}
        });


        bindRoomActions();
    }

    function bindRoomActions() {
        $("#roomsTable").off("click", ".edit-room");
        //  EDIT ROOM
        $("#roomsTable").on("click", ".edit-room", function () {
            const roomId = $(this).data("id");

            $.getJSON(`/Hotel_Reservation_System/api/rooms/getById?id=${roomId}`, function (data) {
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
            });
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
                }
            });
        }

        function showRoomToast(message, bgClass = "bg-green-600", undoCallback = null) {
            const $toast = $("#roomsToast");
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

		function showRoomToast(message, bg = "bg-green-600", undo = null) {
			const $t = $("#roomToast");
			baseToastSetup($t, message, bg);

			if (undo) {
				$t.append(`<button id="undoBtn" ...>Undo</button>`);
				$("#undoBtn").on("click", undo);
			}
		}


        // DELETE ROOM
        $("#roomsTable").on("click", ".delete-room", function () {
            const roomId = $(this).data("id");
            if (!confirm("Are you sure you want to delete this record?")) return;

            $.ajax({
                url: `/Hotel_Reservation_System/api/rooms/delete?id=${roomId}`,
                type: "DELETE",
                success: function () {
                    showRoomToast("Room deleted successfully. Undo available for 5 minutes.", "bg-green-600", () =>
                        restoreRoom(roomId)
                    );

                    table.ajax.reload();
                },
                error: function (xhr) {
                    showRoomToast("Error deleting room: " + xhr.responseText, "bg-red-600");
                },
            });
        });
    }

    //  Close Modal
    $("#closeEditRoomModal").on("click", function () {
        $("#editRoomModal").addClass("hidden").removeClass("flex");
    });

    //  Update Room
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


    // Reload DataTable
    function reloadRooms() {
        table.ajax.reload(null, false);
    }

    // Toast
    function showRoomToast(msg, bg = "bg-green-600", undo = null) {
        const $t = $("#roomToast");
        $t
            .removeClass()
            .addClass(
                `fixed top-5 left-1/2 transform -translate-x-1/2 z-50 flex items-center space-x-3 px-5 py-3 rounded-lg shadow-lg text-white text-base ${bg}`
            )
            .html(`<span>${msg}</span> ${undo ? '<button id="undoDelete" class="ml-3 bg-white text-gray-800 font-semibold px-3 py-1 rounded hover:bg-gray-200">Undo</button>' : ''}`)
            .fadeIn(300);

        clearTimeout(undoTimeout);
        undoTimeout = setTimeout(() => $t.fadeOut(500), 4000);

        if (undo) {
            $("#undoDelete").off("click").on("click", () => {
                clearTimeout(undoTimeout);
                $t.fadeOut(300);
                undo();
            });
        }
    }

    // Add/Edit Modal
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

    // Save Room (Add or Update)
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
            return showRoomToast("❌ Price must be greater than 0", "bg-red-600");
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
                showRoomToast("✅ Room saved successfully!");
                $("#roomModal").addClass("hidden").removeClass("flex");
                reloadRooms();
            },
            error: function (xhr) {
                showRoomToast(`❌ Error: ${xhr.responseText}`, "bg-red-600");
            },
        });
    });

    // Edit Room
    $("#roomsTable").on("click", ".edit-room", function () {
        const id = $(this).data("id");
        $.getJSON(`/Hotel_Reservation_System/api/rooms/getById?id=${id}`, function (r) {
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
        });
    });

    // Delete Room
    $("#roomsTable").on("click", ".delete-room", function () {
        const id = $(this).data("id");
        if (!confirm("Are you sure you want to delete this room?")) return;

        $.ajax({
            url: `/Hotel_Reservation_System/api/rooms/delete?id=${id}`,
            type: "DELETE",
            success: function () {
                showRoomToast("Room deleted successfully.", "bg-green-600", () => restoreRoom(id));
                reloadRooms();
            },
            error: function (xhr) {
                showRoomToast("Error deleting room: " + xhr.responseText, "bg-red-600");
            },
        });
    });

    // Restore Room 
    function restoreRoom(id) {
        $.ajax({
            url: `/Hotel_Reservation_System/api/rooms/restore?id=${id}`,
            type: "PUT",
            success: function () {
                showRoomToast("Room restored successfully!", "bg-blue-600");
                reloadRooms();
            },
            error: function (xhr) {
                showRoomToast("Error restoring room: " + xhr.responseText, "bg-red-600");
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

        // Fetch rooms for selected hotel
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
                showRoomToast("Error fetching rooms: " + xhr.responseText, "bg-red-600");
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
});
*/