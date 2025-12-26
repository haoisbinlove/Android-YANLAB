package com.yanlab.app.presentation.study.paper

/**
 * CCF 推荐期刊目录静态数据，供「论文我超爱」页面使用。
 * 仅包含 UI 展示所需字段，不参与数据库或网络同步。
 */
enum class JournalCatalogType {
    INTERNATIONAL,
    CHINESE
}

enum class JournalTier(val label: String) {
    A("A类"),
    B("B类"),
    RECOMMENDED("推荐")
}

data class JournalEntry(
    val shortName: String,
    val fullName: String,
    val publisher: String,
    val url: String
)

data class JournalLevel(
    val tier: JournalTier,
    val entries: List<JournalEntry>
) {
    val title: String
        get() = when (tier) {
            JournalTier.A -> "A类期刊"
            JournalTier.B -> "B类期刊"
            JournalTier.RECOMMENDED -> "推荐期刊"
        }
}

data class JournalDiscipline(
    val id: String,
    val name: String,
    val shortLabel: String,
    val emoji: String,
    val catalogType: JournalCatalogType,
    val levels: List<JournalLevel>
) {
    val totalCount: Int get() = levels.sumOf { it.entries.size }
}

object JournalCatalogData {

    private fun entry(
        shortName: String,
        fullName: String,
        publisher: String,
        url: String
    ) = JournalEntry(shortName, fullName, publisher, url)

