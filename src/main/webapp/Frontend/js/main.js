let currentUser = JSON.parse(sessionStorage.getItem("currentUser")) || null;
let rooms = [];
let bookings = [];
let currentPage = 1;
const pageSize = 6;
let totalHotels = 0;
let currentLocation = "";
let $totalMembers;
let selectedBookingRateId = null;

const HOTEL_API = "http://localhost:8080/Hotel_Reservation_System/api/hotels";
const BOOKING_API =
  "http://localhost:8080/Hotel_Reservation_System/api/bookings";
const BOOKINGFORM_API = "http://localhost:8080/Hotel_Reservation_System/api/bookingform";
$(document).ready(function () {

  $totalMembers = $("#totalMembers");
  loadHotels();
  loadRooms();

  const today = new Date().toISOString().split("T")[0];
  $('input[type="date"]').attr("min", today);
  if (typeof AOS !== "undefined") {
    AOS.init({ duration: 800, easing: "ease-in-out", once: true });
  }
});



function showPage(pageId){
  $(".page-section").removeClass("active").addClass("hidden");
  const $target = $("#"+pageId);
  $target.removeClass("hidden").addClass("active");
  $(".nav-link").removeClass("active").addClass("text-gray-700 hover:bg-gray-100");
  const $navBtn = $(`button[onclick="showPage('${pageId}')"]`);
  if ($navBtn.length) {
    $navBtn
      .removeClass("text-gray-700 hover:bg-gray-100")
      .addClass("active");
  }

  window.scrollTo(0,0);
}


$("#logoutBtn").on("click", function () {
    $.ajax({
        url: "http://localhost:8080/Hotel_Reservation_System/LogoutServlet",
        method: "POST",
        xhrFields: { withCredentials: true },
        success: function (res) {
	
	        sessionStorage.removeItem("pendingBookingId");
            sessionStorage.removeItem("payNowBookingId");
	        sessionStorage.removeItem("selectedBooking");
            sessionStorage.removeItem("currentUser");
            sessionStorage.clear();
            showPopup("Logged out Successfully!");

            window.location.href = "../../html/pages/login.html";
        },
        error: function () {
            showPopup("Logout failed!");
        }
    });
});


async function searchHotels() {
  const location = $("#searchLocation").val().trim();
  const checkin = $("#checkinDate").val();
  const checkout = $("#checkoutDate").val();
  const members = parseInt($("#totalMembers").val().trim()) || 0;

  if (!location) return showPopup("Please enter a location.");
  if (members <= 0) return showPopup("Please enter total number of members."); 

  const today = new Date().setHours(0, 0, 0, 0);
  if (checkin && new Date(checkin) < today) {
    return showPopup("Check-in date cannot be in the past.");
  }
  if (checkin && checkout && new Date(checkout) < new Date(checkin)) {
    return showPopup("Check-out must be after check-in.");
  }

  if (checkin && checkout) {
    $("#hotelContainer").empty().hide();
    $("#pagination").hide();
    await searchAvailability(location, checkin, checkout, members); 
  } else if (location) {
    $("#availabilityContainer").empty().hide();
    $("#hotelContainer").show();
    $("#pagination").show();

    currentLocation = location;
    currentPage = 1;
    await loadHotels(location);
  } else {
    showPopup("Please provide both check-in and check-out dates or leave empty.");
  }
}


async function loadHotels(location = "") {
  const avail = document.getElementById("availabilityContainer");
  const hotel = document.getElementById("hotelContainer");
  const pagination = document.getElementById("pagination");
  avail.style.display = "none";
  hotel.style.display = "grid";
  pagination.style.display = "flex";

  try {
    const url = `${HOTEL_API}/searchByLocation?location=${encodeURIComponent(location)}&page=${currentPage}&pageSize=${pageSize}`;
    const response = await fetch(url);
    const data = await response.json();

    const hotels = data.hotels || [];
    totalHotels = data.total || 0;

    renderHotels(hotels);
    updatePagination();
  } catch (err) {
    console.error("Error loading hotels:", err);
    hotel.innerHTML = `<p class="text-center text-red-600 text-lg">Error loading hotels.</p>`;
  }
}

function changePage(delta) {
  const maxPage = Math.ceil(totalHotels / pageSize);
  const newPage = currentPage + delta;
  if (newPage < 1 || newPage > maxPage) return;
  currentPage = newPage;
  loadHotels(currentLocation);
}

