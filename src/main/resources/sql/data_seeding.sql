-- =============================================
-- DATABASE SEEDING SCRIPT (ENGLISH VERSION)
-- Purpose: Reset database and populate with EXTENSIVE sample data for testing
-- Usage: Run this script in SQL Server Management Studio (SSMS) against VetClinicDB
-- =============================================
USE [VetClinicDB]
GO

SET NOCOUNT ON;

-- 1. DISABLE FOREIGN KEY CONSTRAINTS
EXEC sp_MSforeachtable "ALTER TABLE ? NOCHECK CONSTRAINT all"
GO

-- 2. CLEAR EXISTING DATA
PRINT 'Cleaning up existing data...'
DELETE FROM [dbo].[Payments];
DELETE FROM [dbo].[Invoices];
DELETE FROM [dbo].[ServiceUsage];
DELETE FROM [dbo].[PrescriptionItems];
DELETE FROM [dbo].[RecordAttachments];
DELETE FROM [dbo].[MedicalRecordAttachments];
DELETE FROM [dbo].[MedicalRecordDetails];
DELETE FROM [dbo].[MedicalRecords];
DELETE FROM [dbo].[Bookings];
DELETE FROM [dbo].[Pets];
DELETE FROM [dbo].[ServicePrices];
DELETE FROM [dbo].[Services];
DELETE FROM [dbo].[ServiceCategories];
DELETE FROM [dbo].[ImportBatches];
DELETE FROM [dbo].[StockLogs];
DELETE FROM [dbo].[Medicines];
DELETE FROM [dbo].[MedicineCategories];
DELETE FROM [dbo].[SupplierDocuments];
DELETE FROM [dbo].[Suppliers];
DELETE FROM [dbo].[DoctorProfiles];
DELETE FROM [dbo].[ReceptionistProfiles];
DELETE FROM [dbo].[UserAuditLogs];
DELETE FROM [dbo].[Customers];
-- Retain Admin accounts only
DELETE FROM [dbo].[Users] WHERE Role != 'ADMIN'; 
GO

-- 3. RE-ENABLE FOREIGN KEY CONSTRAINTS
EXEC sp_MSforeachtable "ALTER TABLE ? WITH CHECK CHECK CONSTRAINT all"
GO

PRINT 'Inserting sample data...'

-- =============================================
-- 4. INSERT DATA
-- =============================================

-- Global Password Hash for '123456': $2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQiy.is

-- A. USERS (10 Doctors, 5 Receptionists)
INSERT INTO [dbo].[Users] ([FullName], [Email], [PasswordHash], [Role], [PhoneNumber], [IsActive], [CreatedAt]) VALUES
-- Doctors
(N'Dr. James Smith', 'doctor1@petcare.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQiy.is', 'DOCTOR', '0901000001', 1, GETDATE()),
(N'Dr. Sarah Johnson', 'doctor2@petcare.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQiy.is', 'DOCTOR', '0901000002', 1, GETDATE()),
(N'Dr. Michael Williams', 'doctor3@petcare.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQiy.is', 'DOCTOR', '0901000003', 1, GETDATE()),
(N'Dr. Emily Davis', 'doctor4@petcare.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQiy.is', 'DOCTOR', '0901000004', 1, GETDATE()),
(N'Dr. Robert Brown', 'doctor5@petcare.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQiy.is', 'DOCTOR', '0901000005', 1, GETDATE()),
(N'Dr. Jessica Wilson', 'doctor6@petcare.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQiy.is', 'DOCTOR', '0901000006', 1, GETDATE()),
(N'Dr. David Miller', 'doctor7@petcare.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQiy.is', 'DOCTOR', '0901000007', 1, GETDATE()),
(N'Dr. Jennifer Taylor', 'doctor8@petcare.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQiy.is', 'DOCTOR', '0901000008', 1, GETDATE()),
(N'Dr. William Anderson', 'doctor9@petcare.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQiy.is', 'DOCTOR', '0901000009', 1, GETDATE()),
(N'Dr. Elizabeth Thomas', 'doctor10@petcare.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQiy.is', 'DOCTOR', '0901000010', 1, GETDATE()),
-- Receptionists
(N'Alice Receptionist', 'reception1@petcare.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQiy.is', 'RECEPTIONIST', '0902000001', 1, GETDATE()),
(N'Bob Clerk', 'reception2@petcare.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQiy.is', 'RECEPTIONIST', '0902000002', 1, GETDATE()),
(N'Charlie Staff', 'reception3@petcare.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQiy.is', 'RECEPTIONIST', '0902000003', 1, GETDATE()),
(N'Diana Frontdesk', 'reception4@petcare.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQiy.is', 'RECEPTIONIST', '0902000004', 1, GETDATE()),
(N'Eve Coordinator', 'reception5@petcare.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQiy.is', 'RECEPTIONIST', '0902000005', 1, GETDATE());

