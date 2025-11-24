const HOTEL_API = "http://localhost:8080/Hotel_Reservation_System/api/hotels";
const BOOKING_API =
  "http://localhost:8080/Hotel_Reservation_System/api/bookings";

let currentPage = 1;
const pageSize = 6;
let totalHotels = 0;
let currentLocation = "";
let currentMinRating = null;
let currentUser = JSON.parse(sessionStorage.getItem("currentUser")) || null;
let $hotelContainer, $availabilityContainer, $pagination, $pageIndicator;
let $searchLocation, $checkinDate, $checkoutDate;
let $ratingPanel, $ratingSlider, $ratingValue;
let $totalMembers;

$(document).ready(function () {
  $hotelContainer = $("#hotelContainer");
  $availabilityContainer = $("#availabilityContainer");
  $pagination = $("#pagination");
  $pageIndicator = $("#pageIndicator");
  $searchLocation = $("#searchLocation");
  $checkinDate = $("#checkinDate");
  $checkoutDate = $("#checkoutDate");
  $ratingPanel = $("#ratingFilterPanel");
  $ratingSlider = $("#ratingSlider");
  $ratingValue = $("#ratingValue");
  $totalMembers = $("#totalMembers");

  AOS.init({ duration: 800, easing: "ease-in-out", once: true });
  initDatePickers();
  loadHotels();
});

function initDatePickers() {
  const today = new Date().toISOString().split("T")[0];
  $checkinDate.attr("min", today);
  $checkoutDate.attr("min", today);
  $checkinDate.on("change", function () {
    const selected = $(this).val();
    $checkoutDate.attr("min", selected);
    if ($checkoutDate.val() && $checkoutDate.val() < selected) {
      $checkoutDate.val(selected);
    }
  });
}

function toggleRatingFilter() {
  const $panel = $("#ratingFilterPanel");
  if ($panel.is(":visible")) {
    $panel.fadeOut(200);
  } else {
    const buttonOffset = $("#ratingFilterBtn").offset();
    $panel
      .css({
        top: buttonOffset.top + 40,
        left: buttonOffset.left - 180,
      })
      .fadeIn(200);
  }
}

function updateRatingValue(val) {
  $("#ratingValue").text(parseFloat(val).toFixed(1));
  currentMinRating = parseFloat(val);
}

function applyRatingFilter() {
  $("#ratingFilterPanel").fadeOut(200);
  currentPage = 1;
  loadHotels(currentLocation);
}

function clearRatingFilter() {
  currentMinRating = null;
  $("#ratingSlider").val(0);
  $("#ratingValue").text("0");
  $("#ratingFilterPanel").fadeOut(200);
  loadHotels(currentLocation);
}

$(document).ready(function () {
  $("#ratingFilterBtn").on("click", toggleRatingFilter);
  $("#ratingSlider").on("input", function () {
    updateRatingValue(this.value);
  });
  $("#applyRatingBtn").on("click", applyRatingFilter);
  $("#clearRatingBtn").on("click", clearRatingFilter);
  $(document).on("click", function (e) {
    const $panel = $("#ratingFilterPanel");
    const $button = $("#ratingFilterBtn");
    if (
      !$panel.is(e.target) &&
      $panel.has(e.target).length === 0 &&
      !$button.is(e.target)
    ) {
      $panel.fadeOut(200);
    }
  });
});

function searchHotels() {
  const location = $searchLocation.val().trim();
  const checkin = $checkinDate.val();
  const checkout = $checkoutDate.val();
  const members = parseInt($totalMembers.val().trim()) || 0;

  if (!location) return alert("Please enter a location.");
  if (!checkin || !checkout) return alert("Please select check-in and check-out dates.");
  if (members <= 0) return alert("Please enter total number of members.");

  const today = new Date();
  today.setHours(0, 0, 0, 0);
  const checkinDate = new Date(checkin);
  const checkoutDate = new Date(checkout);

  if (checkinDate < today) return alert("Check-in cannot be in the past.");
  if (checkoutDate < checkinDate) return alert("Check-out must be after check-in date.");

  $hotelContainer.hide().empty();
  $pagination.hide();

  searchAvailability(location, checkin, checkout, members);
}


function loadHotels(location = "") {
  const params = {
    location,
    page: currentPage,
    pageSize,
  };
  if (currentMinRating !== null) params.minRating = currentMinRating;
  $.ajax({
    url: `${HOTEL_API}/searchByLocation`,
    type: "GET",
    data: params,
    dataType: "json",
    success: function (data) {
      const hotels = data.hotels || [];
      totalHotels = data.total || 0;
      $availabilityContainer.hide().empty();
      $hotelContainer.show().empty();
      $pagination.show();

      if (hotels.length === 0) {
        $hotelContainer.html(
          `<p class="text-center text-gray-600 text-lg">No hotels found for this location.</p>`
        );
        return;
      }

      renderHotels(hotels);
      updatePagination();
    },
    error: function (xhr) {
      console.error("Error loading hotels:", xhr.responseText);
      $hotelContainer.html(
        `<p class="text-center text-red-600 text-lg">Error loading hotels.<br><small>${xhr.statusText}</small></p>`
      );
    },
  });
}


