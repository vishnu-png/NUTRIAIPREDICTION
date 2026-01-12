package com.simats.nutriaiprediction

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment

class MealsFragment : Fragment() {

    private lateinit var adapter: MealsAdapter
    private val mealItems = mutableListOf<MealListItem>()
    private var userId: String = ""

    override fun onResume() {
        super.onResume()
        fetchMeals()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_meals, container, false)
        
        val prefs = requireContext().getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE)
        userId = prefs.getString("USER_ID", "") ?: ""

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        val tvBack = view.findViewById<TextView>(R.id.tvBack)
        
        val backClickListener = View.OnClickListener {
            activity?.onBackPressedDispatcher?.onBackPressed()
        }
        
        ivBack.setOnClickListener(backClickListener)
        tvBack.setOnClickListener(backClickListener)

        val fabAdd = view.findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.fabAddMeal)
        fabAdd.setOnClickListener {
            // Default add (time based)
            val intent = android.content.Intent(requireContext(), SearchFoodActivity::class.java)
            startActivity(intent)
        }

        view.findViewById<ImageView>(R.id.ivRegenerate).setOnClickListener {
             // Confirm before clearing? For now direct call for smoothness
             regeneratePlan()
        }

        val rvMeals = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvMeals)
        rvMeals.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(requireContext())
        adapter = MealsAdapter(mealItems, 
            onAddClick = { section ->
                val intent = android.content.Intent(requireContext(), SearchFoodActivity::class.java)
                intent.putExtra("TARGET_MEAL_TYPE", section.lowercase())
                startActivity(intent)
            },
            onDeleteClick = { mealId ->
                 deleteMeal(mealId)
            }
        )
        rvMeals.adapter = adapter

        fetchMeals()

        return view
    }

    private fun fetchMeals() {
        if (userId.isEmpty()) return

        Thread {
            val result = ApiClient.getJson("/get_meals.php", mapOf("user_id" to userId))
            val meals = result.json?.optJSONArray("items")
            if (result.ok && meals != null) {
                val grouped = mutableMapOf<String, MutableList<Meal>>()
                
                // Initialize groups order
                grouped["breakfast"] = mutableListOf()
                grouped["lunch"] = mutableListOf()
                grouped["dinner"] = mutableListOf()
                grouped["snack"] = mutableListOf() // or "snacks"

                var totalCals = 0
                var totalPro = 0.0
                var totalCarbs = 0.0
                var totalFats = 0.0

                val completedMeals = mutableListOf<Meal>()

                for (i in 0 until meals.length()) {
                    val obj = meals.optJSONObject(i) ?: continue
                    val id = obj.optString("id")
                    val type = obj.optString("meal_type", "snack").lowercase()
                    val name = obj.optString("food_name")
                    val cals = obj.optInt("calories")
                    val p = obj.optDouble("protein")
                    val c = obj.optDouble("carbs")
                    val f = obj.optDouble("fat") // Check DB col name
                    val isEaten = obj.optInt("is_eaten", 0) == 1
                    
                    totalCals += cals
                    totalPro += p
                    totalCarbs += c
                    totalFats += f
                    
                    val meal = Meal(id, name, type, cals, p, c, f, isEaten)
                    
                    if (isEaten) {
                        completedMeals.add(meal)
                    } else {
                        if (grouped.containsKey(type)) {
                            grouped[type]?.add(meal)
                        } else {
                             grouped.getOrPut("snack") { mutableListOf() }.add(meal)
                        }
                    }
                }

                activity?.runOnUiThread {
                    mealItems.clear()
                    
                    if (meals.length() == 0) {
                         view?.findViewById<android.widget.TextView>(R.id.tvSubtitle)?.text = "No meals logged yet."
                         mealItems.add(MealListItem.Header("✨ AI Meal Plan"))
                         mealItems.add(MealListItem.Action("Tap refresh icon above to auto-generate your plan!"))
                    } else {
                        // Add items in order (Remaining Meals)
                        addSectionIfNotEmpty("Breakfast 🍳", grouped["breakfast"])
                        addSectionIfNotEmpty("Lunch 🥗", grouped["lunch"])
                        addSectionIfNotEmpty("Dinner 🌙", grouped["dinner"])
                        addSectionIfNotEmpty("Snack 🍎", grouped["snack"])

                        // Add Completed Section
                        if (completedMeals.isNotEmpty()) {
                             addSectionIfNotEmpty("Completed ✅", completedMeals)
                        }

                        // Update Subtitle
                        val remain = meals.length() - completedMeals.size
                        view?.findViewById<TextView>(R.id.tvSubtitle)?.text = "$remain meals remaining"
                    }
                    
                    adapter.notifyDataSetChanged()
                }
            }
        }.start()
    }
    
    private fun generatePlan() {
         activity?.runOnUiThread {
             android.widget.Toast.makeText(requireContext(), "Generating AI Plan...", android.widget.Toast.LENGTH_SHORT).show()
         }
         Thread {
             // Pass Diet Preference explicitly
             val prefs = requireContext().getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE)
             val diet = prefs.getString("USER_DIET", "Veg") ?: "Veg"

             val params = mapOf(
                 "user_id" to userId,
                 "diet_preference" to diet
             )
             
             val result = ApiClient.postForm("generate_daily_plan.php", params)
             activity?.runOnUiThread {
                 if (result.ok) {
                      android.widget.Toast.makeText(requireContext(), "Plan Generated!", android.widget.Toast.LENGTH_SHORT).show()
                      fetchMeals()
                 } else {
                      android.widget.Toast.makeText(requireContext(), "Failed to generate plan", android.widget.Toast.LENGTH_SHORT).show()
                 }
             }
         }.start()
    }
    
    private fun regeneratePlan() {
         activity?.runOnUiThread {
             android.widget.Toast.makeText(requireContext(), "Regenerating Plan...", android.widget.Toast.LENGTH_SHORT).show()
         }
         Thread {
             val prefs = requireContext().getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE)
             val diet = prefs.getString("USER_DIET", "Veg") ?: "Veg"
             
             // 1. Clear existing
             ApiClient.postForm("clear_todays_meals.php", mapOf("user_id" to userId))
             
             // 2. Generate new with diet param
             val params = mapOf(
                 "user_id" to userId,
                 "diet_preference" to diet
             )
             val result = ApiClient.postForm("generate_daily_plan.php", params)
             
             activity?.runOnUiThread {
                 if (result.ok) {
                      android.widget.Toast.makeText(requireContext(), "New Plan Ready! 🥗", android.widget.Toast.LENGTH_SHORT).show()
                      fetchMeals()
                 } else {
                      android.widget.Toast.makeText(requireContext(), "Failed to regenerate", android.widget.Toast.LENGTH_SHORT).show()
                 }
             }
         }.start()
    }

    private fun addSectionIfNotEmpty(title: String, list: List<Meal>?) {
        mealItems.add(MealListItem.Header(title))
        if (!list.isNullOrEmpty()) {
            for (m in list) {
                mealItems.add(MealListItem.Item(m))
            }
        }
    }
    
    // ... delete / toggle methods ...
    private fun deleteMeal(id: String) {
         Thread {
             val params = mapOf("meal_id" to id)
             val result = ApiClient.postForm("delete_meal.php", params)
             activity?.runOnUiThread {
                 if(result.ok) {
                     android.widget.Toast.makeText(requireContext(), "Meal deleted", android.widget.Toast.LENGTH_SHORT).show()
                     fetchMeals()
                 } else {
                     android.widget.Toast.makeText(requireContext(), "Error deleting", android.widget.Toast.LENGTH_SHORT).show()
                 }
             }
         }.start()
    }
    
    private fun toggleMeal(id: String, isEaten: Boolean) {
        Thread {
            val params = mapOf(
                "meal_id" to id,
                "is_eaten" to (if (isEaten) "1" else "0")
            )
            ApiClient.postForm("toggle_meal.php", params)
        }.start()
    }

    // Data Classes
    data class Meal(val id: String, val name: String, val type: String, val cals: Int, val pro: Double, val carbs: Double, val fat: Double, var isEaten: Boolean)

    sealed class MealListItem {
        data class Header(val title: String) : MealListItem()
        data class Item(val meal: Meal) : MealListItem()
        data class Action(val text: String) : MealListItem()
    }

    // Adapter
    inner class MealsAdapter(
        private val items: List<MealListItem>,
        private val onAddClick: (String) -> Unit,
        private val onDeleteClick: (String) -> Unit
    ) : androidx.recyclerview.widget.RecyclerView.Adapter<androidx.recyclerview.widget.RecyclerView.ViewHolder>() {

        override fun getItemViewType(position: Int): Int {
            return when (items[position]) {
                is MealListItem.Header -> 0
                is MealListItem.Item -> 1
                is MealListItem.Action -> 2
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): androidx.recyclerview.widget.RecyclerView.ViewHolder {
             return when (viewType) {
                0 -> {
                    val v = LayoutInflater.from(parent.context).inflate(R.layout.item_meal_section_header, parent, false)
                    HeaderViewHolder(v)
                }
                2 -> {
                     // Simple textview for Action for now, using header layout reused or simple text
                     val tv = android.widget.TextView(parent.context)
                     tv.layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                     tv.setPadding(32, 32, 32, 32)
                     tv.textAlignment = View.TEXT_ALIGNMENT_CENTER
                     tv.setTextColor(android.graphics.Color.parseColor("#0FA176"))
                     tv.textSize = 16f
                     tv.setTypeface(null, android.graphics.Typeface.BOLD)
                     object : androidx.recyclerview.widget.RecyclerView.ViewHolder(tv) {}
                }
                else -> {
                    val v = LayoutInflater.from(parent.context).inflate(R.layout.item_meal_entry, parent, false)
                    ItemViewHolder(v)
                }
            }
        }

        override fun onBindViewHolder(holder: androidx.recyclerview.widget.RecyclerView.ViewHolder, position: Int) {
            when (val item = items[position]) {
                is MealListItem.Header -> (holder as HeaderViewHolder).bind(item, onAddClick)
                is MealListItem.Item -> (holder as ItemViewHolder).bind(item.meal, onDeleteClick)
                is MealListItem.Action -> {
                    val tv = holder.itemView as android.widget.TextView
                    tv.text = item.text
                    tv.setOnClickListener { generatePlan() }
                }
            }
        }

        override fun getItemCount() = items.size

        inner class HeaderViewHolder(view: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(view) {
            private val tvTitle: TextView = view.findViewById(R.id.tvSectionTitle)
            private val ivAdd: ImageView = view.findViewById(R.id.ivAddMeal)

            fun bind(item: MealListItem.Header, onAdd: (String) -> Unit) {
                tvTitle.text = item.title
                // Don't show add button for 'AI Plan' header
                ivAdd.visibility = if (item.title.contains("AI")) View.GONE else View.VISIBLE
                ivAdd.setOnClickListener { onAdd(item.title) }
            }
        }

        inner class ItemViewHolder(view: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(view) {
            private val tvName: TextView = view.findViewById(R.id.tvFoodName)
            private val tvCals: TextView = view.findViewById(R.id.tvCalories)
            private val tvMacros: TextView = view.findViewById(R.id.tvMacros)
            private val ivDelete: ImageView = view.findViewById(R.id.ivDelete)
            private val cbEaten: android.widget.CheckBox = view.findViewById(R.id.cbMealUnique)

            fun bind(meal: Meal, onDelete: (String) -> Unit) {
                tvName.text = meal.name
                tvCals.text = "${meal.cals} kcal"
                tvMacros.text = "${meal.pro}g P | ${meal.carbs}g C | ${meal.fat}g F" // Changed • to | for clarity as requested
                
                // Avoid triggering listener during bind
                cbEaten.setOnCheckedChangeListener(null)
                cbEaten.isChecked = meal.isEaten
                
                cbEaten.setOnCheckedChangeListener { _, isChecked ->
                    meal.isEaten = isChecked
                    toggleMeal(meal.id, isChecked)
                }

                ivDelete.setOnClickListener { onDelete(meal.id) }
            }
        }
    }
}
