package com.vitor.boost

data class Tweak(
    val id: String, val tab: String, val title: String, val desc: String,
    val on: String, val off: String? = null, val warn: Boolean = false
)

val TABS = listOf("Gráficos", "Memória", "CPU/Sistema", "Rede", "Toque")

val TWEAKS = listOf(
    // ---------- GRÁFICOS / FPS ----------
    Tweak("g1", "Gráficos", "Desativar blur de janelas", "Remove o desfoque do sistema (Android 12+). Menos carga na GPU.",
        "settings put global disable_window_blurs 1", "settings put global disable_window_blurs 0"),
    Tweak("g2", "Gráficos", "Animações do sistema em 0x", "Zera window, transition e animator scale. Interface instantânea.",
        "settings put global window_animation_scale 0; settings put global transition_animation_scale 0; settings put global animator_duration_scale 0",
        "settings put global window_animation_scale 1; settings put global transition_animation_scale 1; settings put global animator_duration_scale 1"),
    Tweak("g3", "Gráficos", "Taxa de atualização máxima", "Força a tela no refresh rate mais alto suportado (até 120Hz).",
        "settings put system min_refresh_rate 120; settings put system peak_refresh_rate 120",
        "settings delete system min_refresh_rate; settings delete system peak_refresh_rate"),
    Tweak("g4", "Gráficos", "Renderer HWUI: Skia Vulkan", "Renderização de UI via Vulkan. Pode dar mais FPS em apps compatíveis.",
        "setprop debug.hwui.renderer skiavk", "setprop debug.hwui.renderer ''", warn = true),
    Tweak("g5", "Gráficos", "Renderer HWUI: Skia GL", "Alternativa ao Vulkan, mais compatível. Não use junto com o Vulkan.",
        "setprop debug.hwui.renderer skiagl", "setprop debug.hwui.renderer ''"),
    Tweak("g6", "Gráficos", "RenderEngine em thread separada", "SurfaceFlinger compõe os frames em thread dedicada (skiaglthreaded).",
        "setprop debug.renderengine.backend skiaglthreaded", "setprop debug.renderengine.backend ''"),
    Tweak("g7", "Gráficos", "SurfaceFlinger: latch unsignaled", "Reduz latência de frames enviando buffers antes do sinal de fence.",
        "setprop debug.sf.latch_unsignaled 1", "setprop debug.sf.latch_unsignaled 0"),
    Tweak("g8", "Gráficos", "SurfaceFlinger sem backpressure", "Desativa o controle de backpressure para menos travadinhas.",
        "setprop debug.sf.disable_backpressure 1", "setprop debug.sf.disable_backpressure 0"),
    Tweak("g9", "Gráficos", "Desativar overlays de hardware", "Compõe tudo pela GPU. Estabiliza FPS em alguns aparelhos, gasta mais bateria.",
        "service call SurfaceFlinger 1008 i32 1", "service call SurfaceFlinger 1008 i32 0", warn = true),
    Tweak("g10", "Gráficos", "Forçar composição por GPU", "Força EGL/SF por hardware e composição na GPU.",
        "setprop debug.composition.type gpu; setprop debug.egl.hw 1; setprop debug.sf.hw 1",
        "setprop debug.composition.type ''; setprop debug.egl.hw 0; setprop debug.sf.hw 0"),
    Tweak("g11", "Gráficos", "Flags de performance de vídeo", "Ativa performance tuning e aceleração de vídeo por hardware.",
        "setprop debug.performance.tuning 1; setprop video.accelerate.hw 1",
        "setprop debug.performance.tuning 0; setprop video.accelerate.hw 0"),

    // ---------- MEMÓRIA ----------
    Tweak("m1", "Memória", "Matar apps em segundo plano", "Libera RAM encerrando todos os processos em background agora.", "am kill-all"),
    Tweak("m2", "Memória", "Limpar cache de todos os apps", "Apaga o cache de todos os apps e libera armazenamento.", "pm trim-caches 999G"),
    Tweak("m3", "Memória", "Desativar Phantom Process Killer", "Impede o Android de matar processos filhos de apps (Android 12+).",
        "device_config set_sync_disabled_for_tests persistent; device_config put activity_manager max_phantom_processes 2147483647; settings put global settings_enable_monitor_phantom_procs false",
        "device_config put activity_manager max_phantom_processes 32; settings put global settings_enable_monitor_phantom_procs true; device_config set_sync_disabled_for_tests none"),
    Tweak("m4", "Memória", "Congelar apps em cache (Freezer)", "Congela processos em cache, economiza CPU e RAM.",
        "device_config put activity_manager_native_boot use_freezer true; settings put global cached_apps_freezer enabled",
        "device_config put activity_manager_native_boot use_freezer false; settings put global cached_apps_freezer disabled"),
    Tweak("m5", "Memória", "Limitar processos em cache (24)", "Mantém menos apps em cache, sobra mais RAM livre.",
        "device_config set_sync_disabled_for_tests persistent; device_config put activity_manager max_cached_processes 24",
        "device_config delete activity_manager max_cached_processes; device_config set_sync_disabled_for_tests none"),
    Tweak("m6", "Memória", "Reduzir buffer de logs (64K)", "Diminui a RAM usada pelo logcat.", "logcat -G 64K", "logcat -G 256K"),
    Tweak("m7", "Memória", "Manutenção de armazenamento (TRIM)", "Roda fstrim/idle maintenance. Mantém o storage rápido.", "sm idle-maint run"),
    Tweak("m8", "Memória", "Compilar todos os apps (speed)", "Pré-compila apps para abrir mais rápido. Demora alguns minutos.",
        "cmd package compile -m speed -a", "cmd package compile --reset -a"),
    Tweak("m9", "Memória", "Rodar dexopt em background agora", "Executa a otimização de apps do sistema na hora.", "cmd package bg-dexopt-job"),
    Tweak("m10", "Memória", "Desativar App Standby e bateria adaptativa", "Apps em background não são limitados. Gasta mais bateria.",
        "settings put global app_standby_enabled 0; settings put global adaptive_battery_management_enabled 0",
        "settings put global app_standby_enabled 1; settings put global adaptive_battery_management_enabled 1"),

    // ---------- CPU / SISTEMA ----------
    Tweak("c1", "CPU/Sistema", "Modo de performance fixa", "Mantém CPU/GPU em desempenho sustentado (Android 12+).",
        "cmd power set-fixed-performance-mode-enabled true", "cmd power set-fixed-performance-mode-enabled false"),
    Tweak("c2", "CPU/Sistema", "Desativar economia adaptativa", "Impede o sistema de reduzir desempenho para poupar bateria.",
        "cmd power set-adaptive-power-saver-enabled false", "cmd power set-adaptive-power-saver-enabled true"),
    Tweak("c3", "CPU/Sistema", "Ignorar throttling térmico", "Define status térmico como 'nenhum'. Pode esquentar muito!",
        "cmd thermalservice override-status 0", "cmd thermalservice reset", warn = true),
    Tweak("c4", "CPU/Sistema", "Desativar verificação de apps via ADB", "Instalações via ADB não passam pelo verificador.",
        "settings put global verifier_verify_adb_installs 0; settings put global package_verifier_enable 0",
        "settings put global verifier_verify_adb_installs 1; settings put global package_verifier_enable 1"),
    Tweak("c5", "CPU/Sistema", "Desativar sons e vibração do sistema", "Menos eventos de áudio/haptic competindo com o jogo.",
        "settings put system sound_effects_enabled 0; settings put system haptic_feedback_enabled 0; settings put system lockscreen_sounds_enabled 0",
        "settings put system sound_effects_enabled 1; settings put system haptic_feedback_enabled 1; settings put system lockscreen_sounds_enabled 1"),

    // ---------- REDE ----------
    Tweak("n1", "Rede", "Desativar scans Wi-Fi/BLE constantes", "Para de procurar redes em segundo plano. Menos lag no Wi-Fi.",
        "settings put global wifi_scan_always_enabled 0; settings put global ble_scan_always_enabled 0",
        "settings put global wifi_scan_always_enabled 1; settings put global ble_scan_always_enabled 1"),
    Tweak("n2", "Rede", "Desativar teste de portal cativo", "Para os pings de verificação de conectividade.",
        "settings put global captive_portal_mode 0", "settings put global captive_portal_mode 1"),
    Tweak("n3", "Rede", "DNS privado Google (dns.google)", "DNS rápido e estável para reduzir ping de resolução.",
        "settings put global private_dns_mode hostname; settings put global private_dns_specifier dns.google",
        "settings put global private_dns_mode opportunistic"),
    Tweak("n4", "Rede", "DNS privado Cloudflare", "Alternativa ao Google. Não use junto com o anterior.",
        "settings put global private_dns_mode hostname; settings put global private_dns_specifier one.one.one.one",
        "settings put global private_dns_mode opportunistic"),
    Tweak("n5", "Rede", "Desativar economia de dados", "Libera dados em background e evita limites de rede.",
        "cmd netpolicy set restrict-background false", "cmd netpolicy set restrict-background true"),
    Tweak("n6", "Rede", "Dados móveis sempre ativos", "Mantém o 4G/5G pronto junto do Wi-Fi para troca rápida. Gasta bateria.",
        "settings put global mobile_data_always_on 1", "settings put global mobile_data_always_on 0"),
    Tweak("n7", "Rede", "Desativar aviso de redes disponíveis", "Menos notificações e verificações de Wi-Fi.",
        "settings put global wifi_networks_available_notification_on 0", "settings put global wifi_networks_available_notification_on 1"),

    // ---------- TOQUE ----------
    Tweak("t1", "Toque", "Toque longo rápido (250ms)", "Reduz o tempo de pressionar e segurar.",
        "settings put secure long_press_timeout 250", "settings put secure long_press_timeout 400"),
    Tweak("t2", "Toque", "Multi-toque rápido (250ms)", "Reconhece toques múltiplos mais rápido.",
        "settings put secure multi_press_timeout 250", "settings put secure multi_press_timeout 300"),
    Tweak("t3", "Toque", "Velocidade do ponteiro máxima", "Aumenta a sensibilidade de mouse/ponteiro.",
        "settings put system pointer_speed 7", "settings put system pointer_speed 0"),
)