-- DOCTOR PROFILES
INSERT INTO [dbo].[DoctorProfiles] ([UserId], [LicenseNumber], [Specialization], [Degree], [University], [YearOfExperience])
SELECT UserId, 'LIC-' + CAST(UserId AS VARCHAR), 
CASE 
    WHEN UserId % 5 = 0 THEN 'Surgery'
    WHEN UserId % 5 = 1 THEN 'General Medicine'
    WHEN UserId % 5 = 2 THEN 'Dermatology'
    WHEN UserId % 5 = 3 THEN 'Internal Medicine'
    ELSE 'Dentistry'
END, 
'DVM', 'University of Veterinary Medicine', (UserId % 10) + 2 
FROM [dbo].[Users] WHERE Role = 'DOCTOR';

-- B. CUSTOMERS (20 Records)
INSERT INTO [dbo].[Customers] ([FullName], [PhoneNumber], [Address], [Email], [IsDeleted], [CreatedAt], [Role]) VALUES
(N'John Doe', '0911000001', N'123 Main St, Ninh Kieu, Can Tho', 'customer1@gmail.com', 0, GETDATE(), 'CUSTOMER'),
(N'Jane Smith', '0911000002', N'456 Broadway, Ninh Kieu, Can Tho', 'customer2@gmail.com', 0, GETDATE(), 'CUSTOMER'),
(N'Michael Brown', '0911000003', N'789 Market St, Binh Thuy, Can Tho', 'customer3@gmail.com', 0, GETDATE(), 'CUSTOMER'),
(N'Emily Davis', '0911000004', N'321 Ocean Dr, Cai Rang, Can Tho', 'customer4@gmail.com', 0, GETDATE(), 'CUSTOMER'),
(N'Chris Wilson', '0911000005', N'654 Park Ave, Ninh Kieu, Can Tho', 'customer5@gmail.com', 0, GETDATE(), 'CUSTOMER'),
(N'Amanda Moore', '0911000006', N'987 Lake Rd, Phong Dien, Can Tho', 'customer6@gmail.com', 0, GETDATE(), 'CUSTOMER'),
(N'Daniel Taylor', '0911000007', N'147 River St, Ninh Kieu, Can Tho', 'customer7@gmail.com', 0, GETDATE(), 'CUSTOMER'),
(N'Laura Anderson', '0911000008', N'258 Hill St, O Mon, Can Tho', 'customer8@gmail.com', 0, GETDATE(), 'CUSTOMER'),
(N'Robert Thomas', '0911000009', N'369 Cloud St, Thot Not, Can Tho', 'customer9@gmail.com', 0, GETDATE(), 'CUSTOMER'),
(N'Sophia Martinez', '0911000010', N'159 Rain St, Ninh Kieu, Can Tho', 'customer10@gmail.com', 0, GETDATE(), 'CUSTOMER'),
(N'Kevin White', '0911000011', N'753 Sun St, Ninh Kieu, Can Tho', 'customer11@gmail.com', 0, GETDATE(), 'CUSTOMER'),
(N'Olivia Harris', '0911000012', N'852 Moon St, Binh Thuy, Can Tho', 'customer12@gmail.com', 0, GETDATE(), 'CUSTOMER'),
(N'Brian Clark', '0911000013', N'951 Star St, Cai Rang, Can Tho', 'customer13@gmail.com', 0, GETDATE(), 'CUSTOMER'),
(N'Megan Lewis', '0911000014', N'357 Sky St, Ninh Kieu, Can Tho', 'customer14@gmail.com', 0, GETDATE(), 'CUSTOMER'),
(N'Joshua Walker', '0911000015', N'159 Earth St, Ninh Kieu, Can Tho', 'customer15@gmail.com', 0, GETDATE(), 'CUSTOMER'),
(N'Hannah Hall', '0911000016', N'753 Mars St, Ninh Kieu, Can Tho', 'customer16@gmail.com', 0, GETDATE(), 'CUSTOMER'),
(N'Andrew Allen', '0911000017', N'852 Jupiter St, Binh Thuy, Can Tho', 'customer17@gmail.com', 0, GETDATE(), 'CUSTOMER'),
(N'Ashley Young', '0911000018', N'963 Saturn St, Cai Rang, Can Tho', 'customer18@gmail.com', 0, GETDATE(), 'CUSTOMER'),
(N'Matthew King', '0911000019', N'147 Pluto St, Ninh Kieu, Can Tho', 'customer19@gmail.com', 0, GETDATE(), 'CUSTOMER'),
(N'Jessica Wright', '0911000020', N'258 Comet St, Ninh Kieu, Can Tho', 'customer20@gmail.com', 0, GETDATE(), 'CUSTOMER');

