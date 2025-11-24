$(document).ready(function () {
    console.log("book.js initialized");
    let table;
    function initBookingsTable() {
        table = $("#bookingsTable").DataTable({
            ajax: {
                url: "http://localhost:8080/Hotel_Reservation_System/api/bookings/getAll",
                dataSrc: "",
            },
//    	b.booking_id,u.full_name,h.hotel_name,r.room_type,r.room_number,r.floor_number,b.check_in_date,
//    	b.check_out_date,b.total_amount,b.total_members,b.status,b.ratings,b.created_at
            columns: [
                { title: "Booking ID", data: "booking_id" },
                { title: "Full Name", data:"full_name"},
                { title: "Hotel Name", data: "hotel_name" },
                { title: "Room Type", data: "room_type" },
                { title: "Room No", data: "room_number" },
                { title: "Floor No", data: "floor_number" },
                { title: "Check-In", data: "check_in_date" },
                { title: "Check-Out", data: "check_out_date" },
                { title: "Members", data: "total_members" },
                {
                    title: "Total Amount (₹)",
                    data: "total_amount",
                    render: (d) => (d ? `₹${parseFloat(d).toFixed(2)}` : "-"),
                },
                { title: "Status", data: "status" },
                { title: "Ratings", data: "ratings" },
                { title: "Created_at", data: "created_at" },
                { title: "Updated_at", data: "updated_at" },
                /*{ title: "Deleted", data: "is_deleted" },*/
                {
                    title: "Actions",
                    data: null,
                    orderable: false,
                    render: function (row) {
                        return `
              <button class="delete-booking text-red-600 hover:text-red-800 ml-3" data-id="${row.booking_id}">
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
            "scrollX": true,
			rowCallback: function(row, data) {
				if (data.is_deleted) {
					$(row).addClass("deleted-highlight");
				}
			}
        });
        bindBookingActions();
    }

    function bindBookingActions() {
        // Edit booking
        $("#bookingsTable").on("click", ".edit-booking", function () {
            const id = $(this).data("id");
            $.getJSON(`/Hotel_Reservation_System/api/bookings/get/getById?id=${id}`, function (data) {
                if (!data) return showToast("Booking not found.", "bg-red-600");

                $("#booking_id").val(data.booking_id);
                $("#user_id").val(data.user_id);
                $("#hotel_id").val(data.hotel_id);
                $("#room_id").val(data.room_id);
                $("#check_in_date").val(data.check_in_date);
                $("#check_out_date").val(data.check_out_date);
                $("#total_members").val(data.total_members);
                $("#total_amount").val(data.total_amount);
                $("#status").val(data.status);

                $("#bookingModalTitle").text("Edit Booking");
                $("#bookingModal").removeClass("hidden").addClass("flex");
            });
        });

        // Delete booking
        $("#bookingsTable").on("click", ".delete-booking", function () {
            const id = $(this).data("id");
            if (!confirm("Are you sure you want to delete this booking?")) return;

            $.ajax({
                url: `/Hotel_Reservation_System/api/bookings/delete?id=${id}`,
                type: "DELETE",
                success: function () {
                    showToast("Booking deleted successfully!", "bg-green-600");
                    table.ajax.reload();
                },
                error: function (xhr) {
                    showToast("Error deleting booking: " + xhr.responseText, "bg-red-600");
                },
            });
        });
    }

    // Add booking modal
    $("#addBookingBtn").on("click", function () {
        $("#bookingForm")[0].reset();
        $("#booking_id").val("");
        $("#bookingModalTitle").text("Add New Booking");
        $("#bookingModal").removeClass("hidden").addClass("flex");
    });

    $("#closeBookingModal").on("click", function () {
        $("#bookingModal").addClass("hidden").removeClass("flex");
        table.ajax.reload();
    });

    // Save booking
    $("#bookingForm").submit(function (e) {
        e.preventDefault();

        const bookingObj = {
            booking_id: $("#booking_id").val() || null,
            user_id: $("#user_id").val(),
            hotel_id: $("#hotel_id").val(),
            room_id: $("#room_id").val(),
            check_in_date: $("#check_in_date").val(),
            check_out_date: $("#check_out_date").val(),
            total_members: $("#total_members").val(),
            total_amount: $("#total_amount").val(),
            status: $("#status").val(),
        };

        if (bookingObj.total_amount <= 0) {
            return showToast("Total amount must be greater than 0", "bg-red-600");
        }

        const method = bookingObj.booking_id ? "PUT" : "POST";
        const url = bookingObj.booking_id
            ? "/Hotel_Reservation_System/api/bookings/update"
            : "/Hotel_Reservation_System/api/bookings/add";

        $.ajax({
            url,
            type: method,
            data: JSON.stringify(bookingObj),
            contentType: "application/json",
            success: function () {
                showToast("Booking saved successfully!");
                $("#bookingModal").addClass("hidden").removeClass("flex");
                table.ajax.reload();
            },
            error: function (xhr) {
                let msg = "An error occurred.";
                try {
                    const parsed = JSON.parse(xhr.responseText);
                    msg = parsed.message || parsed.error || msg;
                } catch {
                    msg = xhr.responseText;
                }
                showToast(msg, "bg-red-600");
            },
        });
    });

    function showToast(message, bg = "bg-green-600") {
        const $t = $("#toast");
        $t
            .removeClass()
            .addClass(
                `fixed top-5 left-1/2 transform -translate-x-1/2 z-50 px-5 py-3 rounded-lg shadow-lg text-white ${bg}`
            )
            .text(message)
            .fadeIn(300);
        setTimeout(() => $t.fadeOut(500), 4000);
    }

    initBookingsTable();
});
