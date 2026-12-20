package com.example.data.catalog

import com.example.data.model.Movie
import com.example.data.model.MovieCategories
import com.example.data.model.StreamSource

object CuratedCatalog {

    val featuredHeroMovies: List<Movie> = listOf(
        Movie(
            id = "tears_of_steel",
            title = "Tears of Steel",
            subtitle = "Sci-Fi VFX Epic · Blender Foundation",
            description = "In a dystopian Amsterdam, a group of warriors and scientists gather at the Oude Kerk to stage a crucial event from the past in a desperate attempt to rescue the world from destructive robots.",
            posterUrl = "https://archive.org/services/img/Tears-of-Steel",
            backdropUrl = "https://archive.org/services/img/Tears-of-Steel",
            category = MovieCategories.SCI_FI,
            genres = listOf("Sci-Fi", "Action", "Open Movie"),
            year = 2012,
            durationLabel = "12m",
            ratingLabel = "PG-13",
            sourceLabel = "Blender Open",
            archiveIdentifier = "Tears-of-Steel",
            directSources = listOf(
                StreamSource(
                    label = "HD 720p (Archive)",
                    url = "https://archive.org/download/Tears-of-Steel/tears_of_steel_720p.mp4",
                    quality = "720p"
                ),
                StreamSource(
                    label = "HD Mirror (GCS)",
                    url = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
                    quality = "720p"
                )
            ),
            isFeatured = true,
            isNew = true
        ),
        Movie(
            id = "sintel_open_movie",
            title = "Sintel",
            subtitle = "Fantasy Adventure · Blender Foundation",
            description = "A lonely young woman named Sintel searches the harsh lands for a baby dragon she befriended—facing impossible peril on an unforgettable animated journey.",
            posterUrl = "https://archive.org/services/img/Sintel",
            backdropUrl = "https://archive.org/services/img/Sintel",
            category = MovieCategories.ANIMATION,
            genres = listOf("Animation", "Fantasy", "Adventure"),
            year = 2010,
            durationLabel = "15m",
            ratingLabel = "PG",
            sourceLabel = "Blender Open",
            archiveIdentifier = "Sintel",
            directSources = listOf(
                StreamSource(
                    label = "2K Stereo (Archive)",
                    url = "https://archive.org/download/Sintel/sintel-2048-stereo.mp4",
                    quality = "1080p"
                ),
                StreamSource(
                    label = "HD Mirror (GCS)",
                    url = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
                    quality = "720p"
                )
            ),
            isFeatured = true,
            isNew = true
        ),
        Movie(
            id = "big_buck_bunny",
            title = "Big Buck Bunny",
            subtitle = "3D Comedy Short · Blender Foundation",
            description = "A giant, gentle rabbit tries to enjoy a sunny morning in the forest, until three mischievous rodents push his patience past the breaking point.",
            posterUrl = "https://archive.org/services/img/BigBuckBunny_124",
            backdropUrl = "https://archive.org/services/img/BigBuckBunny_124",
            category = MovieCategories.ANIMATION,
            genres = listOf("Animation", "Comedy", "Family"),
            year = 2008,
            durationLabel = "10m",
            ratingLabel = "G",
            sourceLabel = "Blender Open",
            archiveIdentifier = "BigBuckBunny_124",
            directSources = listOf(
                StreamSource(
                    label = "HD 720p (Archive)",
                    url = "https://archive.org/download/BigBuckBunny_124/Content/big_buck_bunny_720p_surround.mp4",
                    quality = "720p"
                ),
                StreamSource(
                    label = "HD Mirror (GCS)",
                    url = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                    quality = "720p"
                )
            ),
            isFeatured = true,
            isNew = true
        )
    )

