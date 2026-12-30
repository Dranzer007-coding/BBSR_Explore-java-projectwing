-- BBSR-explore development venue seed. Safe to run repeatedly.
-- Requires all Flyway migrations through V4 to have been applied.
-- Names/categories are the idempotency key because V1 has no place slug/unique key.

INSERT IGNORE INTO categories (category_name, description) VALUES
('Cafés and restaurants', 'Cafés, restaurants and dining venues in Bhubaneswar'),
('Street food outlets', 'Street-food lanes and vendor clusters in Bhubaneswar'),
('Parks and gardens', 'Parks, gardens and public green spaces in Bhubaneswar'),
('Temples and heritage sites', 'Temples and heritage sites in Bhubaneswar'),
('Tourist attractions', 'Visitor attractions in and around Bhubaneswar'),
('Study spaces and libraries', 'Libraries, reading rooms and study spaces in Bhubaneswar'),
('Shopping destinations', 'Markets, craft centres and malls in Bhubaneswar'),
('Entertainment and recreational venues', 'Entertainment and recreational venues in Bhubaneswar'),
('Lesser-known local attractions', 'Local nature spots and lesser-known attractions');

-- Unknown opening hours are stored as SQL NULL.

INSERT INTO places (category_id, place_name, description, address, latitude, longitude, min_price, max_price, opening_hours, is_wheelchair_accessible, has_parking, has_restroom)
SELECT c.category_id, 'BOCCA Cafe', 'Independent café and cultural space serving café food and hosting creative events.', '108/B, Janpath Road, Kharabela Nagar, Master Canteen, Bhubaneswar 751001', 20.2711200, 85.8425100, 250.00, 850.00,
       JSON_OBJECT('monday','10:00-22:00','tuesday','10:00-22:00','wednesday','10:00-22:00','thursday','10:00-22:00','friday','10:00-22:00','saturday','10:00-22:00','sunday','10:00-22:00'), FALSE, FALSE, FALSE
FROM categories c WHERE c.category_name = 'Cafés and restaurants'
AND NOT EXISTS (SELECT 1 FROM places p WHERE p.category_id = c.category_id AND p.place_name = 'BOCCA Cafe');

INSERT INTO places (category_id, place_name, description, address, latitude, longitude, min_price, max_price, opening_hours, is_wheelchair_accessible, has_parking, has_restroom)
SELECT c.category_id, 'Dalma Restaurant', 'Restaurant serving Odia cuisine and regional dishes.', 'Jayadev Vihar, Bhubaneswar, Odisha', 20.2964700, 85.8222000, 250.00, 1000.00, NULL, FALSE, FALSE, FALSE
FROM categories c WHERE c.category_name = 'Cafés and restaurants'
AND NOT EXISTS (SELECT 1 FROM places p WHERE p.category_id = c.category_id AND p.place_name = 'Dalma Restaurant');

INSERT INTO places (category_id, place_name, description, address, latitude, longitude, min_price, max_price, opening_hours, is_wheelchair_accessible, has_parking, has_restroom)
SELECT c.category_id, 'KIIT Square Khau Gali', 'Street-food vendor cluster around KIIT Square; individual stalls and operating times vary.', 'KIIT Square, Patia, Bhubaneswar', 20.3543700, 85.8195800, 30.00, 250.00, NULL, FALSE, FALSE, FALSE
FROM categories c WHERE c.category_name = 'Street food outlets'
AND NOT EXISTS (SELECT 1 FROM places p WHERE p.category_id = c.category_id AND p.place_name = 'KIIT Square Khau Gali');

INSERT INTO places (category_id, place_name, description, address, latitude, longitude, min_price, max_price, opening_hours, is_wheelchair_accessible, has_parking, has_restroom)
SELECT c.category_id, 'Shahid Nagar Evening Food Street', 'Evening food-vendor area in Shahid Nagar; stalls are independently operated.', 'Shahid Nagar, Bhubaneswar', 20.2968400, 85.8406500, 30.00, 250.00, NULL, FALSE, FALSE, FALSE
FROM categories c WHERE c.category_name = 'Street food outlets'
AND NOT EXISTS (SELECT 1 FROM places p WHERE p.category_id = c.category_id AND p.place_name = 'Shahid Nagar Evening Food Street');

INSERT INTO places (category_id, place_name, description, address, latitude, longitude, min_price, max_price, opening_hours, is_wheelchair_accessible, has_parking, has_restroom)
SELECT c.category_id, 'Ekamra Kanan Botanical Gardens', 'Botanical garden in Nayapalli with landscaped grounds and plant collections.', 'Nayapalli, Bhubaneswar, Odisha', 20.3039580, 85.8035640, 0.00, 100.00, NULL, FALSE, FALSE, FALSE
FROM categories c WHERE c.category_name = 'Parks and gardens'
AND NOT EXISTS (SELECT 1 FROM places p WHERE p.category_id = c.category_id AND p.place_name = 'Ekamra Kanan Botanical Gardens');

