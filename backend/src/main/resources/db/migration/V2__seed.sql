insert into plan (name, description, capsules_per_month, monthly_price, machine_included) values
 ('Probieren', '30 Kapseln im Monat für deine eigene, passende Maschine.', 30, 18.90, false),
 ('Komplett', 'Kaffeemaschine inklusive, 40 Kapseln im Monat.', 40, 34.90, true),
 ('Büro', 'Kaffeemaschine inklusive, 120 Kapseln im Monat.', 120, 79.90, true);
insert into coffee (name, origin, intensity, flavor_notes, brew_tip) values
 ('Morgenrunde', 'Brasilien', 5, 'Nuss, Milchschokolade', 'Als Lungo (110 ml) zum Frühstück.'),
 ('Hochland', 'Äthiopien', 4, 'Beeren, Jasmin', 'Als Espresso (40 ml) ohne Milch, damit die Frucht bleibt.'),
 ('Feierabend', 'Kolumbien', 3, 'Karamell, roter Apfel', 'Entkoffeiniert, passt auch spät am Abend.'),
 ('Dunkelwald', 'Sumatra', 9, 'Kakao, Gewürze', 'Als Ristretto (25 ml) oder mit viel Milch.'),
 ('Goldkurve', 'Guatemala', 6, 'Honig, Mandel', 'Als Cappuccino mit fein geschäumter Milch.'),
 ('Südhang', 'Peru', 7, 'Dunkle Schokolade, Orange', 'Als doppelter Espresso nach dem Essen.');
