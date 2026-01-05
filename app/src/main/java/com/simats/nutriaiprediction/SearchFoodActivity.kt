package com.simats.nutriaiprediction

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SearchFoodActivity : AppCompatActivity() {

    private lateinit var rvSearchResults: RecyclerView
    private lateinit var etSearch: EditText
    private val foodList = mutableListOf<FoodItem>()
    private lateinit var adapter: FoodAdapter
    private var searchTask: Runnable? = null
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search_food)

        val ivBack = findViewById<ImageView>(R.id.ivBack)
        val tvBack = findViewById<TextView>(R.id.tvBack)
        ivBack.setOnClickListener { finish() }
        tvBack.setOnClickListener { finish() }

        etSearch = findViewById(R.id.etSearch)
        rvSearchResults = findViewById(R.id.rvSearchResults)
        rvSearchResults.layoutManager = LinearLayoutManager(this)

        adapter = FoodAdapter(foodList) { food ->
            val intent = Intent(this, FoodNutrientsActivity::class.java)
            intent.putExtra("TARGET_MEAL_TYPE", getIntent().getStringExtra("TARGET_MEAL_TYPE"))
            intent.putExtra("FOOD_NAME", food.name)
            intent.putExtra("CALORIES", food.calories)
            intent.putExtra("PROTEIN", food.protein)
            intent.putExtra("CARBS", food.carbs)
            intent.putExtra("FATS", food.fats)
            intent.putExtra("FIBER", food.fiber)
            intent.putExtra("SODIUM", food.sodium)
            android.widget.Toast.makeText(this, "Selected: ${food.name}", android.widget.Toast.LENGTH_SHORT).show()
            startActivity(intent)
        }
        rvSearchResults.adapter = adapter

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim()
                searchTask?.let { handler.removeCallbacks(it) }
                if (query.isNotEmpty()) {
                    searchTask = Runnable { performSearch(query) }
                    handler.postDelayed(searchTask!!, 500) // 500ms debounce
                } else {
                    foodList.clear()
                    adapter.notifyDataSetChanged()
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun performSearch(query: String) {
        Thread {
            val result = ApiClient.getJson("/search_food.php", mapOf("search" to query))
            runOnUiThread {
                foodList.clear()
                if (result.ok && result.json != null) {
                    val items = result.json.optJSONArray("items")
                    if (items != null) {
                        for (i in 0 until items.length()) {
                            val obj = items.optJSONObject(i) ?: continue
                            // Map JSON fields to FoodItem
                            // Handle variations in keys
                            val name = obj.optString("food_name", "Unknown")
                            val calories = obj.optInt("calories", 0)
                            
                            val protein = obj.optDouble("protein", 0.0)
                            
                            // Check "carbohydrates" OR "carbs"
                            val carbs = if(obj.has("carbohydrates")) obj.optDouble("carbohydrates") else obj.optDouble("carbs", 0.0)
                            
                            // Check "fat" OR "fats"
                            val fats = if(obj.has("fat")) obj.optDouble("fat") else obj.optDouble("fats", 0.0)
                            
                            val fiber = obj.optDouble("fiber", 0.0)
                            val sodium = obj.optDouble("sodium", 0.0)
                            
                            foodList.add(FoodItem(name, calories, protein, carbs, fats, fiber, sodium))
                        }
                    }
                } else {
                    // Handle error or empty state
                    // android.widget.Toast.makeText(this, "No results or error", android.widget.Toast.LENGTH_SHORT).show()
                }
                adapter.notifyDataSetChanged()
            }
        }.start()
    }
}

data class FoodItem(val name: String, val calories: Int, val protein: Double, val carbs: Double, val fats: Double, val fiber: Double, val sodium: Double)

class FoodAdapter(private val foods: List<FoodItem>, private val onClick: (FoodItem) -> Unit) :
    RecyclerView.Adapter<FoodAdapter.FoodViewHolder>() {

    class FoodViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvFoodName: TextView = view.findViewById(R.id.tvFoodName)
        val tvCalories: TextView = view.findViewById(R.id.tvCalories)
        val tvProtein: TextView = view.findViewById(R.id.tvProtein)
        val tvCarbs: TextView = view.findViewById(R.id.tvCarbs)
        val tvFats: TextView = view.findViewById(R.id.tvFats)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_food_search_result, parent, false)
        return FoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: FoodViewHolder, position: Int) {
        val food = foods[position]
        holder.tvFoodName.text = food.name
        holder.tvCalories.text = "${food.calories} cal"
        holder.tvProtein.text = "Protein: ${food.protein}g"
        holder.tvCarbs.text = "Carbs: ${food.carbs}g"
        holder.tvFats.text = "Fats: ${food.fats}g"
        holder.itemView.setOnClickListener { onClick(food) }
    }

    override fun getItemCount() = foods.size
}