INSERT INTO places (category_id, place_name, description, address, latitude, longitude, min_price, max_price, opening_hours, is_wheelchair_accessible, has_parking, has_restroom)
SELECT c.category_id, 'Indira Gandhi Park', 'Public park and memorial opposite the Odisha Secretariat on Sachivalaya Marg.', 'Sachivalaya Marg, Unit 2, Bhubaneswar', 20.2691360, 85.8327690, 0.00, 0.00, NULL, FALSE, FALSE, FALSE
FROM categories c WHERE c.category_name = 'Parks and gardens'
AND NOT EXISTS (SELECT 1 FROM places p WHERE p.category_id = c.category_id AND p.place_name = 'Indira Gandhi Park');

INSERT INTO places (category_id, place_name, description, address, latitude, longitude, min_price, max_price, opening_hours, is_wheelchair_accessible, has_parking, has_restroom)
SELECT c.category_id, 'Lingaraj Temple', '11th-century Shiva temple and major Kalinga architecture landmark in Old Town.', 'Old Town, Bhubaneswar, Odisha', 20.2383330, 85.8336110, 0.00, 0.00,
       JSON_OBJECT('monday','05:00-12:30,15:30-21:00','tuesday','05:00-12:30,15:30-21:00','wednesday','05:00-12:30,15:30-21:00','thursday','05:00-12:30,15:30-21:00','friday','05:00-12:30,15:30-21:00','saturday','05:00-12:30,15:30-21:00','sunday','05:00-12:30,15:30-21:00'), FALSE, FALSE, FALSE
FROM categories c WHERE c.category_name = 'Temples and heritage sites'
AND NOT EXISTS (SELECT 1 FROM places p WHERE p.category_id = c.category_id AND p.place_name = 'Lingaraj Temple');

INSERT INTO places (category_id, place_name, description, address, latitude, longitude, min_price, max_price, opening_hours, is_wheelchair_accessible, has_parking, has_restroom)
SELECT c.category_id, 'Rajarani Temple', '11th-century sandstone temple and Archaeological Survey of India protected monument.', 'Tankapani Road area, Bhubaneswar, Odisha', 20.2435500, 85.8439110, 0.00, 50.00, NULL, FALSE, FALSE, FALSE
FROM categories c WHERE c.category_name = 'Temples and heritage sites'
AND NOT EXISTS (SELECT 1 FROM places p WHERE p.category_id = c.category_id AND p.place_name = 'Rajarani Temple');

INSERT INTO places (category_id, place_name, description, address, latitude, longitude, min_price, max_price, opening_hours, is_wheelchair_accessible, has_parking, has_restroom)
SELECT c.category_id, 'Udayagiri and Khandagiri Caves', 'Ancient rock-cut cave complexes of archaeological and Jain heritage importance.', 'Khandagiri, Bhubaneswar, Odisha', 20.2628000, 85.7860000, 0.00, 50.00, NULL, FALSE, FALSE, FALSE
FROM categories c WHERE c.category_name = 'Tourist attractions'
AND NOT EXISTS (SELECT 1 FROM places p WHERE p.category_id = c.category_id AND p.place_name = 'Udayagiri and Khandagiri Caves');

INSERT INTO places (category_id, place_name, description, address, latitude, longitude, min_price, max_price, opening_hours, is_wheelchair_accessible, has_parking, has_restroom)
SELECT c.category_id, 'Dhauli Shanti Stupa', 'Peace pagoda on Dhauli Hill overlooking the Daya River plains and Ashokan edicts.', 'Dhauli Hills, Daya River, Bhubaneswar, Odisha', 20.1833330, 85.8333330, 0.00, 0.00, NULL, FALSE, FALSE, FALSE
FROM categories c WHERE c.category_name = 'Tourist attractions'
AND NOT EXISTS (SELECT 1 FROM places p WHERE p.category_id = c.category_id AND p.place_name = 'Dhauli Shanti Stupa');

INSERT INTO places (category_id, place_name, description, address, latitude, longitude, min_price, max_price, opening_hours, is_wheelchair_accessible, has_parking, has_restroom)
SELECT c.category_id, 'Harekrushna Mahatab State Library', 'Odisha state library in Bhubaneswar; check reader registration and access rules before visiting.', 'Unit 4, Sachivalaya Marg, Bhubaneswar, Odisha', 20.2750000, 85.8340000, 0.00, 0.00, NULL, FALSE, FALSE, FALSE
FROM categories c WHERE c.category_name = 'Study spaces and libraries'
AND NOT EXISTS (SELECT 1 FROM places p WHERE p.category_id = c.category_id AND p.place_name = 'Harekrushna Mahatab State Library');

