package com.example.data.seed

import com.example.data.local.QuranParaEntity
import com.example.data.local.SubjectEntity
import com.example.data.model.ChapterItem
import com.example.data.model.RoadmapPhase
import com.example.data.model.StrategyTip
import com.example.data.model.SubjectTag
import org.json.JSONArray
import org.json.JSONObject

object InitialDataSeeder {

    const val MANTIQ_SUBJECT_ID = "s1_mantiq_usul"

    fun defaultSubjects(): List<SubjectEntity> = listOf(
        SubjectEntity(
            id = "w1_hedayatun_nahu",
            orderIndex = 1,
            nameBn = "হেদায়াতুন নাহু",
            guideBookBn = "সহায়িকা: তাফহীমুন নাহু",
            categoryBadgeBn = "দুর্বল (W1)",
            priorityGroup = "WEAK",
            strategyBn = "সকালের ফ্রেশ মাথায় কায়দা বুঝে ইবারত ও তারকীব প্র্যাকটিস; কুরআনের চেনা আয়াতের সাথে মিলিয়ে মনে রাখা।",
            progressPercent = 0,
            statusTag = SubjectTag.RED.code,
            mantiqPagesRead = 0,
            chaptersJson = encodeChapters(
                listOf(
                    ChapterItem("w1_c1", "মুকাদ্দিমা ও মুরাব-মাবনী", false, SubjectTag.YELLOW),
                    ChapterItem("w1_c2", "মারফূআত (ফায়েল, নায়েবে ফায়েল, মুবতাদা-খবর)", false, SubjectTag.RED),
                    ChapterItem("w1_c3", "মানসূবাত (মাফঊলে বিহী, হাল, তাময়ীয)", false, SubjectTag.RED),
                    ChapterItem("w1_c4", "মাজরূরাত, তাওয়াবে ও আমেলসমূহ", false, SubjectTag.RED),
                    ChapterItem("w1_c5", "বিগত ৫ বছরের ইবারত ও তারকীব সমাধান", false, SubjectTag.RED)
                )
            )
        ),
        SubjectEntity(
            id = "w2_nuzhatut_tarf",
            orderIndex = 2,
            nameBn = "নুজহাতুত তারফ ফি ফান্নিস সারফ",
            guideBookBn = "সহায়িকা: মায়মুনুল হারফ",
            categoryBadgeBn = "দুর্বল (W2)",
            priorityGroup = "WEAK",
            strategyBn = "সীগাহ, বাব ও তা'লীলের নিয়ম লিখে লিখে আয়ত্ত করা।",
            progressPercent = 0,
            statusTag = SubjectTag.RED.code,
            mantiqPagesRead = 0,
            chaptersJson = encodeChapters(
                listOf(
                    ChapterItem("w2_c1", "সুলাসী মুজাররাদ ও মাযীদ ফীহ-এর বাবসমূহ", false, SubjectTag.YELLOW),
                    ChapterItem("w2_c2", "হাপ্ত আকসাম ও তা'লীলের কায়দা", false, SubjectTag.RED),
                    ChapterItem("w2_c3", "ইদগাম, ইবদাল ও খাছিয়্যাতে আবওয়াব", false, SubjectTag.RED),
                    ChapterItem("w2_c4", "বিগত ৫ বছরের সীগাহ ও তা'লীল বোর্ড প্রশ্ন", false, SubjectTag.RED)
                )
            )
        ),
        SubjectEntity(
            id = "w3_nurul_izah",
            orderIndex = 3,
            nameBn = "নূরুল ঈযাহ",
            guideBookBn = "সহায়িকা: মুঈনুল ইযাহ",
            categoryBadgeBn = "দুর্বল (W3)",
            priorityGroup = "WEAK",
            strategyBn = "প্রতি অধ্যায়ে ফরজ, ওয়াজিব, সুন্নত, মুফসিদাত—এভাবে চার্ট বানিয়ে পড়া ও নামাজ-ওযুর সময় কল্পনা করা।",
            progressPercent = 0,
            statusTag = SubjectTag.RED.code,
            mantiqPagesRead = 0,
            chaptersJson = encodeChapters(
                listOf(
                    ChapterItem("w3_c1", "কিতাবুত তাহারাত (ওযু, গোসল, তায়াম্মুম, নাজাসাত)", false, SubjectTag.YELLOW),
                    ChapterItem("w3_c2", "কিতাবুস সালাত (শর্ত, ফরজ, ওয়াজিব, মুফসিদাত, সাহু সিজদা)", false, SubjectTag.RED),
                    ChapterItem("w3_c3", "জুমআ, ঈদাইন, জানাযা ও কসর নামাজ", false, SubjectTag.RED),
                    ChapterItem("w3_c4", "কিতাবুস সওম ও যাকাত (বিগত ৫ বছরের মাসআলা)", false, SubjectTag.RED)
                )
            )
        ),
        SubjectEntity(
            id = "w4_sirate_khatamul_ambiya",
            orderIndex = 4,
            nameBn = "সীরাতে খাতামুল আম্বিয়া",
            guideBookBn = "মূল কিতাব ও হিজরি টাইমলাইন",
            categoryBadgeBn = "দুর্বল (W4)",
            priorityGroup = "WEAK",
            strategyBn = "গল্পের মতো পড়া; হিজরি সন অনুযায়ী এক পাতায় টাইমলাইন বানিয়ে সাল ও যুদ্ধের নাম হাইলাইট করা।",
            progressPercent = 0,
            statusTag = SubjectTag.RED.code,
            mantiqPagesRead = 0,
            chaptersJson = encodeChapters(
                listOf(
                    ChapterItem("w4_c1", "মক্কী জীবন (জন্ম, নবুওয়াত, দাওয়াত, মিরাজ ও হিজরত)", false, SubjectTag.YELLOW),
                    ChapterItem("w4_c2", "মাদানী জীবন (১–৫ হিজরি: বদর, উহুদ, খন্দক)", false, SubjectTag.RED),
                    ChapterItem("w4_c3", "হুদাইবিয়া, খায়বার, মক্কা বিজয় ও হুনাইন", false, SubjectTag.RED),
                    ChapterItem("w4_c4", "তাবুক, বিদায় হজ্জ, ওফাত ও হিজরি সন চার্ট", false, SubjectTag.RED)
                )
            )
        ),
        SubjectEntity(
            id = MANTIQ_SUBJECT_ID,
            orderIndex = 5,
            nameBn = "তাইসীরুল মানতিক + মাবাদিউল উসুল",
            guideBookBn = "মোট ৫০ ছোট পৃষ্ঠা (টার্গেট ৩–৪ পৃষ্ঠা/দিন)",
            categoryBadgeBn = "শর্ট/মাঝারি (S1)",
            priorityGroup = "SHORT",
            strategyBn = "পরিভাষা (তারীফ) ও প্রকারভেদ ফাইনম্যান টেকনিকে নিজেকে বোঝানো। প্রথম ১৫ দিনে (৮–২২ ডিসে.) ৫০ পৃষ্ঠা ১০০% শেষ।",
            progressPercent = 0,
            statusTag = SubjectTag.YELLOW.code,
            mantiqPagesRead = 0,
            chaptersJson = encodeChapters(
                listOf(
                    ChapterItem("s1_c1", "তাইসীরুল মানতিক — তাসাউউর, তাসদীক, দালালাত ও কুল্লিয়্যাতে খামসা", false, SubjectTag.YELLOW),
                    ChapterItem("s1_c2", "তাইসীরুল মানতিক — কাজিয়্যাহ, তানাকুজ, আকস ও কিয়াস", false, SubjectTag.RED),
                    ChapterItem("s1_c3", "মাবাদিউল উসুল — কিতাব, সুন্নাহ, ইজমা ও কিয়াসের মূলনীতি", false, SubjectTag.YELLOW),
                    ChapterItem("s1_c4", "মাবাদিউল উসুল — আম-খাস, মুশতারাক ও হুকমে শরয়ী", false, SubjectTag.RED)
                )
            )
        ),
        SubjectEntity(
            id = "s2_al_irshad_4",
            orderIndex = 6,
            nameBn = "আল ইরশাদ ৪",
            guideBookBn = "আরবি সাহিত্য ও অনুবাদ",
            categoryBadgeBn = "সহজ (S2)",
            priorityGroup = "EASY",
            strategyBn = "আরবি ইবারতের অনুবাদ ও শব্দার্থ রিভিশন।",
            progressPercent = 0,
            statusTag = SubjectTag.GREEN.code,
            mantiqPagesRead = 0,
            chaptersJson = encodeChapters(
                listOf(
                    ChapterItem("s2_c1", "প্রথমার্ধের গদ্য ও শব্দার্থ রিভিশন", false, SubjectTag.GREEN),
                    ChapterItem("s2_c2", "দ্বিতীয়ার্ধের গদ্য ও আরবি-বাংলা অনুবাদ", false, SubjectTag.YELLOW),
                    ChapterItem("s2_c3", "বোর্ডের গুরুত্বপূর্ণ প্রশ্নোত্তর ও তাহকীক", false, SubjectTag.YELLOW)
                )
            )
        ),
        SubjectEntity(
            id = "s3_al_adab_ar_rashid",
            orderIndex = 7,
            nameBn = "আল আদাব আর রশীদ",
            guideBookBn = "আদাব ও নৈতিক পাঠ",
            categoryBadgeBn = "সহজ (S3)",
            priorityGroup = "EASY",
            strategyBn = "দ্রুত রিডিং ও গুরুত্বপূর্ণ প্রশ্নোত্তর দাগিয়ে পড়া।",
            progressPercent = 0,
            statusTag = SubjectTag.GREEN.code,
            mantiqPagesRead = 0,
            chaptersJson = encodeChapters(
                listOf(
                    ChapterItem("s3_c1", "প্রথম অংশ দ্রুত রিডিং ও দাগানো পয়েন্ট", false, SubjectTag.GREEN),
                    ChapterItem("s3_c2", "দ্বিতীয় অংশ ও গুরুত্বপূর্ণ প্রশ্নোত্তর", false, SubjectTag.YELLOW)
                )
            )
        ),
        SubjectEntity(
            id = "s4_quran_majid",
            orderIndex = 8,
            nameBn = "কুরআন মাজীদ",
            guideBookBn = "হাফেজ প্লাস পয়েন্ট • ১.৫ খতম রমজান দোর",
            categoryBadgeBn = "প্লাস পয়েন্ট (S4)",
            priorityGroup = "PLUS",
            strategyBn = "আলাদা পরীক্ষার চাপ নেই; রমজানের ১.৫ খতম দোর দিলেই বোর্ড ও রমজান দুটোই কভার।",
            progressPercent = 50,
            statusTag = SubjectTag.GREEN.code,
            mantiqPagesRead = 0,
            chaptersJson = encodeChapters(
                listOf(
                    ChapterItem("s4_c1", "প্রথম খতম: পারা ১–১৫ (৮–২২ ডিসে.)", false, SubjectTag.GREEN),
                    ChapterItem("s4_c2", "প্রথম খতম: পারা ১৬–২৪ (২৩–৩১ ডিসে.)", false, SubjectTag.GREEN),
                    ChapterItem("s4_c3", "প্রথম খতম: পারা ২৫–৩০ (১–৬ জানু.)", false, SubjectTag.GREEN),
                    ChapterItem("s4_c4", "০.৫ খতম পলিশ: দুর্বল পারা ও মুতাশাবিহাত (৭–১৯ জানু.)", false, SubjectTag.YELLOW)
                )
            )
        )
    )

