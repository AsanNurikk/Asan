package com.example.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.model.AppLanguage

data class AppStrings(
    val language: AppLanguage,
    // Brand & Badges
    val brandSubtitle: String,
    val freeBadge: String,
    val unlimitedTrafficBadge: String,
    // Bottom Navigation
    val navHome: String,
    val navServers: String,
    val navSettings: String,
    // Connection Status
    val statusDisconnected: String,
    val statusConnecting: String,
    val statusConnected: String,
    val statusDisconnecting: String,
    val tapToConnect: String,
    val tapToDisconnect: String,
    val connectionProtectedDesc: String,
    val connectionUnprotectedDesc: String,
    // Telemetry Cards
    val downloadLabel: String,
    val uploadLabel: String,
    val sessionTimeLabel: String,
    val trafficUsedLabel: String,
    val unlimitedLabel: String,
    val dnsResolvedLabel: String,
    val pingLabel: String,
    val publicIpLabel: String,
    val tunnelIpLabel: String,
    val ipRefreshing: String,
    val ipUnavailable: String,
    val msUnit: String,
    // Selected Server Card
    val selectedLocationLabel: String,
    val changeServerAction: String,
    val fastestAutoName: String,
    val fastestAutoDesc: String,
    // Servers Screen
    val serversTitle: String,
    val serversSearchHint: String,
    val refreshPings: String,
    val regionAll: String,
    val regionEurope: String,
    val regionAsia: String,
    val regionAmericas: String,
    val freeTag: String,
    val loadLabel: String,
    val noServersFound: String,
    // Settings Screen
    val settingsTitle: String,
    val languageSectionTitle: String,
    val languageSectionDesc: String,
    val securitySectionTitle: String,
    val adShieldTitle: String,
    val adShieldDesc: String,
    val splitTunnelTitle: String,
    val splitTunnelDesc: String,
    val splitTunnelAppsCount: (Int) -> String,
    val autoConnectTitle: String,
    val autoConnectDesc: String,
    val protocolTitle: String,
    val protocolValue: String,
    val planTitle: String,
    val planValue: String,
    val splitTunnelScreenTitle: String,
    val splitTunnelScreenHint: String,
    val splitTunnelSearchHint: String,
    val backLabel: String,
    val vpnPermissionDenied: String,
    // Server Localization
    val serverLocation: (String) -> Pair<String, String>,
)

val LocalAppStrings = staticCompositionLocalOf { englishStrings() }

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.EN -> englishStrings()
    AppLanguage.KK -> kazakhStrings()
    AppLanguage.RU -> russianStrings()
}