function updatePagination() {
  const maxPage = Math.ceil(totalHotels / pageSize);
  $("#pageIndicator").text(`Page ${currentPage} of ${maxPage || 1}`);
  $("#prevPage").prop("disabled", currentPage === 1);
  $("#nextPage").prop(
    "disabled",
    currentPage === maxPage || totalHotels <= pageSize
  );
}

function clearFilters() {
  $("#searchLocation").val("");
  $("#checkinDate").val("");
  $("#checkoutDate").val("");
  $("#totalMembers").val(""); 
  $("#availabilityContainer").hide().empty();
  $("#hotelContainer").show();
  $("#pagination").show();
  currentLocation = "";
  currentPage = 1;
  loadHotels();
}


function renderHotels(hotels) {
  const container = $("#hotelContainer");
  container.empty();

  if (!hotels.length) {
    container.html(
      `<p class="text-center text-white text-lg">No hotels found for this location.</p>`
    );
    return;
  }

  hotels.forEach((hotel) => {
    const stars = getStarHTML(hotel.ratings);
    const card = `
      <div data-aos="zoom-in" class="bg-white shadow-md rounded-2xl overflow-hidden hover:shadow-2xl transform hover:-translate-y-2 transition duration-300">
        <img src="${hotel.image_hash ||
      "https://via.placeholder.com/400x250?text=No+Image"
      }"
             alt="${hotel.hotel_name}" class="w-full h-52 object-cover">
        <div class="p-4">
          <h3 class="text-xl font-semibold text-blue-900 mb-1">${hotel.hotel_name
      }</h3>
          <p class="text-sm text-blue-700 mb-2"><i class="fas fa-map-marker-alt text-red-500 mr-1"></i>${hotel.location
      }</p>
          <p class="text-sm text-blue-700 mb-2"><strong>Rooms:</strong> ${hotel.room_types
      }</p>
          <div class="flex items-center mb-3">${stars}</div>
          <button class="book-btn bg-blue-800 hover:bg-blue-600 text-white px-4 py-2 rounded-lg w-full font-semibold transition-all duration-200"
             data-hotelid="${hotel.hotel_id}">
           Book Now
          </button>
        </div>
      </div>`;
    container.append(card);
  });

  container[0].offsetHeight;
  if (typeof AOS !== "undefined") AOS.refresh();
}


async function searchAvailability(location, checkin, checkout, members) {
  try {
    const url = `${BOOKING_API}/searchAvailable?location=${encodeURIComponent(
      location
    )}&check_in=${checkin}&check_out=${checkout}&members=${members}`;
    const res = await fetch(url);
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const data = await res.json();
    renderAvailableHotels(data);
  } catch (err) {
    console.error("Error searching availability:", err);
    showPopup("Error fetching availability data.");
  }
}

function renderAvailableHotels(data) {
  const container = $("#availabilityContainer");
  container.empty().show();

  if (!data || !data.length) {
    container.html(
      `<p class="text-center text-white text-lg col-span-3">
         No available rooms found for the selected period.
       </p>`
    );
    return;
  }


  const grouped = {};
  data.forEach((item) => {
    if (!grouped[item.hotel_id]) {
      grouped[item.hotel_id] = {
        hotel_id: item.hotel_id,
        hotel_name: item.hotel_name,
        location: item.location,
        image_src: item.image_src,
        availability: [],
      };
    }
    grouped[item.hotel_id].availability.push({
      room_type: item.room_type,
      available_count: item.available_count,
    });
  });


  Object.values(grouped).forEach((hotel) => {
    const availabilityBadges = hotel.availability
      .map(
        (a) =>
          `<span class="bg-blue-100 text-blue-800 text-xs font-semibold px-2 py-1 rounded-lg mr-2">
            ${a.room_type.toUpperCase()} - ${a.available_count}
           </span>`
      )
      .join(" ");

    const card = `
      <div data-aos="zoom-in"
           class="bg-white shadow-md rounded-2xl overflow-hidden hover:shadow-xl transform hover:-translate-y-2 transition duration-300">
        
        <img src="${hotel.image_src || "https://via.placeholder.com/400x250?text=No+Image"
      }"
             alt="${hotel.hotel_name}"
             class="w-full h-44 object-cover">

        <div class="p-4">
          <h3 class="text-xl font-semibold text-blue-800 mb-1">
            ${hotel.hotel_name}
          </h3>
          <p class="text-sm text-blue-500 mb-2">
            <i class="fas fa-map-marker-alt text-red-500 mr-1"></i>
            ${hotel.location}
          </p>
          <div class="flex flex-wrap mb-3">${availabilityBadges}</div>
          
          <button class="book-btn bg-blue-800 hover:bg-blue-700 text-white px-4 py-2 rounded-lg w-full font-semibold transition-all duration-200"
                  data-hotelid="${hotel.hotel_id}">
            Book Now
          </button>
        </div>
      </div>
    `;
    container.append(card);
  });

  if (typeof AOS !== "undefined") AOS.refresh();
}

