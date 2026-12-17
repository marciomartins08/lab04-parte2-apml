package ao.co.isptec.aplm.noteswithdb.data.repository

import ao.co.isptec.aplm.noteswithdb.client.supabase
import ao.co.isptec.aplm.noteswithdb.data.dao.NoteDao
import ao.co.isptec.aplm.noteswithdb.data.model.Note
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.Flow

class SupabaseNoteRepository(private val noteDao: NoteDao) {
    private val notesTable = supabase.postgrest["notes"]

    fun getNotes(): Flow<List<Note>> = noteDao.getAllNotes()

    suspend fun refreshNotes() {
        try {
            val remoteNotes = notesTable.select().decodeList<Note>()
            noteDao.deleteAllNotes()
            noteDao.insertNotes(remoteNotes)
        } catch (e: Exception) {
            // Se falhar (ex: sem ligação à internet), mantém-se a cache local
        }
    }

    suspend fun insert(note: Note) {
        notesTable.insert(note)
        refreshNotes()
    }

    suspend fun delete(note: Note) {
        notesTable.delete {
            filter {
                eq("id", note.id)
            }
        }
        refreshNotes()
    }
}