private fun englishStrings() = AppStrings(
    language = AppLanguage.EN,
    brandSubtitle = "UNLIMITED FREE TUNNEL",
    freeBadge = "100% FREE",
    unlimitedTrafficBadge = "∞ UNLIMITED",
    navHome = "Tunnel",
    navServers = "Servers",
    navSettings = "Settings",
    statusDisconnected = "DISCONNECTED",
    statusConnecting = "CONNECTING...",
    statusConnected = "PROTECTED",
    statusDisconnecting = "DISCONNECTING...",
    tapToConnect = "TAP TO CONNECT",
    tapToDisconnect = "TAP TO DISCONNECT",
    connectionProtectedDesc = "Encrypted DNS & system VPN tunnel active",
    connectionUnprotectedDesc = "Direct connection • Tap power to shield",
    downloadLabel = "DOWNLOAD",
    uploadLabel = "UPLOAD",
    sessionTimeLabel = "SESSION",
    trafficUsedLabel = "TRAFFIC",
    unlimitedLabel = "Unlimited",
    dnsResolvedLabel = "DNS QUERIES",
    pingLabel = "PING",
    publicIpLabel = "PUBLIC IP",
    tunnelIpLabel = "TUNNEL IP",
    ipRefreshing = "Checking...",
    ipUnavailable = "Offline",
    msUnit = "ms",
    selectedLocationLabel = "ACTIVE NODE",
    changeServerAction = "Change",
    fastestAutoName = "Fastest Server",
    fastestAutoDesc = "Smart auto-routing",
    serversTitle = "Global Servers",
    serversSearchHint = "Search country or city...",
    refreshPings = "Ping",
    regionAll = "All",
    regionEurope = "Europe",
    regionAsia = "Asia",
    regionAmericas = "Americas",
    freeTag = "FREE",
    loadLabel = "Load",
    noServersFound = "No matching servers",
    settingsTitle = "Preferences",
    languageSectionTitle = "Interface Language",
    languageSectionDesc = "English, Kazakh, and Russian",
    securitySectionTitle = "Tunnel & Privacy",
    adShieldTitle = "DNS Ad-Shield",
    adShieldDesc = "Block trackers & malware via AdGuard DNS",
    splitTunnelTitle = "Split Tunneling",
    splitTunnelDesc = "Choose apps that bypass the VPN tunnel",
    splitTunnelAppsCount = { count -> if (count == 0) "All apps protected" else "$count excluded" },
    autoConnectTitle = "Auto-Connect",
    autoConnectDesc = "Prepare tunnel automatically on app launch",
    protocolTitle = "Tunnel Engine",
    protocolValue = "Android VpnService • UDP/DNS",
    planTitle = "Access Tier",
    planValue = "Free Forever • No Limits",
    splitTunnelScreenTitle = "Split Tunneling",
    splitTunnelScreenHint = "Checked apps bypass the VPN and connect directly.",
    splitTunnelSearchHint = "Filter installed apps...",
    backLabel = "Back",
    vpnPermissionDenied = "VPN permission is required to activate the tunnel.",
    serverLocation = { id ->
        when (id) {
            "auto_fastest" -> "Fastest Server" to "Auto-select optimal node"
            "kz_almaty" -> "Kazakhstan" to "Almaty"
            "de_frankfurt" -> "Germany" to "Frankfurt"
            "nl_amsterdam" -> "Netherlands" to "Amsterdam"
            "gb_london" -> "United Kingdom" to "London"
            "ch_zurich" -> "Switzerland" to "Zurich"
            "fi_helsinki" -> "Finland" to "Helsinki"
            "pl_warsaw" -> "Poland" to "Warsaw"
            "tr_istanbul" -> "Turkey" to "Istanbul"
            "us_new_york" -> "United States" to "New York"
            "ca_toronto" -> "Canada" to "Toronto"
            "jp_tokyo" -> "Japan" to "Tokyo"
            "sg_singapore" -> "Singapore" to "Singapore"
            else -> id to ""
        }
    },
)