INSERT INTO places (category_id, place_name, description, address, latitude, longitude, min_price, max_price, opening_hours, is_wheelchair_accessible, has_parking, has_restroom)
SELECT c.category_id, 'Odisha State Archives Reading Room', 'Research and archival reading facility at Odisha State Archives; access may require advance permission.', 'Sachivalaya Marg, Unit 4, Bhubaneswar, Odisha', 20.2762030, 85.8340110, 0.00, 0.00, NULL, FALSE, FALSE, FALSE
FROM categories c WHERE c.category_name = 'Study spaces and libraries'
AND NOT EXISTS (SELECT 1 FROM places p WHERE p.category_id = c.category_id AND p.place_name = 'Odisha State Archives Reading Room');

INSERT INTO places (category_id, place_name, description, address, latitude, longitude, min_price, max_price, opening_hours, is_wheelchair_accessible, has_parking, has_restroom)
SELECT c.category_id, 'Ekamra Haat', 'Craft and handloom market featuring Odisha artisan products and food stalls.', 'Madhusudan Marg, Ekamra Vihar, Kharavela Nagar, Bhubaneswar', 20.2703000, 85.8414000, 50.00, 5000.00, NULL, FALSE, FALSE, FALSE
FROM categories c WHERE c.category_name = 'Shopping destinations'
AND NOT EXISTS (SELECT 1 FROM places p WHERE p.category_id = c.category_id AND p.place_name = 'Ekamra Haat');

INSERT INTO places (category_id, place_name, description, address, latitude, longitude, min_price, max_price, opening_hours, is_wheelchair_accessible, has_parking, has_restroom)
SELECT c.category_id, 'Esplanade One Mall', 'Shopping and dining mall in Rasulgarh, Bhubaneswar.', 'Rasulgarh, Bhubaneswar, Odisha', 20.2852000, 85.8458000, 0.00, 10000.00, NULL, FALSE, FALSE, FALSE
FROM categories c WHERE c.category_name = 'Shopping destinations'
AND NOT EXISTS (SELECT 1 FROM places p WHERE p.category_id = c.category_id AND p.place_name = 'Esplanade One Mall');

INSERT INTO places (category_id, place_name, description, address, latitude, longitude, min_price, max_price, opening_hours, is_wheelchair_accessible, has_parking, has_restroom)
SELECT c.category_id, 'Pathani Samanta Planetarium', 'Public planetarium presenting astronomy shows and educational programs.', 'Acharya Vihar, Bhubaneswar, Odisha', 20.2984120, 85.8322120, 0.00, 100.00, NULL, FALSE, FALSE, FALSE
FROM categories c WHERE c.category_name = 'Entertainment and recreational venues'
AND NOT EXISTS (SELECT 1 FROM places p WHERE p.category_id = c.category_id AND p.place_name = 'Pathani Samanta Planetarium');

INSERT INTO places (category_id, place_name, description, address, latitude, longitude, min_price, max_price, opening_hours, is_wheelchair_accessible, has_parking, has_restroom)
SELECT c.category_id, 'Cinepolis Esplanade', 'Multiplex cinema within Esplanade One; showtimes and ticket prices change by date.', 'Esplanade One, Rasulgarh, Bhubaneswar, Odisha', 20.2852000, 85.8458000, 100.00, 1000.00, NULL, FALSE, FALSE, FALSE
FROM categories c WHERE c.category_name = 'Entertainment and recreational venues'
AND NOT EXISTS (SELECT 1 FROM places p WHERE p.category_id = c.category_id AND p.place_name = 'Cinepolis Esplanade');

INSERT INTO places (category_id, place_name, description, address, latitude, longitude, min_price, max_price, opening_hours, is_wheelchair_accessible, has_parking, has_restroom)
SELECT c.category_id, 'Deras Dam', 'Reservoir and scenic outing spot within the Chandaka forest area; access rules may vary.', 'Chandaka Elephant Reserve, near Bhubaneswar, Odisha', 20.3152220, 85.6882820, 0.00, 100.00, NULL, FALSE, FALSE, FALSE
FROM categories c WHERE c.category_name = 'Lesser-known local attractions'
AND NOT EXISTS (SELECT 1 FROM places p WHERE p.category_id = c.category_id AND p.place_name = 'Deras Dam');

