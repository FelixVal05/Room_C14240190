package FelixVal05.room_c14240190

import FelixVal05.room_c14240190.database.Note
import FelixVal05.room_c14240190.database.NoteRoomDatabase
import FelixVal05.room_c14240190.databinding.ActivityTambahDataBinding
import FelixVal05.room_c14240190.helper.DateHelper.getCurrentDate
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext

class TambahData : AppCompatActivity() {
    private lateinit var binding: ActivityTambahDataBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTambahDataBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //DB
        val DB = NoteRoomDatabase.getDatabase(this)
        var tanggal: String = getCurrentDate()

        binding.btnTambah.setOnClickListener {
            CoroutineScope(Dispatchers.IO).async {
                DB.noteDao().insert(
                    Note(
                        id = 0,
                        judul = binding.etJudul.text.toString(),
                        deskripsi = binding.etDeskripsi.text.toString(),
                        tanggal
                    )
                )
                withContext(Dispatchers.Main){
                    finish()
                }
            }
        }

        var iID : Int = 0
        var iAddEdit : Int = 0
        iID = intent.getIntExtra("noteId",0)
        iAddEdit = intent.getIntExtra("addEdit",0)
        if (iAddEdit==0){
            binding.btnTambah.visibility = View.VISIBLE
            binding.btnUpdate.visibility = View.GONE
            binding.etJudul.isEnabled = true
        }
        else {
            binding.btnTambah.visibility = View.GONE
            binding.btnUpdate.visibility = View.VISIBLE
            binding.etJudul.isEnabled = false

            CoroutineScope(Dispatchers.IO).async {
                val noteItem = DB.noteDao().getNote(iID)
                binding.etJudul.setText(noteItem.judul)
                binding.etDeskripsi.setText(noteItem.deskripsi)
            }
        }

        binding.btnUpdate.setOnClickListener {
            CoroutineScope(Dispatchers.IO).async {
                DB.noteDao().update(
                    iID,
                    binding.etJudul.text.toString(),
                    binding.etDeskripsi.text.toString()
                )
                withContext(Dispatchers.Main){
                    finish()
                }
            }
        }
    }
}