-- C. PETS (30 Records)
INSERT INTO [dbo].[Pets] ([CustomerId], [PetCode], [PetName], [Species], [Breed], [Sex], [DateOfBirth], [CurrentWeight], [IsSterilized], [IsDeleted], [Color]) VALUES
(1, 'P1001', N'Bella', 'Dog', N'Golden Retriever', 'F', '2022-01-01', 25.0, 1, 0, N'Gold'),
(1, 'P1002', N'Max', 'Dog', N'German Shepherd', 'M', '2021-06-15', 30.5, 1, 0, N'Black & Tan'),
(2, 'P1003', N'Luna', 'Cat', N'Siamese', 'F', '2023-02-10', 3.8, 0, 0, N'Cream'),
(2, 'P1004', N'Charlie', 'Dog', N'Labrador', 'M', '2020-11-20', 28.0, 1, 0, N'Chocolate'),
(3, 'P1005', N'Lucy', 'Dog', N'Beagle', 'F', '2022-08-05', 10.0, 0, 0, N'Tricolor'),
(3, 'P1006', N'Cooper', 'Cat', N'Maine Coon', 'M', '2021-04-12', 6.5, 1, 0, N'Grey'),
(4, 'P1007', N'Daisy', 'Dog', N'Poodle', 'F', '2023-05-25', 6.0, 0, 0, N'White'),
(4, 'P1008', N'Milo', 'Cat', N'Persian', 'M', '2022-09-09', 4.2, 1, 0, N'White'),
(5, 'P1009', N'Rocky', 'Dog', N'Bulldog', 'M', '2021-01-30', 22.0, 0, 0, N'Brindle'),
(5, 'P1010', N'Lola', 'Cat', N'Ragdoll', 'F', '2023-03-15', 3.9, 0, 0, N'Blue Point'),
(6, 'P1011', N'Sadie', 'Dog', N'Boxer', 'F', '2020-07-20', 24.0, 1, 0, N'Fawn'),
(6, 'P1012', N'Buddy', 'Dog', N'Pug', 'M', '2022-12-01', 8.5, 0, 0, N'Fawn'),
(7, 'P1013', N'Bailey', 'Dog', N'Husky', 'F', '2021-09-18', 21.0, 1, 0, N'Black & White'),
(7, 'P1014', N'Coco', 'Cat', N'Sphynx', 'F', '2023-01-11', 3.0, 0, 0, N'Pink'),
(8, 'P1015', N'Teddy', 'Dog', N'Pomeranian', 'M', '2022-06-25', 2.5, 0, 0, N'Orange'),
(9, 'P1016', N'Molly', 'Cat', N'British Shorthair', 'F', '2021-08-30', 4.5, 1, 0, N'Blue'),
(10, 'P1017', N'Bear', 'Dog', N'Chow Chow', 'M', '2020-05-05', 27.0, 1, 0, N'Red'),
(11, 'P1018', N'Tucker', 'Dog', N'Rottweiler', 'M', '2021-10-10', 45.0, 1, 0, N'Black'),
(12, 'P1019', N'Zoey', 'Cat', N'Scottish Fold', 'F', '2022-11-22', 3.5, 0, 0, N'White'),
(13, 'P1020', N'Duke', 'Dog', N'Great Dane', 'M', '2020-03-03', 60.0, 1, 0, N'Harlequin'),
(14, 'P1021', N'Harley', 'Dog', N'Dalmation', 'M', '2021-07-07', 25.0, 0, 0, N'Spotted'),
(15, 'P1022', N'Maggie', 'Cat', N'Bengal', 'F', '2023-04-14', 4.0, 1, 0, N'Leopard'),
(16, 'P1023', N'Jack', 'Dog', N'Corgi', 'M', '2022-05-09', 11.0, 0, 0, N'Sable'),
(17, 'P1024', N'Sophie', 'Dog', N'Shih Tzu', 'F', '2021-02-28', 5.5, 1, 0, N'Gold'),
(18, 'P1025', N'Leo', 'Cat', N'Russian Blue', 'M', '2022-09-19', 4.8, 0, 0, N'Blue'),
(19, 'P1026', N'Riley', 'Dog', N'Border Collie', 'M', '2021-12-12', 18.0, 1, 0, N'Black & White'),
(20, 'P1027', N'Ruby', 'Cat', N'Abyssinian', 'F', '2023-01-20', 3.2, 0, 0, N'Ruddy'),
(20, 'P1028', N'Oliver', 'Cat', N'Domestic Short Hair', 'M', '2020-06-10', 5.0, 1, 0, N'Ginger'),
(20, 'P1029', N'Chloe', 'Dog', N'Chihuahua', 'F', '2022-03-30', 2.0, 0, 0, N'Fawn'),
(20, 'P1030', N'Buster', 'Dog', N'Bulldog', 'M', '2021-08-15', 23.0, 1, 0, N'White');

