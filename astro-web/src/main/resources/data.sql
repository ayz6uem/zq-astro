-- 梅西耶天体目录初始化数据（部分示例）

-- M31 仙女座大星系
INSERT INTO celestial_object (name, common_name, type, catalog_id, constellation, right_ascension, declination, magnitude, description, created_at, updated_at, deleted)
VALUES ('M31', 'Andromeda Galaxy', 'GALAXY', 'M31', 'Andromeda', 0.712778, 41.268750, 3.4, '仙女座大星系，距离地球约254万光年，是本星系群中最大的星系', NOW(), NOW(), 0);

-- M42 猎户座大星云
INSERT INTO celestial_object (name, common_name, type, catalog_id, constellation, right_ascension, declination, magnitude, description, created_at, updated_at, deleted)
VALUES ('M42', 'Orion Nebula', 'NEBULA', 'M42', 'Orion', 5.533333, -5.383333, 4.0, '猎户座大星云，距离地球约1344光年，是最亮的弥漫星云之一', NOW(), NOW(), 0);

-- M45 昴宿星团
INSERT INTO celestial_object (name, common_name, type, catalog_id, constellation, right_ascension, declination, magnitude, description, created_at, updated_at, deleted)
VALUES ('M45', 'Pleiades', 'CLUSTER', 'M45', 'Taurus', 3.791667, 24.116667, 1.6, '昴宿星团，也叫七姐妹星团，距离地球约444光年', NOW(), NOW(), 0);

-- M57 环状星云
INSERT INTO celestial_object (name, common_name, type, catalog_id, constellation, right_ascension, declination, magnitude, description, created_at, updated_at, deleted)
VALUES ('M57', 'Ring Nebula', 'NEBULA', 'M57', 'Lyra', 18.850000, 33.033333, 8.8, '天琴座环状星云，是一个典型的行星状星云', NOW(), NOW(), 0);

-- M81 波德星系
INSERT INTO celestial_object (name, common_name, type, catalog_id, constellation, right_ascension, declination, magnitude, description, created_at, updated_at, deleted)
VALUES ('M81', 'Bodes Galaxy', 'GALAXY', 'M81', 'Ursa Major', 9.879167, 69.066667, 6.9, '大熊座波德星系，距离地球约1180万光年', NOW(), NOW(), 0);

-- M82 雪茄星系
INSERT INTO celestial_object (name, common_name, type, catalog_id, constellation, right_ascension, declination, magnitude, description, created_at, updated_at, deleted)
VALUES ('M82', 'Cigar Galaxy', 'GALAXY', 'M82', 'Ursa Major', 9.916667, 69.683333, 8.4, '大熊座雪茄星系，是M81的伴星系，以其强烈的恒星形成活动而闻名', NOW(), NOW(), 0);

-- M101 风车星系
INSERT INTO celestial_object (name, common_name, type, catalog_id, constellation, right_ascension, declination, magnitude, description, created_at, updated_at, deleted)
VALUES ('M101', 'Pinwheel Galaxy', 'GALAXY', 'M101', 'Ursa Major', 14.070833, 54.325000, 7.9, '大熊座风车星系，是一个面对面的螺旋星系', NOW(), NOW(), 0);

-- NGC 7000 北美洲星云
INSERT INTO celestial_object (name, common_name, type, catalog_id, constellation, right_ascension, declination, magnitude, description, created_at, updated_at, deleted)
VALUES ('NGC 7000', 'North America Nebula', 'NEBULA', 'NGC 7000', 'Cygnus', 20.941667, 44.233333, 4.0, '北美洲星云，因其形状酷似北美洲而得名', NOW(), NOW(), 0);

-- 天文事件初始化数据
INSERT INTO celestial_event (name, type, start_time, end_time, description, visibility, recommended_equipment, status, created_at, updated_at, deleted)
VALUES 
('双子座流星雨极大期', 'METEOR_SHOWER', '2026-12-14 02:00:00', '2026-12-14 05:00:00', '双子座流星雨是每年最稳定的流星雨之一，ZHR约为120-150', '北半球大部分地区可见', '双筒望远镜、照相机', 'UPCOMING', NOW(), NOW(), 0),
('英仙座流星雨极大期', 'METEOR_SHOWER', '2026-08-12 22:00:00', '2026-08-13 05:00:00', '英仙座流星雨是每年最活跃的流星雨之一，ZHR约为100', '北半球可见', '肉眼观测、相机', 'UPCOMING', NOW(), NOW(), 0),
('狮子座流星雨极大期', 'METEOR_SHOWER', '2026-11-17 05:00:00', '2026-11-18 01:00:00', '狮子座流星雨以周期性的流星暴而闻名', '北半球可见', '肉眼观测、相机', 'UPCOMING', NOW(), NOW(), 0);
