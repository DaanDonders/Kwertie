-- Create the database if it doesn't exist
IF DB_ID('KwertieDB') IS NULL
    CREATE DATABASE KwertieDB;
GO

-- Switch to the database
USE KwertieDB;
GO

-- Create table
IF OBJECT_ID('dbo.Messages', 'U') IS NULL
BEGIN
    CREATE TABLE Messages (
        Id INT PRIMARY KEY IDENTITY(1,1),
        Text NVARCHAR(255) NOT NULL
    );
END
GO

-- Insert Hello World row
INSERT INTO Messages (Text) VALUES ('Hello World');
GO