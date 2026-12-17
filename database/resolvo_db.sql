-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 17, 2026 at 04:04 PM
-- Server version: 10.11.16-MariaDB
-- PHP Version: 8.3.36

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `resolvo_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `account`
--

CREATE TABLE `account` (
  `account_id` int(11) NOT NULL,
  `role_id` int(11) NOT NULL,
  `department_id` int(11) NOT NULL,
  `first_name` varchar(100) NOT NULL,
  `last_name` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `must_change_password` tinyint(1) NOT NULL DEFAULT 0,
  `phone_number` varchar(50) DEFAULT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `account`
--

INSERT INTO `account` (`account_id`, `role_id`, `department_id`, `first_name`, `last_name`, `email`, `password_hash`, `must_change_password`, `phone_number`, `is_active`, `created_at`) VALUES
(1, 1, 1, 'Test', 'User', 'test@foundationu.com', '2c9341ca4cf3d87b9e4eb905d6a3ec45', 0, NULL, 0, '2026-11-22 12:29:49'),
(2, 2, 1, 'Tech', 'User', 'technician@test.com', '2c9341ca4cf3d87b9e4eb905d6a3ec45', 0, NULL, 1, '2026-11-22 13:27:45'),
(3, 3, 1, 'Admin', 'User', 'admin@test.com', '2c9341ca4cf3d87b9e4eb905d6a3ec45', 0, NULL, 1, '2026-11-22 13:27:45'),
(4, 1, 1, 'Shiercane Brent', 'Albaran', 'shiercanebrent@foundationu.com', '3508b83e52fd76fb0214061db1a0fc6d', 0, NULL, 1, '2026-11-22 17:41:18'),
(5, 2, 4, 'Zen', 'Hakari', 'zenhakari@foundationu.com', '76d59906b79a4a21f19f4d588888dee3', 0, NULL, 1, '2026-12-09 18:18:01'),
(6, 1, 1, 'Haruto', 'Kenshi', 'hiro10@gmail.com', '3508b83e52fd76fb0214061db1a0fc6d', 0, NULL, 1, '2026-12-10 14:27:05'),
(7, 2, 1, 'Lawrence', 'Cataylo', 'cataylo@gmail.com', '3508b83e52fd76fb0214061db1a0fc6d', 0, NULL, 1, '2026-12-10 14:54:47'),
(9, 1, 1, 'Ronin', 'Gabales', 'gabales.ronin@gmail.com', 'b4817957a307c09e45b6340694710664', 0, NULL, 1, '2026-12-10 18:07:11'),
(10, 1, 1, 'Vic Angelo', 'Altaya', 'vicangelo@foundationu.com', '2c9341ca4cf3d87b9e4eb905d6a3ec45', 0, NULL, 1, '2026-12-17 12:11:55'),
(11, 1, 3, 'vic', 'altaya', 'vicaltaya23@gmail.com', '482c811da5d5b4bc6d497ffa98491e38', 0, NULL, 1, '2026-12-17 17:48:11');

-- --------------------------------------------------------

--
-- Table structure for table `building`
--

CREATE TABLE `building` (
  `building_id` int(11) NOT NULL,
  `building_name` varchar(100) NOT NULL,
  `campus_id` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `building`
--

INSERT INTO `building` (`building_id`, `building_name`, `campus_id`) VALUES
(1, 'Asuncion Flores Hall', 1),
(2, 'College of Business Administration', 1),
(3, 'Science Building', 1),
(4, 'University Library Building', 1),
(5, 'Vicente G. Sinco Hall', 1),
(6, 'L.G. Sinco IT Building', 1),
(7, 'Josefina Villarin Hall', 1),
(8, 'College of Agriculture Building', 1),
(9, 'Fine Arts & Architecture Studios', 1),
(10, 'Sofia Soller Sinco Hall', 1),
(11, 'Executive House', 1),
(12, 'Admissions & Registrar Building', 1),
(13, 'Office of Student Life', 1),
(14, 'PAWS Place', 1),
(15, 'Other Main Campus Facilities', 1),
(16, 'Smeets Hall 2', 2),
(17, 'Socorro Y. Miraflor Hall', 2),
(18, 'Grade School Building', 2),
(19, 'High School Building', 2),
(20, 'HS / GS Science Building', 2),
(21, 'North Campus Cafeteria Building', 2),
(22, 'North Campus Gymnasium', 2);

-- --------------------------------------------------------

--
-- Table structure for table `campus`
--

CREATE TABLE `campus` (
  `campus_id` int(11) NOT NULL,
  `campus_name` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `campus`
--

INSERT INTO `campus` (`campus_id`, `campus_name`) VALUES
(1, 'Main Campus'),
(2, 'North Campus');

-- --------------------------------------------------------

--
-- Table structure for table `department`
--

CREATE TABLE `department` (
  `department_id` int(11) NOT NULL,
  `department_name` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `department`
--

INSERT INTO `department` (`department_id`, `department_name`) VALUES
(2, 'College of Agriculture'),
(3, 'College of Arts and Sciences'),
(4, 'College of Business Administration'),
(1, 'College of Computer Studies'),
(5, 'College of Criminology'),
(6, 'College of Education'),
(7, 'College of Hospitality Management'),
(8, 'College of Law & Jurisprudence'),
(9, 'College of Nursing'),
(12, 'Department of Architecture and Fine Arts'),
(13, 'Foundation Preparatory Academy'),
(10, 'Graduate School'),
(11, 'School of Industrial Engineering & Technology');

-- --------------------------------------------------------

--
-- Table structure for table `floor`
--

CREATE TABLE `floor` (
  `floor_id` int(11) NOT NULL,
  `floor_name` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `floor`
--

INSERT INTO `floor` (`floor_id`, `floor_name`) VALUES
(6, 'Fifth Floor'),
(2, 'First Floor'),
(5, 'Fourth Floor'),
(1, 'Ground Floor'),
(3, 'Second Floor'),
(8, 'Seventh Floor'),
(7, 'Sixth Floor'),
(4, 'Third Floor');

-- --------------------------------------------------------

--
-- Table structure for table `location`
--

CREATE TABLE `location` (
  `location_id` int(11) NOT NULL,
  `building_id` int(11) NOT NULL,
  `floor_id` int(11) NOT NULL,
  `room_id` int(11) NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `location`
--

INSERT INTO `location` (`location_id`, `building_id`, `floor_id`, `room_id`, `is_active`) VALUES
(1, 1, 2, 1, 1),
(2, 1, 2, 2, 1),
(3, 1, 2, 3, 1),
(4, 1, 2, 4, 1),
(5, 1, 2, 5, 1),
(6, 1, 2, 6, 1),
(7, 1, 3, 7, 1),
(8, 1, 3, 8, 1),
(9, 1, 3, 9, 1),
(10, 1, 3, 10, 1),
(11, 1, 3, 11, 1),
(12, 1, 3, 12, 1),
(13, 1, 4, 13, 1),
(14, 1, 4, 14, 1),
(15, 1, 4, 15, 1),
(16, 1, 4, 16, 1),
(17, 1, 4, 17, 1),
(18, 1, 4, 18, 1),
(19, 1, 5, 19, 1),
(20, 1, 5, 20, 1),
(21, 1, 5, 21, 1),
(22, 1, 5, 22, 1),
(23, 1, 5, 23, 1),
(24, 1, 5, 24, 1),
(25, 2, 2, 45, 1),
(26, 2, 2, 46, 1),
(27, 2, 2, 47, 1),
(28, 2, 2, 48, 1),
(29, 2, 2, 49, 1),
(30, 2, 2, 50, 1),
(31, 2, 2, 51, 1),
(32, 2, 2, 52, 1),
(33, 2, 3, 53, 1),
(34, 2, 3, 54, 1),
(35, 2, 3, 55, 1),
(36, 2, 3, 56, 1),
(37, 2, 3, 57, 1),
(38, 2, 3, 58, 1),
(39, 2, 3, 59, 1),
(40, 2, 3, 60, 1),
(41, 2, 4, 61, 1),
(42, 2, 4, 62, 1),
(43, 2, 4, 63, 1),
(44, 2, 4, 64, 1),
(45, 2, 4, 65, 1),
(46, 2, 4, 66, 1),
(47, 2, 4, 67, 1),
(48, 2, 4, 68, 1),
(49, 2, 5, 69, 1),
(50, 2, 5, 70, 1),
(51, 2, 5, 71, 1),
(52, 2, 5, 72, 1),
(53, 2, 5, 73, 1),
(54, 2, 5, 74, 1),
(55, 2, 5, 75, 1),
(56, 2, 5, 76, 1),
(57, 6, 2, 108, 1),
(58, 6, 2, 109, 1),
(59, 6, 2, 110, 1),
(60, 6, 2, 111, 1),
(61, 6, 3, 112, 1),
(62, 6, 3, 113, 1),
(63, 6, 3, 114, 1),
(64, 6, 3, 120, 1),
(65, 6, 3, 121, 1),
(66, 6, 3, 122, 1),
(67, 6, 3, 123, 1),
(68, 6, 3, 124, 1),
(69, 7, 2, 25, 1),
(70, 7, 2, 26, 1),
(71, 7, 2, 27, 1),
(72, 7, 2, 28, 1),
(73, 7, 2, 29, 1),
(74, 7, 3, 30, 1),
(75, 7, 3, 31, 1),
(76, 7, 3, 32, 1),
(77, 7, 3, 33, 1),
(78, 7, 3, 34, 1),
(79, 7, 4, 35, 1),
(80, 7, 4, 36, 1),
(81, 7, 4, 37, 1),
(82, 7, 4, 38, 1),
(83, 7, 4, 39, 1),
(84, 7, 5, 40, 1),
(85, 7, 5, 41, 1),
(86, 7, 5, 42, 1),
(87, 7, 5, 43, 1),
(88, 7, 5, 44, 1),
(89, 8, 2, 89, 1),
(90, 8, 2, 90, 1),
(91, 8, 2, 91, 1),
(92, 8, 2, 92, 1),
(93, 8, 2, 93, 1),
(94, 8, 2, 94, 1),
(95, 8, 3, 95, 1),
(96, 8, 3, 96, 1),
(97, 8, 3, 97, 1),
(98, 8, 3, 98, 1),
(99, 8, 3, 99, 1),
(100, 8, 3, 100, 1),
(101, 8, 4, 101, 1),
(102, 8, 4, 102, 1),
(103, 8, 4, 103, 1),
(104, 8, 4, 104, 1),
(105, 8, 4, 105, 1),
(106, 8, 4, 106, 1),
(107, 8, 5, 107, 1),
(108, 9, 2, 77, 1),
(109, 9, 2, 78, 1),
(110, 9, 2, 79, 1),
(111, 9, 2, 80, 1),
(112, 9, 3, 81, 1),
(113, 9, 3, 82, 1),
(114, 9, 3, 83, 1),
(115, 9, 3, 84, 1),
(116, 9, 4, 85, 1),
(117, 9, 4, 86, 1),
(118, 9, 4, 87, 1),
(119, 9, 4, 88, 1),
(120, 10, 1, 125, 1),
(121, 11, 1, 127, 1),
(122, 13, 1, 126, 1),
(123, 22, 1, 115, 1),
(124, 22, 1, 116, 1),
(125, 22, 1, 117, 1),
(126, 9, 1, 118, 1),
(127, 9, 1, 119, 1);

-- --------------------------------------------------------

--
-- Table structure for table `notification`
--

CREATE TABLE `notification` (
  `notification_id` int(11) NOT NULL,
  `account_id` int(11) NOT NULL,
  `ticket_id` int(11) DEFAULT NULL,
  `message` varchar(255) NOT NULL,
  `is_read` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `notification`
--

INSERT INTO `notification` (`notification_id`, `account_id`, `ticket_id`, `message`, `is_read`, `created_at`) VALUES
(1, 3, 5, 'New ticket #5 was submitted: Problem in PAWS Conference', 1, '2026-12-09 19:42:58'),
(2, 5, 5, 'You were assigned to ticket #5: #5 ? Problem in PAWS Conference', 1, '2026-12-09 21:38:21'),
(3, 3, 6, 'New ticket #6 was submitted: Naay problema diri sa CISCO', 1, '2026-12-09 21:51:49'),
(4, 4, 4, 'Your ticket #4 has been resolved by a technician.', 1, '2026-12-09 23:03:28'),
(5, 3, 7, 'New ticket #7 was submitted: Naay problema sa CS Lab', 1, '2026-12-09 23:46:38'),
(6, 2, 7, 'You were assigned to ticket #7: #7 ? Naay problema sa CS Lab', 1, '2026-12-09 23:48:12'),
(7, 2, 7, 'You were assigned to ticket #7: #7 ? Naay problema sa CS Lab', 1, '2026-12-09 23:48:12'),
(8, 3, 8, 'New ticket #8 was submitted: Ali sa diri sa PAWS', 1, '2026-12-09 23:55:39'),
(9, 5, 8, 'You were assigned to ticket #8: #8 ? Ali sa diri sa PAWS', 1, '2026-12-09 23:56:32'),
(10, 2, 8, 'You were assigned to ticket #8: #8 ? Ali sa diri sa PAWS', 1, '2026-12-09 23:56:33'),
(11, 1, 8, 'Your ticket #8 has been resolved by a technician.', 0, '2026-12-10 00:03:18'),
(12, 2, 7, 'You were reassigned to ticket #7: Software Installation / Update', 1, '2026-12-10 00:17:13'),
(13, 2, 7, 'You were reassigned to ticket #7: Software Installation / Update', 1, '2026-12-10 00:17:46'),
(14, 5, 7, 'You were reassigned to ticket #7: Software Installation / Update', 1, '2026-12-10 00:17:55'),
(15, 2, 7, 'You were reassigned to ticket #7: Software Installation / Update', 1, '2026-12-10 00:18:01'),
(16, 3, 9, 'New ticket #9 was submitted: Problem in CISCO', 1, '2026-12-10 18:09:28'),
(17, 2, 9, 'You were assigned to ticket #9: #9 · Problem in CISCO', 0, '2026-12-10 18:10:03'),
(18, 9, 9, 'Your ticket #9 has been resolved by a technician.', 1, '2026-12-10 18:10:39'),
(19, 3, 10, 'New ticket #10 was submitted: There is a problem in PAWS', 1, '2026-12-17 12:14:46'),
(20, 7, 6, 'You were assigned to ticket #6: #6 · Naay problema diri sa CISCO', 0, '2026-12-17 12:17:00'),
(21, 2, 10, 'You were assigned to ticket #10: #10 · There is a problem in PAWS', 0, '2026-12-17 12:18:00'),
(22, 7, 10, 'You were assigned to ticket #10: #10 · There is a problem in PAWS', 0, '2026-12-17 12:18:00'),
(23, 4, 7, 'Your ticket #7 has been resolved by a technician.', 1, '2026-12-17 12:28:22'),
(24, 10, 10, 'Your ticket #10 has been resolved by a technician.', 1, '2026-12-17 12:35:13'),
(25, 4, 6, 'Your ticket #6 has been resolved by a technician.', 1, '2026-12-17 12:35:27'),
(26, 3, NULL, 'Password reset request: Zen Hakari (zenhakari@foundationu.com) needs a temporary password.', 1, '2026-12-17 12:59:25'),
(27, 3, NULL, 'Password reset request: Zen Hakari (zenhakari@foundationu.com) needs a temporary password.', 1, '2026-12-17 13:01:50'),
(28, 3, NULL, 'Password reset request: Vic Angelo Altaya (vicangelo@foundationu.com) needs a temporary password.', 1, '2026-12-17 13:24:14'),
(29, 4, 5, 'Your ticket #5 has been resolved by a technician.', 0, '2026-12-17 17:35:16'),
(30, 3, 11, 'New ticket #11 was submitted: WIFI ISSUE', 0, '2026-12-17 17:51:52'),
(31, 5, 11, 'You were assigned to ticket #11: #11 · WIFI ISSUE', 0, '2026-12-17 17:54:39'),
(32, 5, 11, 'You were assigned to ticket #11: #11 · WIFI ISSUE', 0, '2026-12-17 17:54:39');

-- --------------------------------------------------------

--
-- Table structure for table `problem_category`
--

CREATE TABLE `problem_category` (
  `problem_category_id` int(11) NOT NULL,
  `category_name` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `problem_category`
--

INSERT INTO `problem_category` (`problem_category_id`, `category_name`) VALUES
(6, 'Account & Access'),
(4, 'Account and Access'),
(7, 'Classroom & AV'),
(8, 'Facilities & Power'),
(1, 'Hardware'),
(3, 'Network'),
(9, 'Network & Internet'),
(5, 'Other'),
(10, 'Printing & Peripherals'),
(2, 'Software');

-- --------------------------------------------------------

--
-- Table structure for table `problem_status`
--

CREATE TABLE `problem_status` (
  `problem_status_id` int(11) NOT NULL,
  `status_name` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `problem_status`
--

INSERT INTO `problem_status` (`problem_status_id`, `status_name`) VALUES
(2, 'In Progress'),
(1, 'Open'),
(3, 'Resolved');

-- --------------------------------------------------------

--
-- Table structure for table `problem_type`
--

CREATE TABLE `problem_type` (
  `problem_type_id` int(11) NOT NULL,
  `problem_category_id` int(11) NOT NULL,
  `problem_name` varchar(255) NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `problem_type`
--

INSERT INTO `problem_type` (`problem_type_id`, `problem_category_id`, `problem_name`, `is_active`) VALUES
(1, 3, 'No Internet Connection', 1),
(2, 1, 'Computer Will Not Turn On', 1),
(3, 2, 'Software Installation / Update', 1),
(4, 4, 'Cannot Sign In / Password Reset', 1),
(5, 5, 'Other', 1),
(6, 6, 'Password reset', 1),
(7, 6, 'Account locked', 1),
(8, 6, 'Email login issue', 1),
(9, 6, 'Multi-factor authentication issue', 1),
(10, 6, 'Permission or access request', 1),
(13, 7, 'Projector not working', 1),
(14, 7, 'No display output', 1),
(15, 7, 'Smart TV issue', 1),
(16, 7, 'Speaker or microphone issue', 1),
(17, 7, 'HDMI or display cable issue', 1),
(20, 8, 'Power outlet not working', 1),
(21, 8, 'Power interruption', 1),
(22, 8, 'UPS or extension issue', 1),
(23, 8, 'Computer laboratory equipment issue', 1),
(27, 1, 'Desktop computer not working', 1),
(28, 1, 'Laptop not working', 1),
(29, 1, 'Monitor issue', 1),
(30, 1, 'Keyboard or mouse issue', 1),
(31, 1, 'Webcam issue', 1),
(37, 7, 'Smart TV will not turn on', 1),
(38, 7, 'Smart TV cannot connect to laptop', 1),
(43, 9, 'Cannot connect to Wi-Fi', 1),
(44, 9, 'Slow internet connection', 1),
(45, 9, 'LAN connection issue', 1),
(46, 9, 'Website or online service unavailable', 1),
(50, 10, 'Printer not printing', 1),
(51, 10, 'Printer offline', 1),
(52, 10, 'Scanner issue', 1),
(53, 10, 'Paper jam or low ink', 1),
(54, 10, 'USB device not detected', 1),
(57, 2, 'Software installation request', 1),
(58, 2, 'Application will not open', 1),
(59, 2, 'Application error or crash', 1),
(60, 2, 'Operating system issue', 1),
(61, 2, 'Software license issue', 1);

-- --------------------------------------------------------

--
-- Table structure for table `role`
--

CREATE TABLE `role` (
  `role_id` int(11) NOT NULL,
  `role_name` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `role`
--

INSERT INTO `role` (`role_id`, `role_name`) VALUES
(3, 'Administrator'),
(1, 'Requester'),
(2, 'Technician');

-- --------------------------------------------------------

--
-- Table structure for table `room`
--

CREATE TABLE `room` (
  `room_id` int(11) NOT NULL,
  `room_name` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `room`
--

INSERT INTO `room` (`room_id`, `room_name`) VALUES
(109, 'Blue AVR'),
(117, 'Blue Court'),
(107, 'Botanic Garden'),
(45, 'BUS101'),
(46, 'BUS102'),
(47, 'BUS103'),
(48, 'BUS104'),
(49, 'BUS105'),
(50, 'BUS106'),
(51, 'BUS107'),
(52, 'BUS108'),
(53, 'BUS201'),
(54, 'BUS202'),
(55, 'BUS203'),
(56, 'BUS204'),
(57, 'BUS205'),
(58, 'BUS206'),
(59, 'BUS207'),
(60, 'BUS208'),
(61, 'BUS301'),
(62, 'BUS302'),
(63, 'BUS303'),
(64, 'BUS304'),
(65, 'BUS305'),
(66, 'BUS306'),
(67, 'BUS307'),
(68, 'BUS308'),
(69, 'BUS401'),
(70, 'BUS402'),
(71, 'BUS403'),
(72, 'BUS404'),
(73, 'BUS405'),
(74, 'BUS406'),
(75, 'BUS407'),
(76, 'BUS408'),
(89, 'CA101'),
(90, 'CA102'),
(91, 'CA103'),
(92, 'CA104'),
(93, 'CA105'),
(94, 'CA106'),
(95, 'CA201'),
(96, 'CA202'),
(97, 'CA203'),
(98, 'CA204'),
(99, 'CA205'),
(100, 'CA206'),
(101, 'CA301'),
(102, 'CA302'),
(103, 'CA303'),
(104, 'CA304'),
(105, 'CA305'),
(106, 'CA306'),
(114, 'CISCO Lab'),
(113, 'CS Lab'),
(127, 'Executive House'),
(118, 'FA AVR 1'),
(119, 'FA AVR 2'),
(77, 'FA101'),
(78, 'FA102'),
(79, 'FA103'),
(80, 'FA104'),
(81, 'FA201'),
(82, 'FA202'),
(83, 'FA203'),
(84, 'FA204'),
(85, 'FA301'),
(86, 'FA302'),
(87, 'FA303'),
(88, 'FA304'),
(1, 'FH101'),
(2, 'FH102'),
(3, 'FH103'),
(4, 'FH104'),
(5, 'FH105'),
(6, 'FH106'),
(7, 'FH201'),
(8, 'FH202'),
(9, 'FH203'),
(10, 'FH204'),
(11, 'FH205'),
(12, 'FH206'),
(13, 'FH301'),
(14, 'FH302'),
(15, 'FH303'),
(16, 'FH304'),
(17, 'FH305'),
(18, 'FH306'),
(19, 'FH401'),
(20, 'FH402'),
(21, 'FH403'),
(22, 'FH404'),
(23, 'FH405'),
(24, 'FH406'),
(108, 'Gray AVR'),
(115, 'Green Court'),
(112, 'Linux Lab'),
(111, 'Maroon AVR'),
(126, 'Office of Student Life'),
(124, 'PAWS Conference Room'),
(120, 'PAWS Workspace 1'),
(121, 'PAWS Workspace 2'),
(122, 'PAWS Workspace 3'),
(123, 'PAWS Workspace 4'),
(125, 'Sofia Soller Sinco Hall'),
(25, 'VH101'),
(26, 'VH102'),
(27, 'VH103'),
(28, 'VH104'),
(29, 'VH105'),
(30, 'VH201'),
(31, 'VH202'),
(32, 'VH203'),
(33, 'VH204'),
(34, 'VH205'),
(35, 'VH301'),
(36, 'VH302'),
(37, 'VH303'),
(38, 'VH304'),
(39, 'VH305'),
(40, 'VH401'),
(41, 'VH402'),
(42, 'VH403'),
(43, 'VH404'),
(44, 'VH405'),
(110, 'Yellow AVR'),
(116, 'Yellow Court');

-- --------------------------------------------------------

--
-- Table structure for table `ticket`
--

CREATE TABLE `ticket` (
  `ticket_id` int(11) NOT NULL,
  `requester_account_id` int(11) NOT NULL,
  `location_id` int(11) NOT NULL,
  `ticket_status_id` int(11) NOT NULL,
  `ticket_priority_id` int(11) NOT NULL,
  `title` varchar(150) NOT NULL,
  `description` text DEFAULT NULL,
  `date_created` datetime NOT NULL DEFAULT current_timestamp(),
  `updated_at` datetime NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `ticket`
--

INSERT INTO `ticket` (`ticket_id`, `requester_account_id`, `location_id`, `ticket_status_id`, `ticket_priority_id`, `title`, `description`, `date_created`, `updated_at`) VALUES
(4, 4, 62, 3, 2, 'TV not working', 'Dili mogana ang TV bro', '2026-12-09 07:06:43', '2026-12-09 23:03:28'),
(5, 4, 68, 3, 2, 'Problem in PAWS Conference', 'Naay problema sa PAWS Conference boss', '2026-12-09 19:42:58', '2026-12-17 17:35:16'),
(6, 4, 63, 3, 3, 'Naay problema diri sa CISCO', '', '2026-12-09 21:51:49', '2026-12-17 12:35:27'),
(7, 4, 63, 3, 3, 'Naay problema sa CS Lab', '', '2026-12-09 23:46:38', '2026-12-17 12:28:21'),
(8, 1, 68, 3, 2, 'Ali sa diri sa PAWS', '', '2026-12-09 23:55:39', '2026-12-10 00:03:18'),
(9, 9, 68, 3, 4, 'Problem in CISCO', '', '2026-12-10 18:09:28', '2026-12-10 18:10:39'),
(10, 10, 67, 3, 3, 'There is a problem in PAWS', '', '2026-12-17 12:14:44', '2026-12-17 12:35:13'),
(11, 11, 57, 2, 4, 'WIFI ISSUE', 'WIFI IS VERY SLOW DURING IMPORTANT IN CLASS', '2026-12-17 17:51:51', '2026-12-17 17:55:10');

-- --------------------------------------------------------

--
-- Table structure for table `ticket_assignment`
--

CREATE TABLE `ticket_assignment` (
  `ticket_assignment_id` int(11) NOT NULL,
  `ticket_problem_id` int(11) NOT NULL,
  `technician_account_id` int(11) NOT NULL,
  `assigned_by_account_id` int(11) NOT NULL,
  `assigned_at` datetime NOT NULL DEFAULT current_timestamp(),
  `unassigned_at` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `ticket_assignment`
--

INSERT INTO `ticket_assignment` (`ticket_assignment_id`, `ticket_problem_id`, `technician_account_id`, `assigned_by_account_id`, `assigned_at`, `unassigned_at`) VALUES
(1, 1, 2, 3, '2026-12-09 14:18:28', NULL),
(2, 2, 5, 3, '2026-12-09 21:38:21', NULL),
(3, 4, 2, 3, '2026-12-09 23:48:12', NULL),
(4, 5, 2, 3, '2026-12-09 23:48:12', '2026-12-10 00:17:13'),
(5, 6, 5, 3, '2026-12-09 23:56:32', NULL),
(6, 7, 2, 3, '2026-12-09 23:56:33', NULL),
(7, 5, 2, 3, '2026-12-10 00:17:13', '2026-12-10 00:17:46'),
(8, 5, 2, 3, '2026-12-10 00:17:46', '2026-12-10 00:17:55'),
(9, 5, 5, 3, '2026-12-10 00:17:55', '2026-12-10 00:18:01'),
(10, 5, 2, 3, '2026-12-10 00:18:01', NULL),
(11, 8, 2, 3, '2026-12-10 18:10:03', NULL),
(12, 3, 7, 3, '2026-12-17 12:17:00', NULL),
(13, 9, 2, 3, '2026-12-17 12:18:00', NULL),
(14, 10, 7, 3, '2026-12-17 12:18:00', NULL),
(15, 11, 5, 3, '2026-12-17 17:54:39', NULL),
(16, 12, 5, 3, '2026-12-17 17:54:39', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `ticket_history`
--

CREATE TABLE `ticket_history` (
  `ticket_history_id` int(11) NOT NULL,
  `ticket_id` int(11) NOT NULL,
  `changed_by_account_id` int(11) NOT NULL,
  `old_ticket_status_id` int(11) DEFAULT NULL,
  `new_ticket_status_id` int(11) NOT NULL,
  `resolution_note` text DEFAULT NULL,
  `changed_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `ticket_history`
