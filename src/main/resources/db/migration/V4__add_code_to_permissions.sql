-- ============================================================
-- V4__add_code_to_permissions.sql
-- Thêm cột code (UNIQUE, NOT NULL) cho bảng permissions
-- ============================================================

-- 1. Thêm cột code (tạm thời cho phép NULL để không lỗi với 10 dòng đã có)
ALTER TABLE permissions
    ADD COLUMN code VARCHAR(100);

-- 2. Backfill mã code cho toàn bộ 10 permission hiện có từ V2
UPDATE permissions
SET code = CASE name
    -- USER_MANAGEMENT
               WHEN 'View user list'    THEN 'USER:READ'
               WHEN 'Add new user'      THEN 'USER:CREATE'
               WHEN 'Update user'       THEN 'USER:UPDATE'
               WHEN 'Delete/Lock user'  THEN 'USER:DELETE'

    -- PRODUCT_MANAGEMENT
               WHEN 'View product list' THEN 'PRODUCT:READ'
               WHEN 'Add product'       THEN 'PRODUCT:CREATE'
               WHEN 'Update product'    THEN 'PRODUCT:UPDATE'

    -- ORDER_MANAGEMENT
               WHEN 'Create order'      THEN 'ORDER:CREATE'
               WHEN 'View order list'   THEN 'ORDER:READ'
               WHEN 'Cancel order'      THEN 'ORDER:CANCEL'

    -- Fallback an toàn nếu DB local có dòng bạn tự insert thêm ngoài V2
               ELSE UPPER(REPLACE(TRIM(name), ' ', '_'))
    END
WHERE code IS NULL;

-- 3. Khóa ràng buộc NOT NULL và UNIQUE sau khi đã có đủ dữ liệu
ALTER TABLE permissions
    ALTER COLUMN code SET NOT NULL;

ALTER TABLE permissions
    ADD CONSTRAINT uk_permissions_code UNIQUE (code);