INSERT INTO places (category_id, place_name, description, address, latitude, longitude, min_price, max_price, opening_hours, is_wheelchair_accessible, has_parking, has_restroom)
SELECT c.category_id, 'Shikhar Chandi Hill', 'Hill and forest-fringe viewpoint in north Bhubaneswar with a hilltop shrine.', 'Chandrasekharpur/Patia area, Bhubaneswar, Odisha', 20.3780000, 85.8270000, 0.00, 0.00, NULL, FALSE, FALSE, FALSE
FROM categories c WHERE c.category_name = 'Lesser-known local attractions'
AND NOT EXISTS (SELECT 1 FROM places p WHERE p.category_id = c.category_id AND p.place_name = 'Shikhar Chandi Hill');

-- Primary Commons images. Attribution and license links are persisted in caption.
INSERT INTO place_images (place_id, image_url, caption, is_primary)
SELECT p.place_id, 'https://commons.wikimedia.org/wiki/Special:FilePath/Dalma_restaurant,_Bhubaneswar.jpg?width=1200', 'Photo by PreludeDigital, CC BY-SA 3.0: https://creativecommons.org/licenses/by-sa/3.0/', TRUE
FROM places p WHERE p.place_name = 'Dalma Restaurant' AND NOT EXISTS (SELECT 1 FROM place_images i WHERE i.place_id=p.place_id AND i.image_url='https://commons.wikimedia.org/wiki/Special:FilePath/Dalma_restaurant,_Bhubaneswar.jpg?width=1200');

INSERT INTO place_images (place_id, image_url, caption, is_primary)
SELECT p.place_id, 'https://commons.wikimedia.org/wiki/Special:FilePath/Indira_Gandhi_Park.jpg?width=1200', 'Photo by Subhrasingh, CC BY-SA 4.0: https://creativecommons.org/licenses/by-sa/4.0/', TRUE
FROM places p WHERE p.place_name = 'Indira Gandhi Park' AND NOT EXISTS (SELECT 1 FROM place_images i WHERE i.place_id=p.place_id AND i.image_url='https://commons.wikimedia.org/wiki/Special:FilePath/Indira_Gandhi_Park.jpg?width=1200');

INSERT INTO place_images (place_id, image_url, caption, is_primary)
SELECT p.place_id, 'https://commons.wikimedia.org/wiki/Special:FilePath/Lingaraj_Temple,_Bhubaneswar,_Odisha,_India.jpg?width=1200', 'Photo by Kakarrote, CC BY-SA 4.0: https://creativecommons.org/licenses/by-sa/4.0/', TRUE
FROM places p WHERE p.place_name = 'Lingaraj Temple' AND NOT EXISTS (SELECT 1 FROM place_images i WHERE i.place_id=p.place_id AND i.image_url='https://commons.wikimedia.org/wiki/Special:FilePath/Lingaraj_Temple,_Bhubaneswar,_Odisha,_India.jpg?width=1200');

INSERT INTO place_images (place_id, image_url, caption, is_primary)
SELECT p.place_id, 'https://commons.wikimedia.org/wiki/Special:FilePath/Rajarani_Temple,_Bhubaneswar,_Odisha.jpg?width=1200', 'Photo by Reema Jalihal, CC BY-SA 4.0: https://creativecommons.org/licenses/by-sa/4.0/', TRUE
FROM places p WHERE p.place_name = 'Rajarani Temple' AND NOT EXISTS (SELECT 1 FROM place_images i WHERE i.place_id=p.place_id AND i.image_url='https://commons.wikimedia.org/wiki/Special:FilePath/Rajarani_Temple,_Bhubaneswar,_Odisha.jpg?width=1200');

INSERT INTO place_images (place_id, image_url, caption, is_primary)
SELECT p.place_id, 'https://commons.wikimedia.org/wiki/Special:FilePath/Udayagiri_and_the_Khandagiri_hills_Bhubaneswar.jpg?width=1200', 'Photo by V. Khawani, CC BY-SA 3.0: https://creativecommons.org/licenses/by-sa/3.0/', TRUE
FROM places p WHERE p.place_name = 'Udayagiri and Khandagiri Caves' AND NOT EXISTS (SELECT 1 FROM place_images i WHERE i.place_id=p.place_id AND i.image_url='https://commons.wikimedia.org/wiki/Special:FilePath/Udayagiri_and_the_Khandagiri_hills_Bhubaneswar.jpg?width=1200');

INSERT INTO place_images (place_id, image_url, caption, is_primary)
SELECT p.place_id, 'https://commons.wikimedia.org/wiki/Special:FilePath/Dhauli_Shanti_Stupa,_Bhubaneswar._Odisha.jpg?width=1200', 'Photo by SUDEEP PRAMANIK, CC BY-SA 4.0: https://creativecommons.org/licenses/by-sa/4.0/', TRUE
FROM places p WHERE p.place_name = 'Dhauli Shanti Stupa' AND NOT EXISTS (SELECT 1 FROM place_images i WHERE i.place_id=p.place_id AND i.image_url='https://commons.wikimedia.org/wiki/Special:FilePath/Dhauli_Shanti_Stupa,_Bhubaneswar._Odisha.jpg?width=1200');