-- D. SERVICE CATEGORIES (7 Departments)
INSERT INTO [dbo].[ServiceCategories] ([CategoryName], [Description], [IsActive], [ImageUrl]) VALUES
(N'General Medicine', N'Routine check-ups and general health consultation', 1, 'https://cdn-icons-png.flaticon.com/512/3047/3047928.png'),
(N'Internal Medicine', N'Diagnosis and treatment of internal organ diseases', 1, 'https://cdn-icons-png.flaticon.com/512/1501/1501490.png'),
(N'Surgery', N'Soft tissue and orthopedic surgical procedures', 1, 'https://cdn-icons-png.flaticon.com/512/1501/1501498.png'),
(N'Dermatology', N'Diagnosis and treatment of skin, hair, and nail conditions', 1, 'https://cdn-icons-png.flaticon.com/512/1501/1501484.png'),
(N'Dentistry', N'Dental cleaning, extraction, and oral surgery', 1, 'https://cdn-icons-png.flaticon.com/512/2813/2813350.png'),
(N'Vaccination', N'Preventive immunization against common diseases', 1, 'https://cdn-icons-png.flaticon.com/512/2809/2809623.png'),
(N'Spa & Grooming', N'Professional bathing, grooming, and styling', 1, 'https://cdn-icons-png.flaticon.com/512/2809/2809669.png');