// Ações por jogo (%p = pacote)
val GAME_ACTIONS = listOf(
    "Game Mode: Performance" to "cmd game set --mode performance %p",
    "Texturas/resolução 70%" to "cmd game set --mode performance --downscale 0.7 %p",
    "Texturas/resolução 50% (agressivo)" to "cmd game set --mode performance --downscale 0.5 %p",
    "Texturas/resolução 35% (extremo)" to "cmd game set --mode performance --downscale 0.35 %p",
    "Limitar a 60 FPS" to "cmd game set --mode performance --fps 60 %p",
    "Limitar a 90 FPS" to "cmd game set --mode performance --fps 90 %p",
    "Limitar a 120 FPS" to "cmd game set --mode performance --fps 120 %p",
    "Resetar Game Mode do jogo" to "cmd game reset %p",
    "Compilar jogo (speed)" to "cmd package compile -m speed -f %p",
    "Tirar do Doze (whitelist)" to "dumpsys deviceidle whitelist +%p",
    "Standby bucket: ativo" to "am set-standby-bucket %p active",
    "Permitir rodar em background" to "cmd appops set %p RUN_IN_BACKGROUND allow",
    "Limpar cache externo do jogo" to "rm -rf /sdcard/Android/data/%p/cache/*",
    "Forçar parada do jogo" to "am force-stop %p",
)