INSERT INTO place_images (place_id, image_url, caption, is_primary)
SELECT p.place_id, 'https://commons.wikimedia.org/wiki/Special:FilePath/Odisha_State_Library.jpg?width=1200', 'Photo by Subhrasingh, CC BY-SA 4.0: https://creativecommons.org/licenses/by-sa/4.0/', TRUE
FROM places p WHERE p.place_name = 'Harekrushna Mahatab State Library' AND NOT EXISTS (SELECT 1 FROM place_images i WHERE i.place_id=p.place_id AND i.image_url='https://commons.wikimedia.org/wiki/Special:FilePath/Odisha_State_Library.jpg?width=1200');

INSERT INTO place_images (place_id, image_url, caption, is_primary)
SELECT p.place_id, 'https://commons.wikimedia.org/wiki/Special:FilePath/Odisha_State_Archives,_Bhubaneswar.jpg?width=1200', 'Photo by Subhashish Panigrahi, CC BY-SA 4.0: https://creativecommons.org/licenses/by-sa/4.0/', TRUE
FROM places p WHERE p.place_name = 'Odisha State Archives Reading Room' AND NOT EXISTS (SELECT 1 FROM place_images i WHERE i.place_id=p.place_id AND i.image_url='https://commons.wikimedia.org/wiki/Special:FilePath/Odisha_State_Archives,_Bhubaneswar.jpg?width=1200');

INSERT INTO place_images (place_id, image_url, caption, is_primary)
SELECT p.place_id, 'https://commons.wikimedia.org/wiki/Special:FilePath/Ekamra_haat_Bhubaneswar_Odisha2.jpg?width=1200', 'Photo by Subhashish Panigrahi, CC BY 3.0: https://creativecommons.org/licenses/by/3.0/', TRUE
FROM places p WHERE p.place_name = 'Ekamra Haat' AND NOT EXISTS (SELECT 1 FROM place_images i WHERE i.place_id=p.place_id AND i.image_url='https://commons.wikimedia.org/wiki/Special:FilePath/Ekamra_haat_Bhubaneswar_Odisha2.jpg?width=1200');

INSERT INTO place_images (place_id, image_url, caption, is_primary)
SELECT p.place_id, 'https://commons.wikimedia.org/wiki/Special:FilePath/Esplanade_one_mall,_Rasulgarh.jpg?width=1200', 'Photo by Soumendra Kumar Sahoo, CC BY-SA 4.0: https://creativecommons.org/licenses/by-sa/4.0/', TRUE
FROM places p WHERE p.place_name = 'Esplanade One Mall' AND NOT EXISTS (SELECT 1 FROM place_images i WHERE i.place_id=p.place_id AND i.image_url='https://commons.wikimedia.org/wiki/Special:FilePath/Esplanade_one_mall,_Rasulgarh.jpg?width=1200');

INSERT INTO place_images (place_id, image_url, caption, is_primary)
SELECT p.place_id, 'https://commons.wikimedia.org/wiki/Special:FilePath/Pathani_Samanta_Planetarium.JPG?width=1200', 'Photo by Subhashish Panigrahi, CC BY-SA 4.0: https://creativecommons.org/licenses/by-sa/4.0/', TRUE
FROM places p WHERE p.place_name = 'Pathani Samanta Planetarium' AND NOT EXISTS (SELECT 1 FROM place_images i WHERE i.place_id=p.place_id AND i.image_url='https://commons.wikimedia.org/wiki/Special:FilePath/Pathani_Samanta_Planetarium.JPG?width=1200');

INSERT INTO place_images (place_id, image_url, caption, is_primary)
SELECT p.place_id, 'https://commons.wikimedia.org/wiki/Special:FilePath/Deras_Dam.jpg?width=1200', 'Photo by Amartyabag, CC BY-SA 3.0: https://creativecommons.org/licenses/by-sa/3.0/', TRUE
FROM places p WHERE p.place_name = 'Deras Dam' AND NOT EXISTS (SELECT 1 FROM place_images i WHERE i.place_id=p.place_id AND i.image_url='https://commons.wikimedia.org/wiki/Special:FilePath/Deras_Dam.jpg?width=1200');