-- Get Category IDs
DECLARE @CatGen INT = (SELECT CategoryId FROM ServiceCategories WHERE CategoryName = N'General Medicine');
DECLARE @CatInt INT = (SELECT CategoryId FROM ServiceCategories WHERE CategoryName = N'Internal Medicine');
DECLARE @CatSurg INT = (SELECT CategoryId FROM ServiceCategories WHERE CategoryName = N'Surgery');
DECLARE @CatDerm INT = (SELECT CategoryId FROM ServiceCategories WHERE CategoryName = N'Dermatology');
DECLARE @CatDent INT = (SELECT CategoryId FROM ServiceCategories WHERE CategoryName = N'Dentistry');
DECLARE @CatVac INT = (SELECT CategoryId FROM ServiceCategories WHERE CategoryName = N'Vaccination');
DECLARE @CatSpa INT = (SELECT CategoryId FROM ServiceCategories WHERE CategoryName = N'Spa & Grooming');

-- E. SERVICES (3-5 Per Department)
INSERT INTO [dbo].[Services] ([ServiceName], [Description], [Price], [DurationMinutes], [IsActive], [CategoryId], [DetailedDescription]) VALUES
-- General
(N'General Consultation', N'Basic physical examination', 200000, 30, 1, @CatGen, N'Head-to-tail physical exam'),
(N'Follow-up Visit', N'Re-examination for ongoing cases', 150000, 20, 1, @CatGen, N'Progress check for treated conditions'),
(N'Emergency Consultation', N'Urgent care for critical conditions', 500000, 45, 1, @CatGen, N'Immediate attention for trauma or acute illness'),
(N'Health Certificate', N'Official health certificate issuance', 250000, 30, 1, @CatGen, N'For travel or insurance purposes'),
-- Internal
(N'Digestive Treatment', N'Treatment for vomiting, diarrhea, etc.', 300000, 30, 1, @CatInt, N'Includes diagnosis and medication'),
(N'Respiratory Therapy', N'Treatment for cough, asthma, pneumonia', 350000, 30, 1, @CatInt, N'Nebulization and medication'),
(N'Kidney Care', N'Management of renal diseases', 400000, 40, 1, @CatInt, N'Fluid therapy and diet consultation'),
-- Surgery
(N'Spay (Female)', N'Sterilization surgery for females', 1500000, 90, 1, @CatSurg, N'Includes anesthesia and monitoring'),
(N'Neuter (Male)', N'Sterilization surgery for males', 1000000, 60, 1, @CatSurg, N'Includes anesthesia and monitoring'),
(N'Wound Suturing', N'Stitching of open wounds', 500000, 45, 1, @CatSurg, N'For trauma or accidents'),
(N'Tumor Removal', N'Surgical excision of masses', 2000000, 120, 1, @CatSurg, N'Pathology submission separate'),
-- Dermatology
(N'Skin Scraping', N'Microscopic exam for parasites', 150000, 20, 1, @CatDerm, N'Diagnosis of mange, mites'),
(N'Allergy Testing', N'Identification of allergens', 800000, 30, 1, @CatDerm, N'Blood or skin test'),
(N'Ear Cleaning', N'Deep ear flush and medication', 200000, 30, 1, @CatDerm, N'For ear mites or bacteria'),
(N'Fungal Treatment', N'Treatment for ringworm/fungal infections', 300000, 30, 1, @CatDerm, N'Topical or oral medication'),
-- Dentistry
(N'Dental Cleaning', N'Scaling and polishing', 500000, 60, 1, @CatDent, N'Ultrasonic scaling under anesthesia'),
(N'Tooth Extraction', N'Removal of infected teeth', 300000, 45, 1, @CatDent, N'Price per tooth'),
(N'Dental X-Ray', N'Radiograph of teeth roots', 400000, 30, 1, @CatDent, N'To detect hidden decay'),
-- Vaccination
(N'Rabies Vaccine', N'Prevention of Rabies', 100000, 15, 1, @CatVac, N'Mandatory annual shot'),
(N'7-in-1 Dog Vaccine', N'Comprehensive dog protection', 350000, 15, 1, @CatVac, N'Parvo, Distemper, Adeno, Lepto...'),
(N'4-in-1 Cat Vaccine', N'Comprehensive cat protection', 300000, 15, 1, @CatVac, N'Panleukopenia, Rhinotracheitis, Calici...'),
-- Spa
(N'Basic Bath', N'Shampoo and towel dry', 150000, 60, 1, @CatSpa, N'Includes ear cleaning'),
(N'Full Grooming', N'Bath, cut, and style', 350000, 120, 1, @CatSpa, N'Breed specific styling'),
(N'Nail Trimming', N'Clipping and filing nails', 50000, 15, 1, @CatSpa, N'Safe and quick'),
(N'De-shedding', N'Removal of loose undercoat', 250000, 90, 1, @CatSpa, N'Reduces shedding significantly');

