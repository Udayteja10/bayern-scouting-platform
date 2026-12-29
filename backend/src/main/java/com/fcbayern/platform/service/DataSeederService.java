package com.fcbayern.platform.service;

import com.fcbayern.platform.entity.*;
import com.fcbayern.platform.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataSeederService {

    private final UserRepository userRepository;
    private final ClubRepository clubRepository;
    private final PasswordEncoder passwordEncoder;
    private final SyncService syncService;
    private final PlayerRepository playerRepository;
    private final TransferRepository transferRepository;
    private final ScoutingReportRepository reportRepository;
    private final ShortlistRepository shortlistRepository;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seedData() {
        seedAdminUser();
        seedBayernClub();
        if (playerRepository.count() == 0) {
            log.info("🚀 Seeding initial squad via SyncService...");
            syncService.syncBayernSquad("SYSTEM");
            syncService.syncLeaguePlayers("SYSTEM");
            syncService.syncInjuries("SYSTEM");
        }
        seedTransferClubs();
        seedHistoricalTransfers();
        seedScoutingData();
    }

    private void seedAdminUser() {
        if (!userRepository.existsByEmail(adminEmail)) {
            User admin = User.builder()
                    .email(adminEmail)
                    .password(passwordEncoder.encode(adminPassword))
                    .fullName("FC Bayern Administrator")
                    .role(Role.CLUB_OWNER)
                    .active(true)
                    .build();
            userRepository.save(admin);
            log.info("✅ Seeded admin user: {}", adminEmail);

            // Also seed one of each role for demo
            User sportingDir = User.builder()
                    .email("director@fcbayern.de")
                    .password(passwordEncoder.encode("Bayern2024!"))
                    .fullName("Thomas Müller (Sporting Director)")
                    .role(Role.SPORTING_DIRECTOR)
                    .active(true)
                    .build();
            userRepository.save(sportingDir);

            User analyst = User.builder()
                    .email("analyst@fcbayern.de")
                    .password(passwordEncoder.encode("Bayern2024!"))
                    .fullName("Scout Analyst")
                    .role(Role.RECRUITMENT_ANALYST)
                    .active(true)
                    .build();
            userRepository.save(analyst);

            User finance = User.builder()
                    .email("finance@fcbayern.de")
                    .password(passwordEncoder.encode("Bayern2024!"))
                    .fullName("Finance Manager")
                    .role(Role.FINANCE_MANAGER)
                    .active(true)
                    .build();
            userRepository.save(finance);

            log.info("✅ Seeded demo users for all roles");
        }
    }

    private void seedBayernClub() {
        // Germany
        seedClub(5L, "FC Bayern München", "Bayern", "Germany", 1900,
                "https://upload.wikimedia.org/wikipedia/commons/thumb/1/1b/FC_Bayern_M%C3%BCnchen_logo_%282017%29.svg/250px-FC_Bayern_M%C3%BCnchen_logo_%282017%29.svg.png");
        seedClub(2001L, "Bayer 04 Leverkusen", "Leverkusen", "Germany", 1904,
                "https://cdn.sportmonks.com/images/soccer/teams/21/21.png");
        seedClub(2002L, "Borussia Dortmund", "Dortmund", "Germany", 1909,
                "https://cdn.sportmonks.com/images/soccer/teams/22/22.png");
        seedClub(2003L, "RB Leipzig", "Leipzig", "Germany", 2009,
                "https://cdn.sportmonks.com/images/soccer/teams/23/23.png");
        seedClub(2004L, "VfB Stuttgart", "Stuttgart", "Germany", 1893,
                "https://cdn.sportmonks.com/images/soccer/teams/24/24.png");
        seedClub(2005L, "Eintracht Frankfurt", "Frankfurt", "Germany", 1899,
                "https://cdn.sportmonks.com/images/soccer/teams/25/25.png");
        seedClub(2006L, "TSG 1899 Hoffenheim", "Hoffenheim", "Germany", 1899,
                "https://cdn.sportmonks.com/images/soccer/teams/26/26.png");
        seedClub(2007L, "SC Freiburg", "Freiburg", "Germany", 1904,
                "https://cdn.sportmonks.com/images/soccer/teams/27/27.png");
        seedClub(2008L, "SV Werder Bremen", "Bremen", "Germany", 1899,
                "https://cdn.sportmonks.com/images/soccer/teams/28/28.png");
        seedClub(2009L, "FC Augsburg", "Augsburg", "Germany", 1907,
                "https://cdn.sportmonks.com/images/soccer/teams/29/29.png");
        seedClub(2010L, "1. FC Heidenheim", "Heidenheim", "Germany", 1846,
                "https://cdn.sportmonks.com/images/soccer/teams/30/30.png");
        seedClub(2011L, "VfL Wolfsburg", "Wolfsburg", "Germany", 1945,
                "https://cdn.sportmonks.com/images/soccer/teams/31/31.png");
        seedClub(2012L, "Borussia Mönchengladbach", "Gladbach", "Germany", 1900,
                "https://cdn.sportmonks.com/images/soccer/teams/32/32.png");
        seedClub(2013L, "1. FSV Mainz 05", "Mainz", "Germany", 1905,
                "https://cdn.sportmonks.com/images/soccer/teams/33/33.png");
        seedClub(2014L, "1. FC Union Berlin", "Union Berlin", "Germany", 1966,
                "https://cdn.sportmonks.com/images/soccer/teams/34/34.png");
        seedClub(2015L, "VfL Bochum", "Bochum", "Germany", 1848,
                "https://cdn.sportmonks.com/images/soccer/teams/35/35.png");
        seedClub(2016L, "FC St. Pauli", "St. Pauli", "Germany", 1910,
                "https://cdn.sportmonks.com/images/soccer/teams/36/36.png");
        seedClub(2017L, "Holstein Kiel", "Kiel", "Germany", 1900,
                "https://cdn.sportmonks.com/images/soccer/teams/37/37.png");

        // England
        seedClub(15L, "Liverpool FC", "Liverpool", "England", 1892,
                "https://cdn.sportmonks.com/images/soccer/teams/15/15.png");
        seedClub(12L, "Fulham FC", "Fulham", "England", 1879,
                "https://cdn.sportmonks.com/images/soccer/teams/12/12.png");
        seedClub(13L, "Crystal Palace FC", "Crystal Palace", "England", 1905,
                "https://cdn.sportmonks.com/images/soccer/teams/13/13.png");
        seedClub(1001L, "Manchester City FC", "Man City", "England", 1880,
                "https://cdn.sportmonks.com/images/soccer/teams/1/1.png");
        seedClub(1002L, "Arsenal FC", "Arsenal", "England", 1886,
                "https://cdn.sportmonks.com/images/soccer/teams/2/2.png");
        seedClub(1003L, "Manchester United FC", "Man United", "England", 1878,
                "https://cdn.sportmonks.com/images/soccer/teams/3/3.png");
        seedClub(1004L, "Chelsea FC", "Chelsea", "England", 1905,
                "https://cdn.sportmonks.com/images/soccer/teams/4/4.png");
        seedClub(1005L, "Tottenham Hotspur FC", "Tottenham", "England", 1882,
                "https://cdn.sportmonks.com/images/soccer/teams/5/5.png");
        seedClub(1006L, "Newcastle United FC", "Newcastle", "England", 1892,
                "https://cdn.sportmonks.com/images/soccer/teams/6/6.png");
        seedClub(1007L, "Aston Villa FC", "Aston Villa", "England", 1874,
                "https://cdn.sportmonks.com/images/soccer/teams/7/7.png");
        seedClub(1008L, "West Ham United FC", "West Ham", "England", 1895,
                "https://cdn.sportmonks.com/images/soccer/teams/8/8.png");
        seedClub(1009L, "Brighton & Hove Albion FC", "Brighton", "England", 1901,
                "https://cdn.sportmonks.com/images/soccer/teams/9/9.png");
        seedClub(1010L, "Wolverhampton Wanderers FC", "Wolves", "England", 1877,
                "https://cdn.sportmonks.com/images/soccer/teams/10/10.png");
        seedClub(1011L, "Brentford FC", "Brentford", "England", 1889,
                "https://cdn.sportmonks.com/images/soccer/teams/11/11.png");
        seedClub(1012L, "Everton FC", "Everton", "England", 1878,
                "https://cdn.sportmonks.com/images/soccer/teams/12/12.png");
        seedClub(1013L, "Nottingham Forest FC", "Nottingham Forest", "England", 1865,
                "https://cdn.sportmonks.com/images/soccer/teams/13/13.png");
        seedClub(1014L, "AFC Bournemouth", "Bournemouth", "England", 1899,
                "https://cdn.sportmonks.com/images/soccer/teams/14/14.png");
        seedClub(1015L, "Leicester City FC", "Leicester", "England", 1884,
                "https://cdn.sportmonks.com/images/soccer/teams/15/15.png");
        seedClub(1016L, "Ipswich Town FC", "Ipswich", "England", 1878,
                "https://cdn.sportmonks.com/images/soccer/teams/16/16.png");
        seedClub(1017L, "Southampton FC", "Southampton", "England", 1885,
                "https://cdn.sportmonks.com/images/soccer/teams/17/17.png");

        // Spain
        seedClub(10L, "Real Madrid CF", "Real Madrid", "Spain", 1902,
                "https://cdn.sportmonks.com/images/soccer/teams/10/10.png");
        seedClub(3001L, "FC Barcelona", "Barcelona", "Spain", 1899,
                "https://cdn.sportmonks.com/images/soccer/teams/41/41.png");
        seedClub(3002L, "Atlético de Madrid", "Atletico Madrid", "Spain", 1903,
                "https://cdn.sportmonks.com/images/soccer/teams/42/42.png");
        seedClub(3003L, "Real Sociedad", "Real Sociedad", "Spain", 1909,
                "https://cdn.sportmonks.com/images/soccer/teams/43/43.png");
        seedClub(3004L, "Athletic Club", "Athletic Bilbao", "Spain", 1898,
                "https://cdn.sportmonks.com/images/soccer/teams/44/44.png");
        seedClub(3005L, "Girona FC", "Girona", "Spain", 1930,
                "https://cdn.sportmonks.com/images/soccer/teams/45/45.png");
        seedClub(3006L, "Real Betis", "Real Betis", "Spain", 1907,
                "https://cdn.sportmonks.com/images/soccer/teams/46/46.png");
        seedClub(3007L, "Villarreal CF", "Villarreal", "Spain", 1923,
                "https://cdn.sportmonks.com/images/soccer/teams/47/47.png");
        seedClub(3008L, "Valencia CF", "Valencia", "Spain", 1919,
                "https://cdn.sportmonks.com/images/soccer/teams/48/48.png");
        seedClub(3009L, "Sevilla FC", "Sevilla", "Spain", 1890,
                "https://cdn.sportmonks.com/images/soccer/teams/49/49.png");
        seedClub(3010L, "CA Osasuna", "Osasuna", "Spain", 1920,
                "https://cdn.sportmonks.com/images/soccer/teams/50/50.png");
        seedClub(3011L, "Getafe CF", "Getafe", "Spain", 1983,
                "https://cdn.sportmonks.com/images/soccer/teams/51/51.png");
        seedClub(3012L, "RC Celta de Vigo", "Celta Vigo", "Spain", 1923,
                "https://cdn.sportmonks.com/images/soccer/teams/52/52.png");
        seedClub(3013L, "RCD Mallorca", "Mallorca", "Spain", 1916,
                "https://cdn.sportmonks.com/images/soccer/teams/53/53.png");
        seedClub(3014L, "UD Las Palmas", "Las Palmas", "Spain", 1949,
                "https://cdn.sportmonks.com/images/soccer/teams/54/54.png");
        seedClub(3015L, "Deportivo Alavés", "Alaves", "Spain", 1921,
                "https://cdn.sportmonks.com/images/soccer/teams/55/55.png");
        seedClub(3016L, "CD Leganés", "Leganes", "Spain", 1928,
                "https://cdn.sportmonks.com/images/soccer/teams/56/56.png");
        seedClub(3017L, "Real Valladolid CF", "Valladolid", "Spain", 1928,
                "https://cdn.sportmonks.com/images/soccer/teams/57/57.png");
        seedClub(3018L, "RCD Espanyol", "Espanyol", "Spain", 1900,
                "https://cdn.sportmonks.com/images/soccer/teams/58/58.png");
        seedClub(3019L, "Rayo Vallecano", "Rayo Vallecano", "Spain", 1924,
                "https://cdn.sportmonks.com/images/soccer/teams/59/59.png");

        // Italy
        seedClub(11L, "SSC Napoli", "Napoli", "Italy", 1926,
                "https://cdn.sportmonks.com/images/soccer/teams/11/11.png");
        seedClub(4001L, "FC Internazionale Milano", "Inter", "Italy", 1908,
                "https://cdn.sportmonks.com/images/soccer/teams/61/61.png");
        seedClub(4002L, "AC Milan", "Milan", "Italy", 1899, "https://cdn.sportmonks.com/images/soccer/teams/62/62.png");
        seedClub(4003L, "Juventus FC", "Juventus", "Italy", 1897,
                "https://cdn.sportmonks.com/images/soccer/teams/63/63.png");
        seedClub(4004L, "Atalanta BC", "Atalanta", "Italy", 1907,
                "https://cdn.sportmonks.com/images/soccer/teams/64/64.png");
        seedClub(4005L, "Bologna FC 1909", "Bologna", "Italy", 1909,
                "https://cdn.sportmonks.com/images/soccer/teams/65/65.png");
        seedClub(4006L, "AS Roma", "Roma", "Italy", 1927, "https://cdn.sportmonks.com/images/soccer/teams/66/66.png");
        seedClub(4007L, "SS Lazio", "Lazio", "Italy", 1900, "https://cdn.sportmonks.com/images/soccer/teams/67/67.png");
        seedClub(4008L, "ACF Fiorentina", "Fiorentina", "Italy", 1926,
                "https://cdn.sportmonks.com/images/soccer/teams/68/68.png");
        seedClub(4009L, "Torino FC", "Torino", "Italy", 1906,
                "https://cdn.sportmonks.com/images/soccer/teams/69/69.png");
        seedClub(4010L, "Genoa CFC", "Genoa", "Italy", 1893,
                "https://cdn.sportmonks.com/images/soccer/teams/70/70.png");
        seedClub(4011L, "AC Monza", "Monza", "Italy", 1912, "https://cdn.sportmonks.com/images/soccer/teams/71/71.png");
        seedClub(4012L, "Hellas Verona FC", "Verona", "Italy", 1903,
                "https://cdn.sportmonks.com/images/soccer/teams/72/72.png");
        seedClub(4013L, "US Lecce", "Lecce", "Italy", 1908, "https://cdn.sportmonks.com/images/soccer/teams/73/73.png");
        seedClub(4014L, "Udinese Calcio", "Udinese", "Italy", 1896,
                "https://cdn.sportmonks.com/images/soccer/teams/74/74.png");
        seedClub(4015L, "Cagliari Calcio", "Cagliari", "Italy", 1920,
                "https://cdn.sportmonks.com/images/soccer/teams/75/75.png");
        seedClub(4016L, "Empoli FC", "Empoli", "Italy", 1920,
                "https://cdn.sportmonks.com/images/soccer/teams/76/76.png");
        seedClub(4017L, "Parma Calcio 1913", "Parma", "Italy", 1913,
                "https://cdn.sportmonks.com/images/soccer/teams/77/77.png");
        seedClub(4018L, "Como 1907", "Como", "Italy", 1907, "https://cdn.sportmonks.com/images/soccer/teams/78/78.png");
        seedClub(4019L, "Venezia FC", "Venezia", "Italy", 1907,
                "https://cdn.sportmonks.com/images/soccer/teams/79/79.png");

        // France
        seedClub(14L, "Paris Saint-Germain FC", "PSG", "France", 1970,
                "https://cdn.sportmonks.com/images/soccer/teams/14/14.png");
        seedClub(5001L, "AS Monaco FC", "Monaco", "France", 1924,
                "https://cdn.sportmonks.com/images/soccer/teams/81/81.png");
        seedClub(5002L, "Stade Brestois 29", "Brest", "France", 1950,
                "https://cdn.sportmonks.com/images/soccer/teams/82/82.png");
        seedClub(5003L, "Lille OSC", "Lille", "France", 1944,
                "https://cdn.sportmonks.com/images/soccer/teams/83/83.png");
        seedClub(5004L, "OGC Nice", "Nice", "France", 1904, "https://cdn.sportmonks.com/images/soccer/teams/84/84.png");
        seedClub(5005L, "RC Lens", "Lens", "France", 1906, "https://cdn.sportmonks.com/images/soccer/teams/85/85.png");
        seedClub(5006L, "Olympique Lyonnais", "Lyon", "France", 1950,
                "https://cdn.sportmonks.com/images/soccer/teams/86/86.png");
        seedClub(5007L, "Olympique de Marseille", "Marseille", "France", 1899,
                "https://cdn.sportmonks.com/images/soccer/teams/87/87.png");
        seedClub(5008L, "Stade de Reims", "Reims", "France", 1931,
                "https://cdn.sportmonks.com/images/soccer/teams/88/88.png");
        seedClub(5009L, "Stade Rennais FC", "Rennes", "France", 1901,
                "https://cdn.sportmonks.com/images/soccer/teams/89/89.png");
        seedClub(5010L, "Toulouse FC", "Toulouse", "France", 1937,
                "https://cdn.sportmonks.com/images/soccer/teams/90/90.png");
        seedClub(5011L, "Montpellier HSC", "Montpellier", "France", 1974,
                "https://cdn.sportmonks.com/images/soccer/teams/91/91.png");
        seedClub(5012L, "RC Strasbourg Alsace", "Strasbourg", "France", 1906,
                "https://cdn.sportmonks.com/images/soccer/teams/92/92.png");
        seedClub(5013L, "Le Havre AC", "Le Havre", "France", 1872,
                "https://cdn.sportmonks.com/images/soccer/teams/93/93.png");
        seedClub(5014L, "FC Nantes", "Nantes", "France", 1943,
                "https://cdn.sportmonks.com/images/soccer/teams/94/94.png");
        seedClub(5015L, "AJ Auxerre", "Auxerre", "France", 1905,
                "https://cdn.sportmonks.com/images/soccer/teams/95/95.png");
        seedClub(5016L, "Angers SCO", "Angers", "France", 1919,
                "https://cdn.sportmonks.com/images/soccer/teams/96/96.png");
        seedClub(5017L, "AS Saint-Étienne", "Saint-Etienne", "France", 1933,
                "https://cdn.sportmonks.com/images/soccer/teams/97/97.png");
    }

    private void seedClub(Long id, String name, String shortName, String country, int founded, String logo) {
        if (!clubRepository.existsBySportmonksId(id)) {
            Club club = Club.builder()
                    .sportmonksId(id)
                    .name(name)
                    .shortName(shortName)
                    .country(country)
                    .founded(founded)
                    .logoUrl(logo)
                    .build();
            clubRepository.save(club);
            log.info("✅ Seeded club record: {}", name);
        }
    }

    private void seedTransferClubs() {
        seedClub(6001L, "Tottenham Hotspur", "Tottenham", "England", 1882, null);
        seedClub(6002L, "Juventus FC", "Juventus", "Italy", 1897, null);
        seedClub(6003L, "AFC Ajax", "Ajax", "Netherlands", 1900, null);
        seedClub(6005L, "FC Barcelona", "Barcelona", "Spain", 1899, null);
        seedClub(6006L, "Leeds United", "Leeds", "England", 1919, null);
        seedClub(6008L, "Nottingham Forest", "Forest", "England", 1865, null);
        seedClub(6009L, "Sevilla FC", "Sevilla", "Spain", 1890, null);
        seedClub(6010L, "Galatasaray SK", "Galatasaray", "Turkey", 1905, null);
        seedClub(6011L, "Granada CF", "Granada", "Spain", 1931, null);
        seedClub(6012L, "Inter Milan", "Inter", "Italy", 1908, null);
        seedClub(6013L, "Al-Nassr FC", "Al-Nassr", "Saudi Arabia", 1955, null);
        seedClub(6014L, "Manchester United", "Man Utd", "England", 1878, null);
        seedClub(6015L, "CA Osasuna", "Osasuna", "Spain", 1920, null);
        seedClub(6016L, "Vancouver Whitecaps", "Vancouver", "Canada", 1974, null);
        seedClub(6017L, "PSV Eindhoven", "PSV", "Netherlands", 1913, null);
        seedClub(6018L, "Everton FC", "Everton", "England", 1878, null);
        seedClub(6019L, "SL Benfica", "Benfica", "Portugal", 1904, null);
        seedClub(6020L, "Aston Villa", "Aston Villa", "England", 1874, null);
        seedClub(6021L, "Sporting CP", "Sporting", "Portugal", 1906, null);
        seedClub(6022L, "FC Porto", "Porto", "Portugal", 1893, null);
        seedClub(6023L, "Athletic Club", "Athletic", "Spain", 1898, null);
        seedClub(6024L, "Brighton & Hove Albion", "Brighton", "England", 1901, null);
        seedClub(6025L, "1. FC Köln", "Köln", "Germany", 1948, null);
    }

    private Player getOrCreatePlayer(Long sportmonksId, String name, String position, String nationality,
                                     String dob, BigDecimal marketValue, Long clubSportmonksId) {
        return playerRepository.findBySportmonksId(sportmonksId).orElseGet(() -> {
            String[] parts = name.split(" ", 2);
            Club club = clubSportmonksId != null
                    ? clubRepository.findBySportmonksId(clubSportmonksId).orElse(null)
                    : null;
            Player p = Player.builder()
                    .sportmonksId(sportmonksId)
                    .name(name)
                    .firstName(parts[0])
                    .lastName(parts.length > 1 ? parts[1] : "")
                    .displayName(name)
                    .position(position)
                    .nationality(nationality)
                    .birthDate(dob != null ? LocalDate.parse(dob) : null)
                    .marketValue(marketValue)
                    .photoUrl("https://ui-avatars.com/api/?name=" + name.replace(" ", "+") + "&background=DC052D&color=fff&size=250")
                    .currentClub(club)
                    .active(true)
                    .build();
            return playerRepository.save(p);
        });
    }

    private void seedTransfer(Long smId, Player player, Long fromClubSmId, Long toClubSmId,
                              String fee, Transfer.TransferType type, String date) {
        boolean exists = transferRepository.findAll().stream()
                .anyMatch(t -> smId.equals(t.getSportmonksId()));
        if (exists) return;

        Club from = fromClubSmId != null ? clubRepository.findBySportmonksId(fromClubSmId).orElse(null) : null;
        Club to = toClubSmId != null ? clubRepository.findBySportmonksId(toClubSmId).orElse(null) : null;
        Transfer t = Transfer.builder()
                .sportmonksId(smId)
                .player(player)
                .fromClub(from)
                .toClub(to)
                .fee(fee != null ? new BigDecimal(fee) : null)
                .type(type)
                .status(Transfer.TransferStatus.COMPLETED)
                .transferDate(LocalDate.parse(date))
                .currency("EUR")
                .source("SEED_5Y")
                .build();
        transferRepository.save(t);
    }

    private void seedHistoricalTransfers() {
        // Skip only if full 5-year history is already present
        if (transferRepository.count() >= 40) return;

        Long BAYERN = 5L;

        // Existing / current squad players
        Player kane = getOrCreatePlayer(1002L, "Harry Kane", "Forward", "England", "1993-07-28", new BigDecimal("35000000"), BAYERN);
        Player kim = getOrCreatePlayer(1008L, "Kim Min-Jae", "Defender", "South Korea", "1996-11-15", new BigDecimal("17000000"), BAYERN);
        Player laimer = getOrCreatePlayer(1014L, "Konrad Laimer", "Defender", "Austria", "1997-05-27", new BigDecimal("35000000"), BAYERN);
        Player olise = getOrCreatePlayer(1022L, "Michael Olise", "Forward", "France", "2001-12-12", new BigDecimal("170000000"), BAYERN);
        Player ito = getOrCreatePlayer(1024L, "Hiroki Ito", "Defender", "Japan", "1999-05-12", new BigDecimal("16000000"), BAYERN);
        Player stanisic = getOrCreatePlayer(1025L, "Josip Stanišić", "Defender", "Croatia", "2000-04-02", new BigDecimal("41000000"), BAYERN);
        Player boey = getOrCreatePlayer(1026L, "Sacha Boey", "Defender", "France", "2000-09-13", new BigDecimal("6300000"), BAYERN);
        Player urbig = getOrCreatePlayer(1027L, "Jonas Urbig", "Goalkeeper", "Germany", "2003-08-08", new BigDecimal("22000000"), BAYERN);
        Player tah = getOrCreatePlayer(1029L, "Jonathan Tah", "Defender", "Germany", "1996-02-11", new BigDecimal("29000000"), BAYERN);
        Player bischof = getOrCreatePlayer(1031L, "Tom Bischof", "Midfielder", "Germany", "2005-06-28", new BigDecimal("48000000"), BAYERN);
        Player diaz = getOrCreatePlayer(1036L, "Luis Díaz", "Forward", "Colombia", "1997-01-13", new BigDecimal("80000000"), BAYERN);
        Player brown = getOrCreatePlayer(1040L, "Nathaniel Brown", "Defender", "Germany", "2003-06-16", new BigDecimal("63000000"), BAYERN);
        Player saibari = getOrCreatePlayer(1041L, "Ismael Saibari", "Midfielder", "Morocco", "2001-01-28", new BigDecimal("60000000"), BAYERN);

        // Historical IN/OUT players
        Player deLigt = getOrCreatePlayer(7001L, "Matthijs de Ligt", "Defender", "Netherlands", "1999-08-12", new BigDecimal("50000000"), 6014L);
        Player mane = getOrCreatePlayer(7002L, "Sadio Mané", "Forward", "Senegal", "1992-04-10", new BigDecimal("10000000"), 6013L);
        Player tel = getOrCreatePlayer(1012L, "Mathys Tel", "Forward", "France", "2005-04-27", new BigDecimal("35000000"), 6001L);
        Player gravenberch = getOrCreatePlayer(7003L, "Ryan Gravenberch", "Midfielder", "Netherlands", "2002-05-16", new BigDecimal("55000000"), 15L);
        Player mazraoui = getOrCreatePlayer(7004L, "Noussair Mazraoui", "Defender", "Morocco", "1997-11-14", new BigDecimal("30000000"), 6014L);
        Player lewandowski = getOrCreatePlayer(7005L, "Robert Lewandowski", "Forward", "Poland", "1988-08-21", new BigDecimal("12000000"), 6005L);
        Player nianzou = getOrCreatePlayer(7006L, "Tanguy Nianzou", "Defender", "France", "2002-06-07", new BigDecimal("8000000"), 6009L);
        Player roca = getOrCreatePlayer(7007L, "Marc Roca", "Midfielder", "Spain", "1996-11-26", new BigDecimal("7000000"), 6006L);
        Player richards = getOrCreatePlayer(7008L, "Omar Richards", "Defender", "England", "1998-02-15", new BigDecimal("5000000"), 6008L);
        Player sule = getOrCreatePlayer(7009L, "Niklas Süle", "Defender", "Germany", "1995-09-03", new BigDecimal("12000000"), 2002L);
        Player tolisso = getOrCreatePlayer(7010L, "Corentin Tolisso", "Midfielder", "France", "1994-08-03", new BigDecimal("10000000"), 5006L);
        Player zaragoza = getOrCreatePlayer(7011L, "Bryan Zaragoza", "Forward", "Spain", "2001-09-09", new BigDecimal("12000000"), 6015L);
        Player guerreiro = getOrCreatePlayer(1016L, "Raphaël Guerreiro", "Defender", "Portugal", "1993-12-22", new BigDecimal("2400000"), null);
        Player dier = getOrCreatePlayer(7012L, "Eric Dier", "Defender", "England", "1994-01-15", new BigDecimal("8000000"), 6001L);
        Player hernandez = getOrCreatePlayer(7013L, "Lucas Hernández", "Defender", "France", "1996-02-14", new BigDecimal("35000000"), 14L);
        Player pavard = getOrCreatePlayer(7014L, "Benjamin Pavard", "Defender", "France", "1996-03-28", new BigDecimal("38000000"), 6012L);
        Player sabitzer = getOrCreatePlayer(7015L, "Marcel Sabitzer", "Midfielder", "Austria", "1994-03-17", new BigDecimal("15000000"), 2002L);
        Player sommer = getOrCreatePlayer(7016L, "Yann Sommer", "Goalkeeper", "Switzerland", "1988-12-17", new BigDecimal("4000000"), 6012L);
        Player nubel = getOrCreatePlayer(7017L, "Alexander Nübel", "Goalkeeper", "Germany", "1996-09-30", new BigDecimal("14000000"), 2004L);
        Player palhinha = getOrCreatePlayer(1023L, "João Palhinha", "Midfielder", "Portugal", "1995-07-09", new BigDecimal("20000000"), 6019L);
        Player coman = getOrCreatePlayer(7018L, "Kingsley Coman", "Forward", "France", "1996-06-13", new BigDecimal("25000000"), 6013L);
        Player wanner = getOrCreatePlayer(7019L, "Paul Wanner", "Midfielder", "Germany", "2005-12-23", new BigDecimal("18000000"), 6017L);
        Player aznou = getOrCreatePlayer(7020L, "Adam Aznou", "Defender", "Morocco", "2006-06-02", new BigDecimal("10000000"), 6018L);
        Player muller = getOrCreatePlayer(1011L, "Thomas Müller", "Forward", "Germany", "1989-09-13", new BigDecimal("5000000"), 6016L);
        Player sane = getOrCreatePlayer(7021L, "Leroy Sané", "Forward", "Germany", "1996-01-11", new BigDecimal("35000000"), 6010L);
        Player goretzka = getOrCreatePlayer(1010L, "Leon Goretzka", "Midfielder", "Germany", "1995-02-06", new BigDecimal("12000000"), 6020L);
        Player ibrahimovic = getOrCreatePlayer(7022L, "Arijon Ibrahimović", "Forward", "Germany", "2005-12-11", new BigDecimal("6000000"), 2009L);

        // ── 2022/23 Season ────────────────────────────────────────────────────
        seedTransfer(3201L, deLigt, 6002L, BAYERN, "67000000", Transfer.TransferType.PERMANENT, "2022-07-19");
        seedTransfer(3202L, mane, 15L, BAYERN, "32000000", Transfer.TransferType.PERMANENT, "2022-06-22");
        seedTransfer(3203L, tel, 5009L, BAYERN, "20000000", Transfer.TransferType.PERMANENT, "2022-07-26");
        seedTransfer(3204L, gravenberch, 6003L, BAYERN, "18500000", Transfer.TransferType.PERMANENT, "2022-06-13");
        seedTransfer(3205L, mazraoui, 6003L, BAYERN, null, Transfer.TransferType.FREE, "2022-05-24");
        seedTransfer(3206L, lewandowski, BAYERN, 6005L, "45000000", Transfer.TransferType.PERMANENT, "2022-07-19");
        seedTransfer(3207L, nianzou, BAYERN, 6009L, "16000000", Transfer.TransferType.PERMANENT, "2022-08-17");
        seedTransfer(3208L, roca, BAYERN, 6006L, "12000000", Transfer.TransferType.PERMANENT, "2022-06-17");
        seedTransfer(3209L, richards, BAYERN, 6008L, "8500000", Transfer.TransferType.PERMANENT, "2022-07-10");
        seedTransfer(3210L, sule, BAYERN, 2002L, null, Transfer.TransferType.FREE, "2022-07-01");
        seedTransfer(3211L, tolisso, BAYERN, 5006L, null, Transfer.TransferType.FREE, "2022-07-01");

        // ── 2023/24 Season ────────────────────────────────────────────────────
        seedTransfer(3001L, kane, 6001L, BAYERN, "95000000", Transfer.TransferType.PERMANENT, "2023-08-12");
        seedTransfer(3002L, kim, 11L, BAYERN, "50000000", Transfer.TransferType.PERMANENT, "2023-07-18");
        seedTransfer(3301L, boey, 6010L, BAYERN, "30000000", Transfer.TransferType.PERMANENT, "2024-01-28");
        seedTransfer(3302L, zaragoza, 6011L, BAYERN, "15000000", Transfer.TransferType.PERMANENT, "2024-02-01");
        seedTransfer(3303L, laimer, 2003L, BAYERN, null, Transfer.TransferType.FREE, "2023-07-01");
        seedTransfer(3304L, guerreiro, 2002L, BAYERN, null, Transfer.TransferType.FREE, "2023-07-01");
        seedTransfer(3305L, dier, 6001L, BAYERN, null, Transfer.TransferType.LOAN, "2024-01-11");
        seedTransfer(3306L, hernandez, BAYERN, 14L, "45000000", Transfer.TransferType.PERMANENT, "2023-07-09");
        seedTransfer(3307L, gravenberch, BAYERN, 15L, "40000000", Transfer.TransferType.PERMANENT, "2023-09-01");
        seedTransfer(3308L, pavard, BAYERN, 6012L, "30000000", Transfer.TransferType.PERMANENT, "2023-08-30");
        seedTransfer(3309L, mane, BAYERN, 6013L, "30000000", Transfer.TransferType.PERMANENT, "2023-08-01");
        seedTransfer(3310L, sabitzer, BAYERN, 2002L, "19000000", Transfer.TransferType.PERMANENT, "2023-07-24");
        seedTransfer(3311L, sommer, BAYERN, 6012L, "6700000", Transfer.TransferType.PERMANENT, "2023-08-07");
        seedTransfer(3312L, nubel, BAYERN, 2004L, null, Transfer.TransferType.LOAN, "2023-07-25");
        seedTransfer(3313L, stanisic, BAYERN, 2001L, null, Transfer.TransferType.LOAN, "2023-08-20");

        // ── 2024/25 Season ────────────────────────────────────────────────────
        seedTransfer(3004L, olise, 13L, BAYERN, "53000000", Transfer.TransferType.PERMANENT, "2024-07-07");
        seedTransfer(3401L, palhinha, 12L, BAYERN, "51000000", Transfer.TransferType.PERMANENT, "2024-07-11");
        seedTransfer(3402L, ito, 2004L, BAYERN, "23500000", Transfer.TransferType.PERMANENT, "2024-07-01");
        seedTransfer(3403L, stanisic, 2001L, BAYERN, null, Transfer.TransferType.RETURN_FROM_LOAN, "2024-07-01");
        seedTransfer(3404L, deLigt, BAYERN, 6014L, "45000000", Transfer.TransferType.PERMANENT, "2024-08-13");
        seedTransfer(3405L, mazraoui, BAYERN, 6014L, "15000000", Transfer.TransferType.PERMANENT, "2024-08-13");
        seedTransfer(3406L, zaragoza, BAYERN, 6015L, null, Transfer.TransferType.LOAN, "2024-08-09");

        // ── 2025/26 Season ────────────────────────────────────────────────────
        seedTransfer(3501L, diaz, 15L, BAYERN, "70000000", Transfer.TransferType.PERMANENT, "2025-07-30");
        seedTransfer(3502L, tah, 2001L, BAYERN, null, Transfer.TransferType.FREE, "2025-07-01");
        seedTransfer(3503L, bischof, 2006L, BAYERN, null, Transfer.TransferType.FREE, "2025-07-01");
        seedTransfer(3504L, urbig, 6025L, BAYERN, "7000000", Transfer.TransferType.PERMANENT, "2025-01-27");
        seedTransfer(3505L, tel, BAYERN, 6001L, "35000000", Transfer.TransferType.PERMANENT, "2025-07-01");
        seedTransfer(3506L, coman, BAYERN, 6013L, "25000000", Transfer.TransferType.PERMANENT, "2025-08-01");
        seedTransfer(3507L, wanner, BAYERN, 6017L, "15000000", Transfer.TransferType.PERMANENT, "2025-08-15");
        seedTransfer(3508L, aznou, BAYERN, 6018L, "9000000", Transfer.TransferType.PERMANENT, "2025-07-20");
        seedTransfer(3509L, muller, BAYERN, 6016L, null, Transfer.TransferType.FREE, "2025-07-01");
        seedTransfer(3510L, sane, BAYERN, 6010L, null, Transfer.TransferType.FREE, "2025-07-01");

        // ── 2026/27 Season ────────────────────────────────────────────────────
        seedTransfer(3005L, brown, 2005L, BAYERN, "50000000", Transfer.TransferType.PERMANENT, "2026-07-01");
        seedTransfer(3003L, saibari, 6017L, BAYERN, "50000000", Transfer.TransferType.PERMANENT, "2026-07-01");
        seedTransfer(3601L, palhinha, BAYERN, 6019L, "14000000", Transfer.TransferType.PERMANENT, "2026-07-15");
        seedTransfer(3602L, goretzka, BAYERN, 6020L, null, Transfer.TransferType.FREE, "2026-07-01");
        seedTransfer(3603L, guerreiro, BAYERN, null, null, Transfer.TransferType.FREE, "2026-07-01");
        seedTransfer(3604L, ibrahimovic, BAYERN, 2009L, null, Transfer.TransferType.LOAN, "2026-08-01");

        log.info("✅ Seeded 5-year FC Bayern transfer history (2022/23–2026/27)");
    }

    private void seedScoutingData() {
        User analyst = userRepository.findByEmail("analyst@fcbayern.de")
                .orElseGet(() -> userRepository.findByEmail(adminEmail).orElse(null));
        User director = userRepository.findByEmail("director@fcbayern.de")
                .orElse(analyst);
        if (analyst == null) return;

        // Priority external scouting targets
        Player wirtz = getOrCreatePlayer(8001L, "Florian Wirtz", "Midfielder", "Germany", "2003-05-03", new BigDecimal("140000000"), 2001L);
        Player diogoCosta = getOrCreatePlayer(8002L, "Diogo Costa", "Goalkeeper", "Portugal", "1999-09-19", new BigDecimal("45000000"), 6022L);
        Player gyokeres = getOrCreatePlayer(8003L, "Viktor Gyökeres", "Forward", "Sweden", "1998-06-04", new BigDecimal("75000000"), 6021L);
        Player nicoWilliams = getOrCreatePlayer(8004L, "Nico Williams", "Forward", "Spain", "2002-07-12", new BigDecimal("70000000"), 6023L);
        Player stiller = getOrCreatePlayer(8005L, "Angelo Stiller", "Midfielder", "Germany", "2001-04-04", new BigDecimal("35000000"), 2004L);
        Player schlotterbeck = getOrCreatePlayer(8006L, "Nico Schlotterbeck", "Defender", "Germany", "1999-12-01", new BigDecimal("40000000"), 2002L);
        Player diomande = getOrCreatePlayer(8007L, "Ousmane Diomande", "Defender", "Ivory Coast", "2003-12-04", new BigDecimal("45000000"), 6021L);
        Player verbruggen = getOrCreatePlayer(8008L, "Bart Verbruggen", "Goalkeeper", "Netherlands", "2002-08-18", new BigDecimal("28000000"), 6024L);

        if (reportRepository.count() == 0) {
            saveReport(wirtz, analyst, "9.5", "8.6", "9.4", "9.5", "9.3",
                    "Elite vision, tight-space dribbling, chance creation, Bundesliga proven.",
                    "High transfer fee and strong European competition.",
                    "Generational German playmaker; natural long-term pairing with Musiala.",
                    ScoutingReport.Recommendation.STRONGLY_RECOMMEND, "Leverkusen vs Dortmund", "2026-11-22");

            saveReport(diogoCosta, director, "8.4", "8.6", "8.8", "8.6", "8.6",
                    "Top shot-stopper, composed ball-playing GK, penalty specialist.",
                    "Occasional lapses on high crosses.",
                    "Ideal successor profile when Manuel Neuer retires.",
                    ScoutingReport.Recommendation.STRONGLY_RECOMMEND, "Porto vs Sporting CP", "2026-11-08");

            saveReport(gyokeres, analyst, "8.4", "9.3", "8.7", "8.4", "8.7",
                    "Explosive channel runner, physical dominance, relentless finisher.",
                    "Limited experience in deep low-block Bundesliga games.",
                    "Strong long-term No. 9 succession option behind/after Harry Kane.",
                    ScoutingReport.Recommendation.RECOMMEND, "Sporting CP vs Braga", "2026-10-25");

            saveReport(nicoWilliams, analyst, "8.9", "9.0", "8.0", "8.1", "8.5",
                    "1v1 dribbling threat, blistering pace, stretches wide blocks.",
                    "Final-ball consistency can dip away from home.",
                    "Dynamic wide profile offering direct verticality opposite Olise.",
                    ScoutingReport.Recommendation.RECOMMEND, "Athletic vs Real Madrid", "2026-12-04");

            saveReport(stiller, director, "8.6", "7.5", "8.3", "8.6", "8.2",
                    "Press-resistant deep distributor, high tactical IQ, former Bayern Campus product.",
                    "Modest recovery sprint speed in wide transitions.",
                    "Smart value option to rotate alongside Kimmich and Pavlović.",
                    ScoutingReport.Recommendation.RECOMMEND, "Stuttgart vs Frankfurt", "2026-11-30");

            saveReport(schlotterbeck, analyst, "8.0", "8.4", "8.1", "8.0", "8.1",
                    "Left-footed ball progression, aerial presence, aggressive front-foot defender.",
                    "Occasional mistimed lunges under high line pressure.",
                    "German international left-sided CB who fits Kompany's build-up.",
                    ScoutingReport.Recommendation.RECOMMEND, "Dortmund vs Leipzig", "2026-12-12");

            saveReport(diomande, analyst, "7.8", "8.8", "7.6", "7.8", "8.0",
                    "Exceptional recovery speed, duel dominance, high ceiling at 23.",
                    "Needs polishing in positional discipline during European knockouts.",
                    "High-upside long-term CB candidate to monitor across 2027.",
                    ScoutingReport.Recommendation.RECOMMEND, "Sporting CP vs Benfica", "2026-11-15");

            saveReport(verbruggen, analyst, "7.9", "8.2", "7.8", "7.8", "7.9",
                    "Modern sweeper-keeper, calm under pressure, strong distribution.",
                    "Still gaining top-level Champions League knockout experience.",
                    "Monitor alongside Jonas Urbig for long-term goalkeeper depth.",
                    ScoutingReport.Recommendation.NEUTRAL, "Brighton vs Arsenal", "2026-12-01");

            log.info("✅ Seeded 8 updated scouting reports");
        }

        if (shortlistRepository.count() == 0) {
            saveShortlist("Priority Targets 2027",
                    "Primary first-team targets identified for summer 2027 recruitment.",
                    Shortlist.ShortlistCategory.TRANSFER_TARGETS, director,
                    Set.of(wirtz, nicoWilliams, gyokeres, stiller));

            saveShortlist("Goalkeeper Succession",
                    "Long-term successors tracked ahead of Manuel Neuer's retirement.",
                    Shortlist.ShortlistCategory.WATCH_LIST, director,
                    Set.of(diogoCosta, verbruggen));

            saveShortlist("Defensive Reinforcements",
                    "Ball-playing central defenders for Kompany's high-line system.",
                    Shortlist.ShortlistCategory.TRANSFER_TARGETS, analyst,
                    Set.of(schlotterbeck, diomande));

            Player karl = playerRepository.findBySportmonksId(1035L).orElse(null);
            Player ndiaye = playerRepository.findBySportmonksId(1032L).orElse(null);
            Player bischof = playerRepository.findBySportmonksId(1031L).orElse(null);
            Set<Player> youthPlayers = new java.util.HashSet<>();
            if (karl != null) youthPlayers.add(karl);
            if (ndiaye != null) youthPlayers.add(ndiaye);
            if (bischof != null) youthPlayers.add(bischof);
            if (!youthPlayers.isEmpty()) {
                saveShortlist("High-Potential Youth",
                        "Breakthrough U21 midfielders and campus prospects to monitor.",
                        Shortlist.ShortlistCategory.YOUTH, analyst, youthPlayers);
            }

            log.info("✅ Seeded 4 scouting shortlists");
        }
    }

    private void saveReport(Player player, User scout, String tech, String phys, String ment, String tact,
                            String overall, String strengths, String weaknesses, String notes,
                            ScoutingReport.Recommendation rec, String match, String date) {
        reportRepository.save(ScoutingReport.builder()
                .player(player)
                .createdBy(scout)
                .technicalRating(new BigDecimal(tech))
                .physicalRating(new BigDecimal(phys))
                .mentalRating(new BigDecimal(ment))
                .tacticalRating(new BigDecimal(tact))
                .overallRating(new BigDecimal(overall))
                .strengths(strengths)
                .weaknesses(weaknesses)
                .notes(notes)
                .recommendation(rec)
                .matchObserved(match)
                .observationDate(date)
                .build());
    }

    private void saveShortlist(String name, String description, Shortlist.ShortlistCategory category,
                               User createdBy, Set<Player> players) {
        shortlistRepository.save(Shortlist.builder()
                .name(name)
                .description(description)
                .category(category)
                .createdBy(createdBy)
                .players(players)
                .active(true)
                .build());
    }
}