INSERT INTO place_images (place_id, image_url, caption, is_primary)
SELECT p.place_id, 'https://commons.wikimedia.org/wiki/Special:FilePath/Bronze-winged_Jacana_(19996597715).jpg?width=1200', 'Bronze-winged jacana photographed at Ekamra Kanan. Photo by Mike Prince, CC BY 2.0: https://creativecommons.org/licenses/by/2.0/', TRUE
FROM places p WHERE p.place_name = 'Ekamra Kanan Botanical Gardens' AND NOT EXISTS (SELECT 1 FROM place_images i WHERE i.place_id=p.place_id AND i.image_url='https://commons.wikimedia.org/wiki/Special:FilePath/Bronze-winged_Jacana_(19996597715).jpg?width=1200');

INSERT INTO place_images (place_id, image_url, caption, is_primary)
SELECT p.place_id, 'https://commons.wikimedia.org/wiki/Special:FilePath/Sunset_from_shikhar_chandi,bhubaneswar.jpg?width=1200', 'Sunset from Shikhar Chandi. Photo by Shubh2711, CC BY-SA 3.0: https://creativecommons.org/licenses/by-sa/3.0/', TRUE
FROM places p WHERE p.place_name = 'Shikhar Chandi Hill' AND NOT EXISTS (SELECT 1 FROM place_images i WHERE i.place_id=p.place_id AND i.image_url='https://commons.wikimedia.org/wiki/Special:FilePath/Sunset_from_shikhar_chandi,bhubaneswar.jpg?width=1200');