function getStarHTML(rating = 0) {
  return Array.from({ length: 5 }, (_, i) =>
    i < rating
      ? `<i class="fas fa-star text-yellow-600"></i>`
      : `<i class="far fa-star text-yellow-700"></i>`
  ).join("");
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



$(document).ready(function () {
  checkUserSession();
  setupSidebarControls();
});

function checkUserSession() {
  $.ajax({
    url: "http://localhost:8080/Hotel_Reservation_System/CheckSessionServlet",
    method: "GET",
    dataType: "json",
    xhrFields: { withCredentials: true },
    success: function (res) {
      if (res.status === "active") {
        console.log("User is logged in:", res.email, "Role:", res.role);

        currentUser = {
          email: res.email,
          fullname: res.fullname,
          role: res.role,
        };
        updateUserInterface(currentUser);
      } else {
        console.log("No active session");
        updateUserInterface(null);
      }
    },
    error: function (xhr, status, error) {
      console.error("Session check failed:", status, error);
      updateUserInterface(null);
    },
  });
}

function updateUserInterface() {
  if (currentUser) {
    $("#authSection").hide();
    $("#userSection").show();
    $("#welcomeUser").text(currentUser.email.split("@")[0]);
  } else {
    $("#authSection").show();
    $("#userSection").hide();
  }
}

function setupSidebarControls() {
  const sidebar = $("#profileSidebar");
  const overlay = $("#sidebarOverlay");

  $("#profileBtn").on("click", function () {
    sidebar.removeClass("translate-x-full");
    overlay.removeClass("hidden");
  });

  $("#closeSidebar, #sidebarOverlay").on("click", function () {
    sidebar.addClass("translate-x-full");
    overlay.addClass("hidden");
  });
}

function openAccount() {
  showPopup("Open account page");
  $("#profileSidebar").addClass("translate-x-full");
  $("#sidebarOverlay").addClass("hidden");
}


function openBookings() {
  showPage("myBookingsPage");
  loadUserBookings();

  $("#profileSidebar").addClass("translate-x-full");
  $("#sidebarOverlay").addClass("hidden");
}

function loadUserBookings() {
  $.ajax({
    url: "http://localhost:8080/Hotel_Reservation_System/api/bookings/user?email=" + currentUser.email,
    method: "GET",
    success: function(res){
      renderMyBookings(res);
    }
  });
}
function rateBooking(bookingId) {
	selectedBookingRateId = bookingId;
	$("#ratingModal").removeClass("hidden");
}

function closeRateModal() {
	$("#ratingModal").addClass("hidden");
	selectedBookingRateId = null;
}

function submitRating() {
	const val = $("#rateValue").val();

	if (!val) {
		showPopup("Select rating");
		return;
	}

	$.ajax({
		url: "http://localhost:8080/Hotel_Reservation_System/api/bookings/rating",
		method: "PUT",
		contentType: "application/json",
		data: JSON.stringify({ booking_id: selectedBookingRateId, rating: val }),
		success: function() {
			closeRateModal();
			showPopup("Thanks for your rating!");
			loadUserBookings(); 
		},
		error: function() {
			showPopup("Rating failed. Try again.");
		}
	});
}

function downloadPDF(bookingId){
  const base = "http://localhost:8080/Hotel_Reservation_System";
  window.open(`${base}/api/bookings/ticket?booking_id=${bookingId}`);
}

function renderMyBookings(bookings) {
  const container = $("#myBookingsContainer");
  container.empty();

  bookings.forEach(b => {
    const today = new Date().setHours(0,0,0,0);
    const checkout = new Date(b.check_out_date).setHours(0,0,0,0);

    let status = b.status;
    const alreadyRated = b.ratings && b.ratings > 0;

    if(status === "BOOKED" && checkout < today){
        status = "CHECKED_OUT";
    }

    let statusColor =
      status=="CANCELLED" ? "bg-gray-500 text-white" :
      status=="BOOKED" ? "bg-green-600 text-white" :
      status=="CHECKED_OUT" ? "bg-red-800 text-white" :
      status=="PENDING" ? "bg-blue-600 text-white" : "bg-gray-400 text-white";

    let actions = "";

    if(status === "BOOKED") {
      actions = `
        <button onclick="downloadPDF(${b.booking_id})" class="bg-blue-700 text-white px-3 py-2 rounded-md text-sm flex items-center justify-center gap-1"><i class="fas fa-ticket-alt"></i> Ticket</button>
        <button onclick="rescheduleBooking(${b.booking_id})" class="bg-red-900 text-white px-3 py-2 rounded-md text-sm flex items-center justify-center gap-1"><i class="fas fa-calendar-alt"></i> Reschedule</button>
        <button onclick="cancelBooking(${b.booking_id})" class="bg-gray-400 text-white px-3 py-2 rounded-md text-sm flex items-center justify-center gap-1"><i class="fas fa-times-circle"></i> Cancel</button>
      `;
    }
    else if(status === "PENDING") {
      actions = `
        <button onclick="payNow(${b.booking_id})" class="bg-green-500 text-white px-3 py-2 rounded-md text-sm flex items-center justify-center gap-1"><i class="fas fa-credit-card"></i> Pay Now</button>
        <button onclick="cancelBooking(${b.booking_id})" class="bg-gray-400 text-white px-3 py-2 rounded-md text-sm flex items-center justify-center gap-1"><i class="fas fa-times-circle"></i> Cancel</button>
      `;
    }
    else if (status === "CHECKED_OUT") {
      if (alreadyRated) {
        actions = `
        <button onclick="downloadPDF(${b.booking_id})" class="bg-blue-700 text-white px-3 py-2 rounded-md text-sm flex items-center justify-center gap-1"><i class="fas fa-ticket-alt"></i> Ticket</button>
        <div class="text-yellow-600 font-bold flex items-center gap-1 justify-center"><i class="fas fa-star"></i> ${b.ratings}</div>
         `;
      } else {
        actions = `
           <button onclick="downloadPDF(${b.booking_id})" class="bg-blue-700 text-white px-3 py-2 rounded-md text-sm flex items-center justify-center gap-1"><i class="fas fa-ticket-alt"></i> Ticket</button>
           <button onclick="rateBooking(${b.booking_id})" class="bg-purple-700 text-white px-3 py-2 rounded-md text-sm flex items-center justify-center gap-1"><i class="fas fa-star"></i> Rate Stay</button>
      `;
      }
    }

    container.append(`
<div class="bg-white shadow-md rounded-2xl p-5 border border-gray-200 hover:shadow-xl transition duration-200 mt-4 max-w-4xl mx-auto">

    <div class="flex justify-between items-start">
        <div class="flex-1">
            <h3 class="text-xl font-bold text-blue-700 mb-1 flex items-center gap-2">
                <i class="fas fa-hotel text-blue-600"></i> ${b.hotel_name}
            </h3>

            <p class="text-gray-600 mb-2 flex items-center gap-2 text-sm">
                <i class="fas fa-map-marker-alt text-red-500"></i> ${b.location}
            </p>

            <div class="grid grid-cols-2 gap-x-10 gap-y-1 text-sm mt-2">
                <p><strong>Check In:</strong> ${formatDate(b.check_in_date)}</p>
                <p><strong>Check Out:</strong> ${formatDate(b.check_out_date)}</p>
                <p><strong>Amount:</strong> Rs. ${b.total_amount}</p>
                <p><strong>Status:</strong> <span class="${statusColor} px-2 py-1 rounded text-xs font-semibold">${status}</span></p>
            </div>
        </div>

        <div class="flex flex-col gap-2 w-40 text-right">
            ${actions}
            <button class="summaryToggleBtn text-blue-700 underline font-medium text-sm flex justify-center" data-id="${b.booking_id}">
                View Details
            </button>
        </div>
    </div>

    <div id="summaryBox_${b.booking_id}" class="hidden mt-3 bg-white rounded-xl shadow-xl p-6 w-full"></div>

</div>
`);
  });
}




function payNow(bookingId){
  sessionStorage.setItem("payNowBookingId", bookingId);
  showPage("paymentPageSection");

  $.ajax({
    url: "http://localhost:8080/Hotel_Reservation_System/api/bookings/getById?booking_id=" + bookingId,
    method: "GET",
    success: function(res){
      $("#paymentAmount").text(res.total_amount);
      $("#transactionId").val("TXN" + Date.now());
    },
    error: function(){
      showPopup("Unable to load booking amount for payment.");
    }
  });
}

function showPopup(msg, type = "success") {
  const popup = $(`
    <div class="fixed top-4 left-1/2 transform -translate-x-1/2 z-50 px-6 py-3 rounded shadow-lg text-white text-center font-semibold ${type === "success" ? "bg-green-500" : "bg-red-500"
    }">
      ${msg}
    </div>
  `);
  $("body").append(popup);
  setTimeout(() => {
    popup.fadeOut(500, () => popup.remove());
  }, 5000);
}



$(document).on("click", ".book-btn", function () {
  console.log("Book button clicked");

  const currentUser = JSON.parse(sessionStorage.getItem("currentUser"));
  if (!currentUser) {
    showPopup("Please log in to continue booking.", "error");
    return;
  }

  const location = $("#searchLocation").val().trim();
  const checkin = $("#checkinDate").val();
  const checkout = $("#checkoutDate").val();
  const members = parseInt($("#totalMembers").val().trim()) || 0;

  if (!location || !checkin || !checkout || members <= 0) {
    showPopup("Please fill in all search filters before booking.", "warning");
    return;
  }

  const hotelId = $(this).data("hotelid");
  proceedToBooking(hotelId, location, checkin, checkout, members);
});


function fetchAvailableRoomTypes(hotelId, checkin, checkout) {
  $.ajax({
    url: `${BOOKINGFORM_API}/availableRoomTypes`,
    type: "GET",
    data: { hotel_id: hotelId, check_in: checkin, check_out: checkout },
    success: function (types) {
      console.log("Fetched Room Types:", types);
      if (!types || !types.length) {
        $("#roomType").html("<option>No rooms available</option>");
        return;
      }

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
    url: `${BOOKINGFORM_API}/availableRoomNumbers`,
    type: "GET",
    data: { hotel_id: hotelId, room_type: roomType, check_in: checkin, check_out: checkout },
    success: function (rooms) {
      console.log("Fetched Room Numbers:", rooms);
      if (!rooms || !rooms.length) {
        $("#roomNumber").html("<option>No rooms available</option>");
        return;
      }

      const options = rooms
        .map(
          (r) =>
            `<option value="${r.room_id}" data-price="${r.price_per_day}">Room ${r.room_number}</option>`
        )
        .join("");
      $("#roomNumber").html(options);
      updateFareTotal();
    },
    error: function (xhr) {
      console.error("Error fetching room numbers:", xhr.responseText);
    },
  });
}

function proceedToBooking(hotelId, location, checkin, checkout, members) {
  const hotelCard = $(`button[data-hotelid='${hotelId}']`).closest("div");
  const hotelName = hotelCard.find("h3").text();
  const imageSrc = hotelCard.closest(".bg-white").find("img").attr("src");
  const hotelLocation = hotelCard.find("p.text-sm").first().text().trim();

  const bookingData = {
    hotelId,
    hotelName,
    location: hotelLocation,
    image_src: imageSrc,
    checkin,
    checkout,
    members,
  };
  sessionStorage.setItem("selectedBooking", JSON.stringify(bookingData));
  showPage("bookingPageSection");
  loadBookingReviewPage();
}

function loadBookingReviewPage() {
  const bookingData = JSON.parse(sessionStorage.getItem("selectedBooking"));
  const currentUser = JSON.parse(sessionStorage.getItem("currentUser"));

  if (!bookingData) {
    showPopup("No booking data found!");
    return;
  }

  $("#reviewHotelName").text(bookingData.hotelName);
  $("#reviewHotelLocation").text(bookingData.location);
  $("#reviewHotelImage").attr("src", bookingData.image_src || "https://via.placeholder.com/400x250");
  $("#reviewCheckIn").text(formatDate(bookingData.checkin));
  $("#reviewCheckOut").text(formatDate(bookingData.checkout));
  $("#reviewMembers").text(bookingData.members);
  $("#reviewRooms").text(1);

  $("#memberCount").text(bookingData.members);
  generateMemberFields(bookingData.members);

  if (currentUser) $("#emailId").val(currentUser.email || "");

  fetchAvailableRoomTypes(bookingData.hotelId, bookingData.checkin, bookingData.checkout);
  updateFareTotal();
}

function formatDate(dateStr) {
  const date = new Date(dateStr);
  return date.toLocaleDateString("en-GB", { day: "2-digit", month: "short", year: "numeric" });
}

function generateMemberFields(count) {
  const container = $("#memberDetailsContainer");
  container.empty();
  for (let i = 1; i <= count; i++) {
    container.append(`
      <div class="grid grid-cols-2 gap-4 bg-gray-50 p-3 rounded-md">
        <div>
          <label class="text-sm font-semibold text-blue-700">Member ${i} Full Name <span class="text-red-600">*</span></label>
          <input type="text" class="member-name w-full border text-blue-500 rounded-md px-3 py-2" required />
          <p class="name-error text-red-500 text-xs mt-1 hidden">Enter valid name (letters only)</p>
        </div>
        <div>
          <label class="text-sm font-semibold text-blue-700">Age <span class="text-red-600">*</span></label>
          <input type="number" class="member-age w-full border text-blue-500 rounded-md px-3 py-2" min="1" required />
          <p class="age-error text-red-500 text-xs mt-1 hidden">Enter valid age (positive number)</p>
        </div>
      </div>
    `);
  }
}


function updateFareTotal() {
  const basePrice = parseFloat($("#roomNumber option:selected").data("price")) || 0;
  const members = parseInt($("#memberCount").text()) || 1;
  const gst = basePrice * 0.18;
  const total = (basePrice * members) + gst;
  $("#fareBasePrice").text(basePrice.toFixed(2));
  $("#fareGST").text(gst.toFixed(2));
  $("#totalAmount").text(total.toFixed(2));
}


function rescheduleBooking(bookingId) {
  const today = new Date().toISOString().split("T")[0];
  $("#rescheduleBookingId").val(bookingId);
  $("#rescheduleCheckIn").attr("min", today).val("");
  $("#rescheduleCheckOut").attr("min", today).val("");
  $("#rescheduleModal").removeClass("hidden").addClass("flex");
}
function cancelBooking(id){
  if(!confirm("Are you sure you want to cancel this booking? Refund policy will apply.")) return;

  $.ajax({
    url:"http://localhost:8080/Hotel_Reservation_System/api/bookings/cancel",
    method:"PUT",
    contentType:"application/json",
    data:JSON.stringify({booking_id:id}),
    success:function(res){
      showPopup("Booking cancelled successfully. Refund Amount: Rs."+res.refund_amount);
      loadUserBookings();
    },
    error:function(xhr){
      console.log(xhr.responseText);
      showPopup("Cancellation failed!");
    }
  })
}
function safe(val){
    return (val === null || val === undefined || val === "" ) ? "NA" : val;
}

$(document).on("input", ".member-name", function(){
    const val = $(this).val().trim();
    const isValid = /^[A-Za-z ]+$/.test(val);
    $(this).siblings(".name-error").toggleClass("hidden", isValid && val.length>0);
});

$(document).on("input", ".member-age", function(){
    const val = Number($(this).val());
    const isValid = val > 0;
    $(this).siblings(".age-error").toggleClass("hidden", isValid);
});

$(document).on("click", ".summaryToggleBtn", function() {
	let id = $(this).data("id");
	let box = $("#summaryBox_" + id);

	if (box.is(":visible")) {
		box.slideUp();
		return;
	}

	$.get(`/Hotel_Reservation_System/api/bookings/summary?booking_id=${id}`, function(res) {
		let membersHtml = "";
		res.members.forEach((m, i) => {
			membersHtml += `<p>${i + 1}) ${m.full_name} (Age: ${m.age})</p>`;
		});

		box.html(`
<div class="grid grid-cols-1 gap-5">

    <!-- Booking Details Card -->
    <div class="bg-white rounded-xl shadow-md p-5">
        <h4 class="text-lg font-bold text-blue-800 mb-3">Booking Details</h4>

        <img src="${res.hotel_image}" class="w-full h-44 object-cover rounded-lg shadow mb-4">

        <p class="text-sm text-gray-700 flex items-center gap-2">
            <i class="fas fa-hotel text-blue-700"></i> ${res.hotel_name}
        </p>

        <p class="text-sm text-gray-600 flex items-center gap-2 mt-1">
            <i class="fas fa-map-marker-alt text-red-500"></i> ${res.location}
        </p>

        <div class="grid grid-cols-2 gap-4 text-sm text-gray-700 mt-3">
            <p><b>Check-in:</b> ${res.check_in_date}</p>
            <p><b>Check-out:</b> ${res.check_out_date}</p>
            <p class="flex items-center gap-1"><b>Room Type:</b> <i class="fas fa-door-open text-blue-700"></i> ${res.room_type}</p>
            <p><b>Room No:</b> ${res.room_number}</p>
        </div>
    </div>

    <div class="grid grid-cols-2 gap-5">
    
    <!-- Payment Card -->
    <div class="bg-white rounded-xl shadow-md p-5 w-full">
        <h4 class="text-lg font-bold text-blue-800 mb-3">Payment</h4>
        <p class="text-sm text-gray-700"><b>Amount Paid:</b> ₹${safe(res.total_amount)}</p>
        <p class="text-sm text-gray-700"><b>Mode:</b> ${safe(res.payment_mode)}</p>
        <p class="text-sm text-gray-700"><b>Transaction ID:</b> ${safe(res.transaction_id)}</p>
        <p class="text-sm text-gray-700"><b>Status:</b> ${safe(res.payment_status)}</p>

    </div>

    <!-- Guests Card -->
    <div class="bg-white rounded-xl shadow-md p-5 w-full">
        <h4 class="text-lg font-bold text-blue-800 mb-3">Guest(s)</h4>
        <div class="space-y-1 text-sm text-gray-700">
            ${res.members.map((m, i) => `
               <p><i class="fas fa-user text-blue-700 mr-1"></i> ${i + 1}) ${m.full_name} (Age: ${m.age})</p>
            `).join("")}
        </div>
    </div>

</div>


</div>
`);

		box.slideDown();

	});
});


$(document).on("click", "#rescheduleModal", function(e){
  if (e.target.id === "rescheduleModal") {
    $("#rescheduleModal").addClass("hidden").removeClass("flex");
  }
});

$("#rescheduleCancel").on("click", function(){
  $("#rescheduleModal").addClass("hidden").removeClass("flex");
});

$("#rescheduleSave").on("click", function(){
  const bookingId = $("#rescheduleBookingId").val();
  const ci = $("#rescheduleCheckIn").val();
  const co = $("#rescheduleCheckOut").val();

  if(!ci || !co) return showPopup("Pick both dates");
  if(co < ci) return showPopup("Check-out must be after check-in");

  $.ajax({
  url: "http://localhost:8080/Hotel_Reservation_System/api/bookings/reschedule",
  method: "PUT",
  contentType: "application/json",
  data: JSON.stringify({
    booking_id: parseInt(bookingId,10),
    new_check_in: ci,
    new_check_out: co
  }),
  success: function(){
    $("#rescheduleModal").addClass("hidden").removeClass("flex");
    showPopup("Booking rescheduled successfully!");
    loadUserBookings();
  },
  error: function(xhr){
    try {
      const res = JSON.parse(xhr.responseText);
      showPopup(res.error || res.message || "Reschedule failed");
    } catch (e) {
      showPopup("Reschedule failed");
    }
  }
});
});

$(document).on("change", "#roomType, #roomNumber", updateFareTotal);

$("#backToHotels").on("click", () => {
  showPage("hotels");
});

$("#makePayment").on("click", function () {
  if (!$("#termsCheckbox").is(":checked")) {
    showPopup("Please agree to the Terms and Conditions before proceeding.");
    return;
  }

  const bookingData = JSON.parse(sessionStorage.getItem("selectedBooking"));
  const currentUser = JSON.parse(sessionStorage.getItem("currentUser"));
  const roomId = $("#roomNumber").val();

	if (!currentUser || !currentUser.id) return showPopup("User not found. Please login again.");
	if (!bookingData || !bookingData.hotelId) return showPopup("Booking data missing.");
	if (!roomId) return showPopup("Please select a room number.");

	let allValid = true;

	$(".member-name").each(function(i) {
		if (!/^[A-Za-z ]+$/.test($(this).val().trim())) {
			$(this).siblings(".name-error").removeClass("hidden");
			allValid = false;
		}
	});

	$(".member-age").each(function(i) {
		if (!(Number($(this).val()) > 0)) {
			$(this).siblings(".age-error").removeClass("hidden");
			allValid = false;
		}
	});

	if (!allValid) {
		showPopup("Please correct member details before submitting.");
		return;
	}


  $.ajax({
    url: BOOKINGFORM_API,
    method: "POST",
    contentType: "application/json",
    data: JSON.stringify({
      user_id: parseInt(currentUser.id),
      hotel_id: parseInt(bookingData.hotelId),
      room_id: parseInt(roomId),
      check_in_date: bookingData.checkin,
      check_out_date: bookingData.checkout,
      total_members: parseInt(bookingData.members),
      total_amount: parseFloat($("#totalAmount").text())
    }),
    success: function (res) {
      if (!res || res.status !== "success" || !res.booking_id) {
        showPopup("Failed to create booking.");
        return;
      }

      const bookingId = res.booking_id;
      sessionStorage.setItem("pendingBookingId", bookingId);

      const members = [];
      $(".member-name").each(function (i) {
        members.push({
          full_name: $(this).val(),
          age: $(".member-age").eq(i).val()
        });
      });

      $.ajax({
        url: "http://localhost:8080/Hotel_Reservation_System/api/members",
        method: "POST",
        contentType: "application/json",
        data: JSON.stringify({ booking_id: bookingId, members }),
        success: function () {
          
          $("#summaryHotelImage").attr("src", bookingData.image_src);
          $("#summaryHotelName").text(bookingData.hotelName);
          $("#summaryHotelLocation span").text(bookingData.location);
          $("#summaryCheckIn").text(formatDate(bookingData.checkin));
          $("#summaryCheckOut").text(formatDate(bookingData.checkout));
          $("#summaryGuests").text(bookingData.members);
          $("#summaryRoomNo").text($("#roomNumber option:selected").text());
          $("#summaryTotalAmount").text($("#totalAmount").text());

          
          let summaryMembersHTML = "";
          members.forEach((m, i) => {
            summaryMembersHTML += `
              <div class="border p-3 rounded-md bg-gray-50 flex justify-between gap-x-28">
                <span><strong>Member ${i + 1}:</strong> ${m.full_name}</span>
                <span><strong>Age:</strong> ${m.age}</span>
              </div>`;
          });
          $("#summaryMembers").html(summaryMembersHTML);

          showPage("summaryPageSection");

        },
        error: function () {
          showPopup("Members save failed. You can retry.");
        }
      });
    },
    error: function () {
      showPopup("Booking create failed. Please retry.");
    }
  });
});

$("#proceedToPayment").on("click", () => {
  $("#paymentAmount").text($("#summaryTotalAmount").text());
  $("#transactionId").val("TXN" + Date.now());
  showPage("paymentPageSection");
});


$("#backToBookingForm").on("click", () => {
  showPage("bookingPageSection");
});

$(document).on("click", "#backToBooking", function () {
  showPage("bookingPageSection");
});

$("#emailId").on("input", () => {
  const valid = /^[^@\s]+@[^@\s]+\.[^@\s]+$/.test($("#emailId").val());
  $("#emailError").toggleClass("hidden", valid);
});


$("#phoneNumber").on("input", () => {
  const valid = /^\d{10}$/.test($("#phoneNumber").val());
  $("#phoneError").toggleClass("hidden", valid);
});

const today = new Date().toISOString().split("T")[0];
$("#checkIn").attr("min", today);
$("#checkOut").attr("min", today);

$("#checkIn").on("change", () => {
  const checkIn = $("#checkIn").val();
  $("#checkOut").attr("min", checkIn);
  if ($("#checkOut").val() < checkIn) $("#checkOut").val(checkIn);
});


$(document).on("change", "#roomType", function () {
  const bookingData = JSON.parse(sessionStorage.getItem("selectedBooking"));
  const { hotelId, checkin, checkout } = bookingData;
  fetchAvailableRoomNumbers(hotelId, $(this).val(), checkin, checkout);
});


$("#confirmPayment").on("click", function () {
  const payNowBookingId   = sessionStorage.getItem("payNowBookingId");
  const pendingBookingId  = sessionStorage.getItem("pendingBookingId");
  const bookingId = payNowBookingId || pendingBookingId;

  if (!bookingId) {
    showPopup("No booking found to pay. Please start again.");
    return;
  }
  const $btn = $(this).prop("disabled", true);

  $.ajax({
    url: "http://localhost:8080/Hotel_Reservation_System/api/payments",
    method: "POST",
    contentType: "application/json",
    data: JSON.stringify({
      booking_id: bookingId,
      payment_mode: $("#paymentMode").val(),
      transaction_id: $("#transactionId").val(),
      amount_paid: $("#paymentAmount").text(),
      payment_status: "SUCCESS"
    }),
    success: function () {
      $.ajax({
        url: "http://localhost:8080/Hotel_Reservation_System/api/bookings/updateStatus",
        method: "PUT",
        contentType: "application/json",
        data: JSON.stringify({ booking_id: parseInt(bookingId,10), status: "BOOKED" }),
        success: function () {
          sessionStorage.removeItem("payNowBookingId");
          sessionStorage.removeItem("pendingBookingId");
          showPage("paymentSuccessSection");

          setTimeout(() => {
            showPage("home");
          }, 3000); 
        },
        error: function () {
          showPopup("Payment saved but booking status update failed. Please contact support.");
          $btn.prop("disabled", false);
        }
      });
    },
    error: function () {
      showPopup("Payment save failed. Please retry.");
      $btn.prop("disabled", false);
    }
  });
});


$(document).ready(function () {
  checkUserSession();
});