function searchAvailability(location, checkin, checkout, members) {
  const params = { 
    location, 
    check_in: checkin, 
    check_out: checkout,
    members: members
  };
  if (currentMinRating !== null) params.minRating = currentMinRating;

  $.ajax({
    url: `${BOOKING_API}/searchAvailable`,
    type: "GET",
    data: params,
    dataType: "json",
    success: function (data) {
      $availabilityContainer.show().empty();
      renderAvailableHotels(data);
      $hotelContainer.hide();
      $pagination.hide();
    },
    error: function (xhr) {
      console.error("Error searching availability:", xhr.responseText);
      alert("Error fetching availability data.");
    },
  });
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
  $pageIndicator.text(`Page ${currentPage} of ${maxPage || 1}`);
  $("#prevPage").prop("disabled", currentPage === 1);
  $("#nextPage").prop(
    "disabled",
    currentPage === maxPage || totalHotels <= pageSize
  );
}

function clearFilters() {
  $searchLocation.val("");
  $checkinDate.val("");
  $checkoutDate.val("");
  $totalMembers.val("");
  $availabilityContainer.hide().empty();
  $hotelContainer.show();
  $pagination.show();
  currentLocation = "";
  currentPage = 1;
  currentMinRating = null;
  $ratingSlider.val(0);
  $ratingValue.text("0");
  loadHotels();
}

function renderHotels(hotels) {
  const cards = hotels
    .map(
      (h) => `
      <div data-aos="zoom-in" class="bg-white shadow-md rounded-2xl overflow-hidden hover:shadow-2xl transform hover:-translate-y-2 transition duration-300">
        <img src="${
          h.image_hash || "https://via.placeholder.com/400x250?text=No+Image"
        }"
             alt="${h.hotel_name}" class="w-full h-52 object-cover">
        <div class="p-4">
          <h3 class="text-xl font-semibold text-gray-800 mb-1">${
            h.hotel_name
          }</h3>
          <p class="text-sm text-gray-500 mb-2">
            <i class="fa-solid fa-location-dot text-red-500 mr-1"></i>${
              h.location
            }
          </p>
          <p class="text-sm text-gray-600 mb-2"><strong>Rooms:</strong> ${
            h.room_types
          }</p>
          <div class="flex items-center mb-3">${getStarHTML(h.ratings)}</div>
          <button class="bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-lg w-full font-semibold transition-all duration-200">
            Book Now
          </button>
        </div>
      </div>`
    )
    .join("");

  $hotelContainer.html(cards);
  AOS.refresh();
}

function renderAvailableHotels(data) {
  if (!data || data.length === 0) {
    $availabilityContainer.html(`
      <p class="text-center text-gray-600 text-lg col-span-3">
        No available rooms found for the selected period.
      </p>`);
    return;
  }

  const grouped = {};
  data.forEach((item) => {
    if (!grouped[item.hotel_id]) {
      grouped[item.hotel_id] = {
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

  const cards = Object.values(grouped)
    .map((h) => {
      const badges = h.availability
        .map(
          (a) => `
          <span class="bg-green-100 text-green-800 text-xs font-semibold px-2 py-1 rounded-lg mr-2">
            ${a.room_type.toUpperCase()} - ${a.available_count}
          </span>`
        )
        .join(" ");

      return `
      <div data-aos="zoom-in" class="bg-white shadow-md rounded-2xl overflow-hidden hover:shadow-xl transform hover:-translate-y-2 transition duration-300">
        <img src="${
          h.image_src || "https://via.placeholder.com/400x250?text=No+Image"
        }"
             alt="${h.hotel_name}" class="w-full h-44 object-cover">
        <div class="p-4">
          <h3 class="text-xl font-semibold text-gray-800 mb-1">${
            h.hotel_name
          }</h3>
          <p class="text-sm text-gray-500 mb-2">
            <i class="fa-solid fa-location-dot text-red-500 mr-1"></i>${
              h.location
            }
          </p>
          <div class="flex flex-wrap mb-3">${badges}</div>
          <button class="bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-lg w-full font-semibold transition-all duration-200">
            View Availability
          </button>
        </div>
      </div>`;
    })
    .join("");

  $availabilityContainer.html(cards);
  AOS.refresh();
}

function getStarHTML(rating = 0) {
  let stars = "";
  for (let i = 1; i <= 5; i++) {
    if (rating >= i)
      stars += `<i class="fa-solid fa-star text-yellow-400"></i>`;
    else if (rating >= i - 0.5)
      stars += `<i class="fa-solid fa-star-half-stroke text-yellow-400"></i>`;
    else stars += `<i class="fa-regular fa-star text-yellow-400"></i>`;
  }
  return stars;
}

$(document).on("click", function (e) {
  const $panel = $("#ratingFilterPanel");
  const $button = $("#ratingFilterBtn");
  if (
    !$panel.is(e.target) &&
    $panel.has(e.target).length === 0 &&
    !$button.is(e.target)
  ) {
    if (!$panel.hasClass("hidden")) {
      $panel.fadeOut(200, () => $panel.addClass("hidden"));
    }
  }
});
