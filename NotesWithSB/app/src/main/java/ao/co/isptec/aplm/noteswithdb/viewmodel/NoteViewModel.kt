package ao.co.isptec.aplm.noteswithdb.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.noteswithdb.client.supabase
import ao.co.isptec.aplm.noteswithdb.data.NoteDatabase
import ao.co.isptec.aplm.noteswithdb.data.model.Note
import ao.co.isptec.aplm.noteswithdb.data.repository.SupabaseNoteRepository
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val database = NoteDatabase.getDatabase(application)
    private val repository = SupabaseNoteRepository(database.noteDao())

    private val _allNotes = MutableStateFlow<List<Note>>(emptyList())
    val allNotes: StateFlow<List<Note>> = _allNotes

    private val _noteTitle = MutableStateFlow("")
    val noteTitle: StateFlow<String> = _noteTitle

    private val _noteContent = MutableStateFlow("")
    val noteContent: StateFlow<String> = _noteContent

    init {
        viewModelScope.launch {
            repository.getNotes().collect { notes ->
                _allNotes.value = notes
            }
        }
        refresh()
        listenToChanges()
    }

    private fun listenToChanges() {
        viewModelScope.launch {
            try {
                Log.d("RT", "1. a criar o canal")
                val channel = supabase.channel("notes-changes")
                val changes = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
                    table = "notes"
                }

                launch {
                    channel.status.collect { Log.d("RT", "estado: $it") }
                }

                Log.d("RT", "2. a ligar")
                channel.subscribe(blockUntilSubscribed = true)
                Log.d("RT", "3. ligado")
                refresh()

                changes.collect {
                    Log.d("RT", "4. mudança: $it")
                    refresh()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("RT", "ERRO", e)
            }
        }
    }

    fun updateTitle(title: String) {
        _noteTitle.value = title
    }

    fun updateContent(content: String) {
        _noteContent.value = content
    }

    fun saveNote() {
        val title = noteTitle.value
        val content = noteContent.value
        if (title.isBlank() && content.isBlank()) return

        viewModelScope.launch {
            try {
                repository.insert(Note(id = 0, title = title, content = content))
                _noteTitle.value = ""
                _noteContent.value = ""
            } catch (e: Exception) {
                Log.e("NoteViewModel", "Erro ao guardar nota", e)
            }
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            try {
                repository.delete(note)
            } catch (e: Exception) {
                Log.e("NoteViewModel", "Erro ao apagar nota", e)
            }
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            try {
                repository.refreshNotes()
            } catch (e: Exception) {
                Log.e("NoteViewModel", "Erro ao actualizar notas", e)
            }
        }
    }
}