$(document).ready(function() {
	console.log("hotel_list.js initialized");
	let currentPage = 1;
	let totalEntries = 0;
	const pageSize = 5;
	let currentSearch = "";

	function initHotelList() {
		bindUIEvents();
		fetchAllHotels();
	}

	let allHotels = [];
	function fetchAllHotels() {
		$.ajax({
			url: "/Hotel_Reservation_System/api/hotels/getAll",
			type: "GET",
			success: function(data) {
				allHotels = data;
				totalEntries = allHotels.length;

				currentPage = 1;
				renderPaginatedHotels();
				updatePaginationInfo();
			},
			error: function(xhr) {
				console.error("Error fetching hotels:", xhr);
			},
		});
	}

	window.fetchAllHotels = fetchAllHotels;

	function renderPaginatedHotels() {
		const start = (currentPage - 1) * pageSize;
		const end = start + pageSize;
		let filtered = allHotels;
		if (currentSearch.trim() !== "") {
			filtered = allHotels.filter(h =>
				h.location?.toLowerCase().includes(currentSearch.toLowerCase())
			);
		}
		totalEntries = filtered.length;
		const paginatedData = filtered.slice(start, end);
		renderTable(paginatedData);
	}

	function renderTable(hotels) {
		const $tbody = $("#hotelBody");
		$tbody.empty();

		if (!hotels || hotels.length === 0) {
			$tbody.append(`
        <tr>
          <td colspan="14" class="text-center py-3 text-gray-500">No records found</td>
        </tr>
      `);
			return;
		}

		hotels.forEach((h) => {
			const imgSrc = h.image_hash || "https://via.placeholder.com/80";
			const created = h.created_at ? new Date(h.created_at).toLocaleString() : "";
			const updated = h.updated_at ? new Date(h.updated_at).toLocaleString() : "";
			const deleted = h.is_deleted ? "Yes" : "No";
			const deletedClass = h.is_deleted ? "bg-red-100 text-red-700" : "";

		  const row = `
          <tr class="border-b hover:bg-gray-50 text-sm ${deletedClass}" data-id="${h.hotel_id}">
          <td class="py-2 px-3 border">${h.hotel_id ?? ""}</td>
          <td class="py-2 px-3 border">${h.hotel_name ?? ""}</td>
          <td class="py-2 px-3 border">${h.no_of_floors ?? ""}</td>
          <td class="py-2 px-3 border">${h.room_types ?? ""}</td>
          <td class="py-2 px-3 border">${h.no_of_rooms ?? ""}</td>
          <td class="py-2 px-3 border">${h.ratings ?? ""}</td>
          <td class="py-2 px-3 border">${h.location ?? ""}</td>
          <td class="py-2 px-3 border">${h.email ?? ""}</td>
          <td class="py-2 px-3 border">${h.phone_num ?? ""}</td>
          <td class="py-2 px-3 border text-center">
            <img src="${imgSrc}" class="w-20 h-16 object-cover rounded shadow" alt="Hotel Image">
          </td>
          <td class="py-2 px-3 border">${created}</td>
          <td class="py-2 px-3 border">${updated}</td>
          <td class="py-2 px-3 border">${deleted}</td>
          <td class="border px-2 py-1">
            <button class="edit-btn text-green-600 ml-2" data-id="${h.hotel_id}" ${h.is_deleted ? 'style="display:none;"' : ''}>
               <i class="fas fa-edit"></i>
            </button>
            <button class="delete-btn text-red-600 ml-2" data-id="${h.hotel_id}" ${h.is_deleted ? 'style="display:none;"' : ''}>
               <i class="fas fa-trash"></i>
            </button>
          </td>
        </tr>`;
			$tbody.append(row);
		});
	}

	function updatePaginationInfo() {
		const totalPages = Math.ceil(totalEntries / pageSize);
		$("#pageInfo").text(`Page ${currentPage} of ${totalPages}`);
		$("#prevPage").prop("disabled", currentPage === 1);
		$("#nextPage").prop("disabled", currentPage >= totalPages);
	}

	function bindUIEvents() {
		$("#searchBtn").on("click", function() {
			currentSearch = $("#searchLocation").val().trim();
			currentPage = 1;
			renderPaginatedHotels();
			updatePaginationInfo();
		});

		$("#prevPage").on("click", function() {
			if (currentPage > 1) {
				currentPage--;
				renderPaginatedHotels();
				updatePaginationInfo();
			}
		});

		$("#nextPage").on("click", function() {
			const totalPages = Math.ceil(totalEntries / pageSize);
			if (currentPage < totalPages) {
				currentPage++;
				renderPaginatedHotels();
				updatePaginationInfo();
			}
		});

		$(document).on("click", ".delete-btn", handleDelete);

		$("#hotelBody").on("click", ".edit-btn", openEditModal);
	}

	function handleDelete() {
		const id = $(this).data("id");
		if (!confirm("Are you sure you want to delete this hotel?")) return;
		console.log("Deleting hotel id:", id);
		
		$.ajax({
			url: `/Hotel_Reservation_System/api/hotels/delete?id=${id}`,
			type: "DELETE",
			success: function() {
				const $row = $(`button.delete-btn[data-id='${id}']`).closest("tr");
				$row.find("td:nth-child(12)").text("Yes");
				$row.addClass("bg-red-100 text-red-700");
				showToast("Hotel deleted successfully.", "bg-green-600", () =>
					restoreHotel(id, $row)
				);
				$row.find(".delete-btn").hide();
				$row.find(".edit-btn").hide();
				setTimeout(() => restoreHotel(id, $row), 5 * 60 * 1000);
			},
			error: function(xhr) {
				showToast("Error deleting hotel: " + xhr.responseText, "bg-red-600");
			},
		});
	}

	function restoreHotel(id, $row) {
		$.ajax({
			url: `/Hotel_Reservation_System/api/hotels/restore?id=${id}`,
			type: "PUT",
			success: function() {
				$row.find("td:nth-child(12)").text("No");
				$row.removeClass("bg-red-100 text-red-700").addClass("bg-green-50 text-gray-700");
				setTimeout(() => $row.removeClass("bg-green-50"), 1000);
				showToast("Hotel restored successfully!", "bg-blue-600");
				if ($row) {
					$row.find(".delete-btn").show();
					$row.find(".edit-btn").show();
				}
			},
			error: function(xhr) {
				showToast("Error restoring hotel: " + xhr.responseText, "bg-red-600");
			},
		});
	}
	function openEditModal() {
		const id = $(this).data("id");
		
		$.getJSON(`/Hotel_Reservation_System/api/hotels/getById?id=${id}`, function(data) {
			if (!data) return showToast("Hotel not found!");
			$("#edit_hotel_id").val(data.hotel_id);
			$("#edit_hotel_name").val(data.hotel_name);
			$("#edit_no_of_floors").val(data.no_of_floors);
			$("#edit_location").val(data.location);
			$("#edit_email").val(data.email);
			$("#edit_phone_num").val(data.phone_num);
			$("#edit_room_types").val(data.room_types ? data.room_types.split(",") : []);
			$("#edit_room_types").trigger("change");
			
			if (data.image_hash) {
				$("#edit_preview").attr("src", data.image_hash).removeClass("hidden");
			} else {
				$("#edit_preview").addClass("hidden");
			}

			$("#editModal").removeClass("hidden").addClass("flex");
		});
	}

	$("#editForm").submit(function(e) {
		e.preventDefault();
		
		const name = $("#edit_hotel_name").val().trim();
		const floors = $("#edit_no_of_floors").val().trim();
		const email = $("#edit_email").val().trim();
		const phone = $("#edit_phone_num").val().trim();
		const roomTypes = $("#edit_room_types").val();

		if (!name || !floors || !email || !phone || !roomTypes.length) {
			return showToast("Please fill in all required fields correctly.");
		}

		const fd = new FormData();
		const hotelObj = {
			hotel_id: $("#edit_hotel_id").val(),
			hotel_name: name,
			no_of_floors: floors,
			location: $("#edit_location").val().trim(),
			email,
			phone_num: phone,
			room_types: roomTypes.join(","),
		};

		fd.append("hotel", JSON.stringify(hotelObj));
		const imageFile = $("#edit_image_upload")[0].files[0];
		if (imageFile) fd.append("image", imageFile);

		$.ajax({
			url: "/Hotel_Reservation_System/api/hotels/update",
			type: "PUT",
			data: fd,
			processData: false,
			contentType: false,
			success: function() {
				showToast("Hotel updated successfully!");
				$("#editModal").addClass("hidden").removeClass("flex");
				renderPaginatedHotels();
				updatePaginationInfo();

			},
			error: function(xhr) {
				showToast("Update failed: " + xhr.responseText, "bg-red-600");
			},
		});
	});

	function showToast(message, bgClass = "bg-green-600", undoCallback = null) {
		const $toast = $("#hotelToast");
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
		let timer = setTimeout(() => $toast.fadeOut(500), 4000);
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

	initHotelList();
});
