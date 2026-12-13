USE master;
GO

IF SUSER_ID(N'lab2_app') IS NULL
BEGIN
    CREATE LOGIN [lab2_app]
        WITH PASSWORD = N'REPLACE_WITH_A_STRONG_PASSWORD',
        CHECK_POLICY = ON;
END;
GO

USE LAB2_MaHoaHienDai;
GO

IF DATABASE_PRINCIPAL_ID(N'lab2_app') IS NULL
BEGIN
    CREATE USER [lab2_app] FOR LOGIN [lab2_app];
END;
GO

IF NOT EXISTS (
    SELECT 1
    FROM sys.database_role_members
    WHERE role_principal_id = DATABASE_PRINCIPAL_ID(N'db_datareader')
      AND member_principal_id = DATABASE_PRINCIPAL_ID(N'lab2_app')
)
    ALTER ROLE [db_datareader] ADD MEMBER [lab2_app];

IF NOT EXISTS (
    SELECT 1
    FROM sys.database_role_members
    WHERE role_principal_id = DATABASE_PRINCIPAL_ID(N'db_datawriter')
      AND member_principal_id = DATABASE_PRINCIPAL_ID(N'lab2_app')
)
    ALTER ROLE [db_datawriter] ADD MEMBER [lab2_app];
GO
