
CREATE TABLE bmtc_scraper.Route_Info(
    -- Primary key
    Id INT IDENTITY(1,1) PRIMARY KEY,

    -- Fields from GetAllRouteList API response
    RouteId INT NOT NULL,                    -- Unique route identifier from API
    RouteNo NVARCHAR(50) NOT NULL,           -- Route number (e.g., "89-C UP")
    RouteName NVARCHAR(100) NOT NULL,        -- Route name (e.g., "KBS-CVN")
    FromStationId INT NOT NULL,              -- Starting station ID
    FromStation NVARCHAR(200) NOT NULL,      -- Starting station name
    ToStationId INT NOT NULL,                -- Ending station ID
    ToStation NVARCHAR(200) NOT NULL,        -- Ending station name

    -- Additional fields for our application
    IsActive BIT NOT NULL DEFAULT 1,         -- Whether route is currently active (1=true, 0=false)
    LastUpdated DATETIME2 NOT NULL DEFAULT GETDATE(),  -- When record was last updated
    CreatedAt DATETIME2 NOT NULL DEFAULT GETDATE()     -- When record was created
);

-- Create indexes for better query performance
CREATE INDEX IX_Route_Info_RouteId ON bmtc_scraper.Route_Info(RouteId);
CREATE INDEX IX_Route_Info_RouteNo ON bmtc_scraper.Route_Info(RouteNo);
CREATE INDEX IX_Route_Info_IsActive ON bmtc_scraper.Route_Info(IsActive) WHERE IsActive = 1;

-- Optional: Add a constraint to ensure RouteId is unique (if API guarantees uniqueness)
ALTER TABLE bmtc_scraper.Route_Info ADD CONSTRAINT UQ_Route_Info_RouteId UNIQUE (RouteId);