-- Amenity tags are candidates from venues.json and require confirmation.
INSERT IGNORE INTO place_amenities (place_id, amenity_name)
SELECT p.place_id, tags.tag FROM places p JOIN categories c ON c.category_id = p.category_id
JOIN (
SELECT 'BOCCA Cafe' AS place_name, 'Cafés and restaurants' AS category_name, 'seating' AS tag
UNION ALL
SELECT 'BOCCA Cafe' AS place_name, 'Cafés and restaurants' AS category_name, 'wifi' AS tag
UNION ALL
SELECT 'BOCCA Cafe' AS place_name, 'Cafés and restaurants' AS category_name, 'air_conditioning' AS tag
UNION ALL
SELECT 'Dalma Restaurant' AS place_name, 'Cafés and restaurants' AS category_name, 'seating' AS tag
UNION ALL
SELECT 'Dalma Restaurant' AS place_name, 'Cafés and restaurants' AS category_name, 'restrooms' AS tag
UNION ALL
SELECT 'KIIT Square Khau Gali' AS place_name, 'Street food outlets' AS category_name, 'takeaway' AS tag
UNION ALL
SELECT 'KIIT Square Khau Gali' AS place_name, 'Street food outlets' AS category_name, 'street_seating' AS tag
UNION ALL
SELECT 'Shahid Nagar Evening Food Street' AS place_name, 'Street food outlets' AS category_name, 'takeaway' AS tag
UNION ALL
SELECT 'Shahid Nagar Evening Food Street' AS place_name, 'Street food outlets' AS category_name, 'street_seating' AS tag
UNION ALL
SELECT 'Ekamra Kanan Botanical Gardens' AS place_name, 'Parks and gardens' AS category_name, 'walking_paths' AS tag
UNION ALL
SELECT 'Ekamra Kanan Botanical Gardens' AS place_name, 'Parks and gardens' AS category_name, 'outdoor_seating' AS tag
UNION ALL
SELECT 'Ekamra Kanan Botanical Gardens' AS place_name, 'Parks and gardens' AS category_name, 'parking' AS tag
UNION ALL
SELECT 'Indira Gandhi Park' AS place_name, 'Parks and gardens' AS category_name, 'walking_paths' AS tag
UNION ALL
SELECT 'Indira Gandhi Park' AS place_name, 'Parks and gardens' AS category_name, 'outdoor_seating' AS tag
UNION ALL
SELECT 'Lingaraj Temple' AS place_name, 'Temples and heritage sites' AS category_name, 'viewing_platform' AS tag
UNION ALL
SELECT 'Lingaraj Temple' AS place_name, 'Temples and heritage sites' AS category_name, 'shoe_storage' AS tag
UNION ALL
SELECT 'Rajarani Temple' AS place_name, 'Temples and heritage sites' AS category_name, 'gardens' AS tag
UNION ALL
SELECT 'Rajarani Temple' AS place_name, 'Temples and heritage sites' AS category_name, 'parking' AS tag
UNION ALL
SELECT 'Udayagiri and Khandagiri Caves' AS place_name, 'Tourist attractions' AS category_name, 'walking_paths' AS tag
UNION ALL
SELECT 'Udayagiri and Khandagiri Caves' AS place_name, 'Tourist attractions' AS category_name, 'parking' AS tag
UNION ALL
SELECT 'Dhauli Shanti Stupa' AS place_name, 'Tourist attractions' AS category_name, 'viewpoint' AS tag
UNION ALL
SELECT 'Dhauli Shanti Stupa' AS place_name, 'Tourist attractions' AS category_name, 'parking' AS tag
UNION ALL
SELECT 'Dhauli Shanti Stupa' AS place_name, 'Tourist attractions' AS category_name, 'restrooms' AS tag
UNION ALL
SELECT 'Harekrushna Mahatab State Library' AS place_name, 'Study spaces and libraries' AS category_name, 'reading_room' AS tag
UNION ALL
SELECT 'Harekrushna Mahatab State Library' AS place_name, 'Study spaces and libraries' AS category_name, 'study_desks' AS tag
UNION ALL
SELECT 'Odisha State Archives Reading Room' AS place_name, 'Study spaces and libraries' AS category_name, 'reading_room' AS tag
UNION ALL
SELECT 'Odisha State Archives Reading Room' AS place_name, 'Study spaces and libraries' AS category_name, 'research_collection' AS tag
UNION ALL
SELECT 'Ekamra Haat' AS place_name, 'Shopping destinations' AS category_name, 'food_stalls' AS tag
UNION ALL
SELECT 'Ekamra Haat' AS place_name, 'Shopping destinations' AS category_name, 'restrooms' AS tag
UNION ALL
SELECT 'Ekamra Haat' AS place_name, 'Shopping destinations' AS category_name, 'parking' AS tag
UNION ALL
SELECT 'Esplanade One Mall' AS place_name, 'Shopping destinations' AS category_name, 'parking' AS tag
UNION ALL
SELECT 'Esplanade One Mall' AS place_name, 'Shopping destinations' AS category_name, 'restrooms' AS tag
UNION ALL
SELECT 'Esplanade One Mall' AS place_name, 'Shopping destinations' AS category_name, 'food_court' AS tag
UNION ALL
SELECT 'Esplanade One Mall' AS place_name, 'Shopping destinations' AS category_name, 'air_conditioning' AS tag
UNION ALL
SELECT 'Pathani Samanta Planetarium' AS place_name, 'Entertainment and recreational venues' AS category_name, 'seating' AS tag
UNION ALL
SELECT 'Pathani Samanta Planetarium' AS place_name, 'Entertainment and recreational venues' AS category_name, 'parking' AS tag
UNION ALL
SELECT 'Cinepolis Esplanade' AS place_name, 'Entertainment and recreational venues' AS category_name, 'seating' AS tag
UNION ALL
SELECT 'Cinepolis Esplanade' AS place_name, 'Entertainment and recreational venues' AS category_name, 'air_conditioning' AS tag
UNION ALL
SELECT 'Cinepolis Esplanade' AS place_name, 'Entertainment and recreational venues' AS category_name, 'parking' AS tag
UNION ALL
SELECT 'Cinepolis Esplanade' AS place_name, 'Entertainment and recreational venues' AS category_name, 'restrooms' AS tag
UNION ALL
SELECT 'Deras Dam' AS place_name, 'Lesser-known local attractions' AS category_name, 'viewpoint' AS tag
UNION ALL
SELECT 'Deras Dam' AS place_name, 'Lesser-known local attractions' AS category_name, 'parking' AS tag
UNION ALL
SELECT 'Shikhar Chandi Hill' AS place_name, 'Lesser-known local attractions' AS category_name, 'walking_trail' AS tag
UNION ALL
SELECT 'Shikhar Chandi Hill' AS place_name, 'Lesser-known local attractions' AS category_name, 'viewpoint' AS tag
) tags ON tags.place_name = p.place_name AND tags.category_name = c.category_name;

