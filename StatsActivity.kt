package vn.gdqpan.akcheck

import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import vn.gdqpan.akcheck.databinding.ActivityStatsBinding
import vn.gdqpan.akcheck.databinding.ItemStudentBinding
import java.io.File

class StatsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStatsBinding
    private lateinit var db: DatabaseHelper
    private val items = mutableListOf<Student>()
    private lateinit var adapter: StudentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStatsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabaseHelper(this)
        adapter = StudentAdapter(items)
        binding.rvStudents.layoutManager = LinearLayoutManager(this)
        binding.rvStudents.adapter = adapter

        binding.btnStatsBack.setOnClickListener { finish() }

        binding.btnAddStudent.setOnClickListener {
            val name = binding.etStudentName.text.toString().trim()
            val cls = binding.etStudentClass.text.toString().trim()
            if (name.isEmpty() || cls.isEmpty()) {
                Toast.makeText(this, "Nhập đủ Họ tên và Lớp", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            db.addStudent(name, cls)
            binding.etStudentName.text.clear()
            refreshList()
        }

        binding.btnExportCsv.setOnClickListener { exportCsv() }
        refreshList()
    }

    override fun onResume() {
        super.onResume()
        refreshList()
    }

    private fun refreshList() {
        items.clear()
        items.addAll(db.getAllStudents())
        adapter.notifyDataSetChanged()
    }

    private fun exportCsv() {
        try {
            val dir = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: filesDir
            val file = File(dir, "ket_qua_ban_ak_${System.currentTimeMillis()}.csv")
            val sb = StringBuilder("\uFEFFSTT,Họ và tên,Lớp,Lần 1,Lần 2,Lần 3,Tổng 3 lần,Xếp loại,Tất cả phát bắn\n")
            items.forEachIndexed { idx, s ->
                sb.append(
                    "${idx + 1},\"${s.name}\",\"${s.className}\",${s.shot1 ?: ""},${s.shot2 ?: ""},${s.shot3 ?: ""},${if (s.shots.size >= 3) s.totalFirst3 else ""},\"${s.rankLabel()}\",\"${s.shots.joinToString(" - ")}\"\n"
                )
            }
            file.writeText(sb.toString(), Charsets.UTF_8)
            Toast.makeText(this, "Đã lưu file CSV: ${file.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Lỗi xuất CSV: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    inner class StudentAdapter(private val data: List<Student>) :
        RecyclerView.Adapter<StudentAdapter.VH>() {

        inner class VH(val b: ItemStudentBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val b = ItemStudentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return VH(b)
        }

        override fun getItemCount(): Int = data.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val s = data[position]
            holder.b.tvItemName.text = "${position + 1}. ${s.name} (${s.className})"
            holder.b.tvItemRank.text = s.rankLabel()
            val l1 = s.shot1?.toString() ?: "—"
            val l2 = s.shot2?.toString() ?: "—"
            val l3 = s.shot3?.toString() ?: "—"
            val extra = if (s.shots.size > 3) " (+${s.shots.size - 3} phát)" else ""
            holder.b.tvItemScores.text = "Lần 1: $l1  |  Lần 2: $l2  |  Lần 3: $l3  |  Tổng: ${if (s.shots.isNotEmpty()) s.totalFirst3 else "—"}$extra"

            holder.b.btnItemShoot.setOnClickListener {
                val i = Intent(this@StatsActivity, PracticeActivity::class.java)
                i.putExtra("student_id", s.id)
                startActivity(i)
            }
            holder.b.btnItemReset.setOnClickListener {
                db.resetStudentShots(s.id)
                refreshList()
            }
            holder.b.btnItemDelete.setOnClickListener {
                db.deleteStudent(s.id)
                refreshList()
            }
        }
    }
}