    fun defaultQuranParas(): List<QuranParaEntity> = (1..30).map { num ->
        QuranParaEntity(
            paraNumber = num,
            initialCompleted = false,
            initialDateIso = null,
            rev1Done = false,
            rev3Done = false,
            rev7Done = false,
            rev21Done = false,
            isWeakPara = false,
            mutashabihatNote = ""
        )
    }

    val roadmapPhases: List<RoadmapPhase> = listOf(
        RoadmapPhase(
            id = "phase_0",
            badgeBn = "ফেজ ০ • সেটআপ",
            titleBn = "সিলেবাস ম্যাপিং ও কালার ট্যাগিং",
            dateRangeBn = "৭ ডিসেম্বর ২০২৬ (রাত)",
            bulletsBn = listOf(
                "৮টি কিতাবের সব অধ্যায় লাল (পারি না), হলুদ (মোটামুটি) ও সবুজ (পারি) ট্যাগ করো।",
                "কুরআনের ৩০ পারার অটো শিডিউল বসিয়ে নাও (৮ ডিসে. – ৬ জানু.)।"
            )
        ),
        RoadmapPhase(
            id = "phase_1a",
            badgeBn = "ফেজ ১A • ১৫ দিন",
            titleBn = "মানতিক-উসুল ১০০% + দুর্বল কিতাব ৬০%",
            dateRangeBn = "৮ ডিসে. – ২২ ডিসে. ২০২৬",
            bulletsBn = listOf(
                "তাইসীরুল মানতিক + মাবাদিউল উসুল (মোট ৫০ ছোট পৃষ্ঠা) প্রতিদিন ৩–৪ পৃষ্ঠা করে ১০০% শেষ।",
                "৪টি দুর্বল কিতাবের ৬০% সম্পন্ন (বিগত ৫ বছরের বোর্ড প্রশ্নকে আগে অগ্রাধিকার দাও)।",
                "কুরআন দোর পারা ১–১৫ সম্পন্ন + ১-৩-৭-২১ রিভিশন চালু।"
            )
        ),
        RoadmapPhase(
            id = "phase_1b",
            badgeBn = "ফেজ ১B • ৯ দিন",
            titleBn = "সব কিতাব ১০০% কভার (পাস ১ শেষ)",
            dateRangeBn = "২৩ ডিসে. – ৩১ ডিসে. ২০২৬",
            bulletsBn = listOf(
                "৪টি দুর্বল কিতাবের বাকি ৪০% শেষ করে ১০০%-এ পৌঁছানো।",
                "আল ইরশাদ ৪ এবং আল আদাব আর রশীদ ১০০% শেষ (রাতের রোটেশন অটো সুইচ হবে)।",
                "কুরআন দোর পারা ১৬–২৪ সম্পন্ন।"
            )
        ),
        RoadmapPhase(
            id = "phase_2",
            badgeBn = "ফেজ ২ • ১২ দিন",
            titleBn = "ফুল রিভিশন ও বিগত ৫ বছরের বোর্ড প্রশ্ন",
            dateRangeBn = "১ জানু. – ১২ জানু. ২০২৭",
            bulletsBn = listOf(
                "প্রতি কিতাবে ১.৫ দিন ফুল রিভিশন + ঘড়ি ধরে বিগত ৫ বছরের এদারা বোর্ড প্রশ্ন সমাধান।",
                "বিশেষ ফোকাস: নাহু/সরফের ইবারত ও তা'লীল, নূরুল ঈযাহর মাসআলা।",
                "৬ জানুয়ারির মধ্যে পারা ২৫–৩০ শেষ (১ম ফুল খতম ডান!), এরপর দুর্বল পারা ও মুতাশাবিহাত শুরু।"
            )
        ),
        RoadmapPhase(
            id = "phase_3",
            badgeBn = "ফেজ ৩ • ৭ দিন",
            titleBn = "ফাইনাল অ্যাটাক ও মডেল টেস্ট",
            dateRangeBn = "১৩ জানু. – ১৯ জানু. ২০২৭",
            bulletsBn = listOf(
                "১৩–১৬ জানু.: Error খাতা ফুল রিভিশন + দুর্বল কিতাবের টাইমড মডেল টেস্ট।",
                "১৭–১৯ জানু.: ২০ জানুয়ারির প্রথম পরীক্ষার টার্গেটেড ফাইনাল প্রস্তুতি।",
                "দুর্বল পারা ও মুতাশাবিহাত ফাইনাল পলিশ (১.৫ খতম লক্ষ্য পূরণ)।"
            )
        )
    )