-- Mood tags are editorial suggestions based on the venue descriptions.
INSERT IGNORE INTO place_mood_tags (place_id, mood_tag)
SELECT p.place_id, tags.tag FROM places p JOIN categories c ON c.category_id = p.category_id
JOIN (
SELECT 'BOCCA Cafe' AS place_name, 'Cafés and restaurants' AS category_name, 'creative' AS tag
UNION ALL
SELECT 'BOCCA Cafe' AS place_name, 'Cafés and restaurants' AS category_name, 'social' AS tag
UNION ALL
SELECT 'Dalma Restaurant' AS place_name, 'Cafés and restaurants' AS category_name, 'casual' AS tag
UNION ALL
SELECT 'Dalma Restaurant' AS place_name, 'Cafés and restaurants' AS category_name, 'family' AS tag
UNION ALL
SELECT 'KIIT Square Khau Gali' AS place_name, 'Street food outlets' AS category_name, 'lively' AS tag
UNION ALL
SELECT 'KIIT Square Khau Gali' AS place_name, 'Street food outlets' AS category_name, 'casual' AS tag
UNION ALL
SELECT 'Shahid Nagar Evening Food Street' AS place_name, 'Street food outlets' AS category_name, 'lively' AS tag
UNION ALL
SELECT 'Shahid Nagar Evening Food Street' AS place_name, 'Street food outlets' AS category_name, 'casual' AS tag
UNION ALL
SELECT 'Ekamra Kanan Botanical Gardens' AS place_name, 'Parks and gardens' AS category_name, 'peaceful' AS tag
UNION ALL
SELECT 'Ekamra Kanan Botanical Gardens' AS place_name, 'Parks and gardens' AS category_name, 'outdoors' AS tag
UNION ALL
SELECT 'Indira Gandhi Park' AS place_name, 'Parks and gardens' AS category_name, 'peaceful' AS tag
UNION ALL
SELECT 'Indira Gandhi Park' AS place_name, 'Parks and gardens' AS category_name, 'outdoors' AS tag
UNION ALL
SELECT 'Lingaraj Temple' AS place_name, 'Temples and heritage sites' AS category_name, 'spiritual' AS tag
UNION ALL
SELECT 'Lingaraj Temple' AS place_name, 'Temples and heritage sites' AS category_name, 'heritage' AS tag
UNION ALL
SELECT 'Rajarani Temple' AS place_name, 'Temples and heritage sites' AS category_name, 'heritage' AS tag
UNION ALL
SELECT 'Rajarani Temple' AS place_name, 'Temples and heritage sites' AS category_name, 'peaceful' AS tag
UNION ALL
SELECT 'Udayagiri and Khandagiri Caves' AS place_name, 'Tourist attractions' AS category_name, 'heritage' AS tag
UNION ALL
SELECT 'Udayagiri and Khandagiri Caves' AS place_name, 'Tourist attractions' AS category_name, 'exploring' AS tag
UNION ALL
SELECT 'Dhauli Shanti Stupa' AS place_name, 'Tourist attractions' AS category_name, 'peaceful' AS tag
UNION ALL
SELECT 'Dhauli Shanti Stupa' AS place_name, 'Tourist attractions' AS category_name, 'heritage' AS tag
UNION ALL
SELECT 'Harekrushna Mahatab State Library' AS place_name, 'Study spaces and libraries' AS category_name, 'quiet' AS tag
UNION ALL
SELECT 'Harekrushna Mahatab State Library' AS place_name, 'Study spaces and libraries' AS category_name, 'study' AS tag
UNION ALL
SELECT 'Odisha State Archives Reading Room' AS place_name, 'Study spaces and libraries' AS category_name, 'quiet' AS tag
UNION ALL
SELECT 'Odisha State Archives Reading Room' AS place_name, 'Study spaces and libraries' AS category_name, 'study' AS tag
UNION ALL
SELECT 'Ekamra Haat' AS place_name, 'Shopping destinations' AS category_name, 'lively' AS tag
UNION ALL
SELECT 'Ekamra Haat' AS place_name, 'Shopping destinations' AS category_name, 'shopping' AS tag
UNION ALL
SELECT 'Esplanade One Mall' AS place_name, 'Shopping destinations' AS category_name, 'social' AS tag
UNION ALL
SELECT 'Esplanade One Mall' AS place_name, 'Shopping destinations' AS category_name, 'shopping' AS tag
UNION ALL
SELECT 'Pathani Samanta Planetarium' AS place_name, 'Entertainment and recreational venues' AS category_name, 'educational' AS tag
UNION ALL
SELECT 'Pathani Samanta Planetarium' AS place_name, 'Entertainment and recreational venues' AS category_name, 'family' AS tag
UNION ALL
SELECT 'Cinepolis Esplanade' AS place_name, 'Entertainment and recreational venues' AS category_name, 'social' AS tag
UNION ALL
SELECT 'Cinepolis Esplanade' AS place_name, 'Entertainment and recreational venues' AS category_name, 'entertainment' AS tag
UNION ALL
SELECT 'Deras Dam' AS place_name, 'Lesser-known local attractions' AS category_name, 'scenic' AS tag
UNION ALL
SELECT 'Deras Dam' AS place_name, 'Lesser-known local attractions' AS category_name, 'outdoors' AS tag
UNION ALL
SELECT 'Shikhar Chandi Hill' AS place_name, 'Lesser-known local attractions' AS category_name, 'scenic' AS tag
UNION ALL
SELECT 'Shikhar Chandi Hill' AS place_name, 'Lesser-known local attractions' AS category_name, 'outdoors' AS tag
) tags ON tags.place_name = p.place_name AND tags.category_name = c.category_name;