    val allCuratedMovies: List<Movie> = featuredHeroMovies + listOf(
        // Modern Open-Source & Sample Cinema
        Movie(
            id = "elephants_dream",
            title = "Elephants Dream",
            subtitle = "Surreal Sci-Fi · Blender Foundation",
            description = "Two strange characters explore a colossal, ever-changing mechanical machine governed by conflicting visions of reality.",
            posterUrl = "https://archive.org/services/img/ElephantsDream",
            backdropUrl = "https://archive.org/services/img/ElephantsDream",
            category = MovieCategories.SCI_FI,
            genres = listOf("Sci-Fi", "Animation", "Open Movie"),
            year = 2006,
            durationLabel = "11m",
            ratingLabel = "PG",
            sourceLabel = "Blender Open",
            archiveIdentifier = "ElephantsDream",
            directSources = listOf(
                StreamSource(
                    label = "Standard (Archive)",
                    url = "https://archive.org/download/ElephantsDream/ed_1024_512kb.mp4",
                    quality = "480p"
                ),
                StreamSource(
                    label = "HD Mirror (GCS)",
                    url = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                    quality = "720p"
                )
            ),
            isNew = true
        ),
        Movie(
            id = "for_bigger_blazes",
            title = "For Bigger Blazes",
            subtitle = "Action Showcase · Open Sample",
            description = "A high-energy, flame-drenched short film built for crisp widescreen streaming demos and fast mobile playback.",
            posterUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerBlazes.jpg",
            backdropUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerBlazes.jpg",
            category = MovieCategories.NEW_OPEN,
            genres = listOf("Action", "Short", "HD"),
            year = 2021,
            durationLabel = "15s",
            ratingLabel = "PG",
            sourceLabel = "Google Sample",
            directSources = listOf(
                StreamSource(
                    label = "HD Stream (GCS)",
                    url = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                    quality = "720p"
                )
            ),
            isNew = true
        ),
        Movie(
            id = "for_bigger_escapes",
            title = "For Bigger Escapes",
            subtitle = "Adventure Showcase · Open Sample",
            description = "Fast-paced outdoor escapade reel designed to test smooth instant-start streaming on mobile screens.",
            posterUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerEscapes.jpg",
            backdropUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerEscapes.jpg",
            category = MovieCategories.NEW_OPEN,
            genres = listOf("Adventure", "Short", "HD"),
            year = 2021,
            durationLabel = "15s",
            ratingLabel = "G",
            sourceLabel = "Google Sample",
            directSources = listOf(
                StreamSource(
                    label = "HD Stream (GCS)",
                    url = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
                    quality = "720p"
                )
            ),
            isNew = true
        ),
        Movie(
            id = "subaru_outback_adventure",
            title = "Backroads Adventure",
            subtitle = "Outdoor Cinema · Open Sample",
            description = "Scenic off-road journey across misty trails and rugged hills showcasing vibrant mobile video rendering.",
            posterUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/SubaruOutbackOnStreetAndDirt.jpg",
            backdropUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/SubaruOutbackOnStreetAndDirt.jpg",
            category = MovieCategories.NEW_OPEN,
            genres = listOf("Adventure", "Documentary"),
            year = 2020,
            durationLabel = "1m",
            ratingLabel = "G",
            sourceLabel = "Google Sample",
            directSources = listOf(
                StreamSource(
                    label = "HD Stream (GCS)",
                    url = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackOnStreetAndDirt.mp4",
                    quality = "720p"
                )
            ),
            isNew = true
        ),
        // Horror & Thriller Classics (Archive.org real full-length movies)
        Movie(
            id = "night_of_the_living_dead",
            title = "Night of the Living Dead",
            subtitle = "Directed by George A. Romero",
            description = "A ragtag group of Pennsylvanians barricade themselves in an old farmhouse to remain safe from a bloodthirsty horde of flesh-eating ghouls.",
            posterUrl = "https://archive.org/services/img/night_of_the_living_dead",
            backdropUrl = "https://archive.org/services/img/night_of_the_living_dead",
            category = MovieCategories.HORROR,
            genres = listOf("Horror", "Thriller", "Classic"),
            year = 1968,
            durationLabel = "1h 36m",
            ratingLabel = "R",
            sourceLabel = "Archive.org",
            archiveIdentifier = "night_of_the_living_dead"
        ),
        Movie(
            id = "house_on_haunted_hill",
            title = "House on Haunted Hill",
            subtitle = "Starring Vincent Price",
            description = "An eccentric millionaire invites five strangers to spend a single night inside a supposedly haunted mansion—offering $10,000 each to whoever survives.",
            posterUrl = "https://archive.org/services/img/house_on_haunted_hill_ipod",
            backdropUrl = "https://archive.org/services/img/house_on_haunted_hill_ipod",
            category = MovieCategories.HORROR,
            genres = listOf("Horror", "Mystery", "Classic"),
            year = 1959,
            durationLabel = "1h 15m",
            ratingLabel = "PG-13",
            sourceLabel = "Archive.org",
            archiveIdentifier = "house_on_haunted_hill_ipod"
        ),
        Movie(
            id = "carnival_of_souls",
            title = "Carnival of Souls",
            subtitle = "Directed by Herk Harvey",
            description = "After a traumatic car accident, a young church organist moves to a new city and finds herself drawn to a ghostly abandoned pavilion.",
            posterUrl = "https://archive.org/services/img/CarnivalofSouls",
            backdropUrl = "https://archive.org/services/img/CarnivalofSouls",
            category = MovieCategories.HORROR,
            genres = listOf("Horror", "Psychological", "Thriller"),
            year = 1962,
            durationLabel = "1h 18m",
            ratingLabel = "PG-13",
            sourceLabel = "Archive.org",
            archiveIdentifier = "CarnivalofSouls"
        ),
        Movie(
            id = "little_shop_of_horrors_1960",
            title = "The Little Shop of Horrors",
            subtitle = "Directed by Roger Corman",
            description = "A clumsy flower-shop assistant accidentally breeds a bizarre talking plant with an insatiable appetite for human blood.",
            posterUrl = "https://archive.org/services/img/TheLittleShopOfHorrors1960",
            backdropUrl = "https://archive.org/services/img/TheLittleShopOfHorrors1960",
            category = MovieCategories.HORROR,
            genres = listOf("Horror", "Comedy", "Cult"),
            year = 1960,
            durationLabel = "1h 12m",
            ratingLabel = "PG",
            sourceLabel = "Archive.org",
            archiveIdentifier = "TheLittleShopOfHorrors1960"
        ),
        Movie(
            id = "nosferatu_1922",
            title = "Nosferatu",
            subtitle = "Directed by F. W. Murnau",
            description = "The haunting silent-era vampire masterpiece follows Count Orlok as he casts a terrifying shadow over a young real estate agent and his bride.",
            posterUrl = "https://archive.org/services/img/nosferatu_1922",
            backdropUrl = "https://archive.org/services/img/nosferatu_1922",
            category = MovieCategories.HORROR,
            genres = listOf("Horror", "Silent", "Classic"),
            year = 1922,
            durationLabel = "1h 34m",
            ratingLabel = "PG",
            sourceLabel = "Archive.org",
            archiveIdentifier = "nosferatu_1922"
        ),
        Movie(
            id = "phantom_of_the_opera_1925",
            title = "The Phantom of the Opera",
            subtitle = "Starring Lon Chaney",
            description = "A masked composer lurking deep beneath the Paris Opera House becomes dangerously obsessed with turning a young chorus singer into a star.",
            posterUrl = "https://archive.org/services/img/ThePhantomoftheOpera",
            backdropUrl = "https://archive.org/services/img/ThePhantomoftheOpera",
            category = MovieCategories.HORROR,
            genres = listOf("Horror", "Drama", "Classic"),
            year = 1925,
            durationLabel = "1h 33m",
            ratingLabel = "PG",
            sourceLabel = "Archive.org",
            archiveIdentifier = "ThePhantomoftheOpera"
        ),
        // Sci-Fi
        Movie(
            id = "plan_9_from_outer_space",
            title = "Plan 9 from Outer Space",
            subtitle = "Directed by Ed Wood",
            description = "Aliens launch an unforgettable scheme to resurrect Earth's dead in a bid to stop humanity from building a devastating weapon.",
            posterUrl = "https://archive.org/services/img/Plan_9_from_Outer_Space_1959",
            backdropUrl = "https://archive.org/services/img/Plan_9_from_Outer_Space_1959",
            category = MovieCategories.SCI_FI,
            genres = listOf("Sci-Fi", "Horror", "Cult"),
            year = 1957,
            durationLabel = "1h 19m",
            ratingLabel = "PG",
            sourceLabel = "Archive.org",
            archiveIdentifier = "Plan_9_from_Outer_Space_1959"
        ),
        Movie(
            id = "the_brain_that_wouldnt_die",
            title = "The Brain That Wouldn't Die",
            subtitle = "Sci-Fi Cult Thriller",
            description = "A ruthless surgeon keeps his fiancée's severed head alive in a laboratory tray while desperately hunting for a new body.",
            posterUrl = "https://archive.org/services/img/the_brain_that_wouldnt_die",
            backdropUrl = "https://archive.org/services/img/the_brain_that_wouldnt_die",
            category = MovieCategories.SCI_FI,
            genres = listOf("Sci-Fi", "Horror", "Thriller"),
            year = 1962,
            durationLabel = "1h 22m",
            ratingLabel = "PG-13",
            sourceLabel = "Archive.org",
            archiveIdentifier = "the_brain_that_wouldnt_die"
        ),
        Movie(
            id = "santa_claus_conquers_martians",
            title = "Santa Claus Conquers the Martians",
            subtitle = "Retro Space Comedy",
            description = "Worried that their children are losing imagination, Martians abduct Santa Claus from Earth to bring joy back to Mars.",
            posterUrl = "https://archive.org/services/img/santa_claus_conquers_the_martians",
            backdropUrl = "https://archive.org/services/img/santa_claus_conquers_the_martians",
            category = MovieCategories.SCI_FI,
            genres = listOf("Sci-Fi", "Comedy", "Family"),
            year = 1964,
            durationLabel = "1h 21m",
            ratingLabel = "G",
            sourceLabel = "Archive.org",
            archiveIdentifier = "santa_claus_conquers_the_martians"
        ),
        // Noir & Mystery
        Movie(
            id = "charade_1963",
            title = "Charade",
            subtitle = "Cary Grant & Audrey Hepburn",
            description = "Romance, espionage, and razor-sharp wit collide in Paris when a widow realizes several men are after a hidden fortune her husband stole.",
            posterUrl = "https://archive.org/services/img/Charade1963",
            backdropUrl = "https://archive.org/services/img/Charade1963",
            category = MovieCategories.NOIR,
            genres = listOf("Mystery", "Thriller", "Romance"),
            year = 1963,
            durationLabel = "1h 53m",
            ratingLabel = "PG",
            sourceLabel = "Archive.org",
            archiveIdentifier = "Charade1963"
        ),
        Movie(
            id = "doa_1949",
            title = "D.O.A.",
            subtitle = "Directed by Rudolph Maté",
            description = "Given a slow-acting poison with no cure, a small-town accountant races against the clock to solve his own murder.",
            posterUrl = "https://archive.org/services/img/DOA_1949",
            backdropUrl = "https://archive.org/services/img/DOA_1949",
            category = MovieCategories.NOIR,
            genres = listOf("Noir", "Crime", "Thriller"),
            year = 1949,
            durationLabel = "1h 23m",
            ratingLabel = "PG-13",
            sourceLabel = "Archive.org",
            archiveIdentifier = "DOA_1949"
        ),
        Movie(
            id = "detour_1945",
            title = "Detour",
            subtitle = "Classic Film Noir",
            description = "A down-on-his-luck nightclub pianist hitchhiking west gets pulled into a deadly spiral of mistaken identity and fate.",
            posterUrl = "https://archive.org/services/img/Detour",
            backdropUrl = "https://archive.org/services/img/Detour",
            category = MovieCategories.NOIR,
            genres = listOf("Noir", "Drama", "Crime"),
            year = 1945,
            durationLabel = "1h 07m",
            ratingLabel = "PG",
            sourceLabel = "Archive.org",
            archiveIdentifier = "Detour"
        ),
        Movie(
            id = "sherlock_woman_in_green",
            title = "The Woman in Green",
            subtitle = "Sherlock Holmes Mystery",
            description = "Sherlock Holmes and Dr. Watson investigate a chilling series of London crimes pointing toward a master criminal's hypnotic trap.",
            posterUrl = "https://archive.org/services/img/the_woman_in_green",
            backdropUrl = "https://archive.org/services/img/the_woman_in_green",
            category = MovieCategories.NOIR,
            genres = listOf("Mystery", "Crime", "Classic"),
            year = 1945,
            durationLabel = "1h 08m",
            ratingLabel = "PG",
            sourceLabel = "Archive.org",
            archiveIdentifier = "the_woman_in_green"
        ),
        // Comedy
        Movie(
            id = "his_girl_friday",
            title = "His Girl Friday",
            subtitle = "Cary Grant & Rosalind Russell",
            description = "A fast-talking newspaper editor tries every outrageous trick in the book to keep his ace reporter—and ex-wife—from remarrying.",
            posterUrl = "https://archive.org/services/img/his_girl_friday",
            backdropUrl = "https://archive.org/services/img/his_girl_friday",
            category = MovieCategories.COMEDY,
            genres = listOf("Comedy", "Romance", "Classic"),
            year = 1940,
            durationLabel = "1h 32m",
            ratingLabel = "PG",
            sourceLabel = "Archive.org",
            archiveIdentifier = "his_girl_friday"
        ),
        Movie(
            id = "the_general_1926",
            title = "The General",
            subtitle = "Starring Buster Keaton",
            description = "Packed with breathtaking practical stunts, a train engineer relentlessly chases down enemy spies who stole both his locomotive and his sweetheart.",
            posterUrl = "https://archive.org/services/img/TheGeneralBusterKeaton",
            backdropUrl = "https://archive.org/services/img/TheGeneralBusterKeaton",
            category = MovieCategories.COMEDY,
            genres = listOf("Comedy", "Action", "Adventure"),
            year = 1926,
            durationLabel = "1h 18m",
            ratingLabel = "G",
            sourceLabel = "Archive.org",
            archiveIdentifier = "TheGeneralBusterKeaton"
        ),
        // Animation
        Movie(
            id = "gullivers_travels_1939",
            title = "Gulliver's Travels",
            subtitle = "Fleischer Studios Feature",
            description = "Shipwrecked on the island of Lilliput, Lemuel Gulliver must bring peace between two feuding miniature kingdoms.",
            posterUrl = "https://archive.org/services/img/gullivers_travels_1939",
            backdropUrl = "https://archive.org/services/img/gullivers_travels_1939",
            category = MovieCategories.ANIMATION,
            genres = listOf("Animation", "Adventure", "Family"),
            year = 1939,
            durationLabel = "1h 16m",
            ratingLabel = "G",
            sourceLabel = "Archive.org",
            archiveIdentifier = "gullivers_travels_1939"
        ),
        Movie(
            id = "popeye_sindbad",
            title = "Popeye Meets Sindbad",
            subtitle = "Classic Technicolor Short",
            description = "Popeye the Sailor sails into treacherous waters to rescue Olive Oyl from the boastful giant Sindbad.",
            posterUrl = "https://archive.org/services/img/Popeye_the_Sailor_Meets_Sindbad_the_Sailor",
            backdropUrl = "https://archive.org/services/img/Popeye_the_Sailor_Meets_Sindbad_the_Sailor",
            category = MovieCategories.ANIMATION,
            genres = listOf("Animation", "Comedy", "Adventure"),
            year = 1936,
            durationLabel = "16m",
            ratingLabel = "G",
            sourceLabel = "Archive.org",
            archiveIdentifier = "Popeye_the_Sailor_Meets_Sindbad_the_Sailor"
        ),
        // Western & Action
        Movie(
            id = "mclintock_1963",
            title = "McLintock!",
            subtitle = "Starring John Wayne",
            description = "A wealthy cattle baron juggles feuding ranchers, rowdy town politics, and the sudden return of his fiery estranged wife.",
            posterUrl = "https://archive.org/services/img/McLintock_1963",
            backdropUrl = "https://archive.org/services/img/McLintock_1963",
            category = MovieCategories.WESTERN,
            genres = listOf("Western", "Comedy", "Action"),
            year = 1963,
            durationLabel = "2h 07m",
            ratingLabel = "PG",
            sourceLabel = "Archive.org",
            archiveIdentifier = "McLintock_1963"
        ),
        Movie(
            id = "angel_and_the_badman",
            title = "Angel and the Badman",
            subtitle = "John Wayne Classic Western",
            description = "Wounded out in the desert, a notorious gunslinger is nursed back to health by a Quaker family whose kindness tests his old life.",
            posterUrl = "https://archive.org/services/img/Angel_and_the_Badman",
            backdropUrl = "https://archive.org/services/img/Angel_and_the_Badman",
            category = MovieCategories.WESTERN,
            genres = listOf("Western", "Drama", "Classic"),
            year = 1947,
            durationLabel = "1h 40m",
            ratingLabel = "PG",
            sourceLabel = "Archive.org",
            archiveIdentifier = "Angel_and_the_Badman"
        )
    )
}