--

INSERT INTO `ticket_history` (`ticket_history_id`, `ticket_id`, `changed_by_account_id`, `old_ticket_status_id`, `new_ticket_status_id`, `resolution_note`, `changed_at`) VALUES
(1, 4, 3, 1, 2, 'Technician assignment saved.', '2026-12-09 14:18:28'),
(2, 4, 2, 2, 3, 'Technician updated assigned problems.', '2026-12-09 14:34:36'),
(3, 4, 4, 3, 2, 'Requester reopened the ticket: wala man lagi nigana bro', '2026-12-09 17:19:12'),
(4, 5, 3, 1, 2, 'Technician assignment saved.', '2026-12-09 21:38:21'),
(5, 4, 2, 2, 3, 'Ok na bro', '2026-12-09 23:03:28'),
(6, 7, 3, 1, 2, 'Technician assignment saved.', '2026-12-09 23:48:12'),
(7, 8, 3, 1, 2, 'Technician assignment saved.', '2026-12-09 23:56:33'),
(8, 8, 5, 2, 3, 'ok na bro', '2026-12-10 00:03:18'),
(9, 9, 3, 1, 2, 'Technician assignment saved.', '2026-12-10 18:10:03'),
(10, 9, 2, 2, 3, 'Ok na bai', '2026-12-10 18:10:39'),
(11, 6, 3, 1, 2, 'Technician assignment saved.', '2026-12-17 12:17:00'),
(12, 10, 3, 1, 2, 'Technician assignment saved.', '2026-12-17 12:18:00'),
(13, 7, 2, 2, 3, 'Ok na boss', '2026-12-17 12:28:21'),
(14, 10, 7, 2, 3, 'OK na bro', '2026-12-17 12:35:13'),
(15, 6, 7, 2, 3, 'OK na bro', '2026-12-17 12:35:27'),
(16, 5, 5, 2, 3, 'ok na', '2026-12-17 17:35:16'),
(17, 11, 3, 1, 2, 'Technician assignment saved.', '2026-12-17 17:54:39');