-- F. SUPPLIERS & MEDICINES
INSERT INTO [dbo].[Suppliers] ([supplierName], [phoneNumber], [email], [address], [isActive], [startDate]) VALUES
(N'Zoetis Global', '0281111222', 'sales@zoetis.com', N'USA', 1, GETDATE()),
(N'Bayer Animal Health', '0283333444', 'contact@bayer.com', N'Germany', 1, GETDATE()),
(N'Merck Veterinary', '0285555666', 'support@merck.com', N'USA', 1, GETDATE());

INSERT INTO [dbo].[MedicineCategories] ([categoryName], [description]) VALUES
(N'Antibiotics', N'Bacterial infection treatment'),
(N'Anti-inflammatories', N'Pain and inflammation relief'),
(N'Parasiticides', N'Flea, tick, and worm control'),
(N'Vitamins', N'Nutritional supplements');

DECLARE @SuplZoetis INT = (SELECT supplierId FROM Suppliers WHERE supplierName = N'Zoetis Global');
DECLARE @CatAntibiotic INT = (SELECT categoryId FROM MedicineCategories WHERE categoryName = N'Antibiotics');
DECLARE @CatPain INT = (SELECT categoryId FROM MedicineCategories WHERE categoryName = N'Anti-inflammatories');

INSERT INTO [dbo].[Medicines] ([MedicineName], [Category], [Unit], [StockQuantity], [Price], [IsActive], [CategoryId], [Description]) VALUES
(N'Clavamox', 'Antibiotics', 'Tab', 500, 15000, 1, @CatAntibiotic, N'Amoxicillin + Clavulanate'),
(N'Convenia', 'Antibiotics', 'Vial', 50, 2500000, 1, @CatAntibiotic, N'Long-acting injectable'),
(N'Rimadyl', 'Anti-inflammatories', 'Tab', 300, 25000, 1, @CatPain, N'Carprofen for dogs'),
(N'Metacam', 'Anti-inflammatories', 'Bottle', 100, 800000, 1, @CatPain, N'Meloxicam oral suspension'),
(N'Simparica', 'Parasiticides', 'Tab', 400, 150000, 1, NULL, N'Flea and Tick monthly'),
(N'Revolution', 'Parasiticides', 'Tube', 300, 200000, 1, NULL, N'Topical spot-on');

-- G. SAMPLE BOOKINGS (Mix of Past, Present, Future)
-- Variables for loop-like insertion
DECLARE @i INT = 1;
DECLARE @TotalBookings INT = 20;

-- Simple manual insertion for controlled scenarios
DECLARE @Doc1 INT = (SELECT TOP 1 UserId FROM Users WHERE Role = 'DOCTOR');
DECLARE @Rec1 INT = (SELECT TOP 1 UserId FROM Users WHERE Role = 'RECEPTIONIST');
DECLARE @Cust1 INT, @Pet1 INT, @Svc1 INT;

