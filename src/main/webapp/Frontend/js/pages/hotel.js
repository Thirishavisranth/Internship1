$(document).ready(function () {
  const hotelFields = [
    {
      title: "Hotel Name",
      id: "hotel_name",
      inputType: "text",
      mandatory: true,
      regex: /^[A-Za-z0-9 ]{3,}$/,
      errorMsg: "Hotel name must be at least 3 characters",
      placeholder: "Enter hotel name",
    },
    {
      title: "No of Floors",
      id: "no_of_floors",
      inputType: "text",
      mandatory: true,
      regex: /^[0-9]+$/,
      errorMsg: "Enter a valid number of floors",
      placeholder: "Enter number of floors",
    },
    {
      title: "Location",
      id: "location",
      inputType: "text",
      mandatory: false,
      placeholder: "Enter location",
    },
    {
      title: "Email",
      id: "hotel_email",
      inputType: "text",
      mandatory: true,
      regex: /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/,
      errorMsg: "Enter a valid email address.",
      placeholder: "Enter your email",
    },

    {
      title: "Phone Number",
      id: "hotel_phone",
      inputType: "text",
      mandatory: true,
      regex: /^[0-9]{10}$/,
      errorMsg: "Enter a valid 10-digit phone number.",
      placeholder: "Enter your phone number",
    },
    {
      title: "Image Upload",
      id: "image_upload",
      inputType: "file",
      mandatory: true,
      regex: /\.(jpg|jpeg|png)$/i,
      errorMsg: "Only JPG, JPEG, PNG allowed (Max: 2MB)",
    },
    {
      title: "Room Types",
      id: "room_types",
      inputType: "multiselect",
      mandatory: true,
      options: [
        { text: "Deluxe", value: "deluxe" },
        { text: "Suite", value: "suite" },
        { text: "Premium", value: "premium" },
      ],
      errorMsg: "Select room types",
    },
  ];

  function createField(f) {
    let $wrapper = $('<div class="mb-3"></div>');
    const label = `<label for="${f.id}" class="block font-medium mb-1">${
      f.title
    }${f.mandatory ? ' <span class="text-red-500">*</span>' : ""}</label>`;

    let input = "";
    switch (f.inputType) {
      case "text":
        input = `<input type="text" id="${f.id}" name="${f.id}" placeholder="${
          f.placeholder || ""
        }" class="w-full border p-2 rounded" />`;
        break;
      case "file":
        input = `<input type="file" id="${f.id}" name="${f.id}" accept=".jpg,.jpeg,.png" class="w-full p-1" />`;
        break;
      case "multiselect":
        input = `<select id="${f.id}" name="${
          f.id
        }" multiple class="w-full border p-2 rounded h-28" style="min-height: 120px;">
    ${f.options
      .map((opt) => `<option value="${opt.value}">${opt.text}</option>`)
      .join("")}
  </select>`;
        break;
      default:
        input = `<input type="text" id="${f.id}" name="${f.id}" class="w-full border p-2 rounded" />`;
    }
    const errorLine = `<p id="${f.id}Error" class="text-red-500 text-sm mt-1 hidden"></p>`;
    $wrapper.append(label, input, errorLine);
    return $wrapper;
  }
  const $form = $("#hotelForm");
  hotelFields.forEach((f) => $form.append(createField(f)));

  function showToast(message, type = "success") {
    const bg =
      type === "error"
        ? "bg-red-600"
        : type === "warning"
        ? "bg-yellow-600"
        : "bg-green-600";

    const $t = $("#toast");
    if ($t.length === 0) {
      $("body").append(`
      <div id="toast"
           class="hidden fixed z-[999999] top-[80px] left-1/2 -translate-x-1/2 
                  w-auto max-w-[90%] flex justify-center"></div>
    `);
    }

    $("#toast")
      .stop(true, true)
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

    setTimeout(() => $("#toast").fadeOut(500), 3500);
  }

  function validateField(f) {
    const $err = $(`#${f.id}Error`);
    let val;
    if (f.inputType === "file") {
      val = $(`#${f.id}`)[0].files[0];
    } else if (f.inputType === "multiselect") {
      val = $(`#${f.id}`).val() || [];
    } else {
      val = ($(`#${f.id}`).val() || "").trim();
    }
    if (typeof val === "string") val = val.trim();
    if (f.mandatory) {
      if (f.inputType === "file") {
        if (!val) {
          $err
            .text(f.errorMsg || `${f.title} is required`)
            .removeClass("hidden");
          return false;
        }
      } else if (Array.isArray(val) && val.length === 0) {
        $err.text(f.errorMsg || `${f.title} is required`).removeClass("hidden");
        return false;
      } else if (!val) {
        $err.text(f.errorMsg || `${f.title} is required`).removeClass("hidden");
        return false;
      }
    }
    if (f.regex && val) {
      if (f.inputType === "file") {
        const filename = val.name;
        if (!f.regex.test(filename)) {
          $err.text(f.errorMsg || `Invalid ${f.title}`).removeClass("hidden");
          return false;
        }
        if (val.size > 2 * 1024 * 1024) {
          $err.text("Image must be <= 2MB").removeClass("hidden");
          return false;
        }
      } else {
        if (!f.regex.test(val)) {
          $err.text(f.errorMsg || `Invalid ${f.title}`).removeClass("hidden");
          return false;
        }
      }
    }

    $err.text("").addClass("hidden");
    return true;
  }

  function validateAll() {
    let ok = true;
    hotelFields.forEach((f) => {
      const v = validateField(f);
      if (!v) ok = false;
    });
    return ok;
  }

  function buildHotelObject() {
    const obj = {};
    hotelFields.forEach((f) => {
      if (f.inputType === "file") return;
      if (f.inputType === "multiselect") {
        const vals = $(`#${f.id}`).val() || [];
        obj[f.id] = vals.join(",");
      } else {
        obj[f.id] = $(`#${f.id}`).val()?.trim() || null;
      }
    });

    obj.phone_num = obj.hotel_phone;
    delete obj.hotel_phone;

    obj.email = obj.hotel_email;
    delete obj.hotel_email;

    return obj;
  }

  function resetHotelForm() {
    const $form = $("#hotelForm")[0];
    if ($form) $form.reset();

    $("#room_types").val(null).trigger("change");
    $("#image_upload").val("");
    $(".text-red-500").addClass("hidden").text("");

    const $btn = $("#submitBtn");
    $btn.prop("disabled", false).text("Save Hotel");
  }

  $("#addHotelBtn").on("click", function () {
    resetHotelForm();
    $("#addHotelModal").removeClass("hidden").addClass("flex");
  });

  $("#submitBtn").on("click", function (e) {
    e.preventDefault();

    if (!validateAll()) {
      showToast("Please fix validation errors", "error");
      return;
    }

    const hotelObj = buildHotelObject();
    const fd = new FormData();
    fd.append("hotel", JSON.stringify(hotelObj));

    const imgFile = $("#image_upload")[0].files[0];
    if (imgFile) fd.append("image", imgFile);

    $("#submitBtn").prop("disabled", true).text("Saving...");

    $.ajax({
      url: "/Hotel_Reservation_System/api/hotels/add",
      type: "POST",
      data: fd,
      processData: false,
      contentType: false,

      success: function (resp) {
        console.log("Server response ->", resp);
        showToast("Hotel saved successfully!", "success");
        resetHotelForm();
        $("#addHotelModal").addClass("hidden").removeClass("flex");
        if (typeof window.fetchAllHotels === "function") {
          window.fetchAllHotels();
          renderPaginatedHotels();
          updatePaginationInfo();
        }
      },

      error: function (xhr) {
        console.error("Error response ->", xhr);
        let msg = "Server error while saving hotel.";
        if (xhr && xhr.responseText) {
          try {
            const parsed = JSON.parse(xhr.responseText);
            msg = parsed.error || parsed.message || msg;
          } catch {
            msg = xhr.responseText;
          }
        }
        showToast(msg, "error");
      },

      complete: function () {
        setTimeout(() => {
          $("#submitBtn").prop("disabled", false).text("Save Hotel");
        }, 400);
      },
    });
  });

  hotelFields.forEach((f) => {
    $(`#${f.id}`).on("blur change", () => validateField(f));
  });

  setTimeout(() => {
    $("#room_types").select2({
      placeholder: "Select room types",
      width: "resolve",
      closeOnSelect: false,
    });
  }, 300);
});
