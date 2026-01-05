package com.simats.nutriaiprediction

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject

class PlanDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_plan_detail)
        
        findViewById<android.view.View>(R.id.ivBack).setOnClickListener { finish() }

        val title = intent.getStringExtra("PLAN_TITLE")
        val itemsStr = intent.getStringExtra("PLAN_ITEMS")
        
        findViewById<TextView>(R.id.tvPlanTitle).text = title
        
        val container = findViewById<android.widget.LinearLayout>(R.id.itemsContainer)
        
        if (itemsStr != null) {
            val items = JSONArray(itemsStr)
            for (i in 0 until items.length()) {
                addItemCard(container, items.getJSONObject(i))
            }
        }
    }

    private fun addItemCard(container: android.widget.LinearLayout, item: JSONObject) {
        val context = container.context
        val view = android.view.LayoutInflater.from(context).inflate(R.layout.item_plan_food, container, false)
        
        val tvName = view.findViewById<TextView>(R.id.tvFoodName)
        val tvDetails = view.findViewById<TextView>(R.id.tvDetails)
        val btnAdd = view.findViewById<android.widget.ImageView>(R.id.btnAdd)
        
        val name = item.optString("food_name")
        val cals = item.optDouble("calories", 0.0).toInt()
        val prot = item.optDouble("protein", 0.0).toInt()
        val iron = item.optDouble("iron", 0.0)
        
        tvName.text = name
        tvDetails.text = "${cals} kcal • ${prot}g Protein • ${iron}mg Iron"
        
        btnAdd.setOnClickListener {
            addToLog(item)
            btnAdd.setImageResource(R.drawable.ic_check_circle_green) 
            btnAdd.isEnabled = false
            Toast.makeText(context, "Added $name to your meals!", Toast.LENGTH_SHORT).show()
        }
        
        container.addView(view)
    }

    private fun addToLog(item: JSONObject) {
         val prefs = getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE)
         val userId = prefs.getString("USER_ID", "") ?: return
         
         Thread {
             // We need a simple endpoint to add a single ROW to 'meals' table
             // Params: user_id, food_name, calories, protein, carbs, fat, iron, calcium, vitamin_d, date, meal_type(default=Snack/Dinner), is_eaten=0
             val map = mutableMapOf<String, String>()
             map["user_id"] = userId
             map["food_name"] = item.optString("food_name")
             map["calories"] = item.optString("calories")
             map["protein"] = item.optString("protein")
             map["carbs"] = item.optString("carbs")
             map["fat"] = item.optString("fat")
             map["iron"] = item.optString("iron")
             map["calcium"] = item.optString("calcium")
             map["vitamin_d"] = item.optString("vitamin_d")
             map["meal_type"] = "Dinner" // Defaulting to Dinner/Snack for remedy
             
             ApiClient.postForm("/add_meal_log.php", map)
         }.start()
    }
}