    val masterStrategies: List<StrategyTip> = listOf(
        StrategyTip(
            id = "tip_1_srs",
            numberBn = "১",
            titleBn = "১-৩-৭-২১ নিয়ম (Spaced Repetition)",
            subtitleBn = "ভুলে যাওয়ার ঠিক আগেই মস্তিষ্ককে ঝালাই করা",
            pointsBn = listOf(
                "আজ যে পারা দোর দিলে বা যে কায়দা/মাসআলা পড়লে, ঠিক ১ দিন, ৩ দিন, ৭ দিন এবং ২১ দিন পর তা দ্রুত দেখে নাও।",
                "কুরআন ও কিতাব উভয়ের ক্ষেত্রেই এই ৪ ধাপ পার হলে পড়া দীর্ঘমেয়াদি স্মৃতিতে (Long-Term Memory) স্থায়ী হয়ে যায়।",
                "হোম স্ক্রিনের 'আজকের ১-৩-৭-২১ অ্যালার্ট' থেকে প্রতিদিন ১০ মিনিটেই ডিউ রিভিশন সেরে ফেলো।"
            )
        ),
        StrategyTip(
            id = "tip_2_feynman",
            numberBn = "২",
            titleBn = "ফাইনম্যান টেকনিক (নিজেকে শিক্ষক বানানো)",
            subtitleBn = "মানতিক, উসুল ও নাহু সহজে আয়ত্ত করার সেরা অস্ত্র",
            pointsBn = listOf(
                "একটি তারীফ (পরিভাষা) বা কায়দা পড়ার পর বই বন্ধ করে এমনভাবে সহজ বাংলায় মুখে মুখে বোঝাও যেন একজন নতুন ছাত্রকে পড়াচ্ছ।",
                "যে জায়গায় আটকে যাবে, ঠিক সেখানেই দুর্বলতা লুকিয়ে আছে—আবার বই দেখে সেটা পরিষ্কার করে নাও।"
            )
        ),
        StrategyTip(
            id = "tip_3_blurting",
            numberBn = "৩",
            titleBn = "ব্লার্টিং / Active Recall (বই বন্ধ করে মনে করা)",
            subtitleBn = "রাত ৯:০০–৯:৩০ এর গেম-চেঞ্জার অভ্যাস",
            pointsBn = listOf(
                "শুধু চোখ বুলিয়ে পড়লে মনে হয় সব পারি, কিন্তু পরীক্ষার হলে লেখা আসে না।",
                "প্রতিদিন রাতের ব্লকের শেষ ৩০ মিনিটে বই বন্ধ করে সারা দিনের মূল কায়দা, তা'লীল বা মাসআলা সাদা কাগজে না দেখে লেখো।",
                "যেগুলো ভুল হলো বা মনে পড়ল না, সাথে সাথে Error খাতায় টুকে রাখো।"
            )
        ),
        StrategyTip(
            id = "tip_4_reverse",
            numberBn = "৪",
            titleBn = "রিভার্স ইঞ্জিনিয়ারিং (আগে বোর্ড প্রশ্ন, পরে বই)",
            subtitleBn = "আযাদ দ্বীনি এদারা বোর্ডে সর্বোচ্চ নম্বরের কৌশল",
            pointsBn = listOf(
                "যেকোনো দুর্বল কিতাবের অধ্যায় শুরু করার আগে বিগত ৫ বছরের বোর্ড প্রশ্ন দেখে নাও।",
                "এতে মস্তিষ্ক আগে থেকেই জেনে যাবে কোন ইবারত, কোন তারকীব বা কোন মাসআলা পরীক্ষায় বারবার আসে—ফলে পড়া হবে শানিত ও সময় সাশ্রয়ী।"
            )
        ),
        StrategyTip(
            id = "tip_5_twopass",
            numberBn = "৫",
            titleBn = "টু-পাস (Two-Pass) রুল",
            subtitleBn = "ডিসেম্বরে গতি, জানুয়ারিতে ঢালাই",
            pointsBn = listOf(
                "Pass 1 (৮–৩১ ডিসে.): কোনো এক অধ্যায়ে ৩ দিন আটকে থেকো না; ৮০% বুঝে দ্রুত পুরো সিলেবাস ১০০% শেষ করো।",
                "Pass 2 (১–১৯ জানু.): পুরো সিলেবাস একবার শেষ থাকায় জানুয়ারির রিভিশনে আত্মবিশ্বাস দ্বিগুণ হবে এবং বাকি ২০% নিখুঁত ঢালাই হবে।"
            )
        ),
        StrategyTip(
            id = "tip_6_kitab_hacks",
            numberBn = "৬",
            titleBn = "কিতাবভিত্তিক মেমোরি হ্যাক",
            subtitleBn = "হাফেজ ছাত্রদের জন্য বিশেষ শর্টকাট",
            pointsBn = listOf(
                "নাহু ও সরফ: প্রতিটি কায়দা ও সীগাহর সাথে তোমার মুখস্থ কুরআনের চেনা আয়াতের একটি মিসাল জুড়ে দাও—আজীবন ভুলবে না।",
                "নূরুল ঈযাহ: প্রতিটি অধ্যায়ে ফরজ, ওয়াজিব, সুন্নত ও মুফসিদাতের ১ পাতার চার্ট বানাও এবং দৈনিক ওযু-নামাজের সময় মনে মনে মিলিয়ে নাও।",
                "সীরাত: মক্কী ও মাদানী জীবনের হিজরি সাল (১–১১ হি.) অনুযায়ী এক পাতায় টাইমলাইন বানিয়ে যুদ্ধ ও প্রধান ঘটনাগুলো হাইলাইট করো।",
                "মানতিক ও উসুল: প্রতিটি তারীফ ও প্রকারভেদের একটি ছোট ট্রি-ডায়াগ্রাম (শাখা-প্রশাখা) খাতায় এঁকে রাখো।"
            )
        ),
        StrategyTip(
            id = "tip_7_consistency",
            numberBn = "৭",
            titleBn = "ধারাবাহিকতা ধরে রাখার ৩ গোল্ডেন রুল",
            subtitleBn = "বাড়ির কাজ ও ব্যস্ততার মাঝেও না থামার সূত্র",
            pointsBn = listOf(
                "১. Never Miss Twice: কোনো একদিন ব্যস্ততায় বা অলসতায় মিস হতেই পারে—নিয়ম একটাই, পরপর ২ দিন কখনো গ্যাপ দেব না।",
                "২. ১০-মিনিট রিস্টার্ট: পড়তে মন না বসলে নিজেকে বলো 'মাত্র ১০ মিনিট পড়ব'। শুরু হয়ে গেলে জড়তা কেটে যায়।",
                "৩. বকেয়া না জমানো (No Backlog Guilt): গতকালের বাদ পড়া কাজ আজকের ঘাড়ে চাপিয়ো না—আজকের রুটিন ফ্রেশ মন নিয়ে শুরু করো।"
            )
        )
    )

