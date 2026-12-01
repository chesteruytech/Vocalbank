-- Complete VocalBank Database Schema & Seed Data
-- Combines entry.sql, Users.sql, and the setlist table from models.py

CREATE DATABASE IF NOT EXISTS `vocalbank`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;
USE `vocalbank`;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS `setlist`;
DROP TABLE IF EXISTS `song`;
DROP TABLE IF EXISTS `concert`;
DROP TABLE IF EXISTS `vocaloid`;
DROP TABLE IF EXISTS `producer`;
DROP TABLE IF EXISTS `app_user`;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. Application Users (from Users.sql)
CREATE TABLE `app_user` (
  `userid` VARCHAR(4) NOT NULL,
  `username` VARCHAR(50) NOT NULL UNIQUE,
  `password` VARCHAR(50) NOT NULL,
  PRIMARY KEY (`userid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `app_user` (`userid`, `username`, `password`) VALUES
('0001', 'Lazerboi', 'Lz94kP'),
('0002', 'Cagutech', 'Cg72mX'),
('0003', 'Alexboi', 'Ax38vQ'),
('0004', 'TJPogi', 'Tj51wR');

-- 2. Producers (from entry.sql)
CREATE TABLE `producer` (
  `producerid` INT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL,
  `alias` VARCHAR(100) DEFAULT NULL,
  `country` VARCHAR(50) NOT NULL,
  `debutyear` YEAR NOT NULL,
  `isactive` TINYINT(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`producerid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `producer` (`producerid`, `name`, `alias`, `country`, `debutyear`, `isactive`) VALUES
(1,'wowaka','Genjitsutouhi-P','Japan',2009,0),
(2,'DECO*27',NULL,'Japan',2008,1),
(3,'ryo','supercell','Japan',2007,1),
(4,'Hachi','Kenshi Yonezu','Japan',2009,1),
(5,'Kurousa-P','WhiteFlame','Japan',2008,0),
(6,'kz','livetune','Japan',2007,1),
(7,'PinocchioP',NULL,'Japan',2009,1),
(8,'Kikuo',NULL,'Japan',2010,1),
(9,'Mitchie M',NULL,'Japan',2011,1),
(10,'cosMo@Bousou-P','cosMo','Japan',2007,1);

-- 3. Vocaloids (from entry.sql)
CREATE TABLE `vocaloid` (
  `vocaloid` INT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(20) NOT NULL,
  `company` VARCHAR(50) DEFAULT NULL,
  `language` VARCHAR(75) NOT NULL,
  `releasedate` DATE NOT NULL,
  `gender` ENUM('Chimera','Female','Male') NOT NULL,
  PRIMARY KEY (`vocaloid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `vocaloid` (`vocaloid`, `name`, `company`, `language`, `releasedate`, `gender`) VALUES
(1,'MEIKO','Crypton Future Media, Inc.','Japanese, English','2004-11-05','Female'),
(2,'KAITO','Crypton Future Media, Inc.','Japanese, English','2006-02-17','Male'),
(3,'Hatsune Miku','Crypton Future Media, Inc.','Japanese, English, Chinese','2007-08-31','Female'),
(4,'Kagamine Rin','Crypton Future Media, Inc.','Japanese, English','2007-12-27','Female'),
(5,'Kagamine Len','Crypton Future Media, Inc.','Japanese, English','2007-12-27','Male'),
(6,'Megurine Luka','Crypton Future Media, Inc.','Japanese, English','2009-01-30','Female'),
(7,'GUMI / Megpoid','Internet Co., Ltd.','Japanese, English, Chinese, Cantonese, Spanish, Korean','2009-06-26','Female'),
(8,'Kasane Teto','TWINDRILL','Japanese, English','2008-04-01','Chimera'),
(9,'Adachi Rei','Mechanical Girl, LLC.','Japanese, English, Chinese','2019-10-12','Female'),
(10,'KAFU','KAMITSUBAKI STUDIO','Japanese','2021-07-07','Female'),
(11,'Ui','INCOLORE Inc.','Japanese','2025-05-30','Female'),
(12,'IA','1st Place Co., Ltd.','Japanese, English','2012-01-27','Female'),
(13,'Hanakuma Chifuyu','TOKYO6 ENTERTAINMENT','Japanese','2022-10-20','Female'),
(14,'Akita Neru','Smith Hioka','Japanese','2007-11-01','Female'),
(15,'Yowane Haku','CAFFEIN','Japanese','2007-11-21','Female'),
(16,'Utane Uta / Defoko',NULL,'Japanese','2008-03-06','Female'),
(17,'Zundamon','SSS LLC.','Japanese','2017-05-21','Female'),
(18,'Kaai Yuki','AHS Co., Ltd.','Japanese','2009-12-04','Female');

-- 4. Songs (from entry.sql)
CREATE TABLE `song` (
  `songid` INT NOT NULL AUTO_INCREMENT,
  `vocaloid` INT NOT NULL,
  `producerid` INT NOT NULL,
  `title` VARCHAR(100) NOT NULL,
  `releasedate` DATE NOT NULL,
  `album` VARCHAR(100) DEFAULT NULL,
  `length` TIME NOT NULL,
  `url` VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (`songid`),
  KEY `fk_song_vocaloid` (`vocaloid`),
  KEY `fk_song_producer` (`producerid`),
  CONSTRAINT `fk_song_vocaloid` FOREIGN KEY (`vocaloid`) REFERENCES `vocaloid` (`vocaloid`),
  CONSTRAINT `fk_song_producer` FOREIGN KEY (`producerid`) REFERENCES `producer` (`producerid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `song` (`songid`, `vocaloid`, `producerid`, `title`, `releasedate`, `album`, `length`, `url`) VALUES
(1,3,3,'Melt','2007-12-07','supercell','00:04:16',NULL),
(2,3,3,'World is Mine','2008-05-31','supercell','00:04:15',NULL),
(3,3,5,'Senbonzakura','2011-09-17','Senbonzakura','00:04:06',NULL),
(4,3,1,'Rolling Girl','2010-02-14','Unhappy Refrain','00:03:16',NULL),
(5,3,1,'Unknown Mother-Goose','2017-08-22','HATSUNE MIKU 10th Anniversary Album Re:Start','00:04:45',NULL),
(6,3,6,'Tell Your World','2012-01-18','Tell Your World','00:04:17',NULL),
(7,3,10,'The Disappearance of Hatsune Miku','2008-04-09','初音ミクの消失','00:04:47',NULL),
(8,3,2,'Monitoring','2024-11-22','TRANSFORM','00:02:56',NULL),
(9,7,4,'Donut Hole','2013-10-28','YANKEE','00:03:30',NULL),
(10,3,7,'God-ish','2021-09-17','神っぽいな','00:03:25','https://youtu.be/EHBFKhLUVig');

-- 5. Concerts (from entry.sql)
CREATE TABLE `concert` (
  `concertid` INT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL,
  `date` DATE NOT NULL,
  `description` TEXT,
  `leg` VARCHAR(100) DEFAULT NULL,
  `city` VARCHAR(100) NOT NULL,
  `venue` VARCHAR(150) NOT NULL,
  PRIMARY KEY (`concertid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `concert` (`concertid`, `name`, `date`, `description`, `leg`, `city`, `venue`) VALUES
(1,'Hatsune Miku: Magical Mirai 2024','2024-08-31','Annual Hatsune Miku 3DCG live concert and exhibition celebrating Vocaloid culture and creators.','Tokyo Leg','Chiba','Makuhari Messe International Exhibition Hall'),
(2,'Hatsune Miku: Magical Mirai 2024','2024-10-12','Osaka stop of the Magical Mirai 2024 concert tour featuring Crypton Future Media virtual singers.','Osaka Leg','Osaka','INTEX Osaka'),
(3,'Miku Expo 2024 North America','2024-04-04','10th Anniversary world tour kickoff concert featuring Hatsune Miku, Kagamine Rin & Len, Megurine Luka, MEIKO, and KAITO.','North America Leg','Vancouver','Thunderbird Sports Centre'),
(4,'Miku Expo 2024 North America','2024-05-07','East Coast performance of the Miku Expo 10th Anniversary North American tour.','North America Leg','Newark','Prudential Center'),
(5,'Miku Expo 2024 Europe','2024-10-26','European tour stop celebrating 10 years of Miku Expo across major European arenas.','Europe Leg','London','OVO Arena Wembley'),
(6,'Snow Miku Live! 2024','2024-02-10','Special winter-themed live concert held alongside the Sapporo Snow Festival.','Hokkaido Leg','Sapporo','Zepp Sapporo'),
(7,'Hatsune Miku Symphony 2024','2024-09-23','Full orchestral live performance of iconic Vocaloid songs accompanied by the Tokyo Philharmonic Orchestra.','Yokohama Leg','Yokohama','Pacifico Yokohama National Convention Hall'),
(8,'Project Sekai Colorful Live 3rd - Evolve -','2024-01-27','3DCG live concert featuring Virtual Singers and units from Project Sekai: Colorful Stage! feat. Hatsune Miku.','Tokyo Leg','Chiba','Makuhari Messe'),
(9,'Kagamine Rin/Len Happy 14th Birthday Party Live','2022-12-27','Special anniversary concert dedicated to Kagamine Rin and Kagamine Len.','Special Anniversary Leg','Tokyo','Toyosu PIT'),
(10,'Miku Expo 2025 Asia','2025-11-15','Asian tour leg bringing Hatsune Miku and fellow Vocaloids back to Southeast Asia.','Asia Leg','Manila','SM Mall of Asia Arena');

-- 6. Setlists (from Django models.py / views.py)
CREATE TABLE `setlist` (
  `concertid` INT NOT NULL,
  `songid` INT NOT NULL,
  `set` VARCHAR(1) NOT NULL,
  `track` INT NOT NULL,
  PRIMARY KEY (`concertid`, `songid`),
  CONSTRAINT `fk_setlist_concert` FOREIGN KEY (`concertid`) REFERENCES `concert` (`concertid`),
  CONSTRAINT `fk_setlist_song` FOREIGN KEY (`songid`) REFERENCES `song` (`songid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `setlist` (`concertid`, `songid`, `set`, `track`) VALUES
(1, 2, '1', 1),
(1, 4, '1', 2),
(1, 10, '1', 3),
(1, 1, 'E', 1),
(10, 6, '1', 1),
(10, 3, '1', 2),
(10, 8, '1', 3),
(10, 5, 'E', 1);

-- 7. Stored Procedures for Concerts (from entry.sql)
DROP PROCEDURE IF EXISTS `AddConcert`;
DROP PROCEDURE IF EXISTS `DeleteConcert`;
DROP PROCEDURE IF EXISTS `ListConcertsByDate`;
DROP PROCEDURE IF EXISTS `UpdateConcert`;
DROP PROCEDURE IF EXISTS `ViewConcert`;

DELIMITER ;;
CREATE PROCEDURE `AddConcert`(
    IN p_name VARCHAR(100),
    IN p_date DATE,
    IN p_description TEXT,
    IN p_leg VARCHAR(100),
    IN p_city VARCHAR(100),
    IN p_venue VARCHAR(150)
)
BEGIN
    INSERT INTO `concert` (`name`, `date`, `description`, `leg`, `city`, `venue`)
    VALUES (p_name, p_date, p_description, p_leg, p_city, p_venue);
    SELECT LAST_INSERT_ID() AS `new_concertid`, 'Concert record added successfully.' AS `status`;
END ;;

CREATE PROCEDURE `DeleteConcert`(
    IN p_concertid INT
)
BEGIN
    DELETE FROM `concert`
    WHERE `concertid` = p_concertid;
    SELECT ROW_COUNT() AS `rows_affected`, 'Concert record deleted.' AS `status`;
END ;;

CREATE PROCEDURE `ListConcertsByDate`(
    IN p_year INT,
    IN p_month INT,
    IN p_day INT
)
BEGIN
    SELECT `concertid`, `name`, `date`, `description`, `leg`, `city`, `venue`
    FROM `concert`
    WHERE (p_year IS NULL OR YEAR(`date`) = p_year)
      AND (p_month IS NULL OR MONTH(`date`) = p_month)
      AND (p_day IS NULL OR DAY(`date`) = p_day)
    ORDER BY `date` ASC;
END ;;

CREATE PROCEDURE `UpdateConcert`(
    IN p_concertid INT,
    IN p_name VARCHAR(100),
    IN p_date DATE,
    IN p_description TEXT,
    IN p_leg VARCHAR(100),
    IN p_city VARCHAR(100),
    IN p_venue VARCHAR(150)
)
BEGIN
    UPDATE `concert`
    SET
        `name` = COALESCE(p_name, `name`),
        `date` = COALESCE(p_date, `date`),
        `description` = COALESCE(p_description, `description`),
        `leg` = COALESCE(p_leg, `leg`),
        `city` = COALESCE(p_city, `city`),
        `venue` = COALESCE(p_venue, `venue`)
    WHERE `concertid` = p_concertid;
    SELECT ROW_COUNT() AS `rows_affected`, 'Concert record updated.' AS `status`;
END ;;

CREATE PROCEDURE `ViewConcert`(
    IN p_concertid INT,
    IN p_name VARCHAR(100)
)
BEGIN
    SELECT `concertid`, `name`, `date`, `description`, `leg`, `city`, `venue`
    FROM `concert`
    WHERE (p_concertid IS NOT NULL AND `concertid` = p_concertid)
       OR (p_name IS NOT NULL AND p_name <> '' AND `name` LIKE CONCAT('%', p_name, '%'));
END ;;
DELIMITER ;
