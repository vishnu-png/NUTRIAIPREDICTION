package com.simats.nutriaiprediction

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import android.view.View
import android.view.LayoutInflater
import android.view.ViewGroup
import android.content.Context
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.LinearLayoutManager
import org.json.JSONArray


class NotificationsActivity : AppCompatActivity() {

    private lateinit var rvNotifications: RecyclerView
    private lateinit var tvSubtitle: TextView
    private lateinit var adapter: NotificationAdapter
    private val notificationList = mutableListOf<NotificationItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifications)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        val tvClearAll = findViewById<TextView>(R.id.tvClearAll)
        val layHeader = findViewById<View>(R.id.layHeader)
        tvSubtitle = findViewById(R.id.tvSubtitle)
        rvNotifications = findViewById(R.id.rvNotifications)

        rvNotifications.layoutManager = LinearLayoutManager(this)
        adapter = NotificationAdapter(notificationList)
        rvNotifications.adapter = adapter

        val backListener = View.OnClickListener { finish() }
        ivBack.setOnClickListener(backListener)
        layHeader.setOnClickListener(backListener)

        tvClearAll.setOnClickListener {
            clearNotifications()
        }


    }

    override fun onResume() {
        super.onResume()
        loadNotifications()
    }

    private fun loadNotifications() {
        notificationList.clear()
        val prefs = getSharedPreferences("NotificationHistory", Context.MODE_PRIVATE)
        val jsonString = prefs.getString("HISTORY_LIST", "[]")

        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val title = obj.optString("title")
                val message = obj.optString("message")
                val timestamp = obj.optLong("timestamp")
                notificationList.add(NotificationItem(title, message, timestamp))
            }
            
            // Sort Descending (Newest first)
            notificationList.sortByDescending { it.timestamp }
            
            updateSubtitle()
            adapter.notifyDataSetChanged()

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun clearNotifications() {
        notificationList.clear()
        adapter.notifyDataSetChanged()
        
        getSharedPreferences("NotificationHistory", Context.MODE_PRIVATE)
            .edit()
            .remove("HISTORY_LIST")
            .apply()
            
        updateSubtitle()
        Toast.makeText(this, "Notifications cleared!", Toast.LENGTH_SHORT).show()
    }
    
    private fun updateSubtitle() {
        val count = notificationList.size
        tvSubtitle.text = if (count == 0) "No new notifications" else "$count notifications"
    }

    data class NotificationItem(val title: String, val message: String, val timestamp: Long)

    inner class NotificationAdapter(private val items: List<NotificationItem>) : 
        RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

        inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
            val tvMessage: TextView = itemView.findViewById(R.id.tvMessage)
            val tvTime: TextView = itemView.findViewById(R.id.tvTime)
            val ivIcon: ImageView = itemView.findViewById(R.id.ivIcon)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_notification_row, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.tvTitle.text = item.title
            holder.tvMessage.text = item.message
            
            // Time logic
            val diff = System.currentTimeMillis() - item.timestamp
            val mins = diff / (1000 * 60)
            val hours = mins / 60
            val days = hours / 24
            
            holder.tvTime.text = when {
                mins < 1 -> "Just now"
                mins < 60 -> "$mins mins ago"
                hours < 24 -> "$hours hours ago"
                else -> "$days days ago"
            }
            
            // Icon Tint Logic based on Title?
            // Default generic logic
        }

        override fun getItemCount(): Int = items.size
    }
}
