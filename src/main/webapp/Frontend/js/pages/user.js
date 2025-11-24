$(document).ready(function () {
    console.log("user.js initialized");
    let table;

    function initUsersTable() {
        table = $("#usersTable").DataTable({
            ajax: {
                url: "http://localhost:8080/Hotel_Reservation_System/api/users/getAll",
                dataSrc: "",
            },
            columns: [
                { title: "User ID", data: "user_id" },
                { title: "Full Name", data: "full_name" },
                { title: "Email", data: "email" },
                { title: "Phone", data: "phone_num" },
                { title: "Gender", data: "gender" },
                { title: "Id Type", data: "govt_id_type" },
                { title: "Id Number", data: "govt_id_number" },
                { title: "DOB", data: "dob" },
                { title: "Address", data: "address" },
                { title: "Role", data: "role" },
                { title: "Status", data: "status" },
                { title: "Hotel ID", data: "hotel_id" },
                { title: "Qualification", data: "qualification" },
                { title: "Created_At", data: "created_at" },
                { title: "Updated_At", data: "updated_at" },
                {
                    title: "Actions",
                    data: null,
                    orderable: false,
                    render: (row) => `
                        <button class="edit-user text-green-600 hover:text-green-800" data-id="${row.user_id}">
                            <i class="fas fa-edit"></i>
                        </button>
                        <button class="delete-user text-red-600 hover:text-red-800 ml-3" data-id="${row.user_id}">
                            <i class="fas fa-trash"></i>
                        </button>`,
                },
            ],
            paging: true,
            searching: false, 
            responsive: true,
            destroy: true,
            rowCallback: function(row, data) {
				if (data.is_deleted) {
					$(row).addClass("deleted-highlight");
				}
			}
        });
        bindUserActions();
    }
    function reloadUsers(keyword = "", role = "") {
        const url = `/Hotel_Reservation_System/api/users/search?keyword=${encodeURIComponent(keyword)}&role=${encodeURIComponent(role)}`;
        table.ajax.url(url).load(null,false);
    }

    function bindUserActions() {
        // Edit user
        $("#usersTable").on("click", ".edit-user", function () {
            const id = $(this).data("id");
            $.getJSON(`/Hotel_Reservation_System/api/users/getById?id=${id}`, function (data) {
                if (!data) return showToast("User not found.", "bg-red-600");

                $("#user_id").val(data.user_id);
                $("#full_name").val(data.full_name);
                $("#email").val(data.email);
                $("#phone_num").val(data.phone_num);
                $("#gender").val(data.gender);
                $("#role").val(data.role);
                $("#govt_id_type").val(data.govt_id_type);
                $("#govt_id_number").val(data.govt_id_number);
                $("#dob").val(data.dob);
                $("#address").val(data.address);
                $("#status").val(data.status);
                $("#hotel_id").val(data.hotel_id || "");

                $("#userModalTitle").text("Edit User");
                $("#userModal").removeClass("hidden").addClass("flex");
            });
        });

        // Delete user
        $("#usersTable").on("click", ".delete-user", function () {
            const id = $(this).data("id");
            if (!confirm("Are you sure you want to delete this user?")) return;

            $.ajax({
                url: `/Hotel_Reservation_System/api/users/delete?id=${id}`,
                type: "DELETE",
                success: function () {
                    showToast("User deleted successfully!", "bg-green-600");
                    table.ajax.reload(()=>console.log("User Table Updated For Deletion!"));
                },
                error: function (xhr) {
                    showToast("Error deleting user: " + xhr.responseText, "bg-red-600");
                },
            });
        });

        // Search
        $("#searchBox").on("input", function () {
            const keyword = $(this).val();
            const role = $("#roleFilter").val();
            reloadUsers(keyword, role);
        });

        // Role filter
        $("#roleFilter").on("change", function () {
            const keyword = $("#searchBox").val();
            const role = $(this).val();
            reloadUsers(keyword, role);
        });
    }

    // Add User modal
    $("#addUserBtn").on("click", function () {
        $("#userForm")[0].reset();
        $("#user_id").val("");
        $("#userModalTitle").text("Add New User");
        $("#userModal").removeClass("hidden").addClass("flex");
    });

    $("#closeUserModal").on("click", function () {
        $("#userModal").addClass("hidden").removeClass("flex");
        table.ajax.reload();
    });

    // Save user
    $("#userForm").submit(function (e) {
        e.preventDefault();

        const userObj = {
            user_id: $("#user_id").val() || null,
            full_name: $("#full_name").val(),
            email: $("#email").val(),
            password: $("#password").val(),
            gender: $("#gender").val(),
            govt_id_type: $("#govt_id_type").val(),
            govt_id_number: $("#govt_id_number").val(),
            role: $("#role").val(),
            dob: $("#dob").val(),
            address: $("#address").val(),
            status: $("#status").val(),
            phone_num: $("#phone_num").val(),
            hotel_id: $("#hotel_id").val() || 0,
        };

        if (!userObj.email || !userObj.full_name || !userObj.password) {
            return showToast("Please fill all required fields.", "bg-red-600");
        }

        const method = userObj.user_id ? "PUT" : "POST";
        const url = userObj.user_id
            ? "/Hotel_Reservation_System/api/users/update"
            : "/Hotel_Reservation_System/api/users/register";

        $.ajax({
            url,
            type: method,	
            data: JSON.stringify(userObj),
            contentType: "application/json",
            success: function () {
                showToast("User saved successfully!");
                $("#userModal").addClass("hidden").removeClass("flex");
                table.ajax.reload(()=>console.log("User Table Updated for saving!"));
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

    initUsersTable();
});
