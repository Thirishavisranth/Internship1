const BOOKING_API = "http://localhost:8080/Hotel_Reservation_System/api/bookingform";
$(document).ready(function () {
  const params = new URLSearchParams(window.location.search);
  const hotelId = params.get("hotelId");
  const location = params.get("location");
  const checkin = params.get("checkin");
  const checkout = params.get("checkout");
  const members = params.get("members");
  console.log("Booking form params:", { hotelId, location, checkin, checkout, members });
  const currentUser = JSON.parse(sessionStorage.getItem("currentUser"));
  $("#location").val(location);
  $("#checkIn").val(checkin);
  $("#checkOut").val(checkout);
  $("#memberCount").text(members || 1);
  fetchAvailableRoomTypes(hotelId, checkin, checkout);
  //fetch available room number
  $("#roomType").on("change", function () {
    const selectedType = $(this).val();
    fetchAvailableRoomNumbers(hotelId, selectedType, checkin, checkout);
  });
  $("#incrementMember").click(() => updateMemberCount(1));
  $("#decrementMember").click(() => updateMemberCount(-1));
  function updateMemberCount(change) {
    let count = parseInt($("#memberCount").text());
    count = Math.max(1, count + change);
    $("#memberCount").text(count);
  }
  //  Fetch room types 
  function fetchAvailableRoomTypes(hotelId, checkin, checkout) {
  $.ajax({
    url: `${BOOKING_API}/availableRoomTypes`,
    type: "GET",
    data: { hotel_id: hotelId, check_in: checkin, check_out: checkout },
    success: function (types) {
      console.log("Fetched Room Types:", types);
      console.log("Room Type Select Element:", $("#roomType"));
      if (!Array.isArray(types) || types.length === 0) {
        alert("No rooms available for this period.");
        return;
      }
      // Populate dropdown
      const options = types
        .map(
          (t) =>
            `<option value="${t.room_type}">${t.room_type} - ${t.available_count} available</option>`
        )
        .join("");

      $("#roomType").html(options);
      fetchAvailableRoomNumbers(hotelId, types[0].room_type, checkin, checkout);
    },
    error: function (xhr) {
      console.error("Error fetching room types:", xhr.responseText);
    },
  });
}
function fetchAvailableRoomNumbers(hotelId, roomType, checkin, checkout) {
  $.ajax({
    url: `${BOOKING_API}/availableRoomNumbers`,
    type: "GET",
    data: { hotel_id: hotelId, room_type: roomType, check_in: checkin, check_out: checkout },
    success: function (rooms) {
      console.log("Fetched Room Numbers:", rooms);
      if (!Array.isArray(rooms) || rooms.length === 0) {
        $("#roomNumber").html("<option>No available rooms</option>");
        return;
      }
      // Populating dropdown
      const options = rooms
        .map(
          (r) =>
            `<option value="${r.room_id}" data-price="${r.price_per_day}">
              Room ${r.room_number}
            </option>`
        )
        .join("");
      $("#roomNumber").html(options);
    },
    error: function (xhr) {
      console.error("Error fetching room numbers:", xhr.responseText);
    },
  });
}
  $("#checkIn, #checkOut, #roomNumber").on("change", updateTotalAmount);
  function updateTotalAmount() {
    const checkInDate = new Date($("#checkIn").val());
    const checkOutDate = new Date($("#checkOut").val());
    const days = Math.max(1, (checkOutDate - checkInDate) / (1000 * 60 * 60 * 24));
    const price = $("#roomNumber option:selected").data("price") || 0;
    $("#totalAmount").val((days * price).toFixed(2));
  }
  // Confirm booking
  $("#confirmBooking").click(function () {
    const booking = {
      user_id: currentUser.id,
      hotel_id: hotelId,
      room_id: $("#roomNumber").val(),
      check_in_date: $("#checkIn").val(),
      check_out_date: $("#checkOut").val(),
      total_members: $("#memberCount").text(),
      total_amount: $("#totalAmount").val(),
    };
    $.ajax({
      url: BOOKING_API,
      type: "POST",
      contentType: "application/json",
      data: JSON.stringify(booking),
      success: function (res) {
        alert(res.message || "Booking confirmed!");
        window.location.href = "paymentform.html?bookingId=" + res.booking_id;
      },
      error: function (xhr) {
        alert("Booking failed: " + xhr.responseText);
      },
    });
  });
});
