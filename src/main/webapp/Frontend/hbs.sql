use HBS_PROJECT
IF NOT EXISTS (
    SELECT TABLE_NAME 
    FROM INFORMATION_SCHEMA.TABLES 
    WHERE TABLE_SCHEMA = 'hbs' 
    AND TABLE_NAME = 'M_D_USERS'
)
BEGIN
    CREATE TABLE [hbs].[M_D_USERS] (
        [user_id] INT IDENTITY(1,1) NOT NULL,                  -- Auto-increment primary key
        [full_name] VARCHAR(100) NULL,                         -- Full name
        [email] VARCHAR(100) UNIQUE NULL,                      -- Email must be unique
        [password_hash] VARCHAR(256) NULL,                     -- Encrypted password
        [gender] VARCHAR(10) NULL,                             -- Male / Female / Other
        [govt_id_type] VARCHAR(50) NULL,                       -- Government ID type
        [govt_id_number] VARCHAR(50) NULL,                     -- Government ID number
        [role] VARCHAR(20) NULL,                               -- 'user' or 'manager'
        [dob] DATE NULL,                                       -- Date of birth
        [age] INT NULL,                                        -- Calculated age
        [address] TEXT NULL,                                   -- Full address
        [hotel_id] INT DEFAULT (0) NULL,                                   -- Optional, for managers
        [status] VARCHAR(20) NULL,                             -- Manager status
        [phone_num] VARCHAR(10) NULL,                          -- Phone number
        [is_deleted] BIT DEFAULT (0) NULL,                     -- Soft delete flag
        [created_at] DATETIME DEFAULT (GETDATE()) NULL,        -- Record creation time
        [updated_at] DATETIME NULL,                            -- Record updated time
        PRIMARY KEY CLUSTERED ([user_id] ASC)
    )
END
GO

select * from hbs.M_D_USERS

INSERT INTO [hbs].[M_D_USERS](full_name,email,password_hash,gender,govt_id_type,govt_id_number,role,dob,age,address,hotel_id,status,phone_num)
				values ('Trisha','trisha@gmail.com','5d41402abc4b2a76b9719d911017c592','Female','Addhar','7546546456457','ADMIN','2004-12-10',21,'Trichy',0,'ACTIVE','6566547843');

IF NOT EXISTS (
    SELECT TABLE_NAME 
    FROM INFORMATION_SCHEMA.TABLES 
    WHERE TABLE_SCHEMA = 'hbs' 
    AND TABLE_NAME = 'M_D_HOTELS'
)
BEGIN
    CREATE TABLE [hbs].[M_D_HOTELS] (
        [hotel_id] INT IDENTITY(1,1) NOT NULL,                -- Auto-increment primary key

        -- Worker Information Fields (all nullable)
        [hotel_name] VARCHAR(100) NULL,                      -- Name of the worker
        [no_of_floors] INT NULL,                               -- Number of floors handled (optional)
        [room_types] VARCHAR(50) NULL,                       -- Comma-separated room types handled
        [ratings] [decimal](1,1) NULL,
        [location] VARCHAR(50) NULL,                         -- Location or assigned area
        [email] VARCHAR(100) NULL,                            -- Email of worker
        [phone_num] VARCHAR(10) NULL,                         -- Contact number

        -- Image Data Columns
        [image_id] UNIQUEIDENTIFIER DEFAULT NEWID() NULL,      -- Unique ID for image
        [image_data] VARBINARY(MAX) NULL,                      -- Actual image stored as binary data
        [image_hash] VARCHAR(256) NULL,                       -- Hash of the image for duplicate detection

        -- Common Metadata Columns
        [is_deleted] BIT DEFAULT (0) NULL,                     -- Soft delete flag
        [created_at] DATETIME DEFAULT (GETDATE()) NULL,        -- Record creation time
        [updated_at] DATETIME NULL,                            -- Record updated time

        PRIMARY KEY CLUSTERED ([hotel_id] ASC)
    )
END
GO

CREATE TABLE [hbs].[M_D_ROOMS] (
    [room_id] INT IDENTITY(1,1) NOT NULL,                 -- Unique room ID
    [hotel_id] INT NULL,                              -- Hotel reference
    [room_number] INT NULL,                   -- Room number
    [floor_number] INT NULL,                          -- Floor number
    [room_type] VARCHAR(20) NULL,                     -- Type of room
    [price_per_day] DECIMAL(10,2) NULL,             -- Cost per night
    [availability_status] VARCHAR(20) DEFAULT ('NOT AVAILABLE') NULL,  -- Availability state
    [is_deleted] BIT DEFAULT (0) NULL,                    -- Soft delete flag
    [created_at] DATETIME DEFAULT (GETDATE()) NULL,       -- Record creation time
    [updated_at] DATETIME NULL,                           -- Record update time

    PRIMARY KEY CLUSTERED ([room_id] ASC)
);

INSERT INTO [hbs].[M_D_ROOMS] 
(
    [hotel_id],
    [room_number],
    [floor_number],
    [room_type],
    [price_per_day],
    [availability_status],
    [is_deleted],
    [created_at],
    [updated_at]
)
VALUES
(1, 101, 1, 'Deluxe', 2500.00, 'AVAILABLE', 0, GETDATE(), NULL),
(1, 102, 1, 'Suite', 4000.00, 'NOT AVAILABLE', 0, GETDATE(), NULL),
(2, 201, 2, 'Premium', 3200.00, 'AVAILABLE', 0, GETDATE(), NULL),
(2, 202, 2, 'Deluxe', 2700.00, 'AVAILABLE', 0, GETDATE(), NULL),
(3, 301, 3, 'Suite', 4500.00, 'NOT AVAILABLE', 0, GETDATE(), NULL);