    private val internationalDisciplines = listOf(
        JournalDiscipline(
            id = "arch",
            name = "计算机体系结构 / 并行与分布计算 / 存储系统",
            shortLabel = "体系结构",
            emoji = "🧠",
            catalogType = JournalCatalogType.INTERNATIONAL,
            levels = listOf(
                JournalLevel(
                    tier = JournalTier.A,
                    entries = listOf(
                        entry("TOCS", "ACM Transactions on Computer Systems", "ACM", "http://dblp.uni-trier.de/db/journals/tocs/"),
                        entry("TOS", "ACM Transactions on Storage", "ACM", "http://dblp.uni-trier.de/db/journals/tos/"),
                        entry("TCAD", "IEEE Transactions on Computer-Aided Design of Integrated Circuits and Systems", "IEEE", "http://dblp.uni-trier.de/db/journals/tcad/"),
                        entry("TC", "IEEE Transactions on Computers", "IEEE", "http://dblp.uni-trier.de/db/journals/tc/index.html"),
                        entry("TPDS", "IEEE Transactions on Parallel and Distributed Systems", "IEEE", "http://dblp.uni-trier.de/db/journals/tpds/"),
                        entry("TACO", "ACM Transactions on Architecture and Code Optimization", "ACM", "http://dblp.uni-trier.de/db/journals/taco/")
                    )
                ),
                JournalLevel(
                    tier = JournalTier.B,
                    entries = listOf(
                        entry("TAAS", "ACM Transactions on Autonomous and Adaptive Systems", "ACM", "http://dblp.uni-trier.de/db/journals/taas/"),
                        entry("TODAES", "ACM Transactions on Design Automation of Electronic Systems", "ACM", "http://dblp.uni-trier.de/db/journals/todaes/"),
                        entry("TECS", "ACM Transactions on Embedded Computing Systems", "ACM", "http://dblp.uni-trier.de/db/journals/tecs/"),
                        entry("TRETS", "ACM Transactions on Reconfigurable Technology and Systems", "ACM", "http://dblp.uni-trier.de/db/journals/trets/"),
                        entry("TVLSI", "IEEE Transactions on Very Large Scale Integration Systems", "IEEE", "http://dblp.uni-trier.de/db/journals/tvlsi/"),
                        entry("JPDC", "Journal of Parallel and Distributed Computing", "Elsevier", "http://dblp.uni-trier.de/db/journals/jpdc/"),
                        entry("JSA", "Journal of Systems Architecture: Embedded Software Design", "Elsevier", "http://dblp.uni-trier.de/db/journals/jsa/")
                    )
                )
            )
        ),
        JournalDiscipline(
            id = "network",
            name = "计算机网络",
            shortLabel = "计算机网络",
            emoji = "🌐",
            catalogType = JournalCatalogType.INTERNATIONAL,
            levels = listOf(
                JournalLevel(
                    tier = JournalTier.A,
                    entries = listOf(
                        entry("JSAC", "IEEE Journal on Selected Areas in Communications", "IEEE", "http://dblp.uni-trier.de/db/journals/jsac/"),
                        entry("TMC", "IEEE Transactions on Mobile Computing", "IEEE", "http://dblp.uni-trier.de/db/journals/tmc/"),
                        entry("TON", "IEEE/ACM Transactions on Networking", "IEEE / ACM", "http://dblp.uni-trier.de/db/journals/ton/")
                    )
                ),
                JournalLevel(
                    tier = JournalTier.B,
                    entries = listOf(
                        entry("TOIT", "ACM Transactions on Internet Technology", "ACM", "http://dblp.uni-trier.de/db/journals/toit/"),
                        entry("TOMM", "ACM Transactions on Multimedia Computing, Communications and Applications", "ACM", "http://dblp.uni-trier.de/db/journals/tomccap/"),
                        entry("TOSN", "ACM Transactions on Sensor Networks", "ACM", "http://dblp.uni-trier.de/db/journals/tosn/"),
                        entry("CN", "Computer Networks", "Elsevier", "http://dblp.uni-trier.de/db/journals/cn/"),
                        entry("TCOM", "IEEE Transactions on Communications", "IEEE", "http://dblp.uni-trier.de/db/journals/tcom/"),
                        entry("TWC", "IEEE Transactions on Wireless Communications", "IEEE", "http://dblp.uni-trier.de/db/journals/twc/")
                    )
                )
            )
        ),
        JournalDiscipline(
            id = "security",
            name = "网络与信息安全",
            shortLabel = "网络安全",
            emoji = "🛡️",
            catalogType = JournalCatalogType.INTERNATIONAL,
            levels = listOf(
                JournalLevel(
                    tier = JournalTier.A,
                    entries = listOf(
                        entry("TDSC", "IEEE Transactions on Dependable and Secure Computing", "IEEE", "http://dblp.uni-trier.de/db/journals/tdsc/"),
                        entry("TIFS", "IEEE Transactions on Information Forensics and Security", "IEEE", "http://dblp.uni-trier.de/db/journals/tifs/")
                    )
                ),
                JournalLevel(
                    tier = JournalTier.B,
                    entries = listOf(
                        entry("TOPS", "ACM Transactions on Privacy and Security", "ACM", "https://dblp.org/db/journals/tissec/index.html"),
                        entry("Computers & Security", "Computers & Security", "Elsevier", "http://dblp.uni-trier.de/db/journals/compsec/"),
                        entry("DCC", "Designs, Codes and Cryptography", "Springer", "http://dblp.uni-trier.de/db/journals/dcc/"),
                        entry("JCS", "Journal of Computer Security", "IOS Press", "http://dblp.uni-trier.de/db/journals/jcs/")
                    )
                )
            )
        ),
        JournalDiscipline(
            id = "software",
            name = "软件工程 / 系统软件 / 程序设计语言",
            shortLabel = "软件工程",
            emoji = "🛠️",
            catalogType = JournalCatalogType.INTERNATIONAL,
            levels = listOf(
                JournalLevel(
                    tier = JournalTier.A,
                    entries = listOf(
                        entry("TOPLAS", "ACM Transactions on Programming Languages and Systems", "ACM", "http://dblp.uni-trier.de/db/journals/toplas/"),
                        entry("TOSEM", "ACM Transactions on Software Engineering and Methodology", "ACM", "http://dblp.uni-trier.de/db/journals/tosem/"),
                        entry("TSE", "IEEE Transactions on Software Engineering", "IEEE", "http://dblp.uni-trier.de/db/journals/tse/"),
                        entry("TSC", "IEEE Transactions on Services Computing", "IEEE", "http://dblp.uni-trier.de/db/journals/tsc/")
                    )
                ),
                JournalLevel(
                    tier = JournalTier.B,
                    entries = listOf(
                        entry("ASE", "Automated Software Engineering", "Springer", "http://dblp.uni-trier.de/db/journals/ase/"),
                        entry("ESE", "Empirical Software Engineering", "Springer", "http://dblp.uni-trier.de/db/journals/ese/"),
                        entry("IET Software", "IET Software", "IET", "http://dblp.uni-trier.de/db/journals/iee/index.html"),
                        entry("IST", "Information and Software Technology", "Elsevier", "http://dblp.uni-trier.de/db/journals/infsof/index.html"),
                        entry("JFP", "Journal of Functional Programming", "Cambridge University Press", "http://dblp.uni-trier.de/db/journals/jfp/"),
                        entry("JoS", "Journal of Software: Evolution and Process", "Wiley", "http://dblp.uni-trier.de/db/journals/smr/"),
                        entry("JSS", "Journal of Systems and Software", "Elsevier", "http://dblp.uni-trier.de/db/journals/jss/"),
                        entry("RE", "Requirements Engineering", "Springer", "http://dblp.uni-trier.de/db/journals/re/"),
                        entry("SCP", "Science of Computer Programming", "Elsevier", "http://dblp.uni-trier.de/db/journals/scp/"),
                        entry("SoSyM", "Software and Systems Modeling", "Springer", "http://dblp.uni-trier.de/db/journals/sosym/"),
                        entry("STVR", "Software Testing, Verification and Reliability", "Wiley", "http://dblp.uni-trier.de/db/journals/stvr/index.html"),
                        entry("SPE", "Software: Practice and Experience", "Wiley", "http://dblp.uni-trier.de/db/journals/spe/")
                    )
                )
            )
        ),
        JournalDiscipline(
            id = "database",
            name = "数据库 / 数据挖掘 / 内容检索",
            shortLabel = "数据库",
            emoji = "🗂️",
            catalogType = JournalCatalogType.INTERNATIONAL,
            levels = listOf(
                JournalLevel(
                    tier = JournalTier.A,
                    entries = listOf(
                        entry("TODS", "ACM Transactions on Database Systems", "ACM", "http://dblp.uni-trier.de/db/journals/tods/"),
                        entry("TOIS", "ACM Transactions on Information Systems", "ACM", "http://dblp.uni-trier.de/db/journals/tois/"),
                        entry("TKDE", "IEEE Transactions on Knowledge and Data Engineering", "IEEE", "http://dblp.uni-trier.de/db/journals/tkde/"),
                        entry("VLDBJ", "The VLDB Journal", "Springer", "http://dblp.uni-trier.de/db/journals/vldb/")
                    )
                ),
                JournalLevel(
                    tier = JournalTier.B,
                    entries = listOf(
                        entry("TKDD", "ACM Transactions on Knowledge Discovery from Data", "ACM", "http://dblp.uni-trier.de/db/journals/tkdd/"),
                        entry("TWEB", "ACM Transactions on the Web", "ACM", "http://dblp.uni-trier.de/db/journals/tweb/"),
                        entry("AEI", "Advanced Engineering Informatics", "Elsevier", "http://dblp.uni-trier.de/db/journals/aei/"),
                        entry("DKE", "Data & Knowledge Engineering", "Elsevier", "http://dblp.uni-trier.de/db/journals/dke/"),
                        entry("DMKD", "Data Mining and Knowledge Discovery", "Springer", "http://dblp.uni-trier.de/db/journals/datamine/"),
                        entry("EJIS", "European Journal of Information Systems", "The OR Society", "http://dblp.uni-trier.de/db/journals/ejis/"),
                        entry("GeoInformatica", "GeoInformatica", "Springer", "http://dblp.uni-trier.de/db/journals/geoinformatica/"),
                        entry("IPM", "Information Processing and Management", "Elsevier", "http://dblp.uni-trier.de/db/journals/ipm/"),
                        entry("Information Sciences", "Information Sciences", "Elsevier", "http://dblp.uni-trier.de/db/journals/isci/"),
                        entry("Information Systems", "Information Systems", "Elsevier", "http://dblp.uni-trier.de/db/journals/is/"),
                        entry("JASIST", "Journal of the Association for Information Science and Technology", "Wiley", "http://dblp.uni-trier.de/db/journals/jasis/"),
                        entry("JWS", "Journal of Web Semantics", "Elsevier", "http://dblp.uni-trier.de/db/journals/ws/"),
                        entry("KAIS", "Knowledge and Information Systems", "Springer", "http://dblp.uni-trier.de/db/journals/kais/")
                    )
                )
            )
        ),
        JournalDiscipline(
            id = "theory",
            name = "计算机科学理论",
            shortLabel = "计算机理论",
            emoji = "📐",
            catalogType = JournalCatalogType.INTERNATIONAL,
            levels = listOf(
                JournalLevel(
                    tier = JournalTier.A,
                    entries = listOf(
                        entry("TIT", "IEEE Transactions on Information Theory", "IEEE", "http://dblp.uni-trier.de/db/journals/tit/"),
                        entry("IANDC", "Information and Computation", "Elsevier", "http://dblp.uni-trier.de/db/journals/iandc/"),
                        entry("SICOMP", "SIAM Journal on Computing", "SIAM", "http://dblp.uni-trier.de/db/journals/siamcomp/")
                    )
                ),
                JournalLevel(
                    tier = JournalTier.B,
                    entries = listOf(
                        entry("TALG", "ACM Transactions on Algorithms", "ACM", "http://dblp.uni-trier.de/db/journals/talg/"),
                        entry("TOCL", "ACM Transactions on Computational Logic", "ACM", "http://dblp.uni-trier.de/db/journals/tocl/"),
                        entry("TOMS", "ACM Transactions on Mathematical Software", "ACM", "http://dblp.uni-trier.de/db/journals/toms/"),
                        entry("Algorithmica", "Algorithmica", "Springer", "http://dblp.uni-trier.de/db/journals/algorithmica/"),
                        entry("Computational Complexity", "Computational Complexity", "Springer", "http://dblp.uni-trier.de/db/journals/cc/"),
                        entry("FAC", "Formal Aspects of Computing", "Springer", "http://dblp.uni-trier.de/db/journals/fac/"),
                        entry("FMSD", "Formal Methods in System Design", "Springer", "http://dblp.uni-trier.de/db/journals/fmsd/"),
                        entry("INFORMS J. on Computing", "INFORMS Journal on Computing", "INFORMS", "http://dblp.uni-trier.de/db/journals/informs/"),
                        entry("JCSS", "Journal of Computer and System Sciences", "Elsevier", "http://dblp.uni-trier.de/db/journals/jcss/"),
                        entry("JGO", "Journal of Global Optimization", "Springer", "http://dblp.uni-trier.de/db/journals/jgo/"),
                        entry("JSC", "Journal of Symbolic Computation", "Elsevier", "http://dblp.uni-trier.de/db/journals/jsc/"),
                        entry("MSCS", "Mathematical Structures in Computer Science", "Cambridge University Press", "http://dblp.uni-trier.de/db/journals/mscs/"),
                        entry("TCS", "Theoretical Computer Science", "Elsevier", "http://dblp.uni-trier.de/db/journals/tcs/")
                    )
                )
            )
        ),
        JournalDiscipline(
            id = "graphics",
            name = "计算机图形学与多媒体",
            shortLabel = "图形与多媒体",
            emoji = "🎨",
            catalogType = JournalCatalogType.INTERNATIONAL,
            levels = listOf(
                JournalLevel(
                    tier = JournalTier.A,
                    entries = listOf(
                        entry("TOG", "ACM Transactions on Graphics", "ACM", "http://dblp.uni-trier.de/db/journals/tog/"),
                        entry("TIP", "IEEE Transactions on Image Processing", "IEEE", "http://dblp.uni-trier.de/db/journals/tip/"),
                        entry("TVCG", "IEEE Transactions on Visualization and Computer Graphics", "IEEE", "http://dblp.uni-trier.de/db/journals/tvcg/")
                    )
                ),
                JournalLevel(
                    tier = JournalTier.B,
                    entries = listOf(
                        entry("TOMM", "ACM Transactions on Multimedia Computing, Communications and Applications", "ACM", "http://dblp.uni-trier.de/db/journals/tomccap/"),
                        entry("CAGD", "Computer Aided Geometric Design", "Elsevier", "http://dblp.uni-trier.de/db/journals/cagd/"),
                        entry("CGF", "Computer Graphics Forum", "Wiley", "http://dblp.uni-trier.de/db/journals/cgf/"),
                        entry("CAD", "Computer-Aided Design", "Elsevier", "http://dblp.uni-trier.de/db/journals/cad/"),
                        entry("GM", "Graphical Models", "Elsevier", "http://dblp.uni-trier.de/db/journals/cvgip/"),
                        entry("TCSVT", "IEEE Transactions on Circuits and Systems for Video Technology", "IEEE", "http://dblp.uni-trier.de/db/journals/tcsv/"),
                        entry("TMM", "IEEE Transactions on Multimedia", "IEEE", "http://dblp.uni-trier.de/db/journals/tmm/"),
                        entry("JASA", "The Journal of the Acoustical Society of America", "AIP", "http://scitation.aip.org/content/asa/journal/jasa"),
                        entry("SIIMS", "SIAM Journal on Imaging Sciences", "SIAM", "http://dblp.uni-trier.de/db/journals/siamis/"),
                        entry("Speech Communication", "Speech Communication", "Elsevier", "http://dblp.uni-trier.de/db/journals/speech/")
                    )
                )
            )
        ),
        JournalDiscipline(
            id = "ai",
            name = "人工智能",
            shortLabel = "人工智能",
            emoji = "🤖",
            catalogType = JournalCatalogType.INTERNATIONAL,
            levels = listOf(
                JournalLevel(
                    tier = JournalTier.A,
                    entries = listOf(
                        entry("AI", "Artificial Intelligence", "Elsevier", "http://dblp.uni-trier.de/db/journals/ai/"),
                        entry("TPAMI", "IEEE Transactions on Pattern Analysis and Machine Intelligence", "IEEE", "http://dblp.uni-trier.de/db/journals/pami/"),
                        entry("IJCV", "International Journal of Computer Vision", "Springer", "http://dblp.uni-trier.de/db/journals/ijcv/"),
                        entry("JMLR", "Journal of Machine Learning Research", "MIT Press", "http://dblp.uni-trier.de/db/journals/jmlr/")
                    )
                ),
                JournalLevel(
                    tier = JournalTier.B,
                    entries = listOf(
                        entry("TAP", "ACM Transactions on Applied Perception", "ACM", "http://dblp.uni-trier.de/db/journals/tap/"),
                        entry("AAMAS", "Autonomous Agents and Multi-Agent Systems", "Springer", "http://dblp.uni-trier.de/db/journals/aamas/"),
                        entry("CVIU", "Computer Vision and Image Understanding", "Elsevier", "http://dblp.uni-trier.de/db/journals/cviu/"),
                        entry("DKE", "Data & Knowledge Engineering", "Elsevier", "http://dblp.uni-trier.de/db/journals/dke/index.html"),
                        entry("TAC", "IEEE Transactions on Affective Computing", "IEEE", "http://dblp.uni-trier.de/db/journals/taffco/"),
                        entry("TASLP", "IEEE/ACM Transactions on Audio, Speech and Language Processing", "IEEE", "http://dblp.uni-trier.de/db/journals/taslp/"),
                        entry("TEC", "IEEE Transactions on Evolutionary Computation", "IEEE", "http://dblp.uni-trier.de/db/journals/tec/"),
                        entry("TFS", "IEEE Transactions on Fuzzy Systems", "IEEE", "http://dblp.uni-trier.de/db/journals/tfs/"),
                        entry("TNNLS", "IEEE Transactions on Neural Networks and Learning Systems", "IEEE", "http://dblp.uni-trier.de/db/journals/tnn/"),
                        entry("IJAR", "International Journal of Approximate Reasoning", "Elsevier", "http://dblp.uni-trier.de/db/journals/ijar/"),
                        entry("JAIR", "Journal of Artificial Intelligence Research", "AAAI", "http://dblp.uni-trier.de/db/journals/jair/index.html"),
                        entry("PR", "Pattern Recognition", "Elsevier", "http://dblp.uni-trier.de/db/conf/par/"),
                        entry("JSLHR", "Journal of Speech, Language, and Hearing Research", "ASHA", "http://jslhr.pubs.asha.org/"),
                        entry("TACL", "Transactions of the Association for Computational Linguistics", "ACL", "https://dblp.org/db/journals/tacl/index.html")
                    )
                )
            )
        ),
        JournalDiscipline(
            id = "hci",
            name = "人机交互与普适计算",
            shortLabel = "人机交互",
            emoji = "🖐️",
            catalogType = JournalCatalogType.INTERNATIONAL,
            levels = listOf(
                JournalLevel(
                    tier = JournalTier.A,
                    entries = listOf(
                        entry("TOCHI", "ACM Transactions on Computer-Human Interaction", "ACM", "http://dblp.uni-trier.de/db/journals/tochi/"),
                        entry("IJHCS", "International Journal of Human-Computer Studies", "Elsevier", "http://dblp.uni-trier.de/db/journals/ijmms/")
                    )
                ),
                JournalLevel(
                    tier = JournalTier.B,
                    entries = listOf(
                        entry("CSCW", "Computer Supported Cooperative Work", "Springer", "http://dblp.uni-trier.de/db/journals/cscw/"),
                        entry("HCI", "Human-Computer Interaction", "Taylor & Francis", "http://dblp.uni-trier.de/db/journals/hhci/"),
                        entry("IEEE THMS", "IEEE Transactions on Human-Machine Systems", "IEEE", "http://dblp.uni-trier.de/db/journals/thms/"),
                        entry("IWC", "Interacting with Computers", "Oxford University Press", "http://dblp.uni-trier.de/db/journals/iwc/"),
                        entry("IJHCI", "International Journal of Human-Computer Interaction", "Taylor & Francis", "http://dblp.uni-trier.de/db/journals/ijhci/"),
                        entry("UMUAI", "User Modeling and User-Adapted Interaction", "Springer", "http://dblp.uni-trier.de/db/journals/umuai/"),
                        entry("TSMC", "IEEE Transactions on Systems, Man, and Cybernetics: Systems", "IEEE", "https://dblp.org/db/journals/tsmc/tsmc12.html")
                    )
                )
            )
        ),
        JournalDiscipline(
            id = "interdisciplinary",
            name = "交叉 / 综合 / 新兴",
            shortLabel = "交叉综合",
            emoji = "✨",
            catalogType = JournalCatalogType.INTERNATIONAL,
            levels = listOf(
                JournalLevel(
                    tier = JournalTier.A,
                    entries = listOf(
                        entry("JACM", "Journal of the ACM", "ACM", "http://dblp.uni-trier.de/db/journals/jacm/"),
                        entry("Proceedings of the IEEE", "Proceedings of the IEEE", "IEEE", "http://dblp.uni-trier.de/db/journals/pieee/"),
                        entry("SCIS", "Science China Information Sciences", "Science in China Press / Springer", "http://dblp.uni-trier.de/db/journals/chinaf/")
                    )
                ),
                JournalLevel(
                    tier = JournalTier.B,
                    entries = listOf(
                        entry("Cognition", "Cognition", "Elsevier", "http://www.journals.elsevier.com/cognition/"),
                        entry("TASE", "IEEE Transactions on Automation Science and Engineering", "IEEE", "http://dblp.uni-trier.de/db/journals/tase/"),
                        entry("TGRS", "IEEE Transactions on Geoscience and Remote Sensing", "IEEE", "http://dblp.uni-trier.de/db/journals/tgrs/"),
                        entry("TITS", "IEEE Transactions on Intelligent Transportation Systems", "IEEE", "http://dblp.uni-trier.de/db/journals/tits/"),
                        entry("TMI", "IEEE Transactions on Medical Imaging", "IEEE", "http://dblp.uni-trier.de/db/journals/tmi/"),
                        entry("TR", "IEEE Transactions on Robotics", "IEEE", "http://dblp.uni-trier.de/db/journals/trob/"),
                        entry("TCBB", "IEEE/ACM Transactions on Computational Biology and Bioinformatics", "IEEE / ACM", "http://dblp.uni-trier.de/db/journals/tcbb/"),
                        entry("JCST", "Journal of Computer Science and Technology", "Science Press", "http://dblp.uni-trier.de/db/journals/jcst/"),
                        entry("JAMIA", "Journal of the American Medical Informatics Association", "BMJ Journals", "http://dblp.uni-trier.de/db/journals/jamia/"),
                        entry("WWW", "World Wide Web", "Springer", "https://dblp.org/db/journals/www/index.html")
                    )
                )
            )
        )
    )

