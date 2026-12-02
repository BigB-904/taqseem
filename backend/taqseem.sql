CREATE DATABASE IF NOT EXISTS `taqseem` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `taqseem`;

CREATE TABLE `users` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL,
  `email` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` varchar(20) NOT NULL,
  `fcm_token` varchar(255) NOT NULL DEFAULT '',
  `reset_key` varchar(64) NOT NULL DEFAULT '',
  `reset_until` bigint(20) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `drives` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `code` varchar(6) NOT NULL,
  `name` varchar(100) NOT NULL,
  `area` varchar(100) NOT NULL,
  `starts` date NOT NULL,
  `ends` date NOT NULL,
  `organisation` varchar(100) NOT NULL DEFAULT '',
  `notes` varchar(255) NOT NULL DEFAULT '',
  `coordinator_id` int(11) NOT NULL,
  `created_at` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `items` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `drive_id` int(11) NOT NULL,
  `name` varchar(50) NOT NULL,
  `per_family` int(11) NOT NULL DEFAULT 1,
  `stock` int(11) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `members` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `drive_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `token_start` int(11) NOT NULL,
  `token_end` int(11) NOT NULL,
  `pending` int(11) NOT NULL DEFAULT 0,
  `last_sync` bigint(20) NOT NULL DEFAULT 0,
  `joined_at` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `drive_user` (`drive_id`,`user_id`),
  UNIQUE KEY `drive_token` (`drive_id`,`token_start`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `families` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `uid` varchar(40) NOT NULL,
  `drive_id` int(11) NOT NULL,
  `token` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `cnic` varchar(15) NOT NULL,
  `phone` varchar(20) NOT NULL DEFAULT '',
  `area` varchar(100) NOT NULL,
  `members` int(11) NOT NULL,
  `needs` varchar(100) NOT NULL DEFAULT '',
  `urgency` varchar(10) NOT NULL,
  `photo` varchar(255) NOT NULL DEFAULT '',
  `added_by` int(11) NOT NULL,
  `created_at` bigint(20) NOT NULL,
  `merged_into` varchar(40) NOT NULL DEFAULT '',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uid` (`uid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `handovers` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `uid` varchar(40) NOT NULL,
  `drive_id` int(11) NOT NULL,
  `family_uid` varchar(40) NOT NULL,
  `photo` varchar(255) NOT NULL DEFAULT '',
  `given_by` int(11) NOT NULL,
  `created_at` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uid` (`uid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `handover_items` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `handover_uid` varchar(40) NOT NULL,
  `item_id` int(11) NOT NULL,
  `qty` int(11) NOT NULL,
  `reason` varchar(255) NOT NULL DEFAULT '',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `duplicates` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `drive_id` int(11) NOT NULL,
  `family_a` varchar(40) NOT NULL,
  `family_b` varchar(40) NOT NULL,
  `status` varchar(10) NOT NULL DEFAULT 'pending',
  `created_at` bigint(20) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `notifications` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `drive_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `from_id` int(11) NOT NULL DEFAULT 0,
  `type` varchar(20) NOT NULL,
  `ref` varchar(40) NOT NULL DEFAULT '',
  `text` varchar(500) NOT NULL DEFAULT '',
  `created_at` bigint(20) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