private fun kazakhStrings() = AppStrings(
    language = AppLanguage.KK,
    brandSubtitle = "ШЕКСІЗ ТЕГІН ТУННЕЛЬ",
    freeBadge = "100% ТЕГІН",
    unlimitedTrafficBadge = "∞ ШЕКСІЗ",
    navHome = "Туннель",
    navServers = "Серверлер",
    navSettings = "Баптаулар",
    statusDisconnected = "ҚОСЫЛМАҒАН",
    statusConnecting = "ҚОСЫЛУДА...",
    statusConnected = "ҚОРҒАЛҒАН",
    statusDisconnecting = "АЖЫРАТЫЛУДА...",
    tapToConnect = "ҚОСУ ҮШІН БАСЫҢЫЗ",
    tapToDisconnect = "ӨШІРУ ҮШІН БАСЫҢЫЗ",
    connectionProtectedDesc = "Шифрланған DNS және VPN туннелі белсенді",
    connectionUnprotectedDesc = "Тікелей желі • Қорғау үшін басыңыз",
    downloadLabel = "ЖҮКТЕУ",
    uploadLabel = "ЖҮКТЕП САЛУ",
    sessionTimeLabel = "УАҚЫТ",
    trafficUsedLabel = "ТРАФИК",
    unlimitedLabel = "Шексіз",
    dnsResolvedLabel = "DNS СҰРАНЫС",
    pingLabel = "ПИНГ",
    publicIpLabel = "СЫРТҚЫ IP",
    tunnelIpLabel = "ТУННЕЛЬ IP",
    ipRefreshing = "Тексерілуде...",
    ipUnavailable = "Желі жоқ",
    msUnit = "мс",
    selectedLocationLabel = "ТАҢДАЛҒАН ТҮЙІН",
    changeServerAction = "Ауыстыру",
    fastestAutoName = "Ең жылдам сервер",
    fastestAutoDesc = "Оңтайлы автоматты таңдау",
    serversTitle = "Әлемдік серверлер",
    serversSearchHint = "Ел немесе қала іздеу...",
    refreshPings = "Пинг",
    regionAll = "Барлығы",
    regionEurope = "Еуропа",
    regionAsia = "Азия",
    regionAmericas = "Америка",
    freeTag = "ТЕГІН",
    loadLabel = "Жүктеме",
    noServersFound = "Сервер табылмады",
    settingsTitle = "Баптаулар",
    languageSectionTitle = "Бағдарлама тілі",
    languageSectionDesc = "Қазақша, Орысша және Ағылшынша",
    securitySectionTitle = "Туннель және қауіпсіздік",
    adShieldTitle = "DNS Жарнама сүзгісі",
    adShieldDesc = "AdGuard DNS арқылы трекерлерді бұғаттау",
    splitTunnelTitle = "Бөлек туннельдеу",
    splitTunnelDesc = "VPN-сіз тікелей қосылатын қолданбалар",
    splitTunnelAppsCount = { count -> if (count == 0) "Барлық қолданба қорғалған" else "$count алып тасталды" },
    autoConnectTitle = "Автоқосылу",
    autoConnectDesc = "Ашылған кезде туннельді автоматты іске қосу",
    protocolTitle = "Туннель қозғалтқышы",
    protocolValue = "Android VpnService • UDP/DNS",
    planTitle = "Тариф",
    planValue = "Мәңгі тегін • Шектеусіз",
    splitTunnelScreenTitle = "Бөлек туннельдеу",
    splitTunnelScreenHint = "Таңдалған қолданбалар VPN-ді айналып, тікелей қосылады.",
    splitTunnelSearchHint = "Қолданбаны іздеу...",
    backLabel = "Артқа",
    vpnPermissionDenied = "Туннельді қосу үшін VPN рұқсаты қажет.",
    serverLocation = { id ->
        when (id) {
            "auto_fastest" -> "Ең жылдам сервер" to "Автоматты оңтайлы таңдау"
            "kz_almaty" -> "Қазақстан" to "Алматы"
            "de_frankfurt" -> "Германия" to "Франкфурт"
            "nl_amsterdam" -> "Нидерланд" to "Амстердам"
            "gb_london" -> "Ұлыбритания" to "Лондон"
            "ch_zurich" -> "Швейцария" to "Цюрих"
            "fi_helsinki" -> "Финляндия" to "Хельсинки"
            "pl_warsaw" -> "Польша" to "Варшава"
            "tr_istanbul" -> "Түркия" to "Ыстанбұл"
            "us_new_york" -> "АҚШ" to "Нью-Йорк"
            "ca_toronto" -> "Канада" to "Торонто"
            "jp_tokyo" -> "Жапония" to "Токио"
            "sg_singapore" -> "Сингапур" to "Сингапур"
            else -> id to ""
        }
    },
)