-- 1. Past Completed Bookings (Yesterday)
INSERT INTO [dbo].[Bookings] ([CustomerId], [PetId], [ServiceId], [DoctorId], [BookingDate], [StartTime], [EndTime], [Status], [Note], [CreatedBy])
SELECT TOP 5 CustomerId, (SELECT TOP 1 PetId FROM Pets WHERE CustomerId = C.CustomerId), 
(SELECT TOP 1 ServiceId FROM Services ORDER BY NEWID()), 
(SELECT TOP 1 UserId FROM Users WHERE Role = 'DOCTOR' ORDER BY NEWID()),
CAST(GETDATE()-1 AS DATE), '09:00:00', '09:30:00', 'COMPLETED', N'Routine Checkup', @Rec1
FROM Customers C;

-- 2. Today's Bookings (Mix of Status)
-- CHECKED_IN
INSERT INTO [dbo].[Bookings] ([CustomerId], [PetId], [ServiceId], [DoctorId], [BookingDate], [StartTime], [EndTime], [Status], [Note], [CreatedBy])
SELECT TOP 2 CustomerId, (SELECT TOP 1 PetId FROM Pets WHERE CustomerId = C.CustomerId), 
(SELECT TOP 1 ServiceId FROM Services ORDER BY NEWID()), 
@Doc1,
CAST(GETDATE() AS DATE), '08:30:00', '09:00:00', 'CHECKED_IN', N'Waiting for results', @Rec1
FROM Customers C ORDER BY CustomerId DESC;

-- WAITING_PAYMENT
INSERT INTO [dbo].[Bookings] ([CustomerId], [PetId], [ServiceId], [DoctorId], [BookingDate], [StartTime], [EndTime], [Status], [Note], [CreatedBy])
SELECT TOP 1 CustomerId, (SELECT TOP 1 PetId FROM Pets WHERE CustomerId = C.CustomerId), 
(SELECT TOP 1 ServiceId FROM Services ORDER BY NEWID()), 
@Doc1,
CAST(GETDATE() AS DATE), '10:00:00', '10:30:00', 'WAITING_PAYMENT', N'Finished exam', @Rec1
FROM Customers C WHERE CustomerId = 10;

-- BOOKED (Future today)
INSERT INTO [dbo].[Bookings] ([CustomerId], [PetId], [ServiceId], [DoctorId], [BookingDate], [StartTime], [EndTime], [Status], [Note], [CreatedBy])
SELECT TOP 3 CustomerId, (SELECT TOP 1 PetId FROM Pets WHERE CustomerId = C.CustomerId), 
(SELECT TOP 1 ServiceId FROM Services ORDER BY NEWID()), 
(SELECT TOP 1 UserId FROM Users WHERE Role = 'DOCTOR' ORDER BY NEWID()),
CAST(GETDATE() AS DATE), '14:00:00', '14:30:00', 'BOOKED', N'Afternoon slot', @Rec1
FROM Customers C WHERE CustomerId BETWEEN 11 AND 15;

-- 3. Future Bookings (Tomorrow)
INSERT INTO [dbo].[Bookings] ([CustomerId], [PetId], [ServiceId], [DoctorId], [BookingDate], [StartTime], [EndTime], [Status], [Note], [CreatedBy])
SELECT TOP 5 CustomerId, (SELECT TOP 1 PetId FROM Pets WHERE CustomerId = C.CustomerId), 
(SELECT TOP 1 ServiceId FROM Services ORDER BY NEWID()), 
(SELECT TOP 1 UserId FROM Users WHERE Role = 'DOCTOR' ORDER BY NEWID()),
CAST(GETDATE()+1 AS DATE), '09:00:00', '09:30:00', 'BOOKED', N'Upcoming appointment', @Rec1
FROM Customers C ORDER BY NEWID();

PRINT 'Seeding completed successfully.'
