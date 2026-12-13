USE LAB2_MaHoaHienDai;
GO

SELECT
    user_id,
    username,
    salt,
    password_hash,
    created_at
FROM dbo.app_users;
GO

SELECT *
FROM dbo.crypto_history
ORDER BY history_id DESC;
GO

SELECT
    algorithm,
    operation,
    COUNT(*) AS SoLan
FROM dbo.crypto_history
GROUP BY algorithm, operation
ORDER BY algorithm, operation;
GO