    val restartMicroGoals: List<String> = listOf(
        "শুধু মানতিকের ২ পৃষ্ঠা বা নূরুল ঈযাহর ৩টা মাসআলা দেখো।",
        "হেদায়াতুন নাহুর মাত্র ১টি কায়দা ও কুরআন থেকে ২টি মিসাল খুঁজে বের করো।",
        "সীরাতের ১ম থেকে ৫ম হিজরির যুদ্ধগুলোর নাম ও সাল একবার লিখে ফেলো।",
        "কুরআনের আজকের পারার মাত্র ২ পৃষ্ঠা ধীরস্থিরভাবে দোর দাও।",
        "নুজহাতুত তারফের মাত্র ৩টি তা'লীল খাতায় লিখে প্র্যাকটিস করো।",
        "Error খাতা খুলে পুরোনো ৫টি ভুল ঝটপট রিভিশন দাও।"
    )

    fun encodeChapters(chapters: List<ChapterItem>): String {
        val arr = JSONArray()
        for (c in chapters) {
            arr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("title", c.title)
                    put("isDone", c.isDone)
                    put("tag", c.tag.code)
                }
            )
        }
        return arr.toString()
    }

    fun decodeChapters(json: String): List<ChapterItem> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                ChapterItem(
                    id = obj.optString("id", "ch_$i"),
                    title = obj.optString("title", ""),
                    isDone = obj.optBoolean("isDone", false),
                    tag = SubjectTag.fromCode(obj.optString("tag", SubjectTag.RED.code))
                )
            }
        }.getOrDefault(emptyList())
    }
}
