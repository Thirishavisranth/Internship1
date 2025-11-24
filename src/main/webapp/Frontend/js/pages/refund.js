$(document).ready(function () {
  console.log("refund.js initialized");
  let table;

  function initRefundsTable() {
    table = $("#refundsTable").DataTable({
      ajax: {
        url: "http://localhost:8080/Hotel_Reservation_System/api/refund/getAll",
        dataSrc: "",
      },
      columns: [
        { title: "Refund ID", data: "refund_id" },
        { title: "Payment ID", data: "payment_id" },
        { title: "Booking ID", data: "booking_id" },
        {
          title: "Refund Amount (₹)",
          data: "refund_amount",
          render: (d) => (d ? `₹${parseFloat(d).toFixed(2)}` : "-"),
        },
        {
          title: "Refund Date",
          data: "refund_date",
          render: (d) => (d ? new Date(d).toLocaleString() : "-"),
        },
        {
          title: "Actions",
          data: null,
          orderable: false,
          render: (row) => `
            <button class="delete-refund text-red-600 hover:text-red-800 ml-3" data-id="${row.refund_id}">
              <i class="fas fa-trash"></i>
            </button>`,
        },
      ],
      paging: true,
      searching: false,
      responsive: true,
      destroy: true,
      rowCallback: function (row, data) {
        if (data.is_deleted) {
          $(row).addClass("deleted-highlight");
        }
      },
    });

    bindRefundActions();
  }

  function bindRefundActions() {
    $("#refundsTable").on("click", ".delete-refund", function () {
      const id = $(this).data("id");
      if (!confirm(`Are you sure you want to delete refund ${id}?`)) return;

      $.ajax({
        url: `/Hotel_Reservation_System/api/refund/delete?id=${id}`,
        type: "DELETE",
        success: function () {
          showToast("Refund deleted successfully!", "bg-green-600");
          table.ajax.reload();
        },
        error: function (xhr) {
          let msg = "Error deleting refund.";
          try {
            const parsed = JSON.parse(xhr.responseText);
            msg = parsed.message || parsed.error || msg;
          } catch {
            msg = xhr.responseText || msg;
          }
          showToast(msg, "bg-red-600");
        },
      });
    });

    $("#searchRBox").on("input", function () {
      const keyword = $(this).val().trim().toLowerCase();

      $.fn.dataTable.ext.search = [];
      if (keyword !== "") {
        $.fn.dataTable.ext.search.push(function (settings, data) {
          const refundId = data[0]?.toLowerCase() || "";
          const paymentId = data[1]?.toLowerCase() || "";
          const bookingId = data[2]?.toLowerCase() || "";
          return (
            refundId.includes(keyword) ||
            paymentId.includes(keyword) ||
            bookingId.includes(keyword)
          );
        });
      }
      table.draw();
    });
  }

  function showToast(message, bg = "bg-green-600") {
    const $t = $("#toast");

    $t.removeClass().addClass(
      "fixed z-[999999] left-1/2 -translate-x-1/2 top-[90px] w-auto max-w-[90%] flex justify-center"
    );

    $t.html(`
    <div class="px-6 py-3 rounded-lg shadow-lg text-white text-base font-medium ${bg} animate-fadeInDown">
      ${message}
    </div>
  `);

    $t.fadeIn(300);
    setTimeout(() => $t.fadeOut(500), 4000);
  }
  initRefundsTable();
});