private fun russianStrings() = AppStrings(
    language = AppLanguage.RU,
    brandSubtitle = "БЕЗЛИМИТНЫЙ БЕСПЛАТНЫЙ VPN",
    freeBadge = "100% БЕСПЛАТНО",
    unlimitedTrafficBadge = "∞ БЕЗЛИМИТ",
    navHome = "Туннель",
    navServers = "Серверы",
    navSettings = "Настройки",
    statusDisconnected = "ОТКЛЮЧЕНО",
    statusConnecting = "ПОДКЛЮЧЕНИЕ...",
    statusConnected = "ЗАЩИЩЕНО",
    statusDisconnecting = "ОТКЛЮЧЕНИЕ...",
    tapToConnect = "НАЖМИТЕ ДЛЯ ПОДКЛЮЧЕНИЯ",
    tapToDisconnect = "НАЖМИТЕ ДЛЯ ОТКЛЮЧЕНИЯ",
    connectionProtectedDesc = "Зашифрованный DNS и VPN-туннель активны",
    connectionUnprotectedDesc = "Прямое соединение • Нажмите для защиты",
    downloadLabel = "ЗАГРУЗКА",
    uploadLabel = "ОТДАЧА",
    sessionTimeLabel = "СЕССИЯ",
    trafficUsedLabel = "ТРАФИК",
    unlimitedLabel = "Безлимит",
    dnsResolvedLabel = "DNS ЗАПРОСЫ",
    pingLabel = "ПИНГ",
    publicIpLabel = "ВНЕШНИЙ IP",
    tunnelIpLabel = "ТУННЕЛЬ IP",
    ipRefreshing = "Проверка...",
    ipUnavailable = "Офлайн",
    msUnit = "мс",
    selectedLocationLabel = "АКТИВНЫЙ УЗЕЛ",
    changeServerAction = "Сменить",
    fastestAutoName = "Быстрый сервер",
    fastestAutoDesc = "Автовыбор лучшего узла",
    serversTitle = "Серверы мира",
    serversSearchHint = "Поиск страны или города...",
    refreshPings = "Пинг",
    regionAll = "Все",
    regionEurope = "Европа",
    regionAsia = "Азия",
    regionAmericas = "Америка",
    freeTag = "FREE",
    loadLabel = "Нагрузка",
    noServersFound = "Серверы не найдены",
    settingsTitle = "Настройки",
    languageSectionTitle = "Язык интерфейса",
    languageSectionDesc = "Русский, Казахский и Английский",
    securitySectionTitle = "Туннель и приватность",
    adShieldTitle = "DNS Ad-Shield",
    adShieldDesc = "Блокировка трекеров через AdGuard DNS",
    splitTunnelTitle = "Раздельное туннелирование",
    splitTunnelDesc = "Приложения в обход VPN-туннеля",
    splitTunnelAppsCount = { count -> if (count == 0) "Защищены все приложения" else "Исключено: $count" },
    autoConnectTitle = "Автоподключение",
    autoConnectDesc = "Запускать туннель при открытии приложения",
    protocolTitle = "Движок туннеля",
    protocolValue = "Android VpnService • UDP/DNS",
    planTitle = "Доступ",
    planValue = "Бесплатно навсегда • Без лимитов",
    splitTunnelScreenTitle = "Раздельное туннелирование",
    splitTunnelScreenHint = "Отмеченные приложения выходят в сеть напрямую в обход VPN.",
    splitTunnelSearchHint = "Поиск приложения...",
    backLabel = "Назад",
    vpnPermissionDenied = "Для работы туннеля необходимо разрешение VPN.",
    serverLocation = { id ->
        when (id) {
            "auto_fastest" -> "Быстрый сервер" to "Автовыбор лучшего узла"
            "kz_almaty" -> "Казахстан" to "Алматы"
            "de_frankfurt" -> "Германия" to "Франкфурт"
            "nl_amsterdam" -> "Нидерланды" to "Амстердам"
            "gb_london" -> "Великобритания" to "Лондон"
            "ch_zurich" -> "Швейцария" to "Цюрих"
            "fi_helsinki" -> "Финляндия" to "Хельсинки"
            "pl_warsaw" -> "Польша" to "Варшава"
            "tr_istanbul" -> "Турция" to "Стамбул"
            "us_new_york" -> "США" to "Нью-Йорк"
            "ca_toronto" -> "Канада" to "Торонто"
            "jp_tokyo" -> "Япония" to "Токио"
            "sg_singapore" -> "Сингапур" to "Сингапур"
            else -> id to ""
        }
    },
)