CREATE TABLE [hbs].[M_D_BOOKINGS] (
    [booking_id] INT IDENTITY(1,1) NOT NULL,                 -- Booking ID
    [user_id] INT NULL,                                      -- User reference
    [hotel_id] INT NULL,                                     -- Hotel reference
    [room_id] INT NULL,                                      -- Room reference
    [payment_id] INT NULL,
    [check_in_date] DATE NULL,                               -- Check-in date
    [check_out_date] DATE NULL,                              -- Check-out date
    [total_members] INT NULL,                                -- Total number of guests
    [total_amount] DECIMAL(10,2) NULL,                       -- Total booking amount
    [status] VARCHAR(20) DEFAULT ('PENDING') NULL,           -- Booking status
    [ratings] INT NULL,                                       -- User rating after stay
    [is_deleted] BIT DEFAULT (0) NULL,                       -- Soft delete flag
    [created_at] DATETIME DEFAULT (GETDATE()) NULL,          -- Record creation time
    [updated_at] DATETIME NULL,                              -- Record update time

    PRIMARY KEY CLUSTERED ([booking_id] ASC)
);
drop table [HBS].[M_D_BOOKINGS]
select * from [hbs].[m_d_bookings]



-- ALTER the column data type
ALTER TABLE [hbs].[M_D_HOTELS]
ALTER COLUMN [ratings] DECIMAL(2,1) NULL;



update hbs.M_D_HOTELS
set ratings=3.5
where hotel_id>16 and hotel_id<20

select * from hbs.M_D_HOTELS
select * from hbs.M_D_USERS



update hbs.M_D_HOTELS
set ratings='3.5'
where hotel_id=5;



CREATE TABLE [hbs].[M_D_PAYMENTS] (
    [payment_id] INT IDENTITY(1,1) NOT NULL,                 -- Unique payment ID
    [booking_id] INT NULL,                               -- Reference to booking
    [payment_mode] VARCHAR(30) NULL,                     -- Mode (e.g., CARD, UPI, CASH)
    [transaction_id] VARCHAR(100) NULL,                      -- Transaction reference ID
    [amount_paid] DECIMAL(10,2) NULL,                    -- Payment amount
    [payment_status] VARCHAR(20) DEFAULT ('PENDING') NULL,   -- Payment status
    [payment_date] DATETIME DEFAULT (GETDATE()) NULL,        -- Payment timestamp
    [is_refunded] BIT DEFAULT (0) NULL,                      -- Refund flag
    [is_deleted] BIT DEFAULT (0) NULL,                       -- Soft delete flag
    [created_at] DATETIME DEFAULT (GETDATE()) NULL,          -- Record creation time
    [updated_at] DATETIME NULL,                              -- Record update time

    PRIMARY KEY CLUSTERED ([payment_id] ASC),
);


INSERT INTO [hbs].[M_D_BOOKINGS]
(
    [user_id],
    [hotel_id],
    [room_id],
    [payment_id],
    [check_in_date],
    [check_out_date],
    [total_members],
    [total_amount],
    [status],
    [ratings],
    [is_deleted],
    [created_at],
    [updated_at]
)
VALUES
(1, 1, 101, 1, '2025-10-01', '2025-10-03', 2, 5000.00, 'CONFIRMED', 5, 0, GETDATE(), NULL),
(2, 1, 102, 2, '2025-10-05', '2025-10-07', 3, 7200.00, 'PENDING', NULL, 0, GETDATE(), NULL),
(3, 2, 201, 3, '2025-10-10', '2025-10-12', 2, 4800.00, 'CANCELLED', NULL, 0, GETDATE(), NULL),
(4, 3, 301, 4, '2025-10-15', '2025-10-18', 4, 9600.00, 'CONFIRMED', 4, 0, GETDATE(), NULL),
(5, 2, 202, 5, '2025-10-20', '2025-10-22', 1, 3200.00, 'CHECKED_OUT', 5, 0, GETDATE(), NULL);



select * from [hbs].[M_D_PAYMENTS]
INSERT INTO [hbs].[M_D_PAYMENTS]
(
    [booking_id],
    [payment_mode],
    [transaction_id],
    [amount_paid],
    [payment_status],
    [payment_date],
    [is_refunded],
    [is_deleted],
    [created_at],
    [updated_at]
)
VALUES
(1, 'CARD', 'TXN-AXIS-20251001-001', 5000.00, 'SUCCESS', '2025-10-01 10:15:00', 0, 0, GETDATE(), NULL),
(2, 'UPI', 'UPI-SBI-20251005-002', 7200.00, 'PENDING', '2025-10-05 14:20:00', 0, 0, GETDATE(), NULL),
(3, 'NETBANKING', 'NB-HDFC-20251010-003', 4800.00, 'FAILED', '2025-10-10 11:30:00', 0, 0, GETDATE(), NULL),
(4, 'CARD', 'TXN-ICICI-20251015-004', 9600.00, 'SUCCESS', '2025-10-15 09:45:00', 0, 0, GETDATE(), NULL),
(5, 'UPI', 'UPI-PAYTM-20251020-005', 3200.00, 'SUCCESS', '2025-10-20 16:10:00', 0, 0, GETDATE(), NULL);