-- --------------------------------------------------------

--
-- Table structure for table `ticket_priority`
--

CREATE TABLE `ticket_priority` (
  `ticket_priority_id` int(11) NOT NULL,
  `priority_name` varchar(50) NOT NULL,
  `priority_rank` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `ticket_priority`
--

INSERT INTO `ticket_priority` (`ticket_priority_id`, `priority_name`, `priority_rank`) VALUES
(1, 'Low', 1),
(2, 'Medium', 2),
(3, 'High', 3),
(4, 'Urgent', 4);

-- --------------------------------------------------------

--
-- Table structure for table `ticket_problem`
--

CREATE TABLE `ticket_problem` (
  `ticket_problem_id` int(11) NOT NULL,
  `ticket_id` int(11) NOT NULL,
  `problem_type_id` int(11) NOT NULL,
  `problem_status_id` int(11) NOT NULL,
  `problem_description` text DEFAULT NULL,
  `resolved_at` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `ticket_problem`
--

INSERT INTO `ticket_problem` (`ticket_problem_id`, `ticket_id`, `problem_type_id`, `problem_status_id`, `problem_description`, `resolved_at`) VALUES
(1, 4, 2, 3, '', '2026-12-09 23:03:28'),
(2, 5, 2, 3, '', '2026-12-17 17:35:16'),
(3, 6, 1, 3, 'walay internet diri', '2026-12-17 12:35:27'),
(4, 7, 4, 3, 'Dili ko ka sign in sa FUEL', '2026-12-09 23:49:41'),
(5, 7, 3, 3, 'Diko ka install ug SEB', '2026-12-17 12:28:21'),
(6, 8, 2, 3, 'Dili mogana ang TV', '2026-12-10 00:03:18'),
(7, 8, 1, 3, 'Walay internet', '2026-12-10 00:01:13'),
(8, 9, 45, 3, '', '2026-12-10 18:10:39'),
(9, 10, 17, 3, 'Di man mo connect', '2026-12-17 12:27:08'),
(10, 10, 43, 3, 'Akong laptop pud dili mo connect', '2026-12-17 12:35:13'),
(11, 11, 44, 3, 'I CANNOT ACCESS MY FUEL ACCOUNT TO SUBMIT MY PROJECTS.', '2026-12-17 17:55:10'),
(12, 11, 15, 2, 'I CANNOT CONNECT MY LAPTOP TO THE TV FOR REPORTING.', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `ticket_status`
--

CREATE TABLE `ticket_status` (
  `ticket_status_id` int(11) NOT NULL,
  `status_name` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `ticket_status`
--

INSERT INTO `ticket_status` (`ticket_status_id`, `status_name`) VALUES
(4, 'Closed'),
(2, 'In Progress'),
(1, 'Open'),
(3, 'Resolved');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `account`
--
ALTER TABLE `account`
  ADD PRIMARY KEY (`account_id`),
  ADD UNIQUE KEY `email` (`email`),
  ADD KEY `fk_account_role` (`role_id`),
  ADD KEY `fk_account_department` (`department_id`);

--
-- Indexes for table `building`
--
ALTER TABLE `building`
  ADD PRIMARY KEY (`building_id`),
  ADD UNIQUE KEY `building_name` (`building_name`),
  ADD KEY `fk_building_campus` (`campus_id`);

--
-- Indexes for table `campus`
--
ALTER TABLE `campus`
  ADD PRIMARY KEY (`campus_id`),
  ADD UNIQUE KEY `campus_name` (`campus_name`);

--
-- Indexes for table `department`
--
ALTER TABLE `department`
  ADD PRIMARY KEY (`department_id`),
  ADD UNIQUE KEY `department_name` (`department_name`);

--
-- Indexes for table `floor`
--
ALTER TABLE `floor`
  ADD PRIMARY KEY (`floor_id`),
  ADD UNIQUE KEY `floor_name` (`floor_name`);

--
-- Indexes for table `location`
--
ALTER TABLE `location`
  ADD PRIMARY KEY (`location_id`),
  ADD UNIQUE KEY `uq_location_building_floor_room` (`building_id`,`floor_id`,`room_id`),
  ADD KEY `fk_location_floor` (`floor_id`),
  ADD KEY `fk_location_room` (`room_id`);

--
-- Indexes for table `notification`
--
ALTER TABLE `notification`
  ADD PRIMARY KEY (`notification_id`),
  ADD KEY `fk_notification_account` (`account_id`),
  ADD KEY `fk_notification_ticket` (`ticket_id`);

--
-- Indexes for table `problem_category`
--
ALTER TABLE `problem_category`
  ADD PRIMARY KEY (`problem_category_id`),
  ADD UNIQUE KEY `category_name` (`category_name`);

--
-- Indexes for table `problem_status`
--
ALTER TABLE `problem_status`
  ADD PRIMARY KEY (`problem_status_id`),
  ADD UNIQUE KEY `status_name` (`status_name`);

--
-- Indexes for table `problem_type`
--
ALTER TABLE `problem_type`
  ADD PRIMARY KEY (`problem_type_id`),
  ADD UNIQUE KEY `problem_name` (`problem_name`),
  ADD KEY `fk_problem_type_category` (`problem_category_id`);

--
-- Indexes for table `role`
--
ALTER TABLE `role`
  ADD PRIMARY KEY (`role_id`),
  ADD UNIQUE KEY `role_name` (`role_name`);

--
-- Indexes for table `room`
--
ALTER TABLE `room`
  ADD PRIMARY KEY (`room_id`),
  ADD UNIQUE KEY `room_name` (`room_name`);

--
-- Indexes for table `ticket`
--
ALTER TABLE `ticket`
  ADD PRIMARY KEY (`ticket_id`),
  ADD KEY `fk_ticket_requester` (`requester_account_id`),
  ADD KEY `fk_ticket_location` (`location_id`),
  ADD KEY `fk_ticket_status` (`ticket_status_id`),
  ADD KEY `fk_ticket_priority` (`ticket_priority_id`);

--
-- Indexes for table `ticket_assignment`
--
ALTER TABLE `ticket_assignment`
  ADD PRIMARY KEY (`ticket_assignment_id`),
  ADD KEY `fk_assignment_problem` (`ticket_problem_id`),
  ADD KEY `fk_assignment_technician` (`technician_account_id`),
  ADD KEY `fk_assignment_assigned_by` (`assigned_by_account_id`);

--
-- Indexes for table `ticket_history`
--
ALTER TABLE `ticket_history`
  ADD PRIMARY KEY (`ticket_history_id`),
  ADD KEY `fk_history_ticket` (`ticket_id`),
  ADD KEY `fk_history_account` (`changed_by_account_id`),
  ADD KEY `fk_history_old_status` (`old_ticket_status_id`),
  ADD KEY `fk_history_new_status` (`new_ticket_status_id`);

--
-- Indexes for table `ticket_priority`
--
ALTER TABLE `ticket_priority`
  ADD PRIMARY KEY (`ticket_priority_id`),
  ADD UNIQUE KEY `priority_name` (`priority_name`);

--
-- Indexes for table `ticket_problem`
--
ALTER TABLE `ticket_problem`
  ADD PRIMARY KEY (`ticket_problem_id`),
  ADD KEY `fk_ticket_problem_ticket` (`ticket_id`),
  ADD KEY `fk_ticket_problem_type` (`problem_type_id`),
  ADD KEY `fk_ticket_problem_status` (`problem_status_id`);

--
-- Indexes for table `ticket_status`
--
ALTER TABLE `ticket_status`
  ADD PRIMARY KEY (`ticket_status_id`),
  ADD UNIQUE KEY `status_name` (`status_name`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `account`
--
ALTER TABLE `account`
  MODIFY `account_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=12;

--
-- AUTO_INCREMENT for table `building`
--
ALTER TABLE `building`
  MODIFY `building_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=23;

--
-- AUTO_INCREMENT for table `campus`
--
ALTER TABLE `campus`
  MODIFY `campus_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `department`
--
ALTER TABLE `department`
  MODIFY `department_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=16;

--
-- AUTO_INCREMENT for table `floor`
--
ALTER TABLE `floor`
  MODIFY `floor_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `location`
--
ALTER TABLE `location`
  MODIFY `location_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=128;

--
-- AUTO_INCREMENT for table `notification`
--
ALTER TABLE `notification`
  MODIFY `notification_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=33;

--
-- AUTO_INCREMENT for table `problem_category`
--
ALTER TABLE `problem_category`
  MODIFY `problem_category_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT for table `problem_status`
--
ALTER TABLE `problem_status`
  MODIFY `problem_status_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `problem_type`
--
ALTER TABLE `problem_type`
  MODIFY `problem_type_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=65;

--
-- AUTO_INCREMENT for table `role`
--
ALTER TABLE `role`
  MODIFY `role_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `room`
--
ALTER TABLE `room`
  MODIFY `room_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=128;

--
-- AUTO_INCREMENT for table `ticket`
--
ALTER TABLE `ticket`
  MODIFY `ticket_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=12;

--
-- AUTO_INCREMENT for table `ticket_assignment`
--
ALTER TABLE `ticket_assignment`
  MODIFY `ticket_assignment_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=17;

--
-- AUTO_INCREMENT for table `ticket_history`
--
ALTER TABLE `ticket_history`
  MODIFY `ticket_history_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=18;

--
-- AUTO_INCREMENT for table `ticket_priority`
--
ALTER TABLE `ticket_priority`
  MODIFY `ticket_priority_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `ticket_problem`
--
ALTER TABLE `ticket_problem`
  MODIFY `ticket_problem_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT for table `ticket_status`
--
ALTER TABLE `ticket_status`
  MODIFY `ticket_status_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `account`
--
ALTER TABLE `account`
  ADD CONSTRAINT `fk_account_department` FOREIGN KEY (`department_id`) REFERENCES `department` (`department_id`),
  ADD CONSTRAINT `fk_account_role` FOREIGN KEY (`role_id`) REFERENCES `role` (`role_id`);

--
-- Constraints for table `building`
--
ALTER TABLE `building`
  ADD CONSTRAINT `fk_building_campus` FOREIGN KEY (`campus_id`) REFERENCES `campus` (`campus_id`);

--
-- Constraints for table `location`
--
ALTER TABLE `location`
  ADD CONSTRAINT `fk_location_building` FOREIGN KEY (`building_id`) REFERENCES `building` (`building_id`),
  ADD CONSTRAINT `fk_location_floor` FOREIGN KEY (`floor_id`) REFERENCES `floor` (`floor_id`),
  ADD CONSTRAINT `fk_location_room` FOREIGN KEY (`room_id`) REFERENCES `room` (`room_id`);

--
-- Constraints for table `notification`
--
ALTER TABLE `notification`
  ADD CONSTRAINT `fk_notification_account` FOREIGN KEY (`account_id`) REFERENCES `account` (`account_id`),
  ADD CONSTRAINT `fk_notification_ticket` FOREIGN KEY (`ticket_id`) REFERENCES `ticket` (`ticket_id`);

--
-- Constraints for table `problem_type`
--
ALTER TABLE `problem_type`
  ADD CONSTRAINT `fk_problem_type_category` FOREIGN KEY (`problem_category_id`) REFERENCES `problem_category` (`problem_category_id`);

--
-- Constraints for table `ticket`
--
ALTER TABLE `ticket`
  ADD CONSTRAINT `fk_ticket_location` FOREIGN KEY (`location_id`) REFERENCES `location` (`location_id`),
  ADD CONSTRAINT `fk_ticket_priority` FOREIGN KEY (`ticket_priority_id`) REFERENCES `ticket_priority` (`ticket_priority_id`),
  ADD CONSTRAINT `fk_ticket_requester` FOREIGN KEY (`requester_account_id`) REFERENCES `account` (`account_id`),
  ADD CONSTRAINT `fk_ticket_status` FOREIGN KEY (`ticket_status_id`) REFERENCES `ticket_status` (`ticket_status_id`);

--
-- Constraints for table `ticket_assignment`
--
ALTER TABLE `ticket_assignment`
  ADD CONSTRAINT `fk_assignment_assigned_by` FOREIGN KEY (`assigned_by_account_id`) REFERENCES `account` (`account_id`),
  ADD CONSTRAINT `fk_assignment_problem` FOREIGN KEY (`ticket_problem_id`) REFERENCES `ticket_problem` (`ticket_problem_id`),
  ADD CONSTRAINT `fk_assignment_technician` FOREIGN KEY (`technician_account_id`) REFERENCES `account` (`account_id`);

--
-- Constraints for table `ticket_history`
--
ALTER TABLE `ticket_history`
  ADD CONSTRAINT `fk_history_account` FOREIGN KEY (`changed_by_account_id`) REFERENCES `account` (`account_id`),
  ADD CONSTRAINT `fk_history_new_status` FOREIGN KEY (`new_ticket_status_id`) REFERENCES `ticket_status` (`ticket_status_id`),
  ADD CONSTRAINT `fk_history_old_status` FOREIGN KEY (`old_ticket_status_id`) REFERENCES `ticket_status` (`ticket_status_id`),
  ADD CONSTRAINT `fk_history_ticket` FOREIGN KEY (`ticket_id`) REFERENCES `ticket` (`ticket_id`);

--
-- Constraints for table `ticket_problem`
--
ALTER TABLE `ticket_problem`
  ADD CONSTRAINT `fk_ticket_problem_status` FOREIGN KEY (`problem_status_id`) REFERENCES `problem_status` (`problem_status_id`),
  ADD CONSTRAINT `fk_ticket_problem_ticket` FOREIGN KEY (`ticket_id`) REFERENCES `ticket` (`ticket_id`),
  ADD CONSTRAINT `fk_ticket_problem_type` FOREIGN KEY (`problem_type_id`) REFERENCES `problem_type` (`problem_type_id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
