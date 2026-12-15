-- Part 4: Voucher, Product Review & Revenue Dashboard Schema (SQL Server)
-- Database: SigmaWolf
-- Safe/idempotent script to add REVIEW table and helpful indexes without modifying existing tables.

IF OBJECT_ID('dbo.REVIEW', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.REVIEW (
        review_id INT IDENTITY(1,1) PRIMARY KEY,
        user_id INT NOT NULL,
        product_id INT NOT NULL,
        order_id INT NULL,
        reviewer_name NVARCHAR(100) NULL,
        rating INT NOT NULL CONSTRAINT CK_REVIEW_RATING CHECK (rating BETWEEN 1 AND 5),
        comment NVARCHAR(1000) NOT NULL,
        created_at DATETIME2 NOT NULL CONSTRAINT DF_REVIEW_CREATED_AT DEFAULT SYSDATETIME(),
        updated_at DATETIME2 NULL,
        status BIT NOT NULL CONSTRAINT DF_REVIEW_STATUS DEFAULT 1,
        CONSTRAINT UQ_REVIEW_USER_PRODUCT UNIQUE (user_id, product_id),
        CONSTRAINT FK_REVIEW_PRODUCT FOREIGN KEY (product_id) REFERENCES dbo.PRODUCT(product_id),
        CONSTRAINT FK_REVIEW_ORDERS FOREIGN KEY (order_id) REFERENCES dbo.ORDERS(order_id)
    );

    -- Add FK to USERS table if Part 1 created dbo.USERS
    IF OBJECT_ID('dbo.USERS', 'U') IS NOT NULL
    BEGIN
        ALTER TABLE dbo.REVIEW
        ADD CONSTRAINT FK_REVIEW_USERS FOREIGN KEY (user_id) REFERENCES dbo.USERS(user_id);
    END
END
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_ORDERS_STATUS_COMPLETED_AT' AND object_id = OBJECT_ID('dbo.ORDERS'))
BEGIN
    CREATE INDEX IX_ORDERS_STATUS_COMPLETED_AT
    ON dbo.ORDERS (order_status, completed_at)
    INCLUDE (final_amount, discount_amount, user_id);
END
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_REVIEW_PRODUCT_STATUS' AND object_id = OBJECT_ID('dbo.REVIEW'))
BEGIN
    CREATE INDEX IX_REVIEW_PRODUCT_STATUS
    ON dbo.REVIEW (product_id, status, created_at DESC);
END
GO
