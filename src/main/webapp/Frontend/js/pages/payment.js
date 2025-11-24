$(document).ready(function () {
  console.log("payment.js initialized");
  let table;

  function initPaymentsTable() {
    table = $("#paymentsTable").DataTable({
      ajax: {
        url: "http://localhost:8080/Hotel_Reservation_System/api/transactions/getAll",
        dataSrc: "",
      },
      columns: [
        { title: "Payment ID", data: "payment_id" },
        { title: "Booking ID", data: "booking_id" },
        { title: "Transaction ID", data: "transaction_id" },
        { title: "Mode", data: "payment_mode" },
        {
          title: "Amount (₹)",
          data: "amount_paid",
          render: (d) => (d ? `₹${parseFloat(d).toFixed(2)}` : "-"),
        },
        { title: "Status", data: "payment_status" },
        {
          title: "Refunded?",
          data: "is_refunded",
          render: (d) => (d ? "Yes" : "No"),
        },
        {
          title: "Created_at",
          data: "created_at",
          render: (d) => (d ? new Date(d).toLocaleString() : "-"),
        },
        {
          title: "Updated_at",
          data: "updated_at",
          render: (d) => (d ? new Date(d).toLocaleString() : "-"),
        },
        {
          title: "Actions",
          data: null,
          orderable: false,
          render: (row) => `
            <button class="delete-payment text-red-600 hover:text-red-800 ml-3" data-id="${row.payment_id}">
              <i class="fas fa-trash"></i>
            </button>`,
        },
      ],
      paging: true,
      searching: false,
      responsive: true,
      destroy: true,
      rowCallback: function(row, data) {
                if (data.is_refunded) {
					$(row).addClass("refund-highlight");
				}
				if (data.is_deleted) {
					$(row).addClass("deleted-highlight");
				}
				
	  }
    });

    bindPaymentActions();
  }

  function reloadPayments(keyword = "") {
    const url = `/Hotel_Reservation_System/api/pay/getAll`;
    table.ajax.url(url).load();
  }

  function bindPaymentActions() {
    $("#paymentsTable").on("click", ".edit-payment", function () {
      const id = $(this).data("id");
      $.getJSON(`/Hotel_Reservation_System/api/transactions/getById?id=${id}`, function (data) {
        if (!data) return showToast("Payment not found.", "bg-red-600");

        $("#payment_id").val(data.payment_id);
        $("#booking_id").val(data.booking_id);
        $("#payment_mode").val(data.payment_mode);
        $("#amount_paid").val(data.amount_paid);
        $("#payment_status").val(data.payment_status);
        $("#paymentModalTitle").text("Edit Payment");
        $("#paymentModal").removeClass("hidden").addClass("flex");
      });
    });

    // Delete
    $("#paymentsTable").on("click", ".delete-payment", function () {
      const id = $(this).data("id");
      if (!confirm("Are you sure you want to delete this payment?")) return;

      $.ajax({
        url: `/Hotel_Reservation_System/api/transactions/delete?id=${id}`,
        type: "DELETE",
        success: function () {
          showToast("Payment deleted successfully!", "bg-green-600");
          table.ajax.reload();
        },
        error: function (xhr) {
          showToast("Error deleting payment: " + xhr.responseText, "bg-red-600");
        },
      });
    });

    // Search
    $("#searchBox").on("input", function () {
      const keyword = $(this).val().toLowerCase();
      table.rows().every(function () {
        const row = this.data();
        const match =
          row.booking_id.toString().includes(keyword) ||
          (row.transaction_id && row.transaction_id.toLowerCase().includes(keyword));
        $(this.node()).toggle(match);
      });
    });
  }

  // Add modal
  $("#addPaymentBtn").on("click", function () {
    $("#paymentForm")[0].reset();
    $("#payment_id").val("");
    $("#paymentModalTitle").text("Add New Payment");
    $("#paymentModal").removeClass("hidden").addClass("flex");
  });

  $("#closePaymentModal").on("click", function () {
    $("#paymentModal").addClass("hidden").removeClass("flex");
     table.ajax.reload();
  });

  // Save
  $("#paymentForm").submit(function (e) {
    e.preventDefault();

    const paymentObj = {
      payment_id: $("#payment_id").val() || null,
      booking_id: $("#booking_id").val(),
      payment_mode: $("#payment_mode").val(),
      amount_paid: $("#amount_paid").val(),
      payment_status: $("#payment_status").val(),
    };

    if (paymentObj.amount_paid <= 0) {
      return showToast("Amount must be greater than 0", "bg-red-600");
    }

    const method = paymentObj.payment_id ? "PUT" : "POST";
    const url = paymentObj.payment_id
      ? "/Hotel_Reservation_System/api/transactions/update"
      : "/Hotel_Reservation_System/api/transactions/credit";

    $.ajax({
      url,
      type: method,
      data: JSON.stringify(paymentObj),
      contentType: "application/json",
      success: function () {
        showToast("Payment saved successfully!");
        $("#paymentModal").addClass("hidden").removeClass("flex");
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

  // Toast
  function showToast(message, bg = "bg-green-600") {
    const $t = $("#toast");
    $t.removeClass().addClass(
      `fixed top-5 left-1/2 transform -translate-x-1/2 z-50 px-5 py-3 rounded-lg shadow-lg text-white ${bg}`
    ).text(message).fadeIn(300);
    setTimeout(() => $t.fadeOut(500), 4000);
  }

  initPaymentsTable();
});