    private val chineseDisciplines = listOf(
        JournalDiscipline(
            id = "cn_bdma",
            name = "大数据挖掘与分析 Big Data Mining and Analytics",
            shortLabel = "大数据挖掘",
            emoji = "📊",
            catalogType = JournalCatalogType.CHINESE,
            levels = listOf(
                JournalLevel(
                    tier = JournalTier.RECOMMENDED,
                    entries = listOf(
                        entry("BDMA", "Big Data Mining and Analytics", "Science Press", "https://www.sciopen.com/journal/2096-0654")
                    )
                )
            )
        ),
        JournalDiscipline(
            id = "cn_cje",
            name = "电子学报 Chinese Journal of Electronics",
            shortLabel = "电子学报",
            emoji = "⚡",
            catalogType = JournalCatalogType.CHINESE,
            levels = listOf(
                JournalLevel(
                    tier = JournalTier.RECOMMENDED,
                    entries = listOf(
                        entry("CJE", "Chinese Journal of Electronics", "CIE", "https://cje.ejournal.org.cn/")
                    )
                )
            )
        ),
        JournalDiscipline(
            id = "cn_cybersecurity",
            name = "网络空间安全科学与技术 Cybersecurity",
            shortLabel = "网络空间安全",
            emoji = "🛰️",
            catalogType = JournalCatalogType.CHINESE,
            levels = listOf(
                JournalLevel(
                    tier = JournalTier.RECOMMENDED,
                    entries = listOf(
                        entry("Cybersecurity", "Cybersecurity", "Wiley", "https://sns.wanfangdata.com.cn/perio/wlkjaqkxyjs-e")
                    )
                )
            )
        ),
        JournalDiscipline(
            id = "cn_fcs",
            name = "计算机科学前沿 Frontiers of Computer Science",
            shortLabel = "计算机科学前沿",
            emoji = "🚀",
            catalogType = JournalCatalogType.CHINESE,
            levels = listOf(
                JournalLevel(
                    tier = JournalTier.RECOMMENDED,
                    entries = listOf(
                        entry("FCS", "Frontiers of Computer Science", "Springer", "https://link.springer.com/journal/11704")
                    )
                )
            )
        ),
        JournalDiscipline(
            id = "cn_fitee",
            name = "信息与电子工程前沿 FITEE",
            shortLabel = "FITEE",
            emoji = "📡",
            catalogType = JournalCatalogType.CHINESE,
            levels = listOf(
                JournalLevel(
                    tier = JournalTier.RECOMMENDED,
                    entries = listOf(
                        entry("FITEE", "Frontiers of Information Technology & Electronic Engineering", "ZJU", "https://link.springer.com/journal/11714")
                    )
                )
            )
        ),
        JournalDiscipline(
            id = "cn_jas",
            name = "自动化学报 Journal of Automatica Sinica",
            shortLabel = "自动化学报",
            emoji = "🤖",
            catalogType = JournalCatalogType.CHINESE,
            levels = listOf(
                JournalLevel(
                    tier = JournalTier.RECOMMENDED,
                    entries = listOf(
                        entry("JAS", "Journal of Automatica Sinica", "IEEE/CAA", "https://ieee-jas.net/")
                    )
                )
            )
        ),
        JournalDiscipline(
            id = "cn_jcst",
            name = "计算机科学技术学报 JCST",
            shortLabel = "计算机科学技术",
            emoji = "💻",
            catalogType = JournalCatalogType.CHINESE,
            levels = listOf(
                JournalLevel(
                    tier = JournalTier.RECOMMENDED,
                    entries = listOf(
                        entry("JCST", "Journal of Computer Science and Technology", "Science Press", "https://link.springer.com/journal/11390")
                    )
                )
            )
        ),
        JournalDiscipline(
            id = "cn_scis",
            name = "中国科学：信息科学",
            shortLabel = "信息科学",
            emoji = "📘",
            catalogType = JournalCatalogType.CHINESE,
            levels = listOf(
                JournalLevel(
                    tier = JournalTier.RECOMMENDED,
                    entries = listOf(
                        entry("SCIS", "SCIENTIA SINICA Informationis", "Science China Press", "https://www.sciengine.com/SSI/home")
                    )
                )
            )
        ),
        JournalDiscipline(
            id = "cn_jeit",
            name = "电子与信息学报",
            shortLabel = "电子与信息学报",
            emoji = "📶",
            catalogType = JournalCatalogType.CHINESE,
            levels = listOf(
                JournalLevel(
                    tier = JournalTier.RECOMMENDED,
                    entries = listOf(
                        entry("JEIT", "Journal of Electronics & Information Technology", "中国电子学会", "https://jeit.ac.cn/")
                    )
                )
            )
        )
    )

    fun disciplinesFor(type: JournalCatalogType): List<JournalDiscipline> = when (type) {
        JournalCatalogType.INTERNATIONAL -> internationalDisciplines
        JournalCatalogType.CHINESE -> chineseDisciplines
    }

    fun defaultDisciplineId(type: JournalCatalogType): String? = when (type) {
        JournalCatalogType.INTERNATIONAL -> "arch"
        JournalCatalogType.CHINESE -> "cn_bdma"
    }

    val allDisciplines: List<JournalDiscipline> = internationalDisciplines + chineseDisciplines
}
