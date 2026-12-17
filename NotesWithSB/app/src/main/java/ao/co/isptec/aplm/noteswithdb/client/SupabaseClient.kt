package ao.co.isptec.aplm.noteswithdb.client

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime

val supabase = createSupabaseClient(
    supabaseUrl = "https://pcvpummzitfexdbklklr.supabase.co",
    supabaseKey = "sb_publishable_KtWtpufuv6qVEM7F_Erliw_HmT4pCc_"
) {
    install(Postgrest)
    install(Realtime)